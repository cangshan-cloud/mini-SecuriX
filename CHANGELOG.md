# SecuriX 更新日志

所有重要的变更都将记录在此文件中。

格式基于 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.0.0/)。

---

## [Unreleased]

### 新增
- 待定：缓存机制 (Spring Cache + Caffeine)
- 待定：定时任务 (行情模拟 / 日终清算)

---

## [1.0.0] - 2026-04-15

### 新增

#### 核心功能
- **客户开户**：录入客户资料，自动生成客户代码、资金账户，支持初始资金存入
- **委托下单**：买入/卖出委托，支持涨跌停校验、资金/持仓冻结、费用预估
- **委托撤单**：支持已报/部成状态撤单，自动解冻资金/持仓
- **委托成交**：支持全部/部分成交，自动计算费用、更新持仓
- **信息查询**：客户资料、资金持仓、委托历史、成交历史

#### 前端
- Vue 3 + Element Plus + Vite 架构
- Bento 风格卡片布局
- 深色/浅色主题切换
- 9 个功能页面：首页、开户、委托下单、撤单、成交、客户资料、资金持仓、委托成交查询

#### 后端
- Spring Boot 3.2.5 + MyBatis 3.0.3
- 统一响应封装 `Result<T>`
- 全局异常处理
- 事务管理 (`@Transactional`)
- 并发控制 (SELECT FOR UPDATE)

#### 数据库
- MySQL 8.0，9 张业务表
- Docker Compose 一键部署

### 技术栈
- 后端：Java 17, Spring Boot 3.2.5, MyBatis 3.0.3
- 前端：Vue 3.4, Element Plus 2.7, Vite 5.2
- 数据库：MySQL 8.0
- 构建：Maven 3.9, npm

---

## 版本规划

| 版本 | 计划内容 | 状态 |
|------|----------|------|
| 1.0.0 | 核心交易功能 | 已完成 |
| 1.1.0 | 缓存机制、定时任务 | 规划中 |
| 1.2.0 | 消息队列、异步处理 | 评估中 |
| 2.0.0 | 实时行情推送 (WebSocket) | 远期规划 |

---

[Unreleased]: https://github.com/xxx/securix/compare/v1.0.0...HEAD
[1.0.0]: https://github.com/xxx/securix/releases/tag/v1.0.0
