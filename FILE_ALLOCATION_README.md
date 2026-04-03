# 📁 **VotingSys - Complete File Allocation & Team Responsibilities**

## 📋 **Document Overview**

This document provides a **complete file allocation** showing which team member is responsible for which functionality
based on the use case scenarios. Each file is mapped to specific team members and their assigned functionalities.

---

## 👥 **Team Member Responsibilities**

### **1. U.Paranika (IT24100336) - Registration/Login & Profile Management**

#### **📁 Files Under Responsibility:**

```
📁 Authentication & Registration System:
├── 🎮 Controllers:
│   ├── src/main/java/com/votingSys/controller/AuthController.java
│   └── src/main/java/com/votingSys/controller/UserProfileController.java
├── 📋 DTOs:
│   ├── src/main/java/com/votingSys/dto/UserRegistrationDto.java
│   └── src/main/java/com/votingSys/dto/UserProfileDto.java
├── 🧠 Services:
│   ├── src/main/java/com/votingSys/service/UserService.java
│   └── src/main/java/com/votingSys/service/UserProfileService.java
├── 🌐 Templates:
│   ├── src/main/resources/templates/auth/login.html
│   ├── src/main/resources/templates/auth/register.html
│   ├── src/main/resources/templates/profile/view.html
│   └── src/main/resources/templates/profile/edit.html
└── 🔐 Security:
    ├── src/main/java/com/votingSys/config/SecurityConfig.java
    └── src/main/java/com/votingSys/config/CustomAuthenticationSuccessHandler.java
```

#### **🎯 CRUD Operations:**

- ✅ **Create User** - User registration functionality
- ✅ **Read User** - User profile viewing
- ✅ **Update User** - Profile information editing
- ✅ **Login/Logout** - Authentication system
- ✅ **Session Management** - User session handling

---

### **2. L.Nishana (IT24100291) - Show & Contestant Display**

#### **📁 Files Under Responsibility:**

```
📁 Show & Contestant Display System:
├── 🎮 Controllers:
│   ├── src/main/java/com/votingSys/controller/ShowController.java
│   └── src/main/java/com/votingSys/controller/ViewController.java
├── 🧠 Services:
│   └── src/main/java/com/votingSys/service/ShowService.java
├── 🗄️ Models:
│   ├── src/main/java/com/votingSys/model/Show.java
│   └── src/main/java/com/votingSys/model/Contestant.java
├── 💾 Repositories:
│   ├── src/main/java/com/votingSys/repository/ShowRepository.java
│   └── src/main/java/com/votingSys/repository/ContestantRepository.java
├── 🌐 Templates:
│   ├── src/main/resources/templates/shows/list.html
│   ├── src/main/resources/templates/shows/details.html
│   ├── src/main/resources/templates/shows/vote.html
│   ├── src/main/resources/templates/contestant/dashboard.html
│   └── src/main/resources/templates/contestant/profile.html
└── 🎨 Static Files:
    └── src/main/resources/static/index.html
```

#### **🎯 CRUD Operations:**

- ✅ **Read Shows** - Display all available shows
- ✅ **Read Contestants** - Display contestants for each show
- ✅ **Show Details** - Detailed show information display
- ✅ **Contestant Profiles** - Individual contestant information
- ✅ **Public Display** - Non-authenticated user viewing

---

### **3. K.Paviththiran (IT24101651) - Voting Mechanism**

#### **📁 Files Under Responsibility:**

```
📁 Voting System:
├── 🎮 Controllers:
│   └── src/main/java/com/votingSys/controller/VotingController.java
├── 🧠 Services:
│   ├── src/main/java/com/votingSys/service/VotingService.java
│   └── src/main/java/com/votingSys/service/FraudDetectionService.java
├── 🗄️ Models:
│   ├── src/main/java/com/votingSys/model/Vote.java
│   └── src/main/java/com/votingSys/model/VotingHistory.java
├── 💾 Repositories:
│   ├── src/main/java/com/votingSys/repository/VoteRepository.java
│   └── src/main/java/com/votingSys/repository/VotingHistoryRepository.java
├── 🌐 Templates:
│   ├── src/main/resources/templates/shows/vote.html
│   └── src/main/resources/templates/profile/history.html
└── 🔐 Security:
    └── src/main/java/com/votingSys/service/FraudDetectionService.java
```

