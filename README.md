# GitHub Non-Follower Tracker

This project allows you to find **users you follow on GitHub who do not follow you back**.  
It is a **Spring Boot WebFlux (reactive) application**, built fully reactive with `WebClient` and non-blocking data streams.

---

## 🚀 Features

- Compare users you follow with those who follow you back.
- List users who **do not follow you back**.
- Fully reactive (WebFlux) for performant API calls.
- Swagger/OpenAPI support for interactive endpoint testing.
- GitHub Personal Access Token (PAT) support to avoid rate limits.

---

## 📌 Getting Started

1. **Clone the project**:

```bash
git clone https://github.com/username/github-nonfollower-tracker.git
cd github-nonfollower-tracker
```
2. **Run the application **
```bash
./gradlew bootRun
```
3. Access Swagger UI to test endpoints:
http://localhost:8182/swagger-ui/index.html

### GitHub Token Setup
1. Log in to your GitHub account.
2. Go to Settings → Developer settings → Personal access tokens → Fine-grained tokens.
3. Click Generate new token.
4. Select minimal scopes: read:user or public_repo.
5. Copy the generated token.
6. Add it in API requests as the header:
```bash
Authorization: Bearer YOUR_PERSONAL_ACCESS_TOKEN

```

### API Usage

```bash
GET /api/nonfollowers/{username}
```
- Path parameter: username → GitHub username to check.
- Header: Authorization → GitHub Personal Access Token (optional but recommended).
```bash
{
  "username": "mukk38",
  "count": 3,
  "nonFollowers": ["userA", "userB", "userC"]
}

```

### ⚡ Reactive Architecture

- Built with Spring WebFlux and Project Reactor.
- Uses WebClient for GitHub API calls.
- Non-blocking, reactive data flow — no .block() calls.
- Handles large follower lists and multiple pages efficiently.

###  Development Notes
- Server port and GitHub API base URL can be configured in application.properties.
- In Swagger UI, use the Authorize button to add your token.