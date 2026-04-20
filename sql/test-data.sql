-- SecuriX 教学演示测试数据脚本
-- 用途: 录入3个客户、3笔委托、1笔撤单、5笔成交
-- 数据格式来源: 附件3-测试用例.xlsx
-- 执行方式: docker exec -i securix-mysql-1 mysql -uroot -psecurix123 securix < sql/test-data.sql

SET NAMES utf8mb4;
SET CHARACTER_SET_CLIENT = utf8mb4;
SET CHARACTER_SET_CONNECTION = utf8mb4;

USE securix;

-- ============================================
-- 1. 新增3个客户 (C000005~C000007)
-- ============================================

INSERT INTO customer (cust_code, cust_name, id_type, id_no, cuacct_cls, sh_acct, sz_acct, create_date) VALUES
('C000005', '孙七', '00', '320101199501015678', '0', 'A100000005', '0100000005', '2025-05-01'),
('C000006', '周八', '00', '440101199308096789', '1', 'A100000006', '0100000006', '2025-05-05'),
('C000007', '吴九', '00', '500101199612127890', '2', 'A100000007', '0100000007', '2025-05-10');

-- 资金账户
INSERT INTO fund_account (fund_acct, cust_code, cuacct_cls, balance, available_bal, frozen_amt) VALUES
('F000005', 'C000005', '0', 80000.00, 80000.00, 0.00),
('F000006', 'C000006', '1', 200000.00, 200000.00, 0.00),
('F000007', 'C000007', '2', 600000.00, 600000.00, 0.00);

-- 初始持仓
-- 孙七 (散户): 600446=500, 000651=300
INSERT INTO stock_position (fund_acct, market, stk_code, stk_name, total_qty, available_qty, frozen_qty) VALUES
('F000005', '1', '600446', '金证股份', 500, 500, 0),
('F000005', '0', '000651', '格力电器', 300, 300, 0);

-- 周八 (中户): 600900=3000, 000858=1000
INSERT INTO stock_position (fund_acct, market, stk_code, stk_name, total_qty, available_qty, frozen_qty) VALUES
('F000006', '1', '600900', '长江电力', 3000, 3000, 0),
('F000006', '0', '000858', '五粮液', 1000, 1000, 0);

-- 吴九 (大户): 601857=50000, 000001=20000
INSERT INTO stock_position (fund_acct, market, stk_code, stk_name, total_qty, available_qty, frozen_qty) VALUES
('F000007', '1', '601857', '中国石油', 50000, 50000, 0),
('F000007', '0', '000001', '平安银行', 20000, 20000, 0);

-- ============================================
-- 2. 3笔委托单
-- ============================================

-- 委托1: 孙七 买入 600446(金证股份) 100股 @ 12.850
-- 委托金额 = 12.850 * 100 = 1285.00
-- 佣金 = 1285.00 * 0.0010 = 1.2850 (散户费率0.1%)
-- 印花税 = 0 (买入不收)
-- 冻结资金 = 1285.00 + 1.29 = 1286.29
INSERT INTO order_info (order_id, cust_code, fund_acct, stkex_acct, market, stk_code, stk_name, trd_id,
    order_price, order_qty, order_amt, order_frozen_amt, commission, stamp_tax, total_fee,
    matched_qty, matched_amt, order_status, is_withdraw, order_date, order_time) VALUES
('202505200001', 'C000005', 'F000005', 'A100000005', '1', '600446', '金证股份', 'B',
    12.850, 100, 1285.00, 1286.29, 1.2850, 0.0000, 1.29,
    0, 0.00, '8', 'F', '2025-05-20', '09:35:00');

-- 委托2: 周八 卖出 000858(五粮液) 200股 @ 136.150
-- 委托金额 = 136.150 * 200 = 27230.00
-- 佣金 = 27230.00 * 0.0008 = 21.7840 (中户费率0.08%)
-- 印花税 = 27230.00 * 0.001 = 27.2300 (卖出收0.1%)
-- 总费用 = 21.78 + 27.23 = 49.01
-- 冻结持仓 = 200
INSERT INTO order_info (order_id, cust_code, fund_acct, stkex_acct, market, stk_code, stk_name, trd_id,
    order_price, order_qty, order_amt, order_frozen_amt, commission, stamp_tax, total_fee,
    matched_qty, matched_amt, order_status, is_withdraw, order_date, order_time) VALUES
('202505200002', 'C000006', 'F000006', '0100000006', '0', '000858', '五粮液', 'S',
    136.150, 200, 27230.00, 0.00, 21.7840, 27.2300, 49.01,
    0, 0.00, '8', 'F', '2025-05-20', '09:40:00');

