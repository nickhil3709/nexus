# Nexus frontend

A small Angular app for the Nexus backend: submit a payment, list payments, and watch a payment's status.

## Run it

You need Node.js 24.15 or newer (22.22.3 or newer in the 22 line also works). Check with `node -v`.

```bash
cd frontend
npm install
npm start
```

Then open http://localhost:4200. The backend must be running on http://localhost:8080 and must allow
requests from http://localhost:4200 (CORS), including the `X-Source-System` and `Content-Type` headers.

Run the tests with `npm test`.

## Where things are

| File                                  | What it does                                                       |
| ------------------------------------- | ------------------------------------------------------------------ |
| `src/app/app.routes.ts`               | Which address shows which page                                     |
| `src/app/payments/payment.service.ts` | All calls to the backend                                           |
| `src/app/payments/payment.models.ts`  | TypeScript types for the backend's JSON                            |
| `src/app/payment-form/`               | The page that submits a payment                                    |
| `src/app/payment-list/`               | The page that lists payments                                       |
| `src/app/payment-details/`            | The page that shows one payment and checks its status every second |
| `src/styles.css`                      | The styling                                                        |
