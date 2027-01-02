# Arquitectura

## Idea general

Arquitectura hexagonal: las reglas de horarios y fichajes no conocen HTTP, JSON ni la base de datos. Cada servicio es un módulo Maven con su `pom.xml` y su `Main`.

```
architecture/        lo esencial, sin librerías externas
  model/             objetos de la realidad (Shift, Timetable)
  domain/            reglas
  operations/        casos de uso (CreateContractOperation)
  ports/             interfaces hacia fuera
infrastructure/      lo que depende de fuera
  persistence/       guardar y leer datos
  serialization/     convertir objetos en texto y al revés
Main                 une las piezas y define las rutas
```

La regla importante: `infrastructure` depende de `architecture`, nunca al revés.

Por ahora solo hay clases en schedule-service, user-service y auth-service. En auth-service están `LoginOperation`, `Response`, `Operation` y el puerto `SessionHandler`. En user-service están `User`, `Organization`, `Employee`, `UserValidator`, `CreateUserOperation`, `CreateOrganizationOperation`, `CreateEmployeeOperation`, sus puertos y, en `infrastructure/adapters`, `security`, que cifra la contraseña, y las mismas carpetas que en schedule-service menos `dtos`. En schedule-service, en `architecture` están `model`, `domain`, `operations`, `ports` y la interfaz `Operation`. En `infrastructure/adapters` están `deserialization`, que convierte JSON en objetos con Gson, `dtos`, los datos tal como llegan en el JSON, `serialization`, que convierte objetos en JSON, y `persistence`, que guarda los horarios y los contratos en MySQL. `JavalinContextInput` lee los datos de cada petición. Lo demás son carpetas vacías, que git no guarda: en una copia nueva del repositorio no aparecen hasta que tengan archivos.

En attendance-service, auth-service y calendar-service, `persistence` y `serialization` están dentro de `infrastructure/adapters`. En los otros tres están directamente en `infrastructure`. Falta elegir una de las dos formas.

## Servicios

| Servicio | De qué se encargará |
|---|---|
| user-service | Cuentas, empleados y empresas |
| auth-service | Inicio de sesión |
| schedule-service | Contratos, horarios y turnos |
| attendance-service | Fichajes, horas trabajadas e histórico |
| incident-service | Retrasos, ausencias y olvidos de fichaje |
| calendar-service | Días laborables, festivos y vacaciones |

Cada servicio tendrá un puerto distinto. Los dos primeros están en uso y los demás son una propuesta:

| Servicio | Puerto |
|---|---|
| schedule-service | 8080 |
| user-service | 8081 |
| auth-service | 8082 |
| attendance-service | 8083 |
| incident-service | 8084 |
| calendar-service | 8085 |

Se comunicarán solo por HTTP y no compartirán clases, solo el UUID de cada cosa. Por ejemplo, un contrato guarda el UUID del empleado y el de la empresa, no los objetos.

## Modelo

### Lo que existe

```mermaid
classDiagram
    class Timetable {
        <<interface>>
        shiftsOn(LocalDate) List~Shift~
    }
    class Shift {
        start
        end
        duration()
        endsNextDay()
    }
    class Contract {
        id
        employeeId
        organizationId
        timetableId
        start
        end
        covers(LocalDate) boolean
    }
    class ContractStatus {
        date
        isActive() boolean
    }
    class ContractState {
        <<enumeration>>
        Active
        Suspended
        Finished
    }
    Contract ..> Timetable : timetableId
    ContractStatus --> Contract
    ContractStatus --> ContractState
    Timetable <|.. ContinuousTimetable
    Timetable <|.. SplitTimetable
    Timetable <|.. OnCallTimetable
    Timetable <|.. RotatingTimetable
    ContinuousTimetable --> Shift
    SplitTimetable --> Shift
    OnCallTimetable --> Shift
    RotatingTimetable --> Shift
```

### Lo previsto

Sale del diagrama de los apuntes de clase y aún no está programado. El reparto por servicios es la propuesta de esos apuntes.

| Clase | Qué es | Servicio |
|---|---|---|
| `Contact` | El teléfono y el correo del empleado | user-service |
| `Building` | El edificio donde trabaja el empleado | user-service |

## Rutas

### Las que existen

schedule-service, en el puerto 8080:

| Método y ruta | Qué hace | Respuestas |
|---|---|---|
| `POST /timetables` | Crea un horario con el JSON que llega y devuelve su UUID | 201. 400 si el horario no es válido |
| `GET /timetables/{id}/shifts?date=2027-01-04` | Devuelve los turnos de ese día, uno por línea (`09:00-13:00`). Vacío si no se trabaja | 200. 404 si el horario no existe. 400 si la fecha está mal o falta |
| `POST /contracts` | Crea un contrato y devuelve su UUID | 201. 404 si el horario no existe. 400 si falta un dato, no es válido o el JSON está mal escrito |

Un contrato se crea con este JSON:

```json
{"employeeId": "11111111-1111-1111-1111-111111111111", "organizationId": "22222222-2222-2222-2222-222222222222", "start": "2027-01-04", "end": "2027-06-30", "timetableId": "<id del horario>"}
```

El JSON de un horario cambia según el tipo de horario:

```json
{"type": "Continuous", "start": "08:00", "end": "15:00", "days": ["MONDAY"]}
{"type": "Split", "morningStart": "09:00", "morningEnd": "13:00", "afternoonStart": "17:00", "afternoonEnd": "21:00", "days": ["MONDAY"]}
{"type": "OnCall", "start": "20:00", "end": "08:00", "dates": ["2027-01-04"]}
{"type": "Rotating", "shifts": [{"date": "2027-01-04", "start": "07:00", "end": "15:00"}]}
```

user-service, en el puerto 8081:

| Método y ruta | Qué hace | Respuestas |
|---|---|---|
| `POST /users` | Crea una cuenta y devuelve su UUID | 201. 409 si el usuario o el correo ya existen. 400 si falta un dato, no es válido o el JSON está mal escrito |
| `POST /organizations` | Crea una empresa y devuelve su UUID | 201. 404 si el propietario no existe. 400 si falta el nombre o el JSON está mal escrito |
| `POST /employees` | Añade una cuenta como empleada de una empresa y devuelve su UUID | 201. 404 si la cuenta o la empresa no existen. 409 si ya está en la empresa. 400 si falta el puesto o el teléfono, o el JSON está mal escrito |

```json
{"name": "Ana", "email": "ana@example.com", "username": "ana_shop", "password": "<contraseña>"}
{"name": "Shop", "ownerId": "<id de la cuenta>"}
{"userId": "<id de la cuenta>", "organizationId": "<id de la empresa>", "role": "Seller", "phone": "<teléfono>"}
```

### Las previstas

Son las que aparecen en los apuntes, con el estilo REST visto en clase:

| Método y ruta | Qué hará |
|---|---|
| `GET /timetables/{id}` | Devolver un horario |
| `POST /attendances` | Crear la jornada del día. El sistema genera su UUID |
| `PUT /attendances/{id}` | Registrar un fichaje en esa jornada |

Cuando una ruta exista, aquí se apuntan también su puerto, su cuerpo JSON, sus respuestas y sus errores, porque el guion pide documentar ese contrato.

## Lo que exige el guion

- Las páginas no escriben en la base de datos: hablan con los servicios por HTTP, a través de un adaptador que se pueda sustituir.
- Los servicios no dependen de las páginas.
- El dominio de horarios no se mezcla con HTTP ni con la base de datos.
- El cálculo de presencia va en casos de uso o en el dominio, con nombres claros.
- La base de datos queda detrás de un puerto.
- No hay rutas absolutas ni configuración fija de un ordenador concreto.

## Cómo compilar y probar

Los comandos comprobados están en [CLAUDE.md](../CLAUDE.md#comandos). Se pueden arrancar schedule-service y user-service, cada uno ejecutando su `Main`. Antes hay que:

1. Copiar `.env.example` como `.env` y rellenar los tres valores. Git ignora el `.env`. Lo lee Docker, no Java.
2. Encender MySQL y Adminer con `docker compose up -d`. Adminer se abre en `http://localhost:8092`.
3. Poner `MYSQL_USER` y `MYSQL_PASSWORD`, con los mismos valores, en la configuración de ejecución de cada `Main`.

Usan los puertos 8080 y 8081, los mismos que game-service y player-service del ajedrez: no pueden estar encendidos a la vez.

| Síntoma | Causa y solución |
|---|---|
| `invalid target release: 27` | Maven está usando otra versión de Java. Hay que poner `JAVA_HOME` en el JDK 27 |
| `mvn` no se reconoce | No está en el PATH. Se usa el Maven que trae IntelliJ |