-- 委托3: 吴九 买入 600900(长江电力) 5000股 @ 25.200 (这笔后续要撤单)
-- 委托金额 = 25.200 * 5000 = 126000.00
-- 佣金 = 126000.00 * 0.0006 = 75.6000 (大户费率0.06%)
-- 印花税 = 0 (买入)
-- 冻结资金 = 126000.00 + 75.60 = 126075.60
INSERT INTO order_info (order_id, cust_code, fund_acct, stkex_acct, market, stk_code, stk_name, trd_id,
    order_price, order_qty, order_amt, order_frozen_amt, commission, stamp_tax, total_fee,
    matched_qty, matched_amt, order_status, is_withdraw, order_date, order_time) VALUES
('202505200003', 'C000007', 'F000007', 'A100000007', '1', '600900', '长江电力', 'B',
    25.200, 5000, 126000.00, 126075.60, 75.6000, 0.0000, 75.60,
    0, 0.00, '2', 'F', '2025-05-20', '09:45:00');

-- 对应更新资金冻结 (模拟下单时的资金冻结)
UPDATE fund_account SET available_bal = available_bal - 1286.29, frozen_amt = frozen_amt + 1286.29 WHERE fund_acct = 'F000005';
UPDATE fund_account SET available_bal = available_bal - 200, frozen_amt = frozen_amt + 200, available_bal = available_bal WHERE fund_acct = 'F000006'; -- 卖出冻结持仓
UPDATE stock_position SET available_qty = available_qty - 200, frozen_qty = frozen_qty + 200 WHERE fund_acct = 'F000006' AND stk_code = '000858';
UPDATE fund_account SET available_bal = available_bal - 126075.60, frozen_amt = frozen_amt + 126075.60 WHERE fund_acct = 'F000007';

-- ============================================
-- 3. 1笔撤单 (撤掉委托3: 吴九买入长江电力)
-- ============================================

-- 撤单: 更新委托状态为6(已撤), is_withdraw=T
UPDATE order_info SET order_status = '6', is_withdraw = 'T' WHERE order_id = '202505200003';

-- 退回冻结资金
UPDATE fund_account SET available_bal = available_bal + 126075.60, frozen_amt = frozen_amt - 126075.60 WHERE fund_acct = 'F000007';

-- ============================================
-- 4. 5笔成交记录
-- ============================================

-- 成交1: 孙七买入600446, 100股全部成交 @ 12.850
-- 成交金额 = 1285.00, 佣金 = 1.2850, 印花税 = 0
INSERT INTO match_info (match_id, order_id, cust_code, fund_acct, market, stk_code, stk_name, trd_id,
    match_price, match_qty, match_amt, actual_commission, actual_stamp_tax, actual_total_fee,
    match_date, match_time) VALUES
('202505200001', '202505200001', 'C000005', 'F000005', '1', '600446', '金证股份', 'B',
    12.850, 100, 1285.00, 1.2850, 0.0000, 1.29, '2025-05-20', '09:35:30');

-- 更新委托1为已成
UPDATE order_info SET matched_qty = 100, matched_amt = 1285.00, order_status = '8' WHERE order_id = '202505200001';

-- 更新资金: 扣除冻结资金, 实际扣款
UPDATE fund_account SET frozen_amt = frozen_amt - 1286.29, balance = balance - 1286.29 WHERE fund_acct = 'F000005';

-- 增加持仓
INSERT INTO stock_position (fund_acct, market, stk_code, stk_name, total_qty, available_qty, frozen_qty) VALUES
('F000005', '1', '600446', '金证股份', 100, 100, 0)
ON DUPLICATE KEY UPDATE total_qty = total_qty + 100, available_qty = available_qty + 100;

-- 成交2: 周八卖出000858, 分两次成交 (部成)
-- 成交2a: 100股 @ 136.150
INSERT INTO match_info (match_id, order_id, cust_code, fund_acct, market, stk_code, stk_name, trd_id,
    match_price, match_qty, match_amt, actual_commission, actual_stamp_tax, actual_total_fee,
    match_date, match_time) VALUES
('202505200002', '202505200002', 'C000006', 'F000006', '0', '000858', '五粮液', 'S',
    136.150, 100, 13615.00, 10.8920, 13.6150, 24.51, '2025-05-20', '09:41:00');

-- 更新委托2: 部成
UPDATE order_info SET matched_qty = 100, matched_amt = 13615.00, order_status = '7' WHERE order_id = '202505200002';

-- 卖出成交: 扣减冻结持仓, 增加可用资金
UPDATE stock_position SET frozen_qty = frozen_qty - 100, total_qty = total_qty - 100 WHERE fund_acct = 'F000006' AND stk_code = '000858';
UPDATE fund_account SET balance = balance + 13615.00 - 24.51, available_bal = available_bal + 13615.00 - 24.51 WHERE fund_acct = 'F000006';

-- 成交2b: 剩余100股 @ 136.200
INSERT INTO match_info (match_id, order_id, cust_code, fund_acct, market, stk_code, stk_name, trd_id,
    match_price, match_qty, match_amt, actual_commission, actual_stamp_tax, actual_total_fee,
    match_date, match_time) VALUES
('202505200003', '202505200002', 'C000006', 'F000006', '0', '000858', '五粮液', 'S',
    136.200, 100, 13620.00, 10.8960, 13.6200, 24.52, '2025-05-20', '09:42:00');

-- 更新委托2: 全部成交
UPDATE order_info SET matched_qty = 200, matched_amt = 27235.00, order_status = '8' WHERE order_id = '202505200002';

-- 卖出成交: 扣减冻结持仓, 增加可用资金
UPDATE stock_position SET frozen_qty = frozen_qty - 100, total_qty = total_qty - 100 WHERE fund_acct = 'F000006' AND stk_code = '000858';
UPDATE fund_account SET balance = balance + 13620.00 - 24.52, available_bal = available_bal + 13620.00 - 24.52 WHERE fund_acct = 'F000006';

-- 成交3: 张三(C000001) 买入 000001(平安银行) 1000股 @ 9.810
-- 委托金额 = 9.810 * 1000 = 9810.00
-- 佣金 = 9810.00 * 0.0010 = 9.8100 (散户)
-- 印花税 = 0 (买入)
-- 冻结 = 9819.81
INSERT INTO order_info (order_id, cust_code, fund_acct, stkex_acct, market, stk_code, stk_name, trd_id,
    order_price, order_qty, order_amt, order_frozen_amt, commission, stamp_tax, total_fee,
    matched_qty, matched_amt, order_status, is_withdraw, order_date, order_time) VALUES
('202505200004', 'C000001', 'F000001', 'A100000001', '0', '000001', '平安银行', 'B',
    9.810, 1000, 9810.00, 9819.81, 9.8100, 0.0000, 9.81,
    1000, 9810.00, '8', 'F', '2025-05-20', '10:00:00');

INSERT INTO match_info (match_id, order_id, cust_code, fund_acct, market, stk_code, stk_name, trd_id,
    match_price, match_qty, match_amt, actual_commission, actual_stamp_tax, actual_total_fee,
    match_date, match_time) VALUES
('202505200004', '202505200004', 'C000001', 'F000001', '0', '000001', '平安银行', 'B',
    9.810, 1000, 9810.00, 9.8100, 0.0000, 9.81, '2025-05-20', '10:00:30');

-- 更新张三资金和持仓
UPDATE fund_account SET balance = balance - 9819.81, available_bal = available_bal - 9819.81 WHERE fund_acct = 'F000001';
UPDATE stock_position SET total_qty = total_qty + 1000, available_qty = available_qty + 1000 WHERE fund_acct = 'F000001' AND stk_code = '000001';

-- 成交4: 李四(C000002) 卖出 600900(长江电力) 1000股 @ 25.200
-- 委托金额 = 25.200 * 1000 = 25200.00
-- 佣金 = 25200.00 * 0.0008 = 20.1600 (中户)
-- 印花税 = 25200.00 * 0.001 = 25.2000
-- 总费用 = 45.36
INSERT INTO order_info (order_id, cust_code, fund_acct, stkex_acct, market, stk_code, stk_name, trd_id,
    order_price, order_qty, order_amt, order_frozen_amt, commission, stamp_tax, total_fee,
    matched_qty, matched_amt, order_status, is_withdraw, order_date, order_time) VALUES
('202505200005', 'C000002', 'F000002', 'A100000002', '1', '600900', '长江电力', 'S',
    25.200, 1000, 25200.00, 0.00, 20.1600, 25.2000, 45.36,
    1000, 25200.00, '8', 'F', '2025-05-20', '10:15:00');

INSERT INTO match_info (match_id, order_id, cust_code, fund_acct, market, stk_code, stk_name, trd_id,
    match_price, match_qty, match_amt, actual_commission, actual_stamp_tax, actual_total_fee,
    match_date, match_time) VALUES
('202505200005', '202505200005', 'C000002', 'F000002', '1', '600900', '长江电力', 'S',
    25.200, 1000, 25200.00, 20.1600, 25.2000, 45.36, '2025-05-20', '10:15:30');

-- 更新李四资金和持仓
UPDATE stock_position SET total_qty = total_qty - 1000, available_qty = available_qty - 1000 WHERE fund_acct = 'F000002' AND stk_code = '600900';
UPDATE fund_account SET balance = balance + 25200.00 - 45.36, available_bal = available_bal + 25200.00 - 45.36 WHERE fund_acct = 'F000002';

-- ============================================
-- 验证数据
-- ============================================
SELECT '=== 新增客户 ===' AS '';
SELECT cust_code, cust_name, cuacct_cls FROM customer WHERE cust_code >= 'C000005';

SELECT '=== 委托记录 ===' AS '';
SELECT order_id, cust_code, stk_code, stk_name, trd_id, order_qty, order_status, is_withdraw FROM order_info;

SELECT '=== 成交记录 ===' AS '';
SELECT match_id, order_id, cust_code, stk_code, trd_id, match_qty, match_price, match_amt FROM match_info;

SELECT '=== 资金状态 ===' AS '';
SELECT fund_acct, cust_code, balance, available_bal, frozen_amt FROM fund_account;
