# SecuriX 数据库设计文档

> 数据来源: 附件1-公共数据.xlsx
> 数据库: MySQL 8.0, 字符集 utf8mb4, 排序规则 utf8mb4_unicode_ci

---

## 表总览

| 序号 | 表名 | 说明 | 类型 |
|------|------|------|------|
| 1 | customer | 客户信息表 | 业务 |
| 2 | fund_account | 资金账户表 | 业务 |
| 3 | stock_position | 证券持仓表 | 业务 |
| 4 | order_info | 委托信息表 | 业务 |
| 5 | match_info | 成交信息表 | 业务 |
| 6 | stock_info | 证券信息表 | 静态 |
| 7 | market_quote | 行情信息表 | 静态 |
| 8 | commission_cfg | 佣金配置表 | 静态 |
| 9 | dict_item | 字典项表 | 静态 |

---

## 1. 客户信息表 (customer)

存储开户客户的基本信息。一个客户对应一个资金账户。

| 字段 | 类型 | 约束 | 说明 | 格式规则 |
|------|------|------|------|----------|
| cust_code | VARCHAR(10) | PK | 客户代码 | `C` + 6位序号, 如 `C000001` |
| cust_name | VARCHAR(50) | NOT NULL | 客户姓名 | 中文姓名 |
| id_type | CHAR(2) | NOT NULL | 证件类型 | `00`=身份证, `01`=护照, `02`=军官证 |
| id_no | VARCHAR(20) | NOT NULL | 证件号码 | 18位身份证号等 |
| cuacct_cls | CHAR(1) | NOT NULL | 账户类别 | `0`=散户, `1`=中户, `2`=大户, `3`=机构 |
| sh_acct | VARCHAR(10) | NOT NULL, UNIQUE | 上海股东账户 | `A` + 9位数字, 如 `A100000001` |
| sz_acct | VARCHAR(10) | NOT NULL, UNIQUE | 深圳股东账户 | `0` + 9位数字, 如 `0100000001` |
| create_date | DATE | NOT NULL | 开户日期 | `YYYY-MM-DD` |

**索引:**
- `idx_sh_acct` — sh_acct 唯一索引
- `idx_sz_acct` — sz_acct 唯一索引
- `idx_id_no` — (id_type, id_no) 唯一索引

**测试数据:**

| cust_code | cust_name | id_type | id_no | cuacct_cls | sh_acct | sz_acct | create_date |
|-----------|-----------|---------|-------|------------|---------|---------|-------------|
| C000001 | 张三 | 00 | 110101199001011234 | 0 (散户) | A100000001 | 0100000001 | 2025-03-15 |
| C000002 | 李四 | 00 | 310101199203052345 | 1 (中户) | A100000002 | 0100000002 | 2025-04-01 |
| C000003 | 王五 | 00 | 440101198506073456 | 2 (大户) | A100000003 | 0100000003 | 2025-04-10 |
| C000004 | 赵六 | 00 | 510101198812084567 | 3 (机构) | A100000004 | 0100000004 | 2025-04-15 |

---

## 2. 资金账户表 (fund_account)

存储客户资金信息。一个客户对应一个资金账户。

| 字段 | 类型 | 约束 | 说明 | 格式规则 |
|------|------|------|------|----------|
| fund_acct | VARCHAR(10) | PK | 资金账户 | `F` + 6位序号, 如 `F000001` |
| cust_code | VARCHAR(10) | FK → customer | 客户代码 | |
| cuacct_cls | CHAR(1) | NOT NULL | 账户类别 | 同 customer.cuacct_cls |
| currency | CHAR(1) | NOT NULL, DEFAULT '0' | 币种 | `0`=人民币, `1`=港币, `2`=美元 |
| balance | DECIMAL(18,2) | NOT NULL, DEFAULT 0 | 总余额 | |
| available_bal | DECIMAL(18,2) | NOT NULL, DEFAULT 0 | 可用余额 | |
| frozen_amt | DECIMAL(18,2) | NOT NULL, DEFAULT 0 | 冻结金额 | |
| cuacct_status | CHAR(1) | NOT NULL, DEFAULT '0' | 状态 | `0`=正常, `1`=冻结, `8`=异常, `9`=注销 |

