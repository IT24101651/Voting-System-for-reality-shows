# VotingSys - Data Flow & Architecture Guide

This document explains the complete data flow architecture of the VotingSys application, showing how data moves through
different layers from user interaction to database storage and back.

## 🏗️ Architecture Overview

```mermaid
graph TB
    A[User Browser] --> B[Controller Layer]
    B --> C[Service Layer]
    C --> D[Repository Layer]
    D --> E[Database]
    
    B --> F[Thymeleaf Templates]
    F --> A
    
    G[Security Layer] --> B
    H[Global Controller Advice] --> F
```

## 📊 Complete Data Flow Example: User Voting Process

Let's trace a complete voting request from start to finish:

### 1. 🌐 Frontend Request (User Action)

**User clicks "Vote" button on contestant card**

```html
<!-- Template: shows/vote.html -->
<form th:action="@{/vote/{id}(id=${contestant.id})}" method="post">
    <input type="hidden" name="showId" th:value="${show.id}">
    <button type="submit" class="btn btn-vote">
        <i class="bi bi-heart-fill"></i> Vote for <span th:text="${contestant.name}">Contestant</span>
    </button>
</form>
```

**HTTP Request Generated:**

```
POST /vote/5
Content-Type: application/x-www-form-urlencoded
showId=1
```

### 2. 🔒 Security Layer (Spring Security)

**SecurityConfig.java processes the request:**

```java
@Configuration
@EnableWebSecurity
public class SecurityConfig {
    
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) {
        return http
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers("/vote/**").authenticated()  // ✅ User must be logged in
                // ... other rules
            )
            .build();
    }
}
```

**Security Checks:**

- ✅ User authentication verified
- ✅ CSRF token validated
- ✅ Session active and valid
- ✅ User has permission to vote

### 3. 🎮 Controller Layer (Request Handling)

**VotingController.java receives the request:**

```java
@Controller
@RequestMapping("/vote")
public class VotingController {

    @Autowired
    private VotingService votingService;
    
    @Autowired
    private FraudDetectionService fraudDetectionService;

    @PostMapping("/{contestantId}")
    public String castVote(@PathVariable Long contestantId,
                          @RequestParam Long showId,
                          HttpServletRequest request,
                          HttpSession session,
                          RedirectAttributes redirectAttributes) {
        
        // 1. Extract user information from session
        Long userId = (Long) session.getAttribute("userId");
        String ipAddress = getClientIpAddress(request);
        
        try {
            // 2. Fraud detection check
            if (!fraudDetectionService.isVoteAllowed(userId, ipAddress)) {
                redirectAttributes.addFlashAttribute("error", "Rate limit exceeded. Please try again later.");
                return "redirect:/shows/" + showId + "/vote";
            }
            
            // 3. Process the vote through service layer
            votingService.castVote(userId, contestantId, ipAddress);
            
            // 4. Success response
            redirectAttributes.addFlashAttribute("success", "Vote cast successfully!");
            return "redirect:/shows/" + showId + "/vote";
            
        } catch (RuntimeException e) {
            // 5. Error handling
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/shows/" + showId + "/vote";
        }
    }
}
```

**Controller Responsibilities:**

- 🔍 Extract request parameters and session data
- 🛡️ Call fraud detection service
- 📞 Delegate business logic to service layer
- 🔄 Handle success/error responses
- 🎯 Redirect with flash messages

### 4. 🧠 Service Layer (Business Logic)

**VotingService.java processes the business logic:**

```java
@Service
@Transactional
public class VotingService {

    @Autowired
    private VoteRepository voteRepository;
    
    @Autowired
    private ContestantService contestantService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private FraudDetectionService fraudDetectionService;

    public void castVote(Long userId, Long contestantId, String ipAddress) {
        
        // 1. Validate user exists and is active
        User user = userService.getUserById(userId)
            .orElseThrow(() -> new RuntimeException("User not found"));
            
        if (!user.getIsActive()) {
            throw new RuntimeException("User account is inactive");
        }
        
        // 2. Validate contestant exists and is active
        Contestant contestant = contestantService.findById(contestantId)
            .orElseThrow(() -> new RuntimeException("Contestant not found"));
            
        if (!contestant.getIsActive()) {
            throw new RuntimeException("Contestant is not active");
        }
        
        // 3. Check if user already voted for this contestant
        if (voteRepository.existsByUserIdAndContestantId(userId, contestantId)) {
            throw new RuntimeException("You have already voted for this contestant");
        }
        
        // 4. Create and save vote record
        Vote vote = new Vote();
        vote.setUser(user);
        vote.setContestant(contestant);
        vote.setVoteTimestamp(LocalDateTime.now());
        vote.setIpAddress(ipAddress);
        
        Vote savedVote = voteRepository.save(vote);
        
        // 5. Update contestant vote count
        contestantService.incrementVoteCount(contestantId);
        
        // 6. Log fraud detection data
        fraudDetectionService.logVoteAttempt(userId, contestantId, ipAddress, true);
        
        // 7. Send notification (if enabled)
        // emailService.sendVoteConfirmation(user.getEmail(), contestant.getName());
    }
}
```

