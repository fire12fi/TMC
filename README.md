# TCM Online Store

TCM Online Store is a full-stack traditional Chinese medicine e-commerce and consultation platform. It includes a customer storefront, a doctor workspace, and an admin management system for medicine products, orders, refunds, qualifications, comments, and dashboard statistics.

## Features

- User authentication with JWT and BCrypt password encryption
- Role-based business scenarios for `ADMIN`, `DOCTOR`, and `USER`
- Medicine product browsing, category filtering, detail pages, favorites, and comments
- Order creation, payment status update, refund request, and refund audit workflow
- Online consultation between users and doctors
- Medicine qualification management for compliance-related records
- Admin dashboard with user, order, category, and collection statistics
- Redis-backed Spring Cache for medicine query results and homepage product lists
- Vue front end with Element UI, ECharts, rich text editor, and Axios request wrapper

## Tech Stack

| Layer | Technology |
| --- | --- |
| Backend | Java 17, Spring Boot 3, MyBatis-Plus, Spring Cache, Redis, JWT, BCrypt |
| Frontend | Vue 2, Vue Router, Element UI, Axios, ECharts, WangEditor |
| Database | MySQL 8.x |
| Cache | Redis |
| Build Tools | Maven, npm |

## Project Structure

```text
TCM Online Store
├── docs/
│   └── database.sql              # MySQL schema and demo data
├── picture/                      # project screenshots or display images
├── springboot/                   # Spring Boot backend
│   ├── src/main/java/com/example/springboot
│   └── src/main/resources
└── vue/                          # Vue frontend
    ├── src
    └── package.json
```

## Quick Start

### 1. Prepare services

Start MySQL and Redis locally.

Default backend connection values:

```text
MySQL database: medicine
MySQL host: localhost:3306
Redis host: localhost:6379
Backend port: 9999
```

### 2. Initialize database

Run the SQL script:

```sql
source docs/database.sql;
```

Or import `docs/database.sql` with a MySQL client such as Navicat, DataGrip, or MySQL Workbench.

Demo accounts created by the script:

| Role | Username | Password |
| --- | --- | --- |
| Admin | `admin001` | `123456` |
| Doctor | `doctor01` | `123456` |
| User | `user001` | `123456` |

### 3. Configure backend

The backend reads database and Redis settings from environment variables. You can also refer to:

```text
springboot/src/main/resources/application-example.yml
```

Common environment variables:

```powershell
$env:SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/medicine?useSSL=false&useUnicode=true&characterEncoding=UTF-8&serverTimezone=GMT%2b8"
$env:SPRING_DATASOURCE_USERNAME="root"
$env:SPRING_DATASOURCE_PASSWORD="your_mysql_password"
$env:SPRING_REDIS_HOST="localhost"
$env:SPRING_REDIS_PORT="6379"
```

### 4. Run backend

```powershell
cd springboot
mvn spring-boot:run
```

Backend base URL:

```text
http://localhost:9999
```

### 5. Run frontend

```powershell
cd vue
npm install
npm run serve
```

Frontend development server usually starts at:

```text
http://localhost:8080
```

## Redis Cache Notes

The project enables Spring Cache with Redis. Medicine-related queries in `ChineseMedicineServiceImpl` use `@Cacheable`, and product updates clear the `goods` cache with `@CacheEvict`. If Redis is not running, product list and homepage data may fail to load correctly.

## Repository Notes

The repository intentionally excludes local build artifacts and runtime files such as:

- `vue/node_modules/`
- `vue/dist/`
- `springboot/target/`
- `springboot/files/`
- local environment files
- archive backups such as `.zip` files

## Suggested Future Improvements

- Add Swagger or Knife4j API documentation
- Add stronger role-level authorization for admin, doctor, and user APIs
- Make order creation transactional and improve stock deduction under concurrency
- Add unit and integration tests for login, ordering, refund, and medicine cache behavior
- Add Docker Compose for MySQL, Redis, backend, and frontend deployment
