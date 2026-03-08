# 🏨 Vision Stays – OCI Hotel Booking Application

> A cloud-native, microservices-based hotel booking application built for **Oracle Cloud Infrastructure (OCI)**.  
> Customers can sign up, browse hotels, check room availability, make reservations and view bookings.  
> Third-party aggregators (e.g., Expedia, Booking.com) can access hotel inventory via serverless OCI Functions.

---

## 📑 Table of Contents

- [Project Overview](#-project-overview)
- [Real-World Scenario](#-real-world-scenario)
- [Technology Stack](#-technology-stack)
- [Reference Architecture](#-reference-architecture)
- [Project Structure](#-project-structure)
- [Microservices](#-microservices)
- [Serverless Functions](#-serverless-functions)
- [Sequence Diagrams](#-sequence-diagrams)
- [Local Development Setup](#-local-development-setup)
  - [Prerequisites](#prerequisites)
  - [Option A – Docker Compose (Recommended)](#option-a--docker-compose-recommended)
  - [Option B – Run Services Individually](#option-b--run-services-individually)
- [Cloud (OCI) Deployment](#-cloud-oci-deployment)
- [API Reference](#-api-reference)
- [Database](#-database)
- [Kubernetes Manifests](#-kubernetes-manifests)
- [CI/CD Pipelines](#-cicd-pipelines)
- [Observability](#-observability)
- [Troubleshooting](#-troubleshooting)
- [Workshop Guide](#-workshop-guide)
- [License](#-license)

---

## 🔎 Project Overview

**Vision Stays** is a fictitious hotel chain that wants to migrate its static website from an on-premises colocation facility to Oracle Cloud Infrastructure. The migration happens in phases:

| Phase | Goal |
|-------|------|
| **Phase 1** | Migrate the static website to OCI; make it highly available (Load Balancer) |
| **Phase 2** | Adopt microservices architecture to add sign-up, authentication & reservation capabilities |
| **Phase 3** | Secure the application (WAF, OCI Vault / Key Management) |
| **Phase 4** | Automate build, test & deployment with CI/CD pipelines (OCI DevOps) |
| **Phase 5** | Add observability – monitoring, alerting, logging & streaming |

---

## 🌍 Real-World Scenario

The hotel chain currently has a rudimentary static website. The future state adds:

- **Customer sign-up / sign-in** with JWT-based authentication
- **Hotel browsing** – view hotels, room types, availability & pricing
- **Reservation management** – make bookings & view upcoming reservations
- **Third-party API** – expose inventory to aggregators via serverless functions behind an API Gateway

---

## 🛠 Technology Stack

### Backend

| Layer | Technology |
|-------|-----------|
| Language | Java 11 |
| Framework | Spring Boot 2.5.6, Spring Data JPA, Spring Security |
| Authentication | JWT (jjwt 0.9.1) |
| ORM | Hibernate |
| Build Tool | Apache Maven |
| Cloud DB (production) | Oracle Autonomous JSON Database + Oracle SODA |
| Local DB | H2 (file-based, Oracle compatibility mode) |
| OCI SDK | OCI Java SDK 2.11.0 (Vault, Secrets, Identity, Streaming, Notifications) |

### Frontend

| Layer | Technology |
|-------|-----------|
| Language | JavaScript (ES6+) |
| Framework | React 17 |
| HTTP Client | Axios |
| UI Library | React-Bootstrap 2, Bootstrap 5 |
| Form Handling | Formik + Yup |
| Routing | React Router DOM 6 |
| Build Toolchain | react-scripts 4, Node 16 |

### Serverless Functions

| Layer | Technology |
|-------|-----------|
| Runtime | Java 11 (Fn Project FDK) |
| Functions | `get-hotel-details-func`, `create-booking-func` |

### Infrastructure & DevOps

| Concern | Technology |
|---------|-----------|
| Containerisation | Docker (multi-stage builds) |
| Orchestration | Docker Compose (local), OKE – Oracle Container Engine for Kubernetes (cloud) |
| Reverse Proxy | Nginx |
| Ingress | Kubernetes Ingress (nginx controller) |
| CI/CD | OCI DevOps – Build Pipelines & Deployment Pipelines |
| IaC | OCI Resource Manager (Terraform) |
| API Management | OCI API Gateway |
| Security | OCI WAF (rate limiting), OCI Vault (secrets management) |
| Observability | OCI Monitoring, Logging, Notifications, Streaming |

---

## 🏗 Reference Architecture

The final reference architecture for the application and some key components are described below.

![Reference Architecture](./images/architecture.jpg)

**Key components:**

1. **OCI Load Balancer** – distributes traffic to front-end instances for high availability.
2. **OKE (Kubernetes)** – runs the three backend microservices as containerised workloads (3 replicas each).
3. **Oracle Autonomous JSON DB** – one database per microservice for loose coupling; accessed via SODA document APIs in production.
4. **OCI Functions** – serverless endpoints for third-party aggregator integration.
5. **OCI API Gateway** – governed API layer in front of microservices and functions.
6. **OCI WAF** – rate limiting to protect public endpoints.
7. **OCI Vault** – stores database credentials and registry secrets securely.
8. **OCI DevOps** – end-to-end CI/CD for build, test and deployment to OKE, Functions and Instance Groups.
9. **OCI Observability** – Monitoring, Logging, Streaming, and Notifications for operational insight.

---

## 📁 Project Structure

```
oci-hotel-booking-app/
│
├── customer-service/          # Customer microservice (sign-up, sign-in, JWT auth)
│   ├── src/main/java/com/vs/customer/
│   │   ├── config/            # Security & DB configuration
│   │   ├── controller/        # REST controllers (CustomerController, SecurityAdapter)
│   │   ├── dto/               # Data Transfer Objects
│   │   ├── exception/         # Custom exceptions
│   │   ├── model/             # JPA entities (Customer)
│   │   ├── oci/               # OCI Vault / helper beans
│   │   ├── repository/        # JPA repository + SODA repository
│   │   └── service/           # Business logic + JwtUserDetailsService
│   ├── src/main/resources/
│   │   └── application.yml    # local & dev profiles
│   ├── Dockerfile             # Production (OCI) image
│   ├── Dockerfile.local       # Local development image (H2)
│   ├── manifest/              # OKE deployment YAML, DevOps build spec
│   └── pom.xml
│
├── hotel-service/             # Hotel microservice (hotels, rooms, room-types)
│   ├── src/main/java/com/vs/hotel/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── model/
│   │   ├── oci/
│   │   ├── repository/
│   │   └── service/
│   ├── src/main/resources/
│   │   ├── application.yml
│   │   └── data.sql           # Seed data (countries, cities, hotels, rooms, room types)
│   ├── Dockerfile / Dockerfile.local
│   ├── manifest/
│   └── pom.xml
│
├── booking-service/           # Booking microservice (create & list bookings)
│   ├── src/main/java/com/vs/booking/
│   │   ├── config/
│   │   ├── controller/
│   │   ├── dto/
│   │   ├── model/
│   │   ├── oci/
│   │   ├── repository/
│   │   └── service/
│   ├── src/main/resources/
│   │   └── application.yml
│   ├── Dockerfile / Dockerfile.local
│   ├── manifest/
│   └── pom.xml
│
├── vs-web/                    # React frontend
│   ├── src/
│   │   ├── App.js             # Main application with React Router
│   │   ├── home.js            # Landing page
│   │   ├── hotel.js           # Hotel listing & details
│   │   ├── makebooking.js     # Create a booking
│   │   ├── mybookings.js      # View bookings
│   │   ├── signin.js          # Sign-in page
│   │   ├── signup.js          # Sign-up page
│   │   ├── signout.js         # Sign-out handler
│   │   ├── myprofile.js       # Profile page
│   │   └── contact.js         # Contact page
│   ├── public/
│   ├── nginx.conf             # Nginx config for Docker (reverse proxy to backends)
│   ├── Dockerfile             # Multi-stage build (Node → Nginx)
│   └── package.json
│
├── create-booking-func/       # OCI Function – create booking (for aggregators)
│   ├── src/main/java/com/vs/agent/fn/CreateBookingFunction.java
│   ├── func.yaml
│   └── pom.xml
│
├── get-hotel-details-func/    # OCI Function – get hotel details (for aggregators)
│   ├── src/main/java/com/vs/agent/fn/GetHotelDetailsFunction.java
│   ├── func.yaml
│   └── pom.xml
│
├── kubernetes/                # Cluster-level K8s resources
│   ├── ingress-nginx-controller-deployment.yaml
│   └── vision-stays-app-lb.yaml   # Ingress rules
│
├── others/
│   ├── dbscripts/             # DDL scripts, seed data spreadsheets, stored procedures
│   ├── practicetasks/
│   ├── sshkeypair/
│   └── terraformsript/        # OCI Resource Manager / Terraform scripts
│
├── images/
│   └── architecture.jpg       # Reference architecture diagram
│
├── data/                      # Shared H2 database file (local development)
├── docker-compose.yml         # One-command local startup
├── nginx-local.conf           # Nginx config for running outside Docker
└── README.md                  # ← You are here
```

---

## ⚙ Microservices

### 1. Customer Service (`customer-service`)

| Property | Value |
|----------|-------|
| Port | `8081` (local) / `8080` (cloud) |
| Context Path | `/vs-customers/api` |
| Responsibilities | Customer registration (sign-up), authentication (sign-in), JWT token generation & validation, customer profile management |

**Key endpoints:**

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/vs-customers/api/signup` | Register a new customer |
| `POST` | `/vs-customers/api/signin` | Authenticate & receive JWT |
| `GET`  | `/vs-customers/api/customers` | List / search customers |

### 2. Hotel Service (`hotel-service`)

| Property | Value |
|----------|-------|
| Port | `8082` (local) / `8080` (cloud) |
| Context Path | `/vs-hotels/api` |
| Responsibilities | Hotel inventory – countries, cities, hotels, rooms, room types & pricing |

**Key endpoints:**

| Method | Path | Description |
|--------|------|-------------|
| `GET` | `/vs-hotels/api/hotels` | List all hotels |
| `GET` | `/vs-hotels/api/hotels/{id}` | Hotel details |
| `GET` | `/vs-hotels/api/roomtypes` | List room types |
| `GET` | `/vs-hotels/api/rooms` | List rooms |
| `GET` | `/vs-hotels/api/countries` | List countries |
| `GET` | `/vs-hotels/api/cities` | List cities |

### 3. Booking Service (`booking-service`)

| Property | Value |
|----------|-------|
| Port | `8083` (local) / `8080` (cloud) |
| Context Path | `/vs-bookings/api` |
| Responsibilities | Create bookings, list bookings by customer |

**Key endpoints:**

| Method | Path | Description |
|--------|------|-------------|
| `POST` | `/vs-bookings/api/bookings` | Create a new booking |
| `GET`  | `/vs-bookings/api/bookings` | List bookings (filtered by customer) |

---

## ☁ Serverless Functions

| Function | Class | Purpose |
|----------|-------|---------|
| `vs-get-hotel-details-func` | `GetHotelDetailsFunction::handleRequest` | Allows third-party aggregators to query hotel details via API Gateway |
| `vs-create-booking-func` | `CreateBookingFunction::handleRequest` | Allows third-party aggregators to create bookings via API Gateway |

Both functions use **Java 11** with the **Fn Project FDK** runtime and are deployed to **OCI Functions**.

---

## 📊 Sequence Diagrams

### Customer Sign-Up Flow

```
┌────────┐       ┌──────────┐       ┌──────────────────┐       ┌────┐
│ Browser │       │  Nginx   │       │ Customer Service │       │ DB │
└───┬────┘       └────┬─────┘       └────────┬─────────┘       └─┬──┘
    │  POST /vs-customers/api/signup          │                   │
    │────────────────►│                       │                   │
    │                 │  proxy_pass :8081     │                   │
    │                 │──────────────────────►│                   │
    │                 │                       │  INSERT customer  │
    │                 │                       │──────────────────►│
    │                 │                       │   OK              │
    │                 │                       │◄──────────────────│
    │                 │   201 Created         │                   │
    │                 │◄─────────────────────│                   │
    │  201 Created    │                       │                   │
    │◄────────────────│                       │                   │
```

### Customer Sign-In & JWT Authentication Flow

```
┌────────┐       ┌──────────┐       ┌──────────────────┐       ┌────┐
│ Browser │       │  Nginx   │       │ Customer Service │       │ DB │
└───┬────┘       └────┬─────┘       └────────┬─────────┘       └─┬──┘
    │  POST /vs-customers/api/signin          │                   │
    │────────────────►│                       │                   │
    │                 │──────────────────────►│                   │
    │                 │                       │  SELECT customer  │
    │                 │                       │──────────────────►│
    │                 │                       │  credentials      │
    │                 │                       │◄──────────────────│
    │                 │                       │                   │
    │                 │                       │  Validate password│
    │                 │                       │  Generate JWT     │
    │                 │   200 OK + JWT token  │                   │
    │                 │◄─────────────────────│                   │
    │  JWT token      │                       │                   │
    │◄────────────────│                       │                   │
```

### Hotel Browsing Flow

```
┌────────┐       ┌──────────┐       ┌───────────────┐       ┌────┐
│ Browser │       │  Nginx   │       │ Hotel Service │       │ DB │
└───┬────┘       └────┬─────┘       └───────┬───────┘       └─┬──┘
    │  GET /vs-hotels/api/hotels             │                 │
    │────────────────►│                      │                 │
    │                 │─────────────────────►│                 │
    │                 │                      │  SELECT hotels  │
    │                 │                      │────────────────►│
    │                 │                      │  hotel list     │
    │                 │                      │◄────────────────│
    │                 │   200 OK + JSON      │                 │
    │                 │◄────────────────────│                 │
    │  Hotel list     │                      │                 │
    │◄────────────────│                      │                 │
```

### Make Booking Flow

```
┌────────┐       ┌──────────┐       ┌─────────────────┐       ┌────┐
│ Browser │       │  Nginx   │       │ Booking Service │       │ DB │
└───┬────┘       └────┬─────┘       └────────┬────────┘       └─┬──┘
    │  POST /vs-bookings/api/bookings         │                  │
    │  (Authorization: Bearer <JWT>)          │                  │
    │────────────────►│                       │                  │
    │                 │──────────────────────►│                  │
    │                 │                       │  INSERT booking  │
    │                 │                       │─────────────────►│
    │                 │                       │  OK              │
    │                 │                       │◄─────────────────│
    │                 │   201 Created         │                  │
    │                 │◄─────────────────────│                  │
    │  Booking confirmation                   │                  │
    │◄────────────────│                       │                  │
```

### Third-Party Aggregator Flow (OCI Functions)

```
┌─────────────┐     ┌───────────────┐     ┌──────────────┐     ┌──────────────────┐     ┌────┐
│  Aggregator │     │ OCI API       │     │ OCI Function │     │ Autonomous JSON  │     │    │
│  (Expedia)  │     │ Gateway       │     │              │     │ DB               │     │    │
└──────┬──────┘     └──────┬────────┘     └──────┬───────┘     └────────┬─────────┘     └────┘
       │  GET /hotels       │                     │                      │
       │───────────────────►│                     │                      │
       │                    │  Invoke function    │                      │
       │                    │────────────────────►│                      │
       │                    │                     │  Query hotel data    │
       │                    │                     │─────────────────────►│
       │                    │                     │  JSON response       │
       │                    │                     │◄─────────────────────│
       │                    │  200 OK + JSON      │                      │
       │                    │◄────────────────────│                      │
       │  Hotel details     │                     │                      │
       │◄───────────────────│                     │                      │
```

---

## 🚀 Local Development Setup

### Prerequisites

| Tool | Minimum Version | Purpose |
|------|-----------------|---------|
| **Java JDK** | 11 | Compile & run Spring Boot services |
| **Apache Maven** | 3.6+ | Build backend services |
| **Node.js** | 16.x | Build React frontend |
| **npm** | 8+ | Manage frontend dependencies |
| **Docker** | 20+ | Containerise all services |
| **Docker Compose** | 2.x | Orchestrate multi-container local environment |
| **Git** | 2.x | Clone repository |

### Option A – Docker Compose (Recommended)

This is the easiest way to run the entire application locally. All services use the **`local`** Spring profile with an embedded **H2 database** (Oracle compatibility mode) — no Oracle DB required.

```bash
# 1. Clone the repository
git clone <repo-url>
cd oci-hotel-booking-app

# 2. Build & start everything
docker compose up --build

# 3. Open the application
#    → http://localhost:3000
```

**What gets started:**

| Service | URL | Description |
|---------|-----|-------------|
| **vs-web** (React + Nginx) | [http://localhost:3000](http://localhost:3000) | Frontend – proxies API calls to backends |
| **customer-service** | [http://localhost:8081](http://localhost:8081/vs-customers/api/actuator/health) | Auth & customer management |
| **hotel-service** | [http://localhost:8082](http://localhost:8082/vs-hotels/api/actuator/health) | Hotel inventory |
| **booking-service** | [http://localhost:8083](http://localhost:8083/vs-bookings/api/actuator/health) | Reservations |

**Stopping:**

```bash
docker compose down
```

**Reset databases:**

```bash
docker compose down -v   # removes named volumes (H2 data files)
```

### Option B – Run Services Individually

Use this when you want to develop and debug a specific service.

#### Step 1 – Build all backend services

Open a terminal (**cmd.exe** on Windows):

```cmd
cd customer-service
mvnw.cmd clean package -DskipTests
cd ..\hotel-service
mvnw.cmd clean package -DskipTests
cd ..\booking-service
mvnw.cmd clean package -DskipTests
cd ..
```

#### Step 2 – Start each service (each in its own terminal)

**Terminal 1 – Customer Service (port 8081):**
```cmd
cd customer-service
java -Dspring.profiles.active=local -jar target\customer-service-0.0.1-SNAPSHOT.jar
```

**Terminal 2 – Hotel Service (port 8082):**
```cmd
cd hotel-service
java -Dspring.profiles.active=local -jar target\hotel-service-0.0.1-SNAPSHOT.jar
```

**Terminal 3 – Booking Service (port 8083):**
```cmd
cd booking-service
java -Dspring.profiles.active=local -jar target\booking-service-0.0.1-SNAPSHOT.jar
```

#### Step 3 – Start the React frontend

**Terminal 4:**
```cmd
cd vs-web
npm install --legacy-peer-deps
set REACT_APP_API_BASE_URL=http://localhost:8081
set REACT_APP_HOTEL_SERVICE_URL=http://localhost:8082
set REACT_APP_BOOKING_SERVICE_URL=http://localhost:8083
npm start
```

The React dev server opens at [http://localhost:3000](http://localhost:3000).

> **Note:** When running services individually (not via Docker Compose), the React app calls backends directly on their respective ports. Ensure CORS is configured or use the environment variables above.

#### H2 Console Access (Local Profile)

Each service exposes an H2 web console for inspecting data:

| Service | H2 Console URL | JDBC URL |
|---------|----------------|----------|
| customer-service | http://localhost:8081/vs-customers/api/h2-console | `jdbc:h2:file:./data/visiondb` |
| hotel-service | http://localhost:8082/vs-hotels/api/h2-console | `jdbc:h2:file:./data/visiondb` |
| booking-service | http://localhost:8083/vs-bookings/api/h2-console | `jdbc:h2:file:./data/visiondb` |

- **Username:** `sa`
- **Password:** *(empty)*

---

## ☁ Cloud (OCI) Deployment

### OCI Services Required

| Service | Purpose |
|---------|---------|
| **OCI Compute** | Host static website (Phase 1) |
| **OCI Load Balancer** | High availability for the web tier |
| **Oracle Container Engine for Kubernetes (OKE)** | Run microservice containers |
| **Oracle Autonomous JSON Database** | Per-service database |
| **OCI Container Registry (OCIR)** | Store Docker images |
| **OCI Functions** | Serverless endpoints for aggregators |
| **OCI API Gateway** | Managed API layer |
| **OCI Vault** | Secrets management (DB credentials, registry tokens) |
| **OCI WAF** | Rate limiting & web application firewall |
| **OCI DevOps** | CI/CD build & deployment pipelines |
| **OCI Resource Manager** | Terraform-based IaC |
| **OCI Monitoring / Logging / Notifications / Streaming** | Observability |

### High-Level Deployment Steps

1. **Provision infrastructure** using OCI Resource Manager (Terraform scripts in `others/terraformscript/`).

2. **Create an Autonomous JSON Database** for each service; download wallet files.

3. **Store secrets** in OCI Vault:
   - Database username OCID
   - Database password OCID
   - OCI Registry auth token

4. **Build Docker images** (production `Dockerfile`) and push to OCIR:
   ```bash
   docker build -t <region>.ocir.io/<tenancy>/customer-service:latest ./customer-service
   docker push <region>.ocir.io/<tenancy>/customer-service:latest
   # Repeat for hotel-service, booking-service, vs-web
   ```

5. **Update Kubernetes manifests** in each service's `manifest/` directory:
   - Replace `<image>` with the full OCIR image path.
   - Create the `vs-oke-secret` image pull secret in the cluster.

6. **Deploy to OKE:**
   ```bash
   kubectl apply -f customer-service/manifest/customer-service-deployment.yaml
   kubectl apply -f hotel-service/manifest/hotel-service-deployment.yaml
   kubectl apply -f booking-service/manifest/booking-service-deployment.yaml
   kubectl apply -f kubernetes/ingress-nginx-controller-deployment.yaml
   kubectl apply -f kubernetes/vision-stays-app-lb.yaml
   ```

7. **Deploy OCI Functions:**
   ```bash
   cd get-hotel-details-func
   fn deploy --app <app-name>
   cd ../create-booking-func
   fn deploy --app <app-name>
   ```

8. **Configure API Gateway** routes pointing to OKE services and Functions.

9. **Set up OCI DevOps** build pipelines using the `build-spec-*.yaml` files in each service's `manifest/` directory.

10. **Enable WAF** rate-limiting rules on the API Gateway.

11. **Configure Observability** – alarms, log groups, notification topics, and streaming.

### Spring Profiles

| Profile | Database | Use Case |
|---------|----------|----------|
| `local` | H2 (file-based, Oracle compat mode) | Local development |
| `dev` | Oracle Autonomous JSON DB (wallet-based connection) | Cloud / OCI deployment |

Set the active profile via environment variable:
```bash
SPRING_PROFILES_ACTIVE=local   # or dev
```

---

## 🗄 Database

### Local – H2 (Embedded)

- All three services use **H2** in **Oracle compatibility mode** (`MODE=Oracle`).
- Data persists in `./data/visiondb.mv.db` within each service directory.
- Schema is auto-created by Hibernate (`ddl-auto: update`).
- The **Hotel Service** seeds initial data via `src/main/resources/data.sql` on every startup (with `continue-on-error: true`).

### Seed Data (Hotel Service)

The `data.sql` file pre-populates:

| Table | Sample Data |
|-------|-------------|
| `COUNTRIES` | United States, United Kingdom, France, India, Japan |
| `CITIES` | New York, London, Paris, Mumbai, Tokyo |
| `ROOM_TYPES` | Standard ($100), Deluxe ($200), Suite ($350), Executive ($450) |
| `HOTELS` | Grand Plaza Hotel, The Royal London, Paris Luxury Inn, Mumbai Grand, Tokyo Imperial |
| `ROOMS` | Multiple rooms per hotel with varying room types |

### Cloud – Oracle Autonomous JSON DB

- Uses **Oracle SODA** (Simple Oracle Document Access) for JSON document storage.
- Connection via Oracle Wallet (`Wallet_vsdb`).
- Credentials retrieved from **OCI Vault** at runtime.
- DDL scripts available in `others/dbscripts/DDLSCRIPT.txt`.
- Seed data spreadsheet in `others/dbscripts/LOAD_DATA_SHEETS.xlsx`.
- Stored procedure for room availability in `others/dbscripts/proc_populate_availability.txt`.

---

## 🔀 Kubernetes Manifests

Each microservice includes a Kubernetes **Deployment** (3 replicas) and **ClusterIP Service**:

| Manifest | Resource |
|----------|----------|
| `customer-service/manifest/customer-service-deployment.yaml` | Deployment + Service (port 8081 → 8080) |
| `hotel-service/manifest/hotel-service-deployment.yaml` | Deployment + Service (port 8081 → 8080) |
| `booking-service/manifest/booking-service-deployment.yaml` | Deployment + Service (port 8081 → 8080) |
| `kubernetes/vision-stays-app-lb.yaml` | Ingress rules routing `/vs-hotels`, `/vs-customers`, `/vs-bookings` |
| `kubernetes/ingress-nginx-controller-deployment.yaml` | Nginx Ingress Controller |

---

## 🔄 CI/CD Pipelines

OCI DevOps build specifications are provided for each component:

| Component | Build Spec |
|-----------|-----------|
| Customer Service | `customer-service/manifest/build-spec-customer-service.yaml` |
| Hotel Service | `hotel-service/manifest/build-spec-hotel-service.yaml` |
| Booking Service | `booking-service/manifest/build-spec-booking-service.yaml` |
| Create Booking Function | `create-booking-func/manifest/build-spec-create-booking-func.yaml` |
| Get Hotel Details Function | `get-hotel-details-func/manifest/build-spec-get-hotel-details-func.yaml` |

**Pipeline flow:**

```
Code Push → Build Trigger → Build Pipeline → Deliver Artifact → Deployment Pipeline → OKE / Functions
```

---

## 📈 Observability

| OCI Service | Purpose |
|-------------|---------|
| **Monitoring** | Health checks and custom metrics for microservices & infrastructure |
| **Logging** | Centralised log collection from OKE pods and Functions |
| **Notifications** | Email/SMS alerts (e.g., when a booking is created) |
| **Streaming** | Real-time event streaming (e.g., booking events for downstream processing) |

Spring Boot Actuator endpoints are enabled for each service:
- `/actuator/health` – Health check
- `/actuator/info` – Application info

---

## 🐛 Troubleshooting

### Common Issues & Solutions

| Issue | Cause | Solution |
|-------|-------|----------|
| `Could not resolve placeholder 'oci.tenant.region'` | Running without the `local` profile | Set `SPRING_PROFILES_ACTIVE=local` or pass `-Dspring.profiles.active=local` |
| `OracleRDBMSClient bean not found` | The SODA repository is active but no Oracle DB is available | Use the `local` profile which activates JPA/H2 repositories instead of SODA |
| `Circular reference` / `BeanCurrentlyInCreationException` | Spring bean dependency cycle | Add `spring.main.allow-circular-references=true` to `application.yml`, or refactor with `@Lazy` |
| `ERR_CONNECTION_REFUSED` on port 8080 | Frontend trying to reach backend on wrong port | When running locally, backends are on ports 8081/8082/8083. Use Docker Compose or set `REACT_APP_*` env vars |
| `ERR_PACKAGE_PATH_NOT_EXPORTED` (postcss) | Node.js version incompatibility with react-scripts 4 | Use **Node.js 16** (`nvm use 16`) or run via Docker |
| `'&&' is not a valid statement separator` | Running bash syntax in PowerShell | Use `cmd.exe` or replace `&&` with `;` in PowerShell |
| Hotels list is empty after login | No seed data in the database | Hotel Service loads `data.sql` automatically. Verify the service started without errors |
| Docker build fails – compilation error | Source code issue in a Java file | Run `mvnw.cmd clean compile` locally first to identify & fix compile errors |
| `Cannot find symbol: variable ociHelperBean` | OCI-specific code referenced in local profile | Ensure OCI helper beans are conditionally loaded with `@Profile("dev")` |

### Health Check URLs

```
http://localhost:8081/vs-customers/api/actuator/health
http://localhost:8082/vs-hotels/api/actuator/health
http://localhost:8083/vs-bookings/api/actuator/health
```

---

## 📚 Workshop Guide

The original workshop guide is available at:

🔗 [Developing Cloud Native Applications on Oracle Cloud Infrastructure](https://mylearn.oracle.com/course/developing-cloud-native-applications-on-oci-workshop/35644/102393)

---
