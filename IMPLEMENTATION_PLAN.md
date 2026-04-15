# SecuriX — Implementation Plan

## Phase Overview

| Phase | Description | Duration Estimate | Depends On |
|-------|-------------|-------------------|------------|
| Phase 0 | Environment & Project Setup | 1 day | — |
| Phase 1 | Database & Backend Foundation | 2 days | Phase 0 |
| Phase 2 | Core Business Logic | 3 days | Phase 1 |
| Phase 3 | Frontend Foundation | 1 day | Phase 0 |
| Phase 4 | Frontend Pages (Trading) | 3 days | Phase 2, 3 |
| Phase 5 | Frontend Pages (Query) | 2 days | Phase 2, 3 |
| Phase 6 | Integration & Testing | 2 days | Phase 4, 5 |

---

## Phase 0: Environment & Project Setup

**Goal:** One-command startup for the entire stack.

### Tasks

- [ ] Create project root structure: `backend/`, `frontend/`, `sql/`, `docker-compose.yml`
- [ ] Write `docker-compose.yml`:
  - MySQL 8.0 container with volume mount for init SQL
  - Named volume for data persistence
- [ ] Write `sql/init.sql`:
  - All 9 CREATE TABLE statements
  - All INSERT statements for static data
  - Index creation
- [ ] Initialize Maven project in `backend/` with Spring Boot parent
- [ ] Write `pom.xml` with all backend dependencies
- [ ] Write `application.yml` with MySQL connection config
- [ ] Initialize Vue project in `frontend/` with Vite
- [ ] Configure `vite.config.js` with API proxy to backend
- [ ] Verify: `docker-compose up` starts MySQL; both projects compile

**Deliverables:** Empty projects that compile, DB with seed data running in Docker.

---

## Phase 1: Database & Backend Foundation

**Goal:** Backend skeleton with MyBatis mappers for all tables.

### Tasks

- [ ] Create entity classes for all 9 tables:
  - `Customer`, `FundAccount`, `StockPosition`, `OrderInfo`, `MatchInfo`
  - `StockInfo`, `MarketQuote`, `CommissionCfg`, `DictItem`
- [ ] Create MyBatis mapper interfaces for each entity:
  - Select by primary key
  - Insert
  - Update
  - Select by business keys
- [ ] Write MyBatis XML mapper files with SQL
- [ ] Create global exception handler (`@ControllerAdvice`)
- [ ] Create unified response wrapper (`Result<T>` class with code/message/data)
- [ ] Create dictionary lookup utility (code → name resolution)
- [ ] Verify: All mappers pass basic CRUD tests

**Deliverables:** Complete data access layer, unified error/response format.

---

## Phase 2: Core Business Logic

**Goal:** All service layer business logic implemented and tested.

### Tasks

- [ ] **CustomerService:**
  - `openCustomer()` — generate codes, insert customer, create fund account, init positions (transactional)
  - `getCustomer()` — lookup with dictionary resolution
- [ ] **CommissionService:**
  - `calculateCommission()` — lookup rate, compute commission
  - `calculateStampTax()` — compute stamp tax (0 for buy)
- [ ] **OrderService:**
  - `placeOrder()` — validate, calculate fees, freeze funds/shares, create order (transactional)
  - `cancelOrder()` — validate status, unfreeze funds/shares, update status (transactional)
  - `getAvailableOrders()` — query cancellable/matchable orders
- [ ] **MatchService:**
  - `matchOrder()` — validate, calculate actual fees, handle refunds, update order/position, create match record (transactional)
- [ ] **QueryService:**
  - `queryCustomerProfile()`
  - `queryFundAndPosition()` — include market value calculation
  - `queryOrderHistory()` — with optional date range and account filters
- [ ] **ID generation utilities:**
  - `generateCustCode()` — C + next 6-digit sequence
  - `generateFundAcct()` — F + next 6-digit sequence
  - `generateOrderId()` — YYYYMMDD + 4-digit daily sequence
  - `generateMatchId()` — YYYYMMDD + 4-digit daily sequence