#### **🎯 CRUD Operations:**

- ✅ **Create Vote** - Vote casting functionality
- ✅ **Read Voting History** - User's voting history display
- ✅ **Vote Validation** - Prevent duplicate votes
- ✅ **Fraud Detection** - Rate limiting and security checks
- ✅ **Vote Processing** - Complete vote workflow

---

### **4. P.Visakithan (IT24100181) - Live Vote Count Display**

#### **📁 Files Under Responsibility:**

```
📁 Live Vote Count & Real-time Updates:
├── 🎮 Controllers:
│   └── src/main/java/com/votingSys/controller/VotingController.java
├── 🧠 Services:
│   ├── src/main/java/com/votingSys/service/VotingService.java
│   └── src/main/java/com/votingSys/service/ContestantService.java
├── 💾 Repositories:
│   └── src/main/java/com/votingSys/repository/VoteRepository.java
├── 🌐 Templates:
│   ├── src/main/resources/templates/shows/vote.html
│   ├── src/main/resources/templates/shows/details.html
│   └── src/main/resources/templates/contestant/stats.html
└── 📊 Analytics:
    └── src/main/java/com/votingSys/service/AnalyticsService.java
```

#### **🎯 CRUD Operations:**

- ✅ **Read Live Vote Counts** - Real-time vote tally display
- ✅ **Vote Count Updates** - Live increment of vote numbers
- ✅ **Real-time Display** - Auto-refresh vote statistics
- ✅ **Vote Statistics** - Contestant ranking and percentages
- ✅ **Live Updates** - WebSocket or polling-based updates

---

### **5. A.Danusika (IT24101192) - Admin Panel**

#### **📁 Files Under Responsibility:**

```
📁 Admin Panel & Management System:
├── 🎮 Controllers:
│   ├── src/main/java/com/votingSys/controller/AdminController.java
│   └── src/main/java/com/votingSys/controller/ExportController.java
├── 🧠 Services:
│   ├── src/main/java/com/votingSys/service/ExportService.java
│   └── src/main/java/com/votingSys/service/AnalyticsService.java
├── 🌐 Templates:
│   ├── src/main/resources/templates/admin/dashboard.html
│   ├── src/main/resources/templates/admin/users/list.html
│   ├── src/main/resources/templates/admin/users/view.html
│   ├── src/main/resources/templates/admin/users/edit.html
│   ├── src/main/resources/templates/admin/shows/list.html
│   ├── src/main/resources/templates/admin/shows/create.html
│   ├── src/main/resources/templates/admin/shows/edit.html
│   ├── src/main/resources/templates/admin/contestants/list.html
│   ├── src/main/resources/templates/admin/contestants/create.html
│   └── src/main/resources/templates/admin/winners.html
└── 📊 Export:
    └── src/main/java/com/votingSys/service/ExportService.java
```

#### **🎯 CRUD Operations:**

- ✅ **Admin Dashboard** - Complete admin panel management
- ✅ **User Management** - Full CRUD for users
- ✅ **Show Management** - Full CRUD for shows
- ✅ **Contestant Management** - Full CRUD for contestants
- ✅ **Export Functionality** - Excel report generation
- ✅ **Admin Analytics** - Dashboard statistics and monitoring

---

### **6. B.Arunram (IT24101941) - Result Generator**

#### **📁 Files Under Responsibility:**

