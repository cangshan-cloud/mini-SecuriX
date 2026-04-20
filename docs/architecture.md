# SecuriX 系统架构图

---

## 1. 系统总体架构

```mermaid
graph TB
    subgraph "前端 (Vue 3 + Element Plus)"
        UI[浏览器 http://localhost:5173]
        Views["8个页面组件<br/>Dashboard / PlaceOrder / CancelOrder /<br/>MatchTrade / AccountOpening /<br/>CustomerProfile / FundPosition / OrderMatch"]
        API["6个API模块<br/>customer / order / match /<br/>query / stock / request(axios)"]
        Store["Pinia Store<br/>customer.js"]
    end

    subgraph "后端 (Spring Boot 3.2.5)"
        Controller["5个Controller<br/>CustomerController / OrderController /<br/>MatchController / QueryController / StockController"]
        Service["4个Service<br/>CustomerService / OrderService /<br/>MatchService / QueryService"]
        Mapper["6个Mapper (MyBatis)<br/>CustomerMapper / FundAccountMapper /<br/>StockPositionMapper / OrderInfoMapper /<br/>MatchInfoMapper / StockInfoMapper + ..."]
        Common["公共模块<br/>Result<T> / GlobalExceptionHandler"]
    end

    subgraph "数据层 (MySQL 8.0 Docker)"
        DB[(securix 数据库<br/>9张表)]
    end

    UI --> Views
    Views --> API
    API -->|"HTTP /api/*"| Controller
    Controller --> Service
    Service --> Mapper
    Mapper -->|"MyBatis XML"| DB

    style UI fill:#e3f2fd,stroke:#1976d2
    style DB fill:#e8f5e9,stroke:#388e3c
```

---

## 2. 前端页面与后端API对应关系

```mermaid
graph LR
    subgraph "前端页面"
        P1["首页 Dashboard"]
        P2["开户 AccountOpening"]
        P3["委托下单 PlaceOrder"]
        P4["撤单 CancelOrder"]
        P5["成交 MatchTrade"]
        P6["客户资料 CustomerProfile"]
        P7["资金持仓 FundPosition"]
        P8["委托成交 OrderMatch"]
    end

    subgraph "后端API"
        A1["GET /api/query/fund-position"]
        A2["GET /api/query/order-history"]
        A3["POST /api/customer/open"]
        A4["GET /api/stock/info"]
        A5["GET /api/stock/quote"]
        A6["GET /api/query/fund-position"]
        A7["POST /api/order/place"]
        A8["GET /api/order/available-cancel"]
        A9["POST /api/order/cancel"]
        A10["GET /api/order/available-match"]
        A11["POST /api/match/execute"]
        A12["GET /api/query/customer-profile"]
        A13["GET /api/query/match-history"]
    end

    P1 --> A1
    P1 --> A2
    P2 --> A3
    P3 --> A4
    P3 --> A5
    P3 --> A6
    P3 --> A7
    P4 --> A8
    P4 --> A9
    P5 --> A10
    P5 --> A11
    P6 --> A12
    P7 --> A1
    P8 --> A2
    P8 --> A13
```

---

## 3. 核心业务流程

### 3.1 开户流程

```mermaid
flowchart TD
    A[用户填写开户表单] --> B[输入: 姓名/证件/账户类别/股东账户/初始资金]
    B --> C[POST /api/customer/open]
    C --> D{校验}
    D -->|证件号已存在| E[返回错误: 证件号重复]
    D -->|股东账户已存在| F[返回错误: 股东账户重复]
    D -->|校验通过| G[INSERT customer 记录]
    G --> H[INSERT fund_account 记录]
    H --> I[返回客户信息]
```

### 3.2 委托下单流程

```mermaid
flowchart TD
    A[用户输入客户代码] --> B[前端查询持仓: GET /api/query/fund-position]
    B --> C[显示可用资金和持仓]
    C --> D[用户选择证券/输入价格数量]
    D --> E[输入证券代码自动填充行情: GET /api/stock/quote]
    E --> F[前端预计算费用]
    F --> G[提交: POST /api/order/place]

    G --> H{后端校验}
    H -->|价格超涨跌停| I[返回错误: 价格超限]
    H -->|数量非100倍数| J[返回错误: 数量错误]
    H -->|买入资金不足| K[返回错误: 资金不足]
    H -->|卖出持仓不足| L[返回错误: 持仓不足]
    H -->|校验通过| M[计算费用<br/>佣金=金额×费率<br/>印花税=仅卖出×0.1%]

    M --> N{买入/卖出?}
    N -->|买入| O[冻结资金: amount + fees]
    N -->|卖出| P[冻结持仓: qty]

    O --> Q[INSERT order_info]
    P --> Q
    Q --> R[返回委托信息]
```

