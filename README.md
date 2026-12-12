# Sophisticated Backpacks: Cobblemon Healing Upgrade (NeoForge 1.21.1)

Versión NeoForge del mod. Tiene las mismas funciones, la misma config y los mismos textos que la versión Fabric
(`../HealingUpgrade-FABRIC-1.21.1`).

Mejora para **Sophisticated Backpacks** que cura el equipo Pokémon del jugador desde la mochila, como la
máquina de curación de **Cobblemon**.

- Mod id: `sf_healingupgrade`
- Ítem: `sf_healingupgrade:healing_upgrade`, en la pestaña creativa de Sophisticated Backpacks, después de la mejora de herrería.
- Tag: `#sophisticatedbackpacks:upgrade`. La ranura de mejoras de la mochila solo acepta ítems con este tag.
- Jar: `build/libs/sf_sophisticatedbackpacks-cobblemon-healing-upgrade-2.0.0-NEOFORGE.jar`

## Versiones

| Mod | Compilado contra | Requiere |
|---|---|---|
| Minecraft / Java | 1.21.1 / 21 | 1.21.1 |
| NeoForge | 21.1.252 | ≥ 21.1.229 |
| Cobblemon | 1.7.1+1.21.1 | ≥ 1.7.0 |
| Sophisticated Backpacks | 3.26.14 | ≥ 3.26.0 |
| Sophisticated Core | 1.5.16 | ≥ 1.5.15 |

Cobblemon para NeoForge necesita además **Kotlin for Forge**. El jugador ya lo tiene si tiene Cobblemon instalado.

## Instalación

Copia el jar en `mods/` **del servidor y de los clientes**.

## Uso

1. Fabrica la mejora y colócala en una ranura de mejoras de la mochila.
2. Abre la pestaña de la mejora (icono del ítem en el lateral) y pulsa **Curar equipo**.
3. El servidor comprueba las restricciones, cura el equipo y te avisa por el chat.
4. Mientras dura el cooldown, el botón se ve gris y muestra la cuenta atrás (**Espera 9:42**). Al pulsarlo no
   hace nada. El tiempo lo calcula el servidor y se envía al abrir la mochila y después de cada intento de curar.

## Configuración: `config/sf_healingupgrade.json`

Se crea al arrancar. Para recargarla sin reiniciar:
- `/reload` relee **todo**, incluida la receta.
- `/sf_healingupgrade reload` (nivel de permiso 2) relee todo **menos** la receta, que solo cambia con `/reload`.

```json
{
  "cooldownSeconds": 600,
  "cost": {
    "enabled": false,
    "item": "cobblemon:super_potion",
    "count": 1
  },
  "playEffects": true,
  "allowInBattle": false,
  "allowPlacedBackpacks": false,
  "recipe": {
    "pattern": ["OMO", "HBC", " D "],
    "key": {
      "O": "#c:ingots/gold",
      "M": "cobblemon:healing_machine",
      "H": "cobblemon:hyper_potion",
      "B": "sophisticatedbackpacks:upgrade_base",
      "C": "cobblemon:full_heal",
      "D": "#c:gems/diamond"
    },
    "count": 1
  }
}
```

| Campo | Significado |
|---|---|
| `cooldownSeconds` | Segundos entre curaciones, por jugador (por defecto 600 = 10 min). `0` lo desactiva. Se muestra en el botón. Se guarda en memoria, así que se reinicia al reiniciar el servidor. |
| `cost.enabled` | Si es `true`, cada curación consume `count` unidades de `item` **del inventario de la mochila**. |
| `cost.item` / `cost.count` | ID del ítem (por ejemplo `cobblemon:potion` o `minecraft:golden_apple`) y la cantidad. |
| `playEffects` | Reproduce el sonido de la máquina de curación (`CobblemonSounds.HEALING_MACHINE_ACTIVE`) y lanza partículas de corazones alrededor del jugador. |
| `allowInBattle` | Igual que la máquina: por defecto no se puede curar en combate. |
| `allowPlacedBackpacks` | Las mochilas colocadas como bloque no tienen dueño. Por defecto solo funciona con una mochila que lleves encima. |
| `recipe.pattern` | Filas de la mesa de crafteo, de 1 a 3, todas de la misma longitud. Un espacio es una casilla vacía. |
| `recipe.key` | Letra → ingrediente: un ID de ítem (`"cobblemon:revive"`) o un tag con `#` (`"#c:ingots/iron"`). Cada letra del patrón debe estar aquí y cada letra de aquí debe aparecer en el patrón. |
| `recipe.count` | Cuántas mejoras da la receta. |