```
📁 Winner Management & Result Generation:
├── 🎮 Controllers:
│   └── src/main/java/com/votingSys/controller/WinnerController.java
├── 🧠 Services:
│   ├── src/main/java/com/votingSys/service/WinnerService.java
│   └── src/main/java/com/votingSys/service/AutoWinnerAnnouncementService.java
├── 🗄️ Models:
│   └── src/main/java/com/votingSys/model/Winner.java
├── 💾 Repositories:
│   └── src/main/java/com/votingSys/repository/WinnerRepository.java
├── 🌐 Templates:
│   ├── src/main/resources/templates/admin/winners.html
│   ├── src/main/resources/templates/email/winner-announcement.html
│   └── src/main/resources/templates/winner/results.html
├── 📧 Email:
│   ├── src/main/java/com/votingSys/service/EmailNotificationService.java
│   └── src/main/resources/templates/email/winner-announcement.html
└── 📊 Analytics:
    └── src/main/java/com/votingSys/service/AnalyticsService.java
```

#### **🎯 CRUD Operations:**

- ✅ **Generate Results** - Automatic winner determination
- ✅ **Winner Announcement** - Automated winner notifications
- ✅ **Result Display** - Winner information presentation
- ✅ **Email Notifications** - Winner announcement emails
- ✅ **Result Analytics** - Winner statistics and reporting

---

## 🏗️ **Shared/Common Files**

### **📁 Core Infrastructure (All Team Members):**

```
📁 Shared Components:
├── 🏠 Main Application:
│   └── src/main/java/com/votingSys/VotingSysApplication.java
├── ⚙️ Configuration:
│   ├── src/main/java/com/votingSys/config/GlobalControllerAdvice.java
│   ├── src/main/java/com/votingSys/config/PasswordConfig.java
│   └── src/main/resources/application.properties
├── 🗄️ Models:
│   └── src/main/java/com/votingSys/model/User.java
├── 💾 Repositories:
│   └── src/main/java/com/votingSys/repository/UserRepository.java
├── 🧠 Services:
│   ├── src/main/java/com/votingSys/service/EmailService.java
│   └── src/main/java/com/votingSys/service/RateLimitService.java
├── 🌐 Templates:
│   └── src/main/resources/templates/layout/base.html
└── 📚 Documentation:
    ├── README.md
    ├── DATA_FLOW_ARCHITECTURE.md
    └── USER_STORIES.md
```

---

## 📋 **Complete File Responsibility Matrix**

### **🔐 Authentication & Registration (U.Paranika - IT24100336)**

| **File Path**                | **Function**  | **CRUD Operation** | **Description**                            |
|------------------------------|---------------|--------------------|--------------------------------------------|
| `AuthController.java`        | Controller    | Create, Read       | Handles login/registration requests        |
| `UserService.java`           | Service       | Create, Update     | User registration and authentication logic |
| `UserProfileController.java` | Controller    | Read, Update       | Profile management functionality           |
| `UserProfileService.java`    | Service       | Read, Update       | Profile business logic                     |
| `UserRegistrationDto.java`   | DTO           | Create             | Registration form data transfer            |
| `UserProfileDto.java`        | DTO           | Update             | Profile update data transfer               |
| `auth/login.html`            | Template      | Read               | Login form interface                       |
| `auth/register.html`         | Template      | Create             | Registration form interface                |
| `profile/view.html`          | Template      | Read               | Profile display interface                  |
| `profile/edit.html`          | Template      | Update             | Profile editing interface                  |
| `SecurityConfig.java`        | Configuration | All                | Authentication and authorization setup     |

### **🎪 Show & Contestant Display (L.Nishana - IT24100291)**

| **File Path**               | **Function** | **CRUD Operation**   | **Description**              |
|-----------------------------|--------------|----------------------|------------------------------|
| `ShowController.java`       | Controller   | Read                 | Show display and management  |
| `ViewController.java`       | Controller   | Read                 | Public view handling         |
| `ShowService.java`          | Service      | Read, Create, Update | Show business logic          |
| `Show.java`                 | Model        | All                  | Show entity definition       |
| `Contestant.java`           | Model        | All                  | Contestant entity definition |
| `ShowRepository.java`       | Repository   | All                  | Show data access             |
| `ContestantRepository.java` | Repository   | All                  | Contestant data access       |
| `shows/list.html`           | Template     | Read                 | Show listing interface       |
| `shows/details.html`        | Template     | Read                 | Show details display         |
| `shows/vote.html`           | Template     | Read                 | Voting interface             |
| `contestant/dashboard.html` | Template     | Read                 | Contestant dashboard         |
| `contestant/profile.html`   | Template     | Read                 | Contestant profile display   |
| `static/index.html`         | Static       | Read                 | Public landing page          |

