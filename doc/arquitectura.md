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
Main                 unirá las piezas y definirá las rutas
```

La regla importante: `infrastructure` depende de `architecture`, nunca al revés.

Por ahora solo hay clases en schedule-service. En `architecture` están `model`, `domain`, `operations`, `ports` y la interfaz `Operation`. En `infrastructure/adapters` están `deserialization`, que convierte JSON en objetos con Gson, y `dtos`, los datos tal como llegan en el JSON. Lo demás son carpetas vacías, que git no guarda: en una copia nueva del repositorio no aparecen hasta que tengan archivos.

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
    Contract *--> Timetable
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
| `Employee` | La persona que trabaja, con su rol | user-service |
| `Contact` | Su teléfono y su correo | user-service |
| `User` | Su cuenta en la aplicación | user-service |
| `Organization` | La empresa | user-service |
| `Building` | El edificio donde trabaja el empleado | user-service |

## Rutas

Todavía no hay ninguna. Estas son las que aparecen en los apuntes, con el estilo REST visto en clase:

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

Los comandos comprobados están en [CLAUDE.md](../CLAUDE.md#comandos). Todavía no hay nada que arrancar.

| Síntoma | Causa y solución |
|---|---|
| `invalid target release: 27` | Maven está usando otra versión de Java. Hay que poner `JAVA_HOME` en el JDK 27 |
| `mvn` no se reconoce | No está en el PATH. Se usa el Maven que trae IntelliJ |