**业务规则:**
- `balance = available_bal + frozen_amt`

**测试数据:**

| fund_acct | cust_code | cuacct_cls | balance | available_bal | frozen_amt |
|-----------|-----------|------------|---------|---------------|------------|
| F000001 | C000001 | 0 (散户) | 50,000.00 | 50,000.00 | 0.00 |
| F000002 | C000002 | 1 (中户) | 100,000.00 | 100,000.00 | 0.00 |
| F000003 | C000003 | 2 (大户) | 500,000.00 | 500,000.00 | 0.00 |
| F000004 | C000004 | 3 (机构) | 1,000,000.00 | 1,000,000.00 | 0.00 |

---

## 3. 证券持仓表 (stock_position)

存储客户持有的证券数量。一个资金账户可持有多只证券。

| 字段 | 类型 | 约束 | 说明 | 格式规则 |
|------|------|------|------|----------|
| position_id | BIGINT | PK, AUTO_INCREMENT | 持仓序号 | 自增 |
| fund_acct | VARCHAR(10) | FK → fund_account | 资金账户 | |
| market | CHAR(1) | NOT NULL | 市场 | `0`=深交所, `1`=上交所 |
| stk_code | VARCHAR(6) | NOT NULL | 证券代码 | 6位数字 |
| stk_name | VARCHAR(20) | NOT NULL | 证券名称 | |
| total_qty | INT | NOT NULL, DEFAULT 0 | 总数量 | 单位: 股, 必须为100的整数倍 |
| available_qty | INT | NOT NULL, DEFAULT 0 | 可用数量 | |
| frozen_qty | INT | NOT NULL, DEFAULT 0 | 冻结数量 | |

**索引:**
- `idx_fund_stk` — (fund_acct, stk_code) 唯一索引

**业务规则:**
- `total_qty = available_qty + frozen_qty`

**测试数据:**

| 账户类别 | fund_acct | stk_code | stk_name | market | total_qty |
|----------|-----------|----------|----------|--------|-----------|
| 散户 | F000001 | 600446 | 金证股份 | 1 (上交所) | 1,000 |
| 散户 | F000001 | 000001 | 平安银行 | 0 (深交所) | 500 |
| 散户 | F000001 | 000858 | 五粮液 | 0 (深交所) | 200 |
| 中户 | F000002 | 600446 | 金证股份 | 1 (上交所) | 2,000 |
| 中户 | F000002 | 600900 | 长江电力 | 1 (上交所) | 5,000 |
| 中户 | F000002 | 000858 | 五粮液 | 0 (深交所) | 2,000 |
| 大户 | F000003 | 600446 | 金证股份 | 1 (上交所) | 20,000 |
| 大户 | F000003 | 600900 | 长江电力 | 1 (上交所) | 10,000 |
| 大户 | F000003 | 000858 | 五粮液 | 0 (深交所) | 10,000 |
| 机构 | F000004 | 600446 | 金证股份 | 1 (上交所) | 100,000 |
| 机构 | F000004 | 601857 | 中国石油 | 1 (上交所) | 100,000 |
| 机构 | F000004 | 000651 | 格力电器 | 0 (深交所) | 100,000 |

---

## 4. 委托信息表 (order_info)

记录客户的委托申报。每次下单产生一条记录。

