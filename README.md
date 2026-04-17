# SolvIt — Real-Time Life Problem Solver

> Post any real-life problem (burst pipe, car breakdown, power cut, legal issue) — get **AI-generated actionable steps instantly**, matched with a **verified local solver**, pay securely via **Razorpay escrow**, and funds release only after resolution.

## Architecture

```
Client → API Gateway (8090)
           ├── /api/auth/**          → Auth Service       (8081) → Keycloak + JWT + RBAC
           ├── /api/users/**         → User Service       (8082) → Profiles, solver skills, ratings
           ├── /api/problems/**      → Problem Service    (8083) → Post, match, AI steps, Redis queue
           ├── /api/payments/**      → Payment Service    (8084) → Razorpay escrow flow
           └── /api/notifications/** → Notification Svc  (8085) → SMS + Email + Push (FCM)
```

## Services

| Service | Port | Responsibility |
|---------|------|----------------|
| API Gateway | 8090 | Single entry point, JWT validation, routing |
| Auth Service | 8081 | Keycloak OAuth2, roles: USER / SOLVER / ADMIN |
| User Service | 8082 | User & solver profiles, skills, city, ratings |
| Problem Service | 8083 | Problem posting, AI steps, solver matching via Redis |
| Payment Service | 8084 | Razorpay payment + escrow — released on resolution |
| Notification Service | 8085 | SMS (MSG91), Email (SMTP), Push (FCM), retry logic |

## Complete User Journey

```
1. User posts → "Water pipe burst, Hyderabad, CRITICAL"
2. Problem Service saves problem → generates AI actionable steps instantly
3. Notification Service → Push to user: "1. Turn off main valve. 2. Keep area clear..."
4. Redis queue → matches available plumbers in Hyderabad
5. Solvers notified via Push → place bids with quoted price
6. User accepts bid → initiates Razorpay payment (escrow held)
7. Solver resolves problem → User confirms
8. Escrow released → Solver receives payment
9. Both parties notified via SMS
```

## Problem Categories
`PLUMBING` `ELECTRICAL` `CARPENTRY` `LEGAL` `MEDICAL_ADVICE`
`VEHICLE_BREAKDOWN` `PEST_CONTROL` `APPLIANCE_REPAIR` `NETWORK_INTERNET`

## Quick Start

### Boot everything in one command
```bash
git clone https://github.com/althafshaik13/solvit-platform
cd solvit-platform
docker-compose up -d
```

Services will be available at:
- API Gateway: http://localhost:8090
- Keycloak Admin: http://localhost:8080 (admin/admin)

### Keycloak Setup (one-time)
1. Create realm: `solvit`
2. Create client: `solvit-client`
3. Create roles: `USER`, `SOLVER`, `ADMIN`

### Environment Variables (optional — defaults to mock mode)
```bash
export RAZORPAY_KEY_ID=rzp_test_xxxx
export RAZORPAY_KEY_SECRET=xxxx
export RAZORPAY_MODE=live
export MSG91_AUTH_KEY=xxxx
export FCM_SERVER_KEY=xxxx
docker-compose up -d
```

## Sample API Calls

### Post a problem
```bash
curl -X POST http://localhost:8090/api/problems \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <jwt_token>" \
  -d '{
    "userId": "user-001",
    "title": "Water pipe burst in kitchen",
    "category": "PLUMBING",
    "urgency": "CRITICAL",
    "city": "Hyderabad",
    "state": "Telangana"
  }'
```
**Response includes** `aiActionableSteps` immediately — no waiting.

### Initiate payment (escrow)
```bash
curl -X POST http://localhost:8090/api/payments/initiate \
  -H "Content-Type: application/json" \
  -d '{
    "problemId": "prob-001",
    "userId": "user-001",
    "solverId": "solver-001",
    "amount": 499.00
  }'
```

### Release escrow after resolution
```bash
curl -X POST http://localhost:8090/api/payments/{paymentId}/release-escrow
```

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Language | Java 17 |
| Framework | Spring Boot 3.2 |
| Security | Spring Security, OAuth2, Keycloak, JWT |
| Database | PostgreSQL (per-service) |
| Cache | Redis (problem queue + solver matching) |
| Payments | Razorpay (test mode — free) |
| Notifications | MSG91 SMS, Firebase FCM Push, SMTP Email |
| Infrastructure | Docker Compose, Kubernetes |
| Build | Maven (multi-module) |

## Kubernetes Deployment
```bash
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/secrets.yaml
kubectl apply -f k8s/
kubectl get pods -n solvit
```

## What Makes This Unique
- Real-world problem domain — nobody else has built this
- AI-generated actionable steps (rule-based, upgradeable to GPT/Gemini)
- Payment escrow — funds held until problem resolved, not just simple pay-and-done
- Inter-service communication with async notification dispatch
- 6 Spring Boot microservices in one Maven multi-module repo
