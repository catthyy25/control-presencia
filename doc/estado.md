# Estado del proyecto

Revisado el 30 de diciembre de 2026.

## Resumen

| Servicio | Para qué será | Estado | Tests |
|---|---|---|---|
| schedule-service | Contratos, horarios y turnos | En curso: turnos, cuatro tipos de horario y contrato con su estado, crear un contrato o un horario, y leer del JSON los cuatro tipos | 31 |
| user-service | Cuentas, empleados y empresas | Solo el esqueleto | 0 |
| auth-service | Inicio de sesión | Solo el esqueleto | 0 |
| attendance-service | Fichajes, horas trabajadas e histórico | Solo el esqueleto | 0 |
| incident-service | Retrasos, ausencias y olvidos de fichaje | Solo el esqueleto | 0 |
| calendar-service | Días laborables, festivos y vacaciones | Solo el esqueleto | 0 |

Los 31 tests pasan con Java 27. Todavía no hay rutas HTTP, base de datos ni páginas, y ningún servicio se puede arrancar.

«Solo el esqueleto» significa que tiene su `pom.xml`, sus carpetas y un `Main` vacío.

## Qué hay hecho

### schedule-service

- **Turno:** `Shift` guarda la hora de entrada y la de salida, calcula su duración y sabe si termina al día siguiente.
- **Horario:** `Timetable` es la interfaz que cumplen todos los horarios. Dice qué turnos hay en una fecha.
- **Tipos de horario:** `ContinuousTimetable` (corrido), `SplitTimetable` (partido), `OnCallTimetable` (guardias) y `RotatingTimetable` (rotatorio).
- **Contrato:** `Contract` une a un empleado con una empresa y su horario, entre dos fechas. `covers` dice si una fecha está dentro. Siempre necesita fecha de fin: no hay contratos indefinidos.
- **Estado del contrato:** `ContractStatus` dice en qué `ContractState` está un contrato en una fecha: `Active`, `Suspended` o `Finished`. `isActive` solo mira el estado, no la fecha.
- **Crear un contrato:** `CreateContractOperation` comprueba que el horario existe, crea el contrato con un UUID nuevo, lo guarda y responde 201. Si el horario no existe, responde 404.
- **Validación:** `ContractValidator` comprueba los datos antes de crear el contrato. Si algo falla, la respuesta es 400 con el motivo. No comprueba que el empleado y la empresa existan, porque eso depende de user-service.
- **Crear un horario:** `CreateTimetableOperation` convierte en un horario el texto que llega, lo guarda con un UUID nuevo y responde 201. Si el texto no se puede leer, responde 400 con «Invalid timetable».
- **Leer del JSON:** hay un lector por tipo de horario: `JsonContinuousTimetableDeserializer`, `JsonSplitTimetableDeserializer`, `JsonOnCallTimetableDeserializer` y `JsonRotatingTimetableDeserializer`. Primero rellenan su DTO con Gson 2.15.0 y con eso crean el horario. Los días y las fechas llegan como texto y el lector los convierte, así que un día que no existe o que falta `days` da 400. Una lista de días vacía sí se acepta.
- **Elegir el tipo:** `JsonTimetableDeserializer` mira el campo `type` del JSON (`Continuous`, `Split`, `OnCall` o `Rotating`) y usa el lector que le corresponde en un `Map`. Si el JSON está mal escrito, el tipo no existe o el rotatorio repite una fecha, lanza `IllegalArgumentException`. Así `architecture` no conoce los errores de Gson.
- **Puertos:** `ContractStore` guarda contratos, `TimetableStore` guarda y busca horarios, y `TimetableDeserializer` convierte un texto en un horario. Los dos almacenes aún no tienen adaptador. En los tests se usan sustitutos en memoria.
- **Tests:** `ShiftTest` y `TimetableTest`, con 3 cada uno, y `RotatingTimetableTest`, `ContractTest` y `ContractStatusTest`, con 2. `JsonTimetableDeserializerTest`, `JsonDatedTimetableDeserializerTest` e `InvalidDaysTest` también tienen 2. `CreateContractOperationTest` e `InvalidTimetableTest` tienen 3 y `ContractValidatorTest`, 5, y `CreateTimetableOperationTest` y `JsonContinuousTimetableDeserializerTest`, 1 cada uno.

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
| Los casos de uso se llaman `Operation` y van en la carpeta `operations` | Lo eligió catthyy25: son los nombres del ajedrez. Sustituye a `usecases`, el de los apuntes |
| Los puertos para guardar reciben el objeto, no un texto | Convertirlo a JSON o SQL queda en `infrastructure`, como en el `EventStore` de `register` |
| `Timetable` está en `model` y no en `ports` | Es un concepto del dominio. Los `ports` son para lo que se necesita de fuera |
| Cada tipo de horario es una clase | El guion pide reglas explícitas, no condicionales repartidos por la aplicación |
| El horario rotatorio es un cuadrante: un `Map` con el turno de cada fecha | Es más fácil de entender que calcular las semanas. A cambio, hay que apuntar cada día que se trabaja |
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
| 30 dic | Horario rotatorio, contrato, estado del contrato y operaciones de crear un contrato, con su validación, y crear un horario, y lectura del horario corrido desde JSON, con sus tests |
| 31 dic | Lectura del horario partido, las guardias y el rotatorio desde JSON y elección del tipo de horario. Respuesta 400 si el horario no se puede leer. Todo con sus tests |
