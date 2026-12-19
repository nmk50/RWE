# 语义化 API 对照表

> 由 `scripts/gen-api-map.py` 自动生成，请勿手工编辑。
> 数据源：git 提交历史中的声明改名 diff 与提交正文（全部版本化，可复现）。
> 格式为「旧签名 → 新签名」。同一短名在不同类中是不同成员，按类分组。

> 「依据」列从提交正文中的 `旧名→新名（语义）` 配对提取；早期批次只写「A/B/C 改名 X/Y/Z」而未逐条配对，故部分行显示 `—`。
> 此时以「批次」列追溯：每个批次名都可在 `git log` 中检得完整 diff。

共 1639 条映射，覆盖 25 个包。

## `com.corrodinggames.rts.game`

### PlayerTeam

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(AnimationSet): void` | `setTeamAnimationSet(AnimationSet): void` | a(AnimationSet)→setTeamAnimationSet（设置队伍动画集） b(AnimationSet)→addTeamAnimationSet（合并添加动画集） c(AnimationSet)→removeTeamAnimationSet（移… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `a(BaseUnit): void` | `revealUnit(BaseUnit): void` | a(BaseUnit)→revealUnit（恢复被隐藏单位并还原借用资源） c(BaseUnit)→hideUnit（隐藏单位并应用借用资源） b(OrderableUnit)→broadcastUnitBuilt（向所有队伍广播单位建成） b(Animat… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `a(TeamRelation, PlayerTeam): boolean` | `matchesTeamRelation(TeamRelation, PlayerTeam): boolean` | a(TeamRelation,PlayerTeam)→matchesTeamRelation（判定与另一队伍的关系） c(Resource)→getCustomResourceAmount（自定义资源数量） c(String)→logTeam（带队伍前缀写日志… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `a(Texture, ColorMode): Texture[]` | `createTeamColorTextures(Texture, ColorMode): Texture[]` | a(Texture,ColorMode)→createTeamColorTextures（创建 TeamColorTexture 数组） b(Texture,ColorMode)→buildRecoloredTeamTextures（像素烘焙生成着色纹理） a… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `a(Texture, Texture[], int[]): void` | `applyPureGreenColoring(Texture, Texture[], int[]): void` | a(Texture,Texture[],int[])→applyPureGreenColoring（纯绿着色重绘） a(Texture,Texture[],int[],int[])→applyHueShiftColoring（色相偏移重绘） b(Texture… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `a(Texture, Texture[], int[], int[]): void` | `applyHueShiftColoring(Texture, Texture[], int[], int[]): void` | a(Texture,Texture[],int[],int[])→applyHueShiftColoring（色相偏移重绘） b(Texture,Texture[],int[])→applyHueAddColoring（色相叠加重绘） 动画：a(Animati… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `b(AnimationSet): void` | `addTeamAnimationSet(AnimationSet): void` | b(AnimationSet)→addTeamAnimationSet（合并添加动画集） c(AnimationSet)→removeTeamAnimationSet（移除动画集） 保留：a(GameOutputStream) 为序列化回调覆盖方法，不改名 | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `b(AnimationTag, boolean, boolean): int` | `countEnemyUnits(AnimationTag, boolean, boolean): int` | b(AnimationTag,boolean,boolean)→countEnemyUnits（统计敌方单位数） c(AnimationTag,boolean,boolean)→countAlliedUnits（统计友方单位数） 更新与调试：e(float)→… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `b(BaseUnit): void` | `showUnit(BaseUnit): void` | b(BaseUnit)→showUnit（revealUnit 的别名入口） a(BaseUnit)→revealUnit（恢复被隐藏单位并还原借用资源） c(BaseUnit)→hideUnit（隐藏单位并应用借用资源） b(OrderableUnit)→b… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `b(OrderableUnit): void` | `broadcastUnitBuilt(OrderableUnit): void` | b(OrderableUnit)→broadcastUnitBuilt（向所有队伍广播单位建成） b(AnimationTag,boolean,boolean)→countEnemyUnits（统计敌方单位数） c(AnimationTag,boolean,b… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `b(PlayerTeam): boolean` | `canShareControlWith(PlayerTeam): boolean` | b(PlayerTeam)→canShareControlWith（是否可与此队伍共享控制） 统计：e(boolean)→computeTeamUnitStats（重新统计队伍单位面板） d(boolean)→refreshTeamStats（刷新队伍统计缓存… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `b(Resource): int` | `getResourceIncomeRate(Resource): int` | b(Resource)→getResourceIncomeRate（指定资源的收入速率） d(float)→addCredits（直接增加信用点并夹取上限） b(float)→addIncome（结算本帧收入，观战者乘系数） c(int,boolean)→as… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `b(String): GameTeam` | `findGameTeamByAiHint(String): GameTeam` | b(String)→findGameTeamByAiHint（按 AI hint 查找人类队伍） b(BaseUnit)→showUnit（revealUnit 的别名入口） a(BaseUnit)→revealUnit（恢复被隐藏单位并还原借用资源） c(B… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `b(Texture, ColorMode): Texture[]` | `buildRecoloredTeamTextures(Texture, ColorMode): Texture[]` | b(Texture,ColorMode)→buildRecoloredTeamTextures（像素烘焙生成着色纹理） a(Texture,Texture[],int[])→applyPureGreenColoring（纯绿着色重绘） a(Texture,Te… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `b(Texture, Texture[], int[]): void` | `applyHueAddColoring(Texture, Texture[], int[]): void` | b(Texture,Texture[],int[])→applyHueAddColoring（色相叠加重绘） 动画：a(AnimationSet)→setTeamAnimationSet（设置队伍动画集） b(AnimationSet)→addTeamAnim… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `b(float): void` | `addIncome(float): void` | b(float)→addIncome（结算本帧收入，观战者乘系数） c(int,boolean)→assignTeamId（设置队伍编号并按需登记） 状态显示：z()→formatTeamStatusLabel（队伍状态显示标签） 经济与关系：c(Player… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `c(AnimationSet): void` | `removeTeamAnimationSet(AnimationSet): void` | c(AnimationSet)→removeTeamAnimationSet（移除动画集） 保留：a(GameOutputStream) 为序列化回调覆盖方法，不改名 | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `c(AnimationTag, boolean, boolean): int` | `countAlliedUnits(AnimationTag, boolean, boolean): int` | c(AnimationTag,boolean,boolean)→countAlliedUnits（统计友方单位数） 更新与调试：e(float)→updateDefeatCheck（团灭/科技失败判定） g(float)→tickTeams（刷新队伍实例缓存并… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `c(BaseUnit): void` | `hideUnit(BaseUnit): void` | c(BaseUnit)→hideUnit（隐藏单位并应用借用资源） b(OrderableUnit)→broadcastUnitBuilt（向所有队伍广播单位建成） b(AnimationTag,boolean,boolean)→countEnemyUnits… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `c(PlayerTeam): boolean` | `isEnemyTeam(PlayerTeam): boolean` | c(PlayerTeam)→isEnemyTeam（是否为敌对队伍） d(PlayerTeam)→isSameTeam（是否为同队/盟友，含自身） a(TeamRelation,PlayerTeam)→matchesTeamRelation（判定与另一队伍的关… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `c(Resource): double` | `getCustomResourceAmount(Resource): double` | c(Resource)→getCustomResourceAmount（自定义资源数量） c(String)→logTeam（带队伍前缀写日志） 查询：k(int)→getTeamById（按 id 查队伍，含系统队伍） b(String)→findGameT… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `c(String): void` | `logTeam(String): void` | c(String)→logTeam（带队伍前缀写日志） 查询：k(int)→getTeamById（按 id 查队伍，含系统队伍） b(String)→findGameTeamByAiHint（按 AI hint 查找人类队伍） b(BaseUnit)→sho… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `c(int, boolean): void` | `assignTeamId(int, boolean): void` | c(int,boolean)→assignTeamId（设置队伍编号并按需登记） 状态显示：z()→formatTeamStatusLabel（队伍状态显示标签） 经济与关系：c(PlayerTeam)→isEnemyTeam（是否为敌对队伍） d(Playe… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `d(PlayerTeam): boolean` | `isSameTeam(PlayerTeam): boolean` | d(PlayerTeam)→isSameTeam（是否为同队/盟友，含自身） a(TeamRelation,PlayerTeam)→matchesTeamRelation（判定与另一队伍的关系） c(Resource)→getCustomResourceAmo… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `d(String): void` | `parseTeamColors(String): void` | d(String)→parseTeamColors（解析 10 个十六进制颜色） e(String)→parseTeamColorNames（解析 10 个颜色名） h(int)→getTeamSlotColorArgbForId（按编号取槽位颜色） i(in… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `d(boolean): void` | `refreshTeamStats(boolean): void` | d(boolean)→refreshTeamStats（刷新队伍统计缓存） b(Resource)→getResourceIncomeRate（指定资源的收入速率） d(float)→addCredits（直接增加信用点并夹取上限） b(float)→addI… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `d(float): void` | `addCredits(float): void` | d(float)→addCredits（直接增加信用点并夹取上限） b(float)→addIncome（结算本帧收入，观战者乘系数） c(int,boolean)→assignTeamId（设置队伍编号并按需登记） 状态显示：z()→formatTeamSt… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `d(int): void` | `triggerSurrender(int): void` | d(int)→triggerSurrender（服务端触发队伍投降系统动作） b(PlayerTeam)→canShareControlWith（是否可与此队伍共享控制） 统计：e(boolean)→computeTeamUnitStats（重新统计队伍单位面… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `e(String): void` | `parseTeamColorNames(String): void` | e(String)→parseTeamColorNames（解析 10 个颜色名） h(int)→getTeamSlotColorArgbForId（按编号取槽位颜色） i(int)→getTeamColorArgbByIndex（按颜色索引取 ARGB） j… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `e(boolean): TeamUnitStats` | `computeTeamUnitStats(boolean): TeamUnitStats` | e(boolean)→computeTeamUnitStats（重新统计队伍单位面板） d(boolean)→refreshTeamStats（刷新队伍统计缓存） b(Resource)→getResourceIncomeRate（指定资源的收入速率） d(f… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `e(float): void` | `updateDefeatCheck(float): void` | e(float)→updateDefeatCheck（团灭/科技失败判定） g(float)→tickTeams（刷新队伍实例缓存并推进） h(float)→renderAiDebugOverlays（绘制 AI 调试覆盖层） 颜色：d(String)→par… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `g(float): void` | `tickTeams(float): void` | g(float)→tickTeams（刷新队伍实例缓存并推进） h(float)→renderAiDebugOverlays（绘制 AI 调试覆盖层） 颜色：d(String)→parseTeamColors（解析 10 个十六进制颜色） e(String)→… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `h(float): void` | `renderAiDebugOverlays(float): void` | h(float)→renderAiDebugOverlays（绘制 AI 调试覆盖层） 颜色：d(String)→parseTeamColors（解析 10 个十六进制颜色） e(String)→parseTeamColorNames（解析 10 个颜色名） … | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `h(int): int` | `getTeamSlotColorArgbForId(int): int` | h(int)→getTeamSlotColorArgbForId（按编号取槽位颜色） i(int)→getTeamColorArgbByIndex（按颜色索引取 ARGB） j(int)→getTeamColorNameByIndex（按颜色索引取名字） 纹理… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `i(int): int` | `getTeamColorArgbByIndex(int): int` | i(int)→getTeamColorArgbByIndex（按颜色索引取 ARGB） j(int)→getTeamColorNameByIndex（按颜色索引取名字） 纹理：a(Texture,ColorMode)→createTeamColorTextur… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `j(int): String` | `getTeamColorNameByIndex(int): String` | j(int)→getTeamColorNameByIndex（按颜色索引取名字） 纹理：a(Texture,ColorMode)→createTeamColorTextures（创建 TeamColorTexture 数组） b(Texture,ColorMo… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `k(int): PlayerTeam` | `getTeamById(int): PlayerTeam` | k(int)→getTeamById（按 id 查队伍，含系统队伍） b(String)→findGameTeamByAiHint（按 AI hint 查找人类队伍） b(BaseUnit)→showUnit（revealUnit 的别名入口） a(BaseU… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |
| `z(): String` | `formatTeamStatusLabel(): String` | z()→formatTeamStatusLabel（队伍状态显示标签） 经济与关系：c(PlayerTeam)→isEnemyTeam（是否为敌对队伍） d(PlayerTeam)→isSameTeam（是否为同队/盟友，含自身） a(TeamRelation… | 改名批次 31：投降/统计/经济/颜色/纹理/动画/关系/查询族（38 个方法；Kotlin 与测试反射同步） |

## `com.corrodinggames.rts.game.units`

### BaseUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `O(): void` | `drawWaypoints(): void` | — | BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `P(): boolean` | `usesCustomRendering(): boolean` | P()->usesCustomRendering：唯一调用点 GameViewUtils.a 在 P() 为 true 时放弃标准绘制路径，而 FireUnit 自带 f() 绘制 | BaseUnit 的 u/t/q/P 四个判定方法 |
| `Q(): boolean` | `isSubmerged(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a_(String): void` | `applyTypeName(String): void` | a_(String) → applyTypeName - FactoryQueueInterface.a(Projectile) → completeQueueItem（各工厂实现） - FactoryQueueManager.a(Projectile) → … | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `bG(): void` | `commitUnitList(): void` | bG()->commitUnitList（静态，注释：提交全局单位列表的待增删 flush） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `bI(): boolean` | `isBuildingInstance(): boolean` | bI()->isBuildingInstance（BaseBuilding 返回 true | BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `bJ(): boolean` | `canBuildUnits(): boolean` | bJ()->canBuildUnits（CustomUnit 返回 unitConfig.canBuildUnits，各工厂返回 true，即能否生产单位） | BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `bM(): int` | `computeTypeHash(): int` | bM()->computeTypeHash | BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bO(): boolean` | `isBioUnit(): boolean` | bO()->isBioUnit | BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `bP(): boolean` | `isBugUnit(): boolean` | bP()->isBugUnit（据 CustomUnit 覆盖返回 unitConfig.isBio/isBug 与编辑器 bio 过滤器确认） | BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `bQ(): float` | `getPushResistance(): float` | bQ()->getPushResistance（Projectile 中作为 pushResistance） | BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `bR(): void` | `recomputeCollisionGroup(): void` | bR()->recomputeCollisionGroup（源码注释：重算碰撞分组） | BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `bS(): void` | `resetToLevelOne(): void` | bS()->resetToLevelOne（setUnitLevel(1)） | BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `bU(): boolean` | `canShowHealthChange(): boolean` | bU()->canShowHealthChange | BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bV(): float` | `getBuildProgressBar(): float` | bV()->getBuildProgressBar（建造进度条值，-1 表示隐藏，与相邻 getSecondaryBarProgress 对应） | BaseUnit 的 bV 建造进度条方法 |
| `bd(): float` | `getMaxEnergy(): float` | bd()->getMaxEnergy（CustomUnit 返回 maxEnergy，其余为 0） | BaseUnit 的中立/能量/渲染开关短方法 |
| `bt(): void` | `onRemovedFromGame(): void` | bt()->onRemovedFromGame（移除后空钩子） | BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bu(): void` | `markDeadAndCleanup(): void` | bu()->markDeadAndCleanup（标记死亡+基础清理） | BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bv(): void` | `runDeathFlow(): void` | bv()->runDeathFlow（死亡流程，源码注释明确） | BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bw(): int` | `computeMassHealthHash(): int` | bw()->computeMassHealthHash | BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `c(BaseUnit): float` | `getNanoRepairSpeed(BaseUnit): float` | — | v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `cL(): int` | `getUpgradeCost(): int` | cL()->getUpgradeCost | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `cb(): void` | `drawRangeIndicators(): void` | — | BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `cc(): Rect` | `getFootprintBounds(): Rect` | cc()->getFootprintBounds | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `cd(): Rect` | `getFootprintSize(): Rect` | cd()->getFootprintSize（footprint Rect） | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | cm()->getHighPriorityActionId | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(BaseUnit, boolean): boolean` | `canLoadUnit(BaseUnit, boolean): boolean` | — | d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `d(PlayerTeam): boolean` | `isVisibleToTeam(PlayerTeam): boolean` | — | o(float) 改名 setCurrentHealth, d(PlayerTeam) 改名 isVisibleToTeam, f(PlayerTeam) 改名 applyUnitTeam |
| `dk(): boolean` | `isImageSmoothingWhenZoomedIn(): boolean` | dk()->isImageSmoothingWhenZoomedIn（unitConfig.imageSmoothingWhenZoomedIn） | BaseUnit 的中立/能量/渲染开关短方法 |
| `dl(): boolean` | `isLowHpFireDisabled(): boolean` | dl()->isLowHpFireDisabled | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `dm(): boolean` | `isLowHpSmokeDisabled(): boolean` | dm()->isLowHpSmokeDisabled（据 CustomUnit 覆盖的 disableLowHpFire/disableLowHpSmoke 确认） | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `dn(): AttachmentSlotDefinition` | `getAttachmentData(): AttachmentSlotDefinition` | dn()->getAttachmentData（返回 attachmentData） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `dp(): boolean` | `isShowSelectionIndicator(): boolean` | dp()->isShowSelectionIndicator（unitConfig.showSelectionIndicator） | BaseUnit 的中立/能量/渲染开关短方法 |
| `dq(): UnitPrice` | `getCustomUnitPrice(): UnitPrice` | dq()->getCustomUnitPrice（返回 unitCustomData，UnitPrice 类型） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `dr(): BaseUnit` | `getParentUnit(): BaseUnit` | dr()->getParentUnit（parentEntity/transportContainer） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(BaseUnit, boolean): boolean` | `loadUnit(BaseUnit, boolean): boolean` | — | d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `f(PlayerTeam): void` | `applyUnitTeam(PlayerTeam): void` | — | o(float) 改名 setCurrentHealth, d(PlayerTeam) 改名 isVisibleToTeam, f(PlayerTeam) 改名 applyUnitTeam |
| `i(): boolean` | `isFlying(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `n(): void` | `onAddedToGame(): void` | — | BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `o(): boolean` | `isStayNeutral(): boolean` | o()->isStayNeutral（CustomUnit 返回 unitConfig.stayNeutral | BaseUnit 的中立/能量/渲染开关短方法 |
| `o(float): void` | `setCurrentHealth(float): void` | — | o(float) 改名 setCurrentHealth, d(PlayerTeam) 改名 isVisibleToTeam, f(PlayerTeam) 改名 applyUnitTeam |
| `p(): boolean` | `isCreateNeutral(): boolean` | p()->isCreateNeutral（unitConfig.createNeutral） | BaseUnit 的中立/能量/渲染开关短方法 |
| `q(): boolean` | `isUnrepairable(): boolean` | q()->isUnrepairable：CustomUnit 实现直接返回 unitConfig.isUnrepairableUnit，且 canRepairTarget/canRepairUnit 开头都是 if (baseUnit.q()) return … | BaseUnit 的 u/t/q/P 四个判定方法 |
| `r(): UnitType` | `getUnitType(): UnitType` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `t(): boolean` | `isUnselectable(): boolean` | t()->isUnselectable：CustomUnit 返回 unitConfig.isUnselectable（另有挂载位标记），所有调用点都是排除可选中/可控单位 | BaseUnit 的 u/t/q/P 四个判定方法 |
| `u(): boolean` | `isHelperObject(): boolean` | u()->isHelperObject：true 的覆盖仅 PlaceholderUnit/DamageZone/DummyUnit/EditorOrBuilder/FogRevealer/UnitSpawner，均为编辑器或辅助实体 | BaseUnit 的 u/t/q/P 四个判定方法 |
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |
| `v(BaseUnit): int` | `getReclaimRange(BaseUnit): int` | — | v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `w(BaseUnit): boolean` | `isReclaimRangeMelee(BaseUnit): boolean` | — | v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `x(): float` | `getHealthRatio(): float` | x()->getHealthRatio（源码注释：生命比例，满血返回 -1） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `x(BaseUnit): boolean` | `isRepairRangeMelee(BaseUnit): boolean` | — | v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `y(): int` | `getBuildRange(): int` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `y(BaseUnit): boolean` | `isResourceNode(BaseUnit): boolean` | — | d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |

### ChangeEditorTabAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `d(): String` | `getMultiSelectDisplayName(): String` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### ChangeTypeFilterAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### CrystalResource

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `i(): boolean` | `isFlying(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `n(): void` | `onAddedToGame(): void` | — | BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `o(): boolean` | `isStayNeutral(): boolean` | o()->isStayNeutral（CustomUnit 返回 unitConfig.stayNeutral | BaseUnit 的中立/能量/渲染开关短方法 |
| `p(): boolean` | `isCreateNeutral(): boolean` | p()->isCreateNeutral（unitConfig.createNeutral） | BaseUnit 的中立/能量/渲染开关短方法 |
| `q(): boolean` | `isUnrepairable(): boolean` | q()->isUnrepairable：CustomUnit 实现直接返回 unitConfig.isUnrepairableUnit，且 canRepairTarget/canRepairUnit 开头都是 if (baseUnit.q()) return … | BaseUnit 的 u/t/q/P 四个判定方法 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### DamageZone

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `s(): int` | `getVisionRadiusTiles(): int` | s()->getVisionRadiusTiles（单位提供视野半径，格） | OrderableUnit 的视野/粒子/挂载短方法 |
| `t(): boolean` | `isUnselectable(): boolean` | t()->isUnselectable：CustomUnit 返回 unitConfig.isUnselectable（另有挂载位标记），所有调用点都是排除可选中/可控单位 | BaseUnit 的 u/t/q/P 四个判定方法 |
| `u(): boolean` | `isHelperObject(): boolean` | u()->isHelperObject：true 的覆盖仅 PlaceholderUnit/DamageZone/DummyUnit/EditorOrBuilder/FogRevealer/UnitSpawner，均为编辑器或辅助实体 | BaseUnit 的 u/t/q/P 四个判定方法 |

### DummyNonUnitWithTeam

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `r(): UnitType` | `getUnitType(): UnitType` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### DummyUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `I(): boolean` | `isMovable(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `P(): boolean` | `usesCustomRendering(): boolean` | P()->usesCustomRendering：唯一调用点 GameViewUtils.a 在 P() 为 true 时放弃标准绘制路径，而 FireUnit 自带 f() 绘制 | BaseUnit 的 u/t/q/P 四个判定方法 |
| `Q(): boolean` | `isSubmerged(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `f(int): float` | `getTurretWarmupCooldownRate(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `i(): boolean` | `isFlying(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `u(): boolean` | `isHelperObject(): boolean` | u()->isHelperObject：true 的覆盖仅 PlaceholderUnit/DamageZone/DummyUnit/EditorOrBuilder/FogRevealer/UnitSpawner，均为编辑器或辅助实体 | BaseUnit 的 u/t/q/P 四个判定方法 |
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### EditorOrBuilder

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `I(): boolean` | `isMovable(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `O(): void` | `drawWaypoints(): void` | — | BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `P(): boolean` | `usesCustomRendering(): boolean` | P()->usesCustomRendering：唯一调用点 GameViewUtils.a 在 P() 为 true 时放弃标准绘制路径，而 FireUnit 自带 f() 绘制 | BaseUnit 的 u/t/q/P 四个判定方法 |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(BaseUnit): float` | `getNanoRepairSpeed(BaseUnit): float` | — | v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `f(int): float` | `getTurretWarmupCooldownRate(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `u(): boolean` | `isHelperObject(): boolean` | u()->isHelperObject：true 的覆盖仅 PlaceholderUnit/DamageZone/DummyUnit/EditorOrBuilder/FogRevealer/UnitSpawner，均为编辑器或辅助实体 | BaseUnit 的 u/t/q/P 四个判定方法 |
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |
| `y(): int` | `getBuildRange(): int` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |

### EditorTerrainType

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): String` | `getRidgeTilesetPath(): String` | a() → getRidgeTilesetPath（山脊 tileset 路径，可为 null） 同步 TerrainAutotiler 4 处调用点 | 39：EditorTerrainType 2 个 tileset 路径方法改名 |
| `b(): String` | `getTerrainTilesetPath(): String` | b() → getTerrainTilesetPath（地形 tileset 路径，如 terrain/Long Grass.tsx） a() → getRidgeTilesetPath（山脊 tileset 路径，可为 null） 同步 TerrainAut… | 39：EditorTerrainType 2 个 tileset 路径方法改名 |

### FireUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `P(): boolean` | `usesCustomRendering(): boolean` | P()->usesCustomRendering：唯一调用点 GameViewUtils.a 在 P() 为 true 时放弃标准绘制路径，而 FireUnit 自带 f() 绘制 | BaseUnit 的 u/t/q/P 四个判定方法 |
| `Q(): boolean` | `isSubmerged(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `i(): boolean` | `isFlying(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `n(): void` | `onAddedToGame(): void` | — | BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `x(): float` | `getHealthRatio(): float` | x()->getHealthRatio（源码注释：生命比例，满血返回 -1） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### FogRevealer

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `s(): int` | `getVisionRadiusTiles(): int` | s()->getVisionRadiusTiles（单位提供视野半径，格） | OrderableUnit 的视野/粒子/挂载短方法 |
| `t(): boolean` | `isUnselectable(): boolean` | t()->isUnselectable：CustomUnit 返回 unitConfig.isUnselectable（另有挂载位标记），所有调用点都是排除可选中/可控单位 | BaseUnit 的 u/t/q/P 四个判定方法 |
| `u(): boolean` | `isHelperObject(): boolean` | u()->isHelperObject：true 的覆盖仅 PlaceholderUnit/DamageZone/DummyUnit/EditorOrBuilder/FogRevealer/UnitSpawner，均为编辑器或辅助实体 | BaseUnit 的 u/t/q/P 四个判定方法 |

### ModFilterAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### MovableUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `I(): boolean` | `isMovable(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `Q(): boolean` | `isSubmerged(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `i(): boolean` | `isFlying(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |

### OrderableUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `A(int): float` | `getTurretMinRangeSquared(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `B(int): float` | `getTurretIdleDirectionOffset(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `C(int): float` | `getTurretRestAngle(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(int): PointF` | `getTurretAimPoint(int): PointF` | E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） - OrderableUnit.a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Comman… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `G(int): PointF` | `getTurretMuzzlePosition(int): PointF` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `H(int): float` | `getTurretRecoilDistance(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `I(): boolean` | `isMovable(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `I(int): float` | `getTurretRecoilInTime(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `J(int): float` | `getTurretRecoilOutTime(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `M(int): void` | `refreshTurretShadowJitter(int): void` | M(int)->refreshTurretShadowJitter（-1 刷新全部炮塔阴影抖动，递归调用同步） | OrderableUnit 的视野/粒子/挂载短方法 |
| `S(): void` | `refreshTextures(): void` | S()->refreshTextures（重新解析基础/阴影纹理） | OrderableUnit 的炮塔访问器与纹理刷新 |
| `T(): Texture` | `getSpecialTurretTexture(): Texture` | T()->getSpecialTurretTexture | OrderableUnit 的炮塔访问器与纹理刷新 |
| `U(): void` | `logDebugInfo(): void` | U()->logDebugInfo（调试日志） | OrderableUnit 的 U/W 共享短方法族 |
| `W(): void` | `logUnitUpgraded(): void` | W()->logUnitUpgraded（记录升级到战争日志） | OrderableUnit 的 U/W 共享短方法族 |
| `a(BaseUnit, boolean): boolean` | `isValidAttackTarget(BaseUnit, boolean): boolean` | a(BaseUnit,boolean)→isValidAttackTarget（是否可作为攻击目标） b(BaseUnit,boolean)→isValidPassiveTarget（被动索敌目标校验） aY()→requiresExactFacingOnAl… | 改名批次 33：无子类覆盖的安全短方法 13 个 |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(OrderableUnit, float, float, float, AnimationSet): BaseUnit` | `findNearestUnitInRadius(OrderableUnit, float, float, float, AnimationSet): BaseUnit` | a(OrderableUnit,float,float,float,AnimationSet)→findNearestUnitInRadius（在半径内搜索最近的同类资源/单位） 说明：OrderableUnit 其余 26 个短方法中，4 个覆盖 BaseU… | 改名批次 33：无子类覆盖的安全短方法 13 个 |
| `a(String): void` | `logUnit(String): void` | a(String)→logUnit（带单位类型与 id 的日志） 移动/炮塔：b(float,float)→setPositionAndUpdateFog（设置坐标并在换格时刷新迷雾） a(float,float,int)→rotateTurretToward… | 改名批次 33：无子类覆盖的安全短方法 13 个 |
| `a(UnitCommand, UnitType, int, float, float): TriggerDebugAction` | `buildUnitForCommand(UnitCommand, UnitType, int, float, float): TriggerDebugAction` | a(UnitCommand,UnitType,int,float,float)→buildUnitForCommand（执行建造命令并返回 TriggerDebugAction） a(OrderableUnit,float,float,float,Animat… | 改名批次 33：无子类覆盖的安全短方法 13 个 |
| `a(UnitSize): void` | `playDestructionEffect(UnitSize): void` | a(UnitSize)→playDestructionEffect（按单位尺寸播放爆炸音效与特效） a(UnitSize,boolean)→playDestructionEffect（带额外参数的销毁特效重载） 建造/搜索：a(UnitCommand,Unit…；a(UnitSize,boolean)→playDestructionEffect（带额外参数的销毁特效重载） 建造/搜索：a(UnitCommand,UnitType,int,float,float)→buildUnitForCommand（执行建造命令并返… | 改名批次 33：无子类覆盖的安全短方法 13 个 |
| `a(UnitSize, boolean): void` | `playDestructionEffect(UnitSize, boolean): void` | a(UnitSize)→playDestructionEffect（按单位尺寸播放爆炸音效与特效） a(UnitSize,boolean)→playDestructionEffect（带额外参数的销毁特效重载） 建造/搜索：a(UnitCommand,Unit…；a(UnitSize,boolean)→playDestructionEffect（带额外参数的销毁特效重载） 建造/搜索：a(UnitCommand,UnitType,int,float,float)→buildUnitForCommand（执行建造命令并返… | 改名批次 33：无子类覆盖的安全短方法 13 个 |
| `a(boolean): GamePaint` | `createTintPaint(boolean): GamePaint` | a(boolean)→createTintPaint（创建带/不带抗锯齿的染色画笔） a(String)→logUnit（带单位类型与 id 的日志） 移动/炮塔：b(float,float)→setPositionAndUpdateFog（设置坐标并在换格时… | 改名批次 33：无子类覆盖的安全短方法 13 个 |
| `a(float, float, int): float` | `rotateTurretTowards(float, float, int): float` | a(float,float,int)→rotateTurretTowards（按移动层转向速度把炮塔转向目标角） a(BaseUnit,boolean)→isValidAttackTarget（是否可作为攻击目标） b(BaseUnit,boolean)→is… | 改名批次 33：无子类覆盖的安全短方法 13 个 |
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(int, ColorFilter, boolean): Paint` | `getTintPaint(int, ColorFilter, boolean): Paint` | a(int,ColorFilter,boolean)→getTintPaint（取队伍染色缓存画笔） a(boolean)→createTintPaint（创建带/不带抗锯齿的染色画笔） a(String)→logUnit（带单位类型与 id 的日志） 移动/… | 改名批次 33：无子类覆盖的安全短方法 13 个 |
| `aG(): boolean` | `isPathStuck(): boolean` | aG()->isPathStuck（注释：外部提供者驱动的路径不算卡住，快速单位阈值 150 | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |
| `aS(): boolean` | `canAcceptCommands(): boolean` | — | aS() 改名 canAcceptCommands, m(BaseUnit) 改名 onUnitConstructed, b(BaseUnit,int) 改名 onTurretWarmupStart |
| `aY(): boolean` | `requiresExactFacingOnAllWaypoints(): boolean` | aY()→requiresExactFacingOnAllWaypoints（终点对齐时要求精确朝向） bk()→shouldSkipMovementLogic（是否跳过命令/AI 移动逻辑） 销毁：a(UnitSize)→playDestructionEff… | 改名批次 33：无子类覆盖的安全短方法 13 个 |
| `ah(): boolean` | `canAttackTargetsNotTouchingWater(): boolean` | ah() → canAttackTargetsNotTouchingWater（联动 OrderableUnit/CustomUnit/AttackSubmarine） 同步 UnitTypeEnum 的 loadTextures 调用点 | 38：AmphibiousJet 7 个短方法改名 |
| `b(BaseUnit, boolean): boolean` | `isValidPassiveTarget(BaseUnit, boolean): boolean` | b(BaseUnit,boolean)→isValidPassiveTarget（被动索敌目标校验） aY()→requiresExactFacingOnAllWaypoints（终点对齐时要求精确朝向） bk()→shouldSkipMovementLogi… | 改名批次 33：无子类覆盖的安全短方法 13 个 |
| `b(BaseUnit, int): void` | `onTurretWarmupStart(BaseUnit, int): void` | — | aS() 改名 canAcceptCommands, m(BaseUnit) 改名 onUnitConstructed, b(BaseUnit,int) 改名 onTurretWarmupStart |
| `b(float, float): void` | `setPositionAndUpdateFog(float, float): void` | b(float,float)→setPositionAndUpdateFog（设置坐标并在换格时刷新迷雾） a(float,float,int)→rotateTurretTowards（按移动层转向速度把炮塔转向目标角） a(BaseUnit,boolean)… | 改名批次 33：无子类覆盖的安全短方法 13 个 |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `b(int, float): boolean` | `updateTurretIdleBehavior(int, float): boolean` | b(int,float) → updateTurretIdleBehavior（7 个类声明 + 2 处调用） 审查修复： - OrderableUnit.advanceMovementLevelTowardTarget 里原 `a(baseUnit, i)`… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `bb(): boolean` | `canReverse(): boolean` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bd(): float` | `getMaxEnergy(): float` | bd()->getMaxEnergy（CustomUnit 返回 maxEnergy，其余为 0） | BaseUnit 的中立/能量/渲染开关短方法 |
| `be(): UnitBehaviorType` | `getBehaviorType(): UnitBehaviorType` | be()->getBehaviorType | OrderableUnit 的炮塔访问器与纹理刷新 |
| `bf(): boolean` | `isPassiveTargetingEnabled(): boolean` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bg(): boolean` | `joinsGroupFormations(): boolean` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bk(): boolean` | `shouldSkipMovementLogic(): boolean` | bk()→shouldSkipMovementLogic（是否跳过命令/AI 移动逻辑） 销毁：a(UnitSize)→playDestructionEffect（按单位尺寸播放爆炸音效与特效） a(UnitSize,boolean)→playDestruct… | 改名批次 33：无子类覆盖的安全短方法 13 个 |
| `bm(): boolean` | `isTurretRotateWithBody(): boolean` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bn(): Vector3D` | `getMainTurretAimPoint(): Vector3D` | bn()->getMainTurretAimPoint（主炮塔 3D 朝向点） | OrderableUnit 的视野/粒子/挂载短方法 |
| `bo(): void` | `spawnBloodParticles(): void` | bo()->spawnBloodParticles（按规模决定血液粒子数量与缩放） | OrderableUnit 的视野/粒子/挂载短方法 |
| `bp(): int` | `getBloodParticleCount(): int` | bp()->getBloodParticleCount（实验/建筑/普通分别 8/7/4） | OrderableUnit 的视野/粒子/挂载短方法 |
| `bq(): void` | `spawnScorchMark(): void` | bq()->spawnScorchMark（液体表面不留焦痕） | OrderableUnit 的视野/粒子/挂载短方法 |
| `br(): void` | `clearDebrisAroundFootprint(): void` | br()->clearDebrisAroundFootprint（占地矩形外扩 10 清理残骸与树木） | OrderableUnit 的视野/粒子/挂载短方法 |
| `bt(): void` | `onRemovedFromGame(): void` | bt()->onRemovedFromGame（移除后空钩子） | BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bu(): void` | `markDeadAndCleanup(): void` | bu()->markDeadAndCleanup（标记死亡+基础清理） | BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bv(): void` | `runDeathFlow(): void` | bv()->runDeathFlow（死亡流程，源码注释明确） | BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bw(): int` | `computeMassHealthHash(): int` | bw()->computeMassHealthHash | BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bx(): void` | `detachFromParent(): void` | bx()->detachFromParent（父实体拒绝时强制清空） | OrderableUnit 的视野/粒子/挂载短方法 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(int): float` | `getTurretWarmup(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `f(int): float` | `getTurretWarmupCooldownRate(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `h(int): float` | `getTurretOffsetX(int): float` | h(int)->getTurretOffsetX | OrderableUnit 的炮塔访问器与纹理刷新 |
| `i(int): float` | `getTurretOffsetY(int): float` | i(int)->getTurretOffsetY（炮塔横/纵偏移，注释明确） | OrderableUnit 的炮塔访问器与纹理刷新 |
| `j(float): void` | `setTurretBaseAngle(float): void` | j(float)->setTurretBaseAngle（设各层目标角为 baseAngle+该层偏移） | OrderableUnit 的炮塔访问器与纹理刷新 |
| `j(int): void` | `broadcastMovementLevelValue(int): void` | j(int)->broadcastMovementLevelValue（向所有移动层广播参数） | OrderableUnit 的炮塔访问器与纹理刷新 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `m(BaseUnit): void` | `onUnitConstructed(BaseUnit): void` | — | aS() 改名 canAcceptCommands, m(BaseUnit) 改名 onUnitConstructed, b(BaseUnit,int) 改名 onTurretWarmupStart |
| `p(int): float` | `getTurretImageScale(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `q(int): float` | `getDamage(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(int): boolean` | `canTurretShoot(int): boolean` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `s(): int` | `getVisionRadiusTiles(): int` | s()->getVisionRadiusTiles（单位提供视野半径，格） | OrderableUnit 的视野/粒子/挂载短方法 |
| `s(int): boolean` | `isTurretWarmupNoReset(int): boolean` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `t(int): float` | `getTurretWarmupShootDelayTransfer(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `u(int): boolean` | `isTurretActive(int): boolean` | u(int)->isTurretActive（共用炮塔跟随主炮塔激活状态） | OrderableUnit 的炮塔访问器与纹理刷新 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `x(int): float` | `getTurretMaxAttackAngle(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `y(int): float` | `getTurretTurnSpeedDeceleration(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### SetTerrainTypeAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(float, float): boolean` | `isPointInActionArea(float, float): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### TeamChangeAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `d(): String` | `getMultiSelectDisplayName(): String` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### Tree

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `Q(): boolean` | `isSubmerged(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a_(String): void` | `applyTypeName(String): void` | a_(String) → applyTypeName - FactoryQueueInterface.a(Projectile) → completeQueueItem（各工厂实现） - FactoryQueueManager.a(Projectile) → … | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `i(): boolean` | `isFlying(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `n(): void` | `onAddedToGame(): void` | — | BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `q(): boolean` | `isUnrepairable(): boolean` | q()->isUnrepairable：CustomUnit 实现直接返回 unitConfig.isUnrepairableUnit，且 canRepairTarget/canRepairUnit 开头都是 if (baseUnit.q()) return … | BaseUnit 的 u/t/q/P 四个判定方法 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `t(): boolean` | `isUnselectable(): boolean` | t()->isUnselectable：CustomUnit 返回 unitConfig.isUnselectable（另有挂载位标记），所有调用点都是排除可选中/可控单位 | BaseUnit 的 u/t/q/P 四个判定方法 |
| `x(): float` | `getHealthRatio(): float` | x()->getHealthRatio（源码注释：生命比例，满血返回 -1） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### UnitSpawner

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `I(): boolean` | `isMovable(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(BaseUnit): float` | `getNanoRepairSpeed(BaseUnit): float` | — | v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `f(int): float` | `getTurretWarmupCooldownRate(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `u(): boolean` | `isHelperObject(): boolean` | u()->isHelperObject：true 的覆盖仅 PlaceholderUnit/DamageZone/DummyUnit/EditorOrBuilder/FogRevealer/UnitSpawner，均为编辑器或辅助实体 | BaseUnit 的 u/t/q/P 四个判定方法 |
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |
| `y(): int` | `getBuildRange(): int` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |

### UnitTypeEnum

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): UnitPrice` | `getStreamingCost(): UnitPrice` | B()->getStreamingCost | UnitType 接口的查询类短方法 |
| `D(): float` | `getBuildSpeed(): float` | D()->getBuildSpeed（52 个覆盖） | UnitType 接口的创建与价格类短方法（收尾） |
| `a(): BaseUnit` | `createUnitInstance(): BaseUnit` | a()->createUnitInstance（createUnit 已被 UnitTypeEnum 的 boolean 方法占用，故加 Instance 后缀） | UnitType 接口的创建与价格类短方法（收尾） |
| `a(BaseUnit): int` | `getExtraBuildRange(BaseUnit): int` | a(BaseUnit)->getExtraBuildRange；a(this)->getExtraBuildRange，其余整型实参->getSpecialActions，共判 25 行 | UnitType 接口的创建与价格类短方法（收尾） |
| `a(int): ArrayList` | `getSpecialActions(int): ArrayList` | a(int)->getSpecialActions | UnitType 接口的创建与价格类短方法（收尾） |
| `b(int): int` | `getUnitCostAtLevel(int): int` | b(int)->getUnitCostAtLevel | UnitType 接口的查询类短方法 |
| `c(): int` | `getUnitCost(): int` | c()->getUnitCost（53 个枚举常量覆盖同步） | UnitType 接口的创建与价格类短方法（收尾） |
| `d(): SelectUnitTypeAction` | `getSelectAction(): SelectUnitTypeAction` | d()->getSelectAction | UnitType 接口的查询类短方法 |
| `d(int): UnitPrice` | `getUnitPriceAtLevel(int): UnitPrice` | d(int)->getUnitPriceAtLevel | UnitType 接口的查询类短方法 |
| `f(): String` | `getUnitDescription(): String` | f()->getUnitDescription | UnitType 接口的查询类短方法 |
| `g(): int` | `getTechLevel(): int` | g()->getTechLevel | UnitType 接口的查询类短方法 |
| `h(): void` | `refreshActions(): void` | h()->refreshActions | UnitType 接口的创建与价格类短方法（收尾） |
| `k(): boolean` | `isIgnoredInUnitCap(): boolean` | k()->isIgnoredInUnitCap | UnitType 接口的查询类短方法 |
| `l(): boolean` | `isBuilder(): boolean` | l()->isBuilder | UnitType 接口的查询类短方法 |
| `m(): boolean` | `isUsableAsBuilder(): boolean` | m()->isUsableAsBuilder | UnitType 接口的查询类短方法 |
| `n(): boolean` | `isUsableAsHarvester(): boolean` | n()->isUsableAsHarvester | UnitType 接口的查询类短方法 |
| `o(): UnitMovementType` | `getMovementType(): UnitMovementType` | o()->getMovementType | UnitType 接口的查询类短方法 |
| `p(): boolean` | `isPlaceOnlyOnResPool(): boolean` | p()->isPlaceOnlyOnResPool | UnitType 接口的查询类短方法 |
| `q(): PlacementRules` | `getPlacementRules(): PlacementRules` | q()->getPlacementRules | UnitType 接口的查询类短方法 |
| `u(): UnitPrice` | `getUnitPrice(): UnitPrice` | u()->getUnitPrice | UnitType 接口的查询类短方法 |
| `v(): String` | `getTypeId(): String` | v()->getTypeId | UnitType 接口的查询类短方法 |
| `w(): boolean` | `isLocked(): boolean` | w->isLocked | UnitType 接口的查询类短方法 |
| `x(): AnimationSet` | `getAnimationSet(): AnimationSet` | x()->getAnimationSet | UnitType 接口的查询类短方法 |
| `y(): boolean` | `hasCreditResourceCost(): boolean` | y()->hasCreditResourceCost | UnitType 接口的查询类短方法 |
| `z(): Texture` | `getBuildIcon(): Texture` | z()->getBuildIcon | UnitType 接口的查询类短方法 |

## `com.corrodinggames.rts.game.units.actions`

### AbstractUnitAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(OrderableUnit): void` | `onUnitClicked(OrderableUnit): void` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `a(float, float): boolean` | `isPointInActionArea(float, float): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `c(BaseUnit): void` | `onRemoved(BaseUnit): void` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### AttackModeAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `c(BaseUnit): void` | `onRemoved(BaseUnit): void` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### CustomUnitToolAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `d(): String` | `getMultiSelectDisplayName(): String` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### FilteredUnitAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### PlaceBuildingAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### PopupQueueAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### QueueUnitAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### SelectUnitTypeAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `d(): String` | `getMultiSelectDisplayName(): String` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### UnitInfoAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): OrderableUnit` | `getSelectedOrderableUnit(): OrderableUnit` | — | 新增映射文件驱动的改名工具 |
| `L(): boolean` | `canShowUnitInfo(): boolean` | — | 新增映射文件驱动的改名工具 |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### WrapperUnitAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `c(BaseUnit): void` | `onRemoved(BaseUnit): void` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

## `com.corrodinggames.rts.game.units.air`

### AirShip

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `I(): boolean` | `isMovable(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bm(): boolean` | `isTurretRotateWithBody(): boolean` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `i(): boolean` | `isFlying(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### AirUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### AmphibiousJet

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `G(int): PointF` | `getTurretMuzzlePosition(int): PointF` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `L(): void` | `loadTextures(): void` | L() → loadTextures（载入机体/吊舱/阴影/残骸贴图） f(boolean) → drawPods（绘制左右吊舱，支持水面/阴影形态） a(int,boolean) → getPodPosition（计算吊舱中心坐标） ds() → getHu… | 38：AmphibiousJet 7 个短方法改名 |
| `M(): void` | `syncAnimationFrame(): void` | M() → syncAnimationFrame（按 isSubmerged 恢复动画帧） ah() → canAttackTargetsNotTouchingWater（联动 OrderableUnit/CustomUnit/AttackSubmarine）… | 38：AmphibiousJet 7 个短方法改名 |
| `Q(): boolean` | `isSubmerged(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(int, boolean): PointF` | `getPodPosition(int, boolean): PointF` | a(int,boolean) → getPodPosition（计算吊舱中心坐标） ds() → getHullTurretIndex（机身炮塔位索引 2） M() → syncAnimationFrame（按 isSubmerged 恢复动画帧） ah() … | 38：AmphibiousJet 7 个短方法改名 |
| `ah(): boolean` | `canAttackTargetsNotTouchingWater(): boolean` | ah() → canAttackTargetsNotTouchingWater（联动 OrderableUnit/CustomUnit/AttackSubmarine） 同步 UnitTypeEnum 的 loadTextures 调用点 | 38：AmphibiousJet 7 个短方法改名 |
| `b(): boolean` | `isWaterMovementMode(): boolean` | b() → isWaterMovementMode（是否按水面单位处理，决定移动类型/速度/射程） L() → loadTextures（载入机体/吊舱/阴影/残骸贴图） f(boolean) → drawPods（绘制左右吊舱，支持水面/阴影形态） a(in… | 38：AmphibiousJet 7 个短方法改名 |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `ds(): int` | `getHullTurretIndex(): int` | ds() → getHullTurretIndex（机身炮塔位索引 2） M() → syncAnimationFrame（按 isSubmerged 恢复动画帧） ah() → canAttackTargetsNotTouchingWater（联动 Orde… | 38：AmphibiousJet 7 个短方法改名 |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `f(boolean): void` | `drawPods(boolean): void` | f(boolean) → drawPods（绘制左右吊舱，支持水面/阴影形态） a(int,boolean) → getPodPosition（计算吊舱中心坐标） ds() → getHullTurretIndex（机身炮塔位索引 2） M() → syncA… | 38：AmphibiousJet 7 个短方法改名 |
| `f(int): float` | `getTurretWarmupCooldownRate(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `i(): boolean` | `isFlying(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `y(int): float` | `getTurretTurnSpeedDeceleration(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### Dropship

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(int): PointF` | `getTurretAimPoint(int): PointF` | E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） - OrderableUnit.a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Comman… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `I(): boolean` | `isMovable(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(BaseUnit, boolean): boolean` | `canLoadUnit(BaseUnit, boolean): boolean` | — | d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(BaseUnit): void` | `unloadUnit(BaseUnit): void` | — | d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `e(BaseUnit, boolean): boolean` | `loadUnit(BaseUnit, boolean): boolean` | — | d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `i(): boolean` | `isFlying(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### Gunship

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(int): PointF` | `getTurretAimPoint(int): PointF` | E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） - OrderableUnit.a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Comman… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `I(): boolean` | `isMovable(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `i(): boolean` | `isFlying(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### Helicopter

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `I(): boolean` | `isMovable(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `i(): boolean` | `isFlying(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `n(): void` | `onAddedToGame(): void` | — | BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

## `com.corrodinggames.rts.game.units.bug`

### Ladybug

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bO(): boolean` | `isBioUnit(): boolean` | bO()->isBioUnit | BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `bP(): boolean` | `isBugUnit(): boolean` | bP()->isBugUnit（据 CustomUnit 覆盖返回 unitConfig.isBio/isBug 与编辑器 bio 过滤器确认） | BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

## `com.corrodinggames.rts.game.units.buildings`

### AirFactory

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(Projectile): void` | `completeQueueItem(Projectile): void` | a(Projectile) → completeQueueItem（各工厂实现） - FactoryQueueManager.a(Projectile) → setActiveQueueItem（仅管理器内部，和队列完成区分） - OrderableUnit/… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `bJ(): boolean` | `canBuildUnits(): boolean` | bJ()->canBuildUnits（CustomUnit 返回 unitConfig.canBuildUnits，各工厂返回 true，即能否生产单位） | BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | cm()->getHighPriorityActionId | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### AirFactoryUpgradeT2

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### AntiNukeLauncher

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `E(int): PointF` | `getTurretAimPoint(int): PointF` | E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） - OrderableUnit.a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Comman… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `K(): float` | `getProgressPerTick(): float` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `O(): void` | `drawWaypoints(): void` | — | BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(projectile): void` | `completeQueueItem(projectile): void` | a(Projectile) → completeQueueItem（各工厂实现） - FactoryQueueManager.a(Projectile) → setActiveQueueItem（仅管理器内部，和队列完成区分） - OrderableUnit/… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int, float): boolean` | `updateTurretIdleBehavior(int, float): boolean` | b(int,float) → updateTurretIdleBehavior（7 个类声明 + 2 处调用） 审查修复： - OrderableUnit.advanceMovementLevelTowardTarget 里原 `a(baseUnit, i)`… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `bV(): float` | `getBuildProgressBar(): float` | bV()->getBuildProgressBar（建造进度条值，-1 表示隐藏，与相邻 getSecondaryBarProgress 对应） | BaseUnit 的 bV 建造进度条方法 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `cb(): void` | `drawRangeIndicators(): void` | — | BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | cm()->getHighPriorityActionId | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### BaseBuilding

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `I(): boolean` | `isMovable(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `Q(): boolean` | `isSubmerged(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(OrderableUnit, UnitType, UnitMovementType, int, int, boolean): boolean` | `isPlacementAllowed(OrderableUnit, UnitType, UnitMovementType, int, int, boolean): boolean` | a(OrderableUnit,UnitType,UnitMovementType,int,int,boolean)→isPlacementAllowed （快速放置校验：错误键为 null 即允许） a(OrderableUnit,UnitType,Unit… | 改名批次 36：无覆盖冲突的 6 个短方法（5 个 @Override 族留待联动批次） |
| `a(OrderableUnit, UnitType, UnitMovementType, int, int, boolean, PlayerTeam): String` | `getPlacementError(OrderableUnit, UnitType, UnitMovementType, int, int, boolean, PlayerTeam): String` | a(OrderableUnit,UnitType,UnitMovementType,int,int,boolean,PlayerTeam)→getPlacementError （逐格放置校验，返回失败原因键或 null） a(OrderableUnit,Uni… | 改名批次 36：无覆盖冲突的 6 个短方法（5 个 @Override 族留待联动批次） |
| `a(OrderableUnit, UnitType, UnitMovementType, int, int, int): boolean` | `isPlacementAllowedForTeam(OrderableUnit, UnitType, UnitMovementType, int, int, int): boolean` | a(OrderableUnit,UnitType,UnitMovementType,int,int,int)→isPlacementAllowedForTeam （带队伍 ID 的放置校验，额外检查蓝图占用） 查询/创建：b(int,int)→getGroun… | 改名批次 36：无覆盖冲突的 6 个短方法（5 个 @Override 族留待联动批次） |
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int, int): BaseUnit` | `getGroundUnitAtTile(int, int): BaseUnit` | b(int,int)→getGroundUnitAtTile（取格心处的地面单位） g(UnitType)→createUnitInstance（按类型创建单位实例，空类型抛异常） 资源：dt()→loadBuildingIcons（加载建筑图标并生成 10 … | 改名批次 36：无覆盖冲突的 6 个短方法（5 个 @Override 族留待联动批次） |
| `bI(): boolean` | `isBuildingInstance(): boolean` | bI()->isBuildingInstance（BaseBuilding 返回 true | BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `cc(): Rect` | `getFootprintBounds(): Rect` | cc()->getFootprintBounds | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `cd(): Rect` | `getFootprintSize(): Rect` | cd()->getFootprintSize（footprint Rect） | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `dt(): void` | `loadBuildingIcons(): void` | dt()→loadBuildingIcons（加载建筑图标并生成 10 套队伍配色纹理） 说明：其余 5 个短方法（c(float)/d(float)/a(int)/d(int)/f_()）均为 @Override， 覆盖自 OrderableUnit/Bas… | 改名批次 36：无覆盖冲突的 6 个短方法（5 个 @Override 族留待联动批次） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(UnitType): BaseUnit` | `createUnitInstance(UnitType): BaseUnit` | g(UnitType)→createUnitInstance（按类型创建单位实例，空类型抛异常） 资源：dt()→loadBuildingIcons（加载建筑图标并生成 10 套队伍配色纹理） 说明：其余 5 个短方法（c(float)/d(float)/a(… | 改名批次 36：无覆盖冲突的 6 个短方法（5 个 @Override 族留待联动批次） |
| `i(): boolean` | `isFlying(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `onDeath(): boolean` | `playLargeExplosion(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### CommandCenter

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `S(): void` | `refreshTextures(): void` | S()->refreshTextures（重新解析基础/阴影纹理） | OrderableUnit 的炮塔访问器与纹理刷新 |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `b(int, float): boolean` | `updateTurretIdleBehavior(int, float): boolean` | b(int,float) → updateTurretIdleBehavior（7 个类声明 + 2 处调用） 审查修复： - OrderableUnit.advanceMovementLevelTowardTarget 里原 `a(baseUnit, i)`… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `bJ(): boolean` | `canBuildUnits(): boolean` | bJ()->canBuildUnits（CustomUnit 返回 unitConfig.canBuildUnits，各工厂返回 true，即能否生产单位） | BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `bp(): int` | `getBloodParticleCount(): int` | bp()->getBloodParticleCount（实验/建筑/普通分别 8/7/4） | OrderableUnit 的视野/粒子/挂载短方法 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `s(): int` | `getVisionRadiusTiles(): int` | s()->getVisionRadiusTiles（单位提供视野半径，格） | OrderableUnit 的视野/粒子/挂载短方法 |

### ExperimentalLandFactory

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `S(): void` | `refreshTextures(): void` | S()->refreshTextures（重新解析基础/阴影纹理） | OrderableUnit 的炮塔访问器与纹理刷新 |
| `a(Projectile): void` | `completeQueueItem(Projectile): void` | a(Projectile) → completeQueueItem（各工厂实现） - FactoryQueueManager.a(Projectile) → setActiveQueueItem（仅管理器内部，和队列完成区分） - OrderableUnit/… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `bJ(): boolean` | `canBuildUnits(): boolean` | bJ()->canBuildUnits（CustomUnit 返回 unitConfig.canBuildUnits，各工厂返回 true，即能否生产单位） | BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | cm()->getHighPriorityActionId | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### FactoryQueueManager

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(Projectile): void` | `setActiveQueueItem(Projectile): void` | a(Projectile) → setActiveQueueItem（仅管理器内部，和队列完成区分） - OrderableUnit/a b(int,float) → updateTurretIdleBehavior（7 个类声明 + 2 处调用） 审查修复：… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |

### FactoryWithQueue

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(Projectile): void` | `completeQueueItem(Projectile): void` | a(Projectile) → completeQueueItem（各工厂实现） - FactoryQueueManager.a(Projectile) → setActiveQueueItem（仅管理器内部，和队列完成区分） - OrderableUnit/… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bV(): float` | `getBuildProgressBar(): float` | bV()->getBuildProgressBar（建造进度条值，-1 表示隐藏，与相邻 getSecondaryBarProgress 对应） | BaseUnit 的 bV 建造进度条方法 |
| `bv(): void` | `runDeathFlow(): void` | bv()->runDeathFlow（死亡流程，源码注释明确） | BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |

### LandFactory

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `S(): void` | `refreshTextures(): void` | S()->refreshTextures（重新解析基础/阴影纹理） | OrderableUnit 的炮塔访问器与纹理刷新 |
| `a(Projectile): void` | `completeQueueItem(Projectile): void` | a(Projectile) → completeQueueItem（各工厂实现） - FactoryQueueManager.a(Projectile) → setActiveQueueItem（仅管理器内部，和队列完成区分） - OrderableUnit/… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `bJ(): boolean` | `canBuildUnits(): boolean` | bJ()->canBuildUnits（CustomUnit 返回 unitConfig.canBuildUnits，各工厂返回 true，即能否生产单位） | BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | cm()->getHighPriorityActionId | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### LandFactoryUpgradeAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### LaserDefense

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `E(int): PointF` | `getTurretAimPoint(int): PointF` | E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） - OrderableUnit.a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Comman… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `K(): float` | `getProgressPerTick(): float` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(projectile): void` | `completeQueueItem(projectile): void` | a(Projectile) → completeQueueItem（各工厂实现） - FactoryQueueManager.a(Projectile) → setActiveQueueItem（仅管理器内部，和队列完成区分） - OrderableUnit/… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(int, float): boolean` | `updateTurretIdleBehavior(int, float): boolean` | b(int,float) → updateTurretIdleBehavior（7 个类声明 + 2 处调用） 审查修复： - OrderableUnit.advanceMovementLevelTowardTarget 里原 `a(baseUnit, i)`… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `bd(): float` | `getMaxEnergy(): float` | bd()->getMaxEnergy（CustomUnit 返回 maxEnergy，其余为 0） | BaseUnit 的中立/能量/渲染开关短方法 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | cm()->getHighPriorityActionId | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### NukeLauncher

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `E(int): PointF` | `getTurretAimPoint(int): PointF` | E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） - OrderableUnit.a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Comman… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `K(): float` | `getProgressPerTick(): float` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(projectile): void` | `completeQueueItem(projectile): void` | a(Projectile) → completeQueueItem（各工厂实现） - FactoryQueueManager.a(Projectile) → setActiveQueueItem（仅管理器内部，和队列完成区分） - OrderableUnit/… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int, float): boolean` | `updateTurretIdleBehavior(int, float): boolean` | b(int,float) → updateTurretIdleBehavior（7 个类声明 + 2 处调用） 审查修复： - OrderableUnit.advanceMovementLevelTowardTarget 里原 `a(baseUnit, i)`… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `bV(): float` | `getBuildProgressBar(): float` | bV()->getBuildProgressBar（建造进度条值，-1 表示隐藏，与相邻 getSecondaryBarProgress 对应） | BaseUnit 的 bV 建造进度条方法 |
| `bp(): int` | `getBloodParticleCount(): int` | bp()->getBloodParticleCount（实验/建筑/普通分别 8/7/4） | OrderableUnit 的视野/粒子/挂载短方法 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | cm()->getHighPriorityActionId | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### PowerFabricator

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `a(Projectile): void` | `completeQueueItem(Projectile): void` | a(Projectile) → completeQueueItem（各工厂实现） - FactoryQueueManager.a(Projectile) → setActiveQueueItem（仅管理器内部，和队列完成区分） - OrderableUnit/… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `bp(): int` | `getBloodParticleCount(): int` | bp()->getBloodParticleCount（实验/建筑/普通分别 8/7/4） | OrderableUnit 的视野/粒子/挂载短方法 |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | cm()->getHighPriorityActionId | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### RepairBay

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `E(int): PointF` | `getTurretAimPoint(int): PointF` | E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） - OrderableUnit.a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Comman… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(BaseUnit): float` | `getNanoRepairSpeed(BaseUnit): float` | — | v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `y(): int` | `getBuildRange(): int` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |

### ResourceExtractor

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `S(): void` | `refreshTextures(): void` | S()->refreshTextures（重新解析基础/阴影纹理） | OrderableUnit 的炮塔访问器与纹理刷新 |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(Projectile): void` | `completeQueueItem(Projectile): void` | a(Projectile) → completeQueueItem（各工厂实现） - FactoryQueueManager.a(Projectile) → setActiveQueueItem（仅管理器内部，和队列完成区分） - OrderableUnit/… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bp(): int` | `getBloodParticleCount(): int` | bp()->getBloodParticleCount（实验/建筑/普通分别 8/7/4） | OrderableUnit 的视野/粒子/挂载短方法 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | cm()->getHighPriorityActionId | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### SeaFactory

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(Projectile): void` | `completeQueueItem(Projectile): void` | a(Projectile) → completeQueueItem（各工厂实现） - FactoryQueueManager.a(Projectile) → setActiveQueueItem（仅管理器内部，和队列完成区分） - OrderableUnit/… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `bJ(): boolean` | `canBuildUnits(): boolean` | bJ()->canBuildUnits（CustomUnit 返回 unitConfig.canBuildUnits，各工厂返回 true，即能否生产单位） | BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | cm()->getHighPriorityActionId | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### SeaFactoryT2Upgrade

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### SupplyDepot

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `a(Projectile): void` | `completeQueueItem(Projectile): void` | a(Projectile) → completeQueueItem（各工厂实现） - FactoryQueueManager.a(Projectile) → setActiveQueueItem（仅管理器内部，和队列完成区分） - OrderableUnit/… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | cm()->getHighPriorityActionId | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### WallVertical

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

## `com.corrodinggames.rts.game.units.buildings.turrets`

### AntiAirTurret

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(int): PointF` | `getTurretAimPoint(int): PointF` | E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） - OrderableUnit.a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Comman… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `K(): float` | `getProgressPerTick(): float` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(projectile): void` | `completeQueueItem(projectile): void` | a(Projectile) → completeQueueItem（各工厂实现） - FactoryQueueManager.a(Projectile) → setActiveQueueItem（仅管理器内部，和队列完成区分） - OrderableUnit/… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | cm()->getHighPriorityActionId | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(int): float` | `getTurretWarmup(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `r(int): boolean` | `canTurretShoot(int): boolean` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `u(int): boolean` | `isTurretActive(int): boolean` | u(int)->isTurretActive（共用炮塔跟随主炮塔激活状态） | OrderableUnit 的炮塔访问器与纹理刷新 |
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### TurretFactory

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `E(int): PointF` | `getTurretAimPoint(int): PointF` | E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） - OrderableUnit.a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Comman… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `G(int): PointF` | `getTurretMuzzlePosition(int): PointF` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `H(int): float` | `getTurretRecoilDistance(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `K(): float` | `getProgressPerTick(): float` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `M(int): void` | `refreshTurretShadowJitter(int): void` | M(int)->refreshTurretShadowJitter（-1 刷新全部炮塔阴影抖动，递归调用同步） | OrderableUnit 的视野/粒子/挂载短方法 |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(Projectile): void` | `completeQueueItem(Projectile): void` | a(Projectile) → completeQueueItem（各工厂实现） - FactoryQueueManager.a(Projectile) → setActiveQueueItem（仅管理器内部，和队列完成区分） - OrderableUnit/… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(int): void` | `applyUpgradeLevel(int): void` | a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Command/GameUI 调用） - BaseUnit/各单位的 a_(String) → applyTypeName - FactoryQueueInterfac… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a_(String): void` | `applyTypeName(String): void` | a_(String) → applyTypeName - FactoryQueueInterface.a(Projectile) → completeQueueItem（各工厂实现） - FactoryQueueManager.a(Projectile) → … | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `b(int, float): boolean` | `updateTurretIdleBehavior(int, float): boolean` | b(int,float) → updateTurretIdleBehavior（7 个类声明 + 2 处调用） 审查修复： - OrderableUnit.advanceMovementLevelTowardTarget 里原 `a(baseUnit, i)`… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `bV(): float` | `getBuildProgressBar(): float` | bV()->getBuildProgressBar（建造进度条值，-1 表示隐藏，与相邻 getSecondaryBarProgress 对应） | BaseUnit 的 bV 建造进度条方法 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `cL(): int` | `getUpgradeCost(): int` | cL()->getUpgradeCost | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | cm()->getHighPriorityActionId | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

## `com.corrodinggames.rts.game.units.custom`

### CustomUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `A(int): float` | `getTurretMinRangeSquared(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `B(int): float` | `getTurretIdleDirectionOffset(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `C(int): float` | `getTurretRestAngle(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(int): PointF` | `getTurretAimPoint(int): PointF` | E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） - OrderableUnit.a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Comman… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `F(BaseUnit): void` | `placeUnitAtExit(BaseUnit): void` | F(BaseUnit)→placeUnitAtExit（把单位摆到出口并视情况装回） 腿：du()→initLegInstances（按腿配置初始化腿实例） dv()→resetLegController（重置腿控制器） dB()→resetLegInstan… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `G(int): PointF` | `getTurretMuzzlePosition(int): PointF` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `H(int): float` | `getTurretRecoilDistance(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `I(): boolean` | `isMovable(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `I(int): float` | `getTurretRecoilInTime(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `J(int): float` | `getTurretRecoilOutTime(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `Q(): boolean` | `isSubmerged(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `T(): Texture` | `getSpecialTurretTexture(): Texture` | T()->getSpecialTurretTexture | OrderableUnit 的炮塔访问器与纹理刷新 |
| `U(): void` | `logDebugInfo(): void` | U()->logDebugInfo（调试日志） | OrderableUnit 的 U/W 共享短方法族 |
| `a(AbstractUnitAction, PointF, BaseUnit, int): boolean` | `executeActionAtPoint(AbstractUnitAction, PointF, BaseUnit, int): boolean` | a(AbstractUnitAction,PointF,BaseUnit,int)→executeActionAtPoint（在目标点执行动作） i(boolean)→cancelQueuedBuilds（清空工厂队列，refund 时退款） F(BaseUn…；a(AbstractUnitAction,PointF,BaseUnit,int,int)→executeActionAtPoint（带递归上下文的动作执行） a(AbstractUnitAction,PointF,BaseUnit,int)→executeA… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `a(AbstractUnitAction, PointF, BaseUnit, int, int): boolean` | `executeActionAtPoint(AbstractUnitAction, PointF, BaseUnit, int, int): boolean` | a(AbstractUnitAction,PointF,BaseUnit,int)→executeActionAtPoint（在目标点执行动作） i(boolean)→cancelQueuedBuilds（清空工厂队列，refund 时退款） F(BaseUn…；a(AbstractUnitAction,PointF,BaseUnit,int,int)→executeActionAtPoint（带递归上下文的动作执行） a(AbstractUnitAction,PointF,BaseUnit,int)→executeA… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `a(AnimationSet): void` | `addActionTags(AnimationSet): void` | a(AnimationSet)→addActionTags（合并添加动画标签） b(AnimationSet)→removeActionTags（移除动画标签） 杂项：a(float,int)→processAllQueuedEvents（处理事件队列，递归上… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `a(AnimationSet, boolean): void` | `setActionTags(AnimationSet, boolean): void` | a(AnimationSet,boolean)→setActionTags（设置当前动作动画集） j(boolean)→resetActionTags（把动画集重置为配置 tags） a(AnimationSet)→addActionTags（合并添加动画标签… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `a(AttachmentSlotDefinition): OrderableUnit` | `getAttachedUnit(AttachmentSlotDefinition): OrderableUnit` | a(AttachmentSlotDefinition)→getAttachedUnit（取挂载槽上的单位） dH()→isAttachmentDamageImmune（挂载数据是否提供伤害免疫） dJ()→ensureOwnUnitStats（若 UnitSt… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `a(BaseUnit, float, float, int, CustomProjectileTemplate, int): Projectile` | `fireTurret(BaseUnit, float, float, int, CustomProjectileTemplate, int): Projectile` | a(BaseUnit,float,float,int,CustomProjectileTemplate,int)→fireTurret（炮塔开火发射炮弹） 动作执行：a(AbstractUnitAction,PointF,BaseUnit,int,int)→e… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(BaseUnit, int, CustomProjectileTemplate, float, float, float, float): Projectile` | `spawnProjectile(BaseUnit, int, CustomProjectileTemplate, float, float, float, float): Projectile` | a(BaseUnit,int,CustomProjectileTemplate,float,float,float,float)→spawnProjectile（创建并配置炮弹） a(Projectile,BaseUnit,int,CustomProjecti… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `a(CustomUnitConfig, boolean, boolean): void` | `changeUnitConfig(CustomUnitConfig, boolean, boolean): void` | a(CustomUnitConfig,boolean,boolean)→changeUnitConfig（切换单位配置） a(CustomUnitConfig,boolean,boolean,CustomUnitDataField[])→changeUnitC…；a(CustomUnitConfig,boolean,boolean,CustomUnitDataField[])→changeUnitConfig（切换配置并应用字段差异） 炮塔：a(TurretConfig,int,float,float,boolean)… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `a(CustomUnitConfig, boolean, boolean, CustomUnitDataField[]): void` | `changeUnitConfig(CustomUnitConfig, boolean, boolean, CustomUnitDataField[]): void` | a(CustomUnitConfig,boolean,boolean)→changeUnitConfig（切换单位配置） a(CustomUnitConfig,boolean,boolean,CustomUnitDataField[])→changeUnitC…；a(CustomUnitConfig,boolean,boolean,CustomUnitDataField[])→changeUnitConfig（切换配置并应用字段差异） 炮塔：a(TurretConfig,int,float,float,boolean)… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `a(Projectile, BaseUnit, int, CustomProjectileTemplate, float, float, float, float): void` | `initializeProjectile(Projectile, BaseUnit, int, CustomProjectileTemplate, float, float, float, float): void` | a(Projectile,BaseUnit,int,CustomProjectileTemplate,float,float,float,float)→initializeProjectile（按模板初始化炮弹字段） a(BaseUnit,float,floa… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `a(TurretConfig): boolean` | `canAffordTurretShot(TurretConfig): boolean` | a(TurretConfig)→canAffordTurretShot（炮塔开火能量/资源是否足够） b(TurretConfig)→payTurretShotCost（扣除炮塔开火成本） a(int,boolean)→computeTurretPositio… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `a(TurretConfig, int, BaseUnit, boolean, boolean): boolean` | `canTurretAttackUnit(TurretConfig, int, BaseUnit, boolean, boolean): boolean` | a(TurretConfig,int,BaseUnit,boolean,boolean)→canTurretAttackUnit（炮塔能否攻击目标） a(TurretConfig)→canAffordTurretShot（炮塔开火能量/资源是否足够） b(Tu… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `a(TurretConfig, int, float, float, boolean): boolean` | `isPointInTurretRange(TurretConfig, int, float, float, boolean): boolean` | a(TurretConfig,int,float,float,boolean)→isPointInTurretRange（点是否在炮塔射程内） a(TurretConfig,int,BaseUnit,boolean,boolean)→canTurretAtta… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `a(float, CustomUnitCondition[]): void` | `evaluateAutoTriggerConditions(float, CustomUnitCondition[]): void` | a(float,CustomUnitCondition[])→evaluateAutoTriggerConditions（评估自动触发条件） b(float,boolean)→updateAutoTriggers（推进自动触发冷却并按频率检查条件） a(Ani… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `a(float, int): void` | `processAllQueuedEvents(float, int): void` | a(float,int)→processAllQueuedEvents（处理事件队列，递归上限 105） s(float)→noop（空实现占位） dD()→clearQueuedEvents（清空待处理事件队列） dE()→noop（空实现占位） dF()→… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `a(int, boolean): Vector3D` | `computeTurretPosition(int, boolean): Vector3D` | a(int,boolean)→computeTurretPosition（计算炮塔世界坐标） 弹药：a(BaseUnit,int,CustomProjectileTemplate,float,float,float,float)→spawnProjectile… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `a(projectile): void` | `completeQueueItem(projectile): void` | a(Projectile) → completeQueueItem（各工厂实现） - FactoryQueueManager.a(Projectile) → setActiveQueueItem（仅管理器内部，和队列完成区分） - OrderableUnit/… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `aS(): boolean` | `canAcceptCommands(): boolean` | — | aS() 改名 canAcceptCommands, m(BaseUnit) 改名 onUnitConstructed, b(BaseUnit,int) 改名 onTurretWarmupStart |
| `ah(): boolean` | `canAttackTargetsNotTouchingWater(): boolean` | ah() → canAttackTargetsNotTouchingWater（联动 OrderableUnit/CustomUnit/AttackSubmarine） 同步 UnitTypeEnum 的 loadTextures 调用点 | 38：AmphibiousJet 7 个短方法改名 |
| `b(AnimationSet): void` | `removeActionTags(AnimationSet): void` | b(AnimationSet)→removeActionTags（移除动画标签） 杂项：a(float,int)→processAllQueuedEvents（处理事件队列，递归上限 105） s(float)→noop（空实现占位） dD()→clearQu… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `b(BaseUnit, boolean, boolean): boolean` | `ejectTransportedUnit(BaseUnit, boolean, boolean): boolean` | b(BaseUnit,boolean,boolean)→ejectTransportedUnit（按出口位置弹出单个搭载单位） dI()→getUsedTransportSlots（已占用运输槽数） 配置切换：a(CustomUnitConfig,boolea… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `b(BaseUnit, int): void` | `onTurretWarmupStart(BaseUnit, int): void` | — | aS() 改名 canAcceptCommands, m(BaseUnit) 改名 onUnitConstructed, b(BaseUnit,int) 改名 onTurretWarmupStart |
| `b(TurretConfig): void` | `payTurretShotCost(TurretConfig): void` | b(TurretConfig)→payTurretShotCost（扣除炮塔开火成本） a(int,boolean)→computeTurretPosition（计算炮塔世界坐标） 弹药：a(BaseUnit,int,CustomProjectileTempl… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `b(UnitEventType): void` | `triggerUnitEvent(UnitEventType): void` | b(UnitEventType)→triggerUnitEvent（入队并触发单位事件绑定） a(float,CustomUnitCondition[])→evaluateAutoTriggerConditions（评估自动触发条件） b(float,bool… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `b(float, boolean): void` | `updateAutoTriggers(float, boolean): void` | b(float,boolean)→updateAutoTriggers（推进自动触发冷却并按频率检查条件） a(AnimationSet,boolean)→setActionTags（设置当前动作动画集） j(boolean)→resetActionTags（… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `b(int, float): boolean` | `updateTurretIdleBehavior(int, float): boolean` | b(int,float) → updateTurretIdleBehavior（7 个类声明 + 2 处调用） 审查修复： - OrderableUnit.advanceMovementLevelTowardTarget 里原 `a(baseUnit, i)`… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `bI(): boolean` | `isBuildingInstance(): boolean` | bI()->isBuildingInstance（BaseBuilding 返回 true | BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `bJ(): boolean` | `canBuildUnits(): boolean` | bJ()->canBuildUnits（CustomUnit 返回 unitConfig.canBuildUnits，各工厂返回 true，即能否生产单位） | BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `bO(): boolean` | `isBioUnit(): boolean` | bO()->isBioUnit | BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `bP(): boolean` | `isBugUnit(): boolean` | bP()->isBugUnit（据 CustomUnit 覆盖返回 unitConfig.isBio/isBug 与编辑器 bio 过滤器确认） | BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `bU(): boolean` | `canShowHealthChange(): boolean` | bU()->canShowHealthChange | BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bV(): float` | `getBuildProgressBar(): float` | bV()->getBuildProgressBar（建造进度条值，-1 表示隐藏，与相邻 getSecondaryBarProgress 对应） | BaseUnit 的 bV 建造进度条方法 |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bd(): float` | `getMaxEnergy(): float` | bd()->getMaxEnergy（CustomUnit 返回 maxEnergy，其余为 0） | BaseUnit 的中立/能量/渲染开关短方法 |
| `be(): UnitBehaviorType` | `getBehaviorType(): UnitBehaviorType` | be()->getBehaviorType | OrderableUnit 的炮塔访问器与纹理刷新 |
| `bf(): boolean` | `isPassiveTargetingEnabled(): boolean` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bg(): boolean` | `joinsGroupFormations(): boolean` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bm(): boolean` | `isTurretRotateWithBody(): boolean` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bp(): int` | `getBloodParticleCount(): int` | bp()->getBloodParticleCount（实验/建筑/普通分别 8/7/4） | OrderableUnit 的视野/粒子/挂载短方法 |
| `bq(): void` | `spawnScorchMark(): void` | bq()->spawnScorchMark（液体表面不留焦痕） | OrderableUnit 的视野/粒子/挂载短方法 |
| `bu(): void` | `markDeadAndCleanup(): void` | bu()->markDeadAndCleanup（标记死亡+基础清理） | BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bv(): void` | `runDeathFlow(): void` | bv()->runDeathFlow（死亡流程，源码注释明确） | BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `c(BaseUnit): float` | `getNanoRepairSpeed(BaseUnit): float` | — | v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `cb(): void` | `drawRangeIndicators(): void` | — | BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `cc(): Rect` | `getFootprintBounds(): Rect` | cc()->getFootprintBounds | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `cd(): Rect` | `getFootprintSize(): Rect` | cd()->getFootprintSize（footprint Rect） | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | cm()->getHighPriorityActionId | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(BaseUnit, boolean): boolean` | `canLoadUnit(BaseUnit, boolean): boolean` | — | d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `dB(): void` | `resetLegInstances(): void` | dB()→resetLegInstances（标记全部腿实例待重置并刷新） dC()→getAvailableUpgradeActions（收集可用升级动作） 事件与动画：b(UnitEventType)→triggerUnitEvent（入队并触发单位事件绑… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `dC(): ArrayList` | `getAvailableUpgradeActions(): ArrayList` | dC()→getAvailableUpgradeActions（收集可用升级动作） 事件与动画：b(UnitEventType)→triggerUnitEvent（入队并触发单位事件绑定） a(float,CustomUnitCondition[])→eval… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `dD(): void` | `clearQueuedEvents(): void` | dD()→clearQueuedEvents（清空待处理事件队列） dE()→noop（空实现占位） dF()→refreshDrawLayer（按移动类型刷新绘制层） dG()→passesVisibilityChecks（对本地玩家的可见性检查） a(At… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `dE(): void` | `noop(): void` | dE()→noop（空实现占位） dF()→refreshDrawLayer（按移动类型刷新绘制层） dG()→passesVisibilityChecks（对本地玩家的可见性检查） a(AttachmentSlotDefinition)→getAttache… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `dF(): void` | `refreshDrawLayer(): void` | dF()→refreshDrawLayer（按移动类型刷新绘制层） dG()→passesVisibilityChecks（对本地玩家的可见性检查） a(AttachmentSlotDefinition)→getAttachedUnit（取挂载槽上的单位） d… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `dG(): boolean` | `passesVisibilityChecks(): boolean` | dG()→passesVisibilityChecks（对本地玩家的可见性检查） a(AttachmentSlotDefinition)→getAttachedUnit（取挂载槽上的单位） dH()→isAttachmentDamageImmune（挂载数据是… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `dH(): boolean` | `isAttachmentDamageImmune(): boolean` | dH()→isAttachmentDamageImmune（挂载数据是否提供伤害免疫） dJ()→ensureOwnUnitStats（若 UnitStats 仍共享则拷贝一份） 流程：precheck 0 error → decl 39 处 → 编译多轮修复… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `dI(): int` | `getUsedTransportSlots(): int` | dI()→getUsedTransportSlots（已占用运输槽数） 配置切换：a(CustomUnitConfig,boolean,boolean)→changeUnitConfig（切换单位配置） a(CustomUnitConfig,boolean,b… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `dJ(): void` | `ensureOwnUnitStats(): void` | dJ()→ensureOwnUnitStats（若 UnitStats 仍共享则拷贝一份） 流程：precheck 0 error → decl 39 处 → 编译多轮修复（CustomUnit 内部与外部调用共 93 处）→ verify 通过（残留 0 | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `dk(): boolean` | `isImageSmoothingWhenZoomedIn(): boolean` | dk()->isImageSmoothingWhenZoomedIn（unitConfig.imageSmoothingWhenZoomedIn） | BaseUnit 的中立/能量/渲染开关短方法 |
| `dl(): boolean` | `isLowHpFireDisabled(): boolean` | dl()->isLowHpFireDisabled | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `dm(): boolean` | `isLowHpSmokeDisabled(): boolean` | dm()->isLowHpSmokeDisabled（据 CustomUnit 覆盖的 disableLowHpFire/disableLowHpSmoke 确认） | BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `dp(): boolean` | `isShowSelectionIndicator(): boolean` | dp()->isShowSelectionIndicator（unitConfig.showSelectionIndicator） | BaseUnit 的中立/能量/渲染开关短方法 |
| `ds(): void` | `dropTransportedUnitsOnDeath(): void` | ds()→dropTransportedUnitsOnDeath（死亡时按配置释放搭载单位） h(boolean)→ejectAllTransportedUnits（弹出全部搭载单位，可按配置处死） b(BaseUnit,boolean,boolean)→ej… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `du(): void` | `initLegInstances(): void` | du()→initLegInstances（按腿配置初始化腿实例） dv()→resetLegController（重置腿控制器） dB()→resetLegInstances（标记全部腿实例待重置并刷新） dC()→getAvailableUpgradeAc… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `dv(): void` | `resetLegController(): void` | dv()→resetLegController（重置腿控制器） dB()→resetLegInstances（标记全部腿实例待重置并刷新） dC()→getAvailableUpgradeActions（收集可用升级动作） 事件与动画：b(UnitEventT… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(BaseUnit): void` | `unloadUnit(BaseUnit): void` | — | d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `e(BaseUnit, boolean): boolean` | `loadUnit(BaseUnit, boolean): boolean` | — | d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `e(int): float` | `getTurretWarmup(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `f(PlayerTeam): void` | `applyUnitTeam(PlayerTeam): void` | — | o(float) 改名 setCurrentHealth, d(PlayerTeam) 改名 isVisibleToTeam, f(PlayerTeam) 改名 applyUnitTeam |
| `f(int): float` | `getTurretWarmupCooldownRate(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(boolean): boolean` | `ejectLastTransportedUnit(boolean): boolean` | g(boolean)→ejectLastTransportedUnit（弹出最后一个搭载单位） ds()→dropTransportedUnitsOnDeath（死亡时按配置释放搭载单位） h(boolean)→ejectAllTransportedUnits… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `h(boolean): void` | `ejectAllTransportedUnits(boolean): void` | h(boolean)→ejectAllTransportedUnits（弹出全部搭载单位，可按配置处死） b(BaseUnit,boolean,boolean)→ejectTransportedUnit（按出口位置弹出单个搭载单位） dI()→getUsedT… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `h(int): float` | `getTurretOffsetX(int): float` | h(int)->getTurretOffsetX | OrderableUnit 的炮塔访问器与纹理刷新 |
| `i(): boolean` | `isFlying(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `i(boolean): void` | `cancelQueuedBuilds(boolean): void` | i(boolean)→cancelQueuedBuilds（清空工厂队列，refund 时退款） F(BaseUnit)→placeUnitAtExit（把单位摆到出口并视情况装回） 腿：du()→initLegInstances（按腿配置初始化腿实例） dv… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `i(int): float` | `getTurretOffsetY(int): float` | i(int)->getTurretOffsetY（炮塔横/纵偏移，注释明确） | OrderableUnit 的炮塔访问器与纹理刷新 |
| `j(boolean): void` | `resetActionTags(boolean): void` | j(boolean)→resetActionTags（把动画集重置为配置 tags） a(AnimationSet)→addActionTags（合并添加动画标签） b(AnimationSet)→removeActionTags（移除动画标签） 杂项：a(f… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `m(BaseUnit): void` | `onUnitConstructed(BaseUnit): void` | — | aS() 改名 canAcceptCommands, m(BaseUnit) 改名 onUnitConstructed, b(BaseUnit,int) 改名 onTurretWarmupStart |
| `o(): boolean` | `isStayNeutral(): boolean` | o()->isStayNeutral（CustomUnit 返回 unitConfig.stayNeutral | BaseUnit 的中立/能量/渲染开关短方法 |
| `p(): boolean` | `isCreateNeutral(): boolean` | p()->isCreateNeutral（unitConfig.createNeutral） | BaseUnit 的中立/能量/渲染开关短方法 |
| `p(int): float` | `getTurretImageScale(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `q(): boolean` | `isUnrepairable(): boolean` | q()->isUnrepairable：CustomUnit 实现直接返回 unitConfig.isUnrepairableUnit，且 canRepairTarget/canRepairUnit 开头都是 if (baseUnit.q()) return … | BaseUnit 的 u/t/q/P 四个判定方法 |
| `q(int): float` | `getDamage(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): CustomUnitConfig` | `getUnitType(): CustomUnitConfig` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `r(int): boolean` | `canTurretShoot(int): boolean` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `s(): int` | `getVisionRadiusTiles(): int` | s()->getVisionRadiusTiles（单位提供视野半径，格） | OrderableUnit 的视野/粒子/挂载短方法 |
| `s(float): void` | `noop(float): void` | s(float)→noop（空实现占位） dD()→clearQueuedEvents（清空待处理事件队列） dE()→noop（空实现占位） dF()→refreshDrawLayer（按移动类型刷新绘制层） dG()→passesVisibilityChe… | 改名批次 32：自有短方法 39 个（@Override 族留待基类/接口联动批次） |
| `s(int): boolean` | `isTurretWarmupNoReset(int): boolean` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `t(): boolean` | `isUnselectable(): boolean` | t()->isUnselectable：CustomUnit 返回 unitConfig.isUnselectable（另有挂载位标记），所有调用点都是排除可选中/可控单位 | BaseUnit 的 u/t/q/P 四个判定方法 |
| `t(int): float` | `getTurretWarmupShootDelayTransfer(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `u(int): boolean` | `isTurretActive(int): boolean` | u(int)->isTurretActive（共用炮塔跟随主炮塔激活状态） | OrderableUnit 的炮塔访问器与纹理刷新 |
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |
| `v(BaseUnit): int` | `getReclaimRange(BaseUnit): int` | — | v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `w(BaseUnit): boolean` | `isReclaimRangeMelee(BaseUnit): boolean` | — | v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `x(): float` | `getHealthRatio(): float` | x()->getHealthRatio（源码注释：生命比例，满血返回 -1） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `x(BaseUnit): boolean` | `isRepairRangeMelee(BaseUnit): boolean` | — | v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `x(int): float` | `getTurretMaxAttackAngle(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `y(): int` | `getBuildRange(): int` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `y(int): float` | `getTurretTurnSpeedDeceleration(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### CustomUnitActionHandler

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): FastArrayList` | `getActions(): FastArrayList` | — | custom 包的动作处理与单位类型引用 |
| `a(CustomUnit, PointF, BaseUnit): void` | `queueActions(CustomUnit, PointF, BaseUnit): void` | — | custom 包的动作处理与单位类型引用 |
| `a(CustomUnit, PointF, BaseUnit, int, int): void` | `triggerActions(CustomUnit, PointF, BaseUnit, int, int): void` | — | custom 包的动作处理与单位类型引用 |
| `a(CustomUnitConfig): void` | `preload(CustomUnitConfig): void` | — | custom 包的动作处理与单位类型引用 |
| `b(CustomUnitConfig): void` | `linkActions(CustomUnitConfig): void` | — | custom 包的动作处理与单位类型引用 |

### CustomUnitAnimation

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnit): void` | `spawnEffect(CustomUnit): void` | — | 重写本地化文本与动画配置的短方法 |
| `a(CustomUnitConfig, String, String): void` | `parseConfig(CustomUnitConfig, String, String): void` | — | 重写本地化文本与动画配置的短方法 |

### CustomUnitAnimationController

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `stop(): void` | — | 重写单位动画状态机的短方法 |
| `a(AnimationConfig): boolean` | `isPlaying(AnimationConfig): boolean` | — | 重写单位动画状态机的短方法 |
| `a(AnimationConfig, int): void` | `play(AnimationConfig, int): void` | — | 重写单位动画状态机的短方法 |
| `a(AnimationConfig, int, boolean): void` | `play(AnimationConfig, int, boolean): void` | — | 重写单位动画状态机的短方法 |
| `a(float): void` | `update(float): void` | — | 重写单位动画状态机的短方法 |
| `b(): void` | `fadeOutAndStop(): void` | — | 重写单位动画状态机的短方法 |

### CustomUnitAnimationReference

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `validate(): void` | — | 重写关键帧、动画引用、生成列表与声音列表 |
| `b(): AnimationConfig` | `resolve(): AnimationConfig` | — | 重写关键帧、动画引用、生成列表与声音列表 |

### CustomUnitConfig

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): UnitPrice` | `getStreamingCost(): UnitPrice` | B()->getStreamingCost | UnitType 接口的查询类短方法 |
| `D(): float` | `getBuildSpeed(): float` | D()->getBuildSpeed（52 个覆盖） | UnitType 接口的创建与价格类短方法（收尾） |
| `a(): BaseUnit` | `createUnitInstance(): BaseUnit` | a()->createUnitInstance（createUnit 已被 UnitTypeEnum 的 boolean 方法占用，故加 Instance 后缀） | UnitType 接口的创建与价格类短方法（收尾） |
| `a(BaseUnit): int` | `getExtraBuildRange(BaseUnit): int` | a(BaseUnit)->getExtraBuildRange；a(this)->getExtraBuildRange，其余整型实参->getSpecialActions，共判 25 行 | UnitType 接口的创建与价格类短方法（收尾） |
| `a(int): ArrayList<AbstractUnitAction>` | `getSpecialActions(int): ArrayList<AbstractUnitAction>` | a(int)->getSpecialActions | UnitType 接口的创建与价格类短方法（收尾） |
| `b(int): int` | `getUnitCostAtLevel(int): int` | b(int)->getUnitCostAtLevel | UnitType 接口的查询类短方法 |
| `c(): int` | `getUnitCost(): int` | c()->getUnitCost（53 个枚举常量覆盖同步） | UnitType 接口的创建与价格类短方法（收尾） |
| `d(): SelectUnitTypeAction` | `getSelectAction(): SelectUnitTypeAction` | d()->getSelectAction | UnitType 接口的查询类短方法 |
| `d(int): UnitPrice` | `getUnitPriceAtLevel(int): UnitPrice` | d(int)->getUnitPriceAtLevel | UnitType 接口的查询类短方法 |
| `f(): String` | `getUnitDescription(): String` | f()->getUnitDescription | UnitType 接口的查询类短方法 |
| `g(): int` | `getTechLevel(): int` | g()->getTechLevel | UnitType 接口的查询类短方法 |
| `h(): void` | `refreshActions(): void` | h()->refreshActions | UnitType 接口的创建与价格类短方法（收尾） |
| `k(): boolean` | `isIgnoredInUnitCap(): boolean` | k()->isIgnoredInUnitCap | UnitType 接口的查询类短方法 |
| `l(): boolean` | `isBuilder(): boolean` | l()->isBuilder | UnitType 接口的查询类短方法 |
| `m(): boolean` | `isUsableAsBuilder(): boolean` | m()->isUsableAsBuilder | UnitType 接口的查询类短方法 |
| `n(): boolean` | `isUsableAsHarvester(): boolean` | n()->isUsableAsHarvester | UnitType 接口的查询类短方法 |
| `o(): UnitMovementType` | `getMovementType(): UnitMovementType` | o()->getMovementType | UnitType 接口的查询类短方法 |
| `p(): boolean` | `isPlaceOnlyOnResPool(): boolean` | p()->isPlaceOnlyOnResPool | UnitType 接口的查询类短方法 |
| `q(): PlacementRules` | `getPlacementRules(): PlacementRules` | q()->getPlacementRules | UnitType 接口的查询类短方法 |
| `u(): UnitPrice` | `getUnitPrice(): UnitPrice` | u()->getUnitPrice | UnitType 接口的查询类短方法 |
| `v(): String` | `getTypeId(): String` | v()->getTypeId | UnitType 接口的查询类短方法 |
| `w(): boolean` | `isLocked(): boolean` | w->isLocked | UnitType 接口的查询类短方法 |
| `x(): AnimationSet` | `getAnimationSet(): AnimationSet` | x()->getAnimationSet | UnitType 接口的查询类短方法 |
| `y(): boolean` | `hasCreditResourceCost(): boolean` | y()->hasCreditResourceCost | UnitType 接口的查询类短方法 |
| `z(): Texture` | `getBuildIcon(): Texture` | z()->getBuildIcon | UnitType 接口的查询类短方法 |

### CustomUnitData

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `d: float` | `frameValue: float` | — | 重写关键帧、动画引用、生成列表与声音列表 |

### CustomUnitDataField

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): LogicBoolean.ReturnType` | `getReturnType(): LogicBoolean.ReturnType` | a()→getReturnType（字段返回值类型） a(CustomUnit,LogicBoolean,Operator)→applyOperator（按运算符读写字段） 流程：precheck 0 error → decl 4 文件 30 处 → 编译 1… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(CustomUnit, LogicBoolean, VariableScope.CachedWriter.Operator): void` | `applyOperator(CustomUnit, LogicBoolean, VariableScope.CachedWriter.Operator): void` | a(CustomUnit,LogicBoolean,Operator)→applyOperator（按运算符读写字段） 流程：precheck 0 error → decl 4 文件 30 处 → 编译 118 条错误（9 文件）→ fix 57 处 → 编译… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(CustomUnit, UnitStats): double` | `getValue(CustomUnit, UnitStats): double` | a(CustomUnit)→getValue（读取单位实例字段值） a(UnitStats)→getValue（读取模板 stats 字段值） a(CustomUnit,double)→setValue（写入字段并标脏） a(UnitStats,double)…；a(CustomUnit,UnitStats)→getValue（读取字段值） a(CustomUnit)→getValue（读取单位实例字段值） a(UnitStats)→getValue（读取模板 stats 字段值） a(CustomUnit,doubl… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(CustomUnit, double): void` | `setValue(CustomUnit, double): void` | a(CustomUnit,double)→setValue（写入字段并标脏） a(UnitStats,double)→setValue（写入模板 stats 字段） b(CustomUnit,double)→setRawValue（不标脏的原始实例写入） b(…；a(UnitStats,double)→setValue（写入模板 stats 字段） b(CustomUnit,double)→setRawValue（不标脏的原始实例写入） b()→isInstanceField（该字段是否为实例字段） a()→getRe… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `b(): boolean` | `isInstanceField(): boolean` | b()→isInstanceField（该字段是否为实例字段） a()→getReturnType（字段返回值类型） a(CustomUnit,LogicBoolean,Operator)→applyOperator（按运算符读写字段） 流程：precheck… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |

### CustomUnitDirectionConfig

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String, String, boolean): CustomUnitDirectionConfig` | `parse(CustomUnitConfig, IniFile, String, String, boolean): CustomUnitDirectionConfig` | — | 重写本地化文本与动画配置的短方法 |

### CustomUnitEventData

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `clear(): void` | — | 重写本地化文本与动画配置的短方法 |

### CustomUnitProjectileReference

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `resolve(): void` | — | custom 包的动作处理与单位类型引用 |
| `b(): void` | `resolveDependencies(): void` | — | custom 包的动作处理与单位类型引用 |

### CustomUnitSpawnList

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): boolean` | `hasItems(): boolean` | — | 重写关键帧、动画引用、生成列表与声音列表 |
| `a(float, float, float, float, GameObject): Effect` | `spawn(float, float, float, float, GameObject): Effect` | — | 重写关键帧、动画引用、生成列表与声音列表 |
| `a(float, float, float, float, GameObject, int, short): Effect` | `spawn(float, float, float, float, GameObject, int, short): Effect` | — | 重写关键帧、动画引用、生成列表与声音列表 |
| `b(): boolean` | `isPresent(): boolean` | — | 重写关键帧、动画引用、生成列表与声音列表 |
| `c(): void` | `resolveItems(): void` | — | 重写关键帧、动画引用、生成列表与声音列表 |

### CustomUnitTypeReference

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `resolve(): void` | — | custom 包的动作处理与单位类型引用 |
| `c(): CustomUnitConfig` | `getUnitType(): CustomUnitConfig` | — | custom 包的动作处理与单位类型引用 |

### EffectTemplate

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String): void` | `loadFromIni(CustomUnitConfig, IniFile, String): void` | a(CustomUnitConfig,IniFile,String) → loadFromIni（解析 ini 模板段） 同步 CustomUnitSpawnList | 40：EffectTemplate 4 个短方法改名 |
| `a(float): float` | `randomSymmetric(float): float` | a(float) → randomSymmetric（对称随机量，半径 0 返回 0） a(float,float) → randomRange（区间随机量） a(CustomUnitConfig,IniFile,String) → loadFromIni（解… | 40：EffectTemplate 4 个短方法改名 |
| `a(float, float): float` | `randomRange(float, float): float` | a(float,float) → randomRange（区间随机量） a(CustomUnitConfig,IniFile,String) → loadFromIni（解析 ini 模板段） 同步 CustomUnitSpawnList | 40：EffectTemplate 4 个短方法改名 |
| `a(float, float, float, float, GameObject, int, short): Effect` | `spawnEffect(float, float, float, float, GameObject, int, short): Effect` | a(7参) → spawnEffect（按模板生成特效，含概率/内置类型/可见性/迷雾） a(float) → randomSymmetric（对称随机量，半径 0 返回 0） a(float,float) → randomRange（区间随机量） a(Cus… | 40：EffectTemplate 4 个短方法改名 |

### LanguagePart

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(String, String): void` | `replaceAll(String, String): void` | — | custom 包的动作处理与单位类型引用 |

### LocalizedText

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `resolve(): void` | — | 重写本地化文本与动画配置的短方法 |
| `a(BaseUnit): String` | `formatWithParsedParts(BaseUnit): String` | — | 重写本地化文本与动画配置的短方法 |
| `a(LocaleString): LocalizedText` | `fromLocaleString(LocaleString): LocalizedText` | — | 重写本地化文本与动画配置的短方法 |
| `a(String): LocalizedText` | `fromText(String): LocalizedText` | — | 重写本地化文本与动画配置的短方法 |
| `a(String, boolean): LocalePart[]` | `parseParts(String, boolean): LocalePart[]` | — | 重写本地化文本与动画配置的短方法 |
| `a(boolean): void` | `resolve(boolean): void` | — | 重写本地化文本与动画配置的短方法 |
| `b(): String` | `resolveText(): String` | — | 重写本地化文本与动画配置的短方法 |
| `b(BaseUnit): String` | `formatForUnit(BaseUnit): String` | — | 重写本地化文本与动画配置的短方法 |
| `c(): void` | `refreshCache(): void` | — | 重写本地化文本与动画配置的短方法 |

### SoundList

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): boolean` | `play(): boolean` | — | 重写关键帧、动画引用、生成列表与声音列表 |
| `a(CustomUnitConfig, String): SoundList` | `parse(CustomUnitConfig, String): SoundList` | — | 重写关键帧、动画引用、生成列表与声音列表 |
| `a(CustomUnitConfig, String, SoundList): SoundList` | `parse(CustomUnitConfig, String, SoundList): SoundList` | — | 重写关键帧、动画引用、生成列表与声音列表 |
| `a(float): void` | `setVolume(float): void` | — | 重写关键帧、动画引用、生成列表与声音列表 |
| `a(float, float, float): boolean` | `play(float, float, float): boolean` | — | 重写关键帧、动画引用、生成列表与声音列表 |
| `a(float, float, float, boolean): boolean` | `play(float, float, float, boolean): boolean` | — | 重写关键帧、动画引用、生成列表与声音列表 |

### UnitDataField

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnit): double` | `getValue(CustomUnit): double` | a(CustomUnit)→getValue（读取单位实例字段值） a(UnitStats)→getValue（读取模板 stats 字段值） a(CustomUnit,double)→setValue（写入字段并标脏） a(UnitStats,double)…；a(CustomUnit,UnitStats)→getValue（读取字段值） a(CustomUnit)→getValue（读取单位实例字段值） a(UnitStats)→getValue（读取模板 stats 字段值） a(CustomUnit,doubl… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(CustomUnit, UnitStats): double` | `getValue(CustomUnit, UnitStats): double` | a(CustomUnit)→getValue（读取单位实例字段值） a(UnitStats)→getValue（读取模板 stats 字段值） a(CustomUnit,double)→setValue（写入字段并标脏） a(UnitStats,double)…；a(CustomUnit,UnitStats)→getValue（读取字段值） a(CustomUnit)→getValue（读取单位实例字段值） a(UnitStats)→getValue（读取模板 stats 字段值） a(CustomUnit,doubl… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(CustomUnit, double): void` | `setValue(CustomUnit, double): void` | a(CustomUnit,double)→setValue（写入字段并标脏） a(UnitStats,double)→setValue（写入模板 stats 字段） b(CustomUnit,double)→setRawValue（不标脏的原始实例写入） b(…；a(UnitStats,double)→setValue（写入模板 stats 字段） b(CustomUnit,double)→setRawValue（不标脏的原始实例写入） b()→isInstanceField（该字段是否为实例字段） a()→getRe… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `b(): boolean` | `isInstanceField(): boolean` | b()→isInstanceField（该字段是否为实例字段） a()→getReturnType（字段返回值类型） a(CustomUnit,LogicBoolean,Operator)→applyOperator（按运算符读写字段） 流程：precheck… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `b(CustomUnit, double): void` | `setRawValue(CustomUnit, double): void` | b(CustomUnit,double)→setRawValue（不标脏的原始实例写入） b()→isInstanceField（该字段是否为实例字段） a()→getReturnType（字段返回值类型） a(CustomUnit,LogicBoolean,… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |

### UnitStats

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnit): double` | `getValue(CustomUnit): double` | a(CustomUnit)→getValue（读取单位实例字段值） a(UnitStats)→getValue（读取模板 stats 字段值） a(CustomUnit,double)→setValue（写入字段并标脏） a(UnitStats,double)…；a(CustomUnit,UnitStats)→getValue（读取字段值） a(CustomUnit)→getValue（读取单位实例字段值） a(UnitStats)→getValue（读取模板 stats 字段值） a(CustomUnit,doubl… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(CustomUnit, GameInputStream, int): void` | `readChanges(CustomUnit, GameInputStream, int): void` | a(CustomUnit,GameInputStream,int)→readChanges（读取增量字段并应用） a(IniFile,String,String,CustomUnitDataField[])→parseFieldListFromIni（从 in… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(CustomUnit, UnitStats, CustomUnitConfig): void` | `applyNewStats(CustomUnit, UnitStats, CustomUnitConfig): void` | a(CustomUnit,UnitStats,CustomUnitConfig)→applyNewStats（单位切换到另一份 stats 时应用差异） a(UnitStats,CustomUnit,GameOutputStream)→writeChanges… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(CustomUnit, UnitStats, CustomUnitDataField[]): void` | `applyFieldChanges(CustomUnit, UnitStats, CustomUnitDataField[]): void` | a(CustomUnit,UnitStats,CustomUnitDataField[])→applyFieldChanges（把指定字段差异同步到单位） a(CustomUnit,UnitStats,CustomUnitConfig)→applyNewSta… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(CustomUnit, double): void` | `setValue(CustomUnit, double): void` | a(CustomUnit,double)→setValue（写入字段并标脏） a(UnitStats,double)→setValue（写入模板 stats 字段） b(CustomUnit,double)→setRawValue（不标脏的原始实例写入） b(…；a(UnitStats,double)→setValue（写入模板 stats 字段） b(CustomUnit,double)→setRawValue（不标脏的原始实例写入） b()→isInstanceField（该字段是否为实例字段） a()→getRe… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(IniFile, String, String, CustomUnitDataField[]): CustomUnitDataField[]` | `parseFieldListFromIni(IniFile, String, String, CustomUnitDataField[]): CustomUnitDataField[]` | a(IniFile,String,String,CustomUnitDataField[])→parseFieldListFromIni（从 ini 读字段名列表） a(String,CustomUnitDataField[])→parseFieldList（… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(LinkedHashMap, CustomUnitDataField): void` | `registerField(LinkedHashMap, CustomUnitDataField): void` | a(LinkedHashMap,CustomUnitDataField)→registerField（注册字段到注册表） b()→copy（返回标记为派生的独立副本） a(int)→getFieldById（按数字 id 查字段） a(CustomUnit,U… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(String, CustomUnitConfig, String, String): VariableScope.CachedWriter` | `createDataWriter(String, CustomUnitConfig, String, String): VariableScope.CachedWriter` | a(String,CustomUnitConfig,String,String)→createDataWriter（创建可缓存的 setUnitData 写入器） a(LinkedHashMap,CustomUnitDataField)→registerFie… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(String, CustomUnitDataField[]): CustomUnitDataField[]` | `parseFieldList(String, CustomUnitDataField[]): CustomUnitDataField[]` | a(String,CustomUnitDataField[])→parseFieldList（按名字解析字段列表） 数据字段类族（CustomUnitDataField / UnitDataField / UnitStatsDataField 及 UnitSt… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(UnitStats): double` | `getValue(UnitStats): double` | a(CustomUnit)→getValue（读取单位实例字段值） a(UnitStats)→getValue（读取模板 stats 字段值） a(CustomUnit,double)→setValue（写入字段并标脏） a(UnitStats,double)…；a(CustomUnit,UnitStats)→getValue（读取字段值） a(CustomUnit)→getValue（读取单位实例字段值） a(UnitStats)→getValue（读取模板 stats 字段值） a(CustomUnit,doubl… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(UnitStats, CustomUnit, GameOutputStream): void` | `writeChanges(UnitStats, CustomUnit, GameOutputStream): void` | a(UnitStats,CustomUnit,GameOutputStream)→writeChanges（增量序列化差异字段） a(CustomUnit,GameInputStream,int)→readChanges（读取增量字段并应用） a(IniFil… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(UnitStats, double): void` | `setValue(UnitStats, double): void` | a(CustomUnit,double)→setValue（写入字段并标脏） a(UnitStats,double)→setValue（写入模板 stats 字段） b(CustomUnit,double)→setRawValue（不标脏的原始实例写入） b(…；a(UnitStats,double)→setValue（写入模板 stats 字段） b(CustomUnit,double)→setRawValue（不标脏的原始实例写入） b()→isInstanceField（该字段是否为实例字段） a()→getRe… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(int): CustomUnitDataField` | `getFieldById(int): CustomUnitDataField` | a(int)→getFieldById（按数字 id 查字段） a(CustomUnit,UnitStats,CustomUnitDataField[])→applyFieldChanges（把指定字段差异同步到单位） a(CustomUnit,UnitSta… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `b(): UnitStats` | `copy(): UnitStats` | b()→copy（返回标记为派生的独立副本） a(int)→getFieldById（按数字 id 查字段） a(CustomUnit,UnitStats,CustomUnitDataField[])→applyFieldChanges（把指定字段差异同步到单… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `b(CustomUnit, double): void` | `setRawValue(CustomUnit, double): void` | b(CustomUnit,double)→setRawValue（不标脏的原始实例写入） b()→isInstanceField（该字段是否为实例字段） a()→getReturnType（字段返回值类型） a(CustomUnit,LogicBoolean,… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |

### UnitStatsDataField

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnit, UnitStats): double` | `getValue(CustomUnit, UnitStats): double` | a(CustomUnit)→getValue（读取单位实例字段值） a(UnitStats)→getValue（读取模板 stats 字段值） a(CustomUnit,double)→setValue（写入字段并标脏） a(UnitStats,double)…；a(CustomUnit,UnitStats)→getValue（读取字段值） a(CustomUnit)→getValue（读取单位实例字段值） a(UnitStats)→getValue（读取模板 stats 字段值） a(CustomUnit,doubl… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(CustomUnit, double): void` | `setValue(CustomUnit, double): void` | a(CustomUnit,double)→setValue（写入字段并标脏） a(UnitStats,double)→setValue（写入模板 stats 字段） b(CustomUnit,double)→setRawValue（不标脏的原始实例写入） b(…；a(UnitStats,double)→setValue（写入模板 stats 字段） b(CustomUnit,double)→setRawValue（不标脏的原始实例写入） b()→isInstanceField（该字段是否为实例字段） a()→getRe… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(UnitStats): double` | `getValue(UnitStats): double` | a(CustomUnit)→getValue（读取单位实例字段值） a(UnitStats)→getValue（读取模板 stats 字段值） a(CustomUnit,double)→setValue（写入字段并标脏） a(UnitStats,double)…；a(CustomUnit,UnitStats)→getValue（读取字段值） a(CustomUnit)→getValue（读取单位实例字段值） a(UnitStats)→getValue（读取模板 stats 字段值） a(CustomUnit,doubl… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `a(UnitStats, double): void` | `setValue(UnitStats, double): void` | a(CustomUnit,double)→setValue（写入字段并标脏） a(UnitStats,double)→setValue（写入模板 stats 字段） b(CustomUnit,double)→setRawValue（不标脏的原始实例写入） b(…；a(UnitStats,double)→setValue（写入模板 stats 字段） b(CustomUnit,double)→setRawValue（不标脏的原始实例写入） b()→isInstanceField（该字段是否为实例字段） a()→getRe… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |
| `b(): boolean` | `isInstanceField(): boolean` | b()→isInstanceField（该字段是否为实例字段） a()→getReturnType（字段返回值类型） a(CustomUnit,LogicBoolean,Operator)→applyOperator（按运算符读写字段） 流程：precheck… | 改名批次 30：注册表/序列化/字段解析 + 数据字段类族全部短方法清空 |

### UnitTypeReference

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `b(): void` | `resolveDependencies(): void` | — | custom 包的动作处理与单位类型引用 |
| `c(): UnitType` | `getUnitType(): UnitType` | — | custom 包的动作处理与单位类型引用 |
| `d(): String` | `getDisplayName(): String` | — | custom 包的动作处理与单位类型引用 |

## `com.corrodinggames.rts.game.units.custom.condition`

### StoredResources

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): StoredResources` | `lock(): StoredResources` | a()->lock（加锁并返回自身，静态空包哨兵初始化） | 改名批次 19：基础查询与实例写入族（15 个方法） |
| `a(BaseUnit): StoredResources` | `computeMissing(BaseUnit): StoredResources` | a(BaseUnit)->computeMissing | 改名批次 21：单位收支/显示/序列化/缺口族（14 个方法，短方法清空） |
| `a(BaseUnit, String, int, boolean): String` | `formatMissing(BaseUnit, String, int, boolean): String` | a(BaseUnit,String,int,boolean)->formatMissing | 改名批次 21：单位收支/显示/序列化/缺口族（14 个方法，短方法清空） |
| `a(GameInputStream): void` | `read(GameInputStream): void` | a(GameInputStream)->read | 改名批次 21：单位收支/显示/序列化/缺口族（14 个方法，短方法清空） |
| `a(GameOutputStream): void` | `write(GameOutputStream): void` | a(GameOutputStream)->write | 改名批次 21：单位收支/显示/序列化/缺口族（14 个方法，短方法清空） |
| `a(Resource): double` | `getAmount(Resource): double` | a(Resource)->getAmount（精确查找） | 改名批次 19：基础查询与实例写入族（15 个方法） |
| `a(Resource, double): void` | `setAmount(Resource, double): void` | a(Resource,double)->setAmount | 改名批次 19：基础查询与实例写入族（15 个方法） |
| `a(StoredResources): void` | `copyFrom(StoredResources): void` | a(StoredResources)->copyFrom | 改名批次 19：基础查询与实例写入族（15 个方法） |
| `a(StoredResources, BaseUnit): int` | `getMaxAffordableCount(StoredResources, BaseUnit): int` | a(SR,BaseUnit)->getMaxAffordableCount（经济上限 9999） | 改名批次 21：单位收支/显示/序列化/缺口族（14 个方法，短方法清空） |
| `a(StoredResources, BaseUnit, BaseUnit): boolean` | `transfer(StoredResources, BaseUnit, BaseUnit): boolean` | a(SR,BaseUnit,BaseUnit)->transfer（单位间转移） | 改名批次 21：单位收支/显示/序列化/缺口族（14 个方法，短方法清空） |
| `a(StoredResources, BaseUnit, double): boolean` | `canAfford(StoredResources, BaseUnit, double): boolean` | a(SR,BaseUnit,double)->canAfford（按 scale 放大） | 改名批次 21：单位收支/显示/序列化/缺口族（14 个方法，短方法清空） |
| `a(StoredResources, StoredResources): StoredResources` | `sum(StoredResources, StoredResources): StoredResources` | a(SR,SR)->sum（a+b） | 改名批次 20：合并/扣除/静态工厂/比较族（14 个方法） |
| `a(StoredResources, double): void` | `addScaled(StoredResources, double): void` | a(StoredResources,double)->addScaled | 改名批次 20：合并/扣除/静态工厂/比较族（14 个方法） |
| `a(StoredResources, double, double): void` | `addAllInRange(StoredResources, double, double): void` | a(StoredResources,double,double)->addAllInRange | 改名批次 20：合并/扣除/静态工厂/比较族（14 个方法） |
| `a(TextRenderQueue, boolean, boolean, int, boolean, boolean, BaseUnit, int): void` | `renderText(TextRenderQueue, boolean, boolean, int, boolean, boolean, BaseUnit, int): void` | a(TextRenderQueue,...)->renderText | 改名批次 21：单位收支/显示/序列化/缺口族（14 个方法，短方法清空） |
| `a(UnitPrice): void` | `mergePrice(UnitPrice): void` | a(UnitPrice)->mergePrice | 改名批次 20：合并/扣除/静态工厂/比较族（14 个方法） |
| `a(UnitPrice, double, double): void` | `mergePriceInRange(UnitPrice, double, double): void` | a(UnitPrice,double,double)->mergePriceInRange | 改名批次 20：合并/扣除/静态工厂/比较族（14 个方法） |
| `a(boolean, boolean, int, boolean, boolean): String` | `formatText(boolean, boolean, int, boolean, boolean): String` | a(boolean x5)->formatText | 改名批次 21：单位收支/显示/序列化/缺口族（14 个方法，短方法清空） |
| `a(double): void` | `scaleAll(double): void` | a(double)->scaleAll | 改名批次 19：基础查询与实例写入族（15 个方法） |
| `b(): void` | `clear(): void` | b()->clear（清空） | 改名批次 19：基础查询与实例写入族（15 个方法） |
| `b(Resource): double` | `getTotalAmount(Resource): double` | b(Resource)->getTotalAmount（含子资源合计） | 改名批次 19：基础查询与实例写入族（15 个方法） |
| `b(Resource, double): void` | `addAmount(Resource, double): void` | b(Resource,double)->addAmount | 改名批次 19：基础查询与实例写入族（15 个方法） |
| `b(StoredResources): void` | `addAll(StoredResources): void` | b(StoredResources)->addAll | 改名批次 20：合并/扣除/静态工厂/比较族（14 个方法） |
| `b(StoredResources, BaseUnit): boolean` | `canAfford(StoredResources, BaseUnit): boolean` | b(SR,BaseUnit)->canAfford | 改名批次 21：单位收支/显示/序列化/缺口族（14 个方法，短方法清空） |
| `b(StoredResources, BaseUnit, double): void` | `deductFromUnit(StoredResources, BaseUnit, double): void` | b(SR,BaseUnit,double)->deductFromUnit | 改名批次 21：单位收支/显示/序列化/缺口族（14 个方法，短方法清空） |
| `b(StoredResources, StoredResources): StoredResources` | `difference(StoredResources, StoredResources): StoredResources` | b(SR,SR)->difference（a-b） | 改名批次 20：合并/扣除/静态工厂/比较族（14 个方法） |
| `b(StoredResources, double): StoredResources` | `scaled(StoredResources, double): StoredResources` | b(SR,double)->scaled（a×scale） | 改名批次 20：合并/扣除/静态工厂/比较族（14 个方法） |
| `b(StoredResources, double, double): void` | `subtractAllInRange(StoredResources, double, double): void` | b(StoredResources,double,double)->subtractAllInRange | 改名批次 20：合并/扣除/静态工厂/比较族（14 个方法） |
| `b(UnitPrice, double, double): void` | `subtractPriceInRange(UnitPrice, double, double): void` | b(UnitPrice,double,double)->subtractPriceInRange | 改名批次 20：合并/扣除/静态工厂/比较族（14 个方法） |
| `c(): boolean` | `isEmpty(): boolean` | c()->isEmpty（无实际数量，34 处引用） | 改名批次 19：基础查询与实例写入族（15 个方法） |
| `c(Resource): void` | `ensureEntry(Resource): void` | c(Resource)->ensureEntry | 改名批次 19：基础查询与实例写入族（15 个方法） |
| `c(Resource, double): void` | `addAmountAlias(Resource, double): void` | c(Resource,double)->addAmountAlias（与 addAmount 逐行相同的同义方法） | 改名批次 19：基础查询与实例写入族（15 个方法） |
| `c(StoredResources): void` | `subtractAll(StoredResources): void` | c(StoredResources)->subtractAll | 改名批次 20：合并/扣除/静态工厂/比较族（14 个方法） |
| `c(StoredResources, BaseUnit): void` | `deductFromUnit(StoredResources, BaseUnit): void` | c(SR,BaseUnit)->deductFromUnit | 改名批次 21：单位收支/显示/序列化/缺口族（14 个方法，短方法清空） |
| `c(StoredResources, BaseUnit, double): void` | `addToUnit(StoredResources, BaseUnit, double): void` | c(SR,BaseUnit,double)->addToUnit | 改名批次 21：单位收支/显示/序列化/缺口族（14 个方法，短方法清空） |
| `d(): int` | `countNonZero(): int` | d()->countNonZero | 改名批次 19：基础查询与实例写入族（15 个方法） |
| `d(Resource, double): void` | `subtractAmount(Resource, double): void` | d(Resource,double)->subtractAmount | 改名批次 19：基础查询与实例写入族（15 个方法） |
| `d(StoredResources): StoredResources` | `copyOf(StoredResources): StoredResources` | d(SR)->copyOf（深拷贝） | 改名批次 20：合并/扣除/静态工厂/比较族（14 个方法） |
| `d(StoredResources, BaseUnit): void` | `addToUnit(StoredResources, BaseUnit): void` | d(SR,BaseUnit)->addToUnit | 改名批次 21：单位收支/显示/序列化/缺口族（14 个方法，短方法清空） |
| `e(): void` | `sortByDisplayOrder(): void` | e()->sortByDisplayOrder | 改名批次 19：基础查询与实例写入族（15 个方法） |
| `e(StoredResources): boolean` | `contentEquals(StoredResources): boolean` | e(StoredResources)->contentEquals | 改名批次 20：合并/扣除/静态工厂/比较族（14 个方法） |
| `f(StoredResources): boolean` | `hasOverlappingResources(StoredResources): boolean` | f(StoredResources)->hasOverlappingResources | 改名批次 20：合并/扣除/静态工厂/比较族（14 个方法） |
| `g(StoredResources): void` | `replaceWith(StoredResources): void` | g(StoredResources)->replaceWith（与 copyFrom 同义的第二个签名） | 改名批次 19：基础查询与实例写入族（15 个方法） |

## `com.corrodinggames.rts.game.units.custom.hooks`

### CustomUnitDecalRenderer

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `l: RectF` | `j: DecalListProcessor` | — | update workspace |

## `com.corrodinggames.rts.game.units.custom.logic`

### ConfigurableCustomAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomActionDef): UnitAction` | `fromActionDef(CustomActionDef): UnitAction` | — | 重写自定义动作的工厂与锁定检查 |
| `a(CustomUnitTrigger): UnitAction` | `fromTrigger(CustomUnitTrigger): UnitAction` | — | 重写自定义动作的工厂与锁定检查 |

### CustomAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `a(BaseUnit, int): boolean` | `isLocked(BaseUnit, int): boolean` | — | 重写自定义动作的工厂与锁定检查 |
| `a(OrderableUnit): void` | `onUnitClicked(OrderableUnit): void` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |

### CustomActionDef

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): String` | `getDisplayName(): String` | — | CustomActionDef 的显示名方法 |

## `com.corrodinggames.rts.game.units.custom.logic.actions`

### AnimationAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 7 个逻辑动作类的解析入口 |

### AttachmentAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 重写运输、挂载、内存动作与单位搜索回调 |

### ConvertResourceAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 7 个逻辑动作类的解析入口 |

### MemoryAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnit, VariableScope.MemoryNames): void` | `shrinkArrays(CustomUnit, VariableScope.MemoryNames): void` | — | 重写运输、挂载、内存动作与单位搜索回调 |
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 重写运输、挂载、内存动作与单位搜索回调 |

### MessageAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnit, String): String` | `formatMessage(CustomUnit, String): String` | — | 7 个逻辑动作类的解析入口 |
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 7 个逻辑动作类的解析入口 |
| `g: Pattern` | `MESSAGE_PATTERN: Pattern` | — | 7 个逻辑动作类的解析入口 |

### ResourceAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 7 个逻辑动作类的解析入口 |

### SendMessageAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 7 个逻辑动作类的解析入口 |

### SpawnUnitAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 7 个逻辑动作类的解析入口 |

### TagAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 7 个逻辑动作类的解析入口 |

### TransportAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 重写运输、挂载、内存动作与单位搜索回调 |

### UnitStatsAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 重写单位属性与寻路动作 |

### WaypointAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnit, float, float, BaseUnit, int): UnitCommand` | `buildWaypoint(CustomUnit, float, float, BaseUnit, int): UnitCommand` | — | 重写单位属性与寻路动作 |
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 重写单位属性与寻路动作 |
| `w: UnitSearchCallback` | `sharedCommand: UnitCommand` | — | 重写单位属性与寻路动作 |

## `com.corrodinggames.rts.game.units.custom.price`

### DynamicResourcePrice

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(BaseUnit): void` | `pay(BaseUnit): void` | a(BaseUnit)->pay（全额支付一份）；a(BaseUnit,double)->pay（按比例支付） | 改名批次 17：价格条件抽象族（6 个方法，3 个类） |
| `a(BaseUnit, double): void` | `pay(BaseUnit, double): void` | a(BaseUnit)->pay（全额支付一份）；a(BaseUnit,double)->pay（按比例支付） | 改名批次 17：价格条件抽象族（6 个方法，3 个类） |
| `a(CustomUnitConfig, IniFile, String, String, DynamicResourcePrice): DynamicResourcePrice` | `parseFromIni(CustomUnitConfig, IniFile, String, String, DynamicResourcePrice): DynamicResourcePrice` | a(CustomUnitConfig,IniFile,String,String,DynamicResourcePrice)->parseFromIni | 改名批次 18：资源/旗帜/解析族（9 个方法） |
| `a(CustomUnitConfig, String): DynamicResourcePrice` | `parse(CustomUnitConfig, String): DynamicResourcePrice` | a(CustomUnitConfig,String)->parse；a(CustomUnitConfig,String,boolean)->parse | 改名批次 18：资源/旗帜/解析族（9 个方法） |
| `a(CustomUnitConfig, String, boolean): DynamicResourcePrice` | `parse(CustomUnitConfig, String, boolean): DynamicResourcePrice` | a(CustomUnitConfig,String)->parse；a(CustomUnitConfig,String,boolean)->parse | 改名批次 18：资源/旗帜/解析族（9 个方法） |
| `a(int, int): boolean` | `hasAllFlags(int, int): boolean` | a(int,int)->hasAllFlags | 改名批次 18：资源/旗帜/解析族（9 个方法） |
| `b(BaseUnit): boolean` | `canAfford(BaseUnit): boolean` | b(BaseUnit)->canAfford（能否支付一份）；b(BaseUnit,double)->canAfford（能否支付 scale 份） | 改名批次 17：价格条件抽象族（6 个方法，3 个类） |
| `b(BaseUnit, double): boolean` | `canAfford(BaseUnit, double): boolean` | b(BaseUnit)->canAfford（能否支付一份）；b(BaseUnit,double)->canAfford（能否支付 scale 份） | 改名批次 17：价格条件抽象族（6 个方法，3 个类） |
| `b(int, int): boolean` | `hasAnyFlag(int, int): boolean` | b(int,int)->hasAnyFlag（位掩码测试） | 改名批次 18：资源/旗帜/解析族（9 个方法） |
| `d(BaseUnit): void` | `setResources(BaseUnit): void` | d(BaseUnit)->setResources（把每个资源设为配置值，setResourcesWithLogic） | 改名批次 18：资源/旗帜/解析族（9 个方法） |
| `e(BaseUnit): void` | `addResources(BaseUnit): void` | e(BaseUnit)->addResources（累加配置值，addResourcesWithLogic） | 改名批次 18：资源/旗帜/解析族（9 个方法） |
| `f(BaseUnit): void` | `applyFlagChanges(BaseUnit): void` | f(BaseUnit)->applyFlagChanges（应用 setFlag/unsetFlag 到 unitFlags） | 改名批次 18：资源/旗帜/解析族（9 个方法） |
| `g(BaseUnit): boolean` | `areFlagConditionsMet(BaseUnit): boolean` | g(BaseUnit)->areFlagConditionsMet（hasFlag 全有 | 改名批次 18：资源/旗帜/解析族（9 个方法） |

### PriceCondition

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(BaseUnit): void` | `pay(BaseUnit): void` | a(BaseUnit)->pay（全额支付一份）；a(BaseUnit,double)->pay（按比例支付） | 改名批次 17：价格条件抽象族（6 个方法，3 个类） |
| `a(BaseUnit, double): void` | `pay(BaseUnit, double): void` | a(BaseUnit)->pay（全额支付一份）；a(BaseUnit,double)->pay（按比例支付） | 改名批次 17：价格条件抽象族（6 个方法，3 个类） |
| `b(BaseUnit): boolean` | `canAfford(BaseUnit): boolean` | b(BaseUnit)->canAfford（能否支付一份）；b(BaseUnit,double)->canAfford（能否支付 scale 份） | 改名批次 17：价格条件抽象族（6 个方法，3 个类） |
| `b(BaseUnit, double): boolean` | `canAfford(BaseUnit, double): boolean` | b(BaseUnit)->canAfford（能否支付一份）；b(BaseUnit,double)->canAfford（能否支付 scale 份） | 改名批次 17：价格条件抽象族（6 个方法，3 个类） |
| `c(BaseUnit): boolean` | `tryPay(BaseUnit): boolean` | c(BaseUnit)->tryPay（能付则支付并返回 true）；c(BaseUnit,double)->tryPay（按比例尝试支付） | 改名批次 17：价格条件抽象族（6 个方法，3 个类） |
| `c(BaseUnit, double): boolean` | `tryPay(BaseUnit, double): boolean` | c(BaseUnit)->tryPay（能付则支付并返回 true）；c(BaseUnit,double)->tryPay（按比例尝试支付） | 改名批次 17：价格条件抽象族（6 个方法，3 个类） |

### UnitPrice

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): int` | `getCredits(): int` | a()->getCredits（金钱价格） | 改名批次 15：值/算术/相等族（11 个方法） |
| `a(BaseUnit): void` | `pay(BaseUnit): void` | a(BaseUnit)->pay（全额支付一份）；a(BaseUnit,double)->pay（按比例支付） | 改名批次 17：价格条件抽象族（6 个方法，3 个类） |
| `a(BaseUnit, BaseUnit): boolean` | `canPayFor(BaseUnit, BaseUnit): boolean` | a(BaseUnit,BaseUnit)->canPayFor（替 target 出钱判定） | 改名批次 16：支付/退款/标志位族（16 个非 @Override 方法） |
| `a(BaseUnit, boolean): int` | `getMaxAffordableCount(BaseUnit, boolean): int` | a(BaseUnit,boolean)->getMaxAffordableCount（最多能付几次） | 改名批次 16：支付/退款/标志位族（16 个非 @Override 方法） |
| `a(BaseUnit, double): void` | `pay(BaseUnit, double): void` | a(BaseUnit)->pay（全额支付一份）；a(BaseUnit,double)->pay（按比例支付） | 改名批次 17：价格条件抽象族（6 个方法，3 个类） |
| `a(BaseUnit, double, boolean): void` | `refund(BaseUnit, double, boolean): void` | a(BaseUnit,double,boolean)->refund（按比例退还） | 改名批次 16：支付/退款/标志位族（16 个非 @Override 方法） |
| `a(BaseUnit, int, boolean): String` | `formatMissingResources(BaseUnit, int, boolean): String` | a(BaseUnit,int,boolean)→formatMissingResources（缺料文本） a(GameOutputStream,UnitPrice)→writeNullablePrice（可空价格序列化） b(GameInputStream)→… | 改名批次 29：解析/标志位/显示/缺口/序列化族（15 个方法；两个序列化回调保留名不改） |
| `a(CustomUnitConfig, IniFile, String, String, UnitPrice): UnitPrice` | `parsePriceFromIniOrDefault(CustomUnitConfig, IniFile, String, String, UnitPrice): UnitPrice` | a(CustomUnitConfig,IniFile,String,String,UnitPrice)→parsePriceFromIniOrDefault（缺键返回默认价格，允许弹药） b(CustomUnitConfig,IniFile,String,St… | 改名批次 29：解析/标志位/显示/缺口/序列化族（15 个方法；两个序列化回调保留名不改） |
| `a(CustomUnitConfig, IniFile, String, String, boolean): UnitPrice` | `parsePriceFromIni(CustomUnitConfig, IniFile, String, String, boolean): UnitPrice` | a(CustomUnitConfig,IniFile,String,String,boolean)→parsePriceFromIni（从 ini 读价格，allowMissing 控制缺键行为） a(CustomUnitConfig,IniFile,Stri… | 改名批次 29：解析/标志位/显示/缺口/序列化族（15 个方法；两个序列化回调保留名不改） |
| `a(CustomUnitConfig, String): UnitPrice` | `parseStreamingPrice(CustomUnitConfig, String): UnitPrice` | a(CustomUnitConfig,String)→parseStreamingPrice（流式价格解析，禁止弹药） b(CustomUnitConfig,String)→parsePrice（完整价格字符串解析） a(boolean,boolean,int… | 改名批次 29：解析/标志位/显示/缺口/序列化族（15 个方法；两个序列化回调保留名不改） |
| `a(GameOutputStream, UnitPrice): void` | `writeNullablePrice(GameOutputStream, UnitPrice): void` | a(GameOutputStream,UnitPrice)→writeNullablePrice（可空价格序列化） b(GameInputStream)→readPrice（读取非空价格） 保留：a(GameOutputStream)/a(GameInputS… | 改名批次 29：解析/标志位/显示/缺口/序列化族（15 个方法；两个序列化回调保留名不改） |
| `a(TextRenderQueue, boolean, boolean, int, boolean): void` | `renderPriceText(TextRenderQueue, boolean, boolean, int, boolean): void` | a(TextRenderQueue,boolean,boolean,int,boolean)→renderPriceText（不带单位上下文的显示入口） b(TextRenderQueue,boolean,boolean,int,boolean,BaseUni… | 改名批次 29：解析/标志位/显示/缺口/序列化族（15 个方法；两个序列化回调保留名不改） |
| `a(TextRenderQueue, boolean, boolean, int, boolean, BaseUnit, int): void` | `renderPriceTextWithUnit(TextRenderQueue, boolean, boolean, int, boolean, BaseUnit, int): void` | a(TextRenderQueue,boolean,boolean,int,boolean,BaseUnit,int)→renderPriceTextWithUnit（带单位上下文的显示入口） a(TextRenderQueue,boolean,boolean… | 改名批次 29：解析/标志位/显示/缺口/序列化族（15 个方法；两个序列化回调保留名不改） |
| `a(UnitPrice, UnitPrice): UnitPrice` | `add(UnitPrice, UnitPrice): UnitPrice` | a(UnitPrice,UnitPrice)->add | 改名批次 15：值/算术/相等族（11 个方法） |
| `a(UnitPrice, float): UnitPrice` | `scale(UnitPrice, float): UnitPrice` | a(UnitPrice,float)->scale | 改名批次 15：值/算术/相等族（11 个方法） |
| `a(boolean, boolean, int, boolean): String` | `formatPriceText(boolean, boolean, int, boolean): String` | a(boolean,boolean,int,boolean)→formatPriceText（价格转文本） a(TextRenderQueue,boolean,boolean,int,boolean,BaseUnit,int)→renderPriceTextW… | 改名批次 29：解析/标志位/显示/缺口/序列化族（15 个方法；两个序列化回调保留名不改） |
| `a(int): UnitPrice` | `ofCredits(int): UnitPrice` | a(int)->ofCredits | 改名批次 15：值/算术/相等族（11 个方法） |
| `a(int, String): int` | `parseFlagMask(int, String): int` | a(int,String)→parseFlagMask（把 "3" 或 "2-5" 解析并叠加进位掩码） a(CustomUnitConfig,String)→parseStreamingPrice（流式价格解析，禁止弹药） b(CustomUnitConfi… | 改名批次 29：解析/标志位/显示/缺口/序列化族（15 个方法；两个序列化回调保留名不改） |
| `a(int, int): boolean` | `isFlagSet(int, int): boolean` | a(int,int)->isFlagSet | 改名批次 16：支付/退款/标志位族（16 个非 @Override 方法） |
| `b(): int` | `getTotalCreditValue(): int` | b()->getTotalCreditValue（金钱+自定义资源折算） | 改名批次 15：值/算术/相等族（11 个方法） |
| `b(BaseUnit): boolean` | `canAfford(BaseUnit): boolean` | b(BaseUnit)->canAfford（能否支付一份）；b(BaseUnit,double)->canAfford（能否支付 scale 份） | 改名批次 17：价格条件抽象族（6 个方法，3 个类） |
| `b(BaseUnit, boolean): boolean` | `tryPay(BaseUnit, boolean): boolean` | b(BaseUnit,boolean)->tryPay | 改名批次 16：支付/退款/标志位族（16 个非 @Override 方法） |
| `b(BaseUnit, double): boolean` | `canAfford(BaseUnit, double): boolean` | b(BaseUnit)->canAfford（能否支付一份）；b(BaseUnit,double)->canAfford（能否支付 scale 份） | 改名批次 17：价格条件抽象族（6 个方法，3 个类） |
| `b(CustomUnitConfig, IniFile, String, String, UnitPrice): UnitPrice` | `parseStreamingPriceOrDefault(CustomUnitConfig, IniFile, String, String, UnitPrice): UnitPrice` | b(CustomUnitConfig,IniFile,String,String,UnitPrice)→parseStreamingPriceOrDefault（流式价格，缺键返回默认价格） b(int)→validateFlagId（标志位 id 必须在 0… | 改名批次 29：解析/标志位/显示/缺口/序列化族（15 个方法；两个序列化回调保留名不改） |
| `b(CustomUnitConfig, String): UnitPrice` | `parsePrice(CustomUnitConfig, String): UnitPrice` | b(CustomUnitConfig,String)→parsePrice（完整价格字符串解析） a(boolean,boolean,int,boolean)→formatPriceText（价格转文本） a(TextRenderQueue,boolean,b… | 改名批次 29：解析/标志位/显示/缺口/序列化族（15 个方法；两个序列化回调保留名不改） |
| `b(GameInputStream): UnitPrice` | `readPrice(GameInputStream): UnitPrice` | b(GameInputStream)→readPrice（读取非空价格） 保留：a(GameOutputStream)/a(GameInputStream) 为序列化回调覆盖方法，按规范不改名 | 改名批次 29：解析/标志位/显示/缺口/序列化族（15 个方法；两个序列化回调保留名不改） |
| `b(TextRenderQueue, boolean, boolean, int, boolean, BaseUnit, int): void` | `renderPriceTextInternal(TextRenderQueue, boolean, boolean, int, boolean, BaseUnit, int): void` | b(TextRenderQueue,boolean,boolean,int,boolean,BaseUnit,int)→renderPriceTextInternal（价格文本拼装实现） i(BaseUnit)→computeMissingPrice（把付不起… | 改名批次 29：解析/标志位/显示/缺口/序列化族（15 个方法；两个序列化回调保留名不改） |
| `b(UnitPrice): boolean` | `isStructurallyEqual(UnitPrice): boolean` | b(UnitPrice)->isStructurallyEqual（结构相等） | 改名批次 15：值/算术/相等族（11 个方法） |
| `b(UnitPrice, UnitPrice): boolean` | `arePricesEqual(UnitPrice, UnitPrice): boolean` | b(UnitPrice,UnitPrice)->arePricesEqual（null 语义相等） | 改名批次 15：值/算术/相等族（11 个方法） |
| `b(int): void` | `validateFlagId(int): void` | b(int)→validateFlagId（标志位 id 必须在 0..31） a(int,String)→parseFlagMask（把 "3" 或 "2-5" 解析并叠加进位掩码） a(CustomUnitConfig,String)→parseStrea… | 改名批次 29：解析/标志位/显示/缺口/序列化族（15 个方法；两个序列化回调保留名不改） |
| `b(int, int): boolean` | `hasAllFlags(int, int): boolean` | b(int,int)->hasAllFlags | 改名批次 16：支付/退款/标志位族（16 个非 @Override 方法） |
| `c(): boolean` | `isFree(): boolean` | c()->isFree()（2 处）；c()->isFree（无成本） | 改名批次 15：值/算术/相等族（11 个方法） |
| `c(BaseUnit, boolean): boolean` | `canAffordWithSnapshots(BaseUnit, boolean): boolean` | c(BaseUnit,boolean)->canAffordWithSnapshots | 改名批次 16：支付/退款/标志位族（16 个非 @Override 方法） |
| `c(UnitPrice): boolean` | `hasOverlappingCosts(UnitPrice): boolean` | c(UnitPrice)->hasOverlappingCosts | 改名批次 15：值/算术/相等族（11 个方法） |
| `c(int): int` | `computeFlagsAfterPayment(int): int` | c(int)->computeFlagsAfterPayment（支付后旗帜） | 改名批次 16：支付/退款/标志位族（16 个非 @Override 方法） |
| `c(int, int): boolean` | `hasAnyFlag(int, int): boolean` | c(int,int)->hasAnyFlag | 改名批次 16：支付/退款/标志位族（16 个非 @Override 方法） |
| `d(): boolean` | `hasAnyConfig(): boolean` | d()->hasAnyConfig（有配置） | 改名批次 15：值/算术/相等族（11 个方法） |
| `d(BaseUnit): void` | `clampResources(BaseUnit): void` | d(BaseUnit)->clampResources（资源夹到合法区间） | 改名批次 16：支付/退款/标志位族（16 个非 @Override 方法） |
| `d(BaseUnit, boolean): void` | `deductWithSnapshots(BaseUnit, boolean): void` | d(BaseUnit,boolean)->deductWithSnapshots | 改名批次 16：支付/退款/标志位族（16 个非 @Override 方法） |
| `e(): boolean` | `needsResourceDeduction(): boolean` | e()->needsResourceDeduction（需实际扣资源） | 改名批次 15：值/算术/相等族（11 个方法） |
| `e(BaseUnit): void` | `applyFlagChanges(BaseUnit): void` | e(BaseUnit)->applyFlagChanges（setFlag/unsetFlag 作用到 unitFlags） | 改名批次 16：支付/退款/标志位族（16 个非 @Override 方法） |
| `e(BaseUnit, boolean): void` | `refundWithSnapshots(BaseUnit, boolean): void` | e(BaseUnit,boolean)->refundWithSnapshots | 改名批次 16：支付/退款/标志位族（16 个非 @Override 方法） |
| `f(BaseUnit): boolean` | `areFlagConditionsMet(BaseUnit): boolean` | f(BaseUnit)->areFlagConditionsMet | 改名批次 16：支付/退款/标志位族（16 个非 @Override 方法） |
| `g(BaseUnit): void` | `refund(BaseUnit): void` | g(BaseUnit)->refund | 改名批次 16：支付/退款/标志位族（16 个非 @Override 方法） |
| `h(BaseUnit): void` | `refundUnconditional(BaseUnit): void` | h(BaseUnit)->refundUnconditional | 改名批次 16：支付/退款/标志位族（16 个非 @Override 方法） |
| `i(BaseUnit): UnitPrice` | `computeMissingPrice(BaseUnit): UnitPrice` | i(BaseUnit)→computeMissingPrice（把付不起的差额做成新价格） a(BaseUnit,int,boolean)→formatMissingResources（缺料文本） a(GameOutputStream,UnitPrice)→w… | 改名批次 29：解析/标志位/显示/缺口/序列化族（15 个方法；两个序列化回调保留名不改） |

## `com.corrodinggames.rts.game.units.land`

### Artillery

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### BuilderUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `f(int): float` | `getTurretWarmupCooldownRate(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### ExperimentalHoverTank

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `G(int): PointF` | `getTurretMuzzlePosition(int): PointF` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `T(): Texture` | `getSpecialTurretTexture(): Texture` | T()->getSpecialTurretTexture | OrderableUnit 的炮塔访问器与纹理刷新 |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### ExperimentalTank

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `G(int): PointF` | `getTurretMuzzlePosition(int): PointF` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `H(int): float` | `getTurretRecoilDistance(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `I(int): float` | `getTurretRecoilInTime(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `J(int): float` | `getTurretRecoilOutTime(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### HeavyHoverTank

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### HeavyTankUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `H(int): float` | `getTurretRecoilDistance(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `I(int): float` | `getTurretRecoilInTime(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `J(int): float` | `getTurretRecoilOutTime(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### HoverLandUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### HoverTankUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### HovercraftUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(BaseUnit, boolean): boolean` | `canLoadUnit(BaseUnit, boolean): boolean` | — | d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(BaseUnit): void` | `unloadUnit(BaseUnit): void` | — | d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `e(BaseUnit, boolean): boolean` | `loadUnit(BaseUnit, boolean): boolean` | — | d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### LandUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### LaserTankUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### MammothTank

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### MegaTankUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### TankDestroyer

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### TankUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

## `com.corrodinggames.rts.game.units.sea`

### AttackSubmarine

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `Q(): boolean` | `isSubmerged(): boolean` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `ah(): boolean` | `canAttackTargetsNotTouchingWater(): boolean` | ah() → canAttackTargetsNotTouchingWater（联动 OrderableUnit/CustomUnit/AttackSubmarine） 同步 UnitTypeEnum 的 loadTextures 调用点 | 38：AmphibiousJet 7 个短方法改名 |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### BattleShip

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `C(int): float` | `getTurretRestAngle(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `G(int): PointF` | `getTurretMuzzlePosition(int): PointF` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `H(int): float` | `getTurretRecoilDistance(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `I(int): float` | `getTurretRecoilInTime(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `J(int): float` | `getTurretRecoilOutTime(int): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### BuilderShip

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `G(int): PointF` | `getTurretMuzzlePosition(int): PointF` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `f(int): float` | `getTurretWarmupCooldownRate(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |
| `v(BaseUnit): int` | `getReclaimRange(BaseUnit): int` | — | v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | — | w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `y(): int` | `getBuildRange(): int` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |

### GunBoat

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### MissileShip

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | — | B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(int): PointF` | `getTurretAimPoint(int): PointF` | E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） - OrderableUnit.a(int) → applyUpgradeLevel（升级钩子与 UnitTypeEnum/Comman… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `a(BaseUnit, int): void` | `fireProjectile(BaseUnit, int): void` | a(BaseUnit,int) → fireProjectile（含全部子类实现与 TurretFactory 转发） - OrderableUnit.d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - O… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `b(int): float` | `getAttackDelay(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | — | c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | d()->getBaseTexture（按队伍色返回基础纹理） | OrderableUnit 的纹理与射程访问器 |
| `d(int): Texture` | `getTurretTexture(int): Texture` | d(int) → getTurretTexture（所有炮塔类与 GameViewUtils 调用） - OrderableUnit.E(int) → getTurretAimPoint（含 CustomUnit/Dropship/Gunship 等覆盖） -… | 37：炮塔族联动改名（开火/瞄准点/贴图/升级/类型名/队列完成/待机行为） |
| `e(): boolean` | `onDeath(): boolean` | — | BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | k()->getShadowTexture（阴影纹理） | OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | m()->getAttackRange（各机型返回 170/280 等交战距离，被 getEngagementRange 用作基础射程） | OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | — | OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### WaterUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `v(): Texture` | `getBodyTexture(): Texture` | v()->getBodyTexture（渲染路径 f(float) 取它作机体纹理，17 处覆写返回队伍色纹理） | BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

## `com.corrodinggames.rts.gameFramework`

### ProfilerTimer

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `start(): void` | a()->start | ProfilerTimer 的短方法 |
| `b(): void` | `stop(): void` | b()->stop | ProfilerTimer 的短方法 |
| `c(): String` | `formatStats(): String` | c()->formatStats | ProfilerTimer 的短方法 |
| `d(): void` | `stopAndLog(): void` | d()->stopAndLog | ProfilerTimer 的短方法 |
| `e(): void` | `logStats(): void` | e()->logStats | ProfilerTimer 的短方法 |
| `f(): void` | `reset(): void` | f()->reset | ProfilerTimer 的短方法 |

### ReplayEngine

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `togglePause(): void` | a()->togglePause（gameSpeed 0<->1 切换） | 改名批次 10：速度/校验族（TOKEN 模式首次实战） |
| `a(Command, int): void` | `recordCommand(Command, int): void` | a(Command,int)→recordCommand（记录游戏命令并周期追加校验） a(GameStateChecksum)→recordChecksum（记录状态校验） a(GameStateChecksum,boolean)→recordChecksu… | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `a(GameStateChecksum): void` | `recordChecksum(GameStateChecksum): void` | a(GameStateChecksum)→recordChecksum（记录状态校验） a(GameStateChecksum,boolean)→recordChecksum（带 trace 标志的校验写入） 生命周期：e()→stopAndReset（停止写…；a(GameStateChecksum,boolean)→recordChecksum（带 trace 标志的校验写入） 生命周期：e()→stopAndReset（停止写入线程 | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `a(GameStateChecksum, boolean): void` | `recordChecksum(GameStateChecksum, boolean): void` | a(GameStateChecksum)→recordChecksum（记录状态校验） a(GameStateChecksum,boolean)→recordChecksum（带 trace 标志的校验写入） 生命周期：e()→stopAndReset（停止写…；a(GameStateChecksum,boolean)→recordChecksum（带 trace 标志的校验写入） 生命周期：e()→stopAndReset（停止写入线程 | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `a(String): void` | `log(String): void` | a(String)→log（带 Replay 前缀的普通日志） b(String)→logColored（带 Replay 前缀的彩色日志） a(String,Exception)→logError（带异常栈的日志） 文件：a(String,boolean)→… | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `a(String, Exception): void` | `logError(String, Exception): void` | a(String,Exception)→logError（带异常栈的日志） 文件：a(String,boolean)→resolveReplayFile（按 replays/ 目录解析重放文件） 记录：a(int,String,String,int)→reco… | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `a(String, File): boolean` | `loadReplayFromFile(String, File): boolean` | a(String,File)→loadReplayFromFile（从文件加载重放头与初始存档） a(boolean)→saveReplayIfEnabled（多人对局自动保存重放） d(String)→startRecording（开始录制重放到指定路径） … | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `a(String, boolean): File` | `resolveReplayFile(String, boolean): File` | a(String,boolean)→resolveReplayFile（按 replays/ 目录解析重放文件） 记录：a(int,String,String,int)→recordChatMessage（记录聊天消息命令） a(byte[],int,int,… | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `a(boolean): void` | `saveReplayIfEnabled(boolean): void` | a(boolean)→saveReplayIfEnabled（多人对局自动保存重放） d(String)→startRecording（开始录制重放到指定路径） e(String)→deleteReplay（删除重放文件与同名 .map） 校验与读取：f()→… | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `a(byte[], int, int, int, float, float): void` | `recordResync(byte[], int, int, int, float, float): void` | a(byte[],int,int,int,float,float)→recordResync（记录 resync 数据命令） a(Command,int)→recordCommand（记录游戏命令并周期追加校验） a(GameStateChecksum)→re… | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `a(int, String, String, int): void` | `recordChatMessage(int, String, String, int): void` | a(int,String,String,int)→recordChatMessage（记录聊天消息命令） a(byte[],int,int,int,float,float)→recordResync（记录 resync 数据命令） a(Command,int)… | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `b(): void` | `cycleGameSpeed(): void` | b()->cycleGameSpeed（1->2->4->8 档位循环） | 改名批次 10：速度/校验族（TOKEN 模式首次实战） |
| `b(String): void` | `logColored(String): void` | b(String)→logColored（带 Replay 前缀的彩色日志） a(String,Exception)→logError（带异常栈的日志） 文件：a(String,boolean)→resolveReplayFile（按 replays/ 目录解… | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `c(): void` | `onCommandsExecuted(): void` | c()->onCommandsExecuted（命令执行后触发校验） | 改名批次 10：速度/校验族（TOKEN 模式首次实战） |
| `d(): void` | `writeGameStateChecksum(): void` | d()->writeGameStateChecksum （computeChecksums + 写入） | 改名批次 10：速度/校验族（TOKEN 模式首次实战） |
| `d(String): void` | `startRecording(String): void` | d(String)→startRecording（开始录制重放到指定路径） e(String)→deleteReplay（删除重放文件与同名 .map） 校验与读取：f()→computeChecksum（按单位坐标/血量计算帧校验和） h()→readNex… | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `e(): void` | `stopAndReset(): void` | e()→stopAndReset（停止写入线程 | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `e(String): void` | `deleteReplay(String): void` | e(String)→deleteReplay（删除重放文件与同名 .map） 校验与读取：f()→computeChecksum（按单位坐标/血量计算帧校验和） h()→readNextReplayBlock（读取下一个重放块） 查询：i()→isActive… | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `f(): long` | `computeChecksum(): long` | f()→computeChecksum（按单位坐标/血量计算帧校验和） h()→readNextReplayBlock（读取下一个重放块） 查询：i()→isActive（是否处于录制或回放中） j()→isReplaying（是否正在回放） k()→isRe… | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `g(): void` | `stopUnlessLoading(): void` | g()→stopUnlessLoading（加载存档期间不重置） l()→enableAiBuildingForAllTeams（重放/读档时开放 AI 建造） a(String,File)→loadReplayFromFile（从文件加载重放头与初始存档） … | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `h(): boolean` | `readNextReplayBlock(): boolean` | h()→readNextReplayBlock（读取下一个重放块） 查询：i()→isActive（是否处于录制或回放中） j()→isReplaying（是否正在回放） k()→isRecording（是否正在录制） 流程：precheck 0 error … | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `i(): boolean` | `isActive(): boolean` | i()→isActive（是否处于录制或回放中） j()→isReplaying（是否正在回放） k()→isRecording（是否正在录制） 流程：precheck 0 error → decl 21 处 → 编译多轮修复（javac 单次错误上限导致分轮… | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `j(): boolean` | `isReplaying(): boolean` | j()→isReplaying（是否正在回放） k()→isRecording（是否正在录制） 流程：precheck 0 error → decl 21 处 → 编译多轮修复（javac 单次错误上限导致分轮 fix 99+47 处） → 同步 Kotlin… | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `k(): boolean` | `isRecording(): boolean` | k()→isRecording（是否正在录制） 流程：precheck 0 error → decl 21 处 → 编译多轮修复（javac 单次错误上限导致分轮 fix 99+47 处） → 同步 Kotlin JvmModSimulationPolicy … | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |
| `l(): void` | `enableAiBuildingForAllTeams(): void` | l()→enableAiBuildingForAllTeams（重放/读档时开放 AI 建造） a(String,File)→loadReplayFromFile（从文件加载重放头与初始存档） a(boolean)→saveReplayIfEnabled（多人… | 改名批次 34：全部 21 个短方法（日志/文件/记录/重置/校验/读取/查询） |

### ReplayWriter

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `stop(): void` | a()->stop | ReplayWriter 的短方法与字段 |
| `a(ReplayCommand): void` | `enqueueCommand(ReplayCommand): void` | a(ReplayCommand)->enqueueCommand | ReplayWriter 的短方法与字段 |
| `b(): void` | `waitForCommands(): void` | b()->waitForCommands | ReplayWriter 的短方法与字段 |

### SizedObject

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `T(int): void` | `setWidthInt(int): void` | T->setWidthInt | SizedObject 的 T/U/V/W 尺寸方法 |
| `U(int): void` | `setHeightInt(int): void` | U->setHeightInt | SizedObject 的 T/U/V/W 尺寸方法 |
| `V(int): void` | `setWidthFloat(int): void` | V->setWidthFloat | SizedObject 的 T/U/V/W 尺寸方法 |
| `W(int): void` | `setHeightFloat(int): void` | W->setHeightFloat | SizedObject 的 T/U/V/W 尺寸方法 |

## `com.corrodinggames.rts.gameFramework.mission`

### MapTrigger

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): PlayerTeam` | `getTeam(): PlayerTeam` | — | MapTrigger 与相关调用方 |
| `a(BaseUnit): boolean` | `containsUnit(BaseUnit): boolean` | — | MapTrigger 与相关调用方 |
| `a(String): void` | `markPropertyRead(String): void` | — | MapTrigger 与相关调用方 |
| `a(String, Exception): MapLoadException` | `error(String, Exception): MapLoadException` | — | MapTrigger 与相关调用方 |
| `a(String, LocaleString): LocaleString` | `getLocaleString(String, LocaleString): LocaleString` | — | MapTrigger 与相关调用方 |
| `a(String, String): String` | `getPropertyOrDefault(String, String): String` | — | MapTrigger 与相关调用方 |
| `a(String, String, boolean): boolean` | `getBoolean(String, String, boolean): boolean` | — | MapTrigger 与相关调用方 |
| `a(String, boolean): boolean` | `getBoolean(String, boolean): boolean` | — | MapTrigger 与相关调用方 |
| `a(String, float): float` | `getFloat(String, float): float` | — | MapTrigger 与相关调用方 |
| `a(String, int): int` | `getInt(String, int): int` | — | MapTrigger 与相关调用方 |
| `b(): int` | `getPositionX(): int` | — | MapTrigger 与相关调用方 |
| `b(BaseUnit): boolean` | `canAffectUnit(BaseUnit): boolean` | — | MapTrigger 与相关调用方 |
| `b(String): String` | `getDescription(String): String` | — | MapTrigger 与相关调用方 |
| `b(String, int): int` | `getTimeMillis(String, int): int` | — | MapTrigger 与相关调用方 |
| `c(): int` | `getPositionY(): int` | — | MapTrigger 与相关调用方 |
| `c(String): boolean` | `hasDescription(String): boolean` | — | MapTrigger 与相关调用方 |
| `c(String, int): int` | `getColor(String, int): int` | — | MapTrigger 与相关调用方 |
| `d(): boolean` | `isTriggered(): boolean` | — | MapTrigger 与相关调用方 |
| `d(String): Integer` | `getInteger(String): Integer` | — | MapTrigger 与相关调用方 |
| `e(String): Boolean` | `getBoolean(String): Boolean` | — | MapTrigger 与相关调用方 |
| `f(String): MapLoadException` | `error(String): MapLoadException` | — | MapTrigger 与相关调用方 |
| `g(String): void` | `reportError(String): void` | — | MapTrigger 与相关调用方 |
| `h(String): void` | `debugLog(String): void` | — | MapTrigger 与相关调用方 |
| `i: boolean` | `everActivated: boolean` | — | MapTrigger 与相关调用方 |
| `v: UnitSpawner` | `unitSpawner: UnitSpawner` | — | MapTrigger 与相关调用方 |

### MissionEngine

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `O: ArrayList` | `triggers: ArrayList<MapTrigger>` | — | MissionEngine 的字段与方法名 |
| `a(): boolean` | `isSkirmishMode(): boolean` | — | MissionEngine 的字段与方法名 |
| `a(MapTrigger): void` | `logTriggerActivation(MapTrigger): void` | — | MissionEngine 的字段与方法名 |
| `a(String): void` | `warn(String): void` | — | MissionEngine 的字段与方法名 |
| `a(boolean1): void` | `loadMap(boolean1): void` | — | MissionEngine 的字段与方法名 |
| `a(float): void` | `updateNoop(float): void` | — | MissionEngine 的字段与方法名 |
| `a(int): void` | `updateTriggers(int): void` | — | MissionEngine 的字段与方法名 |
| `a: boolean` | `debugTriggersEnabled: boolean` | — | MissionEngine 的字段与方法名 |
| `b(): boolean` | `isShareFogWithAllies(): boolean` | — | MissionEngine 的字段与方法名 |
| `b(String): void` | `logTrigger(String): void` | — | MissionEngine 的字段与方法名 |
| `c(): void` | `collectObjectives(): void` | — | MissionEngine 的字段与方法名 |
| `c(String): void` | `reportScriptError(String): void` | — | MissionEngine 的字段与方法名 |
| `d(): MissionWave` | `getActiveWave(): MissionWave` | — | MissionEngine 的字段与方法名 |
| `d(String): MapTrigger` | `findTriggerByRawId(String): MapTrigger` | — | MissionEngine 的字段与方法名 |
| `e(): void` | `refreshWaveSpawnPoint(): void` | — | MissionEngine 的字段与方法名 |
| `e(String): MapTrigger` | `findTriggerByUniqueId(String): MapTrigger` | — | MissionEngine 的字段与方法名 |
| `f(): void` | `initSurvivalUnitPools(): void` | — | MissionEngine 的字段与方法名 |
| `f(String): PointF` | `findPoint(String): PointF` | — | MissionEngine 的字段与方法名 |
| `g(): boolean` | `isDebugTriggers(): boolean` | — | MissionEngine 的字段与方法名 |
| `g(String): void` | `parseSurvivalWaves(String): void` | — | MissionEngine 的字段与方法名 |
| `h(): boolean` | `captureNeutralUnits(): boolean` | — | MissionEngine 的字段与方法名 |
| `h(String): void` | `logMapScript(String): void` | — | MissionEngine 的字段与方法名 |
| `i(String): void` | `reportScriptDesync(String): void` | — | MissionEngine 的字段与方法名 |
| `y: int` | `waveBannerTitlePaint: Paint` | — | MissionEngine 的字段与方法名 |

### MissionWave

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `spawn(): void` | — | 重写任务波次、触发器类型与执行器 |
| `e: int` | `scheduledTimeSeconds: int` | — | 重写任务波次、触发器类型与执行器 |
| `waveGroups(String): boolean` | `parseWaveLine(String): boolean` | — | 重写任务波次、触发器类型与执行器 |

### TriggerGroup

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): boolean` | `hasTriggers(): boolean` | — | MapTrigger 与相关调用方 |
| `a(MapTrigger): void` | `add(MapTrigger): void` | — | MapTrigger 与相关调用方 |
| `b(): boolean` | `anyActive(): boolean` | — | MapTrigger 与相关调用方 |

### TriggerType

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): String` | `configName(): String` | — | 重写任务波次、触发器类型与执行器 |
| `a(String): TriggerType` | `fromConfigName(String): TriggerType` | — | 重写任务波次、触发器类型与执行器 |

### WaveUnitGroup

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(UnitType, int): void` | `addUnit(UnitType, int): void` | a(UnitType,int) → addUnit（解析自定义单位后合并入清单） b(UnitType,int) → mergeUnit（同类型累加数量，否则新建条目） a(float,float) → spawnAt（在中心点周围生成整组单位） 同步 Mis… | 41：WaveUnitGroup 3 个短方法改名 |
| `a(float, float): void` | `spawnAt(float, float): void` | a(float,float) → spawnAt（在中心点周围生成整组单位） 同步 MissionEngine 与 MissionWave 调用点 | 41：WaveUnitGroup 3 个短方法改名 |
| `b(UnitType, int): void` | `mergeUnit(UnitType, int): void` | b(UnitType,int) → mergeUnit（同类型累加数量，否则新建条目） a(float,float) → spawnAt（在中心点周围生成整组单位） 同步 MissionEngine 与 MissionWave 调用点 | 41：WaveUnitGroup 3 个短方法改名 |

## `com.corrodinggames.rts.gameFramework.network`

### GameModeType

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): String` | `getDisplayName(): String` | a() → getDisplayName（Skirmish Map / Custom Map / Saved Game） 同步 NetworkEngine 与 Kotlin GameSession 调用点 | 43：GameModeType 显示名称方法改名 |

### NetworkEngine

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(Command): void` | `scheduleNetworkCommand(Command): void` | a(Command)→scheduleNetworkCommand（设置 scheduledTick | 改名批次 13：帧更新与命令调度族 |
| `a(GameRoomSettings): void` | `applyRoomSettings(GameRoomSettings): void` | — | 改名批次 5：房间设置写入与玩家更新族 |
| `a(NetworkConnection, PacketData): void` | `sendPacketOnConnection(NetworkConnection, PacketData): void` | — | 改名批次 3：PacketData 发送族 |
| `a(NetworkConnection, PlayerTeam, String, String): void` | `sendChatMessage(NetworkConnection, PlayerTeam, String, String): void` | a(NetworkConnection,PlayerTeam,String,String[,NetworkConnection]) →sendChatMessage/sendChatMessageInternal | 改名批次 7：聊天与系统消息族 |
| `a(NetworkConnection, PlayerTeam, String, String, NetworkConnection): void` | `sendChatMessageInternal(NetworkConnection, PlayerTeam, String, String, NetworkConnection): void` | — | 改名批次 7：聊天与系统消息族 |
| `a(NetworkConnection, String): void` | `sendKick(NetworkConnection, String): void` | — | 改名批次 4：连接与团队管理族 |
| `a(NetworkConnection, boolean): boolean` | `sendStartGame(NetworkConnection, boolean): boolean` | a(NetworkConnection,boolean)→sendStartGame（Sending start game type 120） | 改名批次 14：连接/消息/房间杂项族（12 个） |
| `a(NetworkConnection, int): NetworkConnection` | `findRelayConnection(NetworkConnection, int): NetworkConnection` | a(NetworkConnection,int)→findRelayConnection（按 relayChannelId+relayConnection 查连接） | 改名批次 14：连接/消息/房间杂项族（12 个） |
| `a(NetworkConnection, int, int): void` | `sendLegacySlotUpdatePacket(NetworkConnection, int, int): void` | — | 改名批次 5：房间设置写入与玩家更新族 |
| `a(PlayerTeam): void` | `applyTeamAiDifficulty(PlayerTeam): void` | a(PlayerTeam)→applyTeamAiDifficulty（观战队伍 AI 难度设置） | 改名批次 13：帧更新与命令调度族 |
| `a(PlayerTeam, int): void` | `movePlayerToSlot(PlayerTeam, int): void` | — | 改名批次 5：房间设置写入与玩家更新族 |
| `a(PlayerTeam, int, Integer): void` | `requestMovePlayerToSlot(PlayerTeam, int, Integer): void` | — | 改名批次 5：房间设置写入与玩家更新族 |
| `a(Socket): boolean` | `connectSocket(Socket): boolean` | a(Socket)→connectSocket（转发 connectGameSocket(socket, null)） | 改名批次 14：连接/消息/房间杂项族（12 个） |
| `a(String, NetworkConnection): void` | `sendCommandError(String, NetworkConnection): void` | a(String,NetworkConnection)→sendCommandError（log sendCommandError + 发消息，38 处调用） | 改名批次 14：连接/消息/房间杂项族（12 个） |
| `a(String, String): void` | `showMessageToAll(String, String): void` | — | 改名批次 9：全局消息与文本处理族 |
| `a(TeamLayoutType): void` | `setTeamLayout(TeamLayoutType): void` | — | 改名批次 5：房间设置写入与玩家更新族 |
| `a(boolean): void` | `shutdownNetworkSession(boolean): void` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `a(boolean, boolean, boolean): void` | `sendResyncSave(boolean, boolean, boolean): void` | a(boolean,boolean,boolean)→sendResyncSave（构造 gameSave 包 type 35 广播） | 改名批次 14：连接/消息/房间杂项族（12 个） |
| `a(boolean, int): boolean` | `areAllPlayersReady(boolean, int): boolean` | a(boolean,int)→areAllPlayersReady（检查连接就绪，发 Still waiting on: name） | 改名批次 14：连接/消息/房间杂项族（12 个） |
| `a(float): void` | `tickNetwork(float): void` | a(float)→tickNetwork（每帧网络服务：map viewer 队列/returnToBattleroom 倒计时/ ping 检查/命令与 recv 队列处理） | 改名批次 13：帧更新与命令调度族 |
| `a(float, boolean): void` | `updateFrameBlocking(float, boolean): void` | a(float,boolean)→updateFrameBlocking（nextBlockingFrame / frameUpdateBlocked 判定） | 改名批次 13：帧更新与命令调度族 |
| `a(int): String` | `getFogModeName(int): String` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `a(int, PlayerTeam): boolean` | `isPlayerColorInUse(int, PlayerTeam): boolean` | a(int,PlayerTeam)→isPlayerColorInUse（排除自身后比较 playerColorOverride） | 改名批次 11：队伍颜色占用判定族 |
| `a(long): void` | `setNextUnitId(long): void` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `a(passwordHandler2): void` | `promptForPassword(passwordHandler2): void` | — | 改名批次 14：连接/消息/房间杂项族（12 个） |
| `b(GameRoomSettings): void` | `applyProxyRoomSettings(GameRoomSettings): void` | — | 改名批次 5：房间设置写入与玩家更新族 |
| `b(NetworkConnection): void` | `removeConnectionFromSendQueue(NetworkConnection): void` | — | 改名批次 4：连接与团队管理族 |
| `b(NetworkConnection, String): void` | `disconnectConnection(NetworkConnection, String): void` | b(NetworkConnection,String)→disconnectConnection（服务器侧本地断连， 调 NetworkConnection.handleRemoteDisconnect） | 改名批次 12：断连族 |
| `b(NetworkConnection, int, String, String): void` | `appendChatMessage(NetworkConnection, int, String, String): void` | b(NetworkConnection,int,String,String)→appendChatMessage | 改名批次 7：聊天与系统消息族 |
| `b(PlayerTeam, int): void` | `requestSetPlayerTeam(PlayerTeam, int): void` | — | 改名批次 5：房间设置写入与玩家更新族 |
| `b(String, String): void` | `finishBattleRoom(String, String): void` | b(String,String)→finishBattleRoom（BattleRoomUiBridge.finishActivity 关房间） | 改名批次 14：连接/消息/房间杂项族（12 个） |
| `b(String, boolean): Socket` | `connectToServer(String, boolean): Socket` | — | 改名批次 14：连接/消息/房间杂项族（12 个） |
| `b(TeamLayoutType): void` | `applyTeamLayout(TeamLayoutType): void` | — | 改名批次 5：房间设置写入与玩家更新族 |
| `b(float): void` | `monitorClientConnection(float): void` | b(float)→monitorClientConnection（客户端断线检测与大数据量提示） | 改名批次 13：帧更新与命令调度族 |
| `b(int): String` | `getAiDifficultyLabel(int): String` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `c(NetworkConnection): void` | `sendServerInfo(NetworkConnection): void` | — | 改名批次 4：连接与团队管理族 |
| `c(NetworkConnection, String): void` | `disconnectRelayedClients(NetworkConnection, String): void` | c(NetworkConnection,String)→disconnectRelayedClients（断开所有 relayConnection 指向指定连接的客户端，级联断连） | 改名批次 12：断连族 |
| `c(PlayerTeam): NetworkConnection` | `getConnectionByPlayer(PlayerTeam): NetworkConnection` | — | 改名批次 4：连接与团队管理族 |
| `c(PlayerTeam, int): void` | `movePlayerToSlotInternal(PlayerTeam, int): void` | — | 改名批次 5：房间设置写入与玩家更新族 |
| `c(String): void` | `broadcastToAll(String): void` | c(String)→broadcastToAll | 改名批次 8：日志与队列族 |
| `c(String, String): String` | `formatChatMessage(String, String): String` | — | 改名批次 14：连接/消息/房间杂项族（12 个） |
| `c(int): String` | `getAiDifficultyName(int): String` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `d(NetworkConnection): void` | `sendIncorrectPassword(NetworkConnection): void` | — | 改名批次 4：连接与团队管理族 |
| `d(PacketData): void` | `sendPacketToAll(PacketData): void` | — | 改名批次 3：PacketData 发送族 |
| `d(PlayerTeam): NetworkConnection` | `getActiveConnectionByPlayer(PlayerTeam): NetworkConnection` | — | 改名批次 4：连接与团队管理族 |
| `d(String): void` | `logNetwork(String): void` | d(String)→logNetwork | 改名批次 8：日志与队列族 |
| `d(String, String): void` | `requestChatNotification(String, String): void` | d(String,String) →requestChatNotification | 改名批次 7：聊天与系统消息族 |
| `d(boolean): ArrayList` | `getLocalNetworkAddresses(boolean): ArrayList` | d(boolean)→getLocalNetworkAddresses（枚举非回环网络地址） | 改名批次 14：连接/消息/房间杂项族（12 个） |
| `d(int): String` | `getStartingUnitsName(int): String` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `e(NetworkConnection): void` | `sendUpdatePlayer(NetworkConnection): void` | — | 改名批次 4：连接与团队管理族 |
| `e(PacketData): void` | `sendPacketToAllIncludingRelay(PacketData): void` | — | 改名批次 3：PacketData 发送族 |
| `e(PlayerTeam): void` | `kickPlayer(PlayerTeam): void` | — | 改名批次 6：踢人与胜负通知族 |
| `e(String): void` | `logNetworkDebug(String): void` | e(String)→logNetworkDebug | 改名批次 8：日志与队列族 |
| `e(int): int` | `getStartingCreditsAmount(int): int` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `f(NetworkConnection): void` | `sendConnectRequest(NetworkConnection): void` | — | 改名批次 4：连接与团队管理族 |
| `f(PacketData): void` | `sendPacketToServer(PacketData): void` | — | 改名批次 3：PacketData 发送族 |
| `f(PlayerTeam): void` | `kickPlayerInternal(PlayerTeam): void` | — | 改名批次 6：踢人与胜负通知族 |
| `f(String): void` | `reportNetworkProblem(String): void` | f(String)→reportNetworkProblem | 改名批次 8：日志与队列族 |
| `f(int): boolean` | `isTeamColorIndexInUse(int): boolean` | f(int)→isTeamColorIndexInUse（遍历敌队比较 assignedTeamColorIndex） | 改名批次 11：队伍颜色占用判定族 |
| `g(): String` | `getFogModeDisplayName(): String` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `g(NetworkConnection): void` | `sendServerInstanceInfo(NetworkConnection): void` | — | 改名批次 4：连接与团队管理族 |
| `g(PacketData): void` | `sendPacketToClientsIncludingRelay(PacketData): void` | — | 改名批次 3：PacketData 发送族 |
| `g(PlayerTeam): void` | `markTeamVictorious(PlayerTeam): void` | — | 改名批次 6：踢人与胜负通知族 |
| `g(int): String` | `buildRoomChecksum(int): String` | g(int)→buildRoomChecksum（起始金钱房间校验串） | 改名批次 9：全局消息与文本处理族 |
| `h(): String` | `getStartingUnitsDisplayName(): String` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `h(PacketData): void` | `sendPacketToClients(PacketData): void` | — | 改名批次 3：PacketData 发送族 |
| `h(PlayerTeam): void` | `announceTeamDefeated(PlayerTeam): void` | — | 改名批次 6：踢人与胜负通知族 |
| `h(int): String` | `formatHex(int): String` | h(int)→formatHex（Utility.toHexString） | 改名批次 14：连接/消息/房间杂项族（12 个） |
| `i(): ArrayList<Integer>` | `getStartingUnitOptionIds(): ArrayList<Integer>` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `i(PacketData): void` | `enqueuePacketToGameClients(PacketData): void` | — | 改名批次 3：PacketData 发送族 |
| `i(PlayerTeam): void` | `announceTeamWipedOut(PlayerTeam): void` | — | 改名批次 6：踢人与胜负通知族 |
| `i(String): String` | `sanitizeText(String): String` | — | 改名批次 9：全局消息与文本处理族 |
| `j(): String` | `getStartingCreditsDisplayName(): String` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `j(String): void` | `sendSystemMessage(String): void` | j(String)→sendSystemMessage | 改名批次 7：聊天与系统消息族 |
| `k(): int` | `getStartingCreditsAmount(): int` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `k(String): void` | `sendCommandMessage(String): void` | k(String)→sendCommandMessage | 改名批次 7：聊天与系统消息族 |
| `l(): String` | `getSelectedMapPathDisplay(): String` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `l(String): void` | `sendChatInput(String): void` | l(String)→sendChatInput | 改名批次 7：聊天与系统消息族 |
| `m(): void` | `initializePlatformDebugState(): void` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `n(): boolean` | `hasGameStarted(): boolean` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `o(): boolean` | `isGameStarting(): boolean` | o()→isGameStarting（callbacks.e() 钩子，聊天命令判定 Game is starting） | 改名批次 13：帧更新与命令调度族 |
| `o(String): void` | `addLocalChatMessage(String): void` | o(String)→addLocalChatMessage | 改名批次 7：聊天与系统消息族 |
| `p(): long` | `getCurrentTimeMillis(): long` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `p(String): String` | `sanitizeName(String): String` | p(String)→sanitizeName | 改名批次 7：聊天与系统消息族 |
| `q(): void` | `disconnectAndResetTeams(): void` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `q(String): void` | `sendToEachConnection(String): void` | q(String)→sendToEachConnection | 改名批次 8：日志与队列族 |
| `r(): void` | `disconnectKeepingTeams(): void` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `u(): void` | `awaitQueuedDisconnect(): void` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `w(): void` | `applyQuickResyncSave(): void` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `y(): long` | `allocateUnitId(): long` | — | 改名两批，GameUI 与 AIController 入严格清单 |
| `z(): long` | `peekNextUnitId(): long` | — | 改名两批，GameUI 与 AIController 入严格清单 |

## `com.corrodinggames.rts.gameFramework.path`

### PathEngine

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `drawCostMapOverlay(): void` | a()->drawCostMapOverlay（调试：陆地代价图叠加渲染） | 改名批次 23：地图/代价图生命周期与调试渲染（8 个方法） |
| `a(OrderableUnit): void` | `updateDynamicCosts(OrderableUnit): void` | a(OrderableUnit)->updateDynamicCosts（按视野内单位重算动态代价图）；a(unit) →updateDynamicCosts）修正 → 编译 20 行 Java 错误 → 逐行精确替换 → verify 通过 （8 新签名引用数与调用点一致 | 改名批次 23：地图/代价图生命周期与调试渲染（8 个方法） |
| `a(Path): void` | `waitForPath(Path): void` | a(Path)->waitForPath | 改名批次 24：路径创建/提交/调度/队列族（15 个方法，短方法清空） |
| `a(Path, boolean): void` | `submitPath(Path, boolean): void` | a(Path,boolean)->submitPath；a(Path,boolean,boolean)->submitPath | 改名批次 24：路径创建/提交/调度/队列族（15 个方法，短方法清空） |
| `a(Path, boolean, boolean): void` | `submitPath(Path, boolean, boolean): void` | a(Path,boolean)->submitPath；a(Path,boolean,boolean)->submitPath | 改名批次 24：路径创建/提交/调度/队列族（15 个方法，短方法清空） |
| `a(PathCostMap, boolean): void` | `refreshCostMapIfNeeded(PathCostMap, boolean): void` | a(PathCostMap,boolean)->refreshCostMapIfNeeded（按需刷新动态代价图） | 改名批次 23：地图/代价图生命周期与调试渲染（8 个方法） |
| `a(PathCostMap, int, int): boolean` | `isTileBlocked(PathCostMap, int, int): boolean` | a(PathCostMap,int,int)->isTileBlocked（含不可放置标记）；a(PathCostMap,int,int,boolean)->isTileBlocked（可忽略 placement-only） | 改名批次 22：查询族（8 个方法） |
| `a(PathCostMap, int, int, boolean): boolean` | `isTileBlocked(PathCostMap, int, int, boolean): boolean` | a(PathCostMap,int,int)->isTileBlocked（含不可放置标记）；a(PathCostMap,int,int,boolean)->isTileBlocked（可忽略 placement-only） | 改名批次 22：查询族（8 个方法） |
| `a(PathSolver, Path): void` | `solvePathLocked(PathSolver, Path): void` | a(PathSolver,Path)->solvePathLocked | 改名批次 24：路径创建/提交/调度/队列族（15 个方法，短方法清空） |
| `a(TileMap, boolean): void` | `setupMap(TileMap, boolean): void` | a(TileMap,boolean)->setupMap（绑定地图并重建全部代价图） | 改名批次 23：地图/代价图生命周期与调试渲染（8 个方法） |
| `a(UnitMovementType): PathCostMap` | `getCostMap(UnitMovementType): PathCostMap` | a(UnitMovementType)->getCostMap（按移动类型查找代价图） | 改名批次 22：查询族（8 个方法） |
| `a(boolean): Path` | `createPath(boolean): Path` | a(boolean)->createPath | 改名批次 24：路径创建/提交/调度/队列族（15 个方法，短方法清空） |
| `a(float): void` | `update(float): void` | a(float)->update | 改名批次 24：路径创建/提交/调度/队列族（15 个方法，短方法清空） |
| `a(int, int): boolean` | `isWaterTile(int, int): boolean` | a(int,int)->isWaterTile（对 OVER_CLIFF 不可通行且对 WATER 可通行 = 水面） | 改名批次 22：查询族（8 个方法） |
| `b(): void` | `clearDynamicCosts(): void` | b()->clearDynamicCosts（清空所有代价图动态部分） | 改名批次 23：地图/代价图生命周期与调试渲染（8 个方法） |
| `b(Path): void` | `enqueuePath(Path): void` | b(Path)->enqueuePath | 改名批次 24：路径创建/提交/调度/队列族（15 个方法，短方法清空） |
| `b(PathCostMap, int, int): int` | `getTileCost(PathCostMap, int, int): int` | b(PathCostMap,int,int)->getTileCost（地形+堵塞+附加×10 综合代价） | 改名批次 22：查询族（8 个方法） |
| `b(UnitMovementType, int, int): boolean` | `isTileOccupied(UnitMovementType, int, int): boolean` | b(UnitMovementType,int,int)->isTileOccupied（该格是否被单位占据，忽略不可站标记） | 改名批次 22：查询族（8 个方法） |
| `b(float): void` | `resetAndUpdate(float): void` | b(float)->resetAndUpdate | 改名批次 24：路径创建/提交/调度/队列族（15 个方法，短方法清空） |
| `b(int, int): boolean` | `isOverCliff(int, int): boolean` | b(int,int)->isOverCliff（对 HOVER 不可通行且对 OVER_CLIFF_WATER 可通行 = 悬崖） | 改名批次 22：查询族（8 个方法） |
| `c(): void` | `cancelPendingPaths(): void` | c()->cancelPendingPaths（放弃所有待完成路径） | 改名批次 23：地图/代价图生命周期与调试渲染（8 个方法） |
| `c(PathCostMap, int, int): int` | `getRawExtraCost(PathCostMap, int, int): int` | c(PathCostMap,int,int)->getRawExtraCost（原始附加代价） | 改名批次 22：查询族（8 个方法） |
| `c(float): void` | `drawDebugVisuals(float): void` | c(float)->drawDebugVisuals（调试可视化：超时路径/选中路径/代价图叠加） | 改名批次 23：地图/代价图生命周期与调试渲染（8 个方法） |
| `d(): void` | `solvePendingPaths(): void` | d()->solvePendingPaths（立即阻塞求解待完成路径后清空） | 改名批次 23：地图/代价图生命周期与调试渲染（8 个方法） |
| `d(float): void` | `updateUnfinishedPaths(float): void` | d(float)->updateUnfinishedPaths | 改名批次 24：路径创建/提交/调度/队列族（15 个方法，短方法清空） |
| `e(): boolean` | `hasTimedOutPaths(): boolean` | e()->hasTimedOutPaths | 改名批次 24：路径创建/提交/调度/队列族（15 个方法，短方法清空） |
| `f(): String` | `describeTimedOutPaths(): String` | f()->describeTimedOutPaths | 改名批次 24：路径创建/提交/调度/队列族（15 个方法，短方法清空） |
| `g(): Path` | `pollMostUrgentPath(): Path` | g()->pollMostUrgentPath | 改名批次 24：路径创建/提交/调度/队列族（15 个方法，短方法清空） |
| `h(): void` | `clearQueue(): void` | h()->clearQueue | 改名批次 24：路径创建/提交/调度/队列族（15 个方法，短方法清空） |
| `i(): void` | `dispatchQueuedPaths(): void` | i()->dispatchQueuedPaths | 改名批次 24：路径创建/提交/调度/队列族（15 个方法，短方法清空） |
| `j(): PathSolver` | `findIdleSolver(): PathSolver` | j()->findIdleSolver | 改名批次 24：路径创建/提交/调度/队列族（15 个方法，短方法清空） |

## `com.corrodinggames.rts.gameFramework.pathfinding`

### DirectAccessPathNodeArrayList

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): PathOpenListNode[]` | `backingArray(): PathOpenListNode[]` | — | DirectAccessPathNodeArrayList 并加入语义化重构门禁 |
| `a(int, int): IndexOutOfBoundsException` | `indexOutOfBounds(int, int): IndexOutOfBoundsException` | — | DirectAccessPathNodeArrayList 并加入语义化重构门禁 |
| `a: PathOpenListNode[]` | `EMPTY: PathOpenListNode[]` | — | DirectAccessPathNodeArrayList 并加入语义化重构门禁 |
| `b(): PathOpenListNode` | `removeLast(): PathOpenListNode` | — | DirectAccessPathNodeArrayList 并加入语义化重构门禁 |
| `b(PathOpenListNode): void` | `addFast(PathOpenListNode): void` | — | DirectAccessPathNodeArrayList 并加入语义化重构门禁 |
| `c(int): int` | `capacityFor(int): int` | — | DirectAccessPathNodeArrayList 并加入语义化重构门禁 |

### PathCostMap

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(OrderableUnit): void` | `rebuildClearance(OrderableUnit): void` | a(OrderableUnit)→rebuildClearance（全图或按单位局部重建 clearance） a(TileMap,short,short,byte[])→spreadClearance（以阻挡格为中心 7×7 扩散切比雪夫距离） b(Orde… | 改名批次 35：全部 13 个短方法（重建/clearance/连通区域/各代价层/延迟刷新） |
| `a(TileMap): int` | `computeMapChecksum(TileMap): int` | a(TileMap)→computeMapChecksum（静态地图特征校验和） d()→rebuildTerrainLayer（构建静态地形阻挡层） 占据层：c(OrderableUnit)→rebuildOccupancyLayer（构建动态单位占据层） … | 改名批次 35：全部 13 个短方法（重建/clearance/连通区域/各代价层/延迟刷新） |
| `a(TileMap, short, short): byte` | `computeTileClearance(TileMap, short, short): byte` | a(TileMap,short,short)→computeTileClearance（单格到最近阻挡格的切比雪夫距离） 连通区域：b()→rebuildIsolatedGroups（重建区域编号/大小/最大区域） a(short,short,short)→f… | 改名批次 35：全部 13 个短方法（重建/clearance/连通区域/各代价层/延迟刷新） |
| `a(TileMap, short, short, byte[]): void` | `spreadClearance(TileMap, short, short, byte[]): void` | a(TileMap,short,short,byte[])→spreadClearance（以阻挡格为中心 7×7 扩散切比雪夫距离） b(OrderableUnit)→refreshClearanceAroundUnit（局部刷新单位周边 clearance… | 改名批次 35：全部 13 个短方法（重建/clearance/连通区域/各代价层/延迟刷新） |
| `a(boolean): void` | `applyDeferredRefresh(boolean): void` | a(boolean)→applyDeferredRefresh（补做被节流跳过的重建） 流程：precheck 0 error → decl 13 处（含 5 个包私有短方法，find-batch 此前未列出）→ 编译 38 条错误 → fix 38 处一次通… | 改名批次 35：全部 13 个短方法（重建/clearance/连通区域/各代价层/延迟刷新） |
| `b(): void` | `rebuildIsolatedGroups(): void` | b()→rebuildIsolatedGroups（重建区域编号/大小/最大区域） a(short,short,short)→floodFillGroup（四邻域洪水填充连通区域） 地形层：c()→needsTerrainCost（该移动类型是否需要地形代价）… | 改名批次 35：全部 13 个短方法（重建/clearance/连通区域/各代价层/延迟刷新） |
| `c(OrderableUnit): void` | `rebuildOccupancyLayer(OrderableUnit): void` | c(OrderableUnit)→rebuildOccupancyLayer（构建动态单位占据层） 避让层：e()→rebuildAvoidanceLayer（构建单位周边避让代价层） 延迟刷新：a(boolean)→applyDeferredRefresh（… | 改名批次 35：全部 13 个短方法（重建/clearance/连通区域/各代价层/延迟刷新） |
| `e(): void` | `rebuildAvoidanceLayer(): void` | e()→rebuildAvoidanceLayer（构建单位周边避让代价层） 延迟刷新：a(boolean)→applyDeferredRefresh（补做被节流跳过的重建） 流程：precheck 0 error → decl 13 处（含 5 个包私有短方… | 改名批次 35：全部 13 个短方法（重建/clearance/连通区域/各代价层/延迟刷新） |

### PathSolver

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `wakeWorker(): void` | a()→wakeWorker（唤醒工作线程） b()→solveCurrentPath（求解当前路径并发布结果） c()→startWorkerThread（创建并启动高优先级守护线程） a(TileMap)→setupMap（换地图重建每格每方向数组） d(… | 改名批次 28：任务提交/线程/世代/代价/绑定/播种/转向/求解/回溯/流场族（17 个方法，短方法清空） |
| `a(LinkedList): LinkedList` | `reversePath(LinkedList): LinkedList` | a(LinkedList)→reversePath（反转回溯链表） f()→solveFlowField（流场求解入口） g()→buildFlowField（从终点扩散生成整张流场） 流程：precheck 0 error → decl 17 处 → 编译 … | 改名批次 28：任务提交/线程/世代/代价/绑定/播种/转向/求解/回溯/流场族（17 个方法，短方法清空） |
| `a(Path): void` | `submitPath(Path): void` | a(Path)→submitPath（提交路径给求解器并绑定代价图） a()→wakeWorker（唤醒工作线程） b()→solveCurrentPath（求解当前路径并发布结果） c()→startWorkerThread（创建并启动高优先级守护线程） a… | 改名批次 28：任务提交/线程/世代/代价/绑定/播种/转向/求解/回溯/流场族（17 个方法，短方法清空） |
| `a(TileMap): void` | `setupMap(TileMap): void` | a(TileMap)→setupMap（换地图重建每格每方向数组） d()→advanceGeneration（推进世代基准值） a(int,int)→getTileEntryCost（单格进入代价，不可通行返回 -1） a(UnitMovementType,… | 改名批次 28：任务提交/线程/世代/代价/绑定/播种/转向/求解/回溯/流场族（17 个方法，短方法清空） |
| `a(UnitMovementType, Path): void` | `linkToPath(UnitMovementType, Path): void` | a(UnitMovementType,Path)→linkToPath（绑定路径与三份代价数组） a(UnitMovementType,short,short,Float)→seedStartPoint（埋入起点） a(short,short,short)→s… | 改名批次 28：任务提交/线程/世代/代价/绑定/播种/转向/求解/回溯/流场族（17 个方法，短方法清空） |
| `a(UnitMovementType, short, short, Float): void` | `seedStartPoint(UnitMovementType, short, short, Float): void` | a(UnitMovementType,short,short,Float)→seedStartPoint（埋入起点） a(short,short,short)→seedEndPoint（埋入终点反向侧种子） b(int,int)→computeTurnCost… | 改名批次 28：任务提交/线程/世代/代价/绑定/播种/转向/求解/回溯/流场族（17 个方法，短方法清空） |
| `a(byte, short, short): LinkedList` | `traceBackPath(byte, short, short): LinkedList` | a(byte,short,short)→traceBackPath（沿进入方向回溯点链表） a(LinkedList)→reversePath（反转回溯链表） f()→solveFlowField（流场求解入口） g()→buildFlowField（从终点扩… | 改名批次 28：任务提交/线程/世代/代价/绑定/播种/转向/求解/回溯/流场族（17 个方法，短方法清空） |
| `a(int, int): int` | `getTileEntryCost(int, int): int` | a(int,int)→getTileEntryCost（单格进入代价，不可通行返回 -1） a(UnitMovementType,Path)→linkToPath（绑定路径与三份代价数组） a(UnitMovementType,short,short,Floa… | 改名批次 28：任务提交/线程/世代/代价/绑定/播种/转向/求解/回溯/流场族（17 个方法，短方法清空） |
| `a(short, short, short): void` | `seedEndPoint(short, short, short): void` | a(short,short,short)→seedEndPoint（埋入终点反向侧种子） b(int,int)→computeTurnCost（普通档转向代价） c(int,int)→computeTurnCostWithFacing（起始朝向已知档转向代价）… | 改名批次 28：任务提交/线程/世代/代价/绑定/播种/转向/求解/回溯/流场族（17 个方法，短方法清空） |
| `b(): void` | `solveCurrentPath(): void` | b()→solveCurrentPath（求解当前路径并发布结果） c()→startWorkerThread（创建并启动高优先级守护线程） a(TileMap)→setupMap（换地图重建每格每方向数组） d()→advanceGeneration（推进世… | 改名批次 28：任务提交/线程/世代/代价/绑定/播种/转向/求解/回溯/流场族（17 个方法，短方法清空） |
| `b(int, int): int` | `computeTurnCost(int, int): int` | b(int,int)→computeTurnCost（普通档转向代价） c(int,int)→computeTurnCostWithFacing（起始朝向已知档转向代价） e()→findPath（双向栅格 A* 求解） a(byte,short,short)… | 改名批次 28：任务提交/线程/世代/代价/绑定/播种/转向/求解/回溯/流场族（17 个方法，短方法清空） |
| `c(): void` | `startWorkerThread(): void` | c()→startWorkerThread（创建并启动高优先级守护线程） a(TileMap)→setupMap（换地图重建每格每方向数组） d()→advanceGeneration（推进世代基准值） a(int,int)→getTileEntryCost（… | 改名批次 28：任务提交/线程/世代/代价/绑定/播种/转向/求解/回溯/流场族（17 个方法，短方法清空） |
| `c(int, int): int` | `computeTurnCostWithFacing(int, int): int` | c(int,int)→computeTurnCostWithFacing（起始朝向已知档转向代价） e()→findPath（双向栅格 A* 求解） a(byte,short,short)→traceBackPath（沿进入方向回溯点链表） a(LinkedL… | 改名批次 28：任务提交/线程/世代/代价/绑定/播种/转向/求解/回溯/流场族（17 个方法，短方法清空） |
| `d(): void` | `advanceGeneration(): void` | d()→advanceGeneration（推进世代基准值） a(int,int)→getTileEntryCost（单格进入代价，不可通行返回 -1） a(UnitMovementType,Path)→linkToPath（绑定路径与三份代价数组） a(Un… | 改名批次 28：任务提交/线程/世代/代价/绑定/播种/转向/求解/回溯/流场族（17 个方法，短方法清空） |
| `e(): LinkedList` | `findPath(): LinkedList` | e()→findPath（双向栅格 A* 求解） a(byte,short,short)→traceBackPath（沿进入方向回溯点链表） a(LinkedList)→reversePath（反转回溯链表） f()→solveFlowField（流场求解入口… | 改名批次 28：任务提交/线程/世代/代价/绑定/播种/转向/求解/回溯/流场族（17 个方法，短方法清空） |
| `f(): void` | `solveFlowField(): void` | f()→solveFlowField（流场求解入口） g()→buildFlowField（从终点扩散生成整张流场） 流程：precheck 0 error → decl 17 处 → 编译 36 行错误（2 文件）→ fix 34 行 + 3 处手工（see… | 改名批次 28：任务提交/线程/世代/代价/绑定/播种/转向/求解/回溯/流场族（17 个方法，短方法清空） |
| `g(): void` | `buildFlowField(): void` | g()→buildFlowField（从终点扩散生成整张流场） 流程：precheck 0 error → decl 17 处 → 编译 36 行错误（2 文件）→ fix 34 行 + 3 处手工（seedStartPoint 正则少匹配括号 | 改名批次 28：任务提交/线程/世代/代价/绑定/播种/转向/求解/回溯/流场族（17 个方法，短方法清空） |

## `com.corrodinggames.rts.gameFramework.statistics`

### PlaceholderUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | r() -> getUnitType()）单独修，其中 UnitTransferCodec 两处；r()->getUnitType（单位类型访问器，含 50 处协变覆盖 UnitTypeEnum） | BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `t(): boolean` | `isUnselectable(): boolean` | t()->isUnselectable：CustomUnit 返回 unitConfig.isUnselectable（另有挂载位标记），所有调用点都是排除可选中/可控单位 | BaseUnit 的 u/t/q/P 四个判定方法 |
| `u(): boolean` | `isHelperObject(): boolean` | u()->isHelperObject：true 的覆盖仅 PlaceholderUnit/DamageZone/DummyUnit/EditorOrBuilder/FogRevealer/UnitSpawner，均为编辑器或辅助实体 | BaseUnit 的 u/t/q/P 四个判定方法 |

## `com.corrodinggames.rts.gameFramework.steam`

### DisabledSteamEngine

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): DisabledSteamEngine` | `getInstance(): DisabledSteamEngine` | a()->getInstance | DisabledSteamEngine 的短方法 |
| `a(ModInfo): void` | `showWorkshopMod(ModInfo): void` | a(ModInfo)->showWorkshopMod | DisabledSteamEngine 的短方法 |
| `a(ModInfo, boolean, String): void` | `uploadWorkshopMod(ModInfo, boolean, String): void` | a(ModInfo,boolean,String)->uploadWorkshopMod | DisabledSteamEngine 的短方法 |
| `a(float): void` | `onFrame(float): void` | a(float)->onFrame | DisabledSteamEngine 的短方法 |
| `b(): void` | `init(): void` | b()->init | DisabledSteamEngine 的短方法 |
| `b(ModInfo): void` | `publishWorkshopMod(ModInfo): void` | b(ModInfo)->publishWorkshopMod | DisabledSteamEngine 的短方法 |
| `c(): String` | `getPersonaName(): String` | c()->getPersonaName | DisabledSteamEngine 的短方法 |
| `d(): void` | `disable(): void` | d()->disable | DisabledSteamEngine 的短方法 |
| `e(): boolean` | `isEnabled(): boolean` | e()->isEnabled | DisabledSteamEngine 的短方法 |
| `f(): boolean` | `isSteamBuild(): boolean` | f()->isSteamBuild | DisabledSteamEngine 的短方法 |
| `g(): void` | `showInviteDialog(): void` | g()->showInviteDialog | DisabledSteamEngine 的短方法 |
| `h(): void` | `alertNotEnabled(): void` | h()->alertNotEnabled | DisabledSteamEngine 的短方法 |
| `i(): void` | `createLobby(): void` | i()->createLobby | DisabledSteamEngine 的短方法 |
| `j(): void` | `leaveLobby(): void` | j()->leaveLobby | DisabledSteamEngine 的短方法 |
| `k(): void` | `refreshLobby(): void` | k()->refreshLobby | DisabledSteamEngine 的短方法 |
| `l(): void` | `loadWorkshopMods(): void` | l()->loadWorkshopMods | DisabledSteamEngine 的短方法 |
| `m(): void` | `showWorkshop(): void` | m()->showWorkshop | DisabledSteamEngine 的短方法 |

## `com.corrodinggames.rts.gameFramework.ui`

### GameInterfaceRenderer

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a6: Paint` | `a5: Paint` | — | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `a8: Paint` | `a7: Paint` | — | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |

## `com.corrodinggames.rts.gameFramework.utility`

### FastArrayList

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): Object[]` | `backingArray(): Object[]` | a() → backingArray()（取底层数组） a(int) → getUnsafe(int)（不做边界检查取元素） b() → removeLast()（移除末尾并递增 modCount） c() → removeLastFast()（快速移除末尾且… | 44：FastArrayList 旧短名迁到语义别名并删除旧方法 |
| `a(int): Object` | `getUnsafe(int): Object` | a(int) → getUnsafe(int)（不做边界检查取元素） b() → removeLast()（移除末尾并递增 modCount） c() → removeLastFast()（快速移除末尾且不递增 modCount） 同步迁移 core 90 处… | 44：FastArrayList 旧短名迁到语义别名并删除旧方法 |
| `b(): Object` | `removeLast(): T` | b() → removeLast()（移除末尾并递增 modCount） c() → removeLastFast()（快速移除末尾且不递增 modCount） 同步迁移 core 90 处与 android 15 处调用点 | 44：FastArrayList 旧短名迁到语义别名并删除旧方法 |
| `c(): Object` | `removeLastFast(): Object` | c() → removeLastFast()（快速移除末尾且不递增 modCount） 同步迁移 core 90 处与 android 15 处调用点 | 44：FastArrayList 旧短名迁到语义别名并删除旧方法 |

### GameObjectArrayList

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): GameObject[]` | `backingArray(): GameObject[]` | — | GameObjectArrayList 及其迭代器 |
| `a(int, int): IndexOutOfBoundsException` | `indexOutOfBounds(int, int): IndexOutOfBoundsException` | — | GameObjectArrayList 及其迭代器 |
| `a: GameObject[]` | `EMPTY: GameObject[]` | — | GameObjectArrayList 及其迭代器 |
| `b(): void` | `clearFast(): void` | — | GameObjectArrayList 及其迭代器 |
| `c(int): int` | `capacityFor(int): int` | — | GameObjectArrayList 及其迭代器 |
| `c: GameObject[]` | `elements: GameObject[]` | — | GameObjectArrayList 及其迭代器 |

### GameViewUtils

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): Paint` | `createAntiAliasedPaint(): Paint` | a()->createAntiAliasedPaint | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `a(BaseUnit): boolean` | `isSingleSelected(BaseUnit): boolean` | a(BaseUnit)->isSingleSelected（唯一选中且未框选） | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `a(BaseUnit, OrderableUnit): void` | `unloadUnit(BaseUnit, OrderableUnit): void` | a(BaseUnit,OrderableUnit)->unloadUnit | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `a(BaseUnit, boolean, boolean): boolean` | `canLoadUnit(BaseUnit, boolean, boolean): boolean` | a(BaseUnit,boolean,boolean)->canLoadUnit | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `a(BaseUnit, float): void` | `drawRangeCircle(BaseUnit, float): void` | a(BaseUnit,float)->drawRangeCircle；a(BaseUnit,float,boolean)->drawRangeCircle | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `a(BaseUnit, float, boolean): void` | `drawRangeCircle(BaseUnit, float, boolean): void` | a(BaseUnit,float)->drawRangeCircle；a(BaseUnit,float,boolean)->drawRangeCircle | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `a(BaseUnit, float, boolean, Paint): void` | `drawRangeCircleWithPaint(BaseUnit, float, boolean, Paint): void` | a(BaseUnit,float,boolean,Paint)->drawRangeCircleWithPaint | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `a(BaseUnit, float, boolean, boolean): void` | `drawRangeCircle(BaseUnit, float, boolean, boolean): void` | a(BaseUnit,float)->drawRangeCircle；a(BaseUnit,float,boolean)->drawRangeCircle | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `a(BaseUnit, float, float): boolean` | `canUnitMoveTo(BaseUnit, float, float): boolean` | a(BaseUnit,float,float)->canUnitMoveTo | 改名批次 25：查询/计时/路径可达族（13 个方法） |
| `a(BaseUnit, float, int, int, boolean): void` | `drawColoredRangeCircle(BaseUnit, float, int, int, boolean): void` | a(BaseUnit,float,int,int,boolean)->drawColoredRangeCircle | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `a(OrderableUnit): void` | `drawTechLevelIcons(OrderableUnit): void` | a(OrderableUnit)->drawTechLevelIcons | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `a(OrderableUnit, Texture, float, int): void` | `drawTurretEffect(OrderableUnit, Texture, float, int): void` | a(OrderableUnit,Texture,float,int)->drawTurretEffect | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `a(OrderableUnit, int): void` | `drawTurret(OrderableUnit, int): void` | a(OrderableUnit,int)->drawTurret | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `a(PlayerTeam, PointF): void` | `findCameraFocusUnit(PlayerTeam, PointF): void` | a(PlayerTeam,PointF)->findCameraFocusUnit | 改名批次 25：查询/计时/路径可达族（13 个方法） |
| `a(Texture, float, float, float, float, float, Paint, int, int, int): void` | `drawRotatedTexture(Texture, float, float, float, float, float, Paint, int, int, int): void` | a(Texture,float x6,Paint,int,int,int)->drawRotatedTexture | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `a(float): void` | `updateDebugDrawItems(float): void` | a(float)->updateDebugDrawItems | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `a(float, float): boolean` | `isInMap(float, float): boolean` | a(float,float)->isInMap | 改名批次 25：查询/计时/路径可达族（13 个方法） |
| `a(float, float, UnitMovementType): boolean` | `isPositionBlocked(float, float, UnitMovementType): boolean` | a(float,float,UnitMovementType)->isPositionBlocked | 改名批次 25：查询/计时/路径可达族（13 个方法） |
| `a(float, float, float, float, UnitMovementType): boolean` | `isPathPossible(float, float, float, float, UnitMovementType): boolean` | a(float,float,float,float,UnitMovementType)->isPathPossible | 改名批次 25：查询/计时/路径可达族（13 个方法） |
| `a(int, Paint.Style): Paint` | `getCachedPaint(int, Paint.Style): Paint` | a(int,Paint.Style)->getCachedPaint | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `a(int, int): boolean` | `hasTimerElapsed(int, int): boolean` | a(int,int)->hasTimerElapsed | 改名批次 25：查询/计时/路径可达族（13 个方法） |
| `a(int, int, int, int, Paint.Style): Paint` | `getCachedPaint(int, int, int, int, Paint.Style): Paint` | a(int,Paint.Style)->getCachedPaint | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `b(): GamePaint` | `createSimplePaint(): GamePaint` | b()->createSimplePaint | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `b(BaseUnit, float, boolean): void` | `drawSecondaryRangeCircle(BaseUnit, float, boolean): void` | b(BaseUnit,float,boolean)->drawSecondaryRangeCircle（di 画笔，最小射程/核弹范围） | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `b(BaseUnit, float, float): boolean` | `canUnitReach(BaseUnit, float, float): boolean` | b(BaseUnit,float,float)->canUnitReach | 改名批次 25：查询/计时/路径可达族（13 个方法） |
| `b(float): void` | `drawDebugItems(float): void` | b(float)->drawDebugItems | 改名批次 26：覆盖层绘制/调试队列/画笔缓存/卸载族（19 个方法，短方法清空） |
| `b(float, float): boolean` | `isOverCliff(float, float): boolean` | b(float,float)->isOverCliff | 改名批次 25：查询/计时/路径可达族（13 个方法） |
| `b(float, float, UnitMovementType): short` | `getRegionId(float, float, UnitMovementType): short` | b(float,float,UnitMovementType)->getRegionId | 改名批次 25：查询/计时/路径可达族（13 个方法） |
| `b(int, int): boolean` | `isWithinTimeWindow(int, int): boolean` | b(int,int)->isWithinTimeWindow | 改名批次 25：查询/计时/路径可达族（13 个方法） |
| `c(float, float): boolean` | `isOverWater(float, float): boolean` | c(float,float)->isOverWater | 改名批次 25：查询/计时/路径可达族（13 个方法） |
| `c(float, float, UnitMovementType): int` | `getRegionUnitCount(float, float, UnitMovementType): int` | c(float,float,UnitMovementType)->getRegionUnitCount | 改名批次 25：查询/计时/路径可达族（13 个方法） |
| `d(float, float): boolean` | `isOverLiquid(float, float): boolean` | d(float,float)->isOverLiquid | 改名批次 25：查询/计时/路径可达族（13 个方法） |

### StringUtils

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(String): int` | `countParenDepth(String): int` | a(String)->countParenDepth | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `a(String, String): int` | `indexOfTopLevel(String, String): int` | a(String,String)->indexOfTopLevel；a(String,String,int)->indexOfTopLevel | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `a(String, String, String): int` | `indexOfFirst(String, String, String): int` | a(String,String,String)->indexOfFirst | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `a(String, String, String, boolean): ArrayList<String>` | `splitByTwoSeparators(String, String, String, boolean): ArrayList<String>` | a(String,String,String,boolean)->splitByTwoSeparators | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `a(String, String, boolean): ArrayList<String>` | `splitWithBrackets(String, String, boolean): ArrayList<String>` | a(String,String,boolean)->splitWithBrackets | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `a(String, String, boolean, boolean): ArrayList<String>` | `splitWithQuotes(String, String, boolean, boolean): ArrayList<String>` | a(String,String,boolean,boolean)->splitWithQuotes | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `a(String, String, int): int` | `indexOfTopLevel(String, String, int): int` | a(String,String)->indexOfTopLevel；a(String,String,int)->indexOfTopLevel | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `a(String, char): String[]` | `splitByCharWithQuotes(String, char): String[]` | a(String,char)->splitByCharWithQuotes | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `a(String, int): int` | `findMatchingBracketEnd(String, int): int` | a(String,int)->findMatchingBracketEnd | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `a(String, int, String[]): int` | `indexOfAny(String, int, String[]): int` | a(String,int,String[])->indexOfAny | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `a(String[]): String` | `joinEscaped(String[]): String` | a(String[])->joinEscaped | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `b(String): int` | `countParenDepthNaive(String): int` | b(String)->countParenDepthNaive | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `b(String, String): String[]` | `splitFirst(String, String): String[]` | b(String,String)->splitFirst | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `b(String, String, boolean): String[]` | `splitWithBracketsToArray(String, String, boolean): String[]` | b(String,String,boolean)->splitWithBracketsToArray | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `b(String, String, int): int` | `indexOfTopLevelWithQuotes(String, String, int): int` | b(String,String,int)->indexOfTopLevelWithQuotes | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `b(String, char): String[]` | `splitByCharEscaped(String, char): String[]` | b(String,char)->splitByCharEscaped | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `b(String, int): boolean` | `isWordChar(String, int): boolean` | b(String,int)->isWordChar | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `c(String): String` | `normalizeSignedNumber(String): String` | c(String)->normalizeSignedNumber | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `c(String, String): String[]` | `splitFirstTopLevel(String, String): String[]` | c(String,String)->splitFirstTopLevel | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `d(String): String` | `capitalize(String): String` | d(String)->capitalize | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |
| `e(String): String[]` | `splitByComma(String): String[]` | e(String)->splitByComma | 改名批次 27：切分/括号深度/查找/规范化/拼接族（21 个方法，短方法清空） |

### TransactionalArrayList

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `commit(): void` | — | TransactionalArrayList 及其迭代器 |
| `a(Object): void` | `queueAdd(Object): void` | — | TransactionalArrayList 及其迭代器 |
| `a(int): int` | `capacityFor(int): int` | — | TransactionalArrayList 及其迭代器 |
| `a(int, int): IndexOutOfBoundsException` | `indexOutOfBounds(int, int): IndexOutOfBoundsException` | — | TransactionalArrayList 及其迭代器 |
| `b(): Object[]` | `backingArray(): Object[]` | — | TransactionalArrayList 及其迭代器 |
| `b(Object): void` | `queueRemove(Object): void` | — | TransactionalArrayList 及其迭代器 |

## `com.corrodinggames.rts.gameFramework.utility.saf`

### SafFileLoader

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(String, boolean): String` | `registerSafTree(String, boolean): String` | a(String,boolean) → registerSafTree（向平台桥注册 SAF 目录） 同步 SettingsEngine 与 FileLoaderFactory 调用点 | 42：SafFileLoader 4 个 SAF 路径方法改名 |
| `l(String): boolean` | `isSafLinkPath(String): boolean` | l(String) → isSafLinkPath（判断 .[saflink] 路径） m(String) → extractSafLink（截取 .[saflink] 之前的前缀） n(String) → relativePath（去掉前缀并规范化路径，含 … | 42：SafFileLoader 4 个 SAF 路径方法改名 |
| `m(String): String` | `extractSafLink(String): String` | m(String) → extractSafLink（截取 .[saflink] 之前的前缀） n(String) → relativePath（去掉前缀并规范化路径，含 .. 回溯） a(String,boolean) → registerSafTree（向… | 42：SafFileLoader 4 个 SAF 路径方法改名 |
| `n(String): String` | `relativePath(String): String` | n(String) → relativePath（去掉前缀并规范化路径，含 .. 回溯） a(String,boolean) → registerSafTree（向平台桥注册 SAF 目录） 同步 SettingsEngine 与 FileLoaderFact… | 42：SafFileLoader 4 个 SAF 路径方法改名 |

