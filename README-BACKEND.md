# Solar backend (Member 3 scope) — Spring Boot 3.3 / Java 17

## Run
Set env vars (never commit them), then `mvn spring-boot:run`:
```
DB_URL (optional)  DB_USERNAME  DB_PASSWORD
SALES_PASSWORD     ADMIN_PASSWORD      # required, min 12 chars
APP_BASE_URL       # used in /sitemap.xml, e.g. https://yourdomain
```
Users: `sales` (role SALES) and `admin` (roles ADMIN+SALES). Form login at `/login`; HTTP Basic also works for curl.

## API
| Method | Route | Access |
|---|---|---|
| POST | /api/estimates `{polygon:[{lat,lng}...]}` or `{roofAreaSqm}` (+optional tariffPerKwh, costPerKw) | public |
| GET | /api/estimates/{id} | public |
| POST | /api/leads `{name,email,phone,city,message,estimateId?, website(honeypot, must be empty)}` | public, rate limited |
| GET | /api/leads?q=&stage=&page=&size= | SALES/ADMIN |
| GET | /api/leads/{id}, /api/leads/stats | SALES/ADMIN |
| PATCH (PUT alias) | /api/leads/{id}/stage `{stage}` | SALES/ADMIN, needs CSRF token |
| GET | /api/pages, /api/pages/{slug} | public |
| GET/POST/PUT/DELETE | /api/admin/pages[/{id}] | ADMIN, needs CSRF token |
| GET | /sitemap.xml, /robots.txt | public |

Stages: NEW, CONTACTED, QUALIFIED, PROPOSAL_SENT, WON, LOST.

## Website routes
`/ /about /services /projects /contact /calculator /pages/{slug}` public; `/sales` SALES/ADMIN.
Templates in `src/main/resources/templates` are PLACEHOLDERS. Replace with the real UI, keep the file names.

## Frontend contract
- Calculator: POST polygon to /api/estimates, keep returned `id`, send it as `estimateId` with the lead form.
- Lead form: include a hidden input named `website`, CSS-hidden, tabindex=-1, autocomplete=off.
- /sales JS: read `<meta name="_csrf">` and `<meta name="_csrf_header">` and send them on PATCH.
- Render CMS `page.body` with th:text. Do NOT switch to th:utext without sanitising.

## Known limits
- Rate limit is in-memory, per IP, resets on restart. Behind a proxy set `server.forward-headers-strategy=framework`.
- Default PricingRule values (INR, 400W panels, 5 sun-hours, 0.8 PR, 55000/kW, 8/kWh) are placeholders. Change them before the demo.
- Polygon area is planar shoelace; self-intersecting polygons give wrong areas.
- Roof draw UI (Leaflet) is NOT in this backend.