### **🗳️ Voting Mechanism (K.Paviththiran - IT24101651)**

| **File Path**                  | **Function** | **CRUD Operation** | **Description**                    |
|--------------------------------|--------------|--------------------|------------------------------------|
| `VotingController.java`        | Controller   | Create             | Vote processing and handling       |
| `VotingService.java`           | Service      | Create             | Vote business logic and validation |
| `FraudDetectionService.java`   | Service      | Create             | Security and fraud detection       |
| `Vote.java`                    | Model        | Create             | Vote entity definition             |
| `VotingHistory.java`           | Model        | Read               | Voting history entity              |
| `VoteRepository.java`          | Repository   | Create, Read       | Vote data access                   |
| `VotingHistoryRepository.java` | Repository   | Read               | Voting history data access         |
| `shows/vote.html`              | Template     | Create             | Vote casting interface             |
| `profile/history.html`         | Template     | Read               | Voting history display             |

### **📊 Live Vote Display (P.Visakithan - IT24100181)**

| **File Path**            | **Function** | **CRUD Operation** | **Description**               |
|--------------------------|--------------|--------------------|-------------------------------|
| `VotingController.java`  | Controller   | Read               | Live vote count retrieval     |
| `VotingService.java`     | Service      | Read, Update       | Vote count updates            |
| `ContestantService.java` | Service      | Read, Update       | Contestant vote management    |
| `VoteRepository.java`    | Repository   | Read               | Vote count queries            |
| `shows/vote.html`        | Template     | Read               | Live vote count display       |
| `shows/details.html`     | Template     | Read               | Real-time vote statistics     |
| `contestant/stats.html`  | Template     | Read               | Contestant statistics display |
| `AnalyticsService.java`  | Service      | Read               | Analytics data aggregation    |

### **👑 Admin Panel (A.Danusika - IT24101192)**

| **File Path**                   | **Function** | **CRUD Operation** | **Description**                    |
|---------------------------------|--------------|--------------------|------------------------------------|
| `AdminController.java`          | Controller   | All                | Complete admin panel functionality |
| `ExportController.java`         | Controller   | Read               | Report export functionality        |
| `ExportService.java`            | Service      | Read               | Excel report generation            |
| `AnalyticsService.java`         | Service      | Read               | Admin analytics and statistics     |
| `admin/dashboard.html`          | Template     | Read               | Admin dashboard interface          |
| `admin/users/list.html`         | Template     | Read               | User management interface          |
| `admin/users/view.html`         | Template     | Read               | Individual user details            |
| `admin/users/edit.html`         | Template     | Update             | User editing interface             |
| `admin/shows/list.html`         | Template     | Read               | Show management interface          |
| `admin/shows/create.html`       | Template     | Create             | Show creation interface            |
| `admin/shows/edit.html`         | Template     | Update             | Show editing interface             |
| `admin/contestants/list.html`   | Template     | Read               | Contestant management              |
| `admin/contestants/create.html` | Template     | Create             | Contestant creation                |
| `admin/winners.html`            | Template     | Read               | Winner management interface        |

### **🏆 Result Generator (B.Arunram - IT24101941)**

| **File Path**                        | **Function** | **CRUD Operation** | **Description**                    |
|--------------------------------------|--------------|--------------------|------------------------------------|
| `WinnerController.java`              | Controller   | Create, Read       | Winner management and announcement |
| `WinnerService.java`                 | Service      | Create, Read       | Winner determination logic         |
| `AutoWinnerAnnouncementService.java` | Service      | Create             | Automatic winner announcement      |
| `Winner.java`                        | Model        | Create, Read       | Winner entity definition           |
| `WinnerRepository.java`              | Repository   | Create, Read       | Winner data access                 |
| `admin/winners.html`                 | Template     | Read               | Winner management interface        |
| `email/winner-announcement.html`     | Template     | Create             | Winner announcement email          |
| `winner/results.html`                | Template     | Read               | Public results display             |
| `EmailNotificationService.java`      | Service      | Create             | Winner notification emails         |

