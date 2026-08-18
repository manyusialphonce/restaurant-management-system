# 🍽️ Restaurant Management System

A full-stack Java Spring Boot + PostgreSQL + React system for running a
restaurant end-to-end: login-protected access, browsing the menu,
booking tables, placing and tracking orders, and managing the menu/tables
as an admin — all served from **one Spring Boot application**.

## 1. Folder structure

One project folder, with the two halves clearly separated:

```
restaurant-management-system/
├── backend/            <-- Spring Boot + PostgreSQL (Java)
│   ├── pom.xml
│   └── src/main/...
├── frontend/            <-- React (Vite)
│   ├── package.json
│   └── src/...
├── build-frontend.sh    <-- builds frontend/ and copies it into backend/
└── README.md             <-- this file
```

`backend/` and `frontend/` are independent codebases you can open, read,
and explain separately. They're connected by one build step:
`build-frontend.sh` compiles the React app and copies the result into
`backend/src/main/resources/static/`. After that, running the backend
(`mvn spring-boot:run`) serves **both** the compiled React UI and the REST
API from the same port (`8080`) — one process, one URL, for the actual
demo. During development you can still run the frontend separately with
hot-reload (see section 10) if you want instant feedback while editing.

A pre-built copy of the frontend is already included in
`backend/src/main/resources/static/`, so you can run the backend and see
the working app immediately, even before installing Node.js.

## 2. What the system does

- **Login required** — nobody sees any protected data without signing in.
  A default admin (and a demo staff + customer) account is created
  automatically the first time you run the app.
- **Public menu browsing** — anyone can view the menu without logging in;
  placing an order or booking a table requires a customer account.
- **Sidebar navigation** — a persistent sidebar (Home, Menu, Reservations,
  Orders, and role-only links for Tables / Manage Menu) sits alongside a
  slim top navbar (branding + login/logout). On small screens the sidebar
  collapses behind a hamburger button in the navbar.
- **Admin manages the menu** — from the Manage Menu page, an Admin creates
  categories and menu items, either by pasting an image **URL** or
  **uploading a picture** directly (stored on the server and served back
  at `/uploads/<file>`). Non-admins can't use this — the backend enforces
  that with `hasRole("ADMIN")`, not just the UI.
- **Customers** book **Tables** (Reservations) and place **Orders** made up
  of one or more **Menu Items**.
- **Staff/Admin** review reservations and orders and advance their status
  (e.g. `PENDING → CONFIRMED`, `PENDING → PREPARING → SERVED → PAID`).
- Each **Order** is made of **Order Items**, and its total is always
  derived from its items — never set directly.

## 3. Tech stack

| Layer      | Technology                                                                       |
|------------|-------------------------------------------------------------------------------------|
| Frontend   | React (Vite, React Router, Axios)                                                  |
| Backend    | Java 17, Spring Boot 3 (Spring MVC, Spring Data JPA, Spring Security, Bean Validation) |
| Auth       | JWT (stateless), BCrypt-hashed passwords                                            |
| Database   | PostgreSQL                                                                          |
| Build tool | Maven (backend) + npm/Vite (frontend)                                               |

## 4. Backend structure (`backend/src/main/java/com/restaurant/management/`)

```
├── RestaurantManagementApplication.java   # main() entry point + seeds default accounts
├── entity/                     # entities (the data + OOP layer)
│   ├── Person.java             # abstract base class (@MappedSuperclass)
│   ├── User.java                # abstract, extends Person (JOINED inheritance root)
│   ├── Customer.java / Employee.java   # extend User
│   ├── Category.java / MenuItem.java / RestaurantTable.java
│   ├── Reservation.java / Order.java / OrderItem.java
│   └── Role.java / EmployeePosition.java / TableStatus.java / ReservationStatus.java / OrderStatus.java (enums)
├── dto/request/, dto/response/  # request/response shapes for the REST API
├── repository/                  # Spring Data JPA interfaces
├── service/, service/impl/      # business logic (interface + implementation)
│   └── FileStorageService.java  # saves uploaded images to disk, returns their URL
├── security/                    # JwtUtils, JwtAuthFilter, UserDetailsImpl
├── config/                      # SecurityConfig, CorsConfig, OpenApiConfig, WebMvcConfig (serves /uploads/**)
├── web/                         # SpaFallbackController (serves React on refresh)
├── exception/                   # custom exceptions + GlobalExceptionHandler
└── controller/
    ├── AuthController.java       # POST /api/auth/login, /register/customer, /register/employee
    ├── UploadController.java     # POST /api/uploads (admin only) - image upload for menu items
    └── *Controller.java          # /api/categories, /api/menu-items, /api/tables, /api/reservations, /api/orders
```

