# Database Schema Design - Simplified

## Web-based Voting System for Reality Shows

### Schema Overview

Simplified schema focusing on core functionality:

- Basic user management
- Simple voting system
- Contestant management
- Show management

---

## 📊 Entity Relationship Diagram

```
Users (1) -----> (M) Votes (M) -----> (1) Contestants
                                           |
                                           |
                                           v
                                        Shows
```

---

## 🗃️ Database Tables

### 1. **users** - Core User Management

```sql
CREATE TABLE users (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    role ENUM('USER', 'ADMIN') DEFAULT 'USER',
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 2. **shows** - Reality Show Management

```sql
CREATE TABLE shows (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    status ENUM('ACTIVE', 'COMPLETED') DEFAULT 'ACTIVE',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

### 3. **contestants** - Contestant Management

```sql
CREATE TABLE contestants (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    show_id BIGINT NOT NULL,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    image_url VARCHAR(500),
    is_active BOOLEAN DEFAULT TRUE,
    vote_count BIGINT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (show_id) REFERENCES shows(id) ON DELETE CASCADE
);
```

### 4. **votes** - Core Voting System

```sql
CREATE TABLE votes (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    contestant_id BIGINT NOT NULL,
    vote_timestamp TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (contestant_id) REFERENCES contestants(id),
    UNIQUE KEY unique_user_contestant (user_id, contestant_id)
);
```

---

## 🔍 Key Indexes for Performance

```sql
-- Users table indexes
CREATE INDEX idx_users_email ON users(email);
CREATE INDEX idx_users_role ON users(role);

-- Votes table indexes
CREATE INDEX idx_votes_user_id ON votes(user_id);
CREATE INDEX idx_votes_contestant_id ON votes(contestant_id);
CREATE INDEX idx_votes_timestamp ON votes(vote_timestamp);

-- Contestants table indexes
CREATE INDEX idx_contestants_show_id ON contestants(show_id);
CREATE INDEX idx_contestants_active ON contestants(is_active);
```

---

## 📋 Core Features Supported

| Feature               | Tables Used               | Description                      |
|-----------------------|---------------------------|----------------------------------|
| User Registration     | users                     | Simple username/email/password   |
| Show Management       | shows                     | Basic show information           |
| Contestant Management | contestants, shows        | Contestants linked to shows      |
| Voting System         | votes, users, contestants | One vote per user per contestant |
| Vote Counting         | contestants.vote_count    | Real-time vote tallies           |

---

## 🚀 Sprint 1 Implementation Focus

This simplified schema supports:

- ✅ **Basic user registration and login**
- ✅ **Show and contestant management**
- ✅ **Core voting functionality**
- ✅ **One vote per user per contestant rule**
- ✅ **Real-time vote counting**

**Next Steps:**

1. Create JPA Entity models
2. Build Repository interfaces
3. Implement basic services
4. Create voting controllers
   CREATE INDEX idx_users_role ON users(role);
   CREATE INDEX idx_users_active ON users(is_active);

-- Votes table indexes
CREATE INDEX idx_votes_user_id ON votes(user_id);
CREATE INDEX idx_votes_contestant_id ON votes(contestant_id);
CREATE INDEX idx_votes_round_id ON votes(voting_round_id);
CREATE INDEX idx_votes_timestamp ON votes(vote_timestamp);
CREATE INDEX idx_votes_ip ON votes(voter_ip);

-- Contestants table indexes
CREATE INDEX idx_contestants_show_id ON contestants(show_id);
CREATE INDEX idx_contestants_active ON contestants(is_active);

-- Voting rounds table indexes
CREATE INDEX idx_voting_rounds_show_id ON voting_rounds(show_id);
CREATE INDEX idx_voting_rounds_status ON voting_rounds(status);
CREATE INDEX idx_voting_rounds_time ON voting_rounds(start_time, end_time);

-- Analytics events indexes
CREATE INDEX idx_analytics_user_id ON analytics_events(user_id);
CREATE INDEX idx_analytics_event_type ON analytics_events(event_type);
CREATE INDEX idx_analytics_timestamp ON analytics_events(timestamp);

-- Fraud detection indexes
CREATE INDEX idx_fraud_user_id ON fraud_detection_logs(user_id);
CREATE INDEX idx_fraud_type ON fraud_detection_logs(fraud_type);
CREATE INDEX idx_fraud_detected_at ON fraud_detection_logs(detected_at);

```

---

## 📋 Sample Data Relationships

### User Stories Mapping to Tables:

| User Story | Primary Tables | Supporting Tables |
|------------|----------------|-------------------|
| US01: Social Registration | users, user_profiles | otp_verifications |
| US02: Contestant Listing | contestants, shows | voting_rounds |
| US03: Single Vote per Episode | votes, voting_rounds | fraud_detection_logs |
| US06: CAPTCHA Security | votes | fraud_detection_logs |
| US09: Real-time Vote Counts | votes, contestants | analytics_events |
| US15: Demographic Reports | user_profiles, votes | analytics_events |

---

## 🔄 Data Flow Examples

### Voting Process:
1. User selects contestant → Check `voting_rounds` for active round
2. Validate vote → Check `votes` for existing vote in round
3. Cast vote → Insert into `votes`, update `contestants.total_votes`
4. Fraud check → Log in `fraud_detection_logs` if suspicious
5. Analytics → Record event in `analytics_events`

### User Registration:
1. Submit form → Insert into `users`
2. Send OTP → Insert into `otp_verifications`
3. Verify OTP → Update `users.email_verified`
4. Create profile → Insert into `user_profiles`
5. Track event → Insert into `analytics_events`

This schema supports all PRD requirements and provides scalability for future enhancements!
