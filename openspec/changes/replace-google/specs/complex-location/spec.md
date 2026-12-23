## ADDED Requirements

### Requirement: Complex coordinates
The API SHALL accept an optional latitude and longitude when a complex is created or updated, and SHALL return them with the complex.

#### Scenario: Saved location
- **WHEN** an owner saves a valid latitude and longitude
- **THEN** the public complex list and detail return them

#### Scenario: Invalid location
- **WHEN** only one value is sent or a value is out of range
- **THEN** the request is rejected with 400 and nothing changes

#### Scenario: Update without location
- **WHEN** a complex with a location is updated without sending one
- **THEN** the saved location is kept
