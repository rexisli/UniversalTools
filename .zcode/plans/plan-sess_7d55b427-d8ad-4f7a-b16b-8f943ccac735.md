## 重构计划:UniversalTools 模组优化

**目标**:修好所有失效功能、统一调用方式、去除重复、降低卡顿、删除死代码、全程零 mixin(维持 `use_mixins=false`),保持 1.12.2 Forge 原版事件/网络机制。

### 一、修复严重 Bug(功能从"坏"变"好")

1. **挖掘系统修正**(`handler/OmniCoreHandler.java` → 拆出 `handler/ClientOmniCoreHandler.java`)
   - 硬度判断反转修正:`hardness < 0`(不可破坏方块)才走模拟进度,普通方块由原版挖掘系统处理
   - 进度公式修正:`increment = dig == 0 ? 1.0 : dig / 100.0`(与 `getDestroySpeed` 的 5/dig 秒一致,dig 越大越快)
   - 客户端类拆为独立 `@Mod.EventBusSubscriber(value = Side.CLIENT)`,避免服务器加载客户端代码
   - `PacketBreakBlock` 服务端加校验:距离 ≤ 6、区块已加载、方块硬度 < 0、手持 OmniCore 且有挖掘能力 → 杜绝无限距离破坏作弊

2. **死亡不掉落同步修复**(`PacketUpdateOmniCore` + `GuiOmniCore`)
   - 包增加 `keepOnDeath` 字段;点击 keep 按钮立即发完整包
   - 服务端应用后 `SPacketSetSlot(-2, currentItem, stack)` 回同步客户端(所有 GUI 修改统一走此路径)

3. **附魔保存同步修复**(`GuiEnchantConfig`)
   - 保存时发完整 `PacketUpdateOmniCore`(从 NBT 读当前值),不再只写客户端
   - 删除 `ItemOmniCore.onUpdate` 惰性同步 + `EnchVer`/`OmniEnchVer` 双版本号(与 `setEnchantmentList` 主动同步重复)

4. **时间锁接线**(`handler/WorldTickHandler.java` 拆出独立类)
   - LOCK_TIME/UNLOCK_TIME 服务端同步更新 `DimensionState`(权威状态)
   - 锁定时一次性 `doDaylightCycle=false` + `setWorldTime(lockedTime)`(时间冻结,无需每 tick);解锁恢复
   - SET_TIME 在锁定态=修改锁定时间;天气锁改为"状态不匹配才写入"(每 5 tick 一次布尔比较,不再 5 连写)
   - SYNC_STATE 打包扩展为 `lockedTime<<4 | 4 个布尔位`,删除冗余的 SYNC_LOCK Action

5. **网络包鲁棒性**:`PacketUpdateDimension.fromBytes` 枚举边界校验(越界置 null,handler 判空);`PacketUpdateOmniCore.fromBytes` 的 `readTag` 判空 + abilities 数量上限;`returnPlayer` 的 targetWorld null 兜底(回主世界出生点而非原地硬编码)

### 二、卡顿优化

- 夜视(`handler/PlayerTickHandler.java`):仅当无效果或剩余 < 100 tick 时补发(20 包/秒 → 0.2 包/秒)
- 护甲(`handler/ArmorTickHandler.java` 拆出):每 10 tick 重算背包,值不变跳过 modifier 增删(属性同步 20 次/秒 → 2 次/秒)
- `OmniCoreHelper` 读方法改 `hasKey`/`getCompoundTag`(读路径不再创建 NBT 对象),getter 统一 clamp 防 NBT 编辑恶意值

### 三、去重与统一

- `hasMiningAbility` 移入 `OmniCoreHelper`,`ItemOmniCore`/`ClientOmniCoreHandler` 共用
- 出生点常量 `ModDimensions.SPAWN_POS(0,71,0)`/`SPAWN_X/Y/Z`,替代 5 处硬编码;`SimpleTeleporter` 删掉每次传送重写世界出生点的副作用
- 5 个网络包注册全部收进 `PacketHandler.init()`(不再散落主类)
- `ButtonTeleport` 改继承 `GuiActionButton`;删 `GuiDimensionControl.drawScreen` 每帧覆写按钮文案
- 锄地三连重复提取私有方法,统一原版 Hoe 模式(客户端 playEvent 粒子/服务端改块+播声);剪羊毛声音仅服务端播(修复双端双响 bug)
- 版本号统一用 `Tags.VERSION`;主类版本号硬编码两处去除

### 四、功能补全(维度面板,复活死 Action)

`GuiDimensionControl` 扩展:时间输入框+应用按钮(SET_TIME)、晴/雨/雷按钮(SET_CLEAR/SET_RAIN/SET_THUNDER,更新 force 字段并立即应用)、打开面板时发 REQUEST 请求状态同步(解决客户端初始状态不一致),服务端 SYNC_STATE 响应时刷新面板输入框;配套新增 zh_cn/en_us 语言键

### 五、删除多余(文件+代码)

- 删除 `recipe/` 包(DimensionAwareRecipe + DimensionCondition,从未接线)
- 删除根目录 `nul` 垃圾文件(47 字节 Windows 遗留)
- 删除 `ModConfig.enableUpdateCheck`(注释自认未实现)
- 删除 `FlatChunkGenerator` 死变量 centerRoadX/Z、`GuiHandler` GUI_ENCHANT_CONFIG 死分支与常量、`GuiEnchantConfig` 构造器死 map、`CommonProxy` 未用 LOGGER
- `TeleportCache` 增加玩家登出清理(PlayerLoggedOutEvent),修复静态 Map 无界增长;清理无用 import
- `KeyHandler` 统一为单一 ClientTickEvent 处理(两种按键范式合并)

### 六、验证

- `gradlew.bat compileJava` 编译验证,确认零错误后交付

### 涉及文件
新增 4 个:`handler/ClientOmniCoreHandler.java`、`handler/WorldTickHandler.java`、`handler/PlayerTickHandler.java`、`handler/ArmorTickHandler.java`
删除 3 个:`recipe/` 2 文件 + `nul`
修改 21 个:`UniversalToolsMod`、`PacketHandler`、`PacketBreakBlock`、`PacketUpdateDimension`、`PacketUpdateOmniCore`、`OmniCoreHelper`、`ItemOmniCore`、`OmniCoreHandler`、`ModConfig`、`ModDimensions`、`DimensionState`、`WorldProviderVoid`、`SimpleTeleporter`、`FlatChunkGenerator`、`GuiDimensionControl`、`GuiOmniCore`、`GuiEnchantConfig`、`GuiHandler`、`ButtonTeleport`、`TeleportCache`、`KeyHandler` + 2 个 lang 文件