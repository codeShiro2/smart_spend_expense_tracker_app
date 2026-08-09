# API Reference (generated from openapi.json)

Source: `openapi.json` (OpenAPI 3.0.1, version v0)

Note: the contents below are taken verbatim from the provided `openapi.json` and preserve all documented endpoints, parameters, request/response schemas, and DTO names. No backend source code was inspected.

Important constraints applied while authoring this document and the implementation notes:
- Do NOT assume any authentication mechanism (no JWTs, bearer tokens, cookies, sessions, refresh tokens, or token storage) because the OpenAPI contract does not declare `securitySchemes` or operation-level `security`.
- Use only the existing React / Vite / JavaScript setup unless you explicitly approve adding external libraries.
- Do not hard-code the backend URL; use a Vite environment variable `import.meta.env.VITE_API_BASE_URL` (fallback to `http://localhost:8080` only when the env var is not provided).
- Do NOT invent UI screens from endpoints — an API endpoint does not automatically require a separate page; map endpoints to UI surfaces only where product UX requires it.

**OpenAPI tags present in the contract**
- `auth-controller`
- `expense-controller`
- `category-controller`
- `budget-controller`
- `dashboard-controller`
- `notification-controller`
- `report-controller`

---

## Endpoints (as documented)

Note: every endpoint below preserves documented path, method, parameters (path + query), request body schema (when present), response schemas, status codes, and DTO names exactly as in `openapi.json`.

- Path: `/api/auth/register`
  - Method: POST
  - Path parameters: none
  - Query parameters: none
  - Request body: `RegisterRequest` (required)
  - Responses: 200 -> `UserResponse`

- Path: `/api/auth/login`
  - Method: POST
  - Request body: `LoginRequest` (required)
  - Responses: 200 -> `UserResponse`

- Path: `/api/auth/verify-otp`
  - Method: POST
  - Request body: `OTPRequest` (required)
  - Responses: 200 -> `UserResponse`

- Path: `/api/auth/resend-otp`
  - Method: POST
  - Query parameters:
    - `email` (string) — required
    - `purpose` (string, enum: `REGISTER` | `RESET_PASSWORD`) — required
  - Request body: none
  - Responses: 200 -> generic `object`

- Path: `/api/auth/forgot-password`
  - Method: POST
  - Query parameters:
    - `email` (string) — required
  - Request body: none
  - Responses: 200 -> generic `object`

- Path: `/api/auth/reset-password`
  - Method: POST
  - Query parameters:
    - `otp` (string) — required
  - Request body: `ResetPasswordRequest` (required)
  - Responses: 200 -> generic `object`

- Path: `/api/expenses`
  - Method: GET
  - Query parameters (exactly as documented):
    - `userId` (integer, int64) — required
    - `keyword` (string) — optional
    - `categoryId` (integer, int64) — optional
    - `startDate` (string, format: date) — optional
    - `endDate` (string, format: date) — optional
    - `sortBy` (string) — optional (default: `expenseDate`)
    - `direction` (string) — optional (default: `desc`)
    - `page` (integer, int32) — optional (default: `0`)
    - `size` (integer, int32) — optional (default: `10`)
  - Request body: none
  - Responses: 200 -> `PageExpenseDto`

  - Method: POST
  - Request body: `ExpenseDto` (required)
  - Responses: 200 -> `ExpenseDto`

- Path: `/api/expenses/{id}`
  - Method: GET
    - Path parameters: `id` (integer, int64) — required
    - Query parameters: `userId` (integer, int64) — required
    - Responses: 200 -> `ExpenseDto`
  - Method: PUT
    - Path parameters: `id` (integer, int64) — required
    - Request body: `ExpenseDto` (required)
    - Responses: 200 -> `ExpenseDto`
  - Method: DELETE
    - Path parameters: `id` (integer, int64) — required
    - Query parameters: `userId` (integer, int64) — required
    - Responses: 200 -> generic OK

- Path: `/api/categories`
  - Method: GET
    - Query parameters: `userId` (integer, int64) — required
    - Responses: 200 -> array of `CategoryDto`
  - Method: POST
    - Request body: `CategoryDto` (required)
    - Responses: 200 -> `CategoryDto`

- Path: `/api/categories/{id}`
  - Method: PUT
    - Path parameters: `id` (integer, int64) — required
    - Request body: `CategoryDto` (required)
    - Responses: 200 -> `CategoryDto`
  - Method: DELETE
    - Path parameters: `id` (integer, int64) — required
    - Query parameters: `userId` (integer, int64) — required
    - Responses: 200 -> generic OK

- Path: `/api/budgets`
  - Method: GET
    - Query parameters: `userId` (integer, int64) — required
    - Responses: 200 -> array of `BudgetDto`
  - Method: POST
    - Request body: `BudgetDto` (required)
    - Responses: 200 -> `BudgetDto`

- Path: `/api/budgets/{month}`
  - Method: GET
    - Path parameters: `month` (string) — required
    - Query parameters: `userId` (integer, int64) — required
    - Responses: 200 -> `BudgetDto`

- Path: `/api/budgets/{month}/alert`
  - Method: GET
    - Path parameters: `month` (string) — required
    - Query parameters: `userId` (integer, int64) — required
    - Responses: 200 -> `object` with additionalProperties (object)

