# 🚗 DriveEase — Online Vehicle Rental System
**VU Final Year Project | Web Programming | Spring Boot**

Supervisor: **Umra Naeem** | umra.naeem@vu.edu.pk | Skype: umra.naeem

---

## 📋 Project Overview
DriveEase is a full-stack online vehicle rental system built with Spring Boot, Thymeleaf, MySQL, and custom HTML/CSS/JS. It allows customers to browse, book, and manage vehicle rentals online — and gives admins full control over the fleet, bookings, and customers.

---

## 🛠️ Tech Stack
| Layer | Technology |
|-------|-----------|
| Backend | Java 17, Spring Boot 3.2, Spring Security |
| ORM | Hibernate, Spring Data JPA |
| Frontend | Thymeleaf, HTML5, CSS3, JavaScript, Bootstrap Icons |
| Database | MySQL 8.x |
| Build | Maven |
| Auth | BCrypt + Spring Security Form Login |

---

## 🚀 Quick Start

### 1. Prerequisites
- Java 17+
- Maven 3.8+
- MySQL 8.x running on port 3306

### 2. Database Setup
```sql
CREATE DATABASE vehicle_rental_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

### 3. Configure application.properties
Edit `src/main/resources/application.properties`:
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/vehicle_rental_db?useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=YOUR_PASSWORD
```

### 4. Run the Application
```bash
mvn spring-boot:run
```
Visit: **http://localhost:8080**

---

## 🔑 Default Login Credentials

| Role | Email | Password |
|------|-------|----------|
| **Admin** | admin@driveease.pk | admin123 |
| **Customer** | customer@driveease.pk | customer123 |

> These are auto-seeded on first run. Change them immediately in production.

---

## 📂 Project Structure
```
src/main/java/com/vehiclerental/
├── VehicleRentalApplication.java      ← Main entry point
├── config/
│   ├── SecurityConfig.java            ← Spring Security setup
│   ├── DataInitializer.java           ← Seeds demo data on startup
│   └── WebConfig.java                 ← Static resource config
├── controller/
│   ├── HomeController.java            ← Public pages (/, /vehicles, /about)
│   ├── AuthController.java            ← Login / Register
│   ├── AdminController.java           ← All /admin/** routes
│   └── CustomerController.java        ← All /customer/** routes
├── model/
│   ├── User.java                      ← Customer + Admin entity
│   ├── Vehicle.java                   ← Vehicle entity
│   └── Booking.java                   ← Booking entity
├── repository/
│   ├── UserRepository.java
│   ├── VehicleRepository.java
│   └── BookingRepository.java
├── service/
│   ├── UserService.java
│   ├── VehicleService.java
│   └── BookingService.java
└── exception/
    └── GlobalExceptionHandler.java

src/main/resources/
├── application.properties
├── templates/
│   ├── fragments/layout.html          ← Shared navbar/footer fragments
│   ├── home.html                      ← Public homepage
│   ├── vehicles.html                  ← Public fleet browser
│   ├── vehicle-detail.html            ← Public vehicle detail
│   ├── about.html / contact.html
│   ├── auth/login.html                ← Login page
│   ├── auth/register.html             ← Registration page
│   ├── admin/                         ← All admin panel pages
│   │   ├── dashboard.html
│   │   ├── vehicles.html / vehicle-form.html
│   │   ├── bookings.html / booking-detail.html
│   │   └── customers.html / customer-detail.html
│   └── customer/                      ← Customer portal pages
│       ├── dashboard.html
│       ├── vehicles.html
│       ├── booking-form.html
│       ├── bookings.html / booking-detail.html
│       └── profile.html
└── static/
    ├── css/style.css                  ← Complete design system
    └── js/main.js                     ← Frontend logic
```

---

## 🎯 Functional Requirements Covered

### Customer Features
- ✅ Register with age validation (18+)
- ✅ Browse vehicles by category (Car, Bus, Truck, Wagon, Bicycle, etc.)
- ✅ View vehicle details (make, model, year, color, specs, features)
- ✅ Check availability by date range
- ✅ Fill and submit booking form
- ✅ Online / Cash payment selection
- ✅ Cancel reservation with reason
- ✅ View membership discounts (Silver 5%, Gold 10%, Platinum 15%)
- ✅ 24/7 contact page + support info
- ✅ Manage profile

### Admin Features
- ✅ Secure login/logout
- ✅ Dashboard with live stats (vehicles, bookings, revenue)
- ✅ Add / Edit / Delete vehicles with image upload
- ✅ All vehicle categories management
- ✅ Accept or Reject booking requests
- ✅ View full booking list with status filters
- ✅ Update payment status
- ✅ Customer verification (age 18+ enforced)
- ✅ View/manage all customer accounts
- ✅ Suspend/ban accounts
- ✅ Complete MySQL database

---

## 🗄️ Database Tables (auto-created by Hibernate)
- `users` — customers and admins
- `vehicles` — fleet inventory
- `bookings` — all reservation records

---

## 💡 Key Design Decisions
- **BCrypt (strength 12)** for password hashing
- **GST 17%** automatically calculated on all bookings
- **Membership discounts** applied automatically at booking creation
- **Availability check** prevents double-booking for same dates
- **Role-based access** — admins see `/admin/**`, customers see `/customer/**`
- **DataInitializer** seeds 13 demo vehicles + admin + customer on startup
