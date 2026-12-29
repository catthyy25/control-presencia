# Estado del proyecto

Revisado el 29 de diciembre de 2026.

## Resumen

| Servicio | Para qué será | Estado | Tests |
|---|---|---|---|
| schedule-service | Contratos, horarios y turnos | En curso: turnos y tres tipos de horario | 6 |
| user-service | Cuentas, empleados y empresas | Solo el esqueleto | 0 |
| auth-service | Inicio de sesión | Solo el esqueleto | 0 |
| attendance-service | Fichajes, horas trabajadas e histórico | Solo el esqueleto | 0 |
| incident-service | Retrasos, ausencias y olvidos de fichaje | Solo el esqueleto | 0 |
| calendar-service | Días laborables, festivos y vacaciones | Solo el esqueleto | 0 |

Los 6 tests pasan con Java 27. Todavía no hay rutas HTTP, base de datos ni páginas, y ningún servicio se puede arrancar.

«Solo el esqueleto» significa que tiene su `pom.xml`, sus carpetas y un `Main` vacío.

## Qué hay hecho

### schedule-service

- **Turno:** `Shift` guarda la hora de entrada y la de salida, calcula su duración y sabe si termina al día siguiente.
- **Horario:** `Timetable` es la interfaz que cumplen todos los horarios. Dice qué turnos hay en una fecha.
- **Tipos de horario:** `ContinuousTimetable` (corrido), `SplitTimetable` (partido) y `OnCallTimetable` (guardias).
- **Tests:** `ShiftTest` y `TimetableTest`, con 3 cada uno.

El detalle de cada regla está en [reglas-de-asistencia.md](reglas-de-asistencia.md).

## Decisiones tomadas

| Decisión | Motivo |
|---|---|
| La aplicación es general, no solo para hospitales | Lo pidió catthyy25. Sustituye a los primeros apuntes, que hablaban de hospitales |
| Un usuario puede ser propietario: crea su empresa, le pone nombre, define los horarios y añade a sus empleados | Lo pidió catthyy25. Sustituye al «responsable» de los primeros apuntes |
| Se ficha con un código nuevo cada vez, de un solo uso y válido un minuto | Lo pidió catthyy25. Una foto de un código antiguo no sirve para fichar |
| El código se puede teclear como número de 6 cifras o escanear como QR | Lo elige el empleado al fichar |
| No hay invitados: para fichar hace falta una cuenta | Sin ella, el sistema no reconoce a la persona como empleada |
| `architecture` no depende de `infrastructure` ni de librerías externas | Es la arquitectura hexagonal vista en clase |
| Los casos de uso van en la carpeta `usecases` | Es el nombre de los apuntes. En el ajedrez era `operations` |
| `Timetable` está en `model` y no en `ports` | Es un concepto del dominio. Los `ports` son para lo que se necesita de fuera |
| Cada tipo de horario es una clase | El guion pide reglas explícitas, no condicionales repartidos por la aplicación |
| `Timetable` solo tiene `shiftsOn` | Se quitó un método que sumaba las horas, porque aún no hacía falta |
| Los servicios se comunican solo por HTTP, sin ActiveMQ | Está en los apuntes: se vio en clase, pero aquí no se usa |
| Entre servicios no se comparten clases, solo el UUID | Cada servicio es un proyecto independiente |
| `Employee` es la persona que trabaja y `User` es su cuenta | En clase, la palabra `User` solo se usa cuando hay un software |
| El rol es un atributo de `Employee`, no una clase | Está en los apuntes de clase |

Las decisiones que aún hay que tomar están en [pendiente.md](pendiente.md#decisiones-por-tomar).

## Historial

| Fecha | Qué se hizo |
|---|---|
| 24 nov | Se crea el proyecto, con los seis servicios y las carpetas de la arquitectura hexagonal |
| 29 dic | Turnos y horarios corrido, partido y de guardias, con sus tests. Se corrigen los `pom.xml`, los nombres de los paquetes y el `.gitignore` |
| 29 dic | Se crea esta documentación |
