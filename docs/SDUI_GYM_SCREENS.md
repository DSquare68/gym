# Gym SDUI screens (Step 1: mapping, before code)

Source of truth for the vocabulary: `docs/PLUGIN_TEMPLATE.md`. This file maps every beta Gym layout
of the Android app (`Home Android/app/src/main/res/layout/`) onto that vocabulary, names the pattern,
gives the JSON for each Gym screen, and lists what is missing in the platform.

Status: Step 1 reviewed. **Step 2 done:** the SPI is in `homeforge-api` (`com.github.dsquare68.homeforgeapi.sdui`,
plus `HubPlugin#sdui()`), and `gym.create_training` is implemented in `com.github.dsquare68.gym.sdui`
(see 6.3). Other screens: still only designed here.

---

## 1. Beta layout / widget -> SDUI type

Legend: ✅ fits as is, ⚠️ fits with a convention/prop that needs your OK (see section 5), ❌ dropped / out of scope.

### `activity_gym` (GymActivity, menu)

| Beta widget | SDUI | Notes |
|---|---|---|
| root ConstraintLayout | `screen` `gym.home` | ✅ |
| `train_button` ImageButton -> TrainActivity | `tiles` item, `navigate(gym.train)` | ✅ |
| `add_button` -> CreateTrainingActivity | `tiles` item, `navigate(gym.create_training)` | ✅ |
| `shedule_button` -> SheduleActivity | `tiles` item, `navigate(gym.schedule)` | ✅ |
| `progress_button` -> `Process.class` | `tiles` item, `navigate(gym.progress)` | ✅ (beta bug: opens `java.lang.Process`, not `ProgressActivity`) |
| (none in beta) | `tiles` item, `navigate(gym.history)` | new tile: history has no entry point on the phone today |
| bottom HorizontalScrollView with `home` ImageButton | — | ❌ app shell navigation, not plugin content |
| drawables `training`, `add_training`, `plan`, `progress` | tile `icon` | ⚠️ P4: where icons come from |

### `activity_create_training` + `add_training_component_basic` + `serie_add_training` (CreateTrainingActivity, ExerciseCreate, Serie)

| Beta widget | SDUI | Notes |
|---|---|---|
| `scroll_exercise` ScrollView | `scroll` | ✅ |
| `ll_exercises_create_training` with 6 static `ExerciseCreate` | `repeat` `exercises` (`default` = 6 empty items? see 2.3) | ✅ |
| `button_add_another_exercise` | `repeat` add button | ✅ built into `repeat` |
| `ib_delete_serie` (actually deletes the whole exercise) | `repeat` remove button | ✅ |
| `actv_new_exercise_add_training` AutoCompleteTextView, threshold 2 | `autocomplete` `optionsSource: exercises`, `allowNew: true`, `minChars: 2` | ✅ (`minChars` is a renderer hint, ignorable) |
| `exercise_name` TextView (shown instead of the autocomplete when prefilled) | — | ⚠️ see 2.4: keep the autocomplete, prefilled |
| `ll_simple_series`: `et_repeats` + `et_weight` + `ib_advance_exercise` | `row` of `number_input` | ⚠️ see 2.2: simple/extended toggle dropped |
| `ll_extended_series` / `hsv_extended_series` / `ll_extended_series_parent` | `scroll` (horizontal) > `repeat` `series` (horizontal) | ✅ |
| `Serie` = `serie_add_training` (`et_repeats`, `et_weight`) | `repeat` item: `column` of 2 `number_input` | ✅ (beta uses `inputType="text"`; SDUI uses numbers) |
| `button_add_another_series` | `repeat` add button | ✅ |
| `cb_new_schema` CheckBox | `checkbox` `newSchema` | ✅ |
| `spinner_old_schemas` Spinner | `select` `schemaId`, `optionsSource: schemas`, `visibleWhen newSchema=false` | ✅ (beta bug: filled with **exercise** names, and its value is never read) |
| `et_training_name` EditText | `text_input` `name`, `required` | ✅ |
| menu `create_training_menu`: `menu_add_training_schema` -> `addTrainingSchema` | `screen.toolbar` `button` `submit(create_training)` | ✅ |
| menu `menu_add_traning_options` (no handler) | — | ❌ empty in beta |

