# Estado del proyecto

Revisado el 30 de diciembre de 2026.

## Resumen

| Servicio | Para qué será | Estado | Tests |
|---|---|---|---|
| schedule-service | Contratos, horarios y turnos | En curso: turnos, cuatro tipos de horario y contrato con su estado, crear un contrato o un horario, leer del JSON los cuatro tipos, consultar los turnos de un día, tres rutas HTTP, y horarios y contratos guardados en MySQL | 35 |
| user-service | Cuentas, empleados y empresas | En curso: registrarse, crear una empresa y añadir empleados por HTTP, guardándolo todo en MySQL | 16 |
| auth-service | Inicio de sesión | En curso: la operación de entrar, aún sin ruta ni MySQL | 4 |
| attendance-service | Fichajes, horas trabajadas e histórico | Solo el esqueleto | 0 |
| incident-service | Retrasos, ausencias y olvidos de fichaje | Solo el esqueleto | 0 |
| calendar-service | Días laborables, festivos y vacaciones | Solo el esqueleto | 0 |

Los 55 tests pasan con Java 27. schedule-service y user-service se pueden arrancar, con tres rutas cada uno. Los horarios, los contratos, las cuentas, las empresas y los empleados se guardan en MySQL, y siguen ahí al reiniciar el servicio. Todavía no hay páginas.

«Solo el esqueleto» significa que tiene su `pom.xml`, sus carpetas y un `Main` vacío.

## Qué hay hecho

### schedule-service

