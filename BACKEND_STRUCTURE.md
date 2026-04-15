# SecuriX — Backend Structure

## Database Overview

- **RDBMS:** MySQL 8.0
- **Total Tables:** 9 (5 business + 4 static/config)
- **Character Set:** utf8mb4
- **Collation:** utf8mb4_unicode_ci
- **Engine:** InnoDB

## Table Definitions

### 1. customer (客户信息表)

**Type:** Business table — writable

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| cust_code | VARCHAR(10) | PRIMARY KEY | Customer code: C + 6-digit sequence (C000001) |
| cust_name | VARCHAR(50) | NOT NULL | Customer name |
| id_type | CHAR(2) | NOT NULL | ID type: 00=身份证, 01=护照, 02=军官证 |
| id_no | VARCHAR(20) | NOT NULL | ID number |
| cuacct_cls | CHAR(1) | NOT NULL | Account class: 0=散户, 1=中户, 2=大户, 3=机构 |
| sh_acct | VARCHAR(10) | NOT NULL, UNIQUE | Shanghai securities account (A + 9 digits) |
| sz_acct | VARCHAR(10) | NOT NULL, UNIQUE | Shenzhen securities account (0 + 9 digits) |
| create_date | DATE | NOT NULL | Account opening date |

**Indexes:**
- `PRIMARY KEY (cust_code)`
- `UNIQUE INDEX idx_sh_acct (sh_acct)`
- `UNIQUE INDEX idx_sz_acct (sz_acct)`
- `UNIQUE INDEX idx_id_no (id_type, id_no)`

---

### 2. fund_account (资金账户表)

**Type:** Business table — writable

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| fund_acct | VARCHAR(10) | PRIMARY KEY | Fund account: F + 6-digit sequence (F000001) |
| cust_code | VARCHAR(10) | NOT NULL, FK → customer | Customer code |
| cuacct_cls | CHAR(1) | NOT NULL | Account class |
| currency | CHAR(1) | NOT NULL, DEFAULT '0' | Currency: 0=RMB |
| balance | DECIMAL(18,2) | NOT NULL, DEFAULT 0 | Total balance |
| available_bal | DECIMAL(18,2) | NOT NULL, DEFAULT 0 | Available balance |
| frozen_amt | DECIMAL(18,2) | NOT NULL, DEFAULT 0 | Frozen amount |
| cuacct_status | CHAR(1) | NOT NULL, DEFAULT '0' | Status: 0=正常, 1=冻结, 8=异常, 9=注销 |

**Business Rule:** `balance = available_bal + frozen_amt` (enforced by service layer)

---

### 3. stock_position (证券持仓表)

**Type:** Business table — writable

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| position_id | BIGINT | PRIMARY KEY, AUTO_INCREMENT | Position sequence |
| fund_acct | VARCHAR(10) | NOT NULL, FK → fund_account | Fund account |
| market | CHAR(1) | NOT NULL | Market: 0=深交所, 1=上交所 |
| stk_code | VARCHAR(6) | NOT NULL | Stock code |
| stk_name | VARCHAR(20) | NOT NULL | Stock name |
| total_qty | INT | NOT NULL, DEFAULT 0 | Total quantity |
| available_qty | INT | NOT NULL, DEFAULT 0 | Available quantity |
| frozen_qty | INT | NOT NULL, DEFAULT 0 | Frozen quantity |

**Indexes:**
- `UNIQUE INDEX idx_fund_stk (fund_acct, stk_code)`

**Business Rule:** `total_qty = available_qty + frozen_qty` (enforced by service layer)

---

### 4. order_info (委托信息表)

