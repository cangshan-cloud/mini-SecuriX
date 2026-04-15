# SecuriX — Product Requirements Document

## 1. Product Overview

**Product Name:** SecuriX — 迷你证券交易系统
**Version:** 1.0.0
**Date:** 2026-04-15

SecuriX is a simplified securities trading management system designed for a university course project. It simulates the core operations of a securities company, covering customer onboarding, order placement, trade execution, and information querying.

## 2. Target Users

| Role | Description |
|------|-------------|
| Operator (柜台操作员) | The primary user. Performs all system operations: opens accounts, places/cancels/matches orders, and queries information. |

There is no end-investor self-service portal. All operations are performed by the operator on behalf of customers.

## 3. Functional Requirements

### 3.1 Customer Account Opening

**ID:** FR-001
**Priority:** Must Have

| # | Requirement | Acceptance Criteria |
|---|-------------|-------------------|
| FR-001.1 | Operator enters customer name, ID type, ID number, account class, Shanghai account, Shenzhen account | All fields validated client-side before submission |
| FR-001.2 | System generates unique customer code (C + 6-digit sequence) | Format: C000001, C000002, ... |
| FR-001.3 | System generates unique fund account (F + 6-digit sequence) | Format: F000001, F000002, ... |
| FR-001.4 | System initializes fund balance from customer template | Based on account class: 50K/100K/500K/1M RMB |
| FR-001.5 | System initializes stock positions from customer template | 3 stocks per account class with predefined quantities |
| FR-001.6 | Duplicate ID number (same type) rejected | Error: "证件号码已存在" |
| FR-001.7 | Duplicate securities accounts rejected | Error: "证券账户已存在" |

### 3.2 Order Placement (委托下单)

**ID:** FR-002
**Priority:** Must Have

| # | Requirement | Acceptance Criteria |
|---|-------------|-------------------|
| FR-002.1 | Operator selects buy (B) or sell (S) direction | Toggle or dropdown |
| FR-002.2 | System displays stock info and market quote on code entry | Name, market, current price, limit up/down |
| FR-002.3 | Price must be within limit up/down range | Error: INVALID_PRICE |
| FR-002.4 | Quantity must be positive multiple of 100 | Error: INVALID_QTY |
| FR-002.5 | Buy: available balance >= order amount + fees | Error: INSUFFICIENT_FUND |
| FR-002.6 | Sell: available qty >= order qty | Error: INSUFFICIENT_POSITION |
| FR-002.7 | Commission calculated by account class, market, and stock class | Rate from commission_cfg table |
| FR-002.8 | Stamp tax applied only on sell orders at 0.1% | Buy: stamp tax = 0 |
| FR-002.9 | Funds frozen on buy, shares frozen on sell | balance operations atomic |
| FR-002.10 | Order created with status "已报" (2) | Order ID format: YYYYMMDD + 4-digit seq |

### 3.3 Order Cancellation (委托撤销)

**ID:** FR-003
**Priority:** Must Have

| # | Requirement | Acceptance Criteria |
|---|-------------|-------------------|
| FR-003.1 | Query list of cancellable orders (status 2 or 7) | Display: order ID, stock, direction, price, qty, matched qty |
| FR-003.2 | Cancel unfilled buy order: unfreeze remaining funds | frozen_amt -= refund, available_bal += refund |
| FR-003.3 | Cancel unfilled sell order: unfreeze remaining shares | frozen_qty -= refund, available_qty += refund |
| FR-003.4 | Status transition: 2→6 (full cancel), 7→5 (partial cancel) | is_withdraw set to T |

### 3.4 Trade Matching (委托成交)

**ID:** FR-004
**Priority:** Must Have

| # | Requirement | Acceptance Criteria |
|---|-------------|-------------------|
| FR-004.1 | Query list of matchable orders (status 2 or 7) | Display remaining unmatched qty |
| FR-004.2 | Operator enters match price and match qty | Price within limit up/down; qty <= remaining |
| FR-004.3 | Buy match: refund over-frozen amount | frozen_amt -= frozen share, balance -= actual cost, available_bal += refund |
| FR-004.4 | Sell match: credit net proceeds | balance += net, available_bal += net; total_qty -= match_qty |
| FR-004.5 | Order status: fully matched → 8 (已成), partial → 7 (部成) | matched_qty tracked cumulatively |
| FR-004.6 | Match record created with actual fees recalculated | New match_id generated |

### 3.5 Information Queries (信息查询)

**ID:** FR-005
**Priority:** Must Have

| # | Requirement | Acceptance Criteria |
|---|-------------|-------------------|
| FR-005.1 | Query customer profile by customer code | Show all fields with dictionary names resolved |
| FR-005.2 | Query fund and position details by fund account | Show balance breakdown + position list with market value |
| FR-005.3 | Query order history by customer code | Optional filters: date range, securities account |
| FR-005.4 | Expand order to view match details | Nested: order → match list |
| FR-005.5 | Query stock info list | Display all 6 stocks |
| FR-005.6 | Query single stock quote | Current price, limit up/down |

## 4. Non-Functional Requirements

| ID | Category | Requirement |
|----|----------|-------------|
| NFR-001 | Performance | All API responses within 500ms for single-record operations |
| NFR-002 | Data Integrity | All write operations wrapped in database transactions; rollback on failure |
| NFR-003 | Concurrency | SELECT ... FOR UPDATE on order records during cancel/match to prevent race conditions |
| NFR-004 | Validation | Client-side and server-side validation for all inputs |
| NFR-005 | Deployment | One-command startup via `docker-compose up` |
| NFR-006 | Browser Support | Modern browsers (Chrome, Firefox, Edge latest 2 versions) |

## 5. Out of Scope

- Real exchange connectivity
- User authentication / authorization
- Historical data import
- Mobile responsive design (desktop-first)
- Real-time WebSocket price feeds
- Multi-currency support (RMB only)
