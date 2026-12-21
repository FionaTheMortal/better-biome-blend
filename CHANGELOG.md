# Changelog

Matching `mod.version` in stonecutter.properties.toml. 

## 1.4.2
- Added support for Minecraft 26.4 and 26.4.1
- Added and restored translations
- Fixed chunks keeping wrong colors after nearby chunks loaded
- Fixed chunks rendering with outdated colors right after changing the blend radius or reloading resource packs
- Fixed a possible crash in very long play sessions
- Fixed wrong colors in dimensions taller than 2048 blocks
- Fixed biome colors set to 0 being recalculated on every lookup
- Fixed a crash with Sodium 0.9.4 on 26.2
- The Better Biome Blend slider now replaces Sodium's and Embeddium's biome blend slider instead of appearing next to it

## 1.4.1
- Fixed Sodium configuration compatibility