---

## 🎯 **Use Case to File Mapping**

### **Use Case 1: Registration/Login (U.Paranika - IT24100336)**

- **Main Flow Files:** `AuthController.java`, `UserService.java`, `auth/login.html`, `auth/register.html`
- **Authentication Files:** `SecurityConfig.java`, `CustomAuthenticationSuccessHandler.java`
- **Profile Files:** `UserProfileController.java`, `profile/view.html`, `profile/edit.html`

### **Use Case 2: Show/Contestant Display (L.Nishana - IT24100291)**

- **Display Files:** `ShowController.java`, `shows/list.html`, `shows/details.html`
- **Entity Files:** `Show.java`, `Contestant.java`, `ShowRepository.java`, `ContestantRepository.java`
- **Public Files:** `ViewController.java`, `static/index.html`

### **Use Case 3: Voting Mechanism (K.Paviththiran - IT24101651)**

- **Voting Files:** `VotingController.java`, `VotingService.java`, `shows/vote.html`
- **Security Files:** `FraudDetectionService.java`, `RateLimitLog.java`
- **History Files:** `VotingHistory.java`, `profile/history.html`

### **Use Case 4: Live Vote Display (P.Visakithan - IT24100181)**

- **Live Update Files:** `VotingService.java`, `ContestantService.java`
- **Display Files:** `shows/vote.html`, `shows/details.html`, `contestant/stats.html`
- **Analytics Files:** `AnalyticsService.java`

### **Use Case 5: Admin Panel (A.Danusika - IT24101192)**

- **Admin Files:** `AdminController.java`, `admin/dashboard.html`
- **Management Files:** `admin/users/`, `admin/shows/`, `admin/contestants/`
- **Export Files:** `ExportController.java`, `ExportService.java`

### **Use Case 6: Result Generator (B.Arunram - IT24101941)**

- **Winner Files:** `WinnerController.java`, `WinnerService.java`, `admin/winners.html`
- **Announcement Files:** `AutoWinnerAnnouncementService.java`
- **Email Files:** `EmailNotificationService.java`, `email/winner-announcement.html`

---

## 📊 **File Count by Team Member**

| **Team Member**    | **Student ID** | **Files** | **Main Responsibility**                 |
|--------------------|----------------|-----------|-----------------------------------------|
| **U.Paranika**     | IT24100336     | 12 files  | Registration/Login & Profile Management |
| **L.Nishana**      | IT24100291     | 15 files  | Show & Contestant Display               |
| **K.Paviththiran** | IT24101651     | 10 files  | Voting Mechanism                        |
| **P.Visakithan**   | IT24100181     | 8 files   | Live Vote Count Display                 |
| **A.Danusika**     | IT24101192     | 18 files  | Admin Panel                             |
| **B.Arunram**      | IT24101941     | 12 files  | Result Generator                        |

**Total Unique Files:** ~75 files across all functionalities

---

## 🔍 **How to Use This Allocation**

### **For Code Review:**

1. **Find your functionality** in the team member sections above
2. **Locate the specific files** for your use case
3. **Check the CRUD operations** implemented
4. **Review the file communication** patterns

### **For Understanding:**

1. **Each team member** has clearly defined responsibilities
2. **Files are grouped** by functionality and use case
3. **CRUD operations** are mapped to specific files
4. **Communication patterns** are documented

### **For Maintenance:**

1. **Know which files** belong to which team member
2. **Understand the scope** of each functionality
3. **Identify dependencies** between different modules
4. **Plan updates** without affecting other functionalities

This allocation ensures **clear responsibility division**, **easy maintenance**, and **organized development** across
the entire VotingSys project team.