# ComandosSencillos (Paper 26.1.2, Java 25)

## Compilar
- Con Gradle 9.1 o superior: `gradle build`
- Con IntelliJ IDEA: abre la carpeta y ejecuta la tarea `build`.
- Sin instalar nada: sube la carpeta (incluida `.github`) a un repositorio de GitHub,
  abre la pestaña Actions y descarga el artefacto "ComandosSencillos".

El `.jar` queda en `build/libs/`. Cópialo a `plugins/` y reinicia el servidor.

## Comandos
Jugadores: /tpa, /tpahere, /tpaccept, /tpdeny, /tpacancel, /tptoggle,
/msg, /tell, /w, /r, /home, /sethome, /delhome, /homes, /spawn, /back

Solo OP: /gestioncomandos, /setspawn, /bando (crear, borrar, asignar, quitar, lista)

## Notas
- Desactivar un comando lo desactiva para todos, también para los OP.
- Los OP no esperan al teletransportarse, no tienen límite de casas y
  pueden enviar TPA a quien tenga /tptoggle.
- /back vuelve al punto anterior a un teletransporte del plugin o al lugar de tu muerte.
- Ajustes en `plugins/ComandosSencillos/config.yml` (reinicia tras cambiarlos).
