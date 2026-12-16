# BookNest – Online Bookstore

BookNest is a React + Vite storefront with a Spring Boot REST API, MySQL persistence, JWT authentication, Google Sign-In and Docker Compose support.

## Features in this source

- Public bookstore pages and book catalog backed by MySQL through the API.
- Email/password registration and login; BCrypt password hashing and JWT sessions.
- Google Sign-In button using Google Identity Services. The backend verifies the Google ID token and checks the configured OAuth Client ID before creating/linking a customer account.
- Customer order creation and order history stored in MySQL; stock is checked and decremented on the server.
- Admin-only backend endpoints for book CRUD, order listing/status changes, and customer listing.
- Docker Compose for MySQL, Spring Boot API and Nginx-hosted frontend.

## Requirements

- Docker Desktop (Windows/macOS) or Docker Engine + Docker Compose plugin (Linux).
- A Google Cloud project only if Google Sign-In is required.
- For local development without Docker frontend: Node.js 20+ and Java 21; Maven is optional if using Docker for backend.

## 1. Run the whole website locally (recommended)

Open PowerShell in the extracted project folder (the folder containing `docker-compose.yml`).

```powershell
Copy-Item .env.example .env
```

Open `.env` and change at least `JWT_SECRET` and `ADMIN_PASSWORD`. For a local-only demo the default database values are compatible with the original BookNest Docker volume (`DB_USERNAME=root`, `DB_PASSWORD=root`). If this is a completely fresh database, Docker also initializes the `booknest_app` database user.

Start Docker Desktop, then run:

```powershell
docker compose up -d --build
```

Open:

- Website: http://localhost:8088
- API health: http://localhost:8088/api/health

To see logs:

```powershell
docker compose logs -f backend
```

To stop without deleting database data:

```powershell
docker compose down
```

**Do not run `docker compose down -v` unless you intentionally want to delete the MySQL volume and all stored accounts/orders/books.**

Local admin account is created from `ADMIN_EMAIL` and `ADMIN_PASSWORD` in `.env` when the backend starts for the first time. Sign in through the normal email/password form. The role is assigned by the server; a customer cannot become admin by choosing an email containing the word `admin`.

## 2. Enable Google Sign-In

1. Open Google Cloud Console: https://console.cloud.google.com/auth/clients
2. Create/select a Google Cloud project and configure the OAuth consent screen / Google Auth Platform.
3. Create an OAuth Client ID with application type **Web application**.
4. Add your local origin `http://localhost:8088` under **Authorized JavaScript origins**. If you also use Vite directly, add `http://localhost:5173`.
5. Copy the Client ID (the value ending in `.apps.googleusercontent.com`).
6. Put the same Client ID in both `GOOGLE_CLIENT_ID` and `VITE_GOOGLE_CLIENT_ID` in `.env`.
7. Rebuild the containers:

```powershell
docker compose up -d --build
```

The Client ID is public configuration. Never put a Google Client Secret in frontend code. This implementation does not need a Client Secret for the ID-token flow.

For production, add the exact HTTPS domain (for example `https://booknest.example.com`) to Authorized JavaScript origins and use the same Client ID in the production environment. Google OAuth consent-screen publishing/testing status and any required verification are managed in Google Cloud Console.

## 3. Run frontend and backend separately (development)

Start MySQL and backend with Docker, then use Vite locally:

```powershell
docker compose up -d mysql backend
npm ci
npm run dev
```

For this mode, set `VITE_API_URL=http://localhost:8080/api` and `VITE_GOOGLE_CLIENT_ID=<your-client-id>` in `.env`, and include `http://localhost:5173` in `CORS_ALLOWED_ORIGINS`. Open http://localhost:5173.

## 4. Deploy so other people can use it

The project is containerized, but public deployment still requires infrastructure you own/control:

1. Obtain a Linux VPS or a Docker-capable hosting service, a domain name, and a TLS certificate/reverse proxy.
2. Upload the project source (do not upload `.env`, database dumps, or credentials to a public Git repository).
3. Create a production `.env` on the server. Generate a long random `JWT_SECRET`, a unique admin password, and strong MySQL passwords. Set `ADMIN_EMAIL`, `ADMIN_PASSWORD`, `GOOGLE_CLIENT_ID`, `VITE_GOOGLE_CLIENT_ID`, and `CORS_ALLOWED_ORIGINS=https://your-domain.example`.
4. For a new production database, set `DB_USERNAME=booknest_app`, `DB_PASSWORD` to the value of `MYSQL_PASSWORD`, `MYSQL_USER=booknest_app`, and a strong `MYSQL_PASSWORD`; use a strong `MYSQL_ROOT_PASSWORD`. The MySQL image creates this limited database user on first initialization. Keep the database port private; this Compose file does not publish MySQL to the Internet.
5. Set `DOMAIN=your-domain.example`, `WEB_BIND=127.0.0.1`, and `CORS_ALLOWED_ORIGINS=https://your-domain.example` in production `.env`. Point the domain DNS A/AAAA record to the VPS public IP and allow inbound TCP 80/443 in the firewall.
6. Start the production stack (Caddy obtains and renews the HTTPS certificate automatically):

```bash
docker compose --profile production up -d --build
```

7. Do not expose the API or MySQL ports publicly; the frontend Nginx proxies `/api` internally to Spring Boot. Caddy is the only public entry point.
8. Add `https://your-domain.example` as an authorized JavaScript origin in Google Cloud. Rebuild the frontend and restart the backend after changing environment variables.
9. Test customer registration, Google login, product listing, order creation, admin login, and order status updates. Configure automated database backups and monitor logs before inviting real customers.

**Important production limitations to resolve before accepting real payments/orders:** the checkout currently supports cash on delivery as an order method; bank transfer is explicitly a demo choice and no payment gateway is integrated. Product cover images use externally hosted image URLs. Shipping, tax/invoice, email notifications, refunds, privacy/terms pages, rate limiting, operational backups, and a production monitoring plan need business-specific setup. Do not advertise card/bank payment as working until a payment provider is integrated and tested.

## API overview

- `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/google`
- `GET /api/books`, `GET /api/books/{id}`
- `POST /api/orders`, `GET /api/orders/me`
- Admin role: `GET/POST /api/admin/books`, `PUT/DELETE /api/admin/books/{id}`, `GET /api/admin/orders`, `PATCH /api/admin/orders/{id}/status`, `GET /api/admin/customers`

All admin endpoints require a valid BookNest JWT for a user with the `ADMIN` role.

## Current UI/API boundary

The Admin screen already exists and its backend APIs support book create/update/soft-delete, order listing/status changes and customer listing. The existing Admin screen's book/customer tables are still primarily display-oriented; the REST endpoints can be used by an admin client, but a complete polished CRUD workflow inside the Admin screen is not yet included in this delivery. The customer-facing checkout also does not integrate a real bank/payment gateway.