**Service Layer Responsibilities:**

- ✅ Business rule validation
- 🔄 Coordinate multiple repository operations
- 📊 Update related data (vote counts)
- 📝 Logging and audit trails
- 🔗 Orchestrate cross-service operations

### 5. 💾 Repository Layer (Data Access)

**Multiple repositories are involved:**

#### VoteRepository.java

```java
@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {
    
    // Check if user already voted for contestant
    boolean existsByUserIdAndContestantId(Long userId, Long contestantId);
    
    // Get user's voting history
    List<Vote> findByUserIdOrderByVoteTimestampDesc(Long userId);
    
    // Get votes for a specific contestant
    List<Vote> findByContestantId(Long contestantId);
    
    // Count votes by time period
    @Query("SELECT COUNT(v) FROM Vote v WHERE v.voteTimestamp >= :startTime")
    long countVotesSince(@Param("startTime") LocalDateTime startTime);
}
```

#### ContestantRepository.java

```java
@Repository
public interface ContestantRepository extends JpaRepository<Contestant, Long> {
    
    // Update vote count
    @Modifying
    @Query("UPDATE Contestant c SET c.voteCount = c.voteCount + 1 WHERE c.id = :id")
    void incrementVoteCount(@Param("id") Long id);
    
    // Find contestants by show
    List<Contestant> findByShowIdAndIsActive(Long showId, Boolean isActive);
}
```

**Repository Responsibilities:**

- 💾 Direct database operations
- 🔍 Custom query methods
- 📊 Data aggregation queries
- 🔄 Batch operations

### 6. 🗄️ Database Layer (MySQL)

**Database tables involved in voting:**

```sql
-- votes table
CREATE TABLE votes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    contestant_id BIGINT NOT NULL,
    vote_timestamp DATETIME NOT NULL,
    ip_address VARCHAR(45),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (contestant_id) REFERENCES contestants(id),
    UNIQUE KEY unique_user_contestant (user_id, contestant_id)
);

-- contestants table (vote_count updated)
CREATE TABLE contestants (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    show_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    vote_count BIGINT DEFAULT 0,
    is_active BOOLEAN DEFAULT TRUE,
    -- ... other fields
);

-- fraud_detection_logs table
CREATE TABLE fraud_detection_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT,
    action_type VARCHAR(50),
    ip_address VARCHAR(45),
    timestamp DATETIME,
    blocked BOOLEAN DEFAULT FALSE
);
```

**Database Operations:**

1. **INSERT** new vote record
2. **UPDATE** contestant vote count
3. **INSERT** fraud detection log
4. **SELECT** validation queries

### 7. 🔄 Response Flow (Back to User)

**After successful database operations:**

#### Service Layer Response

```java
// VotingService completes successfully
// Returns to VotingController
```

#### Controller Layer Response

```java
// VotingController receives success
redirectAttributes.addFlashAttribute("success", "Vote cast successfully!");
return "redirect:/shows/" + showId + "/vote";
```

#### Template Rendering

```html
<!-- shows/vote.html -->
<div class="alert alert-success" th:if="${success}">
    <i class="bi bi-check-circle"></i> 
    <span th:text="${success}">Vote cast successfully!</span>
</div>

<!-- Updated vote count displayed -->
<div class="vote-count">
    <i class="bi bi-heart-fill text-danger"></i>
    <span th:text="${contestant.voteCount}">156</span> votes
</div>
```

#### GlobalControllerAdvice Enhancement

```java
@ControllerAdvice
public class GlobalControllerAdvice {
    
    @ModelAttribute
    public void addSessionAttributesToModel(Model model, HttpSession session) {
        // Ensures user session data is available in templates
        User loggedInUser = (User) session.getAttribute("loggedInUser");
        if (loggedInUser != null) {
            model.addAttribute("loggedInUser", loggedInUser);
            model.addAttribute("isLoggedIn", true);
        }
    }
}
```

## 🎭 Role-Based Data Flow Examples

### 👤 Admin User Management Flow

```mermaid
sequenceDiagram
    participant A as Admin Browser
    participant C as AdminController
    participant S as UserService
    participant R as UserRepository
    participant D as Database
    
    A->>C: POST /admin/users/5/edit
    C->>S: updateUser(id, username, email, role, status)
    S->>R: findById(5)
    R->>D: SELECT * FROM users WHERE id = 5
    D->>R: User data
    R->>S: User entity
    S->>S: Validate business rules
    S->>R: save(updatedUser)
    R->>D: UPDATE users SET ... WHERE id = 5
    D->>R: Success
    R->>S: Updated user
    S->>C: Success
    C->>A: Redirect with success message
```

### 🎭 Contestant Profile Update Flow

