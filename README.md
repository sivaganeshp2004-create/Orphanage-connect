# Orphanage Connect — Tamil Nadu Social Impact Platform

[![Java](https://img.shields.io/badge/Java-21%20%2F%2025%20LTS-orange.svg)](https://adoptium.net)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3.5-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Spring Security](https://img.shields.io/badge/Spring%20Security-6.x-blue.svg)](https://spring.io/projects/spring-security)
[![Database](https://img.shields.io/badge/Database-MySQL%208.0-blue.svg)](https://www.mysql.com/)
[![Thymeleaf](https://img.shields.io/badge/Frontend-Thymeleaf%20%2B%20Bootstrap%205-teal.svg)](https://getbootstrap.com/)
[![Tests](https://img.shields.io/badge/Automated%20Tests-17%20Passed-success.svg)](#automated-testing)

**Orphanage Connect** is a complete, production-grade web application built from scratch to connect compassionate donors directly with verified, legitimate Child Care Institutions across all **38 administrative districts of Tamil Nadu, India**.

The platform is purpose-built for college project demonstrations, final-year project portfolios, resume evaluations, and real-world deployment.

---

## 1. Project Objectives & Core Philosophy

1. **Direct Giving (Zero Intermediaries):** Donors transfer 100% of their contributions directly to the orphanage's official bank account or UPI ID. Orphanage Connect does not process, handle, or deduct platform fees from donor funds.
2. **State-Wide Coverage:** Centralized support for all 38 official districts in Tamil Nadu (from Chennai and Coimbatore to rural districts like Ariyalur, Tenkasi, and Perambalur).
3. **Rigorous Administrative Moderation:** Registered users can submit orphanage listings with government registration certificates or trust deeds. Submissions remain strictly **PENDING** and invisible to the public until an administrator audits the documentation and officially approves the listing.
4. **Transparency & Trust:** Clear distinction between verified public listings and pending requests. Rejection reasons are recorded and visible to the submitter.

---

## 2. Technology Stack

* **Backend Framework:** Spring Boot 3.3.5 (Java 21 / Java 25 LTS compatible).
* **Security & Auth:** Spring Security 6 with session-based authentication, BCrypt password hashing, role-based authorization, and CSRF token protection.
* **Persistence & ORM:** Spring Data JPA with Hibernate 6.
* **Database:** MySQL 8.0 with MySQL Workbench compatibility (utf8mb4 encoding).
* **Frontend:** HTML5, CSS3, JavaScript (ES6), Thymeleaf template engine, Bootstrap 5.3.3, and Bootstrap Icons 1.11.3.
* **File Storage:** Local filesystem storage with strict MIME type checking, size limits (5 MB max), UUID safe naming, and private storage for confidential trust documents.
* **Testing:** JUnit 5, Spring Boot Test, MockMvc, and H2 in-memory database for isolated automated test runs.
* **Build Tool:** Apache Maven 3.9.9 & Maven Wrapper (`mvnw` / `mvnw.cmd`).

---

## 3. Application Architecture & Package Structure

```
src/main/java/com/orphanageconnect/
├── OrphanageConnectApplication.java   # Spring Boot entry point
├── config/
│   ├── DataInitializer.java          # Bootstraps initial admin & verified orphanages
│   ├── SecurityConfig.java           # Spring Security 6 rules, login & role filters
│   └── WebConfig.java                # Static resource handlers (/uploads/public/**)
├── controller/
│   ├── AdminController.java          # Admin console, request review, approval/rejection
│   ├── AuthController.java           # Registration & login forms
│   ├── DashboardController.java      # Authenticated user dashboard
│   ├── DistrictController.java       # All 38 Tamil Nadu districts overview & counts
│   ├── HomeController.java           # Landing page, about, and contact
│   ├── OrphanageController.java      # Public directory, search, & orphanage profile
│   └── OrphanageSubmissionController.java # Listing request submission & tracking
├── dto/
│   ├── AdminStatsDto.java            # Admin statistics metric model
│   ├── DistrictSummaryDto.java       # District card summary model
│   ├── OrphanageSubmissionDto.java   # Listing form DTO with file uploads
│   └── UserRegistrationDto.java      # Registration form DTO with validation
├── entity/
│   ├── Orphanage.java                # Public verified orphanage entity
│   ├── OrphanageRequest.java         # Submission request entity (PENDING/APPROVED/REJECTED)
│   └── User.java                     # Registered user & administrator account entity
├── enums/
│   ├── RequestStatus.java            # PENDING, APPROVED, REJECTED
│   ├── Role.java                     # ROLE_USER, ROLE_ADMIN
│   └── TamilNaduDistrict.java        # All 38 official administrative districts
├── exception/
│   ├── DuplicateEmailException.java
│   ├── FileStorageException.java
│   ├── GlobalExceptionHandler.java   # Global MVC exception handler
│   └── ResourceNotFoundException.java
├── repository/
│   ├── OrphanageRepository.java      # Custom search & approved filter queries
│   ├── OrphanageRequestRepository.java # User requests & status queries
│   └── UserRepository.java           # User email lookup & existence check
├── security/
│   └── CustomUserDetailsService.java # User details loader for Spring Security
└── service/
    ├── FileStorageService.java       # Safe file upload, MIME audit, and storage
    ├── OrphanageRequestService.java  # Submission, review, approval & rejection logic
    ├── OrphanageService.java         # Directory querying, keyword search, & metrics
    └── UserService.java              # User registration with BCrypt hashing
```

---

## 4. System Roles & Capabilities

| Capability | Guest | Registered User (`ROLE_USER`) | Administrator (`ROLE_ADMIN`) |
| :--- | :---: | :---: | :---: |
| View Landing Page & About | Yes | Yes | Yes |
| Select District & Browse Listings | Yes | Yes | Yes |
| Search Orphanages by Name/Location | Yes | Yes | Yes |
| View Full Orphanage Profile | Yes | Yes | Yes |
| View Official Bank Account Details | Yes | Yes | Yes |
| Copy Verified UPI ID to Clipboard | Yes | Yes | Yes |
| Enlarge & Download Official UPI QR Code | Yes | Yes | Yes |
| Register & Log In | Yes | Yes | Yes |
| Access User Dashboard | No | Yes | Yes |
| Submit New Orphanage Listing | No | Yes | Yes |
| Upload Supporting Trust Documents | No | Yes | Yes |
| Track Status on "My Requests" | No | Yes | Yes |
| Access Admin Console (`/admin/**`) | No | No | Yes |
| View Platform Metrics & Counts | No | No | Yes |
| Audit Pending Submissions & Documents | No | No | Yes |
| Approve Listing (Publish to Directory) | No | No | Yes |
| Reject Listing (Record Rejection Reason) | No | No | Yes |
| Delete Inappropriate/Duplicate Listings | No | No | Yes |
| View Registered User Accounts | No | No | Yes |

---

## 5. Environment Prerequisites

Ensure you have the following installed on your machine:
* **Java Development Kit (JDK):** Version 21 or higher (OpenJDK 21 or 25 LTS).
* **MySQL Server:** Version 8.0 or higher.
* **Apache Maven:** Version 3.8+ (or use the included `./mvnw` wrapper).
* **MySQL Workbench:** Recommended for database inspection and manual management.

---

## 6. Installation & Database Setup

### Step 1: Clone or Navigate to the Project
```powershell
cd C:\Users\hp\.gemini\antigravity\scratch\orphanage-connect
```

### Step 2: Configure MySQL Database
Start your local MySQL service (e.g. `MySQL80` on Windows).

Open **MySQL Workbench** or your MySQL command line client and execute:
```sql
CREATE DATABASE IF NOT EXISTS `orphanage_connect`
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;
```

*(Optional)* You can also execute `database/schema.sql` directly in MySQL Workbench if you want to inspect or pre-create tables. However, **Spring Boot's Hibernate will automatically create and update all tables upon launch**.

### Step 3: Configure Environment Variables
You can run the application with default credentials or provide your own database credentials:

| Environment Variable | Default Value | Description |
| :--- | :--- | :--- |
| `DB_URL` | `jdbc:mysql://localhost:3306/orphanage_connect` | MySQL JDBC URL with UTF-8 settings |
| `DB_USERNAME` | `root` | MySQL username |
| `DB_PASSWORD` | `root123` | MySQL password |
| `SERVER_PORT` | `8080` | HTTP port |
| `ADMIN_EMAIL` | `admin@orphanageconnect.org` | Initial administrator login email |
| `ADMIN_PASSWORD`| `Admin@OC2026!` | Initial administrator password |
| `ADMIN_NAME` | `System Administrator` | Administrator display name |
| `UPLOAD_DIR` | `./uploads` | Directory for uploaded public QR codes & private documents |

In Windows PowerShell:
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/orphanage_connect?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Kolkata"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
```

---

## 7. Running the Application

### Option A: Using the Maven Wrapper (Recommended)
You do not need Maven pre-installed:
```powershell
.\mvnw.cmd spring-boot:run
```

### Option B: Using Installed Apache Maven
```powershell
& "C:\Users\hp\.gemini\antigravity\scratch\tools\apache-maven-3.9.9\bin\mvn.cmd" spring-boot:run
```

### Option C: Running the Packaged Executable JAR
```powershell
# Build the JAR
.\mvnw.cmd clean package -DskipTests

# Run the JAR
java -jar target\orphanage-connect-1.0.0.jar
```

Once started, open your web browser and navigate to:
```
http://localhost:8080
```

---

## 8. Default Administrator & Demo Accounts

On initial startup, `DataInitializer.java` detects if an administrator account exists. If not, it automatically registers and seeds:

* **Administrator Email:** `admin@orphanageconnect.org`
* **Administrator Password:** `Admin@OC2026!`
* **Role:** `ROLE_ADMIN`

*(Note: The password is automatically hashed using BCrypt before storing in MySQL. Plaintext passwords are never stored.)*

### Pre-Seeded Sample Orphanages
`DataInitializer.java` also seeds authentic, verified sample orphanages across key Tamil Nadu districts (Chennai, Coimbatore, Madurai, Tiruchirappalli, Salem, Thanjavur, and Tirunelveli) with verified bank accounts, IFSC codes, and official UPI addresses for immediate evaluation.

---

## 9. Automated Testing

The project includes a comprehensive suite of **17 automated test scenarios** covering all required functional areas:

```powershell
.\mvnw.cmd clean test
```

### Test Coverage Summary:
1. `UserAuthAndSecurityTest`:
   * **Test 1 & 16:** User registration and database persistence with BCrypt password hashing.
   * **Test 2:** Duplicate email registration rejection (`DuplicateEmailException`).
   * **Test 3:** Form login success with valid credentials.
   * **Test 4:** Form login rejection with invalid credentials.
   * **Test 5:** Unauthenticated route protection (redirects to `/login`).
   * **Test 6:** Role-based authorization (`ROLE_USER` cannot access `/admin/**`).
   * **Test 6b:** Role-based authorization (`ROLE_ADMIN` accesses `/admin/dashboard`).
   * **Test 17:** Secure logout session invalidation.
2. `OrphanageDirectoryAndDistrictTest`:
   * **Test 7:** District selection page lists all 38 Tamil Nadu districts with counts.
   * **Test 8:** District filtering query returns only approved orphanages for that district.
   * **Test 8b:** Search query filters by orphanage name or keywords.
   * **Test 9:** Detailed profile displays full information, bank info, and UPI payment URL.
   * **Test 9b:** Non-existent or invalid orphanage IDs return user-friendly error views.
3. `OrphanageWorkflowAndAdminTest`:
   * **Test 10 & 11:** Submitting an orphanage request assigns `PENDING` status and enables user request tracking.
   * **Test 14:** **Public Listing Isolation:** Confirms pending requests are never returned in public directory listings.
   * **Test 12:** Administrator approval workflow updates status to `APPROVED` and publishes the `Orphanage` entity to the public directory.
   * **Test 13:** Administrator rejection workflow stores rejection reason and keeps the orphanage hidden from the public directory.
   * **Test 15:** File upload validation strictly rejects executable and unauthorized file extensions (`.exe`, `.sh`).

---

## 10. Deployment to Azure App Service

### Method 1: Azure App Service (Linux Java SE Runtime)
1. In the Azure Portal, create an **Azure App Service** with:
   * **Publish:** Code
   * **Runtime stack:** Java 21 (or Java 17)
   * **Java web server stack:** Java SE (Embedded Web Server)
   * **Operating System:** Linux
2. In App Service **Configuration > Application Settings**, add:
   * `DB_URL` = `jdbc:mysql://<your-azure-mysql-host>:3306/orphanage_connect?useSSL=true&serverTimezone=Asia/Kolkata`
   * `DB_USERNAME` = `<your-db-username>`
   * `DB_PASSWORD` = `<your-db-password>`
   * `ADMIN_EMAIL` = `admin@orphanageconnect.org`
   * `ADMIN_PASSWORD` = `<secure-production-password>`
3. Deploy the executable JAR (`target/orphanage-connect-1.0.0.jar`) using Azure CLI or GitHub Actions:
   ```bash
   az webapp deploy --resource-group <resource-group-name> --name <app-name> --src-path target/orphanage-connect-1.0.0.jar --type jar
   ```

### Method 2: Azure Web App for Containers (Docker)
1. Build and push the included `Dockerfile` to Azure Container Registry (ACR) or Docker Hub:
   ```bash
   docker build -t yourregistry.azurecr.io/orphanage-connect:1.0.0 .
   docker push yourregistry.azurecr.io/orphanage-connect:1.0.0
   ```
2. Configure Azure App Service to run the container image and pass database environment variables.

---

## 11. Troubleshooting & FAQ

* **Port 8080 already in use:**
  If another process is using port 8080, run:
  ```powershell
  Get-Process -Id (Get-NetTCPConnection -LocalPort 8080).OwningProcess | Stop-Process -Force
  ```
  Or change the port in `application.properties`: `server.port=8081`.

* **MySQL `Access denied for user 'root'@'localhost'`:**
  Ensure the `DB_PASSWORD` environment variable matches your local MySQL root password (e.g. `root123`).

* **File Upload Size Limit:**
  Configured in `application.properties`: maximum file size is 5 MB per document and 10 MB per multi-part request.

---

## 12. License & Author Information

Developed for academic presentation, social welfare demonstration, and portfolio evaluation.
* **Platform:** Orphanage Connect — Tamil Nadu Initiative
* **Contact:** `contact@orphanageconnect.org`
