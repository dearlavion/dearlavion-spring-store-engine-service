# dearlavion-spring-store-engine-service

Spring Boot (Java 21) backend for the **Travel Besty** storefront: the packing-list survey and kit
recommendations, the product catalog, cart/checkout and orders, saved kits and travel plans, the
admin dashboard, and the **master data** option lists behind the survey (destinations, seasons,
activities ...). It began as a like-for-like port of the NestJS `dearlavion-store-engine` and has
since grown past it: permission-based admin access, the explained kit engine, travel plans and master
data are new here.

Runs on port **4010**. The homelab deployment of the Travel Besty UI uses this service. The UI's
`environment.dev.ts` still points to `:4000` (the old NestJS service); change its `apiUrl` and
`masterDataUrl` to `http://localhost:4010` to use this service locally. Switching `payment-service`
over (`STORE_ENGINE_URL`) is a separate step.

## Auth (delegates to auth-service, doesn't decode JWTs locally)

Bearer tokens are verified against auth-service's `POST /auth/verify`
(`AuthClientService` + `AuthenticationFilter`), which returns
`{ valid, username, email, userId, activeProfile, customer }`.

- **Admin** is role-based: `activeProfile` ∈ `{ADMIN, STAFF}` grants `/admin/**`. A
  username never grants admin by itself.
- **Admin permissions** come from `/auth/verify`'s `permissions` list and apply to `/admin/**` by
  request method:

  | Method | Permission |
  |---|---|
  | `GET`, `HEAD` | `BASIC_READ` |
  | `POST` (including actions such as the catalog cache refresh), `PUT`, `PATCH` | `BASIC_UPDATE` |
  | `DELETE` | `BASIC_DELETE` |

  A missing permission gives **403**. Only admins get permissions: a `USER` is refused whatever the
  list says. Allowlisted usernames get all three, and so does an admin when the auth-service sends no
  list at all (an older version). An empty list grants nothing.
- **Master data** follows the same rules: its lists are readable without a token, and changing a list
  or the collection registry needs the permission for the request method, like any other `/admin/**` route.
- **Tenant isolation**: tokens whose `customer` claim differs from `EXPECTED_CUSTOMER` are rejected.
  Required outside the `mock`/`test` profiles — startup fails if it's blank there (F-03/R-03).
- No token on a route that needs one → **403**; a present-but-invalid token → **401** — this
  distinction is easy to get backwards in a fresh Spring Security filter chain and is covered by
  integration tests.

## Endpoints

Public routes need no token; "user" routes need any logged-in user; `/admin/**` needs an admin with the
permission for the method (see Auth). Swagger UI lists every route.

| Module | Public | Authenticated (user) | Admin |
| --- | --- | --- | --- |
| Products | `GET /products`, `/products/{id}` | — | `/admin/products/**` |
| Product items | `GET /product-items` | — | `/admin/product-items/**` |
| Categories | `GET /categories` | — | `/admin/categories/**` |
| Kit settings (survey order and sections) | `GET /kit-settings` | — | `PUT /admin/kit-settings`, `/admin/kit-settings/{context}` |
| **Master data** | `GET /destinations`, `/seasons`, `/parties`, `/transportation-modes`, `/activities`, `/kit-categories`, `/durations`, `/genders`, `/product-categories`, `/collections`, `/collections/{key}/items` | — | `/admin/{list}/**`, `/admin/collections/**` |
| Survey | `POST /survey/recommendations` | `/surveys` (save/list/delete) | `POST /admin/survey/explain` ("try a trip"; needs `read`, changes nothing) |
| Cart | — | `/cart/**` | — |
| Orders | — | `/orders/**` (place, list, cancel, payment-pending) | `/admin/orders/**` (fulfillment) |
| Shipping details | — | `/shipping-details` | — |
| Popular kits | `GET /popular-kits/**` | — | `/admin/popular-kits/**` |
| Store settings / exchange rates | `GET /store-settings`, `/exchange-rates` | — | `/admin/store-settings`, `/admin/exchange-rates` |
| Profile | — | `/profile` | — |
| Saved kits | — | `/kits/**` | — |
| Travel plans (itineraries) | — | `/travel-plans/**` | — |
| Stats | `GET /stats/top-selling` | — | `/admin/stats/product-items` |
| Newsletter | `POST /newsletter/subscribe` | — | — |
| Media | — | — | `POST /admin/media/upload-url`, `/admin/media/drive/upload` |
| Catalog cache | — | — | `GET /admin/catalog/status`, `POST /admin/catalog/refresh`, `PUT /admin/catalog/settings` |
| Health | `GET /health` | — | — |

