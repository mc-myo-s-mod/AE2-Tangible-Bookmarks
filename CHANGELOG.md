# Changelog

Loader-specific release notes live in each module's `CHANGELOG.md`; the release workflow uses the selected module file.

## Unreleased

### Features
- Added a config-tab option to show ME storage amounts in JEI/EMI's main ingredient list independently of bookmark amounts (disabled by default). Available for JEI on all supported versions and EMI on Minecraft 1.20.1 and 1.21.1.

## 19.1.6 (Minecraft 1.21.1)

### Compatibility
- Restored support for JEI `19.57.0.446` and newer.

## 15.1.2 (Minecraft 1.20.1)

### Compatibility
- Blocked JEI `15.70.0.221` and `15.71.0.222` due to a crash when rendering the search overlay.

## 19.1.5 (Minecraft 1.21.1)

### Fixes
- Fixed JEI 19.64 input and rendering compatibility so bookmarks and storage amounts work without crashing.
- Fixed JEI `19.70.0.460` compatibility without requiring a separate build for older supported JEI versions.

### Compatibility
- Requires JEI `19.64.0.455` or newer when installed and Myotus `19.1.2` or newer.

## 26.0.0 (Minecraft 26.1.2)

### Compatibility
- Updated Myotus to `26.0.0`.
- Set the minimum compatible JEI version to `29.33.0.87`.

## 19.1.4 (Minecraft 1.21.1)

### Compatibility
- Updated JEI to `19.57.0.446`; requires JEI `19.55.0.432` or newer.

### Fixes
- Fixed a crash with newer JEI versions when initializing bookmark input handlers.

## 19.1.1 (Minecraft 1.21.1)

### Compatibility
- Updated Myotus to `19.1.1`.
- Raised the minimum NeoForge version to `21.1.238`.

## 15.1.0 (Minecraft 1.20.1)

### Features
- Added common QoL config for bookmark interaction and bookmark amount rendering without the Terminal Bookmark Interact Card.

### Dependencies
- Updated Myotus to `15.1.0`.
