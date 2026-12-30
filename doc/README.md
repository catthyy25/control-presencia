# Documentación de control-presencia

Memoria del proyecto: qué está hecho, por qué está hecho así y qué falta. Sirve para retomar el trabajo sin tener que explicarlo todo otra vez.

| Documento | Para qué sirve |
|---|---|
| [CLAUDE.md](../CLAUDE.md) | Resumen del proyecto, comandos comprobados y forma de trabajar |
| [estado.md](estado.md) | Qué hay hecho en cada servicio, decisiones tomadas e historial |
| [reglas-de-asistencia.md](reglas-de-asistencia.md) | Reglas de horarios y fichajes, en qué clase está cada una y cuáles faltan |
| [arquitectura.md](arquitectura.md) | Carpetas, servicios, modelo y rutas previstas |
| [temario.md](temario.md) | Lo que piden los apuntes de clase y dónde se aplica en el código |
| [videos-clase.md](videos-clase.md) | Lo que enseña cada kata del canal y cómo usarlo aquí |
| [pendiente.md](pendiente.md) | Lo que falta por hacer, en orden |

Esto no es el README que se entrega. Ese va en la raíz del proyecto, y lo que debe contener está en [pendiente.md](pendiente.md#readme-de-la-raíz).

## Cómo se mantiene

Al terminar cada cosa (una regla, una ruta, un servicio):

1. Pasarla de `pendiente.md` a `estado.md`, y añadir una línea al historial.
2. Si es una regla de horarios o fichajes, cambiar su estado en `reglas-de-asistencia.md`.
3. Si cambia una ruta, un puerto o una carpeta, actualizar `arquitectura.md`.
4. Si se usa un concepto nuevo de clase, añadirlo a `temario.md`.
5. Si se aplica algo de una kata, cambiar su fila en `videos-clase.md`.

Si un documento y el código no coinciden, manda el código. Aquí no se escriben contraseñas, el contenido del `.env` ni datos de personas reales.

Última revisión: 30 de diciembre de 2026.
