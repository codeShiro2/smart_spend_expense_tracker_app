# SmartSpend Frontend — GitHub Copilot Instructions

## 1. CRITICAL WORKSPACE BOUNDARY

This workspace is ONLY the React frontend project.

The overall project structure is:

```text
projects/
├── java/
│   └── GuviSmartSpend/
│       └── Spring Boot backend
│
└── react/
    └── frontend/
        └── React frontend — CURRENT WORKSPACE
```

### Absolute rule

You MUST keep all work strictly inside the current `frontend` workspace.

NEVER access, read, inspect, modify, create, delete, rename, move, or otherwise interact with anything outside the current workspace.

In particular, NEVER access:

```text
projects/java/GuviSmartSpend/
```

Also NEVER access or modify:

```text
projects/java/
projects/
```

The backend is a completely separate project.

### File modification rule

Every file you create, modify, delete, rename, or move MUST be inside the current `frontend` workspace.

If a task appears to require a backend change:

1. DO NOT modify the backend.
2. DO NOT open backend files to investigate it.
3. Explain what backend information or change appears to be required.
4. Ask me for the required information or tell me what I need to change manually.

Do not work around this restriction.

---

# 2. PROJECT PURPOSE

This project is the React frontend for the SmartSpend expense tracker.

The backend is a separate Spring Boot application.

The frontend communicates with the backend exclusively through its HTTP API.

The frontend must not depend on or directly access the backend's Java source code.

---

# 3. TECHNOLOGY STACK

Use the existing project technology:

* React
* JavaScript
* Vite
* React Compiler
* ESLint
* React Router
* Axios

Use functional React components and React hooks.

Do NOT introduce TypeScript unless explicitly requested.

Do NOT replace Vite.

Do NOT replace React Compiler.

Do NOT replace React with another frontend framework.

Do NOT add unnecessary frameworks or libraries.

---

# 4. BACKEND API IS THE SOURCE OF TRUTH

The file:

```text
openapi.json
```

contains the documented backend API contract.

Treat `openapi.json` as the authoritative source of truth for backend communication.

The API contract takes precedence over assumptions.

NEVER invent:

* endpoints
* HTTP methods
* path parameters
* query parameters
* request fields
* response fields
* DTO properties
* authentication mechanisms
* status codes
* API behavior

Only use information documented by the OpenAPI specification.

If the required information is not present in `openapi.json`, DO NOT guess.

Instead, clearly tell me what information is missing.

---

# 5. API REFERENCE

If the workspace contains:

```text
API_REFERENCE.md
```

use it as a convenient human-readable reference.

However:

```text
openapi.json
```

always takes precedence if the two documents disagree.

Never modify `openapi.json` simply to make frontend implementation easier.

---

# 6. API IMPLEMENTATION

Keep backend communication in a dedicated API/service layer.

Do not scatter Axios calls throughout unrelated React components.

Prefer an organization similar to:

```text
src/
├── api/
│   ├── axios.js
│   ├── authApi.js
│   ├── expenseApi.js
│   ├── categoryApi.js
│   └── ...
├── components/
├── context/
├── hooks/
├── layouts/
├── pages/
├── routes/
└── utils/
```

Adjust the structure when the actual application requires something different.

Do not create unnecessary abstractions.

API services should:

* call only documented endpoints
* use the correct HTTP methods
* send the correct request structures
* handle documented response structures
* handle API errors appropriately

---

# 7. AUTHENTICATION

Implement authentication strictly according to `openapi.json`.

Do NOT assume the backend uses:

* JWT
* sessions
* cookies
* refresh tokens
* access tokens
* OAuth
* any other authentication mechanism

unless it is documented by the API contract.

Do not invent authentication endpoints.

Do not invent token formats.

Do not invent authentication flows.

If the API documentation is ambiguous, stop and ask rather than guessing.

Never hard-code credentials.

Never place real secrets in frontend source code.

Remember that frontend environment variables are NOT secure secret storage because frontend values can ultimately be exposed to the browser.

---

# 8. ROUTING

Use React Router for application routing.

Create routes based on the actual frontend requirements and documented backend functionality.

Separate public and authenticated routes where appropriate.

Authenticated application pages should not be accessible without the required authentication state.

Do not invent pages solely because an API endpoint exists.

A backend endpoint and a frontend page are not necessarily a one-to-one relationship.

---

# 9. COMPONENT ARCHITECTURE

Use reusable React components where appropriate.

Prefer small, focused components.

Avoid unnecessarily large components that contain:

* API communication
* complex state management
* large amounts of UI
* validation
* navigation
* unrelated business logic

all in one file.

Keep responsibilities reasonably separated.

Reuse components when the same UI behavior appears in multiple places.

Do not create abstractions purely for the sake of abstraction.

---

# 10. PAGES

Pages should represent meaningful user-facing application screens.

Examples may include:

* authentication pages
* dashboard
* expense management
* category management
* profile
* notifications
* reports

However, ONLY implement pages that are actually appropriate for the application's requirements.

Do not assume that every possible feature exists.

Do not invent backend functionality.

---

# 11. FORMS

