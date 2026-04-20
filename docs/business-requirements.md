# SecuriX 业务需求规格书

> 本文件记录系统应满足的5项核心业务需求，并逐项审计当前实现是否达标。

---

## 需求1：操作员录入客户开户资料

### 要求

a. 录入的信息至少包含：客户名称（姓名）、证件类别、证件号码、资产账户类别、上海证券账户（可虚构但合乎基本规则）、深圳证券账户（虚构但合乎基本规则）

b. 将录入的信息保存到后台，并根据规则自动生成客户代码

c. 保存资料时自动为客户开设资金账户，并根据客户模板存入资金

### 审计结果

| 子项 | 状态 | 说明 |
|------|------|------|
| a. 信息完整性 | **通过** | 前端 `AccountOpening.vue` 包含全部6个字段：客户名称、证件类别(下拉)、证件号码、账户类别(下拉)、上海股东账户、深圳股东账户 |
| a. 上海账户格式 | **通过** | `A` + 9位数字，如 `A100000001` |
| a. 深圳账户格式 | **通过** | `0` + 9位数字，如 `0100000001` |
| b. 自动生成客户代码 | **通过** | `CustomerService.generateCustCode()` 读取当前最大编号 +1，格式 `C%06d` |
| b. 保存到后台 | **通过** | `POST /api/customer/open` → `CustomerService.openCustomer()` → INSERT customer |
| c. 自动开设资金账户 | **通过** | 同一 `@Transactional` 方法内自动生成 `fundAcct`(F+6位)并 INSERT fund_account |
| c. 存入初始资金 | **通过** | 前端有 `initialBalance` 参数，后端写入 fund_account.balance 和 available_bal |

---

## 需求2：操作员录入客户委托下单信息

### 要求

a. 录入的委托信息符合证券交易规则，交易业务限制在买入、卖出

b. 将录入的信息保存到后台，并自动扣减客户相关资金、费用或股份

### 审计结果

| 子项 | 状态 | 说明 |
|------|------|------|
| a. 买入/卖出限制 | **通过** | `el-tabs` 绑定 `trdId`，仅 `B`(买入) 和 `S`(卖出) 两个选项 |
| a. 数量必须100整数倍 | **通过** | `OrderService` 中 `if (orderQty % 100 != 0) throw` |
| a. 价格涨跌停限制 | **通过** | `OrderService` 中比较 limitUp/limitDown |
| a. 买入资金不足校验 | **通过** | `if (availableBal < orderAmt + totalFee) throw INSUFFICIENT_FUND` |
| a. 卖出持仓不足校验 | **通过** | `if (availableQty < orderQty) throw INSUFFICIENT_POSITION` |
| b. 买入冻结资金 | **通过** | `available_bal -= frozenAmt`, `frozen_amt += frozenAmt` |
| b. 卖出冻结持仓 | **通过** | `available_qty -= qty`, `frozen_qty += qty` |
| b. 费用计算(佣金) | **通过** | `CommissionService` 按账户类别查 commission_cfg |
| b. 费用计算(印花税) | **通过** | 仅卖出时收取 0.1%，查 stock_info.stamp_tax_rate |
| b. 保存委托单 | **通过** | INSERT order_info，包含所有费用明细 |

---

## 需求3：操作员录入委托撤销信息

### 要求

a. 录入的信息符合撤单相关交易规则

b. 后台自动生成撤销单信息并保存，退回相关费用或股份，修改委托单状态

### 审计结果

| 子项 | 状态 | 说明 |
|------|------|------|
| a. 撤单规则校验 | **通过** | `OrderService.cancelOrder()` 允许状态 `2`(已报) 和 `7`(部成) |
| a. 部成后撤单 | **通过** | 按比例解冻：仅退还未成交部分的资金/持仓 |
| b. 退回冻结资金(买入) | **通过** | 比例公式: `orderFrozenAmt * cancelQty / orderQty` |
| b. 退回冻结持仓(卖出) | **通过** | 退还 `cancelQty = orderQty - matchedQty` 股 |
| b. 修改委托状态 | **通过** | `order_status = '6'`(已撤), `is_withdraw = 'T'` |
| b. 生成撤销单记录 | **不足** | 当前直接修改原委托单状态，未生成独立的撤单记录表。对于教学演示可用，但严格意义上应有撤单流水 |

---

## 需求4：操作员录入委托成交信息

### 要求

a. 录入的信息符合成交相关交易规则

b. 后台自动生成成交单信息并保存，并自动退回多扣费用，修改委托单状态

### 审计结果

| 子项 | 状态 | 说明 |
|------|------|------|
| a. 委托状态校验 | **通过** | 仅 `2`(已报) 和 `7`(部成) 状态可成交 |
| a. 成交数量校验 | **通过** | `matchQty <= orderQty - matchedQty` |
| a. 成交价格合理性 | **通过** | 校验 matchPrice > 0 且在 limitDown ~ limitUp 范围内 |
| b. 生成成交单 | **通过** | INSERT match_info，含实际费用明细 |
| b. 买入扣资金加持仓 | **通过** | 冻结资金转实际扣款，增加持仓数量 |
| b. 卖出扣持仓加资金 | **通过** | 扣减持仓，增加可用资金(扣除费用后) |
| b. 退回多扣费用 | **通过** | `frozenForThisMatch - (matchAmt + actualTotalFee)` 差额退回 available_bal |
| b. 修改委托状态 | **通过** | 全部成交→`8`(已成)，部分成交→`7`(部成) |
| b. 支持部分成交 | **通过** | 一笔委托可产生多条 match_info 记录 |

---

## 需求5：操作员查询客户相关信息

### 要求

a. 输入客户代码，能够查询客户的开户资料

b. 输入客户代码、资金账户，能够查询客户的资产情况与持仓情况

c. 输入客户代码、资金账户或者证券账户，能够查询客户的委托与成交记录

### 审计结果

| 子项 | 状态 | 说明 |
|------|------|------|
| a. 查询开户资料 | **通过** | `GET /api/query/customer-profile?custCode=` → QueryService.queryCustomerProfile() |
| a. 前端页面 | **通过** | `CustomerProfile.vue` 页面 |
| b. 查询资金持仓 | **通过** | `GET /api/query/fund-position?custCode=` → QueryService.queryFundAndPosition() |
| b. 包含市值计算 | **通过** | 遍历持仓 × 当前行情价 = 总市值 |
| b. 前端页面 | **通过** | `FundPosition.vue` 页面 |
| c. 查询委托记录 | **通过** | `GET /api/query/order-history?custCode=&startDate=&endDate=` |
| c. 查询成交记录 | **通过** | `GET /api/query/match-history?custCode=&matchDate=` |
| c. 前端页面 | **通过** | `OrderMatch.vue` 页面 |
| c. 按资金账户查询 | **通过** | `GET /api/query/order-history?fundAcct=&startDate=` 和 `?fundAcct=&matchDate=` |
| c. 按证券账户查询 | **通过** | `GET /api/query/order-history?stkexAcct=`；成交通过 JOIN order_info 查询 |

---

## 总结

| 需求 | 达标率 | 主要差距 |
|------|--------|----------|
| 1. 客户开户 | **100%** | 无 |
| 2. 委托下单 | **100%** | 无 |
| 3. 委托撤单 | **95%** | 无独立撤单记录表（教学可接受） |
| 4. 委托成交 | **100%** | 无 |
| 5. 信息查询 | **100%** | 无 |

### 待改进项（如需完善）

1. **独立撤单记录表**: 当前撤单仅修改原委托单状态，可考虑增加 withdraw_info 表记录撤单流水
