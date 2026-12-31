# Los vídeos de las katas aplicados al control de presencia

Qué kata sirve para cada parte del proyecto. Los minutos enlazan al momento del vídeo, en el canal [@cathaysamoreno25](https://www.youtube.com/@cathaysamoreno25).

## Qué kata mirar según la tarea

| Si vas a... | Kata |
|---|---|
| Guardar horarios, contratos o fichajes en una base de datos | [6](#kata-6-bases-de-datos) |
| Poner NGINX o Docker | [5](#kata-5-nginx-consul-y-docker) |
| Crear una ruta o un caso de uso | [4](#kata-4-servidor-con-javalin) |
| Llamar de un servicio a otro, o decidir qué JSON se devuelve | [3](#kata-3-http-json-y-dto) |
| Usar ramas, `record` o constantes | [1](#kata-1-maven-git-y-refactorización) |

La kata 2, de ficheros y codificación, solo haría falta si se leen o exportan ficheros: [vídeo](https://www.youtube.com/watch?v=hBOb1vX-ogk).

## Kata 6: bases de datos

[Vídeo](https://www.youtube.com/watch?v=4TsOA7whoWc)

| Idea | Minuto | Aquí |
|---|---|---|
| `PreparedStatement` con `?` evita la inyección SQL | [1:20](https://www.youtube.com/watch?v=4TsOA7whoWc&t=80s) | `SqlRunner` y `MySqlDialect` |
| El puerto dice qué se necesita y no cómo se hace | [2:14](https://www.youtube.com/watch?v=4TsOA7whoWc&t=134s) | Un puerto para guardar horarios y otro para fichajes |
| El adaptador recibe la conexión y un `SqlDialect`, con las sentencias de cada motor | [2:33](https://www.youtube.com/watch?v=4TsOA7whoWc&t=153s) | `SqlTimetableStore` y `MySqlDialect` |
| MySQL y Adminer se arrancan con Docker Compose | [4:32](https://www.youtube.com/watch?v=4TsOA7whoWc&t=272s) | `docker-compose.yaml` |

## Kata 5: NGINX, Consul y Docker

[Vídeo](https://www.youtube.com/watch?v=uTXxrna7Lgk)

| Idea | Minuto | Aquí |
|---|---|---|
| Un `upstream` por servicio y un `location` por ruta | [1:14](https://www.youtube.com/watch?v=uTXxrna7Lgk&t=74s) | Serviría para que las tres páginas tengan una sola entrada a los servicios |
| Consul sabe qué réplicas están vivas | [0:36](https://www.youtube.com/watch?v=uTXxrna7Lgk&t=36s) | En el ajedrez no hizo falta, con pocos servicios y puertos fijos |

## Kata 4: servidor con Javalin

[Vídeo](https://www.youtube.com/watch?v=HaR-HHDu0BY)

| Idea | Minuto | Aquí |
|---|---|---|
| Parámetros en la ruta (`/hola/{name}`) y en la consulta (`?n=10`) | [1:58](https://www.youtube.com/watch?v=HaR-HHDu0BY&t=118s) | La ruta para un horario, y la consulta para filtrar fichajes por persona o fechas |
| Lo que depende de algo externo es «sucio» y va en `infrastructure` | [3:37](https://www.youtube.com/watch?v=HaR-HHDu0BY&t=217s) | Se cumple: `architecture` solo usa Java estándar |
| Un caso de uso recibe un `Input` y devuelve un `Output` | [4:02](https://www.youtube.com/watch?v=HaR-HHDu0BY&t=242s) | `CreateContractOperation`, en `operations` |
| El caso de uso recibe el serializador por el constructor | [5:40](https://www.youtube.com/watch?v=HaR-HHDu0BY&t=340s) | El serializador será un puerto |

**Receta para una ruta nueva:** crear el caso de uso, definir en `ports` lo que necesite de fuera, implementarlo en `infrastructure` y añadir una línea en `Main`.

## Kata 3: HTTP, JSON y DTO

[Vídeo](https://www.youtube.com/watch?v=lgV18mw8RtE)

| Idea | Minuto | Aquí |
|---|---|---|
| Los códigos 4xx son errores del cliente y los 5xx del servidor | [0:44](https://www.youtube.com/watch?v=lgV18mw8RtE&t=44s) | Para los errores que pide el guion, como una persona que no existe o un fichaje duplicado |
| `HttpClient`, del propio Java, hace peticiones a otro servicio | [1:37](https://www.youtube.com/watch?v=lgV18mw8RtE&t=97s) | Para que attendance-service pregunte el horario a schedule-service |
| Un DTO copia el formato del JSON y se queda en `infrastructure` | [3:20](https://www.youtube.com/watch?v=lgV18mw8RtE&t=200s) | Para no devolver nunca la contraseña de una cuenta |

## Kata 1: Maven, Git y refactorización

[Vídeo](https://www.youtube.com/watch?v=PQPhtOAE2AQ)

| Idea | Minuto | Aquí |
|---|---|---|
| Se trabaja en `develop` y se fusiona en `master` al terminar | [0:58](https://www.youtube.com/watch?v=PQPhtOAE2AQ&t=58s) | Se trabaja en `develop` |
| Un commit por cada paso | [1:27](https://www.youtube.com/watch?v=PQPhtOAE2AQ&t=87s) | El guion pide commits que muestren el avance |
| Una clase que solo tiene datos se convierte en `record` | [4:12](https://www.youtube.com/watch?v=PQPhtOAE2AQ&t=252s) | `Shift` y los tres horarios |

## De dónde sale

Las ideas y los minutos vienen de `doc/videos-clase.md` de chess-software, que se hizo con las transcripciones. Para este proyecto no se han vuelto a ver los vídeos.
