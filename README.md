# Farmer Registration & Authentication API

Refactored from the uploaded `loginRegistration` Spring Boot project. Java 17, Spring Boot 3.5.13, Spring Security, JPA, MySQL, JWT and BCrypt.

## Features
- Farmer identity replaces the generic User table (`farmers`).
- One selected verification channel per registration: `EMAIL` or `MOBILE`. The selected email/mobile must be supplied and verified before login.
- OTP is generated with `SecureRandom`, stored as a BCrypt hash, expires in 5 minutes and is limited to 5 attempts.
- Farmer address is a separate one-to-one table: addressLine, village, district, subDistrict, state, pincode and optional `patta`.
- 15-minute access JWT; 30-day opaque refresh token stored only as SHA-256 hash. Refresh rotates/revokes the previous token. Logout revokes refresh token.
- Passwords and OTPs are never stored in plain text.

## Important SMS note
Email OTP is wired through Spring Mail. Mobile OTP is routed through `SmsOtpSender`; the included development implementation logs OTP to the application log and is **not production-safe**. Replace it with a real SMS gateway adapter (e.g. MSG91/Twilio) before enabling mobile verification in production. Set `OTP_SMS_MODE=development` only for local testing.

## Configuration (Windows PowerShell)
Set environment variables before running. Never commit credentials or JWT secrets:
```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/plantdiseaseditection?createDatabaseIfNotExist=true"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_mysql_password"
$env:MAIL_USERNAME="your_gmail_address"
$env:MAIL_PASSWORD="your_google_app_password"
$env:JWT_SECRET="replace_with_random_secret_at_least_32_bytes_long_123456"
$env:OTP_SMS_MODE="development"
.\mvnw.cmd spring-boot:run
```

## API / Postman
Base URL: `http://localhost:8081`

### 1. Register using email OTP
`POST /auth/register` (JSON)
```json
{
  "fullName":"Gopal Farmer",
  "email":"farmer@example.com",
  "mobileNumber":"9876543210",
  "password":"StrongPass123",
  "verificationMethod":"EMAIL",
  "addressLine":"At post example",
  "village":"Example",
  "district":"Nanded",
  "subDistrict":"Nanded",
  "state":"Maharashtra",
  "pincode":"431601",
  "patta":null
}
```
Only the chosen contact channel is mandatory; the other contact is optional. `patta` is optional.

### 2. Verify
`POST /auth/verify-otp`
```json
{"identifier":"farmer@example.com","otp":"123456"}
```
For mobile registration, use the registered 10-digit number as identifier.

### 3. Login
`POST /auth/login`
```json
{"identifier":"farmer@example.com","password":"StrongPass123"}
```
Response contains `accessToken`, `refreshToken`, `tokenType`, `expiresIn`.

### 4. Call secured endpoint
`GET /farmers/me` with `Authorization: Bearer <accessToken>`.

### 5. Refresh (rotates token)
`POST /auth/refresh`
```json
{"refreshToken":"<refreshToken from login>"}
```
Use the new access and refresh tokens. The old refresh token is revoked and cannot be reused.

### 6. Logout
`POST /auth/logout`
```json
{"refreshToken":"<current refresh token>"}
```

### 7. Resend OTP
`POST /auth/resend-otp?identifier=farmer@example.com`

## Database tables
- `farmers`: farmer identity, selected verified channel, password hash and OTP state.
- `farmer_addresses`: separate address record; `patta` nullable.
- `refresh_tokens`: hashed, expiring and revocable refresh token records.

Hibernate `ddl-auto=update` creates/updates tables for a fresh database. For an existing production database, take a backup and write a reviewed migration before deploying. The old `users` data is not automatically migrated into `farmers`.

## Tests
Run `mvnw.cmd test`. Included unit tests cover invalid verification method, missing selected channel, email registration and mobile registration dispatch. Add integration tests with a disposable MySQL/Testcontainers environment before production deployment.

## Security / deployment checklist
- Rotate the Gmail app password that was present in the uploaded `application.properties`; it should be considered exposed. It has been removed from this project.
- Supply a fresh JWT secret via environment variable (minimum 32 bytes).
- Replace development SMS sender; configure provider credentials outside source control.
- Add rate limiting for register, resend OTP, login and refresh; add monitoring and HTTPS.
- Configure CORS for the exact frontend origin rather than `*`.
- Existing schema migration and real SMS delivery are not included in this ready-to-run development baseline.

## Test cases included / recommended
| Test | Expected result |
|---|---|
| Register with EMAIL and valid email | Farmer row and address row saved; email OTP sent |
| Register with MOBILE and valid mobile | Farmer row and address row saved; SMS adapter invoked |
| Selected EMAIL but email missing | HTTP 400 |
| Selected MOBILE but mobile missing | HTTP 400 |
| Invalid verification method | HTTP 400 |
| Duplicate email or mobile | HTTP 400 |
| Wrong OTP / expired OTP | Verification rejected |
| More than five wrong OTP attempts | Further verification blocked until resend |
| Login before OTP verification | Rejected |
| Login with wrong password | Rejected |
| Login after verification | Access + refresh tokens returned |
| Expired/invalid refresh token | Rejected |
| Refresh token reuse after rotation | Rejected |
| Logout then refresh | Rejected |
| Secured `/farmers/me` without/with invalid access token | HTTP 401 |
| Secured `/farmers/me` with valid access token | Farmer profile returned |

The four automated unit tests in `FarmerServiceTest` cover channel validation and OTP dispatch. Maven execution could not be completed in this environment because the Maven wrapper distribution could not be downloaded; run `mvnw.cmd test` on your Windows machine after network access is available.


## Admin login (added)

Admin and farmer use the same `farmers` table and the same JWT/refresh-token mechanism, but have separate login endpoints and separate authorization roles. Public farmer registration always creates `role=FARMER`; a client cannot submit or select the ADMIN role.

### Create the first Super Admin

Set these environment variables before starting the application (do not commit real credentials):

Windows CMD:
```bat
set ADMIN_EMAIL=admin@example.com
set ADMIN_PASSWORD=Use-A-Long-Unique-Password
set ADMIN_FULL_NAME=Super Admin
mvnw.cmd spring-boot:run
```

The app creates a verified `ADMIN` account only when the configured email does not already exist. It does not reset the password on subsequent restarts. If the email already belongs to a non-admin account, startup fails rather than silently promoting that account.

### Admin API

`POST /auth/admin/login` with the same JSON body as farmer login:
```json
{ "identifier": "admin@example.com", "password": "Use-A-Long-Unique-Password" }
```

Use the returned access token as `Authorization: Bearer <accessToken>`.

- `GET /admin/dashboard` — total and verified farmer counts
- `GET /admin/farmers` — list farmer accounts (does not expose password or OTP data)
- `DELETE /admin/farmers/{id}` — delete a farmer account only

`/admin/**` requires `ROLE_ADMIN`; `/farmers/**` requires `ROLE_FARMER`. Farmer login (`POST /auth/login`) rejects ADMIN accounts, and admin login rejects FARMER accounts. Refresh and logout continue to use `/auth/refresh` and `/auth/logout` for both roles.

### Tests

Run `mvnw.cmd clean test`. Added role-separation tests verify that an admin cannot log in through the farmer endpoint and a farmer cannot log in through the admin endpoint.
