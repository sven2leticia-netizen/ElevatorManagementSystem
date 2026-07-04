# EMS Project Scaffold Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the initial EMS monorepo scaffold with a runnable Spring Boot backend, Vue 3 PC admin frontend, uni-app miniapp frontend, and deployment/documentation structure.

**Architecture:** The repository uses a single workspace with three application modules: `ems-server`, `ems-admin-web`, and `ems-miniapp`. Backend starts as a modular Spring Boot monolith; frontend apps are separated and communicate with `/api` endpoints.

**Tech Stack:** Java 21, Spring Boot 3.5.x, Gradle Wrapper, Vue 3, TypeScript, Vite, Element Plus, uni-app, Docker deployment assets.

---

### Task 1: Create Backend Scaffold

**Files:**
- Create: `ems-server/`
- Create: `ems-server/src/main/java/com/ems/EmsServerApplication.java`
- Create: `ems-server/src/test/java/com/ems/EmsServerApplicationTests.java`

- [ ] **Step 1: Generate Spring Boot Gradle project**

Use Spring Initializr with Java 21, Spring Boot 3.5.x, Gradle, Web, Validation, Security, Actuator, MyBatis, MySQL, Flyway, Redis, Lombok, Test.

- [ ] **Step 2: Run backend tests**

Run: `./gradlew test`

Expected: test task exits 0.

### Task 2: Create PC Admin Frontend Scaffold

**Files:**
- Create: `ems-admin-web/`

- [ ] **Step 1: Generate Vite Vue TypeScript app**

Run: `npm create vite@latest ems-admin-web -- --template vue-ts`

- [ ] **Step 2: Install UI dependencies**

Install Element Plus, Pinia, Vue Router, Axios, ECharts, and dev tooling.

- [ ] **Step 3: Build frontend**

Run: `npm run build`

Expected: build exits 0.

### Task 3: Create Miniapp Scaffold

**Files:**
- Create: `ems-miniapp/`

- [ ] **Step 1: Generate or create uni-app Vue 3 project**

Use official uni-app Vite/Vue 3 template when available; otherwise create a minimal uni-app-compatible project structure.

- [ ] **Step 2: Install dependencies**

Install uni-app Vue 3 dependencies.

- [ ] **Step 3: Run type/build check where supported**

Run the available build or type-check command.

### Task 4: Add Root Project Documentation And Deployment Skeleton

**Files:**
- Create: `README.md`
- Create: `deploy/`
- Create: `deploy/nginx/`
- Create: `deploy/docker-compose.example.yml`

- [ ] **Step 1: Add root README**

Document module layout, local development commands, and cloud deployment direction.

- [ ] **Step 2: Add deployment skeleton**

Create example Compose and Nginx config placeholders for app container, Nginx reverse proxy, and external cloud MySQL/Redis/Object Storage configuration.

### Task 5: Verify Scaffold

**Files:**
- Modify only if verification finds scaffold issues.

- [ ] **Step 1: Run backend tests**

Run: `cd ems-server && ./gradlew test`

- [ ] **Step 2: Run admin web build**

Run: `cd ems-admin-web && npm run build`

- [ ] **Step 3: Run miniapp available check**

Run the miniapp build or type-check command available in `ems-miniapp/package.json`.

