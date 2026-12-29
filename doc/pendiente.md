# Lo que falta por hacer

En orden recomendado. Al terminar algo, se marca y se pasa a [estado.md](estado.md). La entrega es hacia el 12 de enero de 2027.

## Por dónde seguir

**Siguiente tarea: los turnos rotatorios.** `RotatingTimetable` y sus 3 tests ya están escritos, pero no están en el proyecto:

1. catthyy25 revisa el código, que está en el chat del proyecto, y da el visto bueno o pide cambios.
2. Se incluye en schedule-service y se pasan todos los tests con Java 27.
3. Se actualizan `estado.md`, `reglas-de-asistencia.md` y `arquitectura.md`, y catthyy25 hace el commit.

Después va el contrato.

## Plan hasta la entrega

Es una propuesta y depende de lo que se tarde en revisar cada paso.

| Fechas | Qué se hace |
|---|---|
| Hasta el 31 dic | Horarios y contratos |
| 1 a 3 ene | Cuentas, empresas e inicio de sesión |
| 4 a 6 ene | Fichajes e incidencias |
| 7 a 9 ene | Las tres páginas |
| 10 y 11 ene | README, capturas, UML y prueba desde una copia limpia |
| 12 ene | Entrega |

## Arreglos pequeños

- [ ] IntelliJ usa el JDK 26 en este proyecto y los `pom.xml` piden el 27. Se cambia en la configuración del proyecto.
- [ ] `JAVA_HOME` apunta al JDK 25. Mientras siga así, hay que cambiarlo en cada terminal, como explica `CLAUDE.md`.
- [ ] Poner `persistence` y `serialization` en el mismo sitio en todos los servicios: dentro de `infrastructure/adapters` o directamente en `infrastructure`.
- [ ] Conectar el repositorio a GitHub. Hasta entonces, los commits solo están en un ordenador.

## 1. schedule-service

- [ ] Turnos rotatorios de mañana, tarde y noche.
- [ ] Contrato: une a un empleado con una empresa y su horario, entre dos fechas.
- [ ] Excepciones a un horario. El guion las nombra y la rúbrica las cuenta.
- [ ] Casos de uso y puertos: crear un horario, asignarlo y consultarlo.
- [ ] Guardar los datos y crear las rutas HTTP.

## 2. user-service y auth-service

- [ ] Registro y perfil.
- [ ] Crear una empresa y añadir empleados.
- [ ] Inicio de sesión con el usuario o el correo, más la contraseña.
- [ ] Que solo el propietario pueda cambiar su empresa.

## 3. attendance-service

- [ ] Generar el código al pulsar «Fichar»: 6 cifras o QR, a elección del empleado, válido un minuto y un solo uso.
- [ ] Puesto de fichaje de la empresa, donde se teclea el número o se escanea el QR.
- [ ] Fichar la entrada y la salida. De cada fichaje se guardan fecha, hora, persona, tipo y origen.
- [ ] Estado actual, histórico y horas trabajadas.
- [ ] Guardar también las modificaciones, para saber qué se cambió. La rúbrica pide trazabilidad.

## 4. incident-service

- [ ] Retrasos, ausencias, salidas antes de hora y olvidos de fichaje.

## Errores que hay que controlar

Los pide el guion, y cada uno necesita su test:

- [ ] La persona no existe.
- [ ] El fichaje está duplicado, o es una salida sin entrada.
- [ ] No hay horario asignado.
- [ ] La fecha está fuera del periodo.
- [ ] Faltan datos.

## 5. Páginas

El guion pide tres, separadas:

- [ ] Fichar: entrada, salida y estado actual.
- [ ] Consultar: registros por persona, día, periodo o incidencia.
- [ ] Definir horarios: corrido, partido y turnos o guardias.

## 6. Entrega

- [ ] Datos de prueba con los tres casos del guion: oficina, tienda o restaurante, y hospital. Sin datos de personas reales.
- [ ] Configuración de ejemplo sin contraseñas, para que el profesor pueda arrancarlo.
- [ ] `README.md` en la raíz.
- [ ] Diagrama de clases UML.
- [ ] Prueba desde una copia limpia, y otra reiniciando los servicios para ver que los datos siguen.
- [ ] Repositorio público en GitHub llamado `control-presencia`, con la versión final en la rama principal. Ahora `master` solo tiene el primer commit y todo está en `develop`.

## Si sobra tiempo

- calendar-service: festivos y vacaciones. El guion los pone como ejemplo de idea propia.
- Justificar incidencias.

## Decisiones por tomar

- **¿Qué servicio crea y comprueba el código de fichar?** En los apuntes lo comprueba auth-service. En el diseño propuesto después, lo genera attendance-service.
- **¿Dónde se guardan los datos?** Se ha propuesto MySQL, como en el ajedrez.
- **¿Cuál es la idea propia?** Es obligatoria. Se ha propuesto fichar con QR o código, junto con la empresa configurable.
- **¿Qué margen hay antes de contar un retraso?** El guion no lo dice.

## README de la raíz

Vale un 15 % de la nota. El guion pide que tenga:

- objetivo, versión de Java, dependencias y cómo compilar y ejecutar todo, con puertos y datos iniciales;
- estructura y clases principales;
- arquitectura en dos niveles: el sistema (páginas, servicios, base de datos y contratos) y el interior de cada servicio;
- modelo de datos y tipos de horario, con un ejemplo de cada uno;
- rutas, cuerpos JSON, respuestas y errores;
- idea propia y por qué encaja;
- capturas de fichar, consultar y definir horarios;
- pruebas realizadas y límites conocidos.

## Cómo se evalúa

| Criterio | Peso |
|---|---|
| Cumplimiento funcional | 25 % |
| Modelo de horarios y dominio | 20 % |
| Arquitectura de sistema y backend | 20 % |
| Persistencia y trazabilidad | 15 % |
| README | 15 % |
| Verificación | 5 % |
