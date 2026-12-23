# Android data entry: schema-driven forms

Role of this repo: **a plugin** (Gym Tracker). It is the first plugin to expose its data entry
through the platform's generic API, so the Android app can log trainings without gym-specific code.
Related repos: `homeforge` (base app, generic API), `Home Android` (client), `homeforge-api` (SPI).

## Decision

The plugin implements the platform's `DataEntryProvider` extension (see `homeforge/docs/ANDROID_DATA_ENTRY.md`):
it describes its entry form as a field schema, validates and saves entries. The platform owns the REST
endpoints, auth and idempotency; the plugin owns only its data.

The current ad-hoc endpoints in `api/PostCalls` and `api/GetCalls` (`/training`, `/training_record`,
`/exercise_name(s)`) are replaced by this once the Android app moves to the generic path.

## Schema for a training entry (draft)

```text
date        DATE      required
scheme      LOOKUP    optional   -> /api/plugins/gym/options/scheme
notes       TEXT      optional
exercises   GROUP     required, repeatable
  exercise  LOOKUP    required   -> /api/plugins/gym/options/exercise
  sets      GROUP     required, repeatable
    reps    INTEGER   required, min 1
    weight  NUMBER    optional, min 0 (kg)
```

`validate()` checks that referenced exercises/schemes exist. `save()` maps the nested values
to `TrainingRecord` rows (one row per set, shared training ID), the same way `PostCalls#addTraining`
does now, but keyed by the client UUID so a retried upload is not saved twice.

## Notes

- New exercises added on the phone: either a separate small schema (`exercise_name`: name, muscle group)
  or allow free text in the LOOKUP and create the exercise in `save()`. Pick one; the first is simpler.
- A live workout screen (timer, previous weights) can stay a dedicated Android screen if the generic
  form feels too slow in the gym. The schema and API stay the same either way.
