# Lo que falta por hacer

En orden recomendado. Al terminar algo, se marca y se pasa a [estado.md](estado.md). La entrega es hacia el 12 de enero de 2027.

## Por dónde seguir

**Siguiente tarea: el inicio de sesión, en auth-service.** Registrarse, crear una empresa y añadir empleados ya están hechos. La operación de entrar, también. Falta buscar la cuenta en MySQL y la ruta `POST /login`.

**Lo próximo, paso a paso:**

1. `MySqlSessionHandler`, en auth-service: el adaptador que busca la cuenta en la tabla `users`, con el usuario o el correo, y compara la contraseña cifrada. Como en login-service del ajedrez. Aún no está escrito.
2. `Main` de auth-service, en el puerto 8082, con la ruta `POST /login`. Necesita Gson, Javalin, slf4j-simple y mysql-connector-j en su `pom.xml`: hay que pedir permiso antes.
3. Decidir cómo recuerda el sistema quién ha entrado. Está en [decisiones por tomar](#decisiones-por-tomar).

El código se enseña poco a poco en el chat. Solo se pone en la carpeta con el visto bueno de catthyy25, que también hace los commits.

**Orden:**

1. user-service y auth-service: cuentas, empresas, empleados e inicio de sesión.
2. attendance-service: el código y el QR en la tablet, que duran un minuto y cada empleado usa una vez.
3. incident-service: retrasos y ausencias.
4. Las tres páginas.
5. La entrega.

## Historia que guía el proyecto

Es una propuesta, para que cada paso sirva para algo que se vea:

1. El dueño de una tienda crea su empresa y su horario partido.
2. Contrata a Ana, un personaje inventado, con ese horario.
3. Ana entra en su cuenta con el móvil y ficha con el código de la tablet.
4. Llega tarde: ve «Entrada a las 09:20».
5. El dueño ve el retraso y quién está presente.

Quedan fuera la geolocalización, las nóminas y las vacaciones.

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

- [ ] `JAVA_HOME` apunta al JDK 25. Mientras siga así, hay que cambiarlo en cada terminal, como explica `CLAUDE.md`.
- [ ] Poner `persistence` y `serialization` en el mismo sitio en todos los servicios: dentro de `infrastructure/adapters` o directamente en `infrastructure`.
- [ ] Conectar el repositorio a GitHub. Hasta entonces, los commits solo están en un ordenador.

## 1. schedule-service

- [ ] Excepciones a un horario. El guion las nombra y la rúbrica las cuenta.

## 2. user-service y auth-service

- [ ] Perfil: consultar y cambiar los datos de la cuenta.
- [ ] Comprobar que solo el propietario de la empresa añade empleados. Necesita el inicio de sesión.
- [ ] Sacar el propietario de la sesión, y no del JSON, al crear una empresa.
- [ ] Inicio de sesión con el usuario o el correo, más la contraseña.
- [ ] Que solo el propietario pueda cambiar su empresa.

## 3. attendance-service

- [ ] Generar el código de cada empresa: 6 cifras, también como QR, válido un minuto.
- [ ] Pantalla para la tablet de la empresa, que muestra el código y el QR y los cambia cada minuto.
- [ ] Fichar desde el móvil, con la sesión iniciada: el empleado escanea el QR o escribe el número. Se comprueba que el código es de su empresa, que no ha caducado y que esa persona no lo ha usado ya.
- [ ] Fichar la entrada y la salida. De cada fichaje se guardan fecha, hora, persona, tipo y origen.
- [ ] Estado actual, histórico y horas trabajadas.
- [ ] Guardar también las modificaciones, para saber qué se cambió. La rúbrica pide trazabilidad.

Propuesta para que el móvil lea el QR sin programar un lector: el QR lleva una dirección web con el código dentro, y el móvil la abre con su cámara. El móvil y el ordenador tienen que estar en la misma wifi, y la dirección lleva la IP del ordenador, no `localhost`. Esa IP no se escribe en el código: va en la configuración.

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

Además, junto a las páginas:

- [ ] NGINX: servir las tres páginas y repartir las peticiones a cada servicio, para que todo tenga una sola entrada. Como `frontend/nginx.conf` y `docker-compose.yaml` en el ajedrez. El guion no lo pide: se usa por comodidad y porque se vio en la [kata 5](videos-clase.md#kata-5-nginx-consul-y-docker).

## 6. Entrega

- [ ] Datos de prueba con los tres casos del guion: oficina, tienda o restaurante, y hospital. Sin datos de personas reales.
- [ ] Configuración de ejemplo sin contraseñas, para que el profesor pueda arrancarlo.
- [ ] Meter también los servicios en Docker, para que todo arranque con el `.env` y `docker compose up`, sin poner variables en IntelliJ. Lo pidió catthyy25. En el ajedrez solo están en Docker MySQL, Adminer y NGINX.
- [ ] `README.md` en la raíz.
- [ ] Diagrama de clases UML.
- [ ] Prueba desde una copia limpia, y otra reiniciando los servicios para ver que los datos siguen.
- [ ] Repositorio público en GitHub llamado `control-presencia`, con la versión final en la rama principal. Ahora `master` solo tiene el primer commit y todo está en `develop`.

## Si sobra tiempo

- calendar-service: festivos y vacaciones. El guion los pone como ejemplo de idea propia.
- Justificar incidencias.

## Decisiones por tomar

- **¿Cómo recuerda el sistema quién ha entrado?** En el ajedrez no hay sesión segura: el navegador guarda los datos y los servicios se los creen. Aquí, con eso, alguien podría fichar por otra persona. La propuesta es que, al entrar, auth-service cree un identificador de sesión al azar y los demás servicios lo comprueben.
- **¿Hacer antes la página de registrarse y entrar?** Se ha propuesto hacerla justo después del inicio de sesión, para ver algo antes que las otras páginas.
- **¿Qué servicio crea y comprueba el código de fichar?** En los apuntes lo comprueba auth-service. En el diseño propuesto después, lo genera attendance-service.
- **¿Cuál es la idea propia?** Es obligatoria. Se ha propuesto fichar con un código o QR que cambia cada minuto y solo se ve en la empresa, para demostrar que el empleado está allí. Va junto con la empresa configurable.
- **¿Qué puerto usa cada servicio?** Cada uno necesita el suyo para poder encenderlos a la vez. schedule-service usa el 8080. La propuesta para los demás está en [arquitectura.md](arquitectura.md#servicios).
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

Texto para los límites conocidos:

> **Límite conocido:** un compañero presente en la empresa podría enviar el código a otra persona, que tendría menos de un minuto para usarlo. Para reducirlo, el código caduca y el responsable puede ver quién está presente. Una mejora futura sería exigir la conexión a la wifi de la empresa.

> **Horario rotatorio:** la rotación está en los datos, no en la clase. Hay que apuntar el turno de cada fecha, porque el programa no calcula las semanas.

> **Contratos:** todos necesitan fecha de fin. No hay contratos indefinidos.

> **Contraseñas:** se guardan con SHA-256, sin sal. Dos contraseñas iguales dan el mismo hash, y una fácil se puede adivinar probando. En una aplicación real se usaría uno más lento y con sal, como bcrypt.

## Cómo se evalúa

| Criterio | Peso |
|---|---|
| Cumplimiento funcional | 25 % |
| Modelo de horarios y dominio | 20 % |
| Arquitectura de sistema y backend | 20 % |
| Persistencia y trazabilidad | 15 % |
| README | 15 % |
| Verificación | 5 % |
