# Design — Sophisticated Backpacks: Cobblemon Healing Upgrade

This file only contains what is recorded in the code and in my project notes. Sections marked TODO are for me to write.

## Why this mod exists (the problem it solves on my server)

TODO(Javi): explain what was missing on your server and why you wanted it.

## Key design decisions

- Sophisticated Backpacks upgrade that heals your Cobblemon party from the backpack.
- Recipe is configurable: a custom `config_shaped` serializer returns a vanilla ShapedRecipe built from the config and is re-read on `/reload`.
- Cooldown (default 600 s) is synced to the client with an S2C payload and shown on the button.
- The item had to be added to `#sophisticatedbackpacks:upgrade`, otherwise the backpack refuses it.
- License GPL-3.0 because it builds on Sophisticated Backpacks (GPL).
- No Forge 1.21.1 version: neither Cobblemon nor Sophisticated Backpacks exist for Forge 1.21.1.

## Permissions

No commands. TODO(Javi): describe any other permission rules (owner checks, claims, config).

## Naming and versioning

- Naming: every SkyFramework mod starts with `sf_` (project folder, mod id and jar name). Rule set on 2026-10-28.
- Versioning: `mod_version` in `gradle.properties` (the loader is part of the version, e.g. `1.0.0-NEOFORGE`).
- Jar names follow `sf_<id>-<loader>-<minecraft>-<version>.jar` in the newer mods.

## More detailed notes

- [README.md](README.md)
