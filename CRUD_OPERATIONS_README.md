# 🔄 **Complete CRUD Operations Guide - All VotingSys Functionalities**

## 📋 **Document Overview**

This document covers **ALL CRUD operations** in the VotingSys project, including user management, show management,
contestant management, voting, advertisements, winners, profiles, and analytics. Each operation is explained with *
*complete file communication chains**, **code examples**, and **step-by-step flow diagrams**.

---

## 🗂️ **Complete CRUD Operations Index**

### **👥 User Management CRUD**

1. **Create User** - User registration with email notification
2. **Read Users** - List all users with role-based display
3. **Read User** - View individual user details and statistics
4. **Update User** - Edit user information, role, and status
5. **Delete User** - Remove user with safety checks
6. **Toggle User Status** - Activate/deactivate user accounts

### **🎪 Show Management CRUD**

1. **Create Show** - Create new reality shows
2. **Read Shows** - List all shows with status indicators
3. **Read Show** - View show details and contestants
4. **Update Show** - Edit show information and settings
5. **Delete Show** - Remove shows (with data integrity checks)
6. **Complete Show** - Mark shows as completed for winner announcement

### **🎭 Contestant Management CRUD**

1. **Create Contestant** - Add contestants to shows (3 methods)
2. **Read Contestants** - List contestants by show
3. **Read Contestant** - View contestant profile and statistics
4. **Update Contestant** - Edit contestant information
5. **Delete Contestant** - Remove contestants from shows
6. **Eliminate Contestant** - Mark contestants as eliminated

### **🗳️ Voting System CRUD**

1. **Create Vote** - Cast votes for contestants
2. **Read Votes** - View voting history and statistics
3. **Vote Validation** - Prevent duplicate votes
4. **Vote Fraud Detection** - Rate limiting and IP monitoring

### **💼 Advertisement Management CRUD**

1. **Create Advertisement** - Create sponsor ads
2. **Read Advertisements** - List ads with performance metrics
3. **Update Advertisement** - Edit ad content and targeting
4. **Delete Advertisement** - Remove ads
5. **Track Ad Performance** - Impression and click tracking

### **🏆 Winner Management CRUD**

1. **Create Winner** - Automatic winner determination
2. **Read Winners** - List all winners by show
3. **Winner Announcement** - Automated winner notifications
4. **Winner Statistics** - Vote counts and percentages

### **👤 Profile Management CRUD**

1. **Update Profile** - User profile editing
2. **Read Profile** - View user profile information
3. **Profile Statistics** - Personal voting statistics

### **📊 Analytics & Reporting CRUD**

1. **Read Analytics** - Dashboard data aggregation
2. **Export Reports** - Excel report generation
3. **Analytics Filtering** - Date range and user filtering

---

## 🗂️ **Table of Contents**

1. **👥 User Management CRUD**
2. **🎪 Show Management CRUD**
3. **🎭 Contestant Management CRUD**
4. **🗳️ Voting System CRUD**
5. **💼 Advertisement Management CRUD**
6. **🏆 Winner Management CRUD**
7. **👤 Profile Management CRUD**
8. **📊 Analytics & Reporting CRUD**
9. **🔐 Security Integration in CRUD**
10. **💾 Database Integration**

---

## 👥 **1. User Management CRUD**

### **1.1 Create User (User Registration)**

#### **Complete Registration Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    USER REGISTRATION FLOW                           │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 1: User visits registration page                           │
│  📁 File: templates/auth/register.html                              │
│  🔗 URL: /auth/register                                              │
│  🛡️ Security: Public access allowed                                 │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 2: User fills and submits form                             │
│  📦 Data: username, email, password                                 │
│  🔗 Form submits POST to: /auth/register                            │
│  📁 File: AuthController.java                                        │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 3: Controller receives form data                            │
│  📁 File: AuthController.java                                        │
│  ✅ Validation: Check required fields                                │
│  📞 Call: userService.registerUser(dto)                             │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 4: Service processes business logic                         │
│  📁 File: UserService.java                                           │
│  ✅ Validate: Username uniqueness, email format                      │
│  🔒 Encrypt: Password with BCrypt                                    │
│  👤 Create: New User object                                          │
│  📞 Call: userRepository.save(user)                                  │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 5: Repository saves to database                             │
│  📁 File: UserRepository.java                                        │
│  🔄 Generate: INSERT INTO users (...) VALUES (...)                   │
│  🗄️ Database: MySQL executes INSERT                                 │
│  📦 Return: User object with generated ID                            │
├─────────────────────────────────────────────────────────────────────┤
│  📧 Step 6: Send welcome email                                       │
│  📁 File: EmailService.java                                          │
│  📞 Call: emailService.sendWelcomeEmail()                            │
│  🔗 SMTP: Gmail SMTP server sends email                             │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 7: Success response                                         │
│  📁 File: AuthController.java                                        │
│  📨 Message: "Registration successful!"                              │
│  🔄 Redirect: /auth/login                                            │
└─────────────────────────────────────────────────────────────────────┘
```

#### **Controller Implementation**

```java
// 📁 File: src/main/java/com/votingSys/controller/AuthController.java

@Controller
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private EmailService emailService;

    @PostMapping("/register")
    public String registerUser(@ModelAttribute UserRegistrationDto registrationDto,
                              RedirectAttributes redirectAttributes) {

        try {
            // 📞 CONTROLLER → SERVICE Communication
            User user = userService.registerUser(registrationDto);
            // 📦 SENDS: registrationDto (username, email, password)
            // 📦 RECEIVES: User object with ID from database

            // 📞 CONTROLLER → SERVICE Communication
            emailService.sendWelcomeEmail(user.getEmail(), user.getUsername());
            // 📦 SENDS: user's email and username
            // 📦 RECEIVES: void (email sent successfully)

            redirectAttributes.addFlashAttribute("success", "Registration successful!");
            return "redirect:/auth/login";

        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/auth/register";
        }
    }
}
```

### **1.2 Read Users (List All Users)**

#### **User List Display Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    USER LIST DISPLAY FLOW                            │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin visits user management page                        │
│  📁 File: templates/admin/users/list.html                            │
│  🔗 URL: /admin/users                                                │
│  🛡️ Security: ADMIN role required                                   │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller handles request                               │
│  📁 File: AdminController.java                                       │
│  🔐 Check: User has ADMIN role in session                            │
│  📞 Call: userService.getAllUsers()                                  │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service retrieves all users                              │
│  📁 File: UserService.java                                           │
│  📞 Call: userRepository.findAll()                                   │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Repository queries database                              │
│  📁 File: UserRepository.java                                        │
│  🔄 Generate: SELECT * FROM users                                    │
│  🗄️ MySQL returns all user records                                  │
│  📦 Convert: Database rows → User objects                            │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 5: Controller prepares display data                         │
│  📁 File: AdminController.java                                       │
│  📦 Model: users (List<User>)                                        │
│  📄 Return: "admin/users/list"                                       │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 6: Template renders user table                              │
│  📁 File: templates/admin/users/list.html                            │
│  🔄 Loop: <tr th:each="user : ${users}">                             │
│  📝 Display: ${user.username}, ${user.email}, ${user.role}           │
├─────────────────────────────────────────────────────────────────────┤
│  👀 Step 7: Admin sees formatted user list                           │
│  🎨 Features: Role badges, status indicators, action buttons         │
└─────────────────────────────────────────────────────────────────────┘
```

#### **Controller Implementation**

```java
// 📁 File: src/main/java/com/votingSys/controller/AdminController.java

@GetMapping("/users")
public String manageUsers(Model model, HttpSession session) {
    // 1. 🔐 SECURITY CHECK
    User.Role userRole = (User.Role) session.getAttribute("userRole");
    if (userRole != User.Role.ADMIN) {
        return "redirect:/shows";
    }

    // 2. 📞 CONTROLLER → SERVICE Communication
    List<User> users = userService.getAllUsers();
    // 📦 SENDS: nothing
    // 📦 RECEIVES: List<User> from database

    // 3. 📊 CONTROLLER → TEMPLATE Communication
    model.addAttribute("users", users);
    // Template can access ${users} to loop through

    return "admin/users/list";
}
```

### **1.3 Update User (Edit User Information)**

#### **User Update Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    USER UPDATE FLOW                                  │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin visits user edit page                              │
│  📁 File: templates/admin/users/edit.html                            │
│  🔗 URL: /admin/users/18/edit                                        │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller loads current user data                       │
│  📁 File: AdminController.java                                       │
│  📍 Extract: @PathVariable Long id                                   │
│  📞 Call: userService.getUserById(18)                                │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 3: Repository fetches user from database                    │
│  📁 File: UserRepository.java                                        │
│  🔄 SQL: SELECT * FROM users WHERE id = 18                          │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 4: Controller prepares form data                            │
│  📁 File: AdminController.java                                       │
│  📦 Model: user (current user data)                                  │
│  📄 Return: "admin/users/edit"                                       │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 5: Template renders form with current values                │
│  📁 File: templates/admin/users/edit.html                            │
│  📝 Form fields filled with: ${user.username}, ${user.email}         │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 6: Admin modifies user information                          │
│  ✏️ Changes: username, email, role, status                          │
│  🔗 Form submits POST to: /admin/users/18/edit                       │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 7: Controller receives updated data                         │
│  📁 File: AdminController.java                                       │
│  📦 Receives: @RequestParam String username, email, role, isActive   │
│  📞 Call: userService.updateUser(id, username, email, role, isActive)│
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 8: Service validates and updates                             │
│  📁 File: UserService.java                                           │
│  ✅ Validate: Username uniqueness, email format                      │
│  ✏️ Update: User object properties                                   │
│  📞 Call: userRepository.save(updatedUser)                           │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 9: Database updates user record                             │
│  📁 File: UserRepository.java                                        │
│  🔄 SQL: UPDATE users SET username=?, email=?, role=?, is_active=?  │
│  🗄️ MySQL updates the record                                         │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 10: Success response                                        │
│  🔄 Redirect: /admin/users/18                                        │
└─────────────────────────────────────────────────────────────────────┘
```

#### **Controller Update Implementation**

```java
// 📁 File: src/main/java/com/votingSys/controller/AdminController.java