### `activity_train` + `round` (TrainActivity, RoundUI)

| Beta widget | SDUI | Notes |
|---|---|---|
| `date_training` DatePicker (spinner) | `date` `date`, default today | ✅ |
| `time_training` TimePicker (spinner) | `time` `time`, default now | ✅ |
| `schemas_spinner` + `onItemSelected` -> `refresh()` | `select` `schemaId`, `optionsSource: schemas`, `onChange: reload(gym.train, {schemaId})` | ⚠️ P3: how `reload` passes the picked value and keeps entered values |
| `ll_train_exercises` filled by `refresh()` with `ExerciseCreate` | `repeat` `exercises` with server `default` | ✅ |
| `RoundUI` = `round.xml`: index TextView + weight + reps EditText | `repeat` `series` item: `number_input` weight + reps | ⚠️ P2 index label, P1 per-item hints |
| `setExerciseValuesSchema` (last values as **hint**) | `hint` per series item | ⚠️ P1 |
| `traing_name` EditText (set to scheme name) | `text_input` `name`, default = scheme name | ✅ |
| `fileField` + `parser_file_button`, menu `addTrainingFromFile` (paste text -> parse) | — | ❌ for now (proposal in 2.6) |
| menu `menu_add_training` -> `addTraining` | `screen.toolbar` `button` `submit(log_training)` | ✅ |
| `exercise.xml` (`autoCompleteTextView`, `rounds_container`, `add_round`, `delete_round`) | same as an exercise item: `autocomplete` + `repeat` of rounds | ✅ older variant of the same pattern, not inflated by any current Activity |

### `fragment_show_training` + `fragment_training` + `training_tag` (history)

| Beta widget | SDUI | Notes |
|---|---|---|
| `calendarView` CalendarView | `calendar` `date`, `onChange: reload(gym.history, {date})` | ⚠️ P3, P5 (marked days) |
| ScrollView > LinearLayout (rows) | `list` | ⚠️ P6: `dataSource` has no endpoint; rows come inline |
| `fragment_training` `container_trainings_training` | `list` | ✅ same thing without the calendar |
| `training_tag`: `trainingName`, `Time_of_Training`, `Duration_of_Training` | `list` item template: `row` of 3 `text` | ⚠️ duration: no column stores it (`TrainingRecord` has `TIME_TRAINING` only) -> shown as `—` |

### Others

| Beta layout | SDUI | Notes |
|---|---|---|
| `activity_shedule` (empty ConstraintLayout) | `screen` `gym.schedule` stub | ✅ |
| `activity_progress` (empty) | `screen` `gym.progress` stub | ✅ |
| `fragment_add_training`: big button "add training", spinner of trainings, "modify" button | not used by any Activity | ❌ legacy; its role is covered by `gym.home` tiles + the `select` in `gym.train`. "Modify a scheme" is a future `gym.edit_schema` (= `gym.create_training` prefilled) |

**No beta widget needs a new SDUI type.** What is missing are a few props/conventions (section 5).

---

## 2. The repeated pattern

### 2.1 Exercise block (used by create and train)

Every training screen is the same tree:

```
exercises: repeat (vertical, add/remove)
  └─ exercise: autocomplete (optionsSource: exercises, allowNew)
  └─ series: repeat (horizontal, add/remove)
       └─ reps:   number_input (int, min 1)
       └─ weight: number_input (decimal, min 0, kg)
```

Submitted values have one shape everywhere:

```json
{ "exercises": [ { "exercise": "Wyciskanie sztangi leżąc", "series": [ {"reps": 8, "weight": 60.0} ] } ] }
```

and the server turns it into `TrainingRecord` rows: **one row per series**, `SERIE` = 1-based position,
shared `ID_TRAINING`, `ID_EXERCISE_NAME` resolved by name (new `ExerciseName` with `source=USER` if unknown).
This is the same shape as `ANDROID_DATA_ENTRY.md` (`exercises[].sets[]`) and as the seed file
(`trainings_schemes_1.1.json`), so the seed loader, the SDUI action and a future import share one mapper.

