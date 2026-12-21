# Changelog

## 15.1.1 (Minecraft 1.20.1)

### Compatibility
- Blocked JEI `15.70.0.221` and `15.71.0.222` due to a crash when rendering the search overlay. If affected, update to `15.71.0.223` or newer.

### Fixes
- Fixed bookmark clicks and keyboard shortcuts on newer JEI versions, including when JEI++ is installed.

### Features

- Added item pickup from NEI Features for JEI bookmarks using AE2TB's key bindings. NEI still displays the storage amounts.
- Added an opt-in terminal config checkbox to show AE storage amounts in the JEI/EMI ingredient list, independently of bookmark amounts.
- Improved performance when displaying storage amounts in the ingredient list.

## 15.1.0 (Minecraft 1.20.1)

### Fixes
- Fixed missing REI favorite amounts when fast entry rendering batches icons without calling the individual widget render method.
- Fixed REI input and bookmark amount mixin mappings in production Forge builds.

### Features
- Added common QoL config.
    - `QoL`: allows bookmark interaction and bookmark amount rendering without the Terminal Bookmark Interact Card.

### Versions
- Updated Myotus to `15.1.0`.
- Updated JEI integration to `15.32.0.173`; this is now the minimum version when JEI is installed.