## Data model

MongoDB collections, grouped by module:

| Module | Collections |
| --- | --- |
| Shop | `products`, `product_items`, `categories`, `carts`, `orders`, `shipping_details`, `popular_kits`, `newsletter_subscribers`, `user_profiles` |
| Kits and planning | `saved_surveys`, `saved_kits`, `travel_plans`, `kit_settings` |
| Settings | `store_settings` (singleton documents: free-shipping minimum, exchange rates, image upload and catalog cache settings) |
| Master data (all prefixed `master_`) | `master_collections` (the registry), `master_destinations`, `master_seasons`, `master_parties`, `master_transportation_modes`, `master_activities`, `master_kit_categories`, `master_durations`, `master_genders`, `master_product_categories`, plus one per admin-created list (`fabricType` becomes `master_fabric_type`) |

`Product` and `SavedKit` use a slugified-name string `_id` (not an auto-generated ObjectId), as in the
NestJS service.

The product-item public listing (`GET /product-items`) runs the same `$lookup`/`$facet` discount
computation as the NestJS service, ported as literal BSON aggregation stages rather than re-derived
with Spring Data's fluent DSL, specifically to avoid behavioral drift.

## Master data (`masterdata` package)

The option lists the survey and product tagging are built from. They used to be a separate service
(`dearlavion-spring-master-data-service`) and now live here, in the `com.dearlavion.storeengine.masterdata`
package, in this service's database. The routes and JSON shapes are unchanged, so a client only needs to
point its `masterDataUrl` at this service.

- **Nine built-in lists**: `destination`, `season`, `party`, `transportation`, `activity`, `kitCategory`,
  `duration`, `gender`, `productCategory`. Each has its own Mongo collection and pair of controllers.
  They can be renamed but not deleted, because the survey and the kit engine refer to their keys.
  `duration` is fixed at four values (`day`, `short`, `medium`, `long`); adding or deleting one returns 409.
- **Admin-created lists**: `POST /admin/collections` registers a new list at run time. Its values live in
  their own Mongo collection (`fabricType` becomes `master_fabric_type`).
