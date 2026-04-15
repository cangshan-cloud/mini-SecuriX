# SecuriX — Tech Stack

All dependencies are locked to exact versions. Do not use `latest` or unbounded ranges.

## Backend

| Component | Technology | Version | Purpose |
|-----------|-----------|---------|---------|
| Language | OpenJDK | 17.0.10 | Runtime |
| Framework | Spring Boot | 3.2.5 | Web application framework |
| Web | Spring MVC | (managed by Spring Boot 3.2.5) | REST controllers |
| ORM | MyBatis Spring Boot Starter | 3.0.3 | Database access |
| Database | MySQL | 8.0.37 | Relational database |
| DB Driver | mysql-connector-j | 8.0.33 | JDBC driver |
| Build | Maven | 3.9.6 | Build tool |
| JSON | Jackson | (managed by Spring Boot) | JSON serialization |
| Validation | Hibernate Validator | (managed by Spring Boot) | Bean validation |

### Maven Dependencies (pom.xml)

```xml
<parent>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-parent</artifactId>
    <version>3.2.5</version>
</parent>

<dependencies>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-web</artifactId>
    </dependency>
    <dependency>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-validation</artifactId>
    </dependency>
    <dependency>
        <groupId>org.mybatis.spring.boot</groupId>
        <artifactId>mybatis-spring-boot-starter</artifactId>
        <version>3.0.3</version>
    </dependency>
    <dependency>
        <groupId>com.mysql</groupId>
        <artifactId>mysql-connector-j</artifactId>
        <version>8.0.33</version>
        <scope>runtime</scope>
    </dependency>
</dependencies>
```

## Frontend

| Component | Technology | Version | Purpose |
|-----------|-----------|---------|---------|
| Framework | Vue | 3.4.21 | SPA framework |
| UI Library | Element Plus | 2.7.1 | Component library |
| HTTP Client | Axios | 1.7.2 | API calls |
| Router | Vue Router | 4.3.0 | Client-side routing |
| State | Pinia | 2.1.7 | State management |
| Build Tool | Vite | 5.2.8 | Dev server and bundler |
| Language | JavaScript (ES2022) | — | No TypeScript |

### Frontend Dependencies (package.json)

```json
{
  "dependencies": {
    "vue": "3.4.21",
    "vue-router": "4.3.0",
    "pinia": "2.1.7",
    "axios": "1.7.2",
    "element-plus": "2.7.1"
  },
  "devDependencies": {
    "@vitejs/plugin-vue": "5.0.4",
    "vite": "5.2.8"
  }
}
```

## Infrastructure

| Component | Technology | Version | Purpose |
|-----------|-----------|---------|---------|
| Container | Docker | 24.0.x | Containerization |
| Orchestration | Docker Compose | 2.x | Multi-container management |
| DB Container | mysql:8.0 | 8.0.37 | MySQL in Docker |
| DB Init | SQL script | — | Auto-run on first container start |

## Tools

| Tool | Version | Purpose |
|------|---------|---------|
| Node.js | 20.x LTS | Frontend build runtime |
| npm | 10.x | Frontend package manager |
| Git | 2.x | Version control |

## API Design

| Aspect | Choice |
|--------|--------|
| Style | RESTful |
| Content-Type | application/json |
| Error Format | `{ "code": "ERROR_CODE", "message": "..." }` |
| Success Format | `{ "code": "SUCCESS", "data": { ... } }` |
