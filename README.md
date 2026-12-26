# ComandosSencillos

**Comandos esenciales y sistema de bandos para servidores Paper, sin plugin de permisos.**

[![Compilar](https://github.com/USUARIO/ComandosSencillos/actions/workflows/build.yml/badge.svg)](https://github.com/USUARIO/ComandosSencillos/actions/workflows/build.yml)
![Paper](https://img.shields.io/badge/Paper-26.1.2-blue)
![Java](https://img.shields.io/badge/Java-25-orange)
![Versión](https://img.shields.io/badge/versión-1.3.0-green)

TPA, mensajes privados, casas, spawn y bandos en un único plugin. La administración depende solo del estado de OP.

## Índice
- [Características](#características)
- [Requisitos](#requisitos)
- [Instalación](#instalación)
- [Comandos](#comandos)
- [Bandos](#bandos)
- [Configuración](#configuración)
- [Integración con TAB](#integración-con-tab)
- [Compilación](#compilación)
- [Solución de problemas](#solución-de-problemas)
- [Descargas](#descargas)
- [Incidencias y contribuciones](#incidencias-y-contribuciones)
- [Licencia](#licencia)

## Características
- **TPA completo** con botones [Aceptar] y [Rechazar] en el chat y caducidad automática.
- **Mensajes privados** que sustituyen a `/msg`, `/tell` y `/w` de Minecraft.
- **Casas y spawn**, con límite de casas configurable.
- **Teletransporte seguro:** se cancela si el jugador se mueve o recibe daño.
- **Bandos** con prefijo de color sobre la cabeza y en la lista de jugadores.
- **Menú de gestión** para activar o desactivar comandos en caliente.

## Requisitos
| Componente | Versión | Necesario |
|---|---|---|
| Paper | 26.1.2 | Sí |
| Java | 25 | Sí |
| PlaceholderAPI | Compatible con 26.1.2 | Solo para placeholders |
| TAB | Compatible con 26.1.2 | Opcional |

## Instalación
1. Compila el proyecto (ver [Compilación](#compilación)).
2. Para el servidor.
3. Copia el `.jar` a `plugins/` y borra cualquier versión anterior.
4. Arranca el servidor.

## Comandos
`<obligatorio>` · `[opcional]`

### Teletransporte
| Comando | Descripción |
|---|---|
| `/tpa <jugador>` | Pide ir hasta un jugador |
| `/tpahere <jugador>` | Pide que un jugador venga contigo |
| `/tpaccept [jugador]` | Acepta la solicitud más reciente o la indicada |
| `/tpdeny [jugador]` | Rechaza una solicitud |
| `/tpacancel` | Cancela tu solicitud |
| `/tptoggle` | Bloquea o permite solicitudes |
| `/back` | Vuelve a tu posición anterior o al lugar de tu muerte |

### Mensajes
| Comando | Descripción |
|---|---|
| `/msg <jugador> <mensaje>` | Mensaje privado (alias: `/tell`, `/w`) |
| `/r <mensaje>` | Responde al último mensaje |

### Casas y spawn
| Comando | Descripción |
|---|---|
| `/sethome [nombre]` | Guarda una casa (por defecto, `casa`) |
| `/home [nombre]` | Va a una casa |
| `/delhome <nombre>` | Borra una casa |
| `/homes` | Lista tus casas |
| `/spawn` | Va al spawn |

### Administración (OP)
| Comando | Descripción |
|---|---|
| `/gestioncomandos` | Menú para activar y desactivar comandos |
| `/setspawn` | Fija el spawn |
| `/bando ...` | Gestiona los bandos |

Un comando desactivado lo está para todos los jugadores, incluidos los OP. La consola puede seguir usando los mensajes.

Los OP se teletransportan sin espera, no tienen límite de casas y pueden enviar solicitudes a quien haya usado `/tptoggle`.

## Bandos
| Comando | Descripción |
|---|---|
| `/bando crear <id> <color> [nombre]` | Crea un bando |
| `/bando asignar <jugador> <id>` | Asigna o cambia el bando de un jugador |
| `/bando quitar <jugador>` | Deja a un jugador sin bando |
| `/bando borrar <id>` | Borra un bando y libera a sus miembros |
| `/bando lider <id> <jugador>` | Nombra líder (lo mete en el bando si no está) |
| `/bando lista` | Muestra bandos y miembros (★ = líder) |

### Base de bando
| Comando | Quién | Descripción |
|---|---|---|
| `/base` | Miembros | Va a la base del bando |
| `/setbase` | Líder | Fija la base en tu posición |
| `/delbase` | Líder | Borra la base |

Los OP pueden usar `/setbase <id>` y `/delbase <id>` en cualquier bando.

### TPA y bandos
- `/tpa` a alguien de tu bando no requiere aceptación.
- `/tpahere` siempre requiere aceptación.
- Con jugadores ajenos a tu bando aparece un aviso.
- `/tptoggle` se respeta también dentro del bando.

```
/bando crear lobos rojo Los Lobos
/bando asignar Pepe lobos
```

- **ID:** hasta 16 caracteres (letras, números, `_` o `-`).
- **Nombre:** hasta 24 caracteres.
- **Colores:** rojo, azul, verde, amarillo, naranja, morado, rosa, celeste, blanco, gris y negro.

## Configuración
`plugins/ComandosSencillos/config.yml`. Reinicia el servidor tras editarlo.

| Clave | Por defecto | Descripción |
|---|---|---|
| `espera-teletransporte` | `3` | Segundos de espera (`0` la desactiva) |
| `caducidad-tpa` | `60` | Segundos de validez de una solicitud |
| `maximo-casas` | `3` | Casas por jugador |

Las casas, los bandos, el spawn y los interruptores se guardan en `datos.yml`. Inclúyelo en tus copias de seguridad.

## Integración con TAB
| Placeholder | Resultado |
|---|---|
| `%murcialand_prefijo%` | `[Nombre del bando] ` en color, o vacío |
| `%murcialand_bando%` | Nombre del bando, o `Sin bando` |
| `%murcialand_orden%` | ID del bando, para ordenar la lista |

La carpeta `tab/` incluye `config.yml` y `groups.yml` preparados para Murcialand 4. Copia ambos a `plugins/TAB/` (haz copia de los tuyos) y ejecuta `/tab reload`.

Con TAB y PlaceholderAPI instalados, el prefijo lo muestra TAB. En caso contrario, el plugin usa los equipos del marcador de Minecraft.

## Compilación
```bash
gradle build
```
Requiere JDK 25 y Gradle 9.1 o superior. El resultado queda en `build/libs/`.

También puedes subir el proyecto a GitHub: el flujo de `.github/workflows/build.yml` genera el `.jar` como artefacto en la pestaña **Actions**.

## Solución de problemas
| Síntoma | Qué revisar |
|---|---|
| Los placeholders salen como texto | `/version ComandosSencillos` debe ser 1.3.0 y `/papi list` debe incluir `murcialand` |
| No aparece el prefijo | El jugador tiene bando (`/bando lista`) y se copió `groups.yml` |
| Cambios de versión sin efecto | Borra el `.jar` antiguo y reinicia por completo |

## Descargas
- **Versiones publicadas:** pestaña [Releases](https://github.com/USUARIO/ComandosSencillos/releases).
- **Última compilación:** pestaña [Actions](https://github.com/USUARIO/ComandosSencillos/actions), artefacto `ComandosSencillos` (requiere iniciar sesión en GitHub).

Los cambios de cada versión están en [RELEASE_NOTES.md](RELEASE_NOTES.md).

## Incidencias y contribuciones
¿Has encontrado un fallo? [Abre una incidencia](https://github.com/USUARIO/ComandosSencillos/issues) e incluye:

- Versión de Paper y del plugin.
- Pasos para reproducirlo.
- Fragmento de la consola con el error, **sin direcciones IP ni datos privados**.

Para proponer cambios:

1. Haz un *fork* del repositorio.
2. Crea una rama: `git checkout -b mejora/mi-cambio`.
3. Comprueba que compila con `gradle build`.
4. Abre un *pull request* explicando el cambio.

## Licencia
Pendiente de definir. Mientras no haya un archivo `LICENSE`, se reservan todos los derechos.