**Type:** Business table — writable

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| order_id | VARCHAR(16) | PRIMARY KEY | Order ID: YYYYMMDD + 4-digit seq |
| cust_code | VARCHAR(10) | NOT NULL | Customer code |
| fund_acct | VARCHAR(10) | NOT NULL, FK → fund_account | Fund account |
| stkex_acct | VARCHAR(10) | NOT NULL | Securities account used (SH or SZ) |
| market | CHAR(1) | NOT NULL | Market |
| stk_code | VARCHAR(6) | NOT NULL | Stock code |
| stk_name | VARCHAR(20) | NOT NULL | Stock name |
| trd_id | CHAR(1) | NOT NULL | Direction: B=buy, S=sell |
| order_price | DECIMAL(10,3) | NOT NULL | Order price |
| order_qty | INT | NOT NULL | Order quantity |
| order_amt | DECIMAL(18,2) | NOT NULL | Order amount = price × qty |
| order_frozen_amt | DECIMAL(18,2) | NOT NULL, DEFAULT 0 | Frozen amount for this order |
| commission | DECIMAL(18,4) | NOT NULL, DEFAULT 0 | Estimated commission |
| stamp_tax | DECIMAL(18,4) | NOT NULL, DEFAULT 0 | Estimated stamp tax |
| total_fee | DECIMAL(18,2) | NOT NULL, DEFAULT 0 | Estimated total fee |
| matched_qty | INT | NOT NULL, DEFAULT 0 | Matched quantity |
| matched_amt | DECIMAL(18,2) | NOT NULL, DEFAULT 0 | Matched amount |
| order_status | CHAR(1) | NOT NULL | Status: 2=已报, 5=部撤, 6=已撤, 7=部成, 8=已成, 9=废单 |
| is_withdraw | CHAR(1) | NOT NULL, DEFAULT 'F' | Withdraw flag: F=normal, T=withdrawn |
| order_date | DATE | NOT NULL | Order date |
| order_time | TIME | NOT NULL | Order time |

**Indexes:**
- `INDEX idx_cust_date (cust_code, order_date)`
- `INDEX idx_fund_date (fund_acct, order_date)`

---

### 5. match_info (成交信息表)

**Type:** Business table — writable

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| match_id | VARCHAR(16) | PRIMARY KEY | Match ID: YYYYMMDD + 4-digit seq |
| order_id | VARCHAR(16) | NOT NULL, FK → order_info | Related order ID |
| cust_code | VARCHAR(10) | NOT NULL | Customer code |
| fund_acct | VARCHAR(10) | NOT NULL | Fund account |
| market | CHAR(1) | NOT NULL | Market |
| stk_code | VARCHAR(6) | NOT NULL | Stock code |
| stk_name | VARCHAR(20) | NOT NULL | Stock name |
| trd_id | CHAR(1) | NOT NULL | Direction |
| match_price | DECIMAL(10,3) | NOT NULL | Match price |
| match_qty | INT | NOT NULL | Match quantity |
| match_amt | DECIMAL(18,2) | NOT NULL | Match amount = price × qty |
| actual_commission | DECIMAL(18,4) | NOT NULL, DEFAULT 0 | Actual commission |
| actual_stamp_tax | DECIMAL(18,4) | NOT NULL, DEFAULT 0 | Actual stamp tax |
| actual_total_fee | DECIMAL(18,2) | NOT NULL, DEFAULT 0 | Actual total fee |
| match_date | DATE | NOT NULL | Match date |
| match_time | TIME | NOT NULL | Match time |

**Indexes:**
- `INDEX idx_order (order_id)`
- `INDEX idx_cust_date (cust_code, match_date)`

---

### 6. stock_info (证券信息表 — 静态)

**Type:** Static / reference — read-only after init

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| market | CHAR(1) | NOT NULL | Market: 0=深交所, 1=上交所 |
| stk_code | VARCHAR(6) | PRIMARY KEY | Stock code |
| stk_name | VARCHAR(20) | NOT NULL | Stock name |
| stk_cls | VARCHAR(2) | NOT NULL | Stock class: S0=stock |
| stamp_tax_rate | DECIMAL(6,4) | NOT NULL | Stamp tax rate |

**Initial Data:**

| market | stk_code | stk_name | stk_cls | stamp_tax_rate |
|--------|----------|----------|---------|---------------|
| 0 | 000001 | 平安银行 | S0 | 0.0010 |
| 0 | 000651 | 格力电器 | S0 | 0.0010 |
| 0 | 000858 | 五粮液 | S0 | 0.0010 |
| 1 | 600446 | 金证股份 | S0 | 0.0010 |
| 1 | 600900 | 长江电力 | S0 | 0.0010 |
| 1 | 601857 | 中国石油 | S0 | 0.0010 |