```mermaid
sequenceDiagram
    participant C as Contestant Browser
    participant CC as ContestantController
    participant CS as ContestantService
    participant CR as ContestantRepository
    participant D as Database
    
    C->>CC: POST /contestant/profile/edit
    CC->>CS: updateProfile(userId, name, bio, imageUrl)
    CS->>CR: findByUserId(userId)
    CR->>D: SELECT * FROM contestants WHERE user_id = ?
    D->>CR: Contestant data
    CR->>CS: Contestant entity
    CS->>CS: Update fields
    CS->>CR: save(contestant)
    CR->>D: UPDATE contestants SET ...
    D->>CR: Success
    CR->>CS: Updated contestant
    CS->>CC: Success
    CC->>C: Redirect to dashboard
```

### 💼 Sponsor Ad Management Flow

```mermaid
sequenceDiagram
    participant S as Sponsor Browser
    participant SC as SponsorController
    participant AS as AdService
    participant AR as AdRepository
    participant D as Database
    
    S->>SC: POST /sponsor/ads/create
    SC->>AS: createAdvertisement(sponsorId, title, content, ...)
    AS->>AS: Validate ad content
    AS->>AR: save(advertisement)
    AR->>D: INSERT INTO advertisements ...
    D->>AR: New ad ID
    AR->>AS: Saved advertisement
    AS->>SC: Success
    SC->>S: Redirect to ads dashboard
```

## 🔧 Key Architecture Components

### 1. **Model Layer (JPA Entities)**

```java
@Entity
@Table(name = "votes")
public class Vote {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "contestant_id")
    private Contestant contestant;
    
    // ... other fields and methods
}
```

### 2. **Repository Layer (Data Access)**

```java
@Repository
public interface VoteRepository extends JpaRepository<Vote, Long> {
    // Custom query methods
    List<Vote> findByUserIdOrderByVoteTimestampDesc(Long userId);
    boolean existsByUserIdAndContestantId(Long userId, Long contestantId);
}
```

### 3. **Service Layer (Business Logic)**

```java
@Service
@Transactional
public class VotingService {
    // Business logic methods
    public void castVote(Long userId, Long contestantId, String ipAddress) {
        // Complex business logic here
    }
}
```

### 4. **Controller Layer (Web Layer)**

```java
@Controller
@RequestMapping("/vote")
public class VotingController {
    // Handle HTTP requests and responses
    @PostMapping("/{contestantId}")
    public String castVote(...) {
        // Request handling logic
    }
}
```

### 5. **Template Layer (Presentation)**

```html
<!-- Thymeleaf template -->
<form th:action="@{/vote/{id}(id=${contestant.id})}" method="post">
    <!-- Form fields -->
</form>
```

## 🛡️ Security & Cross-Cutting Concerns

### Authentication Flow

```java
// CustomAuthenticationSuccessHandler
@Override
public void onAuthenticationSuccess(...) {
    // Set session attributes
    session.setAttribute("loggedInUser", user);
    session.setAttribute("userId", user.getId());
    session.setAttribute("userRole", user.getRole());
}
```

### Fraud Detection Integration

```java
// Integrated at service layer
@Service
public class FraudDetectionService {
    public boolean isVoteAllowed(Long userId, String ipAddress) {
        // Rate limiting logic
        // IP monitoring
        // Suspicious activity detection
    }
}
```

### Global Template Data

```java
// GlobalControllerAdvice
@ControllerAdvice
public class GlobalControllerAdvice {
    @ModelAttribute
    public void addSessionAttributesToModel(Model model, HttpSession session) {
        // Makes session data available to all templates
    }
}
```

## 📊 Data Validation & Error Handling

### Validation Layers

1. **Frontend Validation** (JavaScript)
2. **Controller Validation** (Spring Validation)
3. **Service Layer Validation** (Business Rules)
4. **Database Constraints** (Foreign Keys, Unique Constraints)

### Error Handling Strategy

```java
try {
    // Business operation
    votingService.castVote(userId, contestantId, ipAddress);
    redirectAttributes.addFlashAttribute("success", "Vote cast successfully!");
} catch (RuntimeException e) {
    redirectAttributes.addFlashAttribute("error", e.getMessage());
}
```

## 🔄 Transaction Management

```java
@Service
@Transactional  // Ensures data consistency
public class VotingService {
    
    public void castVote(Long userId, Long contestantId, String ipAddress) {
        // All operations in single transaction
        // If any fails, all rollback
        voteRepository.save(vote);
        contestantService.incrementVoteCount(contestantId);
        fraudDetectionService.logVoteAttempt(...);
    }
}
```

## 📈 Performance Considerations

### Database Optimization

- **Indexes** on frequently queried columns
- **Lazy Loading** for entity relationships
- **Query Optimization** with custom JPQL
- **Connection Pooling** for database connections

### Caching Strategy

- **Session Caching** for user data
- **Application Caching** for static data
- **Database Query Caching** for repeated queries

---

This architecture ensures **separation of concerns**, **maintainability**, **scalability**, and **security** throughout
the VotingSys application. Each layer has a specific responsibility and communicates through well-defined interfaces.