| 字段 | 类型 | 约束 | 说明 | 格式规则 |
|------|------|------|------|----------|
| order_id | VARCHAR(16) | PK | 委托编号 | `YYYYMMDD` + 4位序号, 如 `202604160001` |
| cust_code | VARCHAR(10) | NOT NULL | 客户代码 | |
| fund_acct | VARCHAR(10) | FK → fund_account | 资金账户 | |
| stkex_acct | VARCHAR(10) | NOT NULL | 使用的股东账户 | sh_acct 或 sz_acct |
| market | CHAR(1) | NOT NULL | 市场 | |
| stk_code | VARCHAR(6) | NOT NULL | 证券代码 | |
| stk_name | VARCHAR(20) | NOT NULL | 证券名称 | |
| trd_id | CHAR(1) | NOT NULL | 方向 | `B`=买入, `S`=卖出 |
| order_price | DECIMAL(10,3) | NOT NULL | 委托价格 | 必须在 [limit_down, limit_up] 范围内 |
| order_qty | INT | NOT NULL | 委托数量 | 必须为100的整数倍, 且 > 0 |
| order_amt | DECIMAL(18,2) | NOT NULL | 委托金额 | = order_price × order_qty |
| order_frozen_amt | DECIMAL(18,2) | NOT NULL, DEFAULT 0 | 委托冻结金额 | 买入: order_amt + fees; 卖出: 0 |
| commission | DECIMAL(18,4) | NOT NULL, DEFAULT 0 | 预估佣金 | = order_amt × comm_rate |
| stamp_tax | DECIMAL(18,4) | NOT NULL, DEFAULT 0 | 预估印花税 | 卖出: order_amt × 0.001; 买入: 0 |
| total_fee | DECIMAL(18,2) | NOT NULL, DEFAULT 0 | 预估总费用 | = commission + stamp_tax |
| matched_qty | INT | NOT NULL, DEFAULT 0 | 已成交数量 | |
| matched_amt | DECIMAL(18,2) | NOT NULL, DEFAULT 0 | 已成交金额 | |
| order_status | CHAR(1) | NOT NULL | 状态 | 见下方状态码表 |
| is_withdraw | CHAR(1) | NOT NULL, DEFAULT 'F' | 撤单标志 | `F`=正常, `T`=已撤 |
| order_date | DATE | NOT NULL | 委托日期 | |
| order_time | TIME | NOT NULL | 委托时间 | |

**索引:**
- `idx_cust_date` — (cust_code, order_date)
- `idx_fund_date` — (fund_acct, order_date)

**委托状态码:**

| 代码 | 含义 |
|------|------|
| 0 | 未报 |
| 1 | 正报 |
| 2 | 已报 |
| 3 | 已报待撤 |
| 4 | 部成待撤 |
| 5 | 部撤 |
| 6 | 已撤 |
| 7 | 部成 |
| 8 | 已成 |
| 9 | 废单 |
| A | 待报 |

**费用计算规则:**
- 佣金 = 成交金额 × 佣金费率 (费率按账户类别和市场查 commission_cfg)
- 印花税 = 仅卖出时收取, = 成交金额 × 0.001 (税率查 stock_info.stamp_tax_rate)

---

## 5. 成交信息表 (match_info)

记录委托的成交结果。一笔委托可产生多条成交记录（部分成交）。

| 字段 | 类型 | 约束 | 说明 | 格式规则 |
|------|------|------|------|----------|
| match_id | VARCHAR(16) | PK | 成交编号 | `YYYYMMDD` + 4位序号 |
| order_id | VARCHAR(16) | FK → order_info | 关联委托编号 | |
| cust_code | VARCHAR(10) | NOT NULL | 客户代码 | |
| fund_acct | VARCHAR(10) | NOT NULL | 资金账户 | |
| market | CHAR(1) | NOT NULL | 市场 | |
| stk_code | VARCHAR(6) | NOT NULL | 证券代码 | |
| stk_name | VARCHAR(20) | NOT NULL | 证券名称 | |
| trd_id | CHAR(1) | NOT NULL | 方向 | `B`=买入, `S`=卖出 |
| match_price | DECIMAL(10,3) | NOT NULL | 成交价格 | |
| match_qty | INT | NOT NULL | 成交数量 | |
| match_amt | DECIMAL(18,2) | NOT NULL | 成交金额 | = match_price × match_qty |
| actual_commission | DECIMAL(18,4) | NOT NULL, DEFAULT 0 | 实际佣金 | |
| actual_stamp_tax | DECIMAL(18,4) | NOT NULL, DEFAULT 0 | 实际印花税 | |
| actual_total_fee | DECIMAL(18,2) | NOT NULL, DEFAULT 0 | 实际总费用 | |
| match_date | DATE | NOT NULL | 成交日期 | |
| match_time | TIME | NOT NULL | 成交时间 | |

