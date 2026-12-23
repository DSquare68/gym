# HomeForge plugin template (memo)

Basic idea every HomeForge plugin follows. Copy this file into a new plugin repo, fill in the
`<...>` parts, and use the prompt at the bottom to start an AI coding session.

## Project locations

| Part                     | Path                                                |
|--------------------------|-----------------------------------------------------|
| Android app (client)     | `/home/workspace/DSquare HOME/Home Android`         |
| Base app (platform)      | `/home/opensource/workspace/Java/homeforge`         |
| Plugin SPI               | `/home/opensource/workspace/Java/homeforge-api`     |
| Plugin archetype/starter | `/home/opensource/workspace/Java/homeforge-plugin-archetype`, `homeforge-plugin-starter-parent` |
| This plugin              | `/home/opensource/workspace/Java/<plugin>`          |

## The idea in one paragraph

A plugin is a PF4J jar loaded by HomeForge. It owns its own DB schema, its Vaadin views (web),
and its server logic. It does **not** ship Android code. Instead it describes its mobile screens as
**SDUI JSON** (server-driven UI): a tree of components from a small fixed vocabulary. The Android
app has one generic renderer for that vocabulary, so a new plugin shows up on the phone without an
app release. The same screen JSON can be rendered by a generic Vaadin component for web insert.

## What a plugin provides

1. `HubPlugin` implementation: metadata (id, name, version, path, schema), lifecycle, Vaadin routes, dashboard widget.
2. Entities + repositories in its own schema (`<plugin>_schema`). Never touch HomeForge tables directly; use `HubApi`.
3. **SDUI screens** (`SduiProvider`, see below): `screens()` returns the screen ids and the entry screen.
   `screen(id, context)` returns the JSON tree, prefilled with data when needed.
4. **Actions**: `action(actionId, uuid, values)` validates and saves a submitted screen.
   The UUID comes from the phone and makes retries safe (same UUID twice = no-op).
5. **Options**: `options(source, query)` for autocomplete / select lists (e.g. exercise names).

## SDUI vocabulary (shared by all plugins)

Derived from the beta Gym layouts. Keep it small; adding a type means updating the Android renderer.

| SDUI type      | Android widget (beta equivalent)                      |
|----------------|-------------------------------------------------------|
| `screen`       | Activity/Fragment root, title, toolbar actions         |
| `tiles`        | grid of ImageButtons (`activity_gym` menu)             |
| `column`/`row` | LinearLayout vertical/horizontal                       |
| `scroll`       | ScrollView / HorizontalScrollView                      |
| `text`         | TextView                                               |
| `text_input`   | EditText                                               |
| `number_input` | EditText numeric (`et_weight`, `et_repeats`)           |
| `autocomplete` | AutoCompleteTextView with `optionsSource`, `allowNew`  |
| `select`       | Spinner with `optionsSource`, `onChange` action        |
| `checkbox`     | CheckBox                                               |
| `date` / `time`| DatePicker / TimePicker (spinner mode)                 |
| `calendar`     | CalendarView (`fragment_show_training`)                |
| `list`         | list of rows from `dataSource` with an item template (`training_tag`) |
| `repeat`       | repeatable group with add/remove buttons (`ExerciseCreate`, `round`) |
| `button`       | Button / ImageButton with an `action`                  |

Common props: `id`, `bind` (path in the submitted values, e.g. `exercises[].series[].reps`),
`label`/`hint`, `required`, `min`/`max`, `visibleWhen`, `default`.
Actions: `navigate(screenId)`, `submit(actionId)`, `reload(screenId, params)` (used by `select.onChange`
to prefill, e.g. pick a scheme -> load its exercises), `back`.

Unknown type on the phone -> render a "please update the app" placeholder, never crash.

## Platform endpoints (HomeForge, token auth)

- `GET  /api/plugins` -> installed plugins with SDUI: id, name, icon, entryScreen
- `GET  /api/plugins/{id}/screens/{screenId}?params` -> screen JSON
- `POST /api/plugins/{id}/actions/{actionId}` -> `{ uuid, occurredAt, values }`; 422 with field errors on validation failure
- `GET  /api/plugins/{id}/options/{source}?q=` -> `[{value,label}]`

## Android side

Generic renderer, offline cache of screen JSON, submits queued in Room and sent by WorkManager.
Per-plugin Activities from the beta stay as references until the plugin's SDUI covers them.

## Prompt skeleton for a new plugin

> You are working on the HomeForge plugin `<plugin>` at `/home/opensource/workspace/Java/<plugin>`.
> Read `docs/PLUGIN_TEMPLATE.md` first; it defines the plugin contract and the SDUI vocabulary.
> Also read the plugin's `CLAUDE.md`.
> Goal: `<what the user logs, e.g. matches, water, mood>`.
> 1. Model the data (entities in `<plugin>_schema`).
> 2. Design the mobile screens as SDUI JSON using only the vocabulary in the template; list them first and wait for my OK.
> 3. Implement `SduiProvider`: screens, actions (with UUID idempotency), options.
> 4. Add a Vaadin view for display.
> Do not add Android code. Do not change `homeforge-api` or `homeforge` without asking. Do not commit.