The block is emitted by one Java helper (`exerciseBlock(prefill)`), not copy-pasted per screen.

### 2.2 Simple vs extended series

Beta has two modes per exercise: *simple* (one reps/weight row, expanded to 3 identical series by
`makeItThree` on save) and *extended* (horizontal list of series, opened by `ib_advance_exercise`).
In SDUI both are just the `series` repeat:

- **Proposed:** drop the toggle. `series` starts with **3** empty items (`default`), user adds/removes.
  The "3 identical sets" shortcut becomes: fill the first item, the renderer copies `hint` from the
  previous item (purely client-side nicety, optional).
- Server does **not** replicate `makeItThree` (it never lived on the server; `PostCalls#addTraining` saves what it gets).
- Tradeoff: one extra tap per series vs. a hidden toggle and a magic server rule. Say if you want the toggle back
  (it would be `checkbox` + two `column`s with `visibleWhen`, no new type).

### 2.3 Scheme select that prefills

- **create:** `newSchema` checkbox ⇄ `schemaId` select (`visibleWhen: newSchema = false`).
  Checked -> new template (`IS_SCHEMA=1`, new `SCHEMA` id). Unchecked -> a performed training dated today
  and linked to the selected scheme (`IS_SCHEMA=0`, `SCHEMA = schemaId`, or 0 when none picked).
