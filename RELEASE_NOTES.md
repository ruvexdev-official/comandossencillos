# Notas de versión

## 1.3.0: Líderes y bases

### Novedades
- `/bando lider` para nombrar al líder de cada bando.
- `/base`, `/setbase` y `/delbase` para la base compartida.
- Interruptor `/base` en `/gestioncomandos`.

### Cambios
- `/tpa` entre miembros del mismo bando ya no requiere aceptación.
- Aviso al pedir o recibir un TPA de alguien ajeno al bando.

### Cómo actualizar desde 1.2.0
Sustituye el `.jar` y reinicia. Los datos existentes se conservan.

---

## 1.2.0: Integración con TAB

### Novedades
- Placeholders para PlaceholderAPI: `%murcialand_prefijo%`, `%murcialand_bando%` y `%murcialand_orden%`.
- Configuración de TAB para Murcialand 4: cabecera, pie, marcador lateral y orden por bando.

### Cambios
- Con TAB y PlaceholderAPI instalados, el plugin deja de crear equipos propios y TAB muestra el prefijo.
- `PlaceholderAPI` y `TAB` se declaran como dependencias opcionales.

### Cómo actualizar desde 1.1.0
1. Para el servidor y haz copia de `plugins/`.
2. Sustituye el `.jar` 1.1.0 por el 1.2.0.
3. Copia `tab/config.yml` y `tab/groups.yml` a `plugins/TAB/`.
4. Arranca el servidor y comprueba `/papi list`.

Conserva la carpeta `plugins/ComandosSencillos/`: tus datos siguen siendo válidos.

### A tener en cuenta
- Si sustituyes la configuración de TAB, se pierden tus ajustes anteriores.
- Instala las versiones de TAB y PlaceholderAPI compatibles con 26.1.2.

---

## 1.1.0: Bandos

### Novedades
- Comando `/bando` para crear, borrar, asignar, quitar y listar bandos (OP).
- Prefijo de color sobre la cabeza y en la lista de jugadores.
- Once colores disponibles y asignación a jugadores desconectados que ya hayan entrado.

---

## 1.0.0: Primera versión

### Novedades
- TPA: `/tpa`, `/tpahere`, `/tpaccept`, `/tpdeny`, `/tpacancel`, `/tptoggle`.
- Mensajes privados: `/msg`, `/tell`, `/w`, `/r`.
- Casas y spawn: `/sethome`, `/home`, `/delhome`, `/homes`, `/spawn`, `/setspawn`.
- `/back` y menú `/gestioncomandos`.
- Espera antes del teletransporte, cancelable al moverse o recibir daño.
