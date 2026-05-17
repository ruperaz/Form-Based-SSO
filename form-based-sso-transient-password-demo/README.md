# Form-Based SSO Demo with Transient Password Replay using Spring Boot and Frontend

## What this project demonstrates
This demo shows how a backend can use the user's password only during the initial login request to also login to a legacy web application that only supports username/password form login. The gateway captures only the legacy app session cookie and discards the password.

## ⚠️ Strong warning
- This is **not real SSO**.
- This is **password replay**.
- This demo is for **local educational purposes only**.
- Use real SSO such as **OIDC, SAML, Kerberos, or header-based reverse proxy authentication** whenever possible.

## Main security model
- User enters password once.
- `our-auth-api` validates it against simulated AD.
- `our-auth-api` immediately sends the same username/password to gateway over server-to-server call.
- Gateway logs into legacy app.
- Gateway stores only legacy `JSESSIONID`.
- Raw password is never stored.
- Raw password is never logged.
- Raw password is never put in cookie/JWT/session/localStorage.
- If legacy session expires, the user must login again.

## Architecture diagram
```text
Browser
  ↓ username/password
Frontend :3000
  ↓
Auth API :8080
  ↓ validates with simulated AD
  ↓ transient password handoff
SSO Gateway :8082
  ↓ form POST username/password
Legacy App :8081
  ↓ returns JSESSIONID
Gateway stores only JSESSIONID
  ↓
Frontend home
  ↓ Open Other Site
Auth API creates short-lived open ticket
  ↓
Gateway opens prepared legacy session
  ↓
Browser sees dashboard through Gateway proxy
```

## Projects
- **our-frontapp**: Main UI with `/login` and protected `/home`.
- **our-auth-api**: Main auth backend. Simulates AD auth and triggers gateway prelogin.
- **other-site-legacy**: Simulated external legacy app with normal form login.
- **form-sso-gateway**: Password replay gateway that stores only legacy cookie and proxies requests.

## How to run
### Manual (4 terminals)
Terminal 1:
```bash
cd our-auth-api
mvn spring-boot:run
```
Terminal 2:
```bash
cd other-site-legacy
mvn spring-boot:run
```
Terminal 3:
```bash
cd form-sso-gateway
mvn spring-boot:run
```
Terminal 4:
```bash
cd our-frontapp
npm install
npm run dev
```

### Optional root scripts
```bash
npm install
npm run dev
```

## Test users
- Main app simulated AD user: `alice / alice123`
- Legacy app user: `alice / alice123`

They are intentionally the same to simulate all systems using the same AD credentials.

## Test flow
1. Open `http://localhost:3000/login`
2. Login with `alice / alice123`
3. Auth API validates credentials and gateway prelogs legacy.
4. You should land on `http://localhost:3000/home`
5. Click **Open Other Site**
6. Redirect through `http://localhost:8080/api/sso/open/other-site`
7. Redirect through `http://localhost:8082/sso/open...`
8. Land on `http://localhost:8082/proxy/other-site/dashboard`
9. See **Other Site Dashboard** and **Logged in as alice**

## Direct legacy test
Open `http://localhost:8081/dashboard` directly. It should redirect to `http://localhost:8081/login`.

## Main request flow
- User logs into frontend.
- Frontend sends username/password to auth API.
- Auth API validates with simulated AD.
- Auth API immediately calls gateway prelogin with same credentials.
- Gateway submits legacy login form.
- Legacy app returns JSESSIONID.
- Gateway stores only JSESSIONID.
- Auth API creates app token cookie.
- User opens home.
- User clicks Open Other Site.
- Auth API creates short-lived open ticket.
- Gateway verifies ticket.
- Gateway finds stored JSESSIONID.
- Gateway proxies user to legacy dashboard.

## Limitations
- Not real SSO
- Password replay only
- Password exists transiently during login request
- No MFA/CAPTCHA
- Breaks if legacy login form changes
- Simplified proxy/cookie/header/html rewrite logic
- Not production-ready
- No DB or distributed store
- No encrypted persistent store
- No full audit trail
- CSRF disabled in legacy app (demo only)
- If legacy session expires, user must login again
- Not suitable for third-party apps without permission

## Production recommendations
- Prefer OIDC/SAML/Keycloak where possible
- Prefer Kerberos/IWA in AD environments
- Prefer trusted-header reverse proxy auth if supported
- Use HTTPS everywhere
- Protect service-to-service traffic (mTLS/signed service tokens)
- Add audit logs, monitoring, authorization, and alerting
- Add session expiration and cleanup policies
- Never log/store credentials
- Never put credentials in JWT/cookie/localStorage
- Treat captured legacy JSESSIONID as sensitive
- Avoid browser automation unless absolutely necessary
