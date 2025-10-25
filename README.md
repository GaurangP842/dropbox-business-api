# Dropbox Business API Integration

> Java 8 implementation of Dropbox Business APIs with OAuth2 authentication for team management and monitoring.

**Author:** Gaurang Pendse  

---

## 📋 Overview

This project implements a complete integration with Dropbox Business APIs, demonstrating:
- OAuth2 Authorization Code Flow implementation
- Team information retrieval (organization name, license count)
- User management (list all team members)
- Session tracking (monitor active devices and sign-in activity)

All implemented using **Java 8 standard library only** - no external dependencies.

---

## 🎯 What Was Done

### APIs Implemented

1. **OAuth2 Authentication**
   - Endpoint: `POST /oauth2/token`
   - Implements full authorization code flow
   - Handles token exchange and validation

2. **Get Team Information**
   - Endpoint: `POST /2/team/get_info`
   - Scope: `team_info.read`
   - Returns organization name, team ID, and license information

3. **List Team Members**
   - Endpoint: `POST /2/team/members/list_v2`
   - Scope: `members.read`
   - Returns all users with emails, names, roles, and status

4. **List Team Devices**
   - Endpoint: `POST /2/team/devices/list_team_devices`
   - Scope: `sessions.list`
   - Returns active sessions with timestamps, IPs, and device info

---

## 🏗️ Project Structure

```
dropbox-business-api/
├── src/main/java/com/cloudeagle/dropbox/
│   ├── DropboxConfig.java          # OAuth credentials and API endpoints
│   ├── DropboxOAuthHelper.java     # OAuth2 flow implementation
│   ├── DropboxApiClient.java       # API client with all endpoints
│   └── DropboxBusinessApp.java     # Main application (CLI)
├── .gitignore
└── README.md
```

### Component Details

- **DropboxConfig.java**: Configuration class with OAuth URLs, credentials, and scopes
- **DropboxOAuthHelper.java**: Handles authorization URL generation and token exchange
- **DropboxApiClient.java**: Makes authenticated API calls and formats responses
- **DropboxBusinessApp.java**: Interactive CLI for testing OAuth flow and APIs

---

## 🚀 Setup & Installation

### Prerequisites
- Java 8 or higher
- Dropbox Business/Team account
- Dropbox OAuth app credentials

### Step 1: Create Dropbox OAuth App

1. Go to https://www.dropbox.com/developers/apps
2. Click "Create app" → Choose "Scoped access" → "Full Dropbox"
3. In **Permissions** tab, enable:
   - `team_info.read`
   - `members.read`
   - `sessions.list`
4. In **Settings** tab:
   - Copy App key (Client ID)
   - Copy App secret (Client Secret)
   - Add redirect URI: `http://localhost:8080/callback`

### Step 2: Configure Application

Edit `src/main/java/com/cloudeagle/dropbox/DropboxConfig.java`:

```java
public static final String CLIENT_ID = "your_client_id_here";
public static final String CLIENT_SECRET = "your_client_secret_here";
```

### Step 3: Compile

```bash
cd dropbox-business-api
mkdir -p bin
javac -d bin -sourcepath src/main/java src/main/java/com/cloudeagle/dropbox/*.java
```

---

## ▶️ Usage

### Run with OAuth Flow

```bash
java -cp bin com.cloudeagle.dropbox.DropboxBusinessApp
```

Follow the prompts to:
1. Visit authorization URL in browser
2. Authorize the app
3. Copy authorization code from redirect URL
4. Select which API to test (or test all)

### Run with Existing Token

```bash
java -cp bin com.cloudeagle.dropbox.DropboxBusinessApp "your_access_token"
```

---

## 💡 Key Implementation Insights

### Technical Challenges & Solutions

1. **OAuth2 Without Libraries**
   - Implemented HTTP connections manually using `HttpURLConnection`
   - Built custom JSON parser using string manipulation
   - Handled Basic Auth header encoding for token exchange

2. **API Body Format Variations**
   - `team/get_info` requires `null` as body
   - `team/members/list_v2` requires JSON with parameters
   - Built flexible `makeApiCall()` method to handle both cases

3. **JSON Parsing Edge Case**
   - Dropbox returns JSON with spaces after colons: `"key": "value"`
   - Required flexible string parsing to handle both formats

### Product Insights

1. **API Limitations**: Detailed plan type (e.g., "Business Standard") is not exposed via API - only license counts are available
2. **Documentation Gaps**: Some requirements needed testing to determine exact request format
3. **Security by Design**: Sensitive billing information intentionally hidden from API access

---

## 📚 Technical Stack

- **Language**: Java 8
- **HTTP Client**: `java.net.HttpURLConnection`
- **JSON Handling**: Custom string parsing (no external libraries)
- **Authentication**: OAuth 2.0 Authorization Code Flow
- **Architecture**: Modular design with separation of concerns

---

## 🎓 Learnings

- Deep understanding of OAuth2 flow and token management
- Experience with REST API integration without frameworks
- Importance of flexible error handling and debugging
- API design patterns and their real-world inconsistencies
- Product management perspective on API availability and limitations

---

## 📄 License

Educational/Assessment purposes only.