**索引:**
- `idx_order` — order_id
- `idx_cust_date` — (cust_code, match_date)

---

## 6. 证券信息表 (stock_info) — 静态数据

存储可交易证券的基本信息。数据来自 附件1-公共数据.xlsx 的"证券信息"表。

| 字段 | 类型 | 约束 | 说明 | 格式规则 |
|------|------|------|------|----------|
| market | CHAR(1) | NOT NULL | 市场 | `0`=深交所, `1`=上交所 |
| stk_code | VARCHAR(6) | PK | 证券代码 | 6位数字 |
| stk_name | VARCHAR(20) | NOT NULL | 证券名称 | |
| stk_cls | VARCHAR(2) | NOT NULL | 证券类别 | `S0`=股票 |
| stamp_tax_rate | DECIMAL(6,4) | NOT NULL | 印花税率 | 当前为 0.0010 |

**静态数据:**

| market | stk_code | stk_name | stk_cls | stamp_tax_rate |
|--------|----------|----------|---------|----------------|
| 0 (深交所) | 000001 | 平安银行 | S0 | 0.0010 |
| 0 (深交所) | 000651 | 格力电器 | S0 | 0.0010 |
| 0 (深交所) | 000858 | 五粮液 | S0 | 0.0010 |
| 1 (上交所) | 600446 | 金证股份 | S0 | 0.0010 |
| 1 (上交所) | 600900 | 长江电力 | S0 | 0.0010 |
| 1 (上交所) | 601857 | 中国石油 | S0 | 0.0010 |

---

## 7. 行情信息表 (market_quote) — 静态数据

存储证券的实时行情快照。数据来自 附件1-公共数据.xlsx 的"行情信息"表。

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| stk_code | VARCHAR(6) | PK, FK → stock_info | 证券代码 |
| current_price | DECIMAL(10,3) | NOT NULL | 当前价 |
| prev_close | DECIMAL(10,3) | NOT NULL | 昨收价 |
| limit_up | DECIMAL(10,3) | NOT NULL | 涨停价 |
| limit_down | DECIMAL(10,3) | NOT NULL | 跌停价 |

**静态数据:**

| stk_code | stk_name | current_price | prev_close | limit_up | limit_down |
|----------|----------|---------------|------------|----------|------------|
| 000001 | 平安银行 | 9.810 | 9.670 | 10.640 | 8.700 |
| 000651 | 格力电器 | 36.980 | 36.140 | 39.750 | 32.530 |
| 000858 | 五粮液 | 136.150 | 133.590 | 146.950 | 120.230 |
| 600446 | 金证股份 | 12.850 | 12.310 | 13.540 | 11.080 |
| 600900 | 长江电力 | 25.200 | 24.640 | 27.100 | 22.180 |
| 601857 | 中国石油 | 8.650 | 8.280 | 9.110 | 7.450 |

**价格限制规则:**
- 委托价格必须满足: `limit_down <= order_price <= limit_up`

---

## 8. 佣金配置表 (commission_cfg) — 静态数据

按账户类别和市场配置佣金费率。数据来自 附件1-公共数据.xlsx 的"佣金信息"表。

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| cuacct_cls | CHAR(1) | PK (联合) | 账户类别 |
| market | CHAR(1) | PK (联合) | 市场 |
| stk_cls | VARCHAR(2) | PK (联合) | 证券类别 |
| comm_rate | DECIMAL(6,4) | NOT NULL | 佣金费率 |

