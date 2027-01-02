# Reglas de asistencia

Cada regla con la clase que la implementa. Las clases que ya existen están en schedule-service, en `architecture/model`.

## Turnos

| Regla | Clase | Estado |
|---|---|---|
| Un turno tiene hora de entrada y hora de salida | `Shift` | Hecho |
| Si la salida no es posterior a la entrada, el turno termina al día siguiente | `Shift.endsNextDay` | Hecho |
| Si la entrada y la salida son iguales, dura 24 horas | `Shift.duration` | Hecho |

Los casos están en `ShiftTest`:

| Turno | Termina al día siguiente | Duración |
|---|---|---|
| 08:00 a 15:00 | No | 7 horas |
| 22:00 a 08:00 | Sí | 10 horas |
| 08:00 a 08:00 | Sí | 24 horas |

## Tipos de horario

Todos cumplen la interfaz `Timetable`, que recibe una fecha y devuelve sus turnos. Si ese día no se trabaja, devuelve una lista vacía.

| Horario | Cómo funciona | Ejemplo | Clase | Estado |
|---|---|---|---|---|
| Corrido | Un turno en los días de la semana elegidos | Oficina, de lunes a viernes de 08:00 a 15:00 | `ContinuousTimetable` | Hecho |
| Partido | Un turno de mañana y otro de tarde en los días elegidos | Tienda, de 09:00 a 13:00 y de 17:00 a 21:00 | `SplitTimetable` | Hecho |
| Guardias | Un turno solo en fechas concretas | Guardia de 24 horas un sábado | `OnCallTimetable` | Hecho |
| Rotatorio | Un cuadrante con el turno de cada fecha. La rotación está en los datos: la clase no la calcula | Una semana de mañana, otra de tarde y otra de noche | `RotatingTimetable` | Hecho |

Los casos están en `TimetableTest` y, los del rotatorio, en `RotatingTimetableTest`.

A tener en cuenta: un turno de noche pertenece al día en que empieza. `shiftsOn` del día siguiente no lo devuelve, aunque el turno siga en marcha.

## Contratos

| Regla | Clase | Estado |
|---|---|---|
| Un contrato une a un empleado con una empresa y su horario | `Contract` | Hecho |
| Vale desde la fecha de inicio hasta la de fin, las dos incluidas | `Contract.covers` | Hecho |
| Un contrato puede estar activo, suspendido o finalizado en una fecha | `ContractState` y `ContractStatus` | Hecho |
| Solo está vigente si su estado es activo | `ContractStatus.isActive` | Hecho |

Al crear un contrato, `ContractValidator` responde con el primer error que encuentra:

| Error | Mensaje |
|---|---|
| Falta un dato o está en blanco | `Required fields are missing` |
| El identificador del empleado o de la empresa no es un UUID | `Invalid id` |
| Una fecha no existe o no tiene el formato año-mes-día | `Invalid date` |
| El fin es anterior al inicio | `End date is before start date` |

Los casos están en `ContractTest`, `ContractStatusTest` y `ContractValidatorTest`.

## Cuentas

Al registrarse, `UserValidator`, de user-service, responde con el primer error que encuentra:

| Regla | Error |
|---|---|
| El nombre y la contraseña son obligatorios | `Required fields are missing` |
| El usuario tiene entre 3 y 20 letras, números o guiones bajos | `Invalid username` |
| El correo lleva `@` y un dominio | `Invalid email` |

Después, `CreateUserOperation` responde 409 si el usuario (`Username already exists`) o el correo (`Email already exists`) ya están registrados.

Los casos están en `UserValidatorTest` y `CreateUserOperationTest`.

Al entrar, `LoginOperation`, de auth-service, responde con el mismo 401 (`Invalid credentials`) si el usuario no existe o si la contraseña está mal. Así nadie averigua qué usuarios hay. Los casos están en `LoginOperationTest`.

## Empresas y empleados

| Regla | Respuesta |
|---|---|
| La empresa necesita un nombre | 400 `Required fields are missing` |
| El propietario tiene que tener cuenta | 404 `User not found` |
| El empleado necesita un puesto y un teléfono | 400 `Required fields are missing` |
| El empleado tiene que tener cuenta | 404 `User not found` |
| La empresa del empleado tiene que existir | 404 `Organization not found` |
| Una persona no puede estar dos veces en la misma empresa | 409 `Employee already exists` |

Los casos están en `CreateOrganizationOperationTest` y `CreateEmployeeOperationTest`.

## Fichar

Está decidido, pero todavía no está en el código:

1. La tablet de la empresa muestra un código de 6 cifras y su QR, que cambian cada minuto.
2. El empleado entra en su cuenta con su móvil.
3. Con el móvil, escanea el QR o escribe el número. Una cosa o la otra.
4. Queda registrada la entrada o la salida.

| Regla | Estado |
|---|---|
| El código cambia cada minuto y después ya no vale | Falta |
| El código solo sirve para la empresa que lo muestra | Falta |
| Cada empleado puede usar un mismo código una sola vez | Falta |
| Hace falta tener cuenta; no hay invitados | Falta |
| Solo se puede fichar con un contrato vigente | Falta |

## Quién puede hacer qué

Tampoco está en el código:

| Acción | Propietario de la empresa | Empleado |
|---|---|---|
| Crear la empresa, definir horarios y añadir empleados | Sí | No |
| Ver la asistencia y las incidencias | De toda su empresa | Solo las suyas |
| Fichar | Solo si también es empleado | Sí |

## Lo que exige el guion y falta

| Regla | Servicio previsto |
|---|---|
| Asignar un horario a una persona o grupo durante un periodo | schedule-service |
| Estado del día: presente, ausente, retraso, salida pendiente o incidencia | attendance-service e incident-service |
| Horas trabajadas o diferencia con el horario esperado | attendance-service |
| Error si la persona no existe | user-service |
| Error si el fichaje está duplicado o no tiene sentido, como una salida sin entrada | attendance-service |
| Error si no hay horario asignado o la fecha está fuera del periodo | schedule-service |
| Error si faltan datos | Todos |