- [ ] Verify: Unit tests for fee calculations, state transitions, boundary conditions

**Deliverables:** Complete service layer with all business rules.

---

## Phase 3: Frontend Foundation

**Goal:** Vue app shell with routing, layout, and API layer.

### Tasks

- [ ] Install and configure Element Plus, Vue Router, Pinia, Axios
- [ ] Create `App.vue` with sidebar layout (el-container + el-aside + el-main)
- [ ] Set up router with all page routes (lazy-loaded)
- [ ] Create `api/request.js` — Axios instance with interceptors
- [ ] Create API modules: `customer.js`, `order.js`, `match.js`, `stock.js`
- [ ] Create Pinia store for shared customer/fund state
- [ ] Verify: App renders, navigation works, API calls reach backend

**Deliverables:** Working shell app with sidebar navigation.

---

## Phase 4: Frontend Pages (Trading)

**Goal:** All trading operation pages functional.

### Tasks

- [ ] **AccountOpening.vue:**
  - Form with all fields, Element Plus validation rules
  - Submit → API call → success dialog with generated codes and initial positions
- [ ] **PlaceOrder.vue:**
  - Customer lookup section
  - Stock code auto-fill (fetch quote on blur)
  - Order form with buy/sell toggle
  - Real-time validation (price range, qty multiple of 100, balance/position check)
  - Submit → success dialog with fees breakdown
- [ ] **CancelOrder.vue:**
  - Customer lookup → cancellable orders table
  - Cancel button with confirmation dialog
  - Success → refresh table
- [ ] **MatchTrade.vue:**
  - Customer lookup → matchable orders table
  - Match button → modal dialog with price/qty inputs
  - Submit → success dialog with actual fees → refresh table

**Deliverables:** All 4 trading pages fully functional end-to-end.

---

## Phase 5: Frontend Pages (Query)

**Goal:** All query pages functional.

### Tasks

- [ ] **CustomerProfile.vue:**
  - Search by customer code
  - Display all fields with dictionary names
- [ ] **FundPosition.vue:**
  - Search by customer code + fund account
  - Fund summary cards
  - Positions table with market value column
- [ ] **OrderMatch.vue:**
  - Search with multiple filters (code, account, date range)
  - Orders table with expandable match details
- [ ] **Dashboard.vue:** Quick action cards linking to main pages

**Deliverables:** All query pages functional.

---

## Phase 6: Integration & Testing

**Goal:** End-to-end testing with provided test cases.

### Tasks

- [ ] Cross-browser testing (Chrome, Firefox, Edge)
- [ ] Run test cases from `附件3-测试用例.xlsx`:
  - Account opening scenarios
  - Buy order → partial match → cancel
  - Sell order → full match
  - Query scenarios
  - Error cases (insufficient funds, invalid price, etc.)
- [ ] Fix bugs found during testing
- [ ] Verify: All test cases pass
- [ ] Final documentation review and update

**Deliverables:** Tested, working application ready for submission.

---

## File Structure (Final)

```
securix/
├── docker-compose.yml
├── CLAUDE.md
├── progress.txt
├── 设计文档.md
├── PRD.md
├── APP_FLOW.md
├── TECH_STACK.md
├── FRONTEND_GUIDELINES.md
├── BACKEND_STRUCTURE.md
├── IMPLEMENTATION_PLAN.md
├── sql/
│   └── init.sql
├── backend/
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/securix/
│       │   ├── SecurixApplication.java
│       │   ├── controller/
│       │   ├── service/
│       │   ├── mapper/
│       │   ├── entity/
│       │   └── common/
│       └── resources/
│           ├── application.yml
│           └── mapper/*.xml
└── frontend/
    ├── package.json
    ├── vite.config.js
    ├── index.html
    └── src/
        ├── api/
        ├── components/
        ├── router/
        ├── stores/
        ├── views/
        ├── App.vue
        └── main.js
```