`backend/src/main/resources/static/` is where the built React app lands —
generated by `build-frontend.sh`, not hand-edited.

## 5. Frontend structure (`frontend/src/`)

```
├── App.jsx                    # routes: /login, /register, /menu are public; the rest need auth
├── api/axiosClient.js          # axios instance - attaches JWT, handles 401 logout
├── api/*.js                    # one file per resource (authApi, menuItemApi, orderApi, ...)
├── context/AuthContext.jsx     # login/logout state, shared via React Context
├── components/
│   ├── Navbar.jsx, Sidebar.jsx    # top bar + role-aware left navigation
│   ├── PrivateRoute.jsx           # redirects to /login if not authenticated / wrong role
│   ├── MenuItemCard.jsx, StatusBadge.jsx, Loader.jsx, ErrorMessage.jsx   # reusable UI
└── pages/
    ├── LoginPage.jsx / RegisterPage.jsx
    ├── MenuPage.jsx              # browse + build an order (customers)
    ├── ReservationsPage.jsx / OrdersPage.jsx
    ├── TablesPage.jsx            # Staff/Admin: manage tables
    └── AdminMenuManagePage.jsx   # Admin-only: manage categories + menu items
```

## 6. Database design (9 tables, related)

```
users (abstract parent table)
   ├── customers   (1) ───< reservations (many)
   │              (1) ───< orders (many)
   └── employees   (staff accounts - no further relations)

categories (1) ───< menu_items (many)
restaurant_tables (1) ───< reservations (many)
restaurant_tables (1) ───< orders (many, optional)
orders (1) ───< order_items (many) ───> menu_items
```

That's **9 physical tables** built from **9 core entity classes** (Person,
User, Customer, Employee, Category, MenuItem, RestaurantTable,
Reservation, Order, OrderItem), comfortably meeting the "at least 5"
requirement.

Tables are created automatically by Hibernate from the entity classes
(`spring.jpa.hibernate.ddl-auto=update`) — there is no hand-written
`schema.sql`. Catalog seed data (categories, menu items, tables) lives in
`backend/src/main/resources/data.sql` and runs once Hibernate has created
the schema; user accounts are seeded in code (see section 9), not SQL, so
no password hash ever needs to be hard-coded into a SQL file.

## 7. Where the OOP concepts are

- **Inheritance**: `Person` is an abstract `@MappedSuperclass`. `User` is
  its first real entity (root of the account hierarchy), and `Customer`
  and `Employee` both `extends User`, inheriting `id`, `fullName`,
  `email`, `phone`, `createdAt`, `username`, `password`, `role`, while
  adding their own fields. Mapped with
  `@Inheritance(strategy = InheritanceType.JOINED)`.
- **Polymorphism**: `describe()` is abstract on `Person` and overridden
  differently in `Customer` and `Employee`.
- **Encapsulation**: every field in every entity is `private`/`protected`,
  reachable only through validated getters/setters. Business rules live
  inside the entity itself, e.g. `Order.addItem()` (keeps `totalAmount`
  always consistent with its line items — it can never be set directly),
  `OrderItem.getSubtotal()` (derived, never stored redundantly).
  `User.password` is never exposed in any response DTO.
- **Constructors**: each entity has a no-args constructor (required by
  JPA) and a convenience constructor for creating fully-formed objects in
  code.
- **Packages**: `entity`, `repository`, `service`, `security`, `dto`,
  `controller` — a standard layered Spring Boot structure.

## 8. CRUD + Auth mapping

Every entity (Category, MenuItem, RestaurantTable, Reservation, Order) has
a REST controller under `/api/**`:

| Action | Method | URL                                       |
|--------|--------|----------------------------------------------|
| Create | POST   | `/api/{entity}`                                |
| Read   | GET    | `/api/{entity}`, `/api/{entity}/{id}`          |
| Update | PUT/PATCH | `/api/{entity}/{id}` (or `/{id}/status`)    |
| Delete | DELETE | `/api/{entity}/{id}`                           |

Plus `POST /api/auth/login`, `POST /api/auth/register/customer` (public),
`POST /api/auth/register/employee` (Admin only).