- **Product category vs kit category**: product category is what a product *is* (one per product, drives
  the shop); kit category is what it is *packed in* (several per product, drives the survey and the kit
  engine's biggest boost).
- **Registry**: `GET /collections` lists every list with its `path`; a client reads `/{path}` and writes
  `/admin/{path}`. On every start the service inserts any missing built-in registry row. It never changes
  an existing row, so a renamed label survives restarts.
- **Indexes**: each list gets a unique index on `value` at startup (this service otherwise runs with
  automatic index creation off), so adding a duplicate returns 409.
- **Seeding**: on by default. `MASTER_DATA_SEED_WHEN_EMPTY` (set it to `false` to turn it off) fills each list that has **no values at
  all**, once, at startup; a list that already has values is never touched. This replaces the old
  service's overwrite seeder, which reverted admin edits.
- **Moving existing data**: a deployment that used the old service holds its lists in that service's
  database, under unprefixed names (`destinations`, `collections`, ...). They are not copied automatically:
  either copy those collections into this service's database **renaming each with the `master_` prefix**,
  or start empty and use the seeding switch above.
- The survey question order and each question's required/optional settings are **Kit settings**
  (`/kit-settings`), not master data: they say how the survey asks, the lists say what the options are.

## How the kit engine scores (KitEngine)

A shorter, plain-language version with worked examples is in [docs/kit-algorithm.md](docs/kit-algorithm.md).

Deterministic and hand-checkable: no randomness, no catalog-dependent weights. The same answers
against the same catalog always produce the same kit, and you can work out any product's score with
the table below.

### Step 1 — hard filters (in or out)

Destination, season and party are tri-state. A product tagged for *other* values is **excluded
outright**, not merely down-ranked — a swimsuit has no place in a winter mountain kit.

| Product's tags on that axis | Result |
| --- | --- |
| empty, contains `All`, **or lists every value the catalog uses** | +0.5 (`AXIS_ALL`) — eligible but dampened |
| contains the shopper's answer | +2 (`AXIS_MATCH`) |
| tagged, but not with this answer | **excluded** |

The "lists every value" case matters: `[Beach, Mountain, City]` claims exactly what `All` claims,
but scored naively it would earn 2 where the honest `All` earns 0.5 — paying four times more for
the same non-claim. Exhaustive tagging doesn't outrank honesty.

### Step 2 — soft boosts (ranking only, never exclude)

An untagged product suits everything, so tagging can only ever lift a product.

| Signal | Weight |
| --- | --- |
| Activities | **+3 per overlapping activity, capped at +6** — capped for the same reason kit category is: a product tagged into many activities shouldn't win on breadth of tagging alone |
| Kit categories | **+5** first match, **+1.5** each further match, **capped at +8** (so 1 = 5, 2 = 6.5, 3+ = 8) |
| Transportation, trip length, gender | **+1.5 each** (`TRIP_SIGNAL_WEIGHT`) — attributes of the trip, not something the shopper asked to prioritise. Trip length matches on Duration's stable `code`, not its label |
| Popular | +0.8 |
| Field-tested | +0.5 |

There are no hidden nudges. Earlier versions matched words in product *names* — `laundry|packing|cube`
for long trips, `group|shared|family` for groups — which was invisible in the admin UI and broke on
a rename. Those axes are now real tags (`durations`, `parties`), so a product that belongs on a long
trip should say so with `durations: [medium, long]` and be scored like anything else.

**`Essentials Kit` never earns a place on its own.** It's the broadest bucket in the catalog, so a
product has to match one of the shopper's *other* picked kits first — this then adds to that. A
laundry bag tagged `[Essentials Kit, Laundry Kit]` is packed when Laundry was asked for, not merely
because Essentials was ticked alongside six other things.

| Product's kits | Shopper picks | Boost |
| --- | --- | --- |
| `[Essentials Kit, Laundry Kit]` | `[Essentials Kit, Weather Kit]` | **0** — only the baseline matched |
| `[Essentials Kit, Laundry Kit]` | `[Essentials Kit, Laundry Kit]` | **6.5** — Laundry, plus the baseline |
| `[Laundry Kit]` | `[Laundry Kit]` | **5** — one match |
| `[Essentials Kit]` | anything | **0** — the baseline is never enough alone |

### Step 3 — selection

**A product that earned nothing in step 2 is not recommended at all.** Neutral on all three axis
tags and no activity, kit-category, transport, trip-length or gender hit means it fits this trip no
better than any other — and being untagged, or tagged for something the shopper didn't ask for, is
not a reason to pack it. The kit comes back shorter rather than padded.

Everything that survives is then split into two tiers, because a single additive score let an
incidental tag outbid an explicit request — a swimsuit matching the selected activity outscored the
toiletry kit the shopper actually asked for. No weight tuning fixes that reliably; separating demand
from relevance does.

| Tier | Definition |
| --- | --- |
| **Requested** | Matches at least one *non-baseline* kit category the shopper picked — i.e. exactly when the kit-category boost is non-zero |
| **Related** | Earned something (an activity, destination or season match) but isn't in a kit they asked for |

Kit size comes from trip length (`day` 10, `short` 14, `medium` 20, `long` 26), widened for larger
parties, clamped to 10–30 — a ceiling, not a quota. Slots fill in three passes:

1. **Breadth** — the best still-available *requested* item for each kit the shopper picked, so the
   kit spans what they asked for. Keyed on kit category rather than the shop's product category: a
   shopper asking for a Toiletry Kit shouldn't be guaranteed one of every department, which used to
   hand a slot to the only Beauty & Grooming product however weakly it fitted.
2. **Depth** — the rest of the requested tier, highest score first.
3. **Round it out** — related items, held to a minority of the finished kit.

**The related tier is capped as a share of the kit as built, not of the target size.** Target comes
from trip length, so on a long trip it's 26 whether the shopper asked for one kit or six; measured
against that, the related tier had a budget it could never exhaust and a one-kit survey still came
back two-thirds full of things nobody asked for. Measured against what was actually requested, the
kit scales with demand:

| Requested items found | Related allowed | Finished kit |
| --- | --- | --- |
| 12 | 8 | 20 (60% requested) |
| 5 | 3 | 8 |
| 1 | 2 (`MIN_RELATED` floor) | 3 |
| 0 — nothing picked, or nothing matched | fills the whole target | up to 26 |

The floor exists because a strict share starves the narrow cases: one requested item earns a budget
of zero, so asking for a thinly-stocked kit returned a kit of one. Related items must not
*dominate*; they aren't forbidden. That last row matters too — kit category is Optional in Kit
Settings, and with nothing requested there's nothing for the related tier to be a minority of.

**No product category may exceed `max(3, target / 5)` slots** (10 → 3, 26 → 5), so a kit can't come
back as five near-identical travel accessories. It scales with kit size rather than binding hard on
the long trips that legitimately want more of everything.

Output order is requested items first, then related, each block by score — a flat score sort buried
what the shopper asked for among the extras, which reads as not having listened.

### Why each pick (`score` and `reasons`)

Every recommended item comes back with its `score` and a list of `reasons`: short sentences with the
points each added ("Matches your destination" +2, "In a kit you picked" +5 ...). They are built next to
the arithmetic in `KitEngine.score()` and always sum to the score, so the explanation cannot drift from
the ranking. Axis lines appear even when neutral ("Suits any season" +0.5) so that the sum is exact.

### Worked example

**Rain Jacket** — category *Clothing*; kit categories *Weather Kit, Activity Gear Kit*; activities
*Hiking, Sightseeing*; seasons *Rainy*; destinations *Mountain, City*.

Shopper answers: destination *Mountain*, season *Rainy*, party *Solo*, activities *[Hiking]*,
transport *Car*, kits *[Weather Kit, Essentials Kit]*.

```
destination  Mountain is tagged                     +2.0
season       Rainy is tagged                        +2.0
party        untagged -> neutral                    +0.5
activities   Hiking overlaps (1 x 3)                +3.0
kit category Weather Kit matches; the jacket
             isn't tagged Essentials -> 1 match     +5.0
transport    Car not listed                          0.0
popular/tested (say both)                           +1.3
                                                   ------
                                                    13.8
```

Add *Activity Gear Kit* to the shopper's picks and the kit-category term becomes 6.5 (two matches),
not 10 — that's the diminishing return. Essentials Kit is in this shopper's picks and does count
here (it isn't their only choice), but the Rain Jacket isn't tagged with it, so it earns nothing
from it. Had the shopper picked *only* Essentials Kit, every product would score 0 on this axis and
the kit would be decided by destination, season and activities alone.

> `kit-recommendation.ts` in the frontend mirrors this exactly for mock mode. The two must be
> changed together, or mock and real mode will rank differently.

## Known, intentional deviation from the NestJS service

`StatsService.getProductItemPerformance()` has a pre-existing bug in the NestJS source: the sales
aggregation groups by the order line's generic Product slug, but the join then looks up by the
ProductItem's own id — two key spaces that never intersect, so `unitsSold`/`orderCount`/`revenue`
read `0` even for real orders. This was ported **as-is** (not fixed) so this service matches the
NestJS service exactly; see the comment on that method if you're the one who eventually
fixes it upstream.

## Commands

```bash
mvn compile
mvn test                                      # all tests; the Testcontainers integration tests need Docker
mvn test -Dtest='AdminPermissionSecurityTest,MasterData*Test,KitEngineTest'   # no Docker, no database
mvn spring-boot:run                           # dev server on :4010; needs MONGODB_URI
APP_SEED_ENABLED=true mvn spring-boot:run -Dspring-boot.run.profiles=seed   # one-shot: upsert categories and the sample products
```

The seed profile seeds categories and the sample catalog only and **overwrites** matching documents, so it
needs both the profile and `APP_SEED_ENABLED=true`. Master data is seeded separately (see above).

Integration tests start a throwaway `mongo:7` (Testcontainers) and mock `AuthClientService`, so no real
auth service or existing database is used.

## Homelab deployment

**Actions → Homelab DEV → Run workflow** builds `ghcr.io/dearlavion/dearlavion-spring-store-engine-service:homelab`
and asks `dearlavion-homelab` to deploy it. Setup, settings and deploy order are in that repo's
`docs/travel-besty.md`. Admins come from auth roles only, and
the master data lists need `MASTER_DATA_SEED_WHEN_EMPTY=true` on the first deploy against a new database.

## Running locally

`MONGODB_URI` is required: there is **no localhost fallback**, and startup fails if it is missing. Put it in a
gitignored `.env` in the project root (read automatically) or export it. Use a database you can afford to
write to: starting the service creates the master data registry, indexes and the lists' collections in it.

```bash
export MONGODB_URI='mongodb://localhost:27017/dearlavion-store-dev'
export AUTH_SERVER_URL=http://localhost:9081
mvn spring-boot:run -Dspring-boot.run.profiles=mock   # local sandbox: tenant isolation off (F-03/R-03)
```

Outside the `mock` profile, also export `EXPECTED_CUSTOMER=<this store's tenant id>` — startup fails
without it (see Configuration below).

Swagger UI at `/swagger-ui/index.html`.

## Configuration (env vars)

| Var | Default | Notes |
|---|---|---|
| `PORT` | `4010` | |
| `MONGODB_URI` | **required** | No default |
| `AUTH_SERVER_URL` | `http://localhost:9081` | Where `/auth/verify` is called |
| `EXPECTED_CUSTOMER` | **required** outside `mock`/`test` | Reject tokens from other tenants; blank fails startup outside the `mock`/`test` profiles (F-03/R-03) |
| `FRONTEND_ORIGIN` | `http://localhost:4200` | CORS |
| `CATALOG_CACHE_ENABLED` | `true` | Keep the active catalog in memory for surveys; refresh with `POST /admin/catalog/refresh` |
| `MASTER_DATA_SEED_WHEN_EMPTY` | `true` | Fill master data lists that have no values (see above); `false` turns it off |
| `NOTIFICATION_SERVICE_URL` | `http://localhost:8083` | Newsletter "thanks" email |
| `INTERNAL_API_KEY` | a public dev key | Must match the notification service; set your own outside local dev |
| `MEDIA_SERVICE_URL` | `http://localhost:8085` | Upload-URL broker for admin photos |

Health at `/health`.

## Tests

Unit tests need no database: the kit engine (including that reasons add up to the score), the admin
permission rules, the master data routes' security and its seeder. The Testcontainers integration tests
(`*IntegrationTest`) cover catalog CRUD, the aggregation pipeline, cart, the order lifecycle and the
admin modules, and need Docker. The master data package itself is covered by the security and seeder
tests only; its CRUD has no integration test yet.

