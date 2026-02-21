# Enterprise Login/Signup + RBAC Guide (Spring Boot)

## Is this enterprise-ready right now?
Not fully yet. The codebase now has a **solid enterprise baseline**, but production hardening is still required.

## What is now improved
- Signup no longer allows client-side role selection (prevents privilege escalation).
- Refresh tokens are persisted as **SHA-256 hashes** instead of plaintext values.
- Added refresh-token rotation and explicit logout token revocation.
- RBAC model includes users, roles, permissions, and seeded defaults.

## Step 1: Stable dependencies
- Use Spring Boot 3.x + Web, Security, Validation, JPA.
- Add JJWT dependencies for signed access tokens.

## Step 2: Data model
- `User` → many-to-many `Role`.
- `Role` → many-to-many `Permission`.
- `RefreshToken` → many-to-one `User`.
- Store refresh token **hash** only.

## Step 3: Seed RBAC baseline
- Startup seeder creates permissions and maps roles.
- Keep this deterministic for all environments.

## Step 4: Implement authentication flows
- `POST /api/auth/signup`: register as `ROLE_USER`.
- `POST /api/auth/login`: validate credentials, issue access + refresh tokens.
- `POST /api/auth/refresh`: rotate refresh token.
- `POST /api/auth/logout`: revoke refresh token.

## Step 5: Secure API with JWT filter
- Parse `Authorization: Bearer <token>`.
- Resolve role + permission authorities from claims.
- Store auth in `SecurityContext`.

## Step 6: Enforce authorization (RBAC)
- Route-level policy in `SecurityConfig`.
- Method-level policy with `@PreAuthorize`.

## Step 7: Centralized error handling
- Return consistent JSON error payloads.

## Step 8: Production hardening checklist
- Move JWT secret to environment variable / secrets manager.
- Add account lockout + failed login counters.
- Add email verification + password reset flows.
- Add device/session management and suspicious login detection.
- Add migration tooling (Flyway/Liquibase) and remove `ddl-auto=update` in prod.
- Add integration tests + contract tests for all auth and authorization paths.
- Add observability (audit logs, metrics, alerting) and rate limiting.
