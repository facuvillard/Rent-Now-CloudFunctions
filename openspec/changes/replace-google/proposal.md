## Why

The client web will show complexes on an open-source map, so the API must store and return where each one is.

## What Changes

- Complexes accept and return optional `latitude` and `longitude` again.

## Capabilities

### New Capabilities

- `complex-location`: coordinates of a complex.

### Modified Capabilities

None.

## Impact

`rent-now-api`: entity, DTOs, service, `openapi.json`. Additive, so current web versions keep working. Merge and deploy before the webs.
