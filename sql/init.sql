-- SecuriX Database Initialization Script
-- MySQL 8.0
-- 数据格式来源: 附件1-公共数据.xlsx

SET NAMES utf8mb4;
SET CHARACTER_SET_CLIENT = utf8mb4;
SET CHARACTER_SET_CONNECTION = utf8mb4;
SET CHARACTER_SET_RESULTS = utf8mb4;

CREATE DATABASE IF NOT EXISTS securix DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE securix;

-- ============================================
-- 1. 客户信息表
-- ============================================
CREATE TABLE customer (
    cust_code VARCHAR(10) PRIMARY KEY COMMENT '客户代码: C + 6位序号',
    cust_name VARCHAR(50) NOT NULL COMMENT '客户姓名',
    id_type CHAR(2) NOT NULL COMMENT '证件类型: 00=身份证, 01=护照, 02=军官证',
    id_no VARCHAR(20) NOT NULL COMMENT '证件号码',
    cuacct_cls CHAR(1) NOT NULL COMMENT '账户类别: 0=散户, 1=中户, 2=大户, 3=机构',
    sh_acct VARCHAR(10) NOT NULL COMMENT '上海股东账户 (A + 9位)',
    sz_acct VARCHAR(10) NOT NULL COMMENT '深圳股东账户 (0 + 9位)',
    create_date DATE NOT NULL COMMENT '开户日期',
    UNIQUE INDEX idx_sh_acct (sh_acct),
    UNIQUE INDEX idx_sz_acct (sz_acct),
    UNIQUE INDEX idx_id_no (id_type, id_no)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='客户信息表';

-- ============================================
-- 2. 资金账户表
-- ============================================
CREATE TABLE fund_account (
    fund_acct VARCHAR(10) PRIMARY KEY COMMENT '资金账户: F + 6位序号',
    cust_code VARCHAR(10) NOT NULL COMMENT '客户代码',
    cuacct_cls CHAR(1) NOT NULL COMMENT '账户类别',
    currency CHAR(1) NOT NULL DEFAULT '0' COMMENT '币种: 0=人民币, 1=港币, 2=美元',
    balance DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '总余额',
    available_bal DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '可用余额',
    frozen_amt DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '冻结金额',
    cuacct_status CHAR(1) NOT NULL DEFAULT '0' COMMENT '状态: 0=正常, 1=冻结, 8=异常, 9=注销',
    FOREIGN KEY (cust_code) REFERENCES customer(cust_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='资金账户表';

-- ============================================
-- 3. 证券持仓表
-- ============================================
CREATE TABLE stock_position (
    position_id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '持仓序号',
    fund_acct VARCHAR(10) NOT NULL COMMENT '资金账户',
    market CHAR(1) NOT NULL COMMENT '市场: 0=深交所, 1=上交所',
    stk_code VARCHAR(6) NOT NULL COMMENT '证券代码',
    stk_name VARCHAR(20) NOT NULL COMMENT '证券名称',
    total_qty INT NOT NULL DEFAULT 0 COMMENT '总数量',
    available_qty INT NOT NULL DEFAULT 0 COMMENT '可用数量',
    frozen_qty INT NOT NULL DEFAULT 0 COMMENT '冻结数量',
    UNIQUE INDEX idx_fund_stk (fund_acct, stk_code),
    FOREIGN KEY (fund_acct) REFERENCES fund_account(fund_acct)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='证券持仓表';

-- ============================================
-- 4. 委托信息表
-- ============================================
CREATE TABLE order_info (
    order_id VARCHAR(16) PRIMARY KEY COMMENT '委托编号: YYYYMMDD + 4位序号',
    cust_code VARCHAR(10) NOT NULL COMMENT '客户代码',
    fund_acct VARCHAR(10) NOT NULL COMMENT '资金账户',
    stkex_acct VARCHAR(10) NOT NULL COMMENT '使用的股东账户',
    market CHAR(1) NOT NULL COMMENT '市场',
    stk_code VARCHAR(6) NOT NULL COMMENT '证券代码',
    stk_name VARCHAR(20) NOT NULL COMMENT '证券名称',
    trd_id CHAR(1) NOT NULL COMMENT '方向: B=买入, S=卖出',
    order_price DECIMAL(10,3) NOT NULL COMMENT '委托价格',
    order_qty INT NOT NULL COMMENT '委托数量',
    order_amt DECIMAL(18,2) NOT NULL COMMENT '委托金额 = 价格 x 数量',
    order_frozen_amt DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '委托冻结金额',
    commission DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '预估佣金',
    stamp_tax DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '预估印花税',
    total_fee DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '预估总费用',
    matched_qty INT NOT NULL DEFAULT 0 COMMENT '已成交数量',
    matched_amt DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '已成交金额',
    order_status CHAR(1) NOT NULL COMMENT '状态: 0=未报, 1=正报, 2=已报, 3=已报待撤, 4=部成待撤, 5=部撤, 6=已撤, 7=部成, 8=已成, 9=废单, A=待报',
    is_withdraw CHAR(1) NOT NULL DEFAULT 'F' COMMENT '撤单标志: F=正常, T=已撤',
    order_date DATE NOT NULL COMMENT '委托日期',
    order_time TIME NOT NULL COMMENT '委托时间',
    INDEX idx_cust_date (cust_code, order_date),
    INDEX idx_fund_date (fund_acct, order_date),
    FOREIGN KEY (fund_acct) REFERENCES fund_account(fund_acct)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='委托信息表';

-- ============================================
-- 5. 成交信息表
-- ============================================
CREATE TABLE match_info (
    match_id VARCHAR(16) PRIMARY KEY COMMENT '成交编号: YYYYMMDD + 4位序号',
    order_id VARCHAR(16) NOT NULL COMMENT '关联委托编号',
    cust_code VARCHAR(10) NOT NULL COMMENT '客户代码',
    fund_acct VARCHAR(10) NOT NULL COMMENT '资金账户',
    market CHAR(1) NOT NULL COMMENT '市场',
    stk_code VARCHAR(6) NOT NULL COMMENT '证券代码',
    stk_name VARCHAR(20) NOT NULL COMMENT '证券名称',
    trd_id CHAR(1) NOT NULL COMMENT '方向',
    match_price DECIMAL(10,3) NOT NULL COMMENT '成交价格',
    match_qty INT NOT NULL COMMENT '成交数量',
    match_amt DECIMAL(18,2) NOT NULL COMMENT '成交金额 = 价格 x 数量',
    actual_commission DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '实际佣金',
    actual_stamp_tax DECIMAL(18,4) NOT NULL DEFAULT 0 COMMENT '实际印花税',
    actual_total_fee DECIMAL(18,2) NOT NULL DEFAULT 0 COMMENT '实际总费用',
    match_date DATE NOT NULL COMMENT '成交日期',
    match_time TIME NOT NULL COMMENT '成交时间',
    INDEX idx_order (order_id),
    INDEX idx_cust_date (cust_code, match_date),
    FOREIGN KEY (order_id) REFERENCES order_info(order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='成交信息表';

-- ============================================
-- 6. 证券信息表 (静态) — 来源: 附件1-公共数据.xlsx
-- ============================================
CREATE TABLE stock_info (
    market CHAR(1) NOT NULL COMMENT '市场: 0=深交所, 1=上交所',
    stk_code VARCHAR(6) PRIMARY KEY COMMENT '证券代码',
    stk_name VARCHAR(20) NOT NULL COMMENT '证券名称',
    stk_cls VARCHAR(2) NOT NULL COMMENT '证券类别: S0=股票',
    stamp_tax_rate DECIMAL(6,4) NOT NULL COMMENT '印花税率'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='证券信息表';

INSERT INTO stock_info (market, stk_code, stk_name, stk_cls, stamp_tax_rate) VALUES
('0', '000001', '平安银行', 'S0', 0.0010),
('0', '000651', '格力电器', 'S0', 0.0010),
('0', '000858', '五粮液', 'S0', 0.0010),
('1', '600446', '金证股份', 'S0', 0.0010),
('1', '600900', '长江电力', 'S0', 0.0010),
('1', '601857', '中国石油', 'S0', 0.0010);

-- ============================================
-- 7. 行情信息表 (静态) — 来源: 附件1-公共数据.xlsx
-- ============================================
CREATE TABLE market_quote (
    stk_code VARCHAR(6) PRIMARY KEY COMMENT '证券代码',
    current_price DECIMAL(10,3) NOT NULL COMMENT '当前价',
    prev_close DECIMAL(10,3) NOT NULL COMMENT '昨收价',
    limit_up DECIMAL(10,3) NOT NULL COMMENT '涨停价',
    limit_down DECIMAL(10,3) NOT NULL COMMENT '跌停价',
    FOREIGN KEY (stk_code) REFERENCES stock_info(stk_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='行情信息表';

INSERT INTO market_quote (stk_code, current_price, prev_close, limit_up, limit_down) VALUES
('000001', 9.810, 9.670, 10.640, 8.700),
('000651', 36.980, 36.140, 39.750, 32.530),
('000858', 136.150, 133.590, 146.950, 120.230),
('600446', 12.850, 12.310, 13.540, 11.080),
('600900', 25.200, 24.640, 27.100, 22.180),
('601857', 8.650, 8.280, 9.110, 7.450);

-- ============================================
-- 8. 佣金配置表 (静态) — 来源: 附件1-公共数据.xlsx
-- ============================================
CREATE TABLE commission_cfg (
    cuacct_cls CHAR(1) NOT NULL COMMENT '账户类别',
    market CHAR(1) NOT NULL COMMENT '市场',
    stk_cls VARCHAR(2) NOT NULL COMMENT '证券类别',
    comm_rate DECIMAL(6,4) NOT NULL COMMENT '佣金费率',
    PRIMARY KEY (cuacct_cls, market, stk_cls)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='佣金配置表';

INSERT INTO commission_cfg (cuacct_cls, market, stk_cls, comm_rate) VALUES
('0', '0', 'S0', 0.0010),
('0', '1', 'S0', 0.0010),
('1', '0', 'S0', 0.0008),
('1', '1', 'S0', 0.0008),
('2', '0', 'S0', 0.0006),
('2', '1', 'S0', 0.0006),
('3', '0', 'S0', 0.0003),
('3', '1', 'S0', 0.0003);

-- ============================================
-- 9. 字典项表 (静态) — 来源: 附件1-公共数据.xlsx
-- ============================================
CREATE TABLE dict_item (
    dict_id VARCHAR(20) NOT NULL COMMENT '字典类别',
    item_code VARCHAR(20) NOT NULL COMMENT '项代码',
    item_name VARCHAR(50) NOT NULL COMMENT '项显示名称',
    PRIMARY KEY (dict_id, item_code)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='字典项表';

INSERT INTO dict_item (dict_id, item_code, item_name) VALUES
-- 市场
('MARKET', '0', '深交所'),
('MARKET', '1', '上交所'),
-- 币种
('CURRENCY', '0', '人民币'),
('CURRENCY', '1', '港币'),
('CURRENCY', '2', '美元'),
-- 账户类别
('CUACCT_CLS', '0', '散户'),
('CUACCT_CLS', '1', '中户'),
('CUACCT_CLS', '2', '大户'),
('CUACCT_CLS', '3', '机构'),
-- 账户状态
('CUACCT_STATUS', '0', '正常'),
('CUACCT_STATUS', '1', '冻结'),
('CUACCT_STATUS', '8', '异常'),
('CUACCT_STATUS', '9', '注销'),
-- 证件类型
('ID_TYPE', '00', '身份证'),
('ID_TYPE', '01', '护照'),
('ID_TYPE', '02', '军官证'),
-- 交易方向
('TRD_ID', 'B', '买入'),
('TRD_ID', 'S', '卖出'),
-- 委托状态 (完整版)
('ORDER_STATUS', '0', '未报'),
('ORDER_STATUS', '1', '正报'),
('ORDER_STATUS', '2', '已报'),
('ORDER_STATUS', '3', '已报待撤'),
('ORDER_STATUS', '4', '部成待撤'),
('ORDER_STATUS', '5', '部撤'),
('ORDER_STATUS', '6', '已撤'),
('ORDER_STATUS', '7', '部成'),
('ORDER_STATUS', '8', '已成'),
('ORDER_STATUS', '9', '废单'),
('ORDER_STATUS', 'A', '待报'),
-- 撤单标志
('IS_WITHDRAW', 'F', '正常'),
('IS_WITHDRAW', 'T', '已撤'),
-- 证券类别
('STK_CLS', 'S0', '股票');

-- ============================================
-- 10. 测试数据 — 来源: 附件1-公共数据.xlsx 客户模板
-- ============================================

-- 4个客户 (对应4种账户类别)
INSERT INTO customer (cust_code, cust_name, id_type, id_no, cuacct_cls, sh_acct, sz_acct, create_date) VALUES
('C000001', '张三', '00', '110101199001011234', '0', 'A100000001', '0100000001', '2025-03-15'),
('C000002', '李四', '00', '310101199203052345', '1', 'A100000002', '0100000002', '2025-04-01'),
('C000003', '王五', '00', '440101198506073456', '2', 'A100000003', '0100000003', '2025-04-10'),
('C000004', '赵六', '00', '510101198812084567', '3', 'A100000004', '0100000004', '2025-04-15');

-- 资金账户 (余额来自附件1-公共数据.xlsx 客户模板)
INSERT INTO fund_account (fund_acct, cust_code, cuacct_cls, balance, available_bal, frozen_amt) VALUES
('F000001', 'C000001', '0', 50000.00, 50000.00, 0.00),
('F000002', 'C000002', '1', 100000.00, 100000.00, 0.00),
('F000003', 'C000003', '2', 500000.00, 500000.00, 0.00),
('F000004', 'C000004', '3', 1000000.00, 1000000.00, 0.00);

-- 持仓 (数量来自附件1-公共数据.xlsx 客户模板)
-- 散户 (C000001): 600446=1000, 000001=500, 000858=200
INSERT INTO stock_position (fund_acct, market, stk_code, stk_name, total_qty, available_qty, frozen_qty) VALUES
('F000001', '1', '600446', '金证股份', 1000, 1000, 0),
('F000001', '0', '000001', '平安银行', 500, 500, 0),
('F000001', '0', '000858', '五粮液', 200, 200, 0);

-- 中户 (C000002): 600446=2000, 600900=5000, 000858=2000
INSERT INTO stock_position (fund_acct, market, stk_code, stk_name, total_qty, available_qty, frozen_qty) VALUES
('F000002', '1', '600446', '金证股份', 2000, 2000, 0),
('F000002', '1', '600900', '长江电力', 5000, 5000, 0),
('F000002', '0', '000858', '五粮液', 2000, 2000, 0);

-- 大户 (C000003): 600446=20000, 600900=10000, 000858=10000
INSERT INTO stock_position (fund_acct, market, stk_code, stk_name, total_qty, available_qty, frozen_qty) VALUES
('F000003', '1', '600446', '金证股份', 20000, 20000, 0),
('F000003', '1', '600900', '长江电力', 10000, 10000, 0),
('F000003', '0', '000858', '五粮液', 10000, 10000, 0);

-- 机构 (C000004): 600446=100000, 601857=100000, 000651=100000
INSERT INTO stock_position (fund_acct, market, stk_code, stk_name, total_qty, available_qty, frozen_qty) VALUES
('F000004', '1', '600446', '金证股份', 100000, 100000, 0),
('F000004', '1', '601857', '中国石油', 100000, 100000, 0),
('F000004', '0', '000651', '格力电器', 100000, 100000, 0);
