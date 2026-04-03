# VotingSys - Reality Show Voting System

A comprehensive web-based voting system for reality shows built with Spring Boot, featuring real-time voting, fraud
detection, and comprehensive admin management.

## 🎯 Project Overview

**VotingSys** is a production-ready voting platform designed for reality TV shows, enabling viewers to vote for their
favorite contestants while providing robust administration tools and fraud prevention mechanisms.

### 🏆 Key Features

- **Multi-Role Authentication** - Admin, User, Contestant, Sponsor roles
- **Real-time Voting System** - Live vote counting and results
- **Fraud Detection** - Rate limiting, IP monitoring, suspicious activity detection
- **Admin Management** - Complete CRUD operations for users, shows, and contestants
- **Analytics & Reporting** - Comprehensive dashboards with Excel export
- **Advertisement System** - Sponsor ad management with impression/click tracking
- **Social Media Integration** - OAuth2 login (Google, Facebook)
- **Responsive Design** - Mobile-friendly Bootstrap interface
- **Email Notifications** - Welcome emails, winner announcements

## 👥 Team Members

- **K. Paviththiran** (IT24101651) - Team Lead & Backend Developer
- **L. Nishana** (IT24100291) - Frontend Developer & UI/UX
- **P. Visakithan** (IT24100181) - Database Designer & Security
- **U. Paranika** (IT24100336) - Testing & Quality Assurance
- **B. Arunram** (IT24101941) - Analytics & Reporting
- **A. Danusika** (IT24101192) - Documentation & Deployment

## 🛠️ Technology Stack

### Backend

- **Framework:** Spring Boot 3.2+
- **Security:** Spring Security 6+ with OAuth2
- **Database:** MySQL 8.0+
- **ORM:** JPA/Hibernate
- **Template Engine:** Thymeleaf
- **Build Tool:** Maven

### Frontend

- **CSS Framework:** Bootstrap 5.3
- **Icons:** Bootstrap Icons
- **JavaScript:** Vanilla JS with modern ES6+
- **Responsive Design:** Mobile-first approach

### Development Tools

- **IDE:** IntelliJ IDEA / Eclipse
- **Version Control:** Git
- **Database Tools:** MySQL Workbench
- **Testing:** JUnit 5, Spring Boot Test

## 🚀 Quick Start

### Prerequisites

- **Java 21+** (JDK)
- **MySQL 8.0+**
- **Maven 3.6+**
- **Git**

### Installation

1. **Database Setup**
   ```sql
   CREATE DATABASE votingsys;
   CREATE USER 'votingsys_user'@'localhost' IDENTIFIED BY 'your_password';
   GRANT ALL PRIVILEGES ON votingsys.* TO 'votingsys_user'@'localhost';
   FLUSH PRIVILEGES;
   ```

2. **Configure Application Properties**
   ```properties
   # src/main/resources/application.properties
   spring.datasource.url=jdbc:mysql://localhost:3306/votingsys
   spring.datasource.username=votingsys_user
   spring.datasource.password=your_password
   
   # Email Configuration (Optional)
   spring.mail.host=smtp.gmail.com
   spring.mail.port=587
   spring.mail.username=your-email@gmail.com
   spring.mail.password=your-app-password
   ```

3. **Build and Run**
   ```bash
   mvn clean install
   mvn spring-boot:run
   ```

4. **Access the Application**
    - **URL:** http://localhost:8080
    - **Admin Login:** admin / password123
    - **Sample Users:** john_doe, jane_smith / password123

## 📊 User Roles & Permissions

### 🔐 Admin (System Administrator)

- **Dashboard Access:** `/admin/dashboard`
- **Permissions:**
    - Manage all users (CRUD operations)
    - Create and manage shows
    - Add/remove contestants
    - View analytics and reports
    - Monitor fraud detection
    - Export data to Excel
    - Send email notifications

### 👤 User (Voter)

- **Dashboard Access:** `/` (Home page)
- **Permissions:**
    - View shows and contestants
    - Vote for contestants (rate limited)
    - View voting history
    - Update profile information
    - Social media login

### 🎭 Contestant

- **Dashboard Access:** `/contestant/dashboard`
- **Permissions:**
    - View personal statistics
    - Update profile and bio
    - Share voting links on social media
    - View vote counts and rankings

### 💼 Sponsor

- **Dashboard Access:** `/sponsor/dashboard`
- **Permissions:**
    - Create and manage advertisements
    - View ad performance metrics
    - Target specific audiences
    - Track impressions and clicks

## 🏗️ Project Structure

```
src/
├── main/
│   ├── java/com/votingSys/
│   │   ├── config/          # Configuration classes
│   │   ├── controller/      # REST controllers
│   │   ├── model/          # JPA entities
│   │   ├── repository/     # Data access layer
│   │   ├── service/        # Business logic
│   │   └── VotingSysApplication.java
│   └── resources/
│       ├── templates/      # Thymeleaf templates
│       ├── static/         # CSS, JS, images
│       └── application.properties
└── test/                   # Unit and integration tests
```