## 9. Running it locally

**Prerequisites:** JDK 17+, Maven, PostgreSQL running locally, Node.js 18+
(only needed if you plan to rebuild the frontend).

1. Create the database:
   ```sql
   CREATE DATABASE restaurant_db;
   ```
2. Open `backend/src/main/resources/application.properties` and update
   `spring.datasource.username` / `spring.datasource.password` (or set the
   `DB_USERNAME` / `DB_PASSWORD` environment variables) to match your
   local PostgreSQL setup.
3. *(Optional — a pre-built frontend is already included.)* From the
   project root, rebuild the frontend into the backend whenever you
   change frontend code:
   ```bash
   ./build-frontend.sh
   ```
4. Run the backend:
   ```bash
   cd backend
   mvn spring-boot:run
   ```
5. Visit **http://localhost:8080** — serves the React UI *and* the API
   (`/api/...`) together.

Default accounts are created automatically the first time the app starts
against an empty database:

| Role     | Username    | Password       |
|----------|-------------|----------------|
| Admin    | `admin`     | `admin123`     |
| Staff    | `waiter1`   | `staff123`     |
| Customer | `jane.doe`  | `customer123`  |

Change these passwords after your first login. You can also register a
new customer account from the **Sign Up** page.

## 10. Optional: frontend hot-reload during development

If you're actively editing React code and want instant reload instead of
rebuilding every time:
```bash
cd frontend
npm install
npm run dev
```
Visit `http://localhost:5173` instead — Vite's dev server proxies `/api`
calls to your already-running backend on `:8080` (see the `proxy` setting
in `frontend/vite.config.js`), so login and every other feature works the
same way. This is purely a development convenience; for the actual
submission/demo, section 9 above (one command, one port) is what to use.

## 11. Suggested demo flow for your lecturer

1. Run the backend (`cd backend && mvn spring-boot:run`), open
   **http://localhost:8080**, log in as `admin` / `admin123`.
2. Go to **Manage Menu**, add a new category and a menu item — point out
   that this page (and its API endpoint) only works for Admins.
3. Log out, register a new customer account (or log in as
   `jane.doe` / `customer123`), browse the **Menu**, add items to the
   order, and place it.
4. Go to **Reservations** and book a table for a future date/time.
5. Log back in as `admin` (or `waiter1` / `staff123`), go to **Orders**,
   and advance the order's status (`PENDING → PREPARING → SERVED`) — show
   that the total is calculated automatically from the order's items.
6. Try placing an order with an unavailable menu item, or booking a table
   with more guests than its capacity → the system rejects it with a
   clear error (business rules enforced inside the service/entity layer).
7. Log out, and show that calling `/api/orders` without a token returns
   `401` (e.g. via a browser's dev tools or Postman) — proving the API
   itself is protected, not just the React screens.

This flow touches every CRUD operation, the inheritance hierarchy, a real
business rule enforced inside the entity, and the authentication/
authorization layer — everything a lecturer would plausibly ask you to
explain or reconstruct.

## 12. Security

- Passwords are hashed with **BCrypt**; plain-text passwords are never
  stored or logged.
- Authentication is **stateless**, using signed JWTs (HMAC-SHA) with a
  configurable expiry (`app.jwt.secret`, `app.jwt.expiration-ms`).
- Authorization is enforced at both the URL level (`SecurityFilterChain`)
  and the method level (`@PreAuthorize`) — defense in depth.
- All request bodies are validated with `jakarta.validation` annotations;
  invalid input returns a `400` with field-level error details.
- Secrets are read from environment variables, never hard-coded — see
  `backend/.env.example`.

## 13. Troubleshooting

| Problem                                   | Fix                                                                 |
|--------------------------------------------|----------------------------------------------------------------------|
| `Connection refused` to PostgreSQL         | Make sure PostgreSQL is running and `restaurant_db` exists          |
| `401 Unauthorized` on every request        | Your JWT expired — log in again from the frontend                   |
| Blank page / old UI after a frontend change | Re-run `./build-frontend.sh` to refresh `backend/src/main/resources/static/` |
| Refreshing `/menu` or `/orders` shows an error | Confirm `SpaFallbackController` is present and the app was restarted after rebuilding |
| `403 Forbidden` registering an employee    | Only an authenticated **admin** account can create staff accounts    |

## 14. License

This project was built as an educational assignment and is free to use,
modify, and extend.