@PostMapping("/users/{id}/edit")
public String updateUser(@PathVariable Long id,
                        @RequestParam String username,
                        @RequestParam String email,
                        @RequestParam User.Role role,
                        @RequestParam Boolean isActive,
                        RedirectAttributes redirectAttributes,
                        HttpSession session) {

    try {
        // 1. 🔐 SECURITY CHECK
        User.Role userRole = (User.Role) session.getAttribute("userRole");
        if (userRole != User.Role.ADMIN) {
            return "redirect:/shows";
        }

        // 2. 📞 CONTROLLER → SERVICE Communication
        userService.updateUser(id, username, email, role, isActive);
        // 📦 SENDS: id, username, email, role, isActive
        // 📦 RECEIVES: void (user updated in database)

        redirectAttributes.addFlashAttribute("success", "User updated successfully!");
        return "redirect:/admin/users/" + id;

    } catch (RuntimeException e) {
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return "redirect:/admin/users/" + id + "/edit";
    }
}
```

### **1.4 Delete User (Remove User)**

#### **User Deletion Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    USER DELETION FLOW                                │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin clicks "Delete" button                             │
│  📁 File: templates/admin/users/list.html                            │
│  ⚠️ JavaScript confirmation: "Are you sure?"                        │
│  👤 Admin confirms deletion                                          │
│  🔗 Form submits POST to: /admin/users/18/delete                     │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller processes delete request                      │
│  📁 File: AdminController.java                                       │
│  📍 Extract: @PathVariable Long id                                   │
│  🛡️ Check: Prevent self-deletion                                    │
│  📞 Call: userService.deleteUser(18)                                 │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service validates deletion                               │
│  📁 File: UserService.java                                           │
│  👤 Verify: User exists in database                                  │
│  🗑️ Delete: User from database                                      │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Repository deletes from database                        │
│  📁 File: UserRepository.java                                        │
│  🔄 SQL: DELETE FROM users WHERE id = 18                            │
│  🔄 CASCADE: DELETE FROM votes WHERE user_id = 18                    │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 5: Success response                                         │
│  🔄 Redirect: /admin/users                                           │
└─────────────────────────────────────────────────────────────────────┘
```

#### **Controller Delete Implementation**

```java
// 📁 File: src/main/java/com/votingSys/controller/AdminController.java

@PostMapping("/users/{id}/delete")
public String deleteUser(@PathVariable Long id,
                        RedirectAttributes redirectAttributes,
                        HttpSession session) {

    try {
        // 1. 🔐 SECURITY CHECK
        User.Role userRole = (User.Role) session.getAttribute("userRole");
        if (userRole != User.Role.ADMIN) {
            return "redirect:/shows";
        }

        // 2. 🛡️ PREVENT SELF-DELETION
        Long currentUserId = (Long) session.getAttribute("userId");
        if (currentUserId != null && currentUserId.equals(id)) {
            redirectAttributes.addFlashAttribute("error", "You cannot delete your own account!");
            return "redirect:/admin/users";
        }

        // 3. 📞 CONTROLLER → SERVICE Communication
        userService.deleteUser(id);
        // 📦 SENDS: user ID to delete
        // 📦 RECEIVES: void (user deleted from database)

        redirectAttributes.addFlashAttribute("success", "User deleted successfully!");
        return "redirect:/admin/users";

    } catch (RuntimeException e) {
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return "redirect:/admin/users";
    }
}
```

---

## 🎪 **2. Show Management CRUD**

### **2.1 Create Show (Create Reality Show)**

#### **Show Creation Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    SHOW CREATION FLOW                                │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin visits show creation page                          │
│  📁 File: templates/admin/shows/create.html                          │
│  🔗 URL: /admin/shows/create                                         │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller displays creation form                        │
│  📁 File: AdminController.java                                       │
│  📄 Return: "admin/shows/create"                                     │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 3: Template renders empty form                              │
│  📁 File: templates/admin/shows/create.html                          │
│  📝 Form fields: title, description                                  │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 4: Admin fills show information                             │
│  📦 Data: title, description                                        │
│  🔗 Form submits POST to: /admin/shows/create                        │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 5: Controller receives show data                            │
│  📁 File: AdminController.java                                       │
│  📞 Call: showService.createShow(title, description)                │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 6: Service creates show entity                              │
│  📁 File: ShowService.java                                           │
│  👤 Create: Show object with title, description                      │
│  📞 Call: showRepository.save(show)                                  │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 7: Database saves show                                      │
│  📁 File: ShowRepository.java                                        │
│  🔄 SQL: INSERT INTO shows (title, description, status, created_at) │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 8: Success response                                         │
│  🔄 Redirect: /admin/shows                                            │
└─────────────────────────────────────────────────────────────────────┘
```

#### **Controller Implementation**

```java
// 📁 File: src/main/java/com/votingSys/controller/AdminController.java

@PostMapping("/shows/create")
public String createShow(@RequestParam String title,
                        @RequestParam String description,
                        RedirectAttributes redirectAttributes,
                        HttpSession session) {

    try {
        // 1. 🔐 SECURITY CHECK
        User.Role userRole = (User.Role) session.getAttribute("userRole");
        if (userRole != User.Role.ADMIN) {
            return "redirect:/shows";
        }

        // 2. 📞 CONTROLLER → SERVICE Communication
        Show show = showService.createShow(title, description);
        // 📦 SENDS: title, description
        // 📦 RECEIVES: Show object with generated ID

        redirectAttributes.addFlashAttribute("success", "Show created successfully!");
        return "redirect:/admin/shows";

    } catch (RuntimeException e) {
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return "redirect:/admin/shows/create";
    }
}
```

### **2.2 Read Shows (List All Shows)**

#### **Show List Display Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    SHOW LIST DISPLAY FLOW                            │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin visits show management page                        │
│  📁 File: templates/admin/shows/list.html                            │
│  🔗 URL: /admin/shows                                                │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller handles request                               │
│  📁 File: AdminController.java                                       │
│  📞 Call: showService.getAllShows()                                  │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service retrieves all shows                              │
│  📁 File: ShowService.java                                           │
│  📞 Call: showRepository.findAll()                                   │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Repository queries database                              │
│  📁 File: ShowRepository.java                                        │
│  🔄 SQL: SELECT * FROM shows                                         │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 5: Controller prepares display data                         │
│  📁 File: AdminController.java                                       │
│  📦 Model: shows (List<Show>)                                        │
│  📄 Return: "admin/shows/list"                                       │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 6: Template renders show table                              │
│  📁 File: templates/admin/shows/list.html                            │
│  🔄 Loop: Display show title, description, status                    │
└─────────────────────────────────────────────────────────────────────┘
```

### **2.3 Update Show (Edit Show Information)**

#### **Show Update Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    SHOW UPDATE FLOW                                  │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin clicks "Edit" on show list                         │
│  🔗 URL: /admin/shows/5/edit                                          │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller loads show data                               │
│  📁 File: AdminController.java                                       │
│  📞 Call: showService.getShowById(5)                                 │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 3: Repository fetches show                                   │
│  📁 File: ShowRepository.java                                        │
│  🔄 SQL: SELECT * FROM shows WHERE id = 5                           │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 4: Controller prepares edit form                            │
│  📁 File: AdminController.java                                       │
│  📦 Model: show (Show object)                                        │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 5: Template renders form with current data                  │
│  📁 File: templates/admin/shows/edit.html                            │
│  📝 Form: ${show.title}, ${show.description}                         │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 6: Admin modifies show information                          │
│  🔗 Form submits POST to: /admin/shows/5/edit                        │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 7: Controller receives updated data                         │
│  📁 File: AdminController.java                                       │
│  📞 Call: showService.updateShow(5, title, description)              │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 8: Service updates show                                     │
│  📁 File: ShowService.java                                           │
│  📞 Call: showRepository.save(updatedShow)                           │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 9: Database updates show record                             │
│  📁 File: ShowRepository.java                                        │
│  🔄 SQL: UPDATE shows SET title=?, description=? WHERE id=5         │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 10: Success response                                        │
│  🔄 Redirect: /admin/shows                                           │
└─────────────────────────────────────────────────────────────────────┘
```

### **2.4 Complete Show (Mark Show as Completed)**

#### **Show Completion Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    SHOW COMPLETION FLOW                              │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin clicks "Complete Show" button                      │
│  📁 File: templates/admin/shows/list.html                            │
│  ⚠️ Confirmation: "Mark show as completed?"                         │
│  🔗 Form submits POST to: /admin/shows/5/complete                    │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller processes completion                          │
│  📁 File: AdminController.java                                       │
│  📞 Call: showService.completeShow(5)                                │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service completes show                                   │
│  📁 File: ShowService.java                                           │
│  ⭐ Get: Show from database                                           │
│  🚫 Set: show.setStatus(Show.Status.COMPLETED)                       │
│  📞 Call: showRepository.save(show)                                  │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Database updates show status                             │
│  📁 File: ShowRepository.java                                        │
│  🔄 SQL: UPDATE shows SET status = 'COMPLETED' WHERE id = 5         │
├─────────────────────────────────────────────────────────────────────┤
│  🏆 Step 5: Trigger winner announcement                             │
│  📁 File: AutoWinnerAnnouncementService.java                        │
│  📞 Call: winnerService.determineWinner(5)                           │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 6: Database creates winner record                          │
│  📁 File: WinnerRepository.java                                      │
│  🔄 SQL: INSERT INTO winners (show_id, contestant_id, vote_count)   │
├─────────────────────────────────────────────────────────────────────┤
│  📧 Step 7: Send winner announcement email                          │
│  📁 File: EmailService.java                                          │
│  📧 Email: Winner announcement to all users                          │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 8: Success response                                         │
│  🔄 Redirect: /admin/dashboard                                       │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 🎭 **3. Contestant Management CRUD**

### **3.1 Create Contestant (Add Contestant to Show)**

#### **Contestant Creation Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    CONTESTANT CREATION FLOW                          │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin visits contestant creation page                    │
│  📁 File: templates/admin/contestants/create.html                   │
│  🔗 URL: /admin/contestants/create/1                                 │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller loads available data                          │
│  📁 File: AdminController.java                                       │
│  📞 Call: showService.getShowById(1)                                 │
│  📞 Call: contestantRepository.findAll()                             │
│  📞 Call: userService.getAllUsers()                                  │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 3: Multiple repository queries                              │
│  📁 File: ShowRepository.java                                        │
│  📁 File: ContestantRepository.java                                  │
│  📁 File: UserRepository.java                                        │
│  🔄 SQL: SELECT * FROM shows WHERE id = 1                           │
│  🔄 SQL: SELECT * FROM contestants                                   │
│  🔄 SQL: SELECT * FROM users                                         │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 4: Controller prepares creation options                     │
│  📁 File: AdminController.java                                       │
│  📦 Model: show, availableContestants, availableUsers                │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 5: Template renders with dynamic data                       │
│  📁 File: templates/admin/contestants/create.html                    │
│  🔄 Loop: Display available users for selection                      │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 6: Admin selects creation method                            │
│  📦 Option 1: Create new contestant                                  │
│  📦 Option 2: Select from existing users                            │
│  📦 Option 3: Add existing contestant from other show               │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 7: Controller processes creation request                     │
│  📁 File: AdminController.java                                       │
│  📞 Call: contestantService.createContestant()                       │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 8: Service creates contestant entity                        │
│  📁 File: ContestantService.java                                     │
│  👤 Get: User object from database                                    │
│  ⭐ Create: Contestant object with show and user relationship         │
│  📞 Call: contestantRepository.save(contestant)                      │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 9: Database saves contestant                                │
│  📁 File: ContestantRepository.java                                  │
│  🔄 SQL: INSERT INTO contestants (show_id, user_id, name, ...)       │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 10: Success response                                        │
│  🔄 Redirect: /admin/contestants/1                                   │
└─────────────────────────────────────────────────────────────────────┘
```

