# Design

## Prototype

Clickable design prototype (Claude Design canvas):
https://claude.ai/artifact/GTLWozkDryaoSp3WnP5diQ

Screens (phone, 390 × 844):

* **Today** (main page): status banner, plant cards in two sections, "Needs water" and "Doing fine"
* **My plants**: search, Indoor/Outdoor filter, list of all plants
* **Plant details**: water level, watering interval (−/+), AI care plan, health advice, watering history
* **Add a plant**: name, species, indoors/outdoors, room, window direction, distance from the window, notes
* **Profile**: GitHub account, city, language, daily reminder and time, log out
* **Plant card**: reusable card component used on the Today page

The prototype uses example data only.

## Look

* Mobile-first, light, calm "sage" look.
* Fonts: Inter for the interface; Fraunces italic for Latin species names (e.g. *Monstera deliciosa*).
* Bottom navigation: Today, Plants, Add (round "+" button), Profile.
* Touch targets at least 44 × 44 px.

### Colors

| Use                 | Color     |
|---------------------|-----------|
| Page background     | `#EDF3EB` |
| Primary (buttons)   | `#2F7A4F` |
| Text                | `#1F3A2B` |
| Secondary text      | `#4F6B58` |
| Light green (tiles) | `#DCEBD8` |
| Card border (OK)    | `#CFDDCB` |

### Plant status

Every plant card shows its status by background, border, water-level bar, and a text label,
so the status is clear without relying on color alone.

| Status    | Card background | Border    | Bar       | Label example           |
|-----------|-----------------|-----------|-----------|-------------------------|
| Overdue   | `#FCEDE8`       | `#E39A86` | `#C9482D` | "Thirsty · 2 days late" |
| Due today | `#FDF4E2`       | `#E2B866` | `#D9921F` | "Water today"           |
| OK        | `#FFFFFF`       | `#CFDDCB` | `#4F9A6A` | "OK · next Thu"         |

The watering button (droplet) is solid green on thirsty plants and only outlined on plants that are OK.

## Behavior shown in the prototype

* Status banner: "3 plants are thirsty" with a "Water all" button, or "All plants are happy". No streak counter.
* After watering, a card moves from "Needs water" to "Doing fine"; tapping the droplet again undoes it.
* Watering a plant before its due date opens a bottom sheet that asks for a reason
  (see `requirements.md` → 5, "Watering before the due date").
* Outdoor plants show a weather note (e.g. "rain, next Sat") instead of the distance from the window.
