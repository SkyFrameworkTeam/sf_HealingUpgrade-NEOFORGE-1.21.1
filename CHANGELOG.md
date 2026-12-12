# Changelog

## 2.0.0

- **Cambio incompatible:** el mod id pasa de `healingupgrade` a `sf_healingupgrade`, para seguir la convención de nombres SkyFramework (`sf_`). El ítem pasa a ser `sf_healingupgrade:healing_upgrade`, la config `config/sf_healingupgrade.json` y el comando `/sf_healingupgrade reload`. En mundos donde ya se usaba la versión 1.x desaparecerán las mejoras ya fabricadas.
- El jar se llama `sf_sophisticatedbackpacks-cobblemon-healing-upgrade-*.jar`.

## 1.1.0

- Primera versión para NeoForge 1.21.1, con las mismas funciones que la de Fabric.
- La mejora ya se puede colocar en la mochila: está en el tag `#sophisticatedbackpacks:upgrade`.
- Aparece en la pestaña creativa de Sophisticated Backpacks junto a las demás mejoras.
- Nueva textura con el estilo de las mejoras de Sophisticated Backpacks.
- Nombre del mod: "Sophisticated Backpacks: Cobblemon Healing Upgrade".
- La receta se configura en `config/sf_healingupgrade.json` (sección `recipe`, admite ítems y tags) y se
  aplica con `/reload`.
- Nueva receta por defecto: 2 lingotes de oro, Máquina de Curación, Hiperpoción, Base de mejora, Cura Total y
  diamante.
- Cooldown por defecto de 10 minutos, con cuenta atrás en el propio botón "Curar equipo".

## 1.0.0

- Primera versión: Healing Upgrade para Sophisticated Backpacks que cura el equipo Pokémon de Cobblemon.