- **Turno:** `Shift` guarda la hora de entrada y la de salida, calcula su duración y sabe si termina al día siguiente.
- **Horario:** `Timetable` es la interfaz que cumplen todos los horarios. Dice qué turnos hay en una fecha.
- **Tipos de horario:** `ContinuousTimetable` (corrido), `SplitTimetable` (partido), `OnCallTimetable` (guardias) y `RotatingTimetable` (rotatorio).
- **Contrato:** `Contract` une a un empleado con una empresa y su horario, entre dos fechas. Guarda el id del horario, no el horario entero. `covers` dice si una fecha está dentro. Siempre necesita fecha de fin: no hay contratos indefinidos.
- **Estado del contrato:** `ContractStatus` dice en qué `ContractState` está un contrato en una fecha: `Active`, `Suspended` o `Finished`. `isActive` solo mira el estado, no la fecha.
- **Crear un contrato:** `CreateContractOperation` comprueba que el horario existe, crea el contrato con un UUID nuevo, lo guarda como JSON y responde 201 con el id. Si el horario no existe, responde 404. `JsonContractSerializer` lo convierte a JSON a través de `ContractDto`.
- **Validación:** `ContractValidator` comprueba los datos antes de crear el contrato. Si algo falla, la respuesta es 400 con el motivo. No comprueba que el empleado y la empresa existan, porque eso depende de user-service.
- **Crear un horario:** `CreateTimetableOperation` convierte en un horario el texto que llega, lo guarda con un UUID nuevo y responde 201. Si el texto no se puede leer, responde 400 con «Invalid timetable».
- **Consultar los turnos de un día:** `RetrieveShiftsOperation` recibe un horario y una fecha y responde 200 con un turno por línea, como `09:00-13:00`. Si ese día no se trabaja, el resultado está vacío. Si el horario no existe, responde 404, y si la fecha está mal o falta, 400.
- **Leer del JSON:** hay un lector por tipo de horario: `JsonContinuousTimetableDeserializer`, `JsonSplitTimetableDeserializer`, `JsonOnCallTimetableDeserializer` y `JsonRotatingTimetableDeserializer`. Primero rellenan su DTO con Gson 2.15.0 y con eso crean el horario. Los días y las fechas llegan como texto y el lector los convierte, así que un día que no existe o que falta `days` da 400. Una lista de días vacía sí se acepta.
- **Elegir el tipo:** `JsonTimetableDeserializer` mira el campo `type` del JSON (`Continuous`, `Split`, `OnCall` o `Rotating`) y usa el lector que le corresponde en un `Map`. Si el JSON está mal escrito, el tipo no existe o el rotatorio repite una fecha, lanza `IllegalArgumentException`. Así `architecture` no conoce los errores de Gson.
- **Rutas HTTP:** `Main` arranca Javalin 7.2.4 en el puerto 8080, con rutas para crear un horario, consultar los turnos de un día y crear un contrato. `JsonBodyReader` lee los campos del JSON que llega. Están en [arquitectura.md](arquitectura.md#rutas).
- **Puertos:** `ContractStore` guarda contratos, `TimetableStore` guarda y busca horarios, y `TimetableDeserializer` convierte un texto en un horario. `ContractSerializer` convierte un contrato en texto. `SqlTimetableStore` y `SqlContractStore` guardan en MySQL. Los tests usan `InMemoryTimetableStore`, así que no necesitan MySQL.
- **Base de datos:** las tablas `timetables` y `contracts` tienen el `id` y el JSON de cada horario o contrato. `SqlRunner` ejecuta las sentencias y `MySqlDialect` las escribe para MySQL, con la misma forma que en register-service del ajedrez. No tiene tests automáticos: se probó a mano con MySQL 8.4. También se probó en el equipo de catthyy25: el 31 de diciembre, que el horario sigue ahí al reiniciar el servicio, y el 2 de enero, que el contrato creado por HTTP aparece en la tabla `contracts`. Si MySQL se reinicia, hay que reiniciar también el servicio.
- **Tests:** `ShiftTest` y `TimetableTest`, con 3 cada uno, y `RotatingTimetableTest`, `ContractTest` y `ContractStatusTest`, con 2. `JsonTimetableDeserializerTest`, `JsonDatedTimetableDeserializerTest` e `InvalidDaysTest` también tienen 2. `RetrieveShiftsOperationTest` tiene 4. `CreateContractOperationTest` e `InvalidTimetableTest` tienen 3 y `ContractValidatorTest`, 5, y `CreateTimetableOperationTest` y `JsonContinuousTimetableDeserializerTest`, 1 cada uno.

El detalle de cada regla está en [reglas-de-asistencia.md](reglas-de-asistencia.md).

### user-service

- **Cuenta:** `User` guarda el id, el nombre, el correo, el usuario y la contraseña, cifrada con hash.
- **Validación:** `UserValidator` comprueba los datos del registro con una lista de reglas y devuelve el primer error.
- **Crear una cuenta:** `CreateUserOperation` comprueba los datos, cifra la contraseña, guarda la cuenta y responde 201 con el id. Si el usuario o el correo ya existen, responde 409.
- **Contraseña:** `Sha256PasswordHasher` es el del ajedrez. Usa SHA-256 sin sal.
- **Puertos:** `UserStore` guarda cuentas y busca repetidos, `PasswordHasher` cifra y `UserSerializer` convierte la cuenta en texto. `SqlUserStore` y `JsonUserSerializer` son sus adaptadores.
- **Ruta HTTP:** `Main` arranca Javalin en el puerto 8081, con las rutas para registrarse, crear una empresa y añadir un empleado.
- **Base de datos:** la tabla `users` tiene el `id`, el JSON y una columna `username` que MySQL saca del JSON y no deja repetir. El correo se compara sin distinguir mayúsculas. Se probó a mano con MySQL 8.4, también en el equipo de catthyy25 el 2 de enero, sin tests automáticos.
- **Empresa:** `Organization` guarda su nombre y el id de la cuenta de su propietario. `CreateOrganizationOperation` responde 201 con el id, 400 si falta el nombre y 404 si el propietario no existe. Se guarda en la tabla `organizations`. De momento, el `ownerId` llega en el JSON: saldrá de la sesión cuando haya inicio de sesión.
- **Empleado:** `Employee` une una cuenta con una empresa y guarda su puesto y su teléfono. `CreateEmployeeOperation` responde 201 con el id, 400 si falta el puesto o el teléfono, 404 si la cuenta o la empresa no existen y 409 si esa persona ya está en la empresa. Se guarda en la tabla `employees`. Aún no comprueba que quien lo añade sea el propietario, porque falta el inicio de sesión.
- **SQL:** cada tabla de user-service tiene su clase, `MySqlUserDialect`, `MySqlOrganizationDialect` y `MySqlEmployeeDialect`, para que cada una tenga una sola responsabilidad.
- **Tests:** `CreateEmployeeOperationTest` tiene 4. `CreateOrganizationOperationTest` tiene 3. `CreateUserOperationTest` tiene 5 y `UserValidatorTest`, 4. Crear la empresa y añadir un empleado también se probó a mano en el equipo de catthyy25, viendo las filas en Adminer.

### auth-service

- **Entrar:** `LoginOperation` responde 200 con el id de la cuenta, 401 si el usuario o la contraseña no son correctos y 400 si falta uno de los dos. El 401 es igual en los dos casos, para no dar pistas de qué usuarios existen.
- **Puerto:** `SessionHandler` comprueba el usuario y la contraseña, como en el ajedrez. Aquí devuelve solo el id de la cuenta. Aún no tiene adaptador.
- **Tests:** `LoginOperationTest` tiene 4.

## Decisiones tomadas

| Decisión | Motivo |
|---|---|
| La aplicación es general, no solo para hospitales | Lo pidió catthyy25. Sustituye a los primeros apuntes, que hablaban de hospitales |
| Un usuario puede ser propietario: crea su empresa, le pone nombre, define los horarios y añade a sus empleados | Lo pidió catthyy25. Sustituye al «responsable» de los primeros apuntes |
| El código para fichar sale en la tablet de la empresa y cambia cada minuto | Lo pidió catthyy25. Demuestra que el empleado está allí. Sustituye al código que salía en el móvil del empleado y se enseñaba en la empresa |
| Cada empleado puede usar un mismo código una sola vez | El código lo comparten todos los que fichan en ese minuto. Así nadie ficha dos veces sin querer |
| El empleado escanea el QR con su móvil o escribe en él el número de 6 cifras | Una cosa o la otra, la que elija. El móvil ya sabe leer QR, así que la tablet no necesita usar su cámara |
| No hay invitados: para fichar hace falta una cuenta | Sin ella, el sistema no reconoce a la persona como empleada |
| `architecture` no depende de `infrastructure` ni de librerías externas | Es la arquitectura hexagonal vista en clase |
| Los casos de uso se llaman `Operation` y van en la carpeta `operations` | Lo eligió catthyy25: son los nombres del ajedrez. Sustituye a `usecases`, el de los apuntes |
| `TimetableStore` y `ContractStore` guardan el JSON, no el objeto | Como en el ajedrez. Así no hay que escribir la conversión de los cuatro horarios a JSON. Sustituye a la decisión de guardar objetos. |
| El contrato guarda el id del horario, no el horario | El horario ya está en su tabla. Con una copia dentro del contrato, al cambiar uno el otro quedaría antiguo |
| Los datos se guardan en MySQL, con Docker | Como en el ajedrez. Usa el puerto 3307, y Adminer el 8092, para no chocar con los del ajedrez |
| `Timetable` está en `model` y no en `ports` | Es un concepto del dominio. Los `ports` son para lo que se necesita de fuera |
| Cada tipo de horario es una clase | El guion pide reglas explícitas, no condicionales repartidos por la aplicación |
| El horario rotatorio es un cuadrante: un `Map` con el turno de cada fecha | Es más fácil de entender que calcular las semanas. A cambio, hay que apuntar cada día que se trabaja |
| `Timetable` solo tiene `shiftsOn` | Se quitó un método que sumaba las horas, porque aún no hacía falta |
| Los servicios se comunican solo por HTTP, sin ActiveMQ | Está en los apuntes: se vio en clase, pero aquí no se usa |
| Entre servicios no se comparten clases, solo el UUID | Cada servicio es un proyecto independiente |
| `Employee` es la persona que trabaja y `User` es su cuenta | En clase, la palabra `User` solo se usa cuando hay un software |
| El registro no pide la edad, el teléfono ni el puesto | La edad no se usa para nada. El teléfono y el puesto son de `Employee`, porque son de la persona como trabajadora. Los apuntes pedían los tres |
| El rol es un atributo de `Employee`, no una clase | Está en los apuntes de clase |
| En user-service, una clase de SQL por tabla, en vez de un solo `MySqlDialect` | Son tres tablas, y la clase pasaría de 60 líneas. En el ajedrez basta una porque cada servicio tiene una tabla |
| `SessionHandler` devuelve solo el id de la cuenta | En el ajedrez devolvía el usuario entero. Aquí no hace falta más |
| Al entregar, los servicios también irán en Docker | Lo pidió catthyy25. Así el profesor rellena el `.env` una vez, y no las variables de cada `Main` |

Las decisiones que aún hay que tomar están en [pendiente.md](pendiente.md#decisiones-por-tomar).

## Historial

| Fecha | Qué se hizo |
|---|---|
| 24 nov | Se crea el proyecto, con los seis servicios y las carpetas de la arquitectura hexagonal |
| 29 dic | Turnos y horarios corrido, partido y de guardias, con sus tests. Se corrigen los `pom.xml`, los nombres de los paquetes y el `.gitignore` |
| 29 dic | Se crea esta documentación |
| 30 dic | Horario rotatorio, contrato, estado del contrato y operaciones de crear un contrato, con su validación, y crear un horario, y lectura del horario corrido desde JSON, con sus tests |
| 31 dic | Lectura del horario partido, las guardias y el rotatorio desde JSON y elección del tipo de horario. Respuesta 400 si el horario no se puede leer. Consulta de los turnos de un día y primeras rutas HTTP. Los horarios se guardan en MySQL. Ruta para crear contratos, que también se guardan. Todo con sus tests |
| 2 ene | Cuenta de usuario, reglas del registro y operación de crear la cuenta, en user-service, con sus tests. Ruta para registrarse y cuentas guardadas en MySQL. Lo mismo para crear una empresa. Añadir un empleado, con sus tests, su ruta y su tabla. Operación de entrar, en auth-service, con sus tests |
