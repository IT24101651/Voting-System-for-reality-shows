# OAuth2 Social Media Integration Setup Guide

## 🔐 OAuth2 Configuration for VotingSys

This guide explains how to set up Google and Facebook OAuth2 integration for social media login.

---

## 📋 Prerequisites

- Google Cloud Console account
- Facebook Developer account
- VotingSys application running on `http://localhost:8080`

---

## 🔧 Google OAuth2 Setup

### Step 1: Create Google Cloud Project

1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing one
3. Enable the Google+ API

### Step 2: Configure OAuth2 Credentials

1. Go to **APIs & Services** → **Credentials**
2. Click **Create Credentials** → **OAuth 2.0 Client IDs**
3. Choose **Web application**
4. Set **Authorized redirect URIs**:
   ```
   http://localhost:8080/login/oauth2/code/google
   ```
5. Copy the **Client ID** and **Client Secret**

### Step 3: Update Application Properties

```properties
# Replace with your actual Google credentials
spring.security.oauth2.client.registration.google.client-id=YOUR_GOOGLE_CLIENT_ID
spring.security.oauth2.client.registration.google.client-secret=YOUR_GOOGLE_CLIENT_SECRET
```

---

## 📘 Facebook OAuth2 Setup

### Step 1: Create Facebook App

1. Go to [Facebook Developers](https://developers.facebook.com/)
2. Click **Create App** → **Consumer**
3. Enter app name and contact email

### Step 2: Configure Facebook Login

1. Add **Facebook Login** product to your app
2. Go to **Facebook Login** → **Settings**
3. Add **Valid OAuth Redirect URIs**:
   ```
   http://localhost:8080/login/oauth2/code/facebook
   ```

### Step 3: Get App Credentials

1. Go to **Settings** → **Basic**
2. Copy **App ID** and **App Secret**

### Step 4: Update Application Properties

```properties
# Replace with your actual Facebook credentials
spring.security.oauth2.client.registration.facebook.client-id=YOUR_FACEBOOK_APP_ID
spring.security.oauth2.client.registration.facebook.client-secret=YOUR_FACEBOOK_APP_SECRET
```

---

## 🚀 Environment Variables (Recommended)

For security, use environment variables instead of hardcoding credentials:

### Windows (Command Prompt):

```cmd
set GOOGLE_CLIENT_ID=your_google_client_id
set GOOGLE_CLIENT_SECRET=your_google_client_secret
set FACEBOOK_CLIENT_ID=your_facebook_app_id
set FACEBOOK_CLIENT_SECRET=your_facebook_app_secret
```

### Windows (PowerShell):

```powershell
$env:GOOGLE_CLIENT_ID="your_google_client_id"
$env:GOOGLE_CLIENT_SECRET="your_google_client_secret"
$env:FACEBOOK_CLIENT_ID="your_facebook_app_id"
$env:FACEBOOK_CLIENT_SECRET="your_facebook_app_secret"
```

### Linux/Mac:

```bash
export GOOGLE_CLIENT_ID=your_google_client_id
export GOOGLE_CLIENT_SECRET=your_google_client_secret
export FACEBOOK_CLIENT_ID=your_facebook_app_id
export FACEBOOK_CLIENT_SECRET=your_facebook_app_secret
```

---

## 🧪 Testing OAuth2 Integration

### Step 1: Start Application

```bash
mvn spring-boot:run
```

### Step 2: Test Social Login

1. Go to `http://localhost:8080/auth/login`
2. Click **Continue with Google** or **Continue with Facebook**
3. Complete OAuth2 flow
4. Verify user is created and logged in

### Step 3: Verify User Data

1. Check admin dashboard for new OAuth2 users
2. Verify user profiles show OAuth2 registration source
3. Test voting functionality with OAuth2 users

---

## 🔍 Troubleshooting

### Common Issues:

#### 1. Invalid Redirect URI

**Error:** `redirect_uri_mismatch`
**Solution:** Ensure redirect URIs match exactly in OAuth2 provider settings

#### 2. Invalid Client Credentials

**Error:** `invalid_client`
**Solution:** Verify client ID and secret are correct

#### 3. Scope Issues

**Error:** `invalid_scope`
**Solution:** Check that requested scopes are enabled in OAuth2 provider

#### 4. HTTPS Required (Production)

**Error:** `redirect_uri_mismatch` in production
**Solution:** Use HTTPS URLs for production deployment

---

## 🔒 Security Considerations

### Production Deployment:

1. **Use HTTPS** for all OAuth2 redirect URIs
2. **Store credentials securely** (environment variables, secrets manager)
3. **Validate redirect URIs** strictly
4. **Monitor OAuth2 usage** for suspicious activity
5. **Keep credentials secret** - never commit to version control

### OAuth2 Redirect URIs for Production:

```
https://yourdomain.com/login/oauth2/code/google
https://yourdomain.com/login/oauth2/code/facebook
```

---

## 📊 Features Enabled

### ✅ What Works:

- **Google OAuth2 Login** - Users can sign in with Google accounts
- **Facebook OAuth2 Login** - Users can sign in with Facebook accounts
- **Automatic User Creation** - New users created from OAuth2 data
- **Profile Integration** - OAuth2 users get proper profiles
- **Role Assignment** - OAuth2 users get USER role by default
- **Session Management** - Same session handling as regular users
- **Voting Access** - OAuth2 users can vote like regular users

### 🎯 User Experience:

- **One-Click Registration** - No need to fill forms
- **Seamless Login** - Quick access with existing social accounts
- **Profile Pre-population** - Name and email from social accounts
- **Consistent UI** - Social buttons integrated into existing design

---

## 📝 Notes

- OAuth2 users don't have passwords (they authenticate via social providers)
- User emails from OAuth2 providers are used as usernames
- Bio field indicates registration source (e.g., "Registered via Google")
- Last login time is updated on each OAuth2 authentication
- Existing users with same email will be linked to OAuth2 accounts

---

*This completes the US01 user story: "As a Casual Viewer, I want to quickly register via social media so that I can vote
without creating a new account."*
