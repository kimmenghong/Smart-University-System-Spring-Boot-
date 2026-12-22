# Swagger and Postman

Start the app using the `dev` profile. The current local instance uses http://127.0.0.1:8081.

- Swagger UI: http://127.0.0.1:8081/swagger-ui/index.html
- Live OpenAPI JSON: http://127.0.0.1:8081/v3/api-docs
- Import `AGU-Smart-University.postman_collection.json` into Postman, or import `openapi.json` directly.

These documents cover existing HTTP endpoints: HTML pages, form submissions, JSON responses, exports and downloads. Adding documentation does not convert MVC endpoints into JSON REST APIs. Existing validation, role restrictions and record ownership rules apply.

## Postman

1. In the imported collection's Variables tab, set `baseUrl`, `username` and `password` locally. No credentials are shipped in these files.
2. Keep the Postman cookie jar enabled. Run the first three requests in `00 Authentication` in order: get CSRF token, login, refresh CSRF token. The token helpers save `csrfToken` automatically; Postman retains the session cookie.
3. Choose a request in the controller folders. Replace example IDs and complete required form values for your database. Generated examples are placeholders, not guaranteed valid business records. Optional query fields start disabled.
4. POST actions use `X-CSRF-TOKEN`. Refresh the CSRF token after logging in or out. Use separate sessions or log out before switching roles.

Login returns a redirect; inspect the final page or redirect location to distinguish success from invalid credentials. A 200 HTML login page alone does not prove login succeeded. Disable automatic redirects in Postman when inspecting 302 responses.

Do not run the entire collection against real data: it includes creates, updates, deletes, grade publication, and mail-triggering operations. Requests were documented without executing those actions.

## Swagger UI authentication

Sign in at `/login` in the same browser, then open Swagger UI. Cookies are sent automatically for this same-origin UI; the cookie cannot be set through the Authorize dialog. In the browser console on this origin, run:

```javascript
fetch('/api/docs/csrf').then(r => r.json()).then(csrf => localStorage.setItem('aguCsrfToken', csrf.token));
```

Swagger UI reads that value into `X-CSRF-TOKEN` for Try it out. Refresh the token after each login/logout. Use valid form values and IDs when executing mutations.

## Regenerate

With the dev application running:

```sh
python3 scripts/export-postman.py http://127.0.0.1:8081
```

This reads OpenAPI and regenerates both checked-in JSON files without calling business endpoints. Swagger and OpenAPI are enabled in `dev` and disabled by default in other profiles. The CSRF helper exists only in `dev`; CSRF protection remains enabled throughout the application.
