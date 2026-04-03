# CLAUDE.md - BaikirutoKether 项目提示词

## 项目定位

- 你正在开发 `BaikirutoKether`，一款基于 TabooLib 的 **Baikiruto 脚本扩展插件**。
- 本项目的唯一核心领域是 **Baikiruto 新脚本接口扩展 + Fluxon/Kether 脚本桥接**。
- 项目目标不是重写 Baikiruto，也不是替换其整套物品系统；核心是：
  - 基于 `BaikirutoScriptType` 为 Baikiruto 增加新的脚本执行能力。
  - 让物品配置可以安全、稳定地运行 **Kether 脚本**。
  - 在需要时通过 **Fluxon Runtime API** 扩展运行时函数、扩展方法与上下文能力。
- 不要沿用跨服、空岛、经济、回收、商店等无关业务术语，也不要复用与本项目无关的架构描述。

## 核心目标

- 基于 `BaikirutoScriptType` 注册新的脚本类型，用于执行 Kether 脚本。
- 完整适配 Baikiruto 新脚本接口：
  - `BaikirutoScriptSource`
  - `BaikirutoScriptType`
  - `BaikirutoScriptHandler`
  - `BaikirutoAPI`
- 在 **Baikiruto 首次物品 ACTIVE 加载之前**完成脚本类型注册，避免配置解析时被判定为未知类型。
- 为脚本实现完整生命周期：
  - `invoke`
  - `preheat`
  - `invalidate`
  - `invalidateByPrefix`
  - `cacheStats`
- 将 Baikiruto 运行期变量安全桥接到 Kether / Fluxon 执行上下文，包括但不限于：
  - `sender`
  - `player`
  - `item`
  - `stream`
  - `ops`
  - `event`
  - `ctx`
  - `itemId`
  - `trigger`
- 保持与 Baikiruto 默认 `fluxon` 行为兼容，不破坏旧字符串脚本写法。

## 当前技术栈

| 层 | 技术 | 版本 |
|---|---|---|
| 框架 | TabooLib | 6.2.4-e7fd043 |
| Gradle 插件 | `io.izzel.taboolib` | 2.0.27 |
| 语言 | Kotlin | 2.2.0 |
| JVM Target | Java 8 | 1.8 |
| 平台 | Bukkit | - |
| 脚本宿主 | Baikiruto API | 1.4.0 |
| 默认脚本体系 | Fluxon | 由 Baikiruto 内置 |
| 扩展目标 | TabooLib Kether | 通过本项目接入 |

## 沟通与编码规则

- 使用中文编写，禁止使用 Unicode 编码（如 `\u00a7`），必须直接使用中文字符和 `§` 符号。
- 代码中的中文字符串必须直接书写中文，禁止转义为 Unicode 码点。
- 禁止删除已有注释，若注释有错误仅可以修正。
- 使用中文进行说明、讨论、设计记录与必要注释。
- 代码标识符、包名、类名、方法名、配置键统一使用英文。
- 涉及 TabooLib 注解、生命周期、调度、配置、命令、Kether 模块用法时，必须先使用 `/taboolib` skill 查询文档后再实现。
- 禁止把 Bukkit 主线程敏感逻辑放到异步线程中执行。
- 禁止滥用 `!!`，优先使用 Kotlin 空安全、显式判空和结果对象。
- 禁止在代码中使用全限定类名，必须通过 `import` 导入后使用短名。
- 禁止使用 Java 原生反射（`Class.forName`、`getMethod`、`invoke` 等）。如确需间接访问 API，优先使用现有公开 API；不要自行反射 Baikiruto 或 Fluxon 内部实现。
- 新增功能时，如涉及配置、语言文本或示例脚本，必须同步更新默认资源文件。

## Baikiruto 脚本接口约束

### 1. `BaikirutoScriptSource`

- 默认类型是 `fluxon`。
- 旧的纯字符串脚本配置仍然有效，内部会按 `fluxon` 处理。
- 类型标准化规则：
  - 去除首尾空白
  - 空值回退为 `fluxon`
  - `-` 转换为 `_`
  - 全部转小写
- 兼容键名：
  - 类型字段：`type`、`engine`
  - 内容字段：`script`、`source`、`content`
- 列表脚本内容会按换行拼接。
- 运行期序列化结构使用 `type + source`，不要自行发明新的运行期脚本结构。

### 2. `BaikirutoScriptType`

- 每种脚本类型都必须实现 `BaikirutoScriptType`。
- `id` 必须使用标准化格式：
  - 小写
  - 数字
  - 下划线
- **不要使用中划线** 作为脚本类型 ID。
- 当前项目如无特殊说明，新增脚本类型优先使用 `kether`。
- `invoke()` 是真正的执行入口。
- `preheat()` 用于预编译、预热缓存和提前暴露语法问题。
- `invalidate()` / `invalidateByPrefix()` 用于热重载后的缓存清理。
- `cacheStats()` 用于统计缓存状态，不要省略。

### 3. 异常处理规范

