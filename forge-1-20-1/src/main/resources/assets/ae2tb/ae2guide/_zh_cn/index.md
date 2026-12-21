---
navigation:
  title: "AE2 Tangible Bookmarks"
  position: 80
---

# AE2 Tangible Bookmarks

AE2 Tangible Bookmarks能将物品管理器模组（JEI/EMI/REI）的书签和AE2的终端连接起来。

使用AE2终端时，点击JEI、EMI、REI中的书签/收藏物品，即可直接向网络请求它们，无需再在终端搜索栏内输入对应名称。

## 物品
- <ItemImage id="ae2tb:terminal_bookmark_interact_card"/>[终端书签交互卡](terminal_bookmark_interact_card.md)

## 操作

打开支持的 ME 终端后，将鼠标指向物品书签：

- 中键：取出一个物品。
- Shift + 中键：取出一组物品。
- Ctrl + 中键：打开自动合成请求。

所有支持的配方查看器共用 AE2TB 的按键设置，可在 Minecraft 的控制菜单或 AE2TB 终端配置页中修改。

安装 **NEI Features for JEI** 后，也可以在 NEI 的物品书签上使用相同的快捷键。NEI 自行显示书签的存储量，不受 AE2TB 显示设置的影响。

这些操作基于物品堆。显示流体或自定义 AE 资源的存储量，并不代表支持直接取出该资源。

## 配置

默认情况下，书签交互和存储量显示都需要在终端升级槽中安装终端书签交互卡。将 `ae2tb-common.toml` 中的 `upgrade.QoL` 设为 `true` 可取消此要求。

通过 `ae2tb-client.toml` 中的 `display.showBookmarkAmounts` 或 AE2TB 终端配置页切换数量显示。将 `ae2tb-common.toml` 中的 `performance.enableBookmarkAmountCounting` 设为 `false` 可停用数量查询。这些数量设置不会禁用物品交互。

在同一配置页启用普通物品列表数量显示，或设置 `display.showIngredientListAmounts=true`，即可在 JEI/EMI 的普通物品列表中显示 ME 存储量。此选项默认关闭，与书签数量显示独立。它只改变显示，不会将书签操作扩展到普通列表。公共数量查询设置同时控制这两种显示。

支持的终端菜单保持打开时，包括切换到配方查看器页面后，仍可显示存储量。GuideME 页面中不显示这些数量。

JEI 和 EMI 通过 AE2 注册的成分转换器显示数量。REI 仅支持可转换为物品堆的收藏项。
