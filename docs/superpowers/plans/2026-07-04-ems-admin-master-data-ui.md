# EMS Admin Master Data UI Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build the PC admin master-data UI with an authenticated admin layout and CRUD pages for customers, projects, elevator types, elevators, and maintainers.

**Architecture:** Keep the existing Vue 3 + TypeScript + Element Plus app. Add a reusable admin layout, a small master-data toolbar component, typed API functions, and focused page components for each master-data resource. Avoid a generic CRUD generator because the project and elevator forms need relationship selectors.

**Tech Stack:** Vue 3, TypeScript, Vue Router, Pinia, Axios, Element Plus, Vite.

---

## File Structure

- Modify: `ems-admin-web/src/api/http.ts` to normalize API error handling and emit an unauthorized event.
- Create: `ems-admin-web/src/api/master-data.ts` for all master-data API types and functions.
- Create: `ems-admin-web/src/layouts/AdminLayout.vue` for sidebar, top bar, user display, and logout.
- Create: `ems-admin-web/src/components/MasterDataToolbar.vue` for keyword/status query and create action.
- Modify: `ems-admin-web/src/router/index.ts` to nest protected admin pages under `AdminLayout`.
- Modify: `ems-admin-web/src/views/dashboard/DashboardView.vue` to fit inside the new layout.
- Create: `ems-admin-web/src/views/master-data/CustomersView.vue`.
- Create: `ems-admin-web/src/views/master-data/ProjectsView.vue`.
- Create: `ems-admin-web/src/views/master-data/ElevatorTypesView.vue`.
- Create: `ems-admin-web/src/views/master-data/ElevatorsView.vue`.
- Create: `ems-admin-web/src/views/master-data/MaintainersView.vue`.
- Modify: `ems-admin-web/src/style.css` for admin shell, content panels, responsive table/form styling.

## Task 1: API Error Handling And Master Data Client

**Files:**
- Modify: `ems-admin-web/src/api/http.ts`
- Create: `ems-admin-web/src/api/master-data.ts`

- [ ] **Step 1: Run current admin build as baseline**

Run: `cd ems-admin-web && npm run build`

Expected: build exits 0.

- [ ] **Step 2: Update HTTP response handling**

`http.ts` must keep the existing bearer-token request interceptor and add a response interceptor:

```ts
export class ApiError extends Error {
  constructor(
    message: string,
    public readonly code: string,
    public readonly status?: number,
  ) {
    super(message)
  }
}
```

Behavior:

1. If the server response body has `code !== "0"`, reject with `ApiError`.
2. If HTTP status is 401, remove `ems_access_token` and dispatch `window.dispatchEvent(new Event('ems:unauthorized'))`.
3. For other network errors, reject with `ApiError('请求失败，请稍后重试', 'NETWORK_ERROR')`.

- [ ] **Step 3: Create typed master-data API functions**

`master-data.ts` must define shared types:

```ts
export interface PageResponse<T> {
  records: T[]
  pageNo: number
  pageSize: number
  total: number
}

export interface PageQuery {
  keyword?: string
  status?: string
  pageNo: number
  pageSize: number
}
```

Create interfaces and CRUD functions for:

1. `Customer` and `CustomerPayload`.
2. `Project` and `ProjectPayload`.
3. `ElevatorType` and `ElevatorTypePayload`.
4. `Elevator` and `ElevatorPayload`.
5. `Maintainer` and `MaintainerPayload`.

All list functions call `/admin/...` endpoints and return `response.data.data`.

- [ ] **Step 4: Verify build**

Run: `cd ems-admin-web && npm run build`

Expected: build exits 0.

## Task 2: Admin Layout And Routing

**Files:**
- Create: `ems-admin-web/src/layouts/AdminLayout.vue`
- Modify: `ems-admin-web/src/router/index.ts`
- Modify: `ems-admin-web/src/views/dashboard/DashboardView.vue`
- Modify: `ems-admin-web/src/style.css`

- [ ] **Step 1: Add `AdminLayout.vue`**

Layout requirements:

1. Sidebar menu with `/dashboard`, `/customers`, `/projects`, `/elevator-types`, `/elevators`, `/maintainers`.
2. Menu icons from `@element-plus/icons-vue`.
3. Header shows current route title, current user real name, and logout button.
4. Listen for `ems:unauthorized`, call `authStore.logout()`, and route to `/login`.
5. Content area renders `<router-view />`.

- [ ] **Step 2: Nest protected routes**

Router structure:

```ts
{
  path: '/',
  component: AdminLayout,
  children: [
    { path: '', redirect: '/dashboard' },
    { path: 'dashboard', name: 'dashboard', component: DashboardView, meta: { title: '首页看板' } },
    { path: 'customers', name: 'customers', component: CustomersView, meta: { title: '客户单位' } },
    { path: 'projects', name: 'projects', component: ProjectsView, meta: { title: '项目/楼宇' } },
    { path: 'elevator-types', name: 'elevator-types', component: ElevatorTypesView, meta: { title: '电梯类型' } },
    { path: 'elevators', name: 'elevators', component: ElevatorsView, meta: { title: '电梯档案' } },
    { path: 'maintainers', name: 'maintainers', component: MaintainersView, meta: { title: '维保人员' } },
  ],
}
```

