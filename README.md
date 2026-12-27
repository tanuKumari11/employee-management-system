# Role Flow

An employee management system built like an office ID card: tap in, move your tasks, and get paid for the days you worked. Admin, HR and employees each see only what their role allows.

**Java 21 · Spring Boot 3 · Spring Security · JWT · Hibernate · MySQL · JUnit 5 · Docker · GitHub Actions · Next.js**

![The login page with three ID cards](docs/login.png)
![The admin's page for today](docs/dashboard.png)

## What it does

| Part | Details |
|---|---|
| Attendance | One tap checks in, the next one checks out. A database rule allows one record per person per day. |
| Payroll | Net salary = monthly salary / 30 × days present. Running a month again corrects the slips and never pays twice. |
| Payslips | PDF for every slip. Employees can only download their own. |
| Tasks | A board with drag and drop, priorities and late tasks. |
| People | Search, pages, add, edit and remove. HR can manage employees, but not other HR or admins. |
| Login | BCrypt passwords, JWT, and at most 10 tries a minute from one address. |

The card reader is simulated with a button. No real RFID hardware is connected.

## Run it

You need Java 21, Maven and Node 22. No database is needed: without settings it starts with sample data in memory.

```
cd backend
mvn spring-boot:run
```

In a second terminal:

```
cd frontend
npm install
npm run dev
```

Open http://localhost:3000 and pick a card. The API documentation is at http://localhost:8080/swagger-ui.html.

## Settings

| Variable | Meaning |
|---|---|
| `DB_URL`, `DB_USER`, `DB_PASSWORD` | MySQL connection. Empty means an in-memory database. |
| `JWT_SECRET` | At least 32 characters |
| `ADMIN_PASSWORD` | Creates the first admin, `AD001`, in an empty database |
| `DEMO_ENABLED` | `true` **deletes all data at every start** and adds samples |
| `FRONTEND_URL` | The website that may call the API |
| `NEXT_PUBLIC_API_URL` | Used by the frontend to find the API |

## Tests

`mvn verify` in `backend` runs 25 tests. They cover the salary rules, check-in and check-out, roles and the whole API. The API tests run twice, on H2 and on a real MySQL started by Testcontainers (needs Docker). `npm run e2e` in `frontend` clicks through the real website with the real backend. GitHub Actions runs everything for each pull request.

## Design choices

- **Money is `BigDecimal`** and is multiplied before it is divided, so no paise are lost.
- **A payslip keeps a copy of the salary**, so a later raise does not change old slips.
- **Payroll is one transaction**: either everybody gets a slip or nobody does.
- **Removed people stay in the database** as inactive, because old payslips still need them.

## Not included yet

Leave requests, tax and PF, and real card readers.

Guides in Hinglish: [deploy](docs/DEPLOY.md), [understand the code](docs/SEEKHO.md), [add the leave module](docs/LEAVE-MODULE.md).
