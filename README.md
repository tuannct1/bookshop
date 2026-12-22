# 📚 BookShop - Backend REST API (E-Commerce Platform)

<p align="center">
  <img src="https://img.shields.io/badge/Java-17-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white" alt="Java 17" />
  <img src="https://img.shields.io/badge/Spring_Boot-3.x-6DB33F?style=for-the-badge&logo=springboot&logoColor=white" alt="Spring Boot 3" />
  <img src="https://img.shields.io/badge/MySQL-8.0-4479A1?style=for-the-badge&logo=mysql&logoColor=white" alt="MySQL 8" />
  <img src="https://img.shields.io/badge/Redis-Caching-DC382D?style=for-the-badge&logo=redis&logoColor=white" alt="Redis" />
  <img src="https://img.shields.io/badge/JWT-Tokens-000000?style=for-the-badge&logo=jsonwebtokens&logoColor=white" alt="JWT" />
  <img src="https://img.shields.io/badge/WebSocket-STOMP-010101?style=for-the-badge&logo=socketdotio&logoColor=white" alt="WebSocket" />
  <img src="https://img.shields.io/badge/VNPay-Sandbox-005BAA?style=for-the-badge&logo=vnpay&logoColor=white" alt="VNPay" />
  <img src="https://img.shields.io/badge/Cloudinary-Media-3448C5?style=for-the-badge&logo=cloudinary&logoColor=white" alt="Cloudinary" />
</p>

> A Backend RESTful API for an online book e-commerce platform built with **Spring Boot** and **Java 17**. Features **JWT authentication with Refresh Token rotation**, **Redis token blacklisting**, **VNPay payment gateway integration**, **WebSocket STOMP live support chat**, **Cloudinary image uploads**, and non-blocking **asynchronous email processing**.

---

## 🌟 Features

- 🔐 **Authentication & Security**: User registration with 6-digit OTP email verification, JWT Access & Refresh Token rotation, instant logout via Redis token blacklisting, and Role-Based Access Control (`ROLE_ADMIN`, `ROLE_USER`).
- 📖 **Catalog & Inventory**: CRUD management for books, categories, authors, and publishers. Supports soft-deletion (`DISCONTINUED`) to maintain order history integrity.
- 🔍 **Search & Filtering**: Multi-criteria dynamic searching (by keyword, category, price range) optimized with server-side pagination and sorting (`Spring Data Pageable`).
- 🛒 **Cart & Order Processing**: Real-time stock availability check, cart management, order lifecycle tracking, and return/refund processing with Cloudinary proof images.
- 💬 **Real-Time Support Chat**: Dynamic 1-on-1 customer support chat using **WebSocket & STOMP protocol** (`/topic`, `/queue`) with chat history persistence.
- 💳 **Payment & Integrations**: Secure online checkout sandbox with **VNPay** (HMAC-SHA512 checksum verification) and **Cloudinary SDK** for media uploads.
- ⚡ **Performance & Infrastructure**: ThreadPoolTaskExecutor for non-blocking `@Async` email delivery and automated **JPA Auditing** (`AuditorAware`) via `SecurityContextHolder`.

---

## 🛠️ Tech Stack

| Category | Technology / Library | Description |
| :--- | :--- | :--- |
| **Language & Framework** | Java 17, Spring Boot 3.x, Spring Data JPA | Core backend framework and ORM persistence |
| **Database & Caching** | MySQL 8.x, Redis (Lettuce) | Database storage, OTP caching, and JWT token revocation |
| **Security** | Spring Security, Nimbus JWT | Stateless authentication, HS512 JWT signing, and RBAC |
| **Real-Time Messaging** | WebSocket, STOMP, SockJS | Instant customer support chat channels |
| **External Services** | VNPay Gateway, Cloudinary SDK, JavaMailSender | Payment processing, cloud media storage, and email delivery |
| **Build & Utilities** | Maven, Lombok, MapStruct | Dependency management and object mapping |

