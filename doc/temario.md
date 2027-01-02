# El temario aplicado al proyecto

Qué pide cada tema de clase y dónde se ve en el código. Útil para justificar el diseño.

Lo que se explica en los vídeos de las katas está en [videos-clase.md](videos-clase.md).

## Principios

| Concepto | En pocas palabras | En el proyecto |
|---|---|---|
| Responsabilidad única (SRP) | Una clase, una sola razón para cambiar | `Shift` sabe de horas y cada horario sabe qué días se trabaja. `ContractValidator` comprueba los datos y `CreateContractOperation` crea el contrato. En user-service, el SQL de cada tabla está en su propia clase |
| Abierto/cerrado (OCP) | Ampliar sin modificar lo que ya funciona | Un tipo de horario nuevo es una clase nueva. No se tocan `Timetable` ni los otros horarios. En `UserValidator`, una regla nueva es una línea más en la lista. Para leerlo del JSON se añade su lector al `Map` de `JsonTimetableDeserializer`, sin cambiar esa clase |
| Sustitución de Liskov (LSP) | Cualquier subtipo vale donde se espera el tipo | En `TimetableTest`, los horarios se usan como `Timetable`. También en `RotatingTimetableTest` |
| Segregación de interfaces (ISP) | Interfaces pequeñas | `Timetable` tiene un solo método. `SqlTimetableStore` y `SqlContractStore` piden cada uno solo las sentencias que usan, y `MySqlDialect` cumple las dos interfaces. En user-service, cada tabla tiene su clase, como `MySqlUserDialect` |
| Inversión de dependencias (DIP) | Depender de interfaces, no de detalles | `CreateContractOperation` recibe `ContractStore` y `TimetableStore` por el constructor. Sus tests usan almacenes en memoria. `Main` es el único sitio donde se elige el almacén. `LoginOperation` recibe un `SessionHandler` y no sabe dónde están las cuentas |
| Composición sobre herencia | Tener un objeto en vez de heredar | `SplitTimetable` contiene dos `Shift`. Ningún horario hereda de otro |
| DRY | No repetir código | La duración de un turno se calcula solo en `Shift` |
| YAGNI | No añadir lo que aún no hace falta | Se quitó de `Timetable` un método que sumaba horas y nadie usaba |

**Inyección e inversión no son lo mismo.** Inyección es recibir el objeto por el constructor en vez de crearlo dentro. Inversión es que lo que recibes sea una interfaz.

## Patrones

| Patrón | Qué resuelve | En el proyecto |
|---|---|---|
| Factory Method | Crear objetos con un método estático | `Shift.of("08:00", "15:00")` |
| Command | Cada acción es un objeto | `CreateContractOperation` implementa `Operation` y se lanza con `execute` |
| Adapter | Aislar una librería detrás de una interfaz propia | Los lectores de JSON, como `JsonSplitTimetableDeserializer`, esconden Gson detrás de `TimetableDeserializer`. `JavalinContextInput` esconde Javalin detrás de `Operation.Input`. `SqlTimetableStore` esconde MySQL detrás de `TimetableStore`. `Sha256PasswordHasher` esconde el cifrado detrás de `PasswordHasher`. Falta para el QR |
| Strategy | Cambiar una parte del comportamiento pasando otro objeto | `SqlTimetableStore` recibe un `SqlDialect`. Para otra base de datos se escribe otro dialecto |

En los apuntes, Factory Method lleva el constructor privado. `Shift` es un `record` público y no puede tenerlo, así que también se puede crear con `new`.

## Otros temas

| Tema | En el proyecto |
|---|---|
| Fundamentos de la OO | `Timetable` es la abstracción «horario» y cada tipo la concreta |
| Polimorfismo | Quien llama a `shiftsOn` no sabe si el horario es corrido, partido o de guardias. No hay un `if` por tipo. `CreateTimetableOperation` tampoco sabe qué horario guarda, ni `RetrieveShiftsOperation` cuál consulta |
| Diseño por contrato | `Timetable` dice qué se puede preguntar y cada clase decide cómo responder |
| Definición de clases (`static`) | `Shift.of` es de la clase; `shift.duration()` es de cada objeto |
| Clases inmutables | Todas las del modelo son `record`. Los horarios no copian el `Set` o el `Map` que reciben: si quien lo creó lo cambia después, el horario también cambia |
| Streams | `ContractValidator` busca campos vacíos con `map` y `anyMatch` |

## Normas de código

- Clases de unas 40 líneas como mucho. Hasta 100 solo si está justificado, y avisando.
- Nombres claros: sustantivos para las clases.
- Sin comentarios ni código muerto: el código se explica solo.
- `implements` en lugar de `extends`.
- Evitar las clases mutables.
- Validar bien lo que escribe el usuario, y no ser paranoico con el resto.
- Identificadores con UUID, generados por el sistema.

Ahora mismo ninguna clase pasa de 40 líneas.