#### **Controller Implementation**

```java
// 📁 File: src/main/java/com/votingSys/controller/AdminController.java

@PostMapping("/contestants/create/{showId}")
public String createContestant(@PathVariable Long showId,
                              @RequestParam String name,
                              @RequestParam String description,
                              @RequestParam(required = false) String imageUrl,
                              RedirectAttributes redirectAttributes,
                              HttpSession session) {

    try {
        // 1. 🔐 SECURITY CHECK
        User.Role userRole = (User.Role) session.getAttribute("userRole");
        if (userRole != User.Role.ADMIN) {
            return "redirect:/shows";
        }

        // 2. 📞 CONTROLLER → SERVICE Communication
        contestantService.createContestant(showId, name, description, imageUrl);
        // 📦 SENDS: showId, name, description, imageUrl
        // 📦 RECEIVES: void (contestant created in database)

        redirectAttributes.addFlashAttribute("success", "Contestant created successfully!");
        return "redirect:/admin/contestants/" + showId;

    } catch (RuntimeException e) {
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return "redirect:/admin/contestants/create/" + showId;
    }
}
```

### **3.2 Read Contestants (List Contestants by Show)**

#### **Contestant List Display Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    CONTESTANT LIST DISPLAY FLOW                      │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin visits contestant management page                  │
│  📁 File: templates/admin/contestants/list.html                      │
│  🔗 URL: /admin/contestants/1                                        │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller handles request                               │
│  📁 File: AdminController.java                                       │
│  📍 Extract: @PathVariable Long showId                               │
│  📞 Call: showService.getShowById(1)                                 │
│  📞 Call: contestantService.getContestantsByShow(1)                  │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service retrieves show and contestants                   │
│  📁 File: ShowService.java                                           │
│  📁 File: ContestantService.java                                     │
│  📞 Call: showRepository.findById(1)                                │
│  📞 Call: contestantRepository.findByShowIdAndIsActive(1, true)      │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Repository queries database                              │
│  📁 File: ShowRepository.java                                        │
│  📁 File: ContestantRepository.java                                  │
│  🔄 SQL: SELECT * FROM shows WHERE id = 1                           │
│  🔄 SQL: SELECT * FROM contestants WHERE show_id = 1 AND is_active = true │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 5: Controller prepares display data                         │
│  📁 File: AdminController.java                                       │
│  📦 Model: show, contestants                                          │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 6: Template renders contestant cards                        │
│  📁 File: templates/admin/contestants/list.html                      │
│  🔄 Loop: Display contestant name, description, vote count           │
└─────────────────────────────────────────────────────────────────────┘
```

### **3.3 Update Contestant (Edit Contestant Information)**

#### **Contestant Update Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    CONTESTANT UPDATE FLOW                            │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin clicks "Edit" on contestant                        │
│  🔗 URL: /admin/contestants/5/edit                                   │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller loads contestant data                         │
│  📁 File: AdminController.java                                       │
│  📞 Call: contestantService.findById(5)                              │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 3: Repository fetches contestant                            │
│  📁 File: ContestantRepository.java                                  │
│  🔄 SQL: SELECT * FROM contestants WHERE id = 5                     │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 4: Controller prepares edit form                            │
│  📁 File: AdminController.java                                       │
│  📦 Model: contestant (Contestant object)                            │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 5: Template renders form with current data                  │
│  📁 File: templates/admin/contestants/edit.html                      │
│  📝 Form: ${contestant.name}, ${contestant.description}              │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 6: Admin modifies contestant information                    │
│  🔗 Form submits POST to: /admin/contestants/5/edit                  │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 7: Controller receives updated data                         │
│  📁 File: AdminController.java                                       │
│  📞 Call: contestantService.updateContestant(5, name, description)   │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 8: Service updates contestant                               │
│  📁 File: ContestantService.java                                     │
│  📞 Call: contestantRepository.save(updatedContestant)               │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 9: Database updates contestant record                       │
│  📁 File: ContestantRepository.java                                  │
│  🔄 SQL: UPDATE contestants SET name=?, description=? WHERE id=5    │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 10: Success response                                        │
│  🔄 Redirect: /admin/contestants/1                                   │
└─────────────────────────────────────────────────────────────────────┘
```

### **3.4 Eliminate Contestant (Mark as Eliminated)**

#### **Contestant Elimination Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    CONTESTANT ELIMINATION FLOW                       │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin clicks "Eliminate" button                          │
│  📁 File: templates/admin/contestants/list.html                      │
│  ⚠️ JavaScript confirmation: "Eliminate contestant?"                │
│  🔗 Form submits POST to: /admin/contestants/5/eliminate            │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller processes elimination                         │
│  📁 File: AdminController.java                                       │
│  📍 Extract: @PathVariable Long id                                   │
│  🛡️ Check: User has ADMIN role                                      │
│  📞 Call: contestantService.eliminateContestant(5)                   │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service eliminates contestant                            │
│  📁 File: ContestantService.java                                     │
│  ⭐ Get: Contestant from database                                     │
│  🚫 Set: contestant.setIsActive(false)                               │
│  📞 Call: contestantRepository.save(contestant)                      │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Database updates contestant status                       │
│  📁 File: ContestantRepository.java                                  │
│  🔄 SQL: UPDATE contestants SET is_active = false WHERE id = 5      │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 5: Success response                                         │
│  🔄 Redirect: /admin/dashboard                                       │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 🗳️ **4. Voting System CRUD**

### **4.1 Create Vote (Cast Vote for Contestant)**

#### **Vote Creation Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    VOTE CREATION FLOW                                │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: User clicks vote button on contestant                    │
│  📁 File: templates/shows/vote.html                                  │
│  🔗 Form submits POST to: /vote/5                                    │
├─────────────────────────────────────────────────────────────────────┤
│  🛡️ Step 2: Security checks authentication                          │
│  📁 File: SecurityConfig.java                                        │
│  ✅ Verify: User is logged in                                        │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 3: Controller receives vote request                         │
│  📁 File: VotingController.java                                      │
│  📍 Extract: @PathVariable Long contestantId                         │
│  📞 Call: fraudDetectionService.isVoteAllowed(userId, ipAddress)     │
├─────────────────────────────────────────────────────────────────────┤
│  🕵️ Step 4: Fraud detection checks rate limits                      │
│  📁 File: FraudDetectionService.java                                 │
│  ⏰ Check: Less than 10 votes per hour per IP                        │
│  📞 Call: rateLimitLogRepository.countByIpAddressAndTimestampAfter() │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 5: Repository checks recent votes                           │
│  📁 File: RateLimitLogRepository.java                                │
│  🔄 SQL: SELECT COUNT(*) FROM rate_limit_logs WHERE ip_address = ?   │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 6: Service processes vote if allowed                        │
│  📁 File: VotingService.java                                         │
│  👤 Get: User from database                                           │
│  ⭐ Get: Contestant from database                                     │
│  🚫 Check: User hasn't voted for this contestant before             │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 7: Repository validates no duplicate vote                   │
│  📁 File: VoteRepository.java                                        │
│  🔄 SQL: SELECT COUNT(*) FROM votes WHERE user_id = ? AND contestant_id = ? │
├─────────────────────────────────────────────────────────────────────┤
│  🗳️ Step 8: Create and save vote record                            │
│  📁 File: VotingService.java                                         │
│  👤 Create: Vote object with user, contestant, timestamp             │
│  📞 Call: voteRepository.save(vote)                                  │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 9: Database saves vote                                      │
│  📁 File: VoteRepository.java                                        │
│  🔄 SQL: INSERT INTO votes (user_id, contestant_id, vote_timestamp, ip_address) │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 10: Update contestant vote count                           │
│  📁 File: ContestantService.java                                     │
│  📞 Call: contestantRepository.incrementVoteCount(5)                 │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 11: Database updates vote count                             │
│  📁 File: ContestantRepository.java                                  │
│  🔄 SQL: UPDATE contestants SET vote_count = vote_count + 1 WHERE id = 5 │
├─────────────────────────────────────────────────────────────────────┤
│  📈 Step 12: Update user total votes                                │
│  📁 File: UserService.java                                           │
│  📞 Call: userRepository.save(user)                                  │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 13: Database updates user statistics                       │
│  📁 File: UserRepository.java                                        │
│  🔄 SQL: UPDATE users SET total_votes = total_votes + 1 WHERE id = ? │
├─────────────────────────────────────────────────────────────────────┤
│  🔍 Step 14: Log fraud detection data                               │
│  📁 File: FraudDetectionService.java                                 │
│  📞 Call: fraudDetectionLogRepository.save(log)                      │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 15: Success response                                        │
│  🔄 Redirect: /shows/1/vote                                          │
└─────────────────────────────────────────────────────────────────────┘
```

#### **Controller Implementation**

```java
// 📁 File: src/main/java/com/votingSys/controller/VotingController.java