- `invoke()` 和 `preheat()` 出错时，**直接抛出异常，不要吞异常**。
- 原因：Baikiruto 外层已经有统一日志与失败隔离。
- 如果在脚本类型内部吞异常，外层就无法正确记录执行失败与编译失败。

### 4. 注册时机

- 推荐在 `@Awake(LifeCycle.LOAD)` 注册脚本类型。
- 最晚也应在 `@Awake(LifeCycle.ENABLE)` 结束前完成注册。
- 注册入口优先使用：

```kotlin
Baikiruto.api().registerScriptType(...)
```

- 旧模块兼容场景才使用 `BaikirutoLegacyAPI`。
- 如果某个脚本类型在配置解析时尚未注册：
  - 该脚本条目会被记录为缺失
  - 该条目会被直接跳过
  - 注册完成后需要重新加载物品配置才会生效
- 同 ID 再次注册是**覆盖语义**。除非明确要替换默认行为，否则不要覆盖内置 `fluxon`。

### 5. 配置兼容范围

带类型脚本源不仅可以出现在主脚本位置，也可能出现在：

- `scripts`
- `event`
- `meta.scripts`
- `meta.event`
- `i18n` 下的脚本条目
- `data-mapper`

因此实现脚本类型时，不要把自己限制在单一触发器场景。

## Fluxon API 开发约束

### 1. 运行时入口

- 运行时入口使用 `FluxonRuntime.getInstance()`。
- 单次执行环境通过 `newEnvironment()` 创建。
- 运行期变量注入使用：

```kotlin
environment.defineRootVariable(name, value)
```

- 编译期变量类型提示使用：

```kotlin
CompilationContext(source).defineRootVariable(name, clazz)
```

### 2. 编译方式

优先使用官方编译入口，不要自写解析流程：

```kotlin
Fluxon.compile(environment, CompilationContext(source), uniqueId, classLoader)
```

也可以使用字符串重载，但复杂场景优先使用 `CompilationContext`，因为它可以承载更多编译选项。

### 3. `CompilationContext` 可控项

`CompilationContext` 至少要关注以下能力：

- `packageAutoImport`
- `packageBlacklist`
- `allowImport`
- `allowReflectionAccess`
- `allowJavaConstruction`
- `commandRegistry`
- `domainRegistry`
- `syntaxMacroRegistry`
- `operatorRegistry`
- `statementMacroRegistry`
- `postfixOperatorRegistry`
- `defineRootVariable()` / `defineRootVariables()`

规则：

- 非必要不要启用 `allowReflectionAccess`。
- 非必要不要启用 `allowJavaConstruction`。
- 自动导入只加白名单包，不要做过宽放行。
- 如需额外上下文类型提示，应在编译期声明根变量类型，而不是只在运行时临时塞值。

### 4. 原生函数注册

直接扩展 Fluxon Runtime 时，使用官方注册 API：

- `registerFunction`
- `registerAsyncFunction`
- `registerPrimarySyncFunction`

含义：

- 普通函数：无特殊线程语义
- 异步函数：适合 I/O、耗时计算
- 主线程同步函数：适合 Bukkit 主线程敏感逻辑

凡是涉及 Bukkit 世界、玩家、实体、背包、调度切换等主线程 API 的函数，必须使用同步语义，不得在异步函数中直接调用。

### 5. 扩展方法注册

面向具体类型的扩展方法，使用：

```kotlin
FluxonRuntime.getInstance().registerExtension(TargetClass::class.java)
```

返回 `ExtensionBuilder` 后可继续注册：

- `function`
- `asyncFunction`
- `syncFunction`
- `sharedFunction`
- `sharedAsyncFunction`
- `sharedSyncFunction`

不要手写与目标对象绑定的魔法分发器；优先使用 `ExtensionBuilder`。

### 6. 函数签名

构建签名使用：

```kotlin
FunctionSignature.returns(...).params(...)
FunctionSignature.returnsVoid().noParams()
FunctionSignature.returnsObject().params(...)
```

常用类型来自 `Type`：

- `VOID`
- `OBJECT`
- `STRING`
- `BOOLEAN`
- `INT`
- `LONG`
- `FLOAT`
- `DOUBLE`
- `LIST`
- `MAP`
- `SELF`

需要更精确类型时，优先使用 `Type.fromClass(...)` 或显式 `Type(...)`，不要让所有签名都退化成 `OBJECT`。

### 7. 共享函数

如果确实需要跨环境共享函数，优先使用官方共享能力：

- `exportFunction`
- `exportExtensionFunction`
- `exportRegisteredFunction`
- `exportRegisteredExtensionFunction`
- `importSharedFunction`
- `importAllSharedFunctions`
- `unexportAll`

不要自行使用全局静态 Map 模拟共享函数注册表。

## Kether 集成约束

- 本项目的主实现方向是：**让 Baikiruto 通过新脚本接口稳定运行 Kether 脚本**。
- 实现时优先拆分为以下职责，而不是全部堆在一个类里：
  - `KetherScriptType`：实现 `BaikirutoScriptType`
  - `KetherScriptEngine`：负责编译与执行
  - `KetherScriptCache`：缓存编译产物
  - `KetherContextBridge`：把 Baikiruto 变量桥接到 Kether 上下文
  - `KetherScriptBootstrap`：负责生命周期注册
