# SecuriX — App Flow Document

## Navigation Structure

The application has a sidebar navigation with the following sections:

```
├── Dashboard (首页)
├── Customer (客户管理)
│   └── Account Opening (客户开户)
├── Trading (委托交易)
│   ├── Place Order (委托下单)
│   ├── Cancel Order (委托撤销)
│   └── Match Trade (成交录入)
├── Query (信息查询)
│   ├── Customer Profile (开户资料查询)
│   ├── Fund & Position (资产持仓查询)
│   └── Order & Match (委托成交查询)
└── Data Reference (数据参考)
    ├── Stock List (证券信息)
    └── Market Quote (行情信息)
```

---

## Page-by-Page Flows

### 1. Dashboard (首页)

**Purpose:** Overview page showing system status and quick access.

**Page Elements:**
- System title and welcome message
- Quick action cards: "Open Account", "Place Order", "Query"
- Summary stats (total customers, today's orders) — optional

**Navigation:**
- Entry: Landing page on login
- Exit: Click any sidebar item or quick action card

---

### 2. Customer Opening (客户开户)

**Purpose:** Operator creates a new customer account with initial funds and positions.

**User Flow:**
1. Operator clicks "Customer" > "Account Opening" in sidebar
2. System displays a form with the following fields:
   - Customer Name (text input, required)
   - ID Type (dropdown: 身份证/护照/军官证)
   - ID Number (text input, required)
   - Account Class (dropdown: 散户/中户/大户/机构)
   - Shanghai Securities Account (text input, format: A + 9 digits)
   - Shenzhen Securities Account (text input, format: 0 + 9 digits)
3. Operator fills in all fields and clicks "Submit"
4. System validates all fields
5. If validation fails → red error messages appear below each invalid field
6. If validation passes → system creates customer, fund account, and initial positions
7. Success dialog shows:
   - Generated Customer Code (e.g. C000001)
   - Generated Fund Account (e.g. F000001)
   - Initial Fund Balance
   - Initial Stock Positions table (stock code, name, quantity)
8. Operator clicks "OK" to dismiss → form resets for next entry

**Navigation:**
- Entry: Sidebar "Customer" > "Account Opening"
- Exit: Stay on page (form resets) or navigate away

---

### 3. Place Order (委托下单)

**Purpose:** Operator submits a buy or sell order on behalf of a customer.

**User Flow:**
1. Operator clicks "Trading" > "Place Order" in sidebar
2. System shows a customer lookup section:
   - Input: Customer Code or Fund Account Number
   - Button: "Query"
3. Operator enters customer identifier and clicks "Query"
4. System displays customer info panel:
   - Customer name, account class
   - Fund balance, available balance, frozen amount
   - Current stock positions table
5. Operator fills in the order form:
   - Direction: Buy (B) or Sell (S) — dropdown
   - Stock Code: text input
   - On blur/change: system auto-fetches and displays stock name, market, current price, limit up, limit down
   - Order Price: number input
   - Order Quantity: number input (must be multiple of 100)
6. Real-time validation feedback:
   - Price out of range → error
   - Qty not multiple of 100 → error
   - Buy: estimated cost exceeds available balance → error
   - Sell: qty exceeds available position → error
7. Operator clicks "Submit Order"
8. If validation fails → inline error messages
9. If success → success dialog shows:
   - Order ID
   - Order Status: 已报
   - Order Amount
   - Commission
   - Stamp Tax
   - Total Fee
   - Frozen Amount
10. Operator clicks "OK" → form resets, customer info refreshes

**Navigation:**
- Entry: Sidebar "Trading" > "Place Order"
- Exit: Navigate to any other page or submit another order

---

### 4. Cancel Order (委托撤销)

**Purpose:** Operator cancels an unfilled or partially filled order.

**User Flow:**
1. Operator clicks "Trading" > "Cancel Order" in sidebar
2. System shows customer lookup section (same as Place Order)
3. Operator enters customer identifier and clicks "Query"
4. System displays a table of cancellable orders:
   - Order ID, Stock Code, Stock Name, Direction, Order Price, Order Qty, Matched Qty, Status
5. Operator clicks "Cancel" button on a specific order row
6. System shows confirmation dialog: "Are you sure you want to cancel order XXX?"
7. Operator confirms
8. Success dialog shows:
   - Order ID
   - New Status: 已撤 or 部撤
   - Refund Amount (for buy) or Unfrozen Qty (for sell)
9. Table refreshes — cancelled order removed from list

**Navigation:**
- Entry: Sidebar "Trading" > "Cancel Order"
- Exit: Navigate away or continue cancelling other orders

---

### 5. Match Trade (成交录入)

**Purpose:** Operator records a trade execution (simulated exchange match).

**User Flow:**
1. Operator clicks "Trading" > "Match Trade" in sidebar
2. System shows customer lookup section
3. Operator enters customer identifier and clicks "Query"
4. System displays a table of matchable orders:
   - Order ID, Stock Code, Stock Name, Direction, Order Price, Order Qty, Matched Qty, Remaining Qty
5. Operator clicks "Match" on a specific order row
6. A modal/dialog appears with:
   - Order details (read-only summary)
   - Match Price input
   - Match Qty input
7. Operator enters match price and quantity, clicks "Confirm"
8. System validates:
   - Match price within limit up/down
   - Match qty <= remaining qty
9. Success dialog shows:
   - Match ID
   - Match Amount
   - Actual Commission
   - Actual Stamp Tax
   - Total Fee
   - Refund Amount (if buy and price < order price)
   - New Order Status
10. Table refreshes with updated remaining qty (or order removed if fully matched)

**Navigation:**
- Entry: Sidebar "Trading" > "Match Trade"
- Exit: Navigate away or continue matching other orders

---

### 6. Customer Profile Query (开户资料查询)

**Purpose:** Look up a customer's registration information.

**User Flow:**
1. Operator clicks "Query" > "Customer Profile" in sidebar
2. System shows search input: Customer Code
3. Operator enters customer code and clicks "Query"
4. System displays customer details:
   - Customer Code, Customer Name
   - ID Type (display name, not code), ID Number
   - Account Class (display name, not code)
   - Shanghai Account, Shenzhen Account
   - Account Opening Date
5. If customer not found → error message "Customer not found"

**Navigation:**
- Entry: Sidebar "Query" > "Customer Profile"
- Exit: Query another customer or navigate away

---

### 7. Fund & Position Query (资产持仓查询)

**Purpose:** View a customer's fund balance and stock holdings.

**User Flow:**
1. Operator clicks "Query" > "Fund & Position" in sidebar
2. System shows search inputs: Customer Code and Fund Account Number
3. Operator enters both and clicks "Query"
4. System displays:
   - Fund section: Balance, Available Balance, Frozen Amount
   - Positions table: Stock Code, Stock Name, Market, Total Qty, Available Qty, Frozen Qty, Current Price, Market Value
5. If account not found or mismatch → error message

**Navigation:**
- Entry: Sidebar "Query" > "Fund & Position"
- Exit: Query another customer or navigate away

---

### 8. Order & Match Query (委托成交查询)

**Purpose:** View order history and match details for a customer.

**User Flow:**
1. Operator clicks "Query" > "Order & Match" in sidebar
2. System shows search inputs:
   - Customer Code (required)
   - Securities Account (optional)
   - Date Range (optional, two date pickers)
3. Operator fills in criteria and clicks "Query"
4. System displays orders table:
   - Order ID, Stock Code, Stock Name, Direction, Order Price, Order Qty, Matched Qty, Status, Order Date/Time
5. Operator clicks "Expand" or a row to view match details:
   - Match ID, Match Price, Match Qty, Match Amount, Actual Commission, Actual Stamp Tax, Total Fee, Match Date/Time
6. If no records found → empty state message

**Navigation:**
- Entry: Sidebar "Query" > "Order & Match"
- Exit: Modify filters and re-query, or navigate away

---

### 9. Stock List (证券信息)

**Purpose:** Reference page showing all available stocks.

**Page Elements:**
- Table: Market, Stock Code, Stock Name, Stock Class, Stamp Tax Rate

**Navigation:**
- Entry: Sidebar "Data Reference" > "Stock List"
- Read-only, no interactions

---

### 10. Market Quote (行情信息)

**Purpose:** Reference page showing current market prices.

**Page Elements:**
- Table: Stock Code, Stock Name, Current Price, Previous Close, Limit Up, Limit Down, Change %

**Navigation:**
- Entry: Sidebar "Data Reference" > "Market Quote"
- Read-only, no interactions