**静态数据:**

| cuacct_cls | 账户类别 | market | 市场 | comm_rate | 佣金费率 |
|------------|---------|--------|------|-----------|---------|
| 0 | 散户 | 0/1 | 深交所/上交所 | 0.0010 | 万分之十 |
| 1 | 中户 | 0/1 | 深交所/上交所 | 0.0008 | 万分之八 |
| 2 | 大户 | 0/1 | 深交所/上交所 | 0.0006 | 万分之六 |
| 3 | 机构 | 0/1 | 深交所/上交所 | 0.0003 | 万分之三 |

---

## 9. 字典项表 (dict_item) — 静态数据

存储系统中所有枚举类型的代码-名称映射。数据来自 附件1-公共数据.xlsx 的"字典项"表。

| 字段 | 类型 | 约束 | 说明 |
|------|------|------|------|
| dict_id | VARCHAR(20) | PK (联合) | 字典类别 |
| item_code | VARCHAR(20) | PK (联合) | 项代码 |
| item_name | VARCHAR(50) | NOT NULL | 项显示名称 |

**字典类别及枚举项:**

| dict_id | item_code | item_name |
|---------|-----------|-----------|
| MARKET | 0 | 深交所 |
| MARKET | 1 | 上交所 |
| CURRENCY | 0 | 人民币 |
| CURRENCY | 1 | 港币 |
| CURRENCY | 2 | 美元 |
| CUACCT_CLS | 0 | 散户 |
| CUACCT_CLS | 1 | 中户 |
| CUACCT_CLS | 2 | 大户 |
| CUACCT_CLS | 3 | 机构 |
| CUACCT_STATUS | 0 | 正常 |
| CUACCT_STATUS | 1 | 冻结 |
| CUACCT_STATUS | 8 | 异常 |
| CUACCT_STATUS | 9 | 注销 |
| ID_TYPE | 00 | 身份证 |
| ID_TYPE | 01 | 护照 |
| ID_TYPE | 02 | 军官证 |
| TRD_ID | B | 买入 |
| TRD_ID | S | 卖出 |
| ORDER_STATUS | 0 | 未报 |
| ORDER_STATUS | 1 | 正报 |
| ORDER_STATUS | 2 | 已报 |
| ORDER_STATUS | 3 | 已报待撤 |
| ORDER_STATUS | 4 | 部成待撤 |
| ORDER_STATUS | 5 | 部撤 |
| ORDER_STATUS | 6 | 已撤 |
| ORDER_STATUS | 7 | 部成 |
| ORDER_STATUS | 8 | 已成 |
| ORDER_STATUS | 9 | 废单 |
| ORDER_STATUS | A | 待报 |
| IS_WITHDRAW | F | 正常 |
| IS_WITHDRAW | T | 已撤 |
| STK_CLS | S0 | 股票 |

---

## 表关系

```
customer (1) ──→ (1) fund_account
fund_account (1) ──→ (N) stock_position
fund_account (1) ──→ (N) order_info
order_info (1) ──→ (N) match_info
stock_info (1) ──→ (1) market_quote
stock_info (1) ──→ (N) stock_position (逻辑关联, 无物理外键)
commission_cfg ← 按 (cuacct_cls, market, stk_cls) 查找费率
dict_item ← 按 dict_id + item_code 翻译代码为名称
```

## 代码格式速查

| 类型 | 格式 | 示例 |
|------|------|------|
| 客户代码 | C + 6位序号 | C000001 |
| 资金账户 | F + 6位序号 | F000001 |
| 上海股东账户 | A + 9位数字 | A100000001 |
| 深圳股东账户 | 0 + 9位数字 | 0100000001 |
| 委托编号 | YYYYMMDD + 4位序号 | 202604160001 |
| 成交编号 | YYYYMMDD + 4位序号 | 202604160001 |
| 证券代码 | 6位数字 | 000001, 600446 |