- [ ] **Step 3: Simplify dashboard view**

Remove the page header and logout button from `DashboardView.vue`; the layout owns those. Keep the statistics grid.

- [ ] **Step 4: Add admin shell CSS**

`style.css` must include stable sidebar width, content padding, panel surface, responsive form grid, and table action spacing.

- [ ] **Step 5: Verify build**

Run: `cd ems-admin-web && npm run build`

Expected: build exits 0.

## Task 3: Shared Toolbar And Simple CRUD Pages

**Files:**
- Create: `ems-admin-web/src/components/MasterDataToolbar.vue`
- Create: `ems-admin-web/src/views/master-data/CustomersView.vue`
- Create: `ems-admin-web/src/views/master-data/ElevatorTypesView.vue`
- Create: `ems-admin-web/src/views/master-data/MaintainersView.vue`

- [ ] **Step 1: Add `MasterDataToolbar.vue`**

Props:

```ts
const props = defineProps<{
  keyword: string
  status: string
  createLabel: string
}>()
```

Emits:

```ts
const emit = defineEmits<{
  search: [{ keyword: string; status: string }]
  reset: []
  create: []
}>()
```

Use `el-input`, `el-select`, and icon buttons with text labels for query, reset, and create.

- [ ] **Step 2: Add customer page**

`CustomersView.vue` must support:

1. Query by keyword/status.
2. Table columns for customer code, name, contact, phone, address, status.
3. Pagination.
4. Create/edit dialog with required customer code, customer name, and status.
5. Delete confirmation.

- [ ] **Step 3: Add elevator type page**

`ElevatorTypesView.vue` must support:

1. Query by keyword/status.
2. Table columns for type code, type name, status, remark.
3. Pagination.
4. Create/edit dialog with required type code, type name, and status.
5. Delete confirmation.

- [ ] **Step 4: Add maintainer page**

`MaintainersView.vue` must support:

1. Query by keyword/status.
2. Table columns for employee number, real name, mobile, team, certificate number, skill tags, status.
3. Pagination.
4. Create/edit dialog with required employee number, real name, and status.
5. Delete confirmation.
6. Do not expose `userId` in the form.

- [ ] **Step 5: Verify build**

Run: `cd ems-admin-web && npm run build`

Expected: build exits 0.

## Task 4: Relationship CRUD Pages

**Files:**
- Create: `ems-admin-web/src/views/master-data/ProjectsView.vue`
- Create: `ems-admin-web/src/views/master-data/ElevatorsView.vue`

- [ ] **Step 1: Add project page**

`ProjectsView.vue` must support:

1. Query by keyword/status.
2. Load customer options with `listCustomers({ pageNo: 1, pageSize: 100 })`.
3. Table columns for project code, project name, customer name, contact, phone, address, status.
4. Create/edit dialog with required customer, project code, project name, and status.
5. Delete confirmation.

- [ ] **Step 2: Add elevator page**

`ElevatorsView.vue` must support:

1. Query by keyword/status.
2. Load customer, project, and elevator type options.
3. Table columns for elevator code, name, customer, project, location text, type, brand, maintenance cycle, next maintenance date, status.
4. Create/edit dialog with required elevator code, elevator name, customer, project, elevator type, maintenance cycle days, and status.
5. Enforce `maintenanceCycleDays > 0` in the form rules.
6. Do not include map, location permission, longitude, latitude, or coordinate fields.
7. Delete confirmation.

- [ ] **Step 3: Verify build**

Run: `cd ems-admin-web && npm run build`

Expected: build exits 0.

## Task 5: Visual And Regression Verification

**Files:**
- Modify only files needed to fix verification failures.

- [ ] **Step 1: Run backend tests**

Run: `cd ems-server && ./gradlew test`

Expected: build exits 0 and all tests pass.

- [ ] **Step 2: Run admin web build**

Run: `cd ems-admin-web && npm run build`

Expected: build exits 0.

- [ ] **Step 3: Run miniapp build**

Run: `cd ems-miniapp && npm run build:mp-weixin`

Expected: build exits 0.

- [ ] **Step 4: Start dev server for inspection**

Run: `cd ems-admin-web && npm run dev -- --host 127.0.0.1`

Expected: Vite prints a local URL.

- [ ] **Step 5: Inspect UI in browser**

Open the local URL, log in with `admin / admin123` if backend is available, or at least inspect the rendered layout route shell. Check that:

1. Sidebar and header do not overlap.
2. Business pages have stable toolbar/table/pagination layout.
3. Dialog form labels and controls fit at desktop and narrow widths.
4. Elevator form has no map, positioning, longitude, latitude, or coordinate fields.

- [ ] **Step 6: Summarize**

Report implemented pages, verification commands, warnings, local URL, and no git commit if the workspace is still not a git repository.
