# NoYitonGameAds — 屏蔽 YtonGame 开服广告模组

作者：WanYing · 许可证：Apache-2.0 · 模组 ID：`noyitongameads`

针对 `ytongame_hostingmenu-1.0.1.jar`（曜通游戏开服广告）的反制模组。Minecraft **1.20.1 · Forge 47** · 仅客户端。

## 作用

| 广告模组的行为 | NoYitonGameAds 的处理 |
|---|---|
| `TabNavigationBarBuilderMixin` 往「创建新的世界」标签栏塞「联机开服」标签 | 在合并后的 `onBuild` 回调入口直接取消，标签永远不会被添加 |
| `SelectWorldScreenMixin` 在世界搜索框旁加「联机开服」按钮 | 取消合并后的 `onInit` 回调 |
| `ServerSelectionListMixin` 每次刷新都在多人服务器列表末尾追加广告行 | 取消合并后的 `addAdEntry` 回调 |
| `CreateWorldScreenMixin` 把「创建新的世界」改成「订阅服务器」并打开浏览器 | 依赖上一步的标签页，标签页不存在则逻辑永远不触发 |
| `TabButtonMixin` 给广告标签画白边 | 同上 |
| 启动时 GET `https://cdn.bbsmc.net/ytonidc/hosting_packages.json` | 在 `HostingPackage.loadFromRemote()` 入口取消，**请求不会发出**（模组改用 jar 内置数据，界面不显示） |
| 生成 `config/ytongame_hostingmenu-client.toml` | 启动时删除；Forge 每次加载/重载该配置后再删一次 |
| 所有注入点依赖 `RegionDetector.shouldShowAds()` | 在方法入口强制返回 `false`，即使广告模组更新了注入位置也多一层保险 |

实现方式全部是 Mixin（`com.noyitonads.mixin`），不修改广告模组的 jar，不依赖它的类（目标用字符串指定），所以广告模组不存在时本模组也能正常加载。

## 安装

把 `noyitongameads-1.1.0.jar` 和广告模组一起（或单独）放进 `.minecraft/mods/`。无需配置。

验证：启动日志里会出现

```
[NoYitonGameAds] active: YtonGame hosting-menu ads are suppressed
[NoYitonGameAds] removed ...\config\ytongame_hostingmenu-client.toml
```

若同时安装了广告模组，还会看到 Mixin 把广告模组自己的 6 个 Mixin 应用到了目标类 —— 这是正常的（它们的回调被我们在入口取消），不会报错。

## 1.1.0 变更

- **修复**：之前打包的 jar 清单缺少 `MixinConfigs` 属性，Forge 不会加载本模组的 mixin 配置，所有拦截均未生效。现已写入清单。
- 守卫 mixin 优先级改为 500（低于广告模组的 1000），确保在广告模组的回调合并进原版类之后再注入，从而能取消它们。
- 新增 `NoyitonMixinPlugin`：mixin 引导阶段（早于所有模组构造）扫描 `mods/` 下含 `ytongame_hostingmenu.mixins.json` 的 jar，尝试直接删除；Windows 下若文件被游戏占用则改名隔离，并在游戏退出时重试删除。
- 新增拦截点：`HostingPackage.loadAsync / loadFromStream / getAllPackages / isLoaded`（切断网络、清空内存缓存）、`CreateWorldScreen`（取消回调 + 把「订阅服务器」按钮还原为「创建新的世界」）、`TabButton`（取消选中态/白边回调），以及三处按类名/文本扫描并移除残留控件的兜底。

## 构建

```bash
cd noyitonads
set JAVA_HOME=<JDK 17 路径>
gradlew build
# 产物：build/libs/noyitongameads-1.1.0.jar
```

## 兼容性说明

- 广告模组的 `mixins.json` 声明 `required=true`，意味着它要求自己的注入必须成功；本模组不阻止注入本身，只在回调执行时取消，所以不会引发它的崩溃检查。
- 若广告模组未来改了回调方法名（`onBuild` / `onInit` / `addAdEntry`），守卫 Mixin 会退化为「未命中」警告；此时 `shouldShowAds → false` 与 `loadFromRemote → false` 仍然生效。
- 本模组不触碰原版 `CreateWorldScreen` 的鼠标/渲染逻辑，与其它界面模组无额外冲突面。