---

### 7. market_quote (行情信息表 — 静态)

**Type:** Static / reference — read-only after init

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| stk_code | VARCHAR(6) | PRIMARY KEY, FK → stock_info | Stock code |
| current_price | DECIMAL(10,3) | NOT NULL | Current price |
| prev_close | DECIMAL(10,3) | NOT NULL | Previous close |
| limit_up | DECIMAL(10,3) | NOT NULL | Limit up price |
| limit_down | DECIMAL(10,3) | NOT NULL | Limit down price |

**Initial Data:**

| stk_code | current_price | prev_close | limit_up | limit_down |
|----------|--------------|------------|----------|------------|
| 000001 | 9.810 | 9.670 | 10.640 | 8.700 |
| 000651 | 36.980 | 36.140 | 39.750 | 32.530 |
| 000858 | 136.150 | 133.590 | 146.950 | 120.230 |
| 600446 | 12.850 | 12.310 | 13.540 | 11.080 |
| 600900 | 25.200 | 24.640 | 27.100 | 22.180 |
| 601857 | 8.650 | 8.280 | 9.110 | 7.450 |

---

### 8. commission_cfg (佣金配置表 — 静态)

**Type:** Static / reference — read-only after init

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| cuacct_cls | CHAR(1) | NOT NULL, PK part | Account class |
| market | CHAR(1) | NOT NULL, PK part | Market |
| stk_cls | VARCHAR(2) | NOT NULL, PK part | Stock class |
| comm_rate | DECIMAL(6,4) | NOT NULL | Commission rate |

**Primary Key:** `(cuacct_cls, market, stk_cls)`

**Initial Data:**

| cuacct_cls | market | stk_cls | comm_rate |
|------------|--------|---------|-----------|
| 0 | 0 | S0 | 0.0010 |
| 0 | 1 | S0 | 0.0010 |
| 1 | 0 | S0 | 0.0008 |
| 1 | 1 | S0 | 0.0008 |
| 2 | 0 | S0 | 0.0006 |
| 2 | 1 | S0 | 0.0006 |
| 3 | 0 | S0 | 0.0003 |
| 3 | 1 | S0 | 0.0003 |

---

### 9. dict_item (字典项表 — 静态)

**Type:** Static / reference — read-only after init

| Column | Type | Constraints | Description |
|--------|------|-------------|-------------|
| dict_id | VARCHAR(20) | NOT NULL, PK part | Dictionary category |
| item_code | VARCHAR(20) | NOT NULL, PK part | Item code |
| item_name | VARCHAR(50) | NOT NULL | Item display name |

**Primary Key:** `(dict_id, item_code)`

**Initial Data:** 32 rows covering MARKET, CURRENCY, CUACCT_CLS, CUACCT_STATUS, ID_TYPE, TRD_ID, ORDER_STATUS, IS_WITHDRAW, STK_CLS dictionaries.

---

## Entity Relationships

```
customer (1) ──── (1) fund_account
                       ├── (N) stock_position
                       └── (N) order_info ── (N) match_info

stock_info (1) ──── (1) market_quote  (logical, no FK)
commission_cfg — referenced by (cuacct_cls, market, stk_cls)
dict_item — lookup table for all code-to-name translations
```

## Docker Initialization

The database is initialized automatically when the MySQL container starts for the first time:

```yaml
# docker-compose.yml
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: securix123
      MYSQL_DATABASE: securix
    ports:
      - "3306:3306"
    volumes:
      - ./sql/init.sql:/docker-entrypoint-initdb.d/init.sql
      - mysql_data:/var/lib/mysql

volumes:
  mysql_data:
```

The `sql/init.sql` script contains:
1. `CREATE TABLE` statements for all 9 tables
2. `INSERT` statements for all static/initial data
3. Index creation statements

Spring Boot connects to the containerized MySQL via:

```yaml
# application.yml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/securix?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai
    username: root
    password: securix123
    driver-class-name: com.mysql.cj.jdbc.Driver
```