@PostMapping("/{contestantId}")
public String castVote(@PathVariable Long contestantId,
                      @RequestParam Long showId,
                      HttpServletRequest request,
                      HttpSession session,
                      RedirectAttributes redirectAttributes) {

    // 1. 👤 Get user information from session
    Long userId = (Long) session.getAttribute("userId");
    String ipAddress = getClientIpAddress(request);

    try {
        // 2. 🛡️ FRAUD DETECTION CHECK
        if (!fraudDetectionService.isVoteAllowed(userId, ipAddress)) {
            redirectAttributes.addFlashAttribute("error", "Rate limit exceeded");
            return "redirect:/shows/" + showId + "/vote";
        }

        // 3. 📞 CONTROLLER → SERVICE Communication
        votingService.castVote(userId, contestantId, ipAddress);
        // 📦 SENDS: userId, contestantId, ipAddress
        // 📦 RECEIVES: void (vote processed and saved)

        redirectAttributes.addFlashAttribute("success", "Vote cast successfully!");
        return "redirect:/shows/" + showId + "/vote";

    } catch (RuntimeException e) {
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return "redirect:/shows/" + showId + "/vote";
    }
}
```

### **4.2 Read Votes (Voting History and Statistics)**

#### **Voting History Display Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    VOTING HISTORY DISPLAY FLOW                       │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: User visits voting history page                          │
│  📁 File: templates/profile/history.html                             │
│  🔗 URL: /profile/history                                            │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller handles request                               │
│  📁 File: UserProfileController.java                                 │
│  👤 Get: userId from session                                         │
│  📞 Call: votingService.getUserVotingHistory(userId)                 │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service retrieves voting history                        │
│  📁 File: VotingService.java                                         │
│  📞 Call: voteRepository.findByUserIdOrderByVoteTimestampDesc(userId) │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Repository queries database                              │
│  📁 File: VoteRepository.java                                        │
│  🔄 SQL: SELECT * FROM votes WHERE user_id = ? ORDER BY vote_timestamp DESC │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 5: Controller prepares display data                         │
│  📁 File: UserProfileController.java                                 │
│  📦 Model: votingHistory (List<Vote>)                                │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 6: Template renders voting history                          │
│  📁 File: templates/profile/history.html                             │
│  🔄 Loop: Display contestant name, show, vote timestamp             │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 💼 **5. Advertisement Management CRUD**

### **5.1 Create Advertisement (Create Sponsor Ad)**

#### **Advertisement Creation Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    ADVERTISEMENT CREATION FLOW                       │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Sponsor visits ad creation page                           │
│  📁 File: templates/sponsor/create-ad.html                           │
│  🔗 URL: /sponsor/ads/create                                         │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller displays creation form                        │
│  📁 File: SponsorController.java                                     │
│  👤 Get: sponsorId from session                                       │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 3: Template renders ad creation form                        │
│  📁 File: templates/sponsor/create-ad.html                           │
│  📝 Form: title, content, target audience, placement type            │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 4: Sponsor fills ad information                             │
│  📦 Data: title, content, targetAudience, placementType              │
│  🔗 Form submits POST to: /sponsor/ads/create                        │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 5: Controller receives ad data                              │
│  📁 File: SponsorController.java                                     │
│  📞 Call: adService.createAdvertisement(sponsorId, title, content, ...) │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 6: Service creates advertisement entity                     │
│  📁 File: AdService.java                                             │
│  👤 Get: Sponsor (User) from database                                 │
│  📊 Create: Advertisement object with all properties                 │
│  📞 Call: advertisementRepository.save(ad)                           │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 7: Database saves advertisement                             │
│  📁 File: AdvertisementRepository.java                               │
│  🔄 SQL: INSERT INTO advertisements (sponsor_id, title, content, ...) │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 8: Success response                                         │
│  🔄 Redirect: /sponsor/dashboard                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### **5.2 Read Advertisements (List Ads with Performance)**

#### **Advertisement List Display Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    ADVERTISEMENT LIST DISPLAY FLOW                   │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Sponsor visits ad management page                        │
│  📁 File: templates/sponsor/dashboard.html                           │
│  🔗 URL: /sponsor/dashboard                                          │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller handles request                               │
│  📁 File: SponsorController.java                                     │
│  👤 Get: sponsorId from session                                       │
│  📞 Call: adService.getAdvertisementsBySponsor(sponsorId)            │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service retrieves sponsor's ads                          │
│  📁 File: AdService.java                                             │
│  📞 Call: advertisementRepository.findBySponsorId(sponsorId)         │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Repository queries database                              │
│  📁 File: AdvertisementRepository.java                               │
│  🔄 SQL: SELECT * FROM advertisements WHERE sponsor_id = ?          │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 5: Controller prepares display data                         │
│  📁 File: SponsorController.java                                     │
│  📦 Model: advertisements (List<Advertisement>)                      │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 6: Template renders ad dashboard                            │
│  📁 File: templates/sponsor/dashboard.html                           │
│  🔄 Loop: Display ad title, impressions, clicks, performance          │
└─────────────────────────────────────────────────────────────────────┘
```

### **5.3 Update Advertisement (Edit Ad Content)**

#### **Advertisement Update Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    ADVERTISEMENT UPDATE FLOW                         │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Sponsor clicks "Edit" on ad                              │
│  🔗 URL: /sponsor/ads/10/edit                                        │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller loads ad data                                 │
│  📁 File: SponsorController.java                                     │
│  📞 Call: adService.getAdvertisementById(10)                         │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 3: Repository fetches advertisement                         │
│  📁 File: AdvertisementRepository.java                               │
│  🔄 SQL: SELECT * FROM advertisements WHERE id = 10                 │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 4: Controller prepares edit form                            │
│  📁 File: SponsorController.java                                     │
│  📦 Model: advertisement (Advertisement object)                      │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 5: Template renders form with current data                  │
│  📁 File: templates/sponsor/edit-ad.html                             │
│  📝 Form: ${advertisement.title}, ${advertisement.content}           │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 6: Sponsor modifies ad information                          │
│  🔗 Form submits POST to: /sponsor/ads/10/edit                       │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 7: Controller receives updated data                         │
│  📁 File: SponsorController.java                                     │
│  📞 Call: adService.updateAdvertisement(10, title, content, ...)     │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 8: Service updates advertisement                            │
│  📁 File: AdService.java                                             │
│  📞 Call: advertisementRepository.save(updatedAd)                     │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 9: Database updates ad record                               │
│  📁 File: AdvertisementRepository.java                               │
│  🔄 SQL: UPDATE advertisements SET title=?, content=? WHERE id=10   │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 10: Success response                                        │
│  🔄 Redirect: /sponsor/dashboard                                     │
└─────────────────────────────────────────────────────────────────────┘
```

### **5.4 Track Ad Performance (Update Impression/Click Counts)**

#### **Ad Performance Tracking Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    AD PERFORMANCE TRACKING FLOW                      │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: User views page with advertisement                       │
│  📁 File: templates/fragments/ad-display.html                        │
│  🔗 Ad impression: /api/ads/10/impression                            │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller handles impression tracking                   │
│  📁 File: AdApiController.java                                       │
│  📍 Extract: @PathVariable Long adId                                  │
│  📞 Call: adService.trackImpression(10)                              │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service updates impression count                         │
│  📁 File: AdService.java                                             │
│  📊 Increment: impressionCount++                                     │
│  📞 Call: advertisementRepository.save(ad)                           │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Database updates impression count                        │
│  📁 File: AdvertisementRepository.java                               │
│  🔄 SQL: UPDATE advertisements SET impression_count = impression_count + 1 WHERE id = 10 │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 5: User clicks on advertisement                             │
│  🔗 Ad click: /api/ads/10/click                                       │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 6: Controller handles click tracking                        │
│  📁 File: AdApiController.java                                       │
│  📞 Call: adService.trackClick(10)                                   │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 7: Service updates click count                              │
│  📁 File: AdService.java                                             │
│  📊 Increment: clickCount++                                          │
│  📞 Call: advertisementRepository.save(ad)                           │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 8: Database updates click count                             │
│  📁 File: AdvertisementRepository.java                               │
│  🔄 SQL: UPDATE advertisements SET click_count = click_count + 1 WHERE id = 10 │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 9: Calculate click-through rate                            │
│  📁 File: AdService.java                                             │
│  📈 CTR = (clicks / impressions) * 100                               │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 10: Database updates CTR                                    │
│  📁 File: AdvertisementRepository.java                               │
│  🔄 SQL: UPDATE advertisements SET click_through_rate = ? WHERE id = 10 │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 🏆 **6. Winner Management CRUD**

### **6.1 Create Winner (Automatic Winner Determination)**

#### **Winner Creation Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    AUTOMATIC WINNER CREATION FLOW                    │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin marks show as completed                            │
│  📁 File: templates/admin/shows/list.html                            │
│  🔗 Form submits POST to: /admin/shows/1/complete                    │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller processes show completion                     │
│  📁 File: AdminController.java                                       │
│  📞 Call: showService.completeShow(1)                                │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service completes show                                   │
│  📁 File: ShowService.java                                           │
│  🚫 Set: show.setStatus(Show.Status.COMPLETED)                       │
│  📞 Call: showRepository.save(show)                                  │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Database updates show status                             │
│  📁 File: ShowRepository.java                                        │
│  🔄 SQL: UPDATE shows SET status = 'COMPLETED' WHERE id = 1         │
├─────────────────────────────────────────────────────────────────────┤
│  🏆 Step 5: Trigger winner determination                            │
│  📁 File: AutoWinnerAnnouncementService.java                        │
│  📞 Call: winnerService.determineWinner(1)                           │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 6: Service finds contestant with most votes                │
│  📁 File: WinnerService.java                                         │
│  📞 Call: contestantRepository.findTopByShowIdOrderByVoteCountDesc(1) │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 7: Repository finds top contestant                          │
│  📁 File: ContestantRepository.java                                  │
│  🔄 SQL: SELECT * FROM contestants WHERE show_id = 1 ORDER BY vote_count DESC LIMIT 1 │
├─────────────────────────────────────────────────────────────────────┤
│  🏆 Step 8: Create winner record                                    │
│  📁 File: WinnerService.java                                         │
│  👑 Create: Winner object with show, contestant, vote count          │
│  📞 Call: winnerRepository.save(winner)                              │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 9: Database saves winner                                    │
│  📁 File: WinnerRepository.java                                      │
│  🔄 SQL: INSERT INTO winners (show_id, contestant_id, vote_count, announced_at) │
├─────────────────────────────────────────────────────────────────────┤
│  📧 Step 10: Send winner announcement email                         │
│  📁 File: EmailService.java                                          │
│  📧 Email: All users notified of winner                              │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 11: Success response                                        │
│  🔄 Redirect: /admin/dashboard                                       │
└─────────────────────────────────────────────────────────────────────┘
```

### **6.2 Read Winners (List All Winners)**

#### **Winner List Display Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    WINNER LIST DISPLAY FLOW                          │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin visits winners page                                │
│  📁 File: templates/admin/winners.html                               │
│  🔗 URL: /admin/winners                                              │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller handles request                               │
│  📁 File: WinnerController.java                                      │
│  📞 Call: winnerService.getAllWinners()                              │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service retrieves all winners                            │
│  📁 File: WinnerService.java                                         │
│  📞 Call: winnerRepository.findAll()                                 │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Repository queries database                              │
│  📁 File: WinnerRepository.java                                      │
│  🔄 SQL: SELECT * FROM winners                                       │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 5: Controller prepares display data                         │
│  📁 File: WinnerController.java                                      │
│  📦 Model: winners (List<Winner>)                                    │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 6: Template renders winners table                           │
│  📁 File: templates/admin/winners.html                               │
│  🔄 Loop: Display show title, winner name, vote count, announcement date │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 👤 **7. Profile Management CRUD**

### **7.1 Update Profile (User Profile Editing)**