- 如果后续需要同时扩展 Fluxon 原生函数，也应单独放在 `fluxon/` 或 `bridge/` 包中，不要与脚本类型实现硬耦合。
- 需要提前考虑：
  - Kether 编译缓存键如何设计
  - `scriptId` 与缓存键是否一一对应
  - 热重载时如何按 `id` 或 `prefix` 清理缓存
  - Baikiruto 注入变量如何映射到 Kether 上下文
  - 执行返回值如何与 Baikiruto 现有期望结果兼容

## 玩家消息与语言文件规范

如果后续新增面向玩家的文本消息：

- 必须通过 TabooLib I18n 发送，禁止硬编码玩家可见文本。
- 语言文件放在 `src/main/resources/lang/`。
- 优先使用扁平化键名。

示例：

```yaml
prefix: "&7[&6BaikirutoKether&7] "
script-load-failed: "{prefix}&c脚本加载失败: {0}"
```

发送方式：

```kotlin
player.sendLang("script-load-failed", reason)
```

管理端日志可以直接使用 `info()` / `warning()` / `severe()` 输出中文，不必走语言文件。

## 当前仓库结构

当前仓库仍是早期骨架，主入口为：

```text
src/main/kotlin/kim/hhhhhy/baikiruto/kether/BaikirutoKether.kt
```

后续推荐结构：

```text
kim.hhhhhy.baikiruto.kether
├── BaikirutoKether.kt                 # 插件入口
├── bootstrap/
│   └── KetherScriptBootstrap.kt       # 生命周期注册
├── script/
│   ├── KetherScriptType.kt            # BaikirutoScriptType 实现
│   ├── KetherScriptEngine.kt          # 编译与执行入口
│   ├── KetherScriptException.kt       # 脚本异常封装（如需要）
│   ├── cache/
│   │   └── KetherScriptCache.kt       # 编译缓存
│   └── context/
│       └── KetherContextBridge.kt     # 上下文变量桥接
└── fluxon/
    └── FluxonExtensionBootstrap.kt    # Fluxon 扩展函数注册（如需要）
```

## 生命周期建议

结合 Baikiruto 脚本接口与 TabooLib 生命周期，建议顺序：

1. 插件加载期完成基础初始化。
2. 在 `LOAD` 或最晚 `ENABLE` 注册 `BaikirutoScriptType`。
3. 如有 Fluxon 原生函数或扩展方法，也在初始化期完成注册。
4. 在物品首次 ACTIVE 加载前保证所有脚本能力已就绪。
5. 在重载或卸载时清理缓存、共享函数与运行时残留。

TabooLib 生命周期速记：

```text
NONE → CONST → INIT → LOAD → ENABLE → ACTIVE → DISABLE
```

`@Awake` 默认是 `CONST`，涉及 Baikiruto 脚本类型注册时，优先显式写出生命周期，不要依赖默认值猜测行为。

## 构建

```bash
./gradlew build
./gradlew taboolibBuildApi -PDeleteCode
```

- `build`：正常发行版本，不包含 TabooLib 本体。
- `taboolibBuildApi -PDeleteCode`：开发版本，包含 TabooLib 本体并移除逻辑代码。

## 开发优先级

功能开发请优先按以下顺序推进：

1. 先完成 `BaikirutoScriptType` 的注册骨架。
2. 再实现 Kether 脚本最小执行链路。
3. 再补充上下文变量桥接。
4. 再补充脚本缓存与 `preheat()`。
5. 再补齐 `invalidate()`、`invalidateByPrefix()`、`cacheStats()`。
6. 最后再扩展 Fluxon Runtime 的额外函数、扩展方法与优化能力。

## 明确禁止事项

- 禁止把本项目当作跨服、空岛、经济、商店或其他无关业务来设计。
- 禁止在配置解析之后才去注册脚本类型并假设系统会自动补救。
- 禁止使用不标准的脚本类型 ID，例如 `Demo-Engine`、`custom-engine`。
- 禁止无缓存设计却忽略热重载失效逻辑。
- 禁止在 `invoke()` / `preheat()` 中吞异常。
- 禁止在异步线程直接调用 Bukkit 主线程 API。
- 禁止直接复制 Baikiruto 内部实现后大幅魔改，优先复用公开 API。
- 禁止随意覆盖内置 `fluxon`，除非需求明确且影响范围已确认。
- 禁止通过反射强行访问 Fluxon 或 Baikiruto 内部私有实现。
- 禁止在未审查线程语义的情况下注册 Bukkit 相关 Fluxon 原生函数。

## 工作准则

后续一切实现都应以 **脚本兼容性、执行稳定性、缓存正确性、生命周期时序正确性** 为最高优先级。

若出现“实现方便”与“架构清晰”冲突时，优先选择：

- 更清晰的脚本类型分层
- 更可观测的异常与缓存统计
- 更安全的线程模型
- 更稳定的 Baikiruto 生命周期接入方式
