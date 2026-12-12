# Changelog

## 26.0.1 (Minecraft 26.1.2)

### Fixes
- Fixed a crash when joining a world with newer JEI versions, including when JEI++ is installed.
- Restored bookmark interactions and storage amounts on newer JEI versions.

### Features
- Add an independent, default-off JEI ingredient-list storage amount display toggle in the client config and terminal configuration tab.
- Keep bookmark amount visibility independent; both displays still require the common amount-counting setting and the existing upgrade-card or QoL permission.

## 26.0.0 (Minecraft 26.1.2)

### Fixes
- Prioritize configured bookmark actions when clicking bookmarked items in JEI's ingredient grid.
- Use AE2's registered JEI ingredient converters for bookmark interactions.

### Compatibility
- Updated Myotus to `26.0.0`.
- Set the minimum supported JEI version to `29.33.0.87`.