- **train:** `schemaId` select with `onChange: reload(gym.train, {schemaId})`. The server returns the same
  screen with `exercises.default` = the scheme's exercises/series and `hints` = the **last performed**
  reps/weight per exercise+series for that scheme (fallback: the template's own values), like `TrainActivity.refresh`.

### 2.4 Prefilled exercise name

Beta hides the autocomplete and shows a TextView (`exercise_name`) when an exercise comes from a scheme.
Proposed: keep the `autocomplete`, just prefilled (`default`). The user can then swap an exercise
(machine taken) without a new prop. No `readOnly` needed.

### 2.5 Date/time, tiles, calendar + list

- `date` + `time`, defaults "today"/"now" resolved by the renderer (`"default": "$today"`, `"$now"`).
  Submitted as ISO `yyyy-MM-dd` and `HH:mm`.
- `tiles`: icon + label + `navigate`.
- `calendar` (selected day) -> `reload` -> `list` of `training_tag` rows for that day.

### 2.6 Not carried over

- Paste-a-training text parser (`fileField`, `TrainActivity.parseFile`): could later be a `text_input`
  (multiline) + `button` `submit(parse_training)` whose response is "reload `gym.train` with these defaults".
  Needs an action response that can carry a screen (P7). Out of scope now.
- Duration in `training_tag`: no data. Either add a `DURATION_MIN` column later or drop the column.

---

## 3. Conventions used in the JSON below

These are the smallest reading of the template I could make; anything here that the template does not
already say is listed again in section 5.

- Node: `{ "type": ..., "id": ..., ...props, "children": [...] }`. `repeat` and `list` use `"item": {node}` as template.
- `bind`: path in submitted values. Inside a `repeat`, paths are relative to the item
  (`exercises[].series[].reps` is written as `bind: "reps"` inside the `series` item).
- Actions are objects: `{"navigate": "gym.train"}`, `{"submit": "create_training"}`,
  `{"reload": {"screen": "gym.train", "params": {"schemaId": "$value"}}}`, `{"back": true}`.
  `$value` = the value of the component that fired the action.
- Screen ids: `<pluginId>.<local>`; the REST path uses the local part (`/api/plugins/gym/screens/train`).
- `visibleWhen`: `{"bind": "newSchema", "equals": false}`.
- Option lists: `[{ "value": "...", "label": "..." }]`. For `exercises`, **value = name** (names are unique,
  `uq_exercise_names_name`), so a typed new name and a picked one submit the same way.
  For `schemas`, value = `SCHEMA` id as string, label = `NAME_SCHEMA`.

---

## 4. Screens

### 4.1 `gym.home`

```json
{
  "type": "screen", "id": "gym.home", "title": "Siłownia",
  "children": [
    { "type": "tiles", "columns": 2, "items": [
      { "label": "Trening",        "icon": "/api/plugins/gym/icons/training.png",     "action": {"navigate": "gym.train"} },
      { "label": "Nowy trening",   "icon": "/api/plugins/gym/icons/add_training.png", "action": {"navigate": "gym.create_training"} },
      { "label": "Plan",           "icon": "/api/plugins/gym/icons/plan.png",         "action": {"navigate": "gym.schedule"} },
      { "label": "Postępy",        "icon": "/api/plugins/gym/icons/progress.png",     "action": {"navigate": "gym.progress"} },
      { "label": "Historia",       "icon": "/api/plugins/gym/icons/history.png",      "action": {"navigate": "gym.history"} }
    ]}
  ]
}
```

### 4.2 `gym.create_training` (Step 2 target)

```json
{
  "type": "screen", "id": "gym.create_training", "title": "Nowy trening",
  "toolbar": [
    { "type": "button", "id": "save", "label": "Zapisz", "icon": "add", "action": {"submit": "create_training"} }
  ],
  "children": [
    { "type": "scroll", "direction": "vertical", "children": [
      { "type": "repeat", "id": "exercises", "bind": "exercises", "orientation": "vertical",
        "min": 1, "addLabel": "Dodaj ćwiczenie",
        "default": [ {}, {}, {} ],
        "item": { "type": "column", "children": [
          { "type": "autocomplete", "id": "exercise", "bind": "exercise", "hint": "Ćwiczenie",
            "optionsSource": "exercises", "allowNew": true, "minChars": 2, "required": true },
          { "type": "scroll", "direction": "horizontal", "children": [
            { "type": "repeat", "id": "series", "bind": "series", "orientation": "horizontal",
              "min": 1, "addLabel": "+", "showIndex": true,
              "default": [ {}, {}, {} ],
              "item": { "type": "column", "children": [
                { "type": "number_input", "id": "reps",   "bind": "reps",   "hint": "Powtórzenia", "integer": true, "min": 1, "required": true },
                { "type": "number_input", "id": "weight", "bind": "weight", "hint": "Ciężar (kg)", "min": 0 }
              ]}
            }
          ]}
        ]}
      }
    ]},
    { "type": "row", "children": [
      { "type": "checkbox", "id": "newSchema", "bind": "newSchema", "label": "Nowy schemat", "default": false },
      { "type": "select", "id": "schemaId", "bind": "schemaId", "hint": "Schemat",
        "optionsSource": "schemas", "visibleWhen": {"bind": "newSchema", "equals": false} }
    ]},
    { "type": "text_input", "id": "name", "bind": "name", "hint": "Nazwa treningu", "required": true }
  ]
}
```

Submitted (`POST /api/plugins/gym/actions/create_training`):

```json
{ "uuid": "8f6c…", "occurredAt": "2026-12-20T18:05:00Z",
  "values": {
    "name": "Push A", "newSchema": true, "schemaId": null,
    "exercises": [
      { "exercise": "Wyciskanie sztangi leżąc", "series": [ {"reps": 8, "weight": 60}, {"reps": 8, "weight": 60}, {"reps": 6, "weight": 65} ] },
      { "exercise": "Moje nowe ćwiczenie",      "series": [ {"reps": 12, "weight": 20} ] }
    ] } }
```

Mapping -> `TrainingRecord` (one per series):

| Column | Value |
|---|---|
| `ID` | generated |
| `ID_TRAINING` | next free (same for all rows of this submit) |
| `ID_EXERCISE_NAME` | `ExerciseName` by name; created with `source=USER` if missing |
| `SERIE` | 1-based index in `series` |
| `REPEAT` / `WEIGHT` | `reps` / `weight` (missing weight -> 0) |
| `IS_SCHEMA` | `newSchema ? 1 : 0` |
| `SCHEMA` | `newSchema` -> next free schema id; else `schemaId` or 0 |
| `NAME_SCHEMA` | `name` |
| `DATE_TRAINING` | date of `occurredAt` (server zone) |
| `TIME_TRAINING` | time of `occurredAt` `HH:mm` (null for templates, like the seed) |

Rules: empty exercise rows (no name and no series values) are skipped, like `ExerciseCreate.getTrainingRecords`;
a series without `reps` is skipped; zero remaining rows -> 422. Same `uuid` again -> 200, nothing written.

### 4.3 `gym.train`

`GET /api/plugins/gym/screens/train?schemaId=3` (without `schemaId`: empty exercise list).

```json
{
  "type": "screen", "id": "gym.train", "title": "Trening",
  "toolbar": [
    { "type": "button", "id": "save", "label": "Zapisz", "icon": "add", "action": {"submit": "log_training"} }
  ],
  "children": [
    { "type": "date", "id": "date", "bind": "date", "default": "$today", "required": true },
    { "type": "time", "id": "time", "bind": "time", "default": "$now" },
    { "type": "select", "id": "schemaId", "bind": "schemaId", "hint": "Schemat", "optionsSource": "schemas",
      "default": "3",
      "onChange": {"reload": {"screen": "gym.train", "params": {"schemaId": "$value"}, "keepValues": ["date", "time"]}} },
    { "type": "scroll", "direction": "vertical", "children": [
      { "type": "repeat", "id": "exercises", "bind": "exercises", "orientation": "vertical", "min": 1,
        "default": [
          { "exercise": "Martwy ciąg na prostych nogach", "series": [ {}, {}, {} ] },
          { "exercise": "Wiosłowanie sztangą",            "series": [ {}, {}, {} ] }
        ],
        "hints": [
          { "series": [ {"reps": "8", "weight": "80"}, {"reps": "8", "weight": "80"}, {"reps": "6", "weight": "85"} ] },
          { "series": [ {"reps": "10", "weight": "60"}, {"reps": "10", "weight": "60"}, {"reps": "10", "weight": "60"} ] }
        ],
        "item": "<same exercise block as 4.2>"
      }
    ]},
    { "type": "text_input", "id": "name", "bind": "name", "hint": "Nazwa treningu", "default": "Plecy & Biceps" }
  ]
}
```

Action `log_training`: same mapper as `create_training` with `IS_SCHEMA=0`, `SCHEMA=schemaId`,
`DATE_TRAINING=date`, `TIME_TRAINING=time`. (Two actions, one mapper; or one action with a `mode`. I'd keep two
ids so the phone's queue is self-describing.)

### 4.4 `gym.history`

`GET /api/plugins/gym/screens/history?date=2026-12-20`

```json
{
  "type": "screen", "id": "gym.history", "title": "Historia",
  "children": [
    { "type": "calendar", "id": "date", "bind": "date", "default": "2026-12-20",
      "marked": ["2026-12-02", "2026-12-05", "2026-12-20"],
      "onChange": {"reload": {"screen": "gym.history", "params": {"date": "$value"}}} },
    { "type": "list", "id": "trainings",
      "items": [
        { "trainingId": 41, "name": "Plecy & Biceps", "time": "17:40", "duration": "—" }
      ],
      "empty": "Brak treningów tego dnia",
      "item": { "type": "row", "children": [
        { "type": "text", "bind": "name",     "style": "title" },
        { "type": "text", "bind": "time" },
        { "type": "text", "bind": "duration" }
      ]},
      "onItemClick": null
    }
  ]
}
```

(`onItemClick` -> a future `gym.training_detail`; not in beta.)

### 4.5 `gym.schedule`, `gym.progress` (stubs)

```json
{ "type": "screen", "id": "gym.schedule", "title": "Plan",
  "children": [ { "type": "text", "text": "Wkrótce" } ] }
```

```json
{ "type": "screen", "id": "gym.progress", "title": "Postępy",
  "children": [ { "type": "text", "text": "Wkrótce" } ] }
```

---

## 5. Things outside the template (need your OK, no new types)

| # | What | Why | Proposal |
|---|---|---|---|
| P1 | `repeat.hints` | `TrainActivity` shows last weights as *hints*, not values; `default` would submit them unchanged | `hints`: array parallel to `default`, same shape, strings. Renderer applies them as `hint` on matching `bind`s |
| P2 | `repeat.showIndex` | `round.xml` shows the series number | bool; renderer prints `1., 2., …` per item. Alternative: drop it |
| P3 | `reload` params / kept values | template says `reload(screenId, params)` but not how to pass the chosen value, nor what happens to entered fields | `"$value"` placeholder; optional `keepValues: [ids]` the renderer re-applies after the reload |
| P4 | tile `icon` source | beta uses app drawables; the app cannot ship plugin icons | `icon` = URL served by the plugin (`/api/plugins/gym/icons/...`), cached by the app. Or a fixed icon-name set in the renderer |
| P5 | `calendar.marked` | nice to see training days; beta does not have it | optional list of ISO dates. Can drop |
| P6 | `list.items` | template says `dataSource`, but no endpoint serves list data | server fills `items` inline in `screen()`; `dataSource` unused for now |
| P7 | `onChange` on any input | template names it only on `select` | allow on `calendar` too (needed by history) |
| — | `minChars`, `integer`, `orientation`, `direction`, `addLabel`, `min` on `repeat`, `toolbar`, `style` | small render hints | treat as optional props; renderer may ignore |

---

## 6. Platform interface (does not exist yet)

Checked `homeforge-api` and `homeforge`:

- **No `SduiProvider`**, no `DataEntryProvider`, no `GET /api/plugins` listing. (`homeforge/docs/ANDROID_DATA_ENTRY.md`
  still describes the older `DataEntryProvider` form-schema design; SDUI supersedes it and that doc plus
  `gym/docs/ANDROID_DATA_ENTRY.md` should be updated or marked superseded.)
- **There is** `HubPlugin#restControllers()`: HUB mounts any returned controller under `/api/plugins/gym/...`.
  So the template's per-plugin endpoints (`screens/{id}`, `actions/{id}`, `options/{source}`) can be served
  **by the plugin itself today**, with no platform change. Only `GET /api/plugins` (list of plugins with
  SDUI + entry screen) needs the platform.
- `SecurityConfiguration` has `/api/plugins/**` as **`permitAll`** (the `HubPlugin` Javadoc says the opposite:
  "requires an authenticated HUB session"). There is no token auth for the phone. So today anyone who can reach
  the server could POST trainings. The plugin can check `hubApi.user().currentUser()`, but the phone has no
  way to log in yet.

### 6.1 SPI (added to `homeforge-api`, package `...homeforgeapi.sdui`)

As built; differences from the first draft: `ActionResult`'s flag is `alreadySaved` (a record component
can't share the name of the `duplicate()` factory), and plugins expose the provider through
`default Optional<SduiProvider> sdui()` on `HubPlugin` rather than by implementing it on the plugin class.

```java
/** Optional extension next to HubPlugin: the plugin's mobile screens as SDUI JSON. */
public interface SduiProvider {

    /** Screen ids this plugin serves, and the one the app opens first. */
    SduiManifest screens();                       // record SduiManifest(String entryScreen, List<String> screenIds)

    /** The screen tree, prefilled from params (e.g. schemaId, date). Unknown id -> Optional.empty() -> 404. */
    Optional<Map<String, Object>> screen(String screenId, Map<String, String> params, HubUser user);

    /**
     * Validate and save a submitted screen. Must be idempotent on uuid:
     * a uuid already seen returns ActionResult.duplicate() and writes nothing.
     * @throws SduiValidationException with field errors -> HTTP 422
     */
    ActionResult action(String actionId, UUID uuid, Instant occurredAt, Map<String, Object> values, HubUser user);

    /** Options for autocomplete/select. query may be null/blank = all (capped). */
    List<SduiOption> options(String source, String query, HubUser user);
}

public record SduiManifest(String entryScreen, List<String> screenIds) {}
public record SduiOption(String value, String label) {}
public record ActionResult(boolean alreadySaved, Map<String, Object> next /* optional action, e.g. {"back":true} */) {
    public static ActionResult saved()     { return new ActionResult(false, Map.of("back", true)); }
    public static ActionResult duplicate() { return new ActionResult(true,  Map.of("back", true)); }
}
public class SduiValidationException extends RuntimeException {
    private final Map<String, String> fieldErrors;   // key = bind path, e.g. "exercises[1].series[0].reps"
    ...
}
```

Screen JSON as `Map<String,Object>` keeps `homeforge-api` free of Jackson; the platform serialises it.
Typed node records (`Screen`, `Repeat`, …) would be nicer to write but would freeze the vocabulary in the SPI jar.
Tradeoff noted; I'd start with maps plus a small builder inside the plugin.

### 6.2 Platform side (in `homeforge`, later)

- `GET /api/plugins` -> active plugins that also implement `SduiProvider`: `{id, name, icon, entryScreen}`.
- Generic `/api/plugins/{id}/screens|actions|options` controller calling the provider, mapping
  `SduiValidationException` -> 422 `{fieldErrors}`; plugins then stop serving these themselves.
- Idempotency: either the platform's `entry_log(uuid pk, plugin_id, user_id, received_at)` (as in
  `homeforge/docs/ANDROID_DATA_ENTRY.md`) or each plugin's own table. Plugin-side is needed anyway, because the
  uuid must be stored **in the same transaction** as the rows, or a crash between the two saves twice / never.
- Token auth for the phone on `/api/plugins/**`.

### 6.3 Step 2 as built (no `homeforge` change)

1. `SduiProvider` + records live in `homeforge-api` (6.1); `HubPluginImpl#sdui()` returns the gym provider.
2. `GymSduiProvider implements SduiProvider` (screens, `create_training` action, `exercises`/`schemas` options).
3. `GymSduiController` returned from a new `HubPluginImpl#restControllers()`:
   `GET screens/{id}`, `POST actions/{id}`, `GET options/{source}` -> `/api/plugins/gym/...`, i.e. the template's paths.
4. Idempotency table `gym_schema.sdui_submissions(uuid PK, action_id, received_at, id_training)`,
   written in the same transaction as the `TrainingRecord` rows.
5. Unit tests: values -> `TrainingRecord` mapping (pure function, no DB) and idempotency (same uuid twice).

Classes: `TrainingValues` (values -> validated `TrainingSubmission`, pure), `TrainingRecordMapper`
(submission -> rows, pure), `CreateTrainingAction` (numbering, new exercises, uuid, one transaction),
`GymStore`/`JpaGymStore` (DB access), `CreateTrainingScreen` (the JSON), `GymSduiProvider`, `GymSduiController`.
Action response: `200 {"duplicate": bool, "next": {"back": true}}`, `422 {"fieldErrors": {...}}`,
`400` bad uuid/occurredAt, `404` unknown screen/action/source.

---

## 7. Existing server code: findings (not changed)

`PostCalls` / `GetCalls` stay as they are, but note:

- **They are not reachable.** `HubPluginImpl` does not override `restControllers()`, and both classes rely on
  `@Autowired`, which HUB never does for plugin controllers. `GetCalls` also has no `@RestController`.
  So "keep them working" = leave them untouched; the phone's old `api/add/training` calls currently 404.
- `PostCalls#addTraining` sets `e.setID(ID_TRAINING)` instead of `e.setID_TRAINING(...)`: every row gets the same
  primary key and `ID_TRAINING` stays null. The new mapper sets `ID_TRAINING` and leaves `ID` generated; it does
  **not** copy this bug.
- `getMaxIDTrainingRecord()` / `getMaxIDSchema()` return `int` from `MAX(...)`, which is `null` on an empty
  table -> exception. `saveMissingSchemes` already works around it in Java; the new code will use
  `COALESCE(MAX(..),0)` queries or the same Java approach.
- Picking the next `ID_TRAINING` / `SCHEMA` with `MAX+1` races if two submits arrive at once. Fine for one user;
  a sequence would be the proper fix (tradeoff, not changing now).
- Android beta: `CreateTrainingActivity` fills the schema spinner with exercise names and never reads it;
  `GymActivity.progress` opens `java.lang.Process`. Noted for the app migration, nothing to do here.
