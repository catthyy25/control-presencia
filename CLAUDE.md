# control-presencia

Aplicación general de control de presencia: un propietario crea su empresa, define los horarios y
añade a sus empleados, y los empleados fichan. Es un proyecto individual de Ingeniería de Software 2 (ULPGC).
Este archivo describe el proyecto, pero manda el código: si algo no está programado, dilo y no lo des por hecho.

## Qué leer según la tarea

| Si vas a... | Lee |
|---|---|
| Saber qué está hecho o por qué se decidió algo | `doc/estado.md` |
| Elegir la siguiente tarea | `doc/pendiente.md` |
| Tocar turnos, horarios o fichajes | `doc/reglas-de-asistencia.md` |
| Tocar rutas, servicios o carpetas | `doc/arquitectura.md` |
| Escribir código nuevo o justificar el diseño en clase | `doc/temario.md` |
| Buscar cómo se hizo algo en una kata | `doc/videos-clase.md` |
| Actualizar la documentación | `doc/README.md` |

## Tecnologías

- Java 27 (`maven.compiler.source` y `target` en cada `pom.xml`).
- Maven multimódulo, `software.ulpgc:control-presencia:1.0`. Sin Maven Wrapper.
- JUnit Jupiter 6.1.3 y AssertJ 3.27.7, solo para tests, en `schedule-service`, `user-service` y `auth-service`.
- En `schedule-service` y `user-service`: Gson 2.15.0, Javalin 7.2.4, slf4j-simple 2.0.20 y mysql-connector-j 26.10.0.
- MySQL 8.4 y Adminer con Docker (`docker-compose.yaml`).

## Carpetas

| Carpeta | Qué hay |
|---|---|
| `pom.xml` | POM padre con los seis módulos |
| `schedule-service` | Turnos y horarios, con sus tests |
| Los otros cinco `*-service` | Módulos de usuarios, autenticación, fichajes, incidencias y calendario |
| `doc` | Documentación |

Dentro de cada servicio, en `src/main/java/software/ulpgc/<servicio>/`:

- `architecture/`: `model`, `domain`, `operations` y `ports`.
- `infrastructure/`: adaptadores de `persistence` y `serialization`.

## Comandos

Probados en este equipo con PowerShell, desde la raíz. `mvn` no está en el PATH: se usa el Maven 3.9.16
de IntelliJ. Hace falta el JDK 27, porque con el 25 falla con `invalid target release: 27`.

Preparar la terminal (solo afecta a esa ventana):

```powershell
$env:JAVA_HOME = "$HOME\.jdks\openjdk-27"
$mvn = "C:\Program Files\JetBrains\IntelliJ IDEA 2026.2.2\plugins\maven-plugin\lib\maven3\bin\mvn.cmd"
```

| Para | Comando |
|---|---|
| Compilar todo | `& $mvn -o compile` |
| Todos los tests | `& $mvn -o test` |
| Una clase de test | `& $mvn -o test -pl schedule-service "-Dtest=ShiftTest"` |
| Generar los `.jar` | `& $mvn -o package` |

- `-o` usa solo las dependencias ya descargadas. Sin `-o`, para descargarlas, no se ha probado.
- `install` no se ha probado, porque escribe en el repositorio local de Maven (`~/.m2`).
- Arranque: schedule-service (8080) y user-service (8081) se arrancan con su `Main` desde IntelliJ. Necesitan MySQL encendido y las variables `MYSQL_USER` y `MYSQL_PASSWORD`. Los pasos están en `doc/arquitectura.md`. Los demás `Main` no tienen método `main`.

## Reglas de asistencia en el código

Rutas desde `schedule-service/src/main/java/software/ulpgc/scheduleservice/architecture/model`.

| Regla | Archivo |
|---|---|
| Un turno tiene hora de entrada y de salida. Si la salida no es posterior a la entrada, acaba al día siguiente; si son iguales, dura 24 horas | `Shift.java` |
| Un horario dice qué turnos hay en una fecha; si no se trabaja, la lista está vacía | `Timetable.java` |
| Horario corrido: un turno en los días de la semana elegidos | `timetables/ContinuousTimetable.java` |
| Horario partido: turno de mañana y de tarde en los días de la semana elegidos | `timetables/SplitTimetable.java` |
| Guardias: un turno solo en fechas concretas | `timetables/OnCallTimetable.java` |
| Rotatorio: un cuadrante con el turno de cada fecha. La clase no calcula las semanas | `timetables/RotatingTimetable.java` |
| Un contrato vale desde su primer día hasta el último, incluidos. Siempre tiene fecha de fin | `Contract.java` |

## Convenciones

- **Arquitectura hexagonal:** `infrastructure` depende de `architecture`, nunca al revés. `architecture` solo
  usa Java estándar y clases propias, sin librerías externas.
- **Interfaces:** en `model` si son un concepto del dominio (`Timetable`); en `ports` si describen algo que
  se necesita del exterior.
- **Nombres:** código, tests (también sus datos) y commits en inglés. Los `.md`, en español. Se usan los nombres del
  ajedrez, como `Operation` y `CreateContractOperation`. Paquetes en minúsculas y sin guiones (`scheduleservice`).
- **Estilo:** `record` para los datos, métodos de una o dos líneas con nombres que se explican solos, detalles en métodos
  privados, método de fábrica `of` (`Shift.of("08:00", "15:00")`) y sin comentarios.
- **Tests:** en `src/test/java/tests`, clases `<Clase>Test`, métodos `should...` con `@DisplayName` en inglés
  y `assertThat` de AssertJ.
- **Commits:** una frase en inglés que empieza por verbo (`Add shifts and timetables`).

## Forma de trabajar

- Una sola cosa cada vez. Si es grande, primero un plan corto.
- Enseñar el código antes de incluirlo y esperar el visto bueno.
- Seguir el estilo que ya hay y no añadir nada que no se haya pedido.
- Probar los cambios antes de darlos por terminados y decir si algo falla. Los tests se pasan siempre con Java 27.
- Explicar en pocas frases qué se ha hecho y por qué, con un ejemplo de lo que vería una persona y comparándolo
  con el ajedrez. Pocas clases nuevas cada vez.
- No hacer commit ni push, añadir dependencias, cambiar la base de datos ni borrar datos sin preguntar.

## Seguridad

- No escribir nunca contraseñas, claves ni el contenido del `.env`.
- No usar datos reales de personas en tests, ejemplos ni logs.