#### **Profile Update Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    PROFILE UPDATE FLOW                               │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: User visits profile edit page                            │
│  📁 File: templates/profile/edit.html                                │
│  🔗 URL: /profile/edit                                               │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller loads current user data                       │
│  📁 File: UserProfileController.java                                 │
│  👤 Get: userId from session                                         │
│  📞 Call: userService.getUserById(userId)                            │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 3: Repository fetches user                                   │
│  📁 File: UserRepository.java                                        │
│  🔄 SQL: SELECT * FROM users WHERE id = ?                           │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 4: Controller prepares edit form                            │
│  📁 File: UserProfileController.java                                 │
│  📦 Model: user (User object)                                        │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 5: Template renders form with current data                  │
│  📁 File: templates/profile/edit.html                                │
│  📝 Form: ${user.firstName}, ${user.lastName}, ${user.bio}           │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 6: User modifies profile information                        │
│  🔗 Form submits POST to: /profile/edit                              │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 7: Controller receives updated data                         │
│  📁 File: UserProfileController.java                                 │
│  📞 Call: userService.updateProfile(userId, firstName, lastName, bio) │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 8: Service updates user profile                             │
│  📁 File: UserService.java                                           │
│  📞 Call: userRepository.save(updatedUser)                           │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 9: Database updates user profile                            │
│  📁 File: UserRepository.java                                        │
│  🔄 SQL: UPDATE users SET first_name=?, last_name=?, bio=? WHERE id=? │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 10: Success response                                        │
│  🔄 Redirect: /profile                                               │
└─────────────────────────────────────────────────────────────────────┘
```

### **7.2 Read Profile (View User Profile)**

#### **Profile Display Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    PROFILE DISPLAY FLOW                              │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: User visits profile page                                 │
│  📁 File: templates/profile/view.html                                │
│  🔗 URL: /profile                                                    │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller handles request                               │
│  📁 File: UserProfileController.java                                 │
│  👤 Get: userId from session                                         │
│  📞 Call: userService.getUserById(userId)                            │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 3: Repository fetches user                                   │
│  📁 File: UserRepository.java                                        │
│  🔄 SQL: SELECT * FROM users WHERE id = ?                           │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 4: Controller prepares display data                         │
│  📁 File: UserProfileController.java                                 │
│  📦 Model: user (User object)                                        │
│  📦 Model: userStatistics (voting statistics)                       │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 5: Template renders profile                                 │
│  📁 File: templates/profile/view.html                                │
│  📝 Display: username, email, role, total votes, join date           │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 📊 **8. Analytics & Reporting CRUD**

### **8.1 Read Analytics (Dashboard Data Aggregation)**

#### **Analytics Display Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    ANALYTICS DISPLAY FLOW                            │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin visits analytics dashboard                         │
│  📁 File: templates/analytics/dashboard.html                         │
│  🔗 URL: /analytics/dashboard                                        │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller handles request                               │
│  📁 File: AnalyticsController.java                                   │
│  📞 Call: analyticsService.getVotingAnalytics()                     │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service aggregates data from multiple sources            │
│  📁 File: AnalyticsService.java                                      │
│  📞 Call: voteRepository.count()                                     │
│  📞 Call: userRepository.countByIsActive(true)                       │
│  📞 Call: voteRepository.countVotesSince(last24Hours)               │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Multiple repository queries                              │
│  📁 File: VoteRepository.java                                        │
│  📁 File: UserRepository.java                                        │
│  🔄 SQL: SELECT COUNT(*) FROM votes                                  │
│  🔄 SQL: SELECT COUNT(*) FROM users WHERE is_active = true           │
│  🔄 SQL: SELECT COUNT(*) FROM votes WHERE vote_timestamp >= ?        │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 5: Controller prepares analytics data                       │
│  📁 File: AnalyticsController.java                                   │
│  📦 Model: totalVotes, activeUsers, recentVotes, roleDistribution    │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 6: Template renders analytics charts                        │
│  📁 File: templates/analytics/dashboard.html                         │
│  📊 Display: Charts, graphs, statistics tables                       │
└─────────────────────────────────────────────────────────────────────┘
```

### **8.2 Export Reports (Excel Report Generation)**

#### **Report Export Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    REPORT EXPORT FLOW                                │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin clicks "Export to Excel" button                    │
│  📁 File: templates/admin/users/list.html                            │
│  🔗 Link: /admin/export/users/excel                                  │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller handles export request                        │
│  📁 File: ExportController.java                                      │
│  📞 Call: exportService.exportUsersToExcel()                        │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service generates Excel file                             │
│  📁 File: ExportService.java                                         │
│  📞 Call: userRepository.findAll()                                   │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Repository gets all users                                │
│  📁 File: UserRepository.java                                        │
│  🔄 SQL: SELECT * FROM users                                         │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 5: Service creates Excel workbook                           │
│  📁 File: ExportService.java                                         │
│  📋 Create: Workbook with headers and data rows                      │
├─────────────────────────────────────────────────────────────────────┤
│  📄 Step 6: Controller returns Excel file                           │
│  📁 File: ExportController.java                                      │
│  📦 Response: application/vnd.ms-excel content type                  │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 7: Admin downloads Excel file                               │
│  📁 File: users_2025_01_28.xlsx                                      │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 📈 **9. CRUD Operations Summary**

### **9.1 Complete CRUD Matrix**

| Entity             | Create           | Read             | Update         | Delete           | Special Operations   |
|--------------------|------------------|------------------|----------------|------------------|----------------------|
| **👥 Users**       | ✅ Registration   | ✅ List users     | ✅ Edit user    | ✅ Delete user    | ✅ Toggle status      |
| **🎪 Shows**       | ✅ Create show    | ✅ List shows     | ✅ Edit show    | ✅ Delete show    | ✅ Complete show      |
| **🎭 Contestants** | ✅ Add to show    | ✅ List by show   | ✅ Edit info    | ✅ Remove         | ✅ Eliminate          |
| **🗳️ Votes**      | ✅ Cast vote      | ✅ View history   | ❌ Not needed   | ❌ Not allowed    | ✅ Fraud detection    |
| **💼 Ads**         | ✅ Create ad      | ✅ List ads       | ✅ Edit ad      | ✅ Delete ad      | ✅ Track performance  |
| **🏆 Winners**     | ✅ Auto-determine | ✅ List winners   | ❌ Not needed   | ❌ Not needed     | ✅ Email announcement |
| **👤 Profiles**    | ❌ Auto-created   | ✅ View profile   | ✅ Edit profile | ❌ Not applicable | ✅ View statistics    |
| **📊 Analytics**   | ❌ Auto-generated | ✅ View dashboard | ❌ Not needed   | ❌ Not needed     | ✅ Export reports     |

### **9.2 File Communication Count by Operation**

| Operation Type           | Files Involved | Communication Points | Database Operations |
|--------------------------|----------------|----------------------|---------------------|
| **User Registration**    | 6 files        | 5 method calls       | 2 SQL operations    |
| **User List Display**    | 5 files        | 4 method calls       | 1 SQL query         |
| **User Update**          | 6 files        | 5 method calls       | 2 SQL operations    |
| **User Deletion**        | 5 files        | 4 method calls       | 2 SQL operations    |
| **Vote Casting**         | 12 files       | 11 method calls      | 4 SQL operations    |
| **Show Creation**        | 4 files        | 3 method calls       | 1 SQL operation     |
| **Contestant Creation**  | 8 files        | 7 method calls       | 3 SQL operations    |
| **Ad Creation**          | 5 files        | 4 method calls       | 1 SQL operation     |
| **Winner Determination** | 7 files        | 6 method calls       | 3 SQL operations    |

### **9.3 Communication Patterns**

#### **Controller-to-Service Pattern**

```java
@Controller
public class SomeController {
    @Autowired
    private SomeService someService;  // Dependency injection

    @PostMapping("/action")
    public String handleAction(@RequestParam String data) {
        // 📞 CONTROLLER → SERVICE Communication
        someService.processData(data);  // Method call
        return "redirect:/success";
    }
}
```

#### **Service-to-Repository Pattern**

```java
@Service
public class SomeService {
    @Autowired
    private SomeRepository someRepository;  // Dependency injection

    public void processData(String data) {
        // 📞 SERVICE → REPOSITORY Communication
        someRepository.save(processedData);  // Database operation
    }
}
```

#### **Template-to-Controller Pattern**

```html
<!-- Template sends data to Controller -->
<form th:action="@{/controller/action}" method="post">
    <input type="text" name="data" th:value="${currentValue}">
    <button type="submit">Submit</button>
</form>
```

This comprehensive guide shows **ALL CRUD operations** in VotingSys with complete file communication chains and code
examples for every functionality.

#### **Code Implementation with Communication**

##### **Controller Layer - Receives Form Data**

```java
// 📁 File: src/main/java/com/votingSys/controller/AuthController.java

@Controller
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;     // 🔗 Communicates with UserService

    @Autowired
    private EmailService emailService;   // 🔗 Communicates with EmailService

    @PostMapping("/register")
    public String registerUser(@ModelAttribute UserRegistrationDto registrationDto,
                              RedirectAttributes redirectAttributes) {

        try {
            // 📞 CONTROLLER → SERVICE Communication
            // AuthController calls UserService.registerUser()
            User user = userService.registerUser(registrationDto);
            // 📦 SENDS: registrationDto (username, email, password)
            // 📦 RECEIVES: User object with ID from database

            // 📞 CONTROLLER → SERVICE Communication
            // AuthController calls EmailService.sendWelcomeEmail()
            emailService.sendWelcomeEmail(user.getEmail(), user.getUsername());
            // 📦 SENDS: user's email and username
            // 📦 RECEIVES: void (email sent successfully)

            // ✅ Success feedback
            redirectAttributes.addFlashAttribute("success", "Registration successful!");
            return "redirect:/auth/login";

        } catch (RuntimeException e) {
            // ❌ Error handling
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/auth/register";
        }
    }
}
```

##### **Service Layer - Business Logic Processing**

```java
// 📁 File: src/main/java/com/votingSys/service/UserService.java

@Service
@Transactional
public class UserService {

    @Autowired
    private UserRepository userRepository;    // 🔗 Communicates with UserRepository

    @Autowired
    private PasswordEncoder passwordEncoder;  // 🔗 Password encryption

    public User registerUser(UserRegistrationDto dto) {
        // 1. ✅ SERVICE-LEVEL VALIDATION
        if (dto.getUsername() == null || dto.getUsername().trim().isEmpty()) {
            throw new RuntimeException("Username is required");
        }

        // 2. 📞 SERVICE → REPOSITORY Communication
        // Check if username already exists
        if (userRepository.findByUsername(dto.getUsername()).isPresent()) {
            throw new RuntimeException("Username already exists");
        }
        // 📦 SENDS: username string
        // 📦 RECEIVES: Optional<User> (empty or with existing user)
        // 🔄 Behind the scenes: SELECT * FROM users WHERE username = ?

        // 3. 👤 Create new User entity
        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail());
        user.setPassword(passwordEncoder.encode(dto.getPassword())); // 🔒 Encrypt
        user.setRole(Role.USER);
        user.setIsActive(true);
        user.setCreatedAt(LocalDateTime.now());

        // 4. 📞 SERVICE → REPOSITORY Communication
        // Save user to database
        User savedUser = userRepository.save(user);
        // 📦 SENDS: User object with data
        // 📦 RECEIVES: User object with generated ID
        // 🔄 Behind the scenes: INSERT INTO users (...) VALUES (...)

        return savedUser;
    }
}
```

