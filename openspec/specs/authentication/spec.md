# authentication Specification

## Purpose

Permite a clientes, dueños y administradores identificarse de forma segura sin depender de Firebase.

## Requirements

### Requirement: Registro público
El sistema SHALL registrar únicamente cuentas CLIENT u OWNER, guardando nombre, apellido, teléfono y ubicación. La contraseña MUST tener al menos 8 caracteres.

#### Scenario: Registro público
- **WHEN** alguien se registra pidiendo el rol ADMIN
- **THEN** la petición se rechaza con 400 y no se crea la cuenta

#### Scenario: Teléfono conservado
- **WHEN** alguien se registra con un teléfono
- **THEN** el perfil devuelve ese teléfono

### Requirement: Inicio de sesión
El sistema SHALL emitir un token con vencimiento ante credenciales válidas. El error MUST ser el mismo si el email no existe o la contraseña es incorrecta.

#### Scenario: Inicio de sesión
- **WHEN** las credenciales son inválidas
- **THEN** responde 401 con un mensaje genérico

#### Scenario: Cuenta deshabilitada
- **WHEN** una cuenta deshabilitada inicia sesión o usa un token previo
- **THEN** la petición se rechaza

### Requirement: Login con Google
El sistema SHALL aceptar un token de identidad de Google verificado y devolver una sesión propia, creando una cuenta CLIENT si no existe.

#### Scenario: Login con Google
- **WHEN** llega un token de Google válido de un email nuevo
- **THEN** se crea la cuenta CLIENT y se indica que faltan datos de perfil

#### Scenario: Token inválido
- **WHEN** el token de Google no verifica
- **THEN** responde 401

### Requirement: Recuperación de contraseña
El sistema SHALL enviar un enlace de un solo uso que vence en una hora, sin revelar si el email existe.

#### Scenario: Recuperación de contraseña
- **WHEN** se reutiliza un enlace ya usado
- **THEN** se rechaza y la contraseña no cambia

### Requirement: Perfil propio
El sistema SHALL permitir a cada usuario leer y completar sus datos de perfil.

#### Scenario: Perfil propio
- **WHEN** un usuario actualiza su perfil
- **THEN** no puede cambiar su rol ni su estado de habilitación