Frontend forms must match the documented backend request DTO/schema.

Only submit fields that the backend expects.

Do not add undocumented fields to API requests.

Implement appropriate client-side validation where useful.

Backend validation remains authoritative.

Forms should properly handle:

* initial state
* user input
* validation
* submission
* loading state
* successful submission
* API errors
* unexpected errors
* duplicate submission prevention

---

# 12. API STATES

Every API-driven UI should properly handle relevant states.

At minimum, consider:

* loading
* success
* empty result
* validation error
* API error
* unexpected error

Do not leave users staring at a blank page when an API request fails.

Do not silently swallow errors.

Provide useful user-facing error messages without unnecessarily exposing technical implementation details.

---

# 13. DATA AND STATE MANAGEMENT

Use React state and context where appropriate.

Do not introduce Redux, Zustand, MobX, or another state-management library unless there is a demonstrated need and I explicitly approve adding it.

Avoid duplicating the same state in multiple unrelated locations.

Keep authentication state centralized.

Keep server/API communication separate from purely presentational UI state where practical.

---

# 14. ENVIRONMENT CONFIGURATION

Do not hard-code the backend URL throughout the application.

Use the appropriate Vite environment-variable mechanism for frontend configuration.

For example, the backend API base URL may be configured through a Vite environment variable.

Do not put secrets into frontend environment variables.

Use environment variables only for values that are safe to expose to the browser.

---

# 15. UI QUALITY

Build a clean, modern, usable expense-tracker interface.

The UI should be:

* responsive
* consistent
* accessible
* easy to navigate
* visually coherent
* usable on desktop and smaller screens

Use semantic HTML where appropriate.

Forms should have proper labels.

Buttons and interactive controls should clearly communicate their purpose.

Provide appropriate visual feedback for loading and errors.

Do not prioritize visual complexity over usability.

---

# 16. STYLING

Follow the styling approach already present in the project.

Do not introduce a CSS framework unless explicitly requested.

Do not replace the project's styling system without approval.

Keep styling organized and maintainable.

Avoid unnecessary inline styles when reusable styles or classes are more appropriate.

---

# 17. DEPENDENCIES

Do not install npm packages automatically unless they are genuinely needed.

Before adding a dependency, determine whether the existing React/Vite setup can accomplish the requirement without it.

Do not add duplicate libraries that solve the same problem.

Do not replace existing dependencies without explicit approval.

If a dependency is necessary, explain why it is needed.

---

# 18. CODE QUALITY

Write clean, maintainable JavaScript.

Use:

* meaningful names
* clear component names
* clear function names
* focused functions
* consistent imports
* reusable components
* appropriate React hooks

Avoid:

* duplicated logic
* unused variables
* unused imports
* dead code
* unnecessary state
* deeply nested conditional logic when it can be simplified
* giant components
* hard-coded API URLs
* hard-coded credentials
* fake API responses
* fake endpoints

Keep ESLint satisfied.

---

# 19. DO NOT MOCK THE BACKEND

The real Spring Boot backend already exists.

Do not create fake API endpoints.

Do not create fake backend services.

Do not silently substitute mock data for real API responses.

Do not create fake authentication.

If the backend is unavailable during frontend development, you may only create temporary mock behavior if I explicitly request it.

---

# 20. IMPLEMENTATION SAFETY

Before modifying files:

1. Inspect the relevant frontend files.
2. Understand the existing implementation.
3. Reuse working code where appropriate.
4. Make the smallest reasonable change.
5. Avoid modifying unrelated files.

Do not rewrite the entire application when implementing a single feature.

Do not delete working functionality unless explicitly requested.

Do not make unrelated refactors during feature implementation.

---

# 21. PLANNING FOR LARGE FEATURES

For large or multi-file features:

1. Analyze the existing implementation.
2. Identify the required changes.
3. Present a concise implementation plan.
4. Wait for approval when I specifically request planning before implementation.
5. Implement the feature.
6. Verify the implementation.
7. Fix issues caused by the implementation.

Do not blindly generate a large application without first understanding the API contract and existing project.

---

# 22. OPENAPI-FIRST DEVELOPMENT

When implementing a backend-dependent feature:

1. Consult `openapi.json`.
2. Identify the relevant endpoint.
3. Identify the HTTP method.
4. Identify required path/query parameters.
5. Identify the request schema.
6. Identify the response schema.
7. Identify authentication requirements.
8. Implement the frontend API call.
9. Implement the corresponding UI.
10. Handle loading, success, empty, validation, and error states.

If any of these details cannot be determined from the API documentation, ask for clarification rather than inventing behavior.

---

# 23. VERIFICATION

After making meaningful changes:

* run ESLint when appropriate
* run the Vite build
* fix compilation errors
* fix broken imports
* fix ESLint errors introduced by the changes
* check route configuration
* check API request construction
* check obvious runtime errors

Do not claim that a feature has been verified unless it has actually been tested to the extent possible.

---

# 24. COMMAND SAFETY

Only run commands that operate on the current frontend workspace.

Do not run commands against:

```text
projects/java/GuviSmartSpend/
```

