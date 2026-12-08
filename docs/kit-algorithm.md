# How the kit recommendation works (in plain words)

The survey asks about a trip. The engine then picks products from the catalog. This page is the short
version. The full rules, with every weight, are in the README ("How the kit engine scores"). The two
worked examples below are checked by a test (`KitAlgorithmDocTest`): if the engine changes, that test
fails until this page is updated.

## The idea

Imagine a shop assistant packing a bag:

1. **Throw out what clearly doesn't fit** the trip (a winter coat for a summer trip).
2. **Give points** to everything left, for each way it fits the customer's answers.
3. **Decide how many things fit** the trip (longer trip, more items).
4. **Pack in order of importance**: what the customer asked for first, then a few related extras.

## 1. What gets thrown out

Three answers can rule a product out: **destination, season and party** (solo, couple, group...).
A product can be tagged with values for each of them:

| The product's tags | What happens |
|---|---|
| Includes the customer's answer | **+2** points |
| Empty, "All", or every value the catalog uses | **+0.5** points (allowed, but it says nothing) |
| Tagged, but not with the customer's answer | **Thrown out** |

## 2. How points are given

| The product... | Points |
|---|---|
| fits the destination, season, party | +2 each (or +0.5 each when untagged) |
| is in a **kit the customer picked** | **+5**, then +1.5 for each extra matching kit, **at most +8** |
| matches an **activity** the customer picked | **+3** each, **at most +6** |
| suits the customer's transport | +1.5 |
| suits the trip length | +1.5 |
| suits the traveler type (gender) | +1.5 |
| is marked "popular" | +0.8 |
| is marked "tested" | +0.5 |

Two special cases:

- **"Essentials Kit" never counts on its own.** It is the broadest kit, so a product must match one of
  the customer's *other* kits first.
- **A product that earned nothing is not packed at all**, even if there is room. The kit comes back
  shorter instead of being padded.

## 3. How many items

| Trip length | Items |
|---|---|
| day | 10 |
| short | 14 |
| medium | 20 |
| long | 26 |

Bigger groups add a few (up to +4). The result is always between 10 and 30. No product category
(clothing, electronics...) may take more than `max(3, items / 5)` places.

## 4. Packing order

1. **One item for each kit the customer picked**, best first, so every picked kit is represented.
2. **More of the requested kits**, highest score first.
3. **A few related extras** (matched an activity or destination but were not in a picked kit). They are
   limited to about 40% of the finished kit, with at least 2 allowed.

Requested items are listed first.

## Why was this item picked? (and what was left out)

Every picked item carries a `score` and a list of `reasons`; the reasons add up to the score.

Admins can try any trip without buying anything: `POST /admin/survey/explain` with the survey answers
(needs the `BASIC_READ` permission; it changes nothing). It returns the kit and every other product, grouped
by why it is not in it:

| Group | Meaning |
|---|---|
| `excluded` | Ruled out by destination, season or party; the reason says which |
| `nothingMatched` | Allowed, but matched none of the answers |
| `noRoom` | Earned points but did not fit (kit full, category limit or related-items limit) |
| `neverRecommendable` | Has no tag that could match any trip: a tagging gap to fix |

`catalogBuiltAt` shows how old the cached catalog is. If a product you just edited is missing, refresh it
first (`POST /admin/catalog/refresh`).

## Worked example 1: a rain jacket

Rain Jacket: category *Clothing*, kits *Weather Kit* and *Activity Gear Kit*, activities *Hiking* and
*Sightseeing*, seasons *Rainy*, destinations *Mountain* and *City*, marked popular and tested.

The customer: destination *Mountain*, season *Rainy*, party *Solo*, activity *Hiking*, kit *Weather Kit*.

The rest of the catalog also has Beach products. That matters: a product tagged with *every* destination
the catalog uses counts as "All" and would earn only +0.5, so the jacket's two destinations are a real match
only because Beach exists too.

| Reason | Points |
|---|---|
| Matches your destination | +2.0 |
| Matches your season | +2.0 |
| Suits any travel party (untagged) | +0.5 |
| Matches 1 of your activities | +3.0 |
| In a kit you picked | +5.0 |
| Popular with shoppers | +0.8 |
| Tested by the team | +0.5 |
| **Score** | **13.8** |

## Worked example 2: why a sandal is left out

Beach Sandals are tagged only for the season *Summer*. For a *Rainy* trip they are **thrown out** at
step 1, and "Try a trip" lists them under `excluded` with the reason "tagged only for season [Summer],
the trip is Rainy". Their score is never calculated: no amount of other matches can bring back a
product that is ruled out.