##### **Repository Layer - Database Communication**

```java
// 📁 File: src/main/java/com/votingSys/repository/UserRepository.java

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    // When UserService calls findByUsername():
    // 1. Spring Data JPA generates SQL: SELECT * FROM users WHERE username = ?
    // 2. Executes query on MySQL database
    // 3. Maps result row to User object
    // 4. Returns Optional<User> to UserService

    Optional<User> findByUsername(String username);

    // When UserService calls save(user):
    // 1. If user.id is null: Generates INSERT INTO users
    // 2. If user.id exists: Generates UPDATE users
    // 3. Executes SQL on MySQL
    // 4. Returns saved User object with ID

    <S extends User> S save(S entity);
}
```

### **1.2 Contestant Creation (Create Contestant)**

#### **Contestant Creation Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    CONTESTANT CREATION FLOW                          │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin visits contestant creation page                    │
│  📁 File: templates/admin/contestants/create.html                   │
│  🔗 URL: /admin/contestants/create/{showId}                         │
│  🛡️ Security: ADMIN role required                                   │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller loads available data                          │
│  📁 File: AdminController.java                                       │
│  📞 Call: showService.getShowById(showId)                            │
│  📞 Call: contestantRepository.findAll()                             │
│  📞 Call: userService.getAllUsers()                                  │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 3: Repository queries database                              │
│  📁 File: ShowRepository.java                                        │
│  📁 File: ContestantRepository.java                                  │
│  📁 File: UserRepository.java                                        │
│  🔄 SQL: SELECT * FROM shows WHERE id = ?                           │
│  🔄 SQL: SELECT * FROM contestants                                   │
│  🔄 SQL: SELECT * FROM users                                         │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 4: Controller prepares model data                           │
│  📁 File: AdminController.java                                       │
│  📦 Model: show, availableContestants, availableUsers                │
│  📄 Return: "admin/contestants/create"                               │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 5: Template renders with dynamic data                       │
│  📁 File: templates/admin/contestants/create.html                    │
│  🔄 Loop: Display available users for selection                      │
│  🔄 Loop: Display existing contestants for selection                 │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 6: Admin selects user and fills form                        │
│  📦 Data: contestantName, description, userId                        │
│  🔗 Form submits POST to: /admin/contestants/add-user/{showId}       │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 7: Controller processes creation request                     │
│  📁 File: AdminController.java                                       │
│  📞 Call: contestantService.createContestantWithUser()               │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 8: Service creates contestant entity                        │
│  📁 File: ContestantService.java                                     │
│  👤 Get: User object from database                                    │
│  ⭐ Create: Contestant object with show and user relationship         │
│  📞 Call: contestantRepository.save(contestant)                      │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 9: Database saves contestant                                │
│  📁 File: ContestantRepository.java                                  │
│  🔄 SQL: INSERT INTO contestants (show_id, user_id, name, ...)       │
│  🗄️ MySQL creates contestant record                                 │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 10: Success response                                        │
│  🔄 Redirect: /admin/contestants/{showId}                            │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 🔍 **2. Read Operations (R)**

### **2.1 User List Display (Read Multiple Users)**

#### **User List Display Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    USER LIST DISPLAY FLOW                            │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin visits user management page                        │
│  📁 File: templates/admin/users/list.html                            │
│  🔗 URL: /admin/users                                                │
│  🛡️ Security: ADMIN role required                                   │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller handles request                               │
│  📁 File: AdminController.java                                       │
│  🔐 Check: User has ADMIN role in session                            │
│  📞 Call: userService.getAllUsers()                                  │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service retrieves all users                              │
│  📁 File: UserService.java                                           │
│  📞 Call: userRepository.findAll()                                   │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Repository queries database                              │
│  📁 File: UserRepository.java                                        │
│  🔄 Generate: SELECT * FROM users                                    │
│  🗄️ MySQL returns all user records                                  │
│  📦 Convert: Database rows → User objects                            │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 5: Controller prepares display data                         │
│  📁 File: AdminController.java                                       │
│  📦 Model: users (List<User>)                                        │
│  📄 Return: "admin/users/list"                                       │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 6: Template renders user table                              │
│  📁 File: templates/admin/users/list.html                            │
│  🔄 Loop: <tr th:each="user : ${users}">                             │
│  📝 Display: ${user.username}, ${user.email}, ${user.role}           │
├─────────────────────────────────────────────────────────────────────┤
│  👀 Step 7: Admin sees formatted user list                           │
│  🎨 Features: Role badges, status indicators, action buttons         │
└─────────────────────────────────────────────────────────────────────┘
```

#### **Template-Model Communication**

```html
<!-- 📁 File: templates/admin/users/list.html -->

<table class="table table-hover">
    <thead>
        <tr>
            <th>Username</th>
            <th>Email</th>
            <th>Role</th>
            <th>Status</th>
        </tr>
    </thead>
    <tbody>
        <!-- 🔄 TEMPLATE → MODEL Communication -->
        <!-- ${users} comes from controller's model.addAttribute("users", users) -->
        <tr th:each="user : ${users}">
            <!-- 📝 Display user data from model -->
            <td th:text="${user.username}">Username from database</td>
            <td th:text="${user.email}">Email from database</td>

            <!-- 🎨 Role badge with color coding -->
            <td>
                <span th:classappend="${user.role.toString() == 'ADMIN' ? 'bg-danger' : 'bg-secondary'}"
                      th:text="${user.role}">USER</span>
            </td>

            <!-- ✅ Status indicator -->
            <td>
                <span th:if="${user.isActive}" class="badge bg-success">Active</span>
                <span th:unless="${user.isActive}" class="badge bg-danger">Inactive</span>
            </td>
        </tr>
    </tbody>
</table>
```

### **2.2 Single User View (Read One User)**

#### **User Details Display Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    SINGLE USER VIEW FLOW                             │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin clicks "View" button                               │
│  🔗 URL: /admin/users/18 (user ID in URL)                           │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller extracts user ID                              │
│  📁 File: AdminController.java                                       │
│  📍 Extract: @PathVariable Long id (gets 18 from URL)                │
│  🔐 Check: User has ADMIN role                                       │
│  📞 Call: userService.getUserById(18)                                │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service retrieves specific user                           │
│  📁 File: UserService.java                                           │
│  📞 Call: userRepository.findById(18)                                │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Repository queries database                              │
│  📁 File: UserRepository.java                                        │
│  🔄 Generate: SELECT * FROM users WHERE id = 18                     │
│  🗄️ MySQL returns single user record                                │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 5: Controller adds user to model                            │
│  📁 File: AdminController.java                                       │
│  📦 Model: user (User object)                                        │
│  📄 Return: "admin/users/view"                                       │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 6: Template displays user details                           │
│  📁 File: templates/admin/users/view.html                            │
│  📝 Show: ${user.username}, ${user.email}, ${user.role}              │
│  📊 Display: ${user.totalVotes} votes cast                           │
└─────────────────────────────────────────────────────────────────────┘
```

#### **Controller Implementation**

```java
// 📁 File: src/main/java/com/votingSys/controller/AdminController.java

@GetMapping("/users/{id}")
public String viewUser(@PathVariable Long id,    // 📍 Gets ID from URL
                      Model model,               // 📋 Model to pass data to template
                      HttpSession session) {     // 👤 User session

    // 1. 🔐 SECURITY CHECK
    User.Role userRole = (User.Role) session.getAttribute("userRole");
    if (userRole != User.Role.ADMIN) {
        return "redirect:/shows";  // Redirect non-admins
    }

    // 2. 📞 CONTROLLER → SERVICE Communication
    User user = userService.getUserById(id)
        .orElseThrow(() -> new RuntimeException("User not found"));
    // 📦 SENDS: id = 18
    // 📦 RECEIVES: User object from database

    // 3. 📊 CONTROLLER → TEMPLATE Communication
    model.addAttribute("user", user);
    // Template can now access: ${user.username}, ${user.email}, etc.

    return "admin/users/view";
}
```

---

## ✏️ **3. Update Operations (U)**

### **3.1 User Information Update**

#### **User Update Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    USER UPDATE FLOW                                  │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin visits user edit page                              │
│  📁 File: templates/admin/users/edit.html                            │
│  🔗 URL: /admin/users/18/edit                                        │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller loads current user data                       │
│  📁 File: AdminController.java                                       │
│  📍 Extract: @PathVariable Long id                                   │
│  📞 Call: userService.getUserById(18)                                │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 3: Repository fetches user from database                    │
│  📁 File: UserRepository.java                                        │
│  🔄 SQL: SELECT * FROM users WHERE id = 18                          │
├─────────────────────────────────────────────────────────────────────┤
│  📊 Step 4: Controller prepares form data                            │
│  📁 File: AdminController.java                                       │
│  📦 Model: user (current user data)                                  │
│  📄 Return: "admin/users/edit"                                       │
├─────────────────────────────────────────────────────────────────────┤
│  🌐 Step 5: Template renders form with current values                │
│  📁 File: templates/admin/users/edit.html                            │
│  📝 Form fields filled with: ${user.username}, ${user.email}         │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 6: Admin modifies user information                          │
│  ✏️ Changes: username, email, role, status                          │
│  🔗 Form submits POST to: /admin/users/18/edit                       │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 7: Controller receives updated data                         │
│  📁 File: AdminController.java                                       │
│  📦 Receives: @RequestParam String username, email, role, isActive   │
│  📞 Call: userService.updateUser(id, username, email, role, isActive)│
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 8: Service validates and updates                             │
│  📁 File: UserService.java                                           │
│  ✅ Validate: Username uniqueness, email format                      │
│  ✏️ Update: User object properties                                   │
│  📞 Call: userRepository.save(updatedUser)                           │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 9: Database updates user record                             │
│  📁 File: UserRepository.java                                        │
│  🔄 SQL: UPDATE users SET username=?, email=?, role=?, is_active=?  │
│  🗄️ MySQL updates the record                                         │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 10: Success response                                        │
│  🔄 Redirect: /admin/users/18                                        │
└─────────────────────────────────────────────────────────────────────┘
```

#### **Controller Update Implementation**

```java
// 📁 File: src/main/java/com/votingSys/controller/AdminController.java

