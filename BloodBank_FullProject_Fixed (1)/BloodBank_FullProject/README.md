# 🩸 Blood Bank Management System

A full-stack web application with Spring Boot backend, SQLite database, and a rich HTML/CSS/JS frontend.

---

## 📦 Project Structure

```
bloodbank-project/
├── backend/                  ← Spring Boot (Java 17) REST API
│   ├── src/main/java/com/bloodbank/
│   │   ├── BloodBankApplication.java
│   │   ├── config/           ← CORS, DataInitializer
│   │   ├── controller/       ← REST Controllers
│   │   ├── model/            ← JPA Entities
│   │   ├── repository/       ← Spring Data JPA Repos
│   │   └── service/          ← Business Logic
│   ├── src/main/resources/
│   │   └── application.properties
│   └── pom.xml
├── frontend/                 ← Vanilla HTML/CSS/JS
│   ├── index.html            ← Login Page (3-role selector)
│   ├── pages/
│   │   ├── admin.html        ← Super Admin Dashboard
│   │   ├── coordinator.html  ← Blood Bank Coordinator Dashboard
│   │   └── hospital.html     ← Hospital Portal Dashboard
│   ├── css/style.css
│   └── js/config.js
└── postman/
    └── BloodBank_API_Collection.json
```

---

## 🚀 Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+
- Any modern web browser

### Step 1: Start the Backend

```bash
cd backend
mvn spring-boot:run
```

The backend will start on **http://localhost:8070**

SQLite database file `bloodbank.db` is auto-created in the backend folder.

### Step 2: Open the Frontend

Open `frontend/index.html` in your browser.

> **Tip:** Use VS Code Live Server or Python HTTP server:
> ```bash
> cd frontend
> python -m http.server 3000
> # Then open http://localhost:3000
> ```

---

## 🔑 Default Login Credentials

| Role | Username/ID | Email | Password |
|------|-------------|-------|----------|
| Super Admin | `superadmin` | — | `admin123` |
| Coordinator | `coordinator` | — | `coord123` |
| Hospital | ID: `1` | `hospital@bloodbank.com` | `hospital123` |

---

## 🌐 API Endpoints (Port 8070)

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/admin/login` | Super Admin login |
| POST | `/api/auth/coordinator/login` | Coordinator login |
| POST | `/api/auth/hospital/login` | Hospital login |

### Donors
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/donors/register` | Register donor |
| GET | `/api/donors` | Get all donors |
| POST | `/api/donors/{id}/donate` | Record donation |

### Hospitals
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/hospitals` | Add hospital |
| GET | `/api/hospitals` | Get all hospitals |

### Coordinators
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/coordinators` | Add coordinator |
| GET | `/api/coordinators` | Get all coordinators |

### Blood Bags
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/blood-bags` | Get all blood bags |
| GET | `/api/blood-bags/today` | Today's donations |
| GET | `/api/blood-bags/date-range?startDate=&endDate=` | Date range |

### Stock
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/stock` | Blood stock summary |
| GET | `/api/stock/dashboard` | Dashboard stats |
| GET | `/api/stock/urgency` | Urgency dashboard |

### Blood Requests
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/requests` | Create request |
| GET | `/api/requests` | Get all requests |
| GET | `/api/requests/hospital/{id}` | Hospital's requests |
| POST | `/api/requests/{id}/process` | Process request |

### Invoices
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/invoices` | Get all invoices |
| GET | `/api/invoices/hospital/{id}` | Hospital invoices |
| POST | `/api/invoices/{number}/pay` | Pay invoice |

---

## 🗄️ Database (SQLite)

The database `bloodbank.db` is created automatically in the `backend/` folder.

**Tables:**
- `donors` — Donor records
- `hospitals` — Hospital records
- `coordinators` — Blood bank coordinator accounts
- `blood_bags` — Individual blood bag inventory
- `blood_requests` — Hospital blood requests
- `invoices` — Generated invoices

All data persists across restarts automatically via SQLite.

---

## 📮 Postman

1. Open Postman
2. Import → `postman/BloodBank_API_Collection.json`
3. Collection variable `baseUrl` is set to `http://localhost:8070/api`
4. Run requests in order: Login → Register Donor → Donate → Request → Process

---

## 💰 Blood Prices

| Blood Group | Price/Unit |
|-------------|------------|
| A+ | ₹2,500 |
| A- | ₹3,000 |
| B+ | ₹2,500 |
| B- | ₹3,000 |
| AB+ | ₹3,500 |
| AB- | ₹4,000 |
| O+ | ₹2,800 |
| O- | ₹3,500 |

---

## 🔧 Build JAR (for deployment)

```bash
cd backend
mvn clean package -DskipTests
java -jar target/bloodbank-backend-1.0.0.jar
```