Orden de las comprobaciones: dueño de la mochila → combate → ya curándose en una máquina → equipo vacío →
equipo ya curado → cooldown → coste. El coste y el cooldown solo se aplican si la curación se hace de verdad.

## Receta

Se configura en la sección `recipe` del JSON de arriba. Por defecto:

```
Lingote de oro   Máquina de Curación   Lingote de oro
Hiperpoción      Base de mejora        Cura Total
                 Diamante
```

La Hiperpoción cura PS, la Cura Total (`cobblemon:full_heal`) cura estados y la máquina aporta curar al equipo
entero. Para el oro y el diamante se usan los tags `#c:ingots/gold` y `#c:gems/diamond`, así que valen también
los de otros mods.

Cómo funciona: `data/sf_healingupgrade/recipe/healing_upgrade.json` solo contiene
`{"type": "sf_healingupgrade:config_shaped"}`. Ese tipo de receta lee la config y crea una receta con forma
**vanilla**, así que el libro de recetas, REI y JEI la muestran con normalidad. Si la config tiene un error (un
ítem inexistente, una letra sin definir…), el log muestra
`Receta de config/sf_healingupgrade.json: ...` y solo se omite esa receta. El servidor sigue funcionando.

Un datapack con un archivo en esa misma ruta sigue pudiendo sustituirla por una receta JSON normal.

## Diferencias con la versión Fabric (solo internas)

- Registro con `DeferredRegister`. `UpgradeContainerRegistry.register` se llama en `FMLCommonSetupEvent` y
  `UpgradeGuiManager.registerTab` en `RegisterMenuScreensEvent`, los mismos eventos que usa Sophisticated Backpacks.
- La red usa `RegisterPayloadHandlersEvent` y `PacketDistributor` en vez de Fabric Networking.
- La config va en `FMLPaths.CONFIGDIR`, la misma carpeta `config/`.
- El inventario de la mochila es un `IItemHandler` de NeoForge. Se sigue usando
  `InventoryHelper.extractFromInventory` de Sophisticated Core.

## Compilar

```
./gradlew build
```

Los jars de terceros **no están en el repositorio**. Descárgalos de Modrinth y cópialos en `libs/`:

- `Cobblemon-neoforge-1.7.1+1.21.1.jar`
- `sophisticatedbackpacks-1.21.1-3.26.14.2222.jar`
- `sophisticatedcore-1.21.1-1.5.16.2422.jar`
- `kotlinforforge-5.12.0-all.jar` (solo para `runServer`/`runClient`)

## Pruebas

En NeoForge **sí** funcionan `./gradlew runServer` y `./gradlew runClient` con Cobblemon, porque NeoForge usa los
nombres de Mojang también en producción.

Verificado:
- El servidor arranca con todas las dependencias.
- El ítem queda registrado y tiene el tag de mejoras de SB.
- Se genera la config con la receta por defecto.
- La receta carga, y con un ingrediente inválido da un error claro sin tumbar el servidor.
- `/sf_healingupgrade reload` y `/reload` funcionan.
- El cliente llega al menú principal sin errores.

Falta probar en una partida real: la pestaña, el botón, la cuenta atrás y la curación.

## Licencia

[GPL-3.0](LICENSE). Este mod extiende Sophisticated Backpacks y Sophisticated Core (GPL-3.0). Cobblemon es MPL-2.0.

## Links

- Issues and suggestions: https://github.com/SkyFrameworkTeam/SkyFrameworkMods-Issues/issues
- Discord: TODO(Javi): add the SkyFramework Discord invite.
- How this mod was made (AI assistance): [AI_DISCLOSURE.md](AI_DISCLOSURE.md)
- Design notes: [DESIGN.md](DESIGN.md)