@PostMapping("/users/{id}/edit")
public String updateUser(@PathVariable Long id,           // 📍 Gets 18 from URL
                        @RequestParam String username,    // 📝 Gets "newUsername" from form
                        @RequestParam String email,       // 📝 Gets "new@email.com" from form
                        @RequestParam User.Role role,     // 📝 Gets "ADMIN" from form
                        @RequestParam Boolean isActive,   // 📝 Gets true/false from form
                        RedirectAttributes redirectAttributes,
                        HttpSession session) {

    try {
        // 1. 🔐 SECURITY CHECK
        User.Role userRole = (User.Role) session.getAttribute("userRole");
        if (userRole != User.Role.ADMIN) {
            return "redirect:/shows";
        }

        // 2. 📞 CONTROLLER → SERVICE Communication
        userService.updateUser(id, username, email, role, isActive);
        // 📦 SENDS: id=18, username="newUsername", email="new@email.com", role=ADMIN, isActive=true
        // 📦 RECEIVES: void (user updated in database)

        // 3. ✅ SUCCESS FEEDBACK
        redirectAttributes.addFlashAttribute("success", "User updated successfully!");
        return "redirect:/admin/users/" + id;

    } catch (RuntimeException e) {
        // 4. ❌ ERROR HANDLING
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return "redirect:/admin/users/" + id + "/edit";
    }
}
```

#### **Service Update Logic with Validation**

```java
// 📁 File: src/main/java/com/votingSys/service/UserService.java

@Transactional
public void updateUser(Long id, String username, String email, Role role, Boolean isActive) {

    // 1. 👤 Get existing user from database
    User user = userRepository.findById(id)
        .orElseThrow(() -> new RuntimeException("User not found"));

    // 2. 🔍 VALIDATE USERNAME UNIQUENESS
    if (!user.getUsername().equals(username)) {
        // Check if new username already exists
        boolean usernameExists = userRepository.findByUsername(username)
            .map(existing -> !existing.getId().equals(id))
            .orElse(false);
        if (usernameExists) {
            throw new RuntimeException("Username already exists");
        }
    }

    // 3. ✏️ UPDATE USER PROPERTIES
    user.setUsername(username);
    user.setEmail(email);
    user.setRole(role);
    user.setIsActive(isActive);

    // 4. 📞 SERVICE → REPOSITORY Communication
    userRepository.save(user);
    // 📦 SENDS: Updated User object
    // 📦 RECEIVES: Saved User object
    // 🔄 Behind the scenes: UPDATE users SET ... WHERE id = ?
}
```

### **3.2 User Status Toggle (Active/Inactive)**

#### **Status Toggle Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    USER STATUS TOGGLE FLOW                           │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin clicks "Activate" or "Deactivate" button           │
│  📁 File: templates/admin/users/list.html                            │
│  🔗 Form submits POST to: /admin/users/18/toggle-status              │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller receives toggle request                       │
│  📁 File: AdminController.java                                       │
│  📍 Extract: @PathVariable Long id                                   │
│  🛡️ Check: Prevent self-deactivation                                │
│  📞 Call: userService.toggleUserStatus(18)                           │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service toggles user status                              │
│  📁 File: UserService.java                                           │
│  👤 Get: Current user from database                                   │
│  🔄 Toggle: user.setIsActive(!user.getIsActive())                    │
│  📞 Call: userRepository.save(user)                                  │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Database updates user status                             │
│  📁 File: UserRepository.java                                        │
│  🔄 SQL: UPDATE users SET is_active = ? WHERE id = 18               │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 5: Success response                                         │
│  🔄 Redirect: /admin/users                                           │
└─────────────────────────────────────────────────────────────────────┘
```

#### **Controller Toggle Implementation**

```java
// 📁 File: src/main/java/com/votingSys/controller/AdminController.java

@PostMapping("/users/{id}/toggle-status")
public String toggleUserStatus(@PathVariable Long id,
                              RedirectAttributes redirectAttributes,
                              HttpSession session) {

    try {
        // 1. 🔐 SECURITY CHECK
        User.Role userRole = (User.Role) session.getAttribute("userRole");
        if (userRole != User.Role.ADMIN) {
            return "redirect:/shows";
        }

        // 2. 🛡️ PREVENT SELF-DEACTIVATION
        Long currentUserId = (Long) session.getAttribute("userId");
        if (currentUserId != null && currentUserId.equals(id)) {
            redirectAttributes.addFlashAttribute("error", "You cannot deactivate your own account!");
            return "redirect:/admin/users";
        }

        // 3. 📞 CONTROLLER → SERVICE Communication
        userService.toggleUserStatus(id);
        // 📦 SENDS: user ID
        // 📦 RECEIVES: void (status toggled in database)

        // 4. ✅ SUCCESS MESSAGE
        redirectAttributes.addFlashAttribute("success", "User status updated successfully!");
        return "redirect:/admin/users";

    } catch (RuntimeException e) {
        // 5. ❌ ERROR HANDLING
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return "redirect:/admin/users";
    }
}
```

---

## 🗑️ **4. Delete Operations (D)**

### **4.1 User Deletion**

#### **User Deletion Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    USER DELETION FLOW                                │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin clicks "Delete" button                             │
│  📁 File: templates/admin/users/list.html                            │
│  ⚠️ JavaScript confirmation: "Are you sure?"                        │
│  👤 Admin confirms deletion                                          │
│  🔗 Form submits POST to: /admin/users/18/delete                     │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller processes delete request                      │
│  📁 File: AdminController.java                                       │
│  📍 Extract: @PathVariable Long id                                   │
│  🛡️ Check: Prevent self-deletion                                    │
│  📞 Call: userService.deleteUser(18)                                 │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service validates deletion                               │
│  📁 File: UserService.java                                           │
│  👤 Verify: User exists in database                                  │
│  🗑️ Delete: User from database                                      │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Repository deletes from database                        │
│  📁 File: UserRepository.java                                        │
│  🔄 SQL: DELETE FROM users WHERE id = 18                            │
│  🔄 CASCADE: DELETE FROM votes WHERE user_id = 18                    │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 5: Success response                                         │
│  🔄 Redirect: /admin/users                                           │
└─────────────────────────────────────────────────────────────────────┘
```

#### **Controller Delete Implementation**

```java
// 📁 File: src/main/java/com/votingSys/controller/AdminController.java

@PostMapping("/users/{id}/delete")
public String deleteUser(@PathVariable Long id,
                        RedirectAttributes redirectAttributes,
                        HttpSession session) {

    try {
        // 1. 🔐 SECURITY CHECK
        User.Role userRole = (User.Role) session.getAttribute("userRole");
        if (userRole != User.Role.ADMIN) {
            return "redirect:/shows";
        }

        // 2. 🛡️ PREVENT SELF-DELETION
        Long currentUserId = (Long) session.getAttribute("userId");
        if (currentUserId != null && currentUserId.equals(id)) {
            redirectAttributes.addFlashAttribute("error", "You cannot delete your own account!");
            return "redirect:/admin/users";
        }

        // 3. 📞 CONTROLLER → SERVICE Communication
        userService.deleteUser(id);
        // 📦 SENDS: user ID to delete
        // 📦 RECEIVES: void (user deleted from database)

        // 4. ✅ SUCCESS MESSAGE
        redirectAttributes.addFlashAttribute("success", "User deleted successfully!");
        return "redirect:/admin/users";

    } catch (RuntimeException e) {
        // 5. ❌ ERROR HANDLING
        redirectAttributes.addFlashAttribute("error", e.getMessage());
        return "redirect:/admin/users";
    }
}
```

#### **Service Delete Logic with Safety Checks**

```java
// 📁 File: src/main/java/com/votingSys/service/UserService.java

@Transactional
public void deleteUser(Long id) {
    // 1. 👤 VERIFY USER EXISTS
    if (!userRepository.existsById(id)) {
        throw new RuntimeException("User not found");
    }
    // 📞 SERVICE → REPOSITORY Communication
    // 📦 SENDS: user ID
    // 📦 RECEIVES: boolean (true if exists)
    // 🔄 Behind the scenes: SELECT COUNT(*) FROM users WHERE id = ?

    // 2. 🗑️ DELETE USER
    userRepository.deleteById(id);
    // 📞 SERVICE → REPOSITORY Communication
    // 📦 SENDS: user ID
    // 📦 RECEIVES: void (user deleted)
    // 🔄 Behind the scenes: DELETE FROM users WHERE id = ?
    // 🔄 CASCADE: Also deletes related votes automatically

    // Why CASCADE delete?
    // - Maintains database integrity
    // - Prevents orphaned vote records
    // - Automatic cleanup of related data
}
```

### **4.2 Contestant Elimination**

#### **Contestant Elimination Communication Flow**

```
┌─────────────────────────────────────────────────────────────────────┐
│                    CONTESTANT ELIMINATION FLOW                       │
├─────────────────────────────────────────────────────────────────────┤
│  👤 Step 1: Admin clicks "Eliminate" button                          │
│  📁 File: templates/admin/contestants/list.html                      │
│  ⚠️ JavaScript confirmation: "Eliminate contestant?"                │
│  🔗 Form submits POST to: /admin/contestants/5/eliminate            │
├─────────────────────────────────────────────────────────────────────┤
│  🎮 Step 2: Controller processes elimination                         │
│  📁 File: AdminController.java                                       │
│  📍 Extract: @PathVariable Long id                                   │
│  🛡️ Check: User has ADMIN role                                      │
│  📞 Call: contestantService.eliminateContestant(5)                   │
├─────────────────────────────────────────────────────────────────────┤
│  💼 Step 3: Service eliminates contestant                            │
│  📁 File: ContestantService.java                                     │
│  ⭐ Get: Contestant from database                                     │
│  🚫 Set: contestant.setIsActive(false)                               │
│  📞 Call: contestantRepository.save(contestant)                      │
├─────────────────────────────────────────────────────────────────────┤
│  💾 Step 4: Database updates contestant status                       │
│  📁 File: ContestantRepository.java                                  │
│  🔄 SQL: UPDATE contestants SET is_active = false WHERE id = 5      │
├─────────────────────────────────────────────────────────────────────┤
│  ✅ Step 5: Success response                                         │
│  🔄 Redirect: /admin/dashboard                                       │
└─────────────────────────────────────────────────────────────────────┘
```

---

## 🔗 **5. File Communication Patterns**

### **5.1 Controller-to-Service Communication**

#### **Dependency Injection Pattern**

```java
@Controller
public class AdminController {

    @Autowired
    private UserService userService;        // 🔗 Auto-injected by Spring

    @Autowired
    private ShowService showService;        // 🔗 Auto-injected by Spring