Do not start, stop, modify, build, clean, or otherwise operate on the backend project.

If backend execution is required to verify an API, tell me that I need to run the backend separately.

---

# 25. GIT SAFETY

The frontend is a separate project from the backend.

Do not:

* initialize a Git repository for the backend
* modify the backend repository
* move the backend
* delete the backend
* merge the backend and frontend repositories
* modify Git configuration outside the current frontend workspace

Do not perform destructive Git operations.

Do not run:

```text
git reset --hard
git clean -fd
git push --force
```

unless I explicitly request the exact operation.

---

# 26. FILE BOUNDARY — FINAL REMINDER

The ONLY allowed project location is the current VS Code workspace:

```text
projects/react/frontend/
```

The backend:

```text
projects/java/GuviSmartSpend/
```

is completely off-limits.

If you cannot complete a task while respecting this boundary, STOP and tell me what information or manual action is required.

Never violate the workspace boundary.


# Frontend Development Instructions

## Workspace Boundary

* The current workspace is the React frontend project.
* NEVER access, modify, create, delete, rename, or move files outside the current workspace.
* The sibling Java/Spring Boot project is completely off-limits.
* Do not access the parent `projects` directory or the sibling `java` directory.
* All frontend work must remain inside the current `frontend` workspace.

## Technology

* React
* Vite
* JavaScript
* React Compiler
* Tailwind CSS
* Use the existing project configuration and dependencies unless explicitly instructed otherwise.
* Do not replace Vite with another build tool.
* Do not replace JavaScript with TypeScript.
* Do not remove or disable React Compiler configuration.

## Styling

* Use Tailwind CSS for frontend styling.
* Do not introduce another CSS framework or UI component library unless explicitly approved.
* Prefer Tailwind utility classes.
* Create reusable React components where appropriate.
* Keep the UI responsive.
* Do not introduce unnecessary styling dependencies.

## Backend API Contract

* `openapi.json` is the authoritative backend API contract.
* `API_REFERENCE.md` is a derived reference document based on `openapi.json`.
* Never invent endpoints, parameters, request fields, response fields, authentication mechanisms, or DTO properties.
* If the frontend needs information that is not documented in `openapi.json`, stop and identify the missing information instead of guessing.
* Do not inspect the Java backend source code.

## Backend URL Configuration

* The backend API base URL MUST be configurable through a Vite environment variable.
* Use:
  `import.meta.env.VITE_API_BASE_URL`
* The local development value is stored in `.env.local`:
  `VITE_API_BASE_URL=http://localhost:8080`
* Never hard-code `http://localhost:8080` inside application source code.
* Do not duplicate the backend URL across API service files.
* Create one centralized API client that uses `VITE_API_BASE_URL`.
* The API base URL must be changeable without modifying JavaScript source code.
* `.env.local` must never be committed to Git.
* `.env.example` may contain the example backend URL and may be committed.

## Authentication

* Do NOT assume JWT authentication.
* Do NOT assume bearer tokens.
* Do NOT assume refresh tokens.
* Do NOT assume cookie-based authentication.
* Do NOT assume session authentication.
* Do NOT implement token storage unless the API contract explicitly documents it.
* The OpenAPI contract currently contains no `securitySchemes` or operation-level `security` definitions.
* `/api/auth/login` returns `UserResponse`, not a documented token.
* Treat the actual authentication mechanism as unresolved unless explicitly provided.

## API Services

Keep backend communication centralized.

Use an API structure similar to:

src/
├── api/
│   ├── client.js
│   ├── auth.js
│   ├── expenses.js
│   ├── categories.js
│   ├── budgets.js
│   ├── dashboard.js
│   ├── notifications.js
│   └── reports.js

Use the exact paths, HTTP methods, parameter names, request DTOs, and response DTOs documented in `openapi.json`.

## Expenses

`GET /api/expenses` MUST support every documented parameter:

* userId
* keyword
* categoryId
* startDate
* endDate
* sortBy
* direction
* page
* size

Do not omit any of these parameters.

## Reports

The following endpoints return binary data:

* `GET /api/reports/pdf`
* `GET /api/reports/excel`

Handle these as binary responses and provide appropriate client-side downloads.

## Dependencies

* Do not install additional npm packages without explicit approval.
* Do not add Redux, Zustand, React Hook Form, Zod, Yup, Axios, or other libraries unless explicitly approved or already present in the project.
* Prefer the existing project dependencies and native browser APIs.

## UI Architecture

* An API endpoint does NOT automatically require a dedicated page.
* Decide UI surfaces based on the actual product requirements.
* Prefer reusable components over duplicated UI.
* Keep API logic separate from presentation components.
* Keep backend-specific details out of individual UI components when they can be centralized.

## Implementation Safety

Before making significant changes:

1. Inspect the existing frontend structure.
2. Check existing dependencies.
3. Preserve working configuration.
4. Do not overwrite working files unnecessarily.
5. Do not modify unrelated files.
6. Do not access the Java backend project.
7. Do not make assumptions about undocumented backend behavior.

When a task is ambiguous, identify the ambiguity rather than inventing backend behavior.
