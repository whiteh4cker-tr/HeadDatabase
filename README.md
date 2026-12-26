# HeadDatabase

A Paper / Folia plugin for browsing and giving player heads: a paginated
inventory GUI with **94,732 custom heads** across 10 categories, search,
featured tags, online-player heads, custom categories and an optional
economy — backed by an **offline H2 database**, so the running plugin
never touches the web.

## Installation

1. Drop the jar into your server's `plugins/` folder.
2. Start (or restart) the server. On first enable the plugin imports the
   bundled seed into `plugins/HeadDatabase/heads.mv.db` and generates
   `config.yml` and `messages.yml`.
3. Edit the generated config if needed, then `/hdb reload`.

## Features

- **Main menu GUI** — category icons, featured-tag shortcuts, info,
  suggest and search items, page navigation.
- **10 head categories** — `alphabet`, `animals`, `blocks`, `decoration`,
  `food_drinks`, `humans`, `humanoid`, `miscellaneous`, `monsters`,
  `plants` — plus `online_players` and `custom`–`custom5`.
- **Search** — by name or tag, case-insensitive, from the GUI or
  `/hdb search <input>` (chat input when `use-chat-search` is on).
- **Featured tags** — date-windowed shortcuts (e.g. Halloween, Christmas,
  Winter) that open a search for their term. Controlled by
  `featured-tags` in `config.yml`.
- **Custom categories** — define your own heads in `config.yml` with
  `base64`, `uuid:`, `vanilla:`, `personal_head` or `id:` entries.
- **Economy** (off by default) — `currency` (Vault), `item` or
  `playerpoints`, with per-category prices and `/playerhead` pricing.
- **Folia support** — `folia-supported: true`; all player/GUI work runs
  on entity schedulers, the invalid-head sweep on the global scheduler.

## Commands

| Command | Permission | Description |
|---|---|---|
| `/headdb`, `/hdb`, `/heads` | `headdb.open` | Open the main menu |
| `/hdb info`, `/hdb i` | `headdb.open` | Plugin info and loaded head count |
| `/hdb search`, `/hdb s [input]` | `headdb.open` | Search GUI / chat search |
| `/hdb reload`, `/hdb r` | `headdb.admin` | Reload config and database |
| `/hdb random <player> <category>` | `headdb.admin` | Give a random head from a category |
| `/hdb open [player] <category/search>` | `headdb.admin` | Open a category or search for a player |
| `/hdb give <id> [amount] [player]` | `headdb.admin` | Give a head by ID (amount defaults to 1) |
| `/hdb base64` | `headdb.admin` | Print the `textures` value of the held head |
| `/playerhead`, `/phead`, `/playerh [name]` | `headdb.phead` | Give a player's head (resolved live via Mojang) |

## Permissions

| Permission | Default | Description |
|---|---|---|
| `headdb.open` | true | Open the main menu and search |
| `headdb.phead` | true | Use `/playerhead` |
| `headdb.admin` | op | Admin commands (`reload`, `random`, `open`, `give`, `base64`) |
| `headdb.category.<category>` / `headdb.category.*` | true | View a category |
| `headdb.allow.buy.<category>` / `headdb.allow.buy.*` | true | Buy heads in a category |
| `headdb.free.<category>` / `headdb.free.*` | false | Free heads in a category |
| `headdb.online.hide` | false | Hide yourself from `online_players` |
| `headdb.admin.showid` | op | Show head IDs in lore |
| `headdb.admin.disabled` | op | See disabled categories |
| `headdb.admin.nocooldown` | op | Bypass the give cooldown |

## Configuration

`plugins/HeadDatabase/config.yml` (generated on first run) controls:

- **Menu** — category icon head IDs (`<category>-id`, `0` = first head of
  the category), slots, arrow navigation, info/suggest/search items.
- **Behaviour** — `cooldown-heads`, `drop-overflow-heads`,
  `keep-category`, `use-chat-search`, `return-name-on-pickup`,
  `remove-invalid-heads` (60 s sweep of invalid heads).
- **Database edits** — `disabled-heads` (`TAG:`, `ID:` or exact name),
  `disabled-categories`, `rename-heads`.
- **Economy** — `Economy-Enabled`, `Economy-Type`
  (`currency` / `item` / `playerpoints`), item matching
  (`Economy-Item`, `Economy-ItemName`, `Economy-ItemLore`,
  `Economy-CustomModelData`), per-category prices and `phead-price`.
- **Custom categories** — `custom`–`custom5`, e.g.

  ```yaml
  custom:
    My Head: "eyJ0ZXh0dXJlcyI6..."
    Named;[250]: "uuid:123e4567-e89b-12d3-a456-426614174000"
    Creeper: "vanilla:creeper"
    Me: "personal_head"
    Existing: "id:42"
  ```

`messages.yml` holds all display text (en_US).

## How the data works

The seed (`heads-seed.sql`, bundled inside the jar) is imported once on
first enable into an embedded H2 file (`heads.mv.db`) and loaded into an
in-memory index for GUI/search. Later enables reuse the existing
database; `/hdb reload` re-reads config and rebuilds the index.
IDs are stable and keyed by head `uuid`. The plugin itself makes no
network calls at runtime.

## Head textures

Head textures are Mojang's (`textures.minecraft.net`) and are fetched by clients, not bundled here.

## Developer API

`tr.alperendemir.headDatabase.api.HeadDatabaseAPI`:

- `getHeadById(int)` → `Optional<Head>`
- `getHeadsByCategory(String)` → `List<Head>`
- `searchHeads(String)` → `List<Head>`
- `createHeadItemStack(Head)` → `ItemStack`
- `getHeadCount()` → `int`

## Building from source

```bash
./gradlew test          # unit tests
./gradlew shadowJar     # the jar lands in build/libs/
```