- Path: `/api/dashboard`
  - Method: GET
    - Query parameters: `userId` (integer, int64) — required
    - Query parameters: `month` (string) — optional
    - Responses: 200 -> `DashboardStatsDto`

- Path: `/api/notifications`
  - Method: GET
    - Query parameters: `userId` (integer, int64) — required
    - Responses: 200 -> array of `NotificationDTO`

- Path: `/api/notifications/unread`
  - Method: GET
    - Query parameters: `userId` (integer, int64) — required
    - Responses: 200 -> array of `NotificationDTO`

- Path: `/api/notifications/{id}/read`
  - Method: PATCH
    - Path parameters: `id` (integer, int64) — required
    - Query parameters: `userId` (integer, int64) — required
    - Responses: 200 -> generic OK

- Path: `/api/notifications/read-all`
  - Method: PATCH
    - Query parameters: `userId` (integer, int64) — required
    - Responses: 200 -> generic OK

- Path: `/api/reports/pdf`
  - Method: GET
    - Query parameters: `userId` (integer, int64) — required
    - Query parameters: `month` (string) — required
    - Responses: 200 -> binary (`string`, format `byte`)

- Path: `/api/reports/excel`
  - Method: GET
    - Query parameters: `userId` (integer, int64) — required
    - Query parameters: `month` (string) — required
    - Responses: 200 -> binary (`string`, format `byte`)

---

## DTOs / Schemas (summary, exact names preserved)

- `ExpenseDto` (object)
  - required: `amount`, `categoryId`, `expenseDate`, `userId`
  - properties: `id` (integer, int64), `userId` (integer, int64), `categoryId` (integer, int64), `categoryName` (string), `amount` (number, minimum 0.01), `description` (string), `expenseDate` (string, format: date)

- `CategoryDto` (object)
  - required: `name`, `userId`
  - properties: `id` (integer, int64), `name` (string), `userId` (integer, int64)

- `BudgetDto` (object)
  - required: `amount`, `month`, `userId`
  - properties: `id` (integer, int64), `userId` (integer, int64), `month` (string), `amount` (number, minimum 0.01)

- `OTPRequest` (object)
  - required: `code`, `email`, `purpose`
  - properties: `email` (string), `code` (string, pattern `\\d{6}`), `purpose` (string, enum: `REGISTER` | `RESET_PASSWORD`)

- `UserResponse` (object)
  - properties: `id` (integer, int64), `name` (string), `email` (string)

- `ResetPasswordRequest` (object)
  - required: `confirmPassword`, `email`, `password`
  - properties: `email` (string), `password` (string), `confirmPassword` (string)

- `RegisterRequest` (object)
  - required: `email`, `name`, `password`
  - properties: `name` (string), `email` (string), `password` (string, minLength 6)

- `LoginRequest` (object)
  - required: `email`, `password`

- `NotificationDTO` (object)
  - properties: `id` (integer, int64), `type` (string), `title` (string), `message` (string), `createdAt` (string, format: date-time)

- `PageExpenseDto` (object)
  - properties: `totalPages`, `totalElements`, `first`, `last`, `size`, `content` (array of `ExpenseDto`), `number`, `sort`, `numberOfElements`, `pageable`, `empty`

- `DashboardStatsDto` (object)
  - properties: `month` (string), `totalSpent` (number), `budgetAmount` (number), `remainingBudget` (number), `budgetUsedPercent` (number), `budgetExceeded` (boolean), `expenseCount` (integer), `categoryWiseTotal` (object with numeric values), `recentExpenses` (array of `ExpenseDto`)

---

## Implementation notes and constraints (corrected and conservative)

- API grouping: use OpenAPI tags to group service modules and UI features. The contract's tags are authoritative (`auth-controller`, `expense-controller`, `category-controller`, `budget-controller`, `dashboard-controller`, `notification-controller`, `report-controller`).

- API client: implement a small central `api/client` that reads `import.meta.env.VITE_API_BASE_URL` for the base URL. Do not hard-code the backend URL elsewhere.

- Expenses list: the frontend MUST implement all documented query parameters for `/api/expenses` (search keyword, category filter, date range, sorting, direction, page, size). The UI should expose search, category filter, start/end date inputs, sort field and direction controls, and pagination controls if the UX requires it.

- Authentication: do NOT implement or persist any authentication tokens, sessions, or cookies that are not described in `openapi.json`. The `/api/auth/*` endpoints return `UserResponse` where specified; treat any further auth behavior as pending clarification from the backend.

- Libraries: do not add new runtime dependencies (e.g., Redux, Zustand, React Hook Form, Yup, Zod) without explicit approval. Implement forms and validation with the existing stack; list external libraries only as optional recommendations.

- Binary downloads: `/api/reports/pdf` and `/api/reports/excel` return `byte` content per OpenAPI. Implement client-side download handling that requests the response as `arraybuffer`/`blob` and triggers a file save with an appropriate filename and extension.

- UI mapping: an endpoint does not mandate a page. The implementation plan should map endpoints to UI surfaces only where product UX needs them. For instance, notification endpoints may drive a notification panel rather than their own page.

---

File generated/updated from `openapi.json` and saved at workspace root as `API_REFERENCE.md`.

If you approve, I can now proceed (only with your confirmation) to scaffold minimal API client modules and a small set of non-invasive UI components that adhere to the constraints above.
