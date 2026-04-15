# SecuriX — CLAUDE.md

## Project Overview

SecuriX is a mini securities trading system for a university course project. It simulates a securities company's core operations: customer account opening, order placement/cancellation/matching, and information querying.

## Tech Stack

- **Backend:** Java 17 + Spring Boot 3.2.5 + MyBatis 3.0.3
- **Frontend:** Vue 3.4 + Element Plus 2.7 + Vite 5.2
- **Database:** MySQL 8.0 (Docker container)
- **Build:** Maven 3.9 (backend), npm (frontend)
- **Deployment:** Docker Compose

## How to Start

```bash
# 1. Start database
docker-compose up -d

# 2. Start backend
cd backend
mvn spring-boot:run

# 3. Start frontend
cd frontend
npm install
npm run dev
```

## Project Structure

```
backend/src/main/java/com/securix/
├── controller/    # REST endpoints
├── service/       # Business logic
├── mapper/        # MyBatis interfaces
├── entity/        # Data classes (POJOs)
└── common/        # Shared utilities (Result, exceptions)

frontend/src/
├── api/           # Axios API modules
├── views/         # Page components
├── components/    # Reusable components
├── stores/        # Pinia state stores
└── router/        # Vue Router config
```

## Coding Conventions

### Backend

- Entity classes: plain Java POJOs matching DB columns exactly (snake_case in DB, camelCase in Java via MyBatis mapUnderscoreToCamelCase)
- Service layer: one class per domain (CustomerService, OrderService, MatchService, QueryService)
- All multi-table writes wrapped in `@Transactional`
- Select-for-update for concurrent order operations
- Unified response: `Result<T>` with `code`, `message`, `data`
- Exception codes: UPPER_SNAKE_CASE (e.g., `INSUFFICIENT_FUND`)

### Frontend

- Composition API only (`<script setup>`), no Options API
- JavaScript only, no TypeScript
- Component files: PascalCase (e.g., `PlaceOrder.vue`)
- API modules: one per domain (`customer.js`, `order.js`)
- Forms: Element Plus `el-form` with `:rules`
- Errors: `ElMessage.error()`, success: `ElMessage.success()`

## Key Business Rules

- Order quantity must be multiple of 100
- Price must be within limit up/down range
- Stamp tax only on sell orders (0.1%)
- Commission rate varies by account class (0.03%–0.1%)
- Buy: freeze funds (amount + fees); Sell: freeze shares
- Order states: 2=已报, 5=部撤, 6=已撤, 7=部成, 8=已成, 9=废单
- Customer code format: C + 6-digit; Fund account: F + 6-digit; Order ID: YYYYMMDD + 4-digit

## Important Files

| File | Purpose |
|------|---------|
| `设计文档.md` | Design specification (format required by course) |
| `PRD.md` | Product requirements |
| `APP_FLOW.md` | Page-by-page user flows |
| `TECH_STACK.md` | All dependencies with locked versions |
| `FRONTEND_GUIDELINES.md` | Frontend design system and conventions |
| `BACKEND_STRUCTURE.md` | Database schema — all tables, columns, types |
| `IMPLEMENTATION_PLAN.md` | Step-by-step build sequence |
| `progress.txt` | Current progress tracker |
| `sql/init.sql` | Database initialization script |
| `docker-compose.yml` | Container orchestration |

## Do Not

- Do not use TypeScript
- Do not use the Options API in Vue
- Do not use ORM frameworks other than MyBatis
- Do not add authentication/authorization (out of scope)
- Do not modify static data tables (stock_info, market_quote, commission_cfg, dict_item) at runtime