### 3.3 成交流程

```mermaid
flowchart TD
    A[用户选择可成交委托] --> B[GET /api/order/available-match]
    B --> C[显示待成交委托列表]
    C --> D[用户输入成交价格/数量]
    D --> E[提交: POST /api/match/execute]

    E --> F{后端处理}
    F --> G[SELECT order_info FOR UPDATE]
    G --> H{校验}
    H -->|委托状态不可成交| I[返回错误]
    H -->|成交数量>委托数量| J[返回错误]
    H -->|校验通过| K[计算实际费用<br/>佣金=成交金额×费率<br/>印花税=仅卖出×0.1%]

    K --> L[INSERT match_info]
    L --> M[UPDATE order_info<br/>更新已成交数量/金额/状态]

    M --> N{买入/卖出?}
    N -->|买入| O[扣减冻结资金<br/>增加持仓数量]
    N -->|卖出| P[扣减冻结持仓<br/>增加可用资金]

    O --> Q[UPDATE fund_account]
    P --> Q
    P --> R[UPDATE stock_position]
    O --> R

    Q --> S[返回成交信息]
    R --> S
```

### 3.4 撤单流程

```mermaid
flowchart TD
    A[用户查看可撤委托] --> B[GET /api/order/available-cancel]
    B --> C[显示可撤委托列表]
    C --> D[选择委托点击撤单]
    D --> E[POST /api/order/cancel]

    E --> F[SELECT order_info FOR UPDATE]
    F --> G{状态检查}
    G -->|状态不可撤| H[返回错误]
    G -->|可撤| I[解冻资金/持仓]

    I --> J[UPDATE order_info<br/>status=6已撤, is_withdraw=T]
    J --> K{买入/卖出?}
    K -->|买入| L[解冻资金 = order_frozen_amt - 已成交部分费用]
    K -->|卖出| M[解冻持仓 = order_qty - matched_qty]

    L --> N[UPDATE fund_account]
    M --> O[UPDATE stock_position]
    N --> P[返回撤单结果]
    O --> P
```

---

## 4. 数据库表关系图

```mermaid
erDiagram
    customer ||--|| fund_account : "1:1"
    fund_account ||--o{ stock_position : "1:N"
    fund_account ||--o{ order_info : "1:N"
    order_info ||--o{ match_info : "1:N"
    stock_info ||--|| market_quote : "1:1"
    stock_info ||--o{ stock_position : "逻辑关联"

    customer {
        varchar cust_code PK "C000001"
        varchar cust_name "张三"
        char id_type "00=身份证"
        varchar id_no "证件号码"
        char cuacct_cls "0=散户"
        varchar sh_acct "上海股东账户"
        varchar sz_acct "深圳股东账户"
        date create_date "开户日期"
    }

    fund_account {
        varchar fund_acct PK "F000001"
        varchar cust_code FK "客户代码"
        char cuacct_cls "账户类别"
        char currency "0=人民币"
        decimal balance "总余额"
        decimal available_bal "可用余额"
        decimal frozen_amt "冻结金额"
        char cuacct_status "0=正常"
    }

    stock_position {
        bigint position_id PK "自增"
        varchar fund_acct FK "资金账户"
        char market "0=深交所"
        varchar stk_code "证券代码"
        varchar stk_name "证券名称"
        int total_qty "总数量"
        int available_qty "可用数量"
        int frozen_qty "冻结数量"
    }

    order_info {
        varchar order_id PK "202604160001"
        varchar cust_code "客户代码"
        varchar fund_acct FK "资金账户"
        char trd_id "B=买入"
        decimal order_price "委托价格"
        int order_qty "委托数量"
        char order_status "状态码"
    }

    match_info {
        varchar match_id PK "成交编号"
        varchar order_id FK "委托编号"
        decimal match_price "成交价格"
        int match_qty "成交数量"
        decimal actual_commission "实际佣金"
    }

    stock_info {
        varchar stk_code PK "000001"
        varchar stk_name "平安银行"
        decimal stamp_tax_rate "0.0010"
    }

    market_quote {
        varchar stk_code PK "证券代码"
        decimal current_price "当前价"
        decimal limit_up "涨停价"
        decimal limit_down "跌停价"
    }
```