## 🔒 Security Features

### Authentication & Authorization

- **Spring Security** with role-based access control
- **OAuth2 Integration** (Google, Facebook)
- **Session Management** with CSRF protection
- **Password Encryption** using BCrypt

### Fraud Detection

- **Rate Limiting:** 10 votes per hour per IP
- **IP Monitoring:** Geolocation tracking
- **Suspicious Activity Detection:** Automated blocking
- **Admin Monitoring:** Real-time fraud dashboard

## 📈 Key Features Breakdown

### Voting System

- **One Vote Per User** per contestant per round
- **Real-time Vote Counting** with live updates
- **Vote History** tracking for all users
- **Fraud Prevention** with multiple security layers

### Admin Management

- **User Management:** Complete CRUD operations
- **Show Management:** Create, edit, complete shows
- **Contestant Management:** Three creation methods
    - Create new contestants
    - Select from registered users
    - Add existing contestants from other shows

### Analytics & Reporting

- **Comprehensive Dashboards** with real-time data
- **Excel Export** functionality for all data
- **Vote Analytics** with demographic breakdowns
- **Performance Metrics** for shows and contestants

### Advertisement System

- **Multiple Placement Types:** Banner, Sidebar, Voting Modal, Results Page
- **Audience Targeting:** Casual viewers, dedicated fans, all users
- **Performance Tracking:** Impressions and click tracking
- **Sponsor Management:** Complete ad lifecycle management

## 🧪 Testing

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=UserServiceTest

# Run with coverage
mvn test jacoco:report
```

### Test Coverage

- **Unit Tests:** Service layer business logic
- **Integration Tests:** Controller endpoints
- **Security Tests:** Authentication and authorization
- **Database Tests:** Repository layer operations

## 📊 Database Schema

### Core Tables

- **users** - User accounts and authentication
- **shows** - Reality show information
- **contestants** - Contestant profiles and statistics
- **votes** - Voting records and history
- **advertisements** - Sponsor ad management
- **fraud_detection_logs** - Security monitoring

### Relationships

- Users → Votes (One-to-Many)
- Shows → Contestants (One-to-Many)
- Contestants → Votes (One-to-Many)
- Users → Advertisements (One-to-Many)

## 🚀 Deployment

### Production Checklist

- [ ] Update database credentials
- [ ] Configure email settings
- [ ] Set up OAuth2 credentials
- [ ] Enable HTTPS
- [ ] Configure logging levels
- [ ] Set up monitoring
- [ ] Database backup strategy

### Environment Variables

```bash
export DB_URL=jdbc:mysql://prod-server:3306/votingsys
export DB_USERNAME=prod_user
export DB_PASSWORD=secure_password
export MAIL_USERNAME=notifications@yourcompany.com
export MAIL_PASSWORD=secure_app_password
```

## 📚 API Documentation

### Key Endpoints

#### Authentication

- `POST /auth/login` - User login
- `POST /auth/register` - User registration
- `POST /auth/logout` - User logout

#### Voting

- `POST /vote/{contestantId}` - Cast a vote
- `GET /vote/history` - User voting history

#### Admin

- `GET /admin/users` - List all users
- `POST /admin/users/{id}/edit` - Update user
- `DELETE /admin/users/{id}/delete` - Delete user

#### Analytics

- `GET /analytics/dashboard` - Analytics dashboard
- `GET /analytics/export` - Export data to Excel

## 🐛 Troubleshooting

### Common Issues

1. **Database Connection Failed**
    - Check MySQL service is running
    - Verify credentials in application.properties
    - Ensure database exists

2. **Email Not Sending**
    - Verify SMTP settings
    - Check app password for Gmail
    - Ensure firewall allows SMTP traffic

3. **OAuth2 Login Issues**
    - Verify client ID and secret
    - Check redirect URIs in OAuth2 console
    - Ensure proper scopes are configured

4. **Session Issues After Reload**
    - Clear browser cache and cookies
    - Check GlobalControllerAdvice is working
    - Verify session configuration

## 📞 Support & Contact

### Development Team

- **Technical Lead:** K. Paviththiran (paviththiran@example.com)
- **Project Manager:** L. Nishana (nishana@example.com)

### Resources

- **Documentation:** [Project Wiki](link-to-wiki)
- **Issue Tracking:** [GitHub Issues](link-to-issues)
- **Team Chat:** [Slack/Discord](link-to-chat)

## 📄 License

This project is developed as part of an academic assignment for [University Name]. All rights reserved by the
development team.

## 🎯 Project Status

**Current Version:** 1.0.0  
**Status:** ✅ Production Ready  
**Last Updated:** September 28, 2025  
**Completion:** 96% (23/24 user stories implemented)

---

**Built with ❤️ by Team VotingSys**
