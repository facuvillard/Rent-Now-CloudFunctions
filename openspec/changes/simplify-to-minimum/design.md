## Context

Spring Boot 3 con Flyway (`ddl-auto: validate`). No hay indicios de que la API esté desplegada con usuarios reales: **confirmarlo antes de aplicar**.

## Goals / Non-Goals

**Goals:** menos endpoints, estados y configuración.
**Non-Goals:** borrar tablas o columnas, cambiar la tecnología, pagos online.

## Decisions

- **No se borran datos.** La migración `V3` pasa `CREADA`, `EN_CURSO`, `FINALIZADA` y `SIN_CONCURRENCIA` a `CONFIRMADA` y agrega `spaces.turn_minutes` (60 por defecto). Las tablas y columnas sin uso quedan; se borran más adelante si se quiere. Alternativa descartada: `DROP`, porque no se puede deshacer.
- **Duración por cancha** en vez de fija en 60: el pádel suele jugarse de 90. El precio sigue siendo por hora. Los inicios siguen cada una hora desde la apertura, como hoy.
- **Cancelación del jugador:** hasta 2 horas antes, fijo. Sin anticipación mínima: alcanza con que el turno sea futuro.
- **Reserva de mostrador:** nombre y teléfono escritos en la reserva (la API ya lo admite).
- **Turnos fijos** se mantienen.
- **Se mantiene deshabilitar usuarios:** con confirmación automática es la única forma de frenar a quien reserva y no va.

## Risks / Trade-offs

- Sin aprobación, un jugador puede ocupar canchas y no ir → el dueño cancela y el administrador deshabilita la cuenta.
- Un turno pasado no dice si se jugó → queda solo la marca de pagado.
