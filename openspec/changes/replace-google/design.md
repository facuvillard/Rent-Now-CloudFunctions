## Context

The `complexes` table still has `latitude` and `longitude` (V1); the entity and contract no longer expose them. Dev data already sets them.

## Goals / Non-Goals

**Goals:** store and return a point per complex.
**Non-Goals:** geocoding, nearby search, distance sorting.

## Decisions

- Reuse the existing columns; no migration.
- Both values or neither, within -90..90 and -180..180; otherwise 400.
- Like the other fields of the update request, omitting both leaves a saved location unchanged; there is no way to clear it, only to move it.

## Risks / Trade-offs

- Existing complexes without coordinates don't appear on the map until the owner places a pin.