    @Autowired
    private ContestantService contestantService; // 🔗 Auto-injected by Spring

    // How this works:
    // 1. Spring creates UserService, ShowService, ContestantService
    // 2. Spring "injects" these services into AdminController
    // 3. AdminController can call methods on these services
    // 4. No manual object creation needed
}
```

#### **Method Call Communication**

```java
// AdminController calls UserService
@GetMapping("/users")
public String manageUsers(Model model, HttpSession session) {
    List<User> users = userService.getAllUsers();  // 📞 Method call
    model.addAttribute("users", users);            // 📦 Pass to template
    return "admin/users/list";                     // 📄 Template location
}
```

### **5.2 Service-to-Repository Communication**

#### **Repository Method Calls**

```java
@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;  // 🔗 Auto-injected by Spring

    public List<User> getAllUsers() {
        return userRepository.findAll();    // 📞 Method call to repository
        // Behind the scenes: SELECT * FROM users
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id); // 📞 Method call to repository
        // Behind the scenes: SELECT * FROM users WHERE id = ?
    }
}
```

### **5.3 Template-to-Controller Communication**

#### **Form Submission Pattern**

```html
<!-- Template sends data to Controller -->
<form th:action="@{/admin/users/{id}/edit(id=${user.id})}" method="post">
    <input type="text" name="username" th:value="${user.username}">
    <input type="email" name="email" th:value="${user.email}">
    <select name="role">
        <option value="USER" th:selected="${user.role.toString() == 'USER'}">User</option>
        <option value="ADMIN" th:selected="${user.role.toString() == 'ADMIN'}">Admin</option>
    </select>
    <button type="submit">Update User</button>
</form>

<!-- How this communicates: -->
<!-- 1. Form collects user input -->
<!-- 2. Submits POST to /admin/users/18/edit -->
<!-- 3. Includes form data: username=johndoe, email=john@example.com, role=ADMIN -->
<!-- 4. AdminController receives this data via @RequestParam -->
```

---

## 💾 **6. Database Integration**

### **6.1 Entity-to-Table Mapping**

#### **User Entity Database Mapping**

```java
@Entity                 // 🗄️ This class = database table
@Table(name = "users")  // 📋 Table name = "users"
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;        // 🔢 Maps to: BIGINT PRIMARY KEY AUTO_INCREMENT

    @Column(unique = true, nullable = false, length = 50)
    private String username; // 📋 Maps to: VARCHAR(50) UNIQUE NOT NULL

    @Column(unique = true, nullable = false, length = 100)
    private String email;   // 📋 Maps to: VARCHAR(100) UNIQUE NOT NULL

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;      // 📋 Maps to: ENUM('USER', 'ADMIN', 'CONTESTANT', 'SPONSOR')

    @Column(name = "is_active")
    private Boolean isActive; // 📋 Maps to: TINYINT(1), column name = "is_active"

    @Column(name = "created_at")
    private LocalDateTime createdAt; // 📋 Maps to: DATETIME, column name = "created_at"
}
```

### **6.2 Repository Query Generation**

#### **Automatic Query Generation**

```java
// UserRepository extends JpaRepository<User, Long>

// These method calls automatically generate SQL:

findAll()           // SELECT * FROM users
findById(Long id)   // SELECT * FROM users WHERE id = ?
save(User user)     // INSERT INTO users (...) VALUES (...) or UPDATE users SET ... WHERE id = ?
deleteById(Long id) // DELETE FROM users WHERE id = ?
count()             // SELECT COUNT(*) FROM users

// Custom queries:
findByUsername(String username)  // SELECT * FROM users WHERE username = ?
findByRole(Role role)           // SELECT * FROM users WHERE role = ?
findByIsActive(Boolean active)  // SELECT * FROM users WHERE is_active = ?
```

### **6.3 Transaction Management**

#### **@Transactional Communication**

```java
@Service
@Transactional  // 🎯 What happens with @Transactional?
public class VotingService {

    public void castVote(Long userId, Long contestantId, String ipAddress) {
        // This method performs multiple database operations:

        // 1. Save vote
        voteRepository.save(vote);

        // 2. Update contestant vote count
        contestantRepository.incrementVoteCount(contestantId);

        // 3. Update user total votes
        userRepository.save(user);

        // @Transactional ensures:
        // - All operations succeed together OR all fail together
        // - Database consistency is maintained
        // - Automatic rollback on errors
        // - Isolation from other database transactions
    }
}
```

---

## 🛡️ **7. Security Integration in CRUD**

### **7.1 Authentication in CRUD Operations**

#### **Security Checks in Every Operation**

```java
// In AdminController - Every method has this check:

User.Role userRole = (User.Role) session.getAttribute("userRole");
if (userRole != User.Role.ADMIN) {
    return "redirect:/shows";  // 🚫 Block non-admins
}

// This pattern appears in:
// - manageUsers() - View user list
// - viewUser() - View single user
// - editUserForm() - Show edit form
// - updateUser() - Process user updates
// - deleteUser() - Delete user
// - toggleUserStatus() - Activate/deactivate user
```

### **7.2 Authorization Flow**

#### **Role-Based Access Control**

```java
// SecurityConfig.java defines what each role can access:

.requestMatchers("/admin/**").hasRole("ADMIN")        // Only ADMINs
.requestMatchers("/contestant/**").hasRole("CONTESTANT") // Only CONTESTANTs
.requestMatchers("/sponsor/**").hasRole("SPONSOR")    // Only SPONSORs
.requestMatchers("/vote/**").authenticated()          // Any logged-in user

// How this works:
// 1. User visits /admin/users
// 2. SecurityConfig intercepts request
// 3. Checks session.getAttribute("userRole")
// 4. If not "ADMIN", redirects to /shows
// 5. If "ADMIN", allows request to continue
```

### **7.3 Input Validation Security**

#### **Server-Side Validation in CRUD**

```java
// In UserService.updateUser():

public void updateUser(Long id, String username, String email, Role role, Boolean isActive) {
    // 1. ✅ NULL CHECKS
    if (username == null || username.trim().isEmpty()) {
        throw new RuntimeException("Username is required");
    }

    // 2. 🔍 UNIQUENESS VALIDATION
    if (!userRepository.findById(id).getUsername().equals(username)) {
        boolean exists = userRepository.findByUsername(username)
            .map(user -> !user.getId().equals(id))
            .orElse(false);
        if (exists) {
            throw new RuntimeException("Username already exists");
        }
    }

    // 3. 📧 EMAIL FORMAT VALIDATION
    if (email == null || !email.contains("@")) {
        throw new RuntimeException("Valid email is required");
    }
}
```

---

## 📊 **8. CRUD Operation Summary**

### **8.1 Complete CRUD Communication Matrix**

| Operation         | HTTP Method | URL Pattern                       | Controller Method    | Service Method       | Repository Method | SQL Generated                       |
|-------------------|-------------|-----------------------------------|----------------------|----------------------|-------------------|-------------------------------------|
| **Create User**   | POST        | `/auth/register`                  | `registerUser()`     | `registerUser()`     | `save()`          | `INSERT INTO users`                 |
| **Read Users**    | GET         | `/admin/users`                    | `manageUsers()`      | `getAllUsers()`      | `findAll()`       | `SELECT * FROM users`               |
| **Read User**     | GET         | `/admin/users/{id}`               | `viewUser()`         | `getUserById()`      | `findById()`      | `SELECT * FROM users WHERE id = ?`  |
| **Update User**   | POST        | `/admin/users/{id}/edit`          | `updateUser()`       | `updateUser()`       | `save()`          | `UPDATE users SET ... WHERE id = ?` |
| **Delete User**   | POST        | `/admin/users/{id}/delete`        | `deleteUser()`       | `deleteUser()`       | `deleteById()`    | `DELETE FROM users WHERE id = ?`    |
| **Toggle Status** | POST        | `/admin/users/{id}/toggle-status` | `toggleUserStatus()` | `toggleUserStatus()` | `save()`          | `UPDATE users SET is_active = ?`    |

### **8.2 File Communication Count**

#### **Files Involved in Each CRUD Operation:**

**Create (User Registration):**

- 🌐 `templates/auth/register.html` - Form interface
- 🎮 `AuthController.java` - Request handling
- 💼 `UserService.java` - Business logic
- 💾 `UserRepository.java` - Database access
- 📧 `EmailService.java` - Email notification
- 🛡️ `SecurityConfig.java` - Security validation
- **Total: 6 files + database**

**Read (User List):**

- 🌐 `templates/admin/users/list.html` - Display interface
- 🎮 `AdminController.java` - Data retrieval
- 💼 `UserService.java` - Business logic
- 💾 `UserRepository.java` - Database query
- 🛡️ `SecurityConfig.java` - Access control
- **Total: 5 files + database**

**Update (User Edit):**

- 🌐 `templates/admin/users/edit.html` - Edit form
- 🌐 `templates/admin/users/view.html` - Display updated data
- 🎮 `AdminController.java` - Update processing
- 💼 `UserService.java` - Update logic
- 💾 `UserRepository.java` - Database update
- 🛡️ `SecurityConfig.java` - Permission checks
- **Total: 6 files + database**

**Delete (User Removal):**

- 🌐 `templates/admin/users/list.html` - Delete button
- 🎮 `AdminController.java` - Delete processing
- 💼 `UserService.java` - Delete logic
- 💾 `UserRepository.java` - Database deletion
- 🛡️ `SecurityConfig.java` - Permission validation
- **Total: 5 files + database**

---

## 🎯 **9. Key Communication Points**

### **9.1 Dependency Injection Flow**

```
Spring Container
    ↓
Creates Repository instances
    ↓
Injects Repositories into Services (@Autowired)
    ↓
Creates Service instances
    ↓
Injects Services into Controllers (@Autowired)
    ↓
Controllers ready to handle HTTP requests
```

### **9.2 Request-Response Cycle**

```
HTTP Request (from browser)
    ↓
Security Filter (authentication/authorization)
    ↓
Controller (extracts data, calls services)
    ↓
Service (business logic, calls repositories)
    ↓
Repository (database queries)
    ↓
Database (data storage/retrieval)
    ↓
Repository (converts to objects)
    ↓
Service (processes data)
    ↓
Controller (prepares model)
    ↓
Template (renders HTML)
    ↓
HTTP Response (back to browser)
```

### **9.3 Error Handling Communication**

```
Exception thrown in Repository
    ↓
Propagates up to Service
    ↓
Service catches or re-throws
    ↓
Propagates up to Controller
    ↓
Controller adds error message to RedirectAttributes
    ↓
Redirects to error page or same form
    ↓
Template displays error message to user
```

This comprehensive guide shows exactly **how files communicate** during CRUD operations in your VotingSys project. Each
operation involves multiple files working together in a coordinated manner to ensure data integrity and security.