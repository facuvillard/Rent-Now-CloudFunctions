## MODIFIED Requirements

### Requirement: Registro público
El sistema SHALL registrar únicamente cuentas CLIENT, con nombre, apellido, email, teléfono y contraseña de al menos 8 caracteres.

#### Scenario: Registro público
- **WHEN** el registro pide el rol OWNER o ADMIN
- **THEN** la cuenta que se crea es CLIENT

#### Scenario: Teléfono conservado
- **WHEN** alguien se registra con un teléfono
- **THEN** el perfil devuelve ese teléfono

## REMOVED Requirements

### Requirement: Login con Google
**Reason**: Obliga a configurar OAuth.
**Migration**: Quien entró con Google define una contraseña con la recuperación.

### Requirement: Perfil propio
**Reason**: Solo lo usaba el alta con Google.
**Migration**: El perfil se consulta al iniciar sesión.