---

## ⚡ Quick Start

### 1. Prerequisites
Ensure you have the following installed locally:
- **JDK 17+**
- **MySQL 8.x** (Create database `spring_bookshop`)
- **Redis Server**
- **Maven 3.x**

---

### 2. Configure Application Properties
Copy the updated `src/main/resources/application.properties` configuration below:

```properties
spring.application.name=bookshop

# 1. Cấu hình kết nối MySQL
spring.datasource.url=jdbc:mysql://localhost:3306/spring_bookshop?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=${DB_USERNAME:root}
spring.datasource.password=${DB_PASSWORD}

# 2. Cấu hình Hibernate / JPA để tự sinh bảng
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

# 3. Secret Key JWT
jwt.secret=${JWT_SECRET}

# 4. Cấu hình Redis
spring.data.redis.host=localhost
spring.data.redis.port=6379

# 5. Cấu hình Email (SMTP)
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=${SMTP_USERNAME}
spring.mail.password=${SMTP_PASSWORD}
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# 6. Cấu hình Cloudinary
cloudinary.cloud-name=${CLOUDINARY_CLOUD_NAME}
cloudinary.api-key=${CLOUDINARY_API_KEY}
cloudinary.api-secret=${CLOUDINARY_API_SECRET}

# 7. Giới hạn dung lượng file upload

spring.servlet.multipart.max-file-size=5MB
spring.servlet.multipart.max-request-size=5MB

# 8. Cấu hình VNPAY Sandbox
vnpay.tmnCode=${VNPAY_TMN_CODE}
vnpay.hashSecret=${VNPAY_HASH_SECRET}
vnpay.payUrl=${VNPAY_PAY_URL:https://sandbox.vnpaytest.vn/paymentv2/vpcpay.html}
vnpay.returnUrl=http://localhost:8080/api/orders/vnpay-return

Set these environment variables before starting the application: `DB_PASSWORD`, `JWT_SECRET`, `SMTP_USERNAME`, `SMTP_PASSWORD`, `CLOUDINARY_CLOUD_NAME`, `CLOUDINARY_API_KEY`, `CLOUDINARY_API_SECRET`, `VNPAY_TMN_CODE`, and `VNPAY_HASH_SECRET`. `DB_USERNAME` defaults to `root`; `VNPAY_PAY_URL` defaults to the VNPay test endpoint. To seed the initial accounts, optionally set `APP_SEED_ADMIN_PASSWORD` and/or `APP_SEED_STAFF_PASSWORD`.

#### 👥 Test Accounts

Pre-configured accounts for testing different roles:

| Username / Email | Password | Role | Description |
| :--- | :--- | :--- | :--- |
| `admin@gmail.com` | Set `APP_SEED_ADMIN_PASSWORD` | `ROLE_ADMIN` | Seeded when the environment variable is configured; full access to catalog management, order state updates, return requests moderation, and admin live support chat |
| `staff@gmail.com` | Set `APP_SEED_STAFF_PASSWORD` | `ROLE_STAFF` | Seeded when the environment variable is configured |
| *(Register via API)* | *(User choice)* | `ROLE_USER` | Browse catalog, manage shopping cart, checkout via VNPay, submit product reviews, and initiate user support chat |

---

## 📖 API Documentation (Swagger UI)

Explore and test all API endpoints interactively via Swagger UI:

👉 **[http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html)**

**How to authenticate in Swagger UI:**
1. Call `POST /api/auth/login` with credentials above to obtain an `accessToken`.
2. Click the **Authorize** button (top right).
3. Paste the token into the Value box (e.g., `Bearer <your_access_token>`) and click **Authorize** ➔ **Close**.

---

## 🧪 Testing & Build

- **Run Tests locally**:
  ```bash
  ./mvnw test        # Linux/macOS
  .\mvnw.cmd test    # Windows
  # or with installed Maven
  mvn test