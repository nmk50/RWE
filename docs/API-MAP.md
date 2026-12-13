# 语义化 API 对照表

> 由 `scripts/gen-api-map.py` 自动生成，请勿手工编辑。
> 数据源：git 提交历史中的声明改名 diff；依据来自工作日志与改名 TSV。
> 格式为「旧签名 → 新签名」。同一短名在不同类中是不同成员，按类分组。

共 1098 条映射，覆盖 18 个包。

## `com.corrodinggames.rts.game.units`

### BaseUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `O(): void` | `drawWaypoints(): void` | 日志: - 用户改名 O()→drawWaypoints、cb()→drawRangeIndicators、n()→onAddedToGame（BaseUnit 1806 空 hook + 子类 override） | 重写 BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `P(): boolean` | `usesCustomRendering(): boolean` | 日志: - P()->usesCustomRendering：唯一调用点 GameViewUtils.a 中 P() 为 true 即放弃标准绘制；FireUnit 自带 f() 绘制可佐证。 | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `Q(): boolean` | `isSubmerged(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `bG(): void` | `commitUnitList(): void` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `bI(): boolean` | `isBuildingInstance(): boolean` | 日志: **`7ec3ecc` bI/bJ**：bI()->isBuildingInstance（BaseBuilding→true、CustomUnit→unitConfig.isBuildingUnit）、bJ()->canBuildUnits… | 重写 BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `bJ(): boolean` | `canBuildUnits(): boolean` | 日志: **`7ec3ecc` bI/bJ**：bI()->isBuildingInstance（BaseBuilding→true、CustomUnit→unitConfig.isBuildingUnit）、bJ()->canBuildUnits… | 重写 BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `bM(): int` | `computeTypeHash(): int` | — | 重写 BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bO(): boolean` | `isBioUnit(): boolean` | — | 重写 BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `bP(): boolean` | `isBugUnit(): boolean` | — | 重写 BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `bQ(): float` | `getPushResistance(): float` | — | 重写 BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `bR(): void` | `recomputeCollisionGroup(): void` | — | 重写 BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `bS(): void` | `resetToLevelOne(): void` | — | 重写 BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `bU(): boolean` | `canShowHealthChange(): boolean` | — | 重写 BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bV(): float` | `getBuildProgressBar(): float` | 日志: - `9f58f95`：bV → getBuildProgressBar | 重写 BaseUnit 的 bV 建造进度条方法 |
| `bd(): float` | `getMaxEnergy(): float` | 日志: **19a45ae BaseUnit 覆盖确证族**：o->isStayNeutral、p->isCreateNeutral、bd->getMaxEnergy、dk->isImageSmoothingWhenZoomedIn、dp->isS… | 重写 BaseUnit 的中立/能量/渲染开关短方法 |
| `bt(): void` | `onRemovedFromGame(): void` | — | 重写 BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bu(): void` | `markDeadAndCleanup(): void` | — | 重写 BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bv(): void` | `runDeathFlow(): void` | — | 重写 BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bw(): int` | `computeMassHealthHash(): int` | — | 重写 BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `c(BaseUnit): float` | `getNanoRepairSpeed(BaseUnit): float` | 日志: - v(BaseUnit)→getReclaimRange（2420 reclaim 分支 interactionRange，与 getRepairRange 对偶）、w(BaseUnit)→isReclaimRangeMelee（nano… | 重写纳米修复/回收族: v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `cL(): int` | `getUpgradeCost(): int` | 日志: 3. 改名改变方法引用会使基线哈希变化（LogicBooleanGameFunctions$PriceCreditsBoolean 因调用 cL()->getUpgradeCost() 变化），需单独重算更新该条目。 | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `cb(): void` | `drawRangeIndicators(): void` | 日志: - 用户改名 O()→drawWaypoints、cb()→drawRangeIndicators、n()→onAddedToGame（BaseUnit 1806 空 hook + 子类 override） | 重写 BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `cc(): Rect` | `getFootprintBounds(): Rect` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `cd(): Rect` | `getFootprintSize(): Rect` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(BaseUnit, boolean): boolean` | `canLoadUnit(BaseUnit, boolean): boolean` | 日志: - d(BaseUnit,boolean)→canLoadUnit（装载判定，z=allowAnyTeam）、e(BaseUnit,boolean)→loadUnit（执行装载）、接口 void e(BaseUnit)→unloadUnit…；TSV: 装载判定：容量/卸载中/建造/队伍（z=allowAnyTeam 异队许可） | 重写运输装载族: d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `d(PlayerTeam): boolean` | `isVisibleToTeam(PlayerTeam): boolean` | 日志: - o(float)→setCurrentHealth（javadoc "直接设置当前生命值"+o(maxHealth) 调用）、d(PlayerTeam)→isVisibleToTeam（javadoc 战争迷雾 >=5 不可见）、f(P… | 重写状态/可见性/队伍族: o(float) 改名 setCurrentHealth, d(PlayerTeam) 改名 isVisibleToTeam, f(PlayerTeam) 改名 applyUnitTeam |
| `dk(): boolean` | `isImageSmoothingWhenZoomedIn(): boolean` | 日志: **19a45ae BaseUnit 覆盖确证族**：o->isStayNeutral、p->isCreateNeutral、bd->getMaxEnergy、dk->isImageSmoothingWhenZoomedIn、dp->isS… | 重写 BaseUnit 的中立/能量/渲染开关短方法 |
| `dl(): boolean` | `isLowHpFireDisabled(): boolean` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `dm(): boolean` | `isLowHpSmokeDisabled(): boolean` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `dn(): AttachmentSlotDefinition` | `getAttachmentData(): AttachmentSlotDefinition` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `dp(): boolean` | `isShowSelectionIndicator(): boolean` | 日志: **19a45ae BaseUnit 覆盖确证族**：o->isStayNeutral、p->isCreateNeutral、bd->getMaxEnergy、dk->isImageSmoothingWhenZoomedIn、dp->isS… | 重写 BaseUnit 的中立/能量/渲染开关短方法 |
| `dq(): UnitPrice` | `getCustomUnitPrice(): UnitPrice` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `dr(): BaseUnit` | `getParentUnit(): BaseUnit` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(BaseUnit, boolean): boolean` | `loadUnit(BaseUnit, boolean): boolean` | 日志: - d(BaseUnit,boolean)→canLoadUnit（装载判定，z=allowAnyTeam）、e(BaseUnit,boolean)→loadUnit（执行装载）、接口 void e(BaseUnit)→unloadUnit…；TSV: 执行装载（!d 则拒绝，loadTransportedUnit） | 重写运输装载族: d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `f(PlayerTeam): void` | `applyUnitTeam(PlayerTeam): void` | 日志: - o(float)→setCurrentHealth（javadoc "直接设置当前生命值"+o(maxHealth) 调用）、d(PlayerTeam)→isVisibleToTeam（javadoc 战争迷雾 >=5 不可见）、f(P… | 重写状态/可见性/队伍族: o(float) 改名 setCurrentHealth, d(PlayerTeam) 改名 isVisibleToTeam, f(PlayerTeam) 改名 applyUnitTeam |
| `i(): boolean` | `isFlying(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `n(): void` | `onAddedToGame(): void` | 日志: - 用户改名 O()→drawWaypoints、cb()→drawRangeIndicators、n()→onAddedToGame（BaseUnit 1806 空 hook + 子类 override） | 重写 BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `o(): boolean` | `isStayNeutral(): boolean` | 日志: **19a45ae BaseUnit 覆盖确证族**：o->isStayNeutral、p->isCreateNeutral、bd->getMaxEnergy、dk->isImageSmoothingWhenZoomedIn、dp->isS… | 重写 BaseUnit 的中立/能量/渲染开关短方法 |
| `o(float): void` | `setCurrentHealth(float): void` | 日志: - o(float)→setCurrentHealth（javadoc "直接设置当前生命值"+o(maxHealth) 调用）、d(PlayerTeam)→isVisibleToTeam（javadoc 战争迷雾 >=5 不可见）、f(P… | 重写状态/可见性/队伍族: o(float) 改名 setCurrentHealth, d(PlayerTeam) 改名 isVisibleToTeam, f(PlayerTeam) 改名 applyUnitTeam |
| `p(): boolean` | `isCreateNeutral(): boolean` | 日志: **19a45ae BaseUnit 覆盖确证族**：o->isStayNeutral、p->isCreateNeutral、bd->getMaxEnergy、dk->isImageSmoothingWhenZoomedIn、dp->isS… | 重写 BaseUnit 的中立/能量/渲染开关短方法 |
| `q(): boolean` | `isUnrepairable(): boolean` | 日志: - q()->isUnrepairable：CustomUnit 直接 `return unitConfig.isUnrepairableUnit`；canRepairTarget/canRepairUnit 都是 `if (baseUni… | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `r(): UnitType` | `getUnitType(): UnitType` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `t(): boolean` | `isUnselectable(): boolean` | 日志: - t()->isUnselectable：CustomUnit `return unitConfig.isUnselectable`（或挂载位标记）；调用点全是"排除可选中单位"。 | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `u(): boolean` | `isHelperObject(): boolean` | 日志: - u()->isHelperObject：true 的只有 PlaceholderUnit/DamageZone/DummyUnit/EditorOrBuilder/FogRevealer/UnitSpawner，全为编辑器/辅助实体；用… | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |
| `v(BaseUnit): int` | `getReclaimRange(BaseUnit): int` | 日志: - v(BaseUnit)→getReclaimRange（2420 reclaim 分支 interactionRange，与 getRepairRange 对偶）、w(BaseUnit)→isReclaimRangeMelee（nano… | 重写纳米修复/回收族: v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `w(BaseUnit): boolean` | `isReclaimRangeMelee(BaseUnit): boolean` | 日志: - v(BaseUnit)→getReclaimRange（2420 reclaim 分支 interactionRange，与 getRepairRange 对偶）、w(BaseUnit)→isReclaimRangeMelee（nano… | 重写纳米修复/回收族: v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `x(): float` | `getHealthRatio(): float` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `x(BaseUnit): boolean` | `isRepairRangeMelee(BaseUnit): boolean` | 日志: - v(BaseUnit)→getReclaimRange（2420 reclaim 分支 interactionRange，与 getRepairRange 对偶）、w(BaseUnit)→isReclaimRangeMelee（nano… | 重写纳米修复/回收族: v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `y(): int` | `getBuildRange(): int` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `y(BaseUnit): boolean` | `isResourceNode(BaseUnit): boolean` | 日志: - d(BaseUnit,boolean)→canLoadUnit（装载判定，z=allowAnyTeam）、e(BaseUnit,boolean)→loadUnit（执行装载）、接口 void e(BaseUnit)→unloadUnit…；TSV: 资源节点判定（getResourceRate()>0；awardsCredits/isResourceNode 调用变量名证据） | 重写运输装载族: d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |

### ChangeEditorTabAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `d(): String` | `getMultiSelectDisplayName(): String` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### ChangeTypeFilterAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### CrystalResource

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `i(): boolean` | `isFlying(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `n(): void` | `onAddedToGame(): void` | 日志: - 用户改名 O()→drawWaypoints、cb()→drawRangeIndicators、n()→onAddedToGame（BaseUnit 1806 空 hook + 子类 override） | 重写 BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `o(): boolean` | `isStayNeutral(): boolean` | 日志: **19a45ae BaseUnit 覆盖确证族**：o->isStayNeutral、p->isCreateNeutral、bd->getMaxEnergy、dk->isImageSmoothingWhenZoomedIn、dp->isS… | 重写 BaseUnit 的中立/能量/渲染开关短方法 |
| `p(): boolean` | `isCreateNeutral(): boolean` | 日志: **19a45ae BaseUnit 覆盖确证族**：o->isStayNeutral、p->isCreateNeutral、bd->getMaxEnergy、dk->isImageSmoothingWhenZoomedIn、dp->isS… | 重写 BaseUnit 的中立/能量/渲染开关短方法 |
| `q(): boolean` | `isUnrepairable(): boolean` | 日志: - q()->isUnrepairable：CustomUnit 直接 `return unitConfig.isUnrepairableUnit`；canRepairTarget/canRepairUnit 都是 `if (baseUni… | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### DamageZone

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `s(): int` | `getVisionRadiusTiles(): int` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `t(): boolean` | `isUnselectable(): boolean` | 日志: - t()->isUnselectable：CustomUnit `return unitConfig.isUnselectable`（或挂载位标记）；调用点全是"排除可选中单位"。 | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `u(): boolean` | `isHelperObject(): boolean` | 日志: - u()->isHelperObject：true 的只有 PlaceholderUnit/DamageZone/DummyUnit/EditorOrBuilder/FogRevealer/UnitSpawner，全为编辑器/辅助实体；用… | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |

### DummyNonUnitWithTeam

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `r(): UnitType` | `getUnitType(): UnitType` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### DummyUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `I(): boolean` | `isMovable(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `P(): boolean` | `usesCustomRendering(): boolean` | 日志: - P()->usesCustomRendering：唯一调用点 GameViewUtils.a 中 P() 为 true 即放弃标准绘制；FireUnit 自带 f() 绘制可佐证。 | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `Q(): boolean` | `isSubmerged(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turrets[i].warmup：蓄力上限（movement.speed 蓄到该值开火） | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `f(int): float` | `getTurretWarmupCooldownRate(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: warmupCallDownRate：未持续开火时 speed 向零衰减的速率 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `i(): boolean` | `isFlying(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `u(): boolean` | `isHelperObject(): boolean` | 日志: - u()->isHelperObject：true 的只有 PlaceholderUnit/DamageZone/DummyUnit/EditorOrBuilder/FogRevealer/UnitSpawner，全为编辑器/辅助实体；用… | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### EditorOrBuilder

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `I(): boolean` | `isMovable(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `O(): void` | `drawWaypoints(): void` | 日志: - 用户改名 O()→drawWaypoints、cb()→drawRangeIndicators、n()→onAddedToGame（BaseUnit 1806 空 hook + 子类 override） | 重写 BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `P(): boolean` | `usesCustomRendering(): boolean` | 日志: - P()->usesCustomRendering：唯一调用点 GameViewUtils.a 中 P() 为 true 即放弃标准绘制；FireUnit 自带 f() 绘制可佐证。 | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(BaseUnit): float` | `getNanoRepairSpeed(BaseUnit): float` | 日志: - v(BaseUnit)→getReclaimRange（2420 reclaim 分支 interactionRange，与 getRepairRange 对偶）、w(BaseUnit)→isReclaimRangeMelee（nano… | 重写纳米修复/回收族: v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turrets[i].warmup：蓄力上限（movement.speed 蓄到该值开火） | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `f(int): float` | `getTurretWarmupCooldownRate(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: warmupCallDownRate：未持续开火时 speed 向零衰减的速率 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `u(): boolean` | `isHelperObject(): boolean` | 日志: - u()->isHelperObject：true 的只有 PlaceholderUnit/DamageZone/DummyUnit/EditorOrBuilder/FogRevealer/UnitSpawner，全为编辑器/辅助实体；用… | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |
| `y(): int` | `getBuildRange(): int` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |

### FireUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `P(): boolean` | `usesCustomRendering(): boolean` | 日志: - P()->usesCustomRendering：唯一调用点 GameViewUtils.a 中 P() 为 true 即放弃标准绘制；FireUnit 自带 f() 绘制可佐证。 | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `Q(): boolean` | `isSubmerged(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `i(): boolean` | `isFlying(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `n(): void` | `onAddedToGame(): void` | 日志: - 用户改名 O()→drawWaypoints、cb()→drawRangeIndicators、n()→onAddedToGame（BaseUnit 1806 空 hook + 子类 override） | 重写 BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `x(): float` | `getHealthRatio(): float` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### FogRevealer

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `s(): int` | `getVisionRadiusTiles(): int` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `t(): boolean` | `isUnselectable(): boolean` | 日志: - t()->isUnselectable：CustomUnit `return unitConfig.isUnselectable`（或挂载位标记）；调用点全是"排除可选中单位"。 | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `u(): boolean` | `isHelperObject(): boolean` | 日志: - u()->isHelperObject：true 的只有 PlaceholderUnit/DamageZone/DummyUnit/EditorOrBuilder/FogRevealer/UnitSpawner，全为编辑器/辅助实体；用… | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |

### ModFilterAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### MovableUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `I(): boolean` | `isMovable(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `Q(): boolean` | `isSubmerged(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `i(): boolean` | `isFlying(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |

### OrderableUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `A(int): float` | `getTurretMinRangeSquared(int): float` | TSV: limitingMinRangeSquared：最小射程平方（MultiTurretPassiveTargetCallback fDistanceSq > A(i)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `B(int): float` | `getTurretIdleDirectionOffset(int): float` | TSV: idleDir：闲置朝向偏移（targetX = baseAngle + B(level)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `C(int): float` | `getTurretRestAngle(int): float` | TSV: restAngle：炮塔闲置朝向角（932 行 restAngle = C(level)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `G(int): PointF` | `getTurretMuzzlePosition(int): PointF` | TSV: 炮口位置（调用点 muzzlePosition/turretOrigin + 后坐偏移插值） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `H(int): float` | `getTurretRecoilDistance(int): float` | TSV: TurretConfig.p 后坐距离（5124 行 recoilDistance = H(...)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `I(): boolean` | `isMovable(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `I(int): float` | `getTurretRecoilInTime(int): float` | TSV: TurretConfig.q 后坐时间（5127 行 recoilInTime = I(...)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `J(int): float` | `getTurretRecoilOutTime(int): float` | TSV: TurretConfig.r 回落时间（5128 行 recoilOutTime = J(...)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `M(int): void` | `refreshTurretShadowJitter(int): void` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `S(): void` | `refreshTextures(): void` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `T(): Texture` | `getSpecialTurretTexture(): Texture` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `U(): void` | `logDebugInfo(): void` | 日志: **改名**：OrderableUnit.U()->logDebugInfo、W()->logUnitUpgraded；CustomUnit.U() 覆盖同步改名。调用点 18 处（TurretFactory 4、GameUI 1、另 12… | 重写 OrderableUnit 的 U/W 共享短方法族 |
| `W(): void` | `logUnitUpgraded(): void` | 日志: **改名**：OrderableUnit.U()->logDebugInfo、W()->logUnitUpgraded；CustomUnit.U() 覆盖同步改名。调用点 18 处（TurretFactory 4、GameUI 1、另 12… | 重写 OrderableUnit 的 U/W 共享短方法族 |
| `aG(): boolean` | `isPathStuck(): boolean` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |
| `aS(): boolean` | `canAcceptCommands(): boolean` | 日志: - aS()→canAcceptCommands（非建筑+挂载点允许，AI/GameUI 命令语境）、m(BaseUnit)→onUnitConstructed（建造成功阶段 8 回调，CustomUnit dieOnConstruct）、… | 重写命令/生命周期回调族: aS() 改名 canAcceptCommands, m(BaseUnit) 改名 onUnitConstructed, b(BaseUnit,int) 改名 onTurretWarmupStart |
| `b(BaseUnit, int): void` | `onTurretWarmupStart(BaseUnit, int): void` | 日志: - aS()→canAcceptCommands（非建筑+挂载点允许，AI/GameUI 命令语境）、m(BaseUnit)→onUnitConstructed（建造成功阶段 8 回调，CustomUnit dieOnConstruct）、… | 重写命令/生命周期回调族: aS() 改名 canAcceptCommands, m(BaseUnit) 改名 onUnitConstructed, b(BaseUnit,int) 改名 onTurretWarmupStart |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bb(): boolean` | `canReverse(): boolean` | — | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bd(): float` | `getMaxEnergy(): float` | 日志: **19a45ae BaseUnit 覆盖确证族**：o->isStayNeutral、p->isCreateNeutral、bd->getMaxEnergy、dk->isImageSmoothingWhenZoomedIn、dp->isS… | 重写 BaseUnit 的中立/能量/渲染开关短方法 |
| `be(): UnitBehaviorType` | `getBehaviorType(): UnitBehaviorType` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `bf(): boolean` | `isPassiveTargetingEnabled(): boolean` | — | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bg(): boolean` | `joinsGroupFormations(): boolean` | — | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bm(): boolean` | `isTurretRotateWithBody(): boolean` | — | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bn(): Vector3D` | `getMainTurretAimPoint(): Vector3D` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `bo(): void` | `spawnBloodParticles(): void` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `bp(): int` | `getBloodParticleCount(): int` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `bq(): void` | `spawnScorchMark(): void` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `br(): void` | `clearDebrisAroundFootprint(): void` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `bt(): void` | `onRemovedFromGame(): void` | — | 重写 BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bu(): void` | `markDeadAndCleanup(): void` | — | 重写 BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bv(): void` | `runDeathFlow(): void` | — | 重写 BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bw(): int` | `computeMassHealthHash(): int` | — | 重写 BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bx(): void` | `detachFromParent(): void` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(int): float` | `getTurretWarmup(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turrets[i].warmup：蓄力上限（movement.speed 蓄到该值开火） | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `f(int): float` | `getTurretWarmupCooldownRate(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: warmupCallDownRate：未持续开火时 speed 向零衰减的速率 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `h(int): float` | `getTurretOffsetX(int): float` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `i(int): float` | `getTurretOffsetY(int): float` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `j(float): void` | `setTurretBaseAngle(float): void` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `j(int): void` | `broadcastMovementLevelValue(int): void` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(BaseUnit): void` | `onUnitConstructed(BaseUnit): void` | 日志: - aS()→canAcceptCommands（非建筑+挂载点允许，AI/GameUI 命令语境）、m(BaseUnit)→onUnitConstructed（建造成功阶段 8 回调，CustomUnit dieOnConstruct）、… | 重写命令/生命周期回调族: aS() 改名 canAcceptCommands, m(BaseUnit) 改名 onUnitConstructed, b(BaseUnit,int) 改名 onTurretWarmupStart |
| `p(int): float` | `getTurretImageScale(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretImageScale：炮塔渲染缩放（GameViewUtils:200） | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `q(int): float` | `getDamage(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(int): boolean` | `canTurretShoot(int): boolean` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `s(): int` | `getVisionRadiusTiles(): int` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `s(int): boolean` | `isTurretWarmupNoReset(int): boolean` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: warmupNoReset：开火后蓄力不归零标志 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `t(int): float` | `getTurretWarmupShootDelayTransfer(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: warmupShootDelayTransfer：蓄力抵扣开火延迟 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `u(int): boolean` | `isTurretActive(int): boolean` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: turnSpeedAcceleration：转向速度插值加速度（1494 行 turnAcceleration） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `x(int): float` | `getTurretMaxAttackAngle(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: canAttackMaxAngle：可攻击最大角度 | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `y(int): float` | `getTurretTurnSpeedDeceleration(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: turnSpeedDeceleration：转向速度上限/减速度（1500 行 velocityLimit，默认= w） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### SetTerrainTypeAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(float, float): boolean` | `isPointInActionArea(float, float): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### TeamChangeAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `d(): String` | `getMultiSelectDisplayName(): String` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### Tree

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `Q(): boolean` | `isSubmerged(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `i(): boolean` | `isFlying(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `n(): void` | `onAddedToGame(): void` | 日志: - 用户改名 O()→drawWaypoints、cb()→drawRangeIndicators、n()→onAddedToGame（BaseUnit 1806 空 hook + 子类 override） | 重写 BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `q(): boolean` | `isUnrepairable(): boolean` | 日志: - q()->isUnrepairable：CustomUnit 直接 `return unitConfig.isUnrepairableUnit`；canRepairTarget/canRepairUnit 都是 `if (baseUni… | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `t(): boolean` | `isUnselectable(): boolean` | 日志: - t()->isUnselectable：CustomUnit `return unitConfig.isUnselectable`（或挂载位标记）；调用点全是"排除可选中单位"。 | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `x(): float` | `getHealthRatio(): float` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### UnitSpawner

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `I(): boolean` | `isMovable(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(BaseUnit): float` | `getNanoRepairSpeed(BaseUnit): float` | 日志: - v(BaseUnit)→getReclaimRange（2420 reclaim 分支 interactionRange，与 getRepairRange 对偶）、w(BaseUnit)→isReclaimRangeMelee（nano… | 重写纳米修复/回收族: v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turrets[i].warmup：蓄力上限（movement.speed 蓄到该值开火） | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `f(int): float` | `getTurretWarmupCooldownRate(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: warmupCallDownRate：未持续开火时 speed 向零衰减的速率 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `u(): boolean` | `isHelperObject(): boolean` | 日志: - u()->isHelperObject：true 的只有 PlaceholderUnit/DamageZone/DummyUnit/EditorOrBuilder/FogRevealer/UnitSpawner，全为编辑器/辅助实体；用… | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |
| `y(): int` | `getBuildRange(): int` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |

### UnitTypeEnum

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): UnitPrice` | `getStreamingCost(): UnitPrice` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `D(): float` | `getBuildSpeed(): float` | 日志: - `f4016b9` 创建/价格类 6 个：c()→getUnitCost（53 个枚举常量覆盖）、D()→getBuildSpeed（52 个）、h()→refreshActions、a()→createUnitInstance（cre… | 重写 UnitType 接口的创建与价格类短方法（收尾） |
| `a(): BaseUnit` | `createUnitInstance(): BaseUnit` | 日志: - `f4016b9` 创建/价格类 6 个：c()→getUnitCost（53 个枚举常量覆盖）、D()→getBuildSpeed（52 个）、h()→refreshActions、a()→createUnitInstance（cre… | 重写 UnitType 接口的创建与价格类短方法（收尾） |
| `a(BaseUnit): int` | `getExtraBuildRange(BaseUnit): int` | 日志: - `f4016b9` 创建/价格类 6 个：c()→getUnitCost（53 个枚举常量覆盖）、D()→getBuildSpeed（52 个）、h()→refreshActions、a()→createUnitInstance（cre… | 重写 UnitType 接口的创建与价格类短方法（收尾） |
| `a(int): ArrayList` | `getSpecialActions(int): ArrayList` | 日志: - `f4016b9` 创建/价格类 6 个：c()→getUnitCost（53 个枚举常量覆盖）、D()→getBuildSpeed（52 个）、h()→refreshActions、a()→createUnitInstance（cre… | 重写 UnitType 接口的创建与价格类短方法（收尾） |
| `b(int): int` | `getUnitCostAtLevel(int): int` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `c(): int` | `getUnitCost(): int` | 日志: - `f4016b9` 创建/价格类 6 个：c()→getUnitCost（53 个枚举常量覆盖）、D()→getBuildSpeed（52 个）、h()→refreshActions、a()→createUnitInstance（cre… | 重写 UnitType 接口的创建与价格类短方法（收尾） |
| `d(): SelectUnitTypeAction` | `getSelectAction(): SelectUnitTypeAction` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `d(int): UnitPrice` | `getUnitPriceAtLevel(int): UnitPrice` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `f(): String` | `getUnitDescription(): String` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `g(): int` | `getTechLevel(): int` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `h(): void` | `refreshActions(): void` | 日志: - `f4016b9` 创建/价格类 6 个：c()→getUnitCost（53 个枚举常量覆盖）、D()→getBuildSpeed（52 个）、h()→refreshActions、a()→createUnitInstance（cre… | 重写 UnitType 接口的创建与价格类短方法（收尾） |
| `k(): boolean` | `isIgnoredInUnitCap(): boolean` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `l(): boolean` | `isBuilder(): boolean` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `m(): boolean` | `isUsableAsBuilder(): boolean` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `n(): boolean` | `isUsableAsHarvester(): boolean` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `o(): UnitMovementType` | `getMovementType(): UnitMovementType` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `p(): boolean` | `isPlaceOnlyOnResPool(): boolean` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `q(): PlacementRules` | `getPlacementRules(): PlacementRules` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `u(): UnitPrice` | `getUnitPrice(): UnitPrice` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `v(): String` | `getTypeId(): String` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `w(): boolean` | `isLocked(): boolean` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `x(): AnimationSet` | `getAnimationSet(): AnimationSet` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `y(): boolean` | `hasCreditResourceCost(): boolean` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `z(): Texture` | `getBuildIcon(): Texture` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |

## `com.corrodinggames.rts.game.units.actions`

### AbstractUnitAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(OrderableUnit): void` | `onUnitClicked(OrderableUnit): void` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `a(float, float): boolean` | `isPointInActionArea(float, float): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `c(BaseUnit): void` | `onRemoved(BaseUnit): void` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### AttackModeAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `c(BaseUnit): void` | `onRemoved(BaseUnit): void` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### CustomUnitToolAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `d(): String` | `getMultiSelectDisplayName(): String` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### FilteredUnitAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### PlaceBuildingAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### PopupQueueAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### QueueUnitAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### SelectUnitTypeAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `d(): String` | `getMultiSelectDisplayName(): String` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### UnitInfoAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): OrderableUnit` | `getSelectedOrderableUnit(): OrderableUnit` | — | 新增映射文件驱动的改名工具 |
| `L(): boolean` | `canShowUnitInfo(): boolean` | — | 新增映射文件驱动的改名工具 |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### WrapperUnitAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `c(BaseUnit): void` | `onRemoved(BaseUnit): void` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

## `com.corrodinggames.rts.game.units.air`

### AirShip

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `I(): boolean` | `isMovable(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bm(): boolean` | `isTurretRotateWithBody(): boolean` | — | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `i(): boolean` | `isFlying(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: turnSpeedAcceleration：转向速度插值加速度（1494 行 turnAcceleration） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### AirUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### AmphibiousJet

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `G(int): PointF` | `getTurretMuzzlePosition(int): PointF` | TSV: 炮口位置（调用点 muzzlePosition/turretOrigin + 后坐偏移插值） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `Q(): boolean` | `isSubmerged(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turrets[i].warmup：蓄力上限（movement.speed 蓄到该值开火） | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `f(int): float` | `getTurretWarmupCooldownRate(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: warmupCallDownRate：未持续开火时 speed 向零衰减的速率 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `i(): boolean` | `isFlying(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: turnSpeedAcceleration：转向速度插值加速度（1494 行 turnAcceleration） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `y(int): float` | `getTurretTurnSpeedDeceleration(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: turnSpeedDeceleration：转向速度上限/减速度（1500 行 velocityLimit，默认= w） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### Dropship

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `I(): boolean` | `isMovable(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `d(BaseUnit, boolean): boolean` | `canLoadUnit(BaseUnit, boolean): boolean` | 日志: - d(BaseUnit,boolean)→canLoadUnit（装载判定，z=allowAnyTeam）、e(BaseUnit,boolean)→loadUnit（执行装载）、接口 void e(BaseUnit)→unloadUnit…；TSV: 装载判定：容量/卸载中/建造/队伍（z=allowAnyTeam 异队许可） | 重写运输装载族: d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(BaseUnit): void` | `unloadUnit(BaseUnit): void` | 日志: - d(BaseUnit,boolean)→canLoadUnit（装载判定，z=allowAnyTeam）、e(BaseUnit,boolean)→loadUnit（执行装载）、接口 void e(BaseUnit)→unloadUnit…；TSV: 从运输舱移除（transportedUnits.remove + transportContainer=null + unloadTransportedUnit） | 重写运输装载族: d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `e(BaseUnit, boolean): boolean` | `loadUnit(BaseUnit, boolean): boolean` | 日志: - d(BaseUnit,boolean)→canLoadUnit（装载判定，z=allowAnyTeam）、e(BaseUnit,boolean)→loadUnit（执行装载）、接口 void e(BaseUnit)→unloadUnit…；TSV: 执行装载（!d 则拒绝，loadTransportedUnit） | 重写运输装载族: d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `i(): boolean` | `isFlying(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### Gunship

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `I(): boolean` | `isMovable(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `i(): boolean` | `isFlying(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### Helicopter

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `I(): boolean` | `isMovable(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `i(): boolean` | `isFlying(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `n(): void` | `onAddedToGame(): void` | 日志: - 用户改名 O()→drawWaypoints、cb()→drawRangeIndicators、n()→onAddedToGame（BaseUnit 1806 空 hook + 子类 override） | 重写 BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

## `com.corrodinggames.rts.game.units.bug`

### Ladybug

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bO(): boolean` | `isBioUnit(): boolean` | — | 重写 BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `bP(): boolean` | `isBugUnit(): boolean` | — | 重写 BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

## `com.corrodinggames.rts.game.units.buildings`

### AirFactory

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `bJ(): boolean` | `canBuildUnits(): boolean` | 日志: **`7ec3ecc` bI/bJ**：bI()->isBuildingInstance（BaseBuilding→true、CustomUnit→unitConfig.isBuildingUnit）、bJ()->canBuildUnits… | 重写 BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### AirFactoryUpgradeT2

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### AntiNukeLauncher

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `O(): void` | `drawWaypoints(): void` | 日志: - 用户改名 O()→drawWaypoints、cb()→drawRangeIndicators、n()→onAddedToGame（BaseUnit 1806 空 hook + 子类 override） | 重写 BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `bV(): float` | `getBuildProgressBar(): float` | 日志: - `9f58f95`：bV → getBuildProgressBar | 重写 BaseUnit 的 bV 建造进度条方法 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `cb(): void` | `drawRangeIndicators(): void` | 日志: - 用户改名 O()→drawWaypoints、cb()→drawRangeIndicators、n()→onAddedToGame（BaseUnit 1806 空 hook + 子类 override） | 重写 BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### BaseBuilding

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `I(): boolean` | `isMovable(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `Q(): boolean` | `isSubmerged(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `bI(): boolean` | `isBuildingInstance(): boolean` | 日志: **`7ec3ecc` bI/bJ**：bI()->isBuildingInstance（BaseBuilding→true、CustomUnit→unitConfig.isBuildingUnit）、bJ()->canBuildUnits… | 重写 BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `cc(): Rect` | `getFootprintBounds(): Rect` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `cd(): Rect` | `getFootprintSize(): Rect` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `i(): boolean` | `isFlying(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `onDeath(): boolean` | `playLargeExplosion(): boolean` | — | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### CommandCenter

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `S(): void` | `refreshTextures(): void` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bJ(): boolean` | `canBuildUnits(): boolean` | 日志: **`7ec3ecc` bI/bJ**：bI()->isBuildingInstance（BaseBuilding→true、CustomUnit→unitConfig.isBuildingUnit）、bJ()->canBuildUnits… | 重写 BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `bp(): int` | `getBloodParticleCount(): int` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `s(): int` | `getVisionRadiusTiles(): int` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |

### ExperimentalLandFactory

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `S(): void` | `refreshTextures(): void` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `bJ(): boolean` | `canBuildUnits(): boolean` | 日志: **`7ec3ecc` bI/bJ**：bI()->isBuildingInstance（BaseBuilding→true、CustomUnit→unitConfig.isBuildingUnit）、bJ()->canBuildUnits… | 重写 BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### FactoryWithQueue

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bV(): float` | `getBuildProgressBar(): float` | 日志: - `9f58f95`：bV → getBuildProgressBar | 重写 BaseUnit 的 bV 建造进度条方法 |
| `bv(): void` | `runDeathFlow(): void` | — | 重写 BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |

### LandFactory

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `S(): void` | `refreshTextures(): void` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `bJ(): boolean` | `canBuildUnits(): boolean` | 日志: **`7ec3ecc` bI/bJ**：bI()->isBuildingInstance（BaseBuilding→true、CustomUnit→unitConfig.isBuildingUnit）、bJ()->canBuildUnits… | 重写 BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### LandFactoryUpgradeAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### LaserDefense

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `bd(): float` | `getMaxEnergy(): float` | 日志: **19a45ae BaseUnit 覆盖确证族**：o->isStayNeutral、p->isCreateNeutral、bd->getMaxEnergy、dk->isImageSmoothingWhenZoomedIn、dp->isS… | 重写 BaseUnit 的中立/能量/渲染开关短方法 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### NukeLauncher

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `bV(): float` | `getBuildProgressBar(): float` | 日志: - `9f58f95`：bV → getBuildProgressBar | 重写 BaseUnit 的 bV 建造进度条方法 |
| `bp(): int` | `getBloodParticleCount(): int` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### PowerFabricator

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `bp(): int` | `getBloodParticleCount(): int` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### RepairBay

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(BaseUnit): float` | `getNanoRepairSpeed(BaseUnit): float` | 日志: - v(BaseUnit)→getReclaimRange（2420 reclaim 分支 interactionRange，与 getRepairRange 对偶）、w(BaseUnit)→isReclaimRangeMelee（nano… | 重写纳米修复/回收族: v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `y(): int` | `getBuildRange(): int` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |

### ResourceExtractor

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `S(): void` | `refreshTextures(): void` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bp(): int` | `getBloodParticleCount(): int` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### SeaFactory

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `bJ(): boolean` | `canBuildUnits(): boolean` | 日志: **`7ec3ecc` bI/bJ**：bI()->isBuildingInstance（BaseBuilding→true、CustomUnit→unitConfig.isBuildingUnit）、bJ()->canBuildUnits… | 重写 BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### SeaFactoryT2Upgrade

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### SupplyDepot

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### WallVertical

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

## `com.corrodinggames.rts.game.units.buildings.turrets`

### AntiAirTurret

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `K(): float` | `getProgressPerTick(): float` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `e(int): float` | `getTurretWarmup(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turrets[i].warmup：蓄力上限（movement.speed 蓄到该值开火） | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `r(int): boolean` | `canTurretShoot(int): boolean` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `u(int): boolean` | `isTurretActive(int): boolean` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### TurretFactory

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `G(int): PointF` | `getTurretMuzzlePosition(int): PointF` | TSV: 炮口位置（调用点 muzzlePosition/turretOrigin + 后坐偏移插值） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `H(int): float` | `getTurretRecoilDistance(int): float` | TSV: TurretConfig.p 后坐距离（5124 行 recoilDistance = H(...)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `K(): float` | `getProgressPerTick(): float` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `M(int): void` | `refreshTurretShadowJitter(int): void` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bV(): float` | `getBuildProgressBar(): float` | 日志: - `9f58f95`：bV → getBuildProgressBar | 重写 BaseUnit 的 bV 建造进度条方法 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `cL(): int` | `getUpgradeCost(): int` | 日志: 3. 改名改变方法引用会使基线哈希变化（LogicBooleanGameFunctions$PriceCreditsBoolean 因调用 cL()->getUpgradeCost() 变化），需单独重算更新该条目。 | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: turnSpeedAcceleration：转向速度插值加速度（1494 行 turnAcceleration） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

## `com.corrodinggames.rts.game.units.custom`

### CustomUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `A(int): float` | `getTurretMinRangeSquared(int): float` | TSV: limitingMinRangeSquared：最小射程平方（MultiTurretPassiveTargetCallback fDistanceSq > A(i)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `B(int): float` | `getTurretIdleDirectionOffset(int): float` | TSV: idleDir：闲置朝向偏移（targetX = baseAngle + B(level)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `C(int): float` | `getTurretRestAngle(int): float` | TSV: restAngle：炮塔闲置朝向角（932 行 restAngle = C(level)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `G(int): PointF` | `getTurretMuzzlePosition(int): PointF` | TSV: 炮口位置（调用点 muzzlePosition/turretOrigin + 后坐偏移插值） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `H(int): float` | `getTurretRecoilDistance(int): float` | TSV: TurretConfig.p 后坐距离（5124 行 recoilDistance = H(...)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `I(): boolean` | `isMovable(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `I(int): float` | `getTurretRecoilInTime(int): float` | TSV: TurretConfig.q 后坐时间（5127 行 recoilInTime = I(...)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `J(int): float` | `getTurretRecoilOutTime(int): float` | TSV: TurretConfig.r 回落时间（5128 行 recoilOutTime = J(...)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `Q(): boolean` | `isSubmerged(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `T(): Texture` | `getSpecialTurretTexture(): Texture` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `U(): void` | `logDebugInfo(): void` | 日志: **改名**：OrderableUnit.U()->logDebugInfo、W()->logUnitUpgraded；CustomUnit.U() 覆盖同步改名。调用点 18 处（TurretFactory 4、GameUI 1、另 12… | 重写 OrderableUnit 的 U/W 共享短方法族 |
| `aS(): boolean` | `canAcceptCommands(): boolean` | 日志: - aS()→canAcceptCommands（非建筑+挂载点允许，AI/GameUI 命令语境）、m(BaseUnit)→onUnitConstructed（建造成功阶段 8 回调，CustomUnit dieOnConstruct）、… | 重写命令/生命周期回调族: aS() 改名 canAcceptCommands, m(BaseUnit) 改名 onUnitConstructed, b(BaseUnit,int) 改名 onTurretWarmupStart |
| `b(BaseUnit, int): void` | `onTurretWarmupStart(BaseUnit, int): void` | 日志: - aS()→canAcceptCommands（非建筑+挂载点允许，AI/GameUI 命令语境）、m(BaseUnit)→onUnitConstructed（建造成功阶段 8 回调，CustomUnit dieOnConstruct）、… | 重写命令/生命周期回调族: aS() 改名 canAcceptCommands, m(BaseUnit) 改名 onUnitConstructed, b(BaseUnit,int) 改名 onTurretWarmupStart |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bI(): boolean` | `isBuildingInstance(): boolean` | 日志: **`7ec3ecc` bI/bJ**：bI()->isBuildingInstance（BaseBuilding→true、CustomUnit→unitConfig.isBuildingUnit）、bJ()->canBuildUnits… | 重写 BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `bJ(): boolean` | `canBuildUnits(): boolean` | 日志: **`7ec3ecc` bI/bJ**：bI()->isBuildingInstance（BaseBuilding→true、CustomUnit→unitConfig.isBuildingUnit）、bJ()->canBuildUnits… | 重写 BaseUnit 的 bI/bJ 建筑与生产判定方法 |
| `bO(): boolean` | `isBioUnit(): boolean` | — | 重写 BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `bP(): boolean` | `isBugUnit(): boolean` | — | 重写 BaseUnit 的 bO/bP/bQ/bR/bS 方法族 |
| `bU(): boolean` | `canShowHealthChange(): boolean` | — | 重写 BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bV(): float` | `getBuildProgressBar(): float` | 日志: - `9f58f95`：bV → getBuildProgressBar | 重写 BaseUnit 的 bV 建造进度条方法 |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bd(): float` | `getMaxEnergy(): float` | 日志: **19a45ae BaseUnit 覆盖确证族**：o->isStayNeutral、p->isCreateNeutral、bd->getMaxEnergy、dk->isImageSmoothingWhenZoomedIn、dp->isS… | 重写 BaseUnit 的中立/能量/渲染开关短方法 |
| `be(): UnitBehaviorType` | `getBehaviorType(): UnitBehaviorType` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `bf(): boolean` | `isPassiveTargetingEnabled(): boolean` | — | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bg(): boolean` | `joinsGroupFormations(): boolean` | — | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bm(): boolean` | `isTurretRotateWithBody(): boolean` | — | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `bp(): int` | `getBloodParticleCount(): int` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `bq(): void` | `spawnScorchMark(): void` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `bu(): void` | `markDeadAndCleanup(): void` | — | 重写 BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `bv(): void` | `runDeathFlow(): void` | — | 重写 BaseUnit 的 bM/bU/bw/bt/bu/bv 方法族 |
| `c(BaseUnit): float` | `getNanoRepairSpeed(BaseUnit): float` | 日志: - v(BaseUnit)→getReclaimRange（2420 reclaim 分支 interactionRange，与 getRepairRange 对偶）、w(BaseUnit)→isReclaimRangeMelee（nano… | 重写纳米修复/回收族: v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `cb(): void` | `drawRangeIndicators(): void` | 日志: - 用户改名 O()→drawWaypoints、cb()→drawRangeIndicators、n()→onAddedToGame（BaseUnit 1806 空 hook + 子类 override） | 重写 BaseUnit 绘制/生命周期 hook: O()/cb()/n() 改名 drawWaypoints/drawRangeIndicators/onAddedToGame |
| `cc(): Rect` | `getFootprintBounds(): Rect` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `cd(): Rect` | `getFootprintSize(): Rect` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `cm(): ActionId` | `getHighPriorityActionId(): ActionId` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `d(BaseUnit, boolean): boolean` | `canLoadUnit(BaseUnit, boolean): boolean` | 日志: - d(BaseUnit,boolean)→canLoadUnit（装载判定，z=allowAnyTeam）、e(BaseUnit,boolean)→loadUnit（执行装载）、接口 void e(BaseUnit)→unloadUnit…；TSV: 装载判定：容量/卸载中/建造/队伍（z=allowAnyTeam 异队许可） | 重写运输装载族: d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `dk(): boolean` | `isImageSmoothingWhenZoomedIn(): boolean` | 日志: **19a45ae BaseUnit 覆盖确证族**：o->isStayNeutral、p->isCreateNeutral、bd->getMaxEnergy、dk->isImageSmoothingWhenZoomedIn、dp->isS… | 重写 BaseUnit 的中立/能量/渲染开关短方法 |
| `dl(): boolean` | `isLowHpFireDisabled(): boolean` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `dm(): boolean` | `isLowHpSmokeDisabled(): boolean` | — | 重写 BaseUnit 的 cc/cd/cL/cm/dl/dm 方法族 |
| `dp(): boolean` | `isShowSelectionIndicator(): boolean` | 日志: **19a45ae BaseUnit 覆盖确证族**：o->isStayNeutral、p->isCreateNeutral、bd->getMaxEnergy、dk->isImageSmoothingWhenZoomedIn、dp->isS… | 重写 BaseUnit 的中立/能量/渲染开关短方法 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(BaseUnit): void` | `unloadUnit(BaseUnit): void` | 日志: - d(BaseUnit,boolean)→canLoadUnit（装载判定，z=allowAnyTeam）、e(BaseUnit,boolean)→loadUnit（执行装载）、接口 void e(BaseUnit)→unloadUnit…；TSV: 从运输舱移除（transportedUnits.remove + transportContainer=null + unloadTransportedUnit） | 重写运输装载族: d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `e(BaseUnit, boolean): boolean` | `loadUnit(BaseUnit, boolean): boolean` | 日志: - d(BaseUnit,boolean)→canLoadUnit（装载判定，z=allowAnyTeam）、e(BaseUnit,boolean)→loadUnit（执行装载）、接口 void e(BaseUnit)→unloadUnit…；TSV: 执行装载（!d 则拒绝，loadTransportedUnit） | 重写运输装载族: d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `e(int): float` | `getTurretWarmup(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turrets[i].warmup：蓄力上限（movement.speed 蓄到该值开火） | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `f(PlayerTeam): void` | `applyUnitTeam(PlayerTeam): void` | 日志: - o(float)→setCurrentHealth（javadoc "直接设置当前生命值"+o(maxHealth) 调用）、d(PlayerTeam)→isVisibleToTeam（javadoc 战争迷雾 >=5 不可见）、f(P… | 重写状态/可见性/队伍族: o(float) 改名 setCurrentHealth, d(PlayerTeam) 改名 isVisibleToTeam, f(PlayerTeam) 改名 applyUnitTeam |
| `f(int): float` | `getTurretWarmupCooldownRate(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: warmupCallDownRate：未持续开火时 speed 向零衰减的速率 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `h(int): float` | `getTurretOffsetX(int): float` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `i(): boolean` | `isFlying(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `i(int): float` | `getTurretOffsetY(int): float` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(BaseUnit): void` | `onUnitConstructed(BaseUnit): void` | 日志: - aS()→canAcceptCommands（非建筑+挂载点允许，AI/GameUI 命令语境）、m(BaseUnit)→onUnitConstructed（建造成功阶段 8 回调，CustomUnit dieOnConstruct）、… | 重写命令/生命周期回调族: aS() 改名 canAcceptCommands, m(BaseUnit) 改名 onUnitConstructed, b(BaseUnit,int) 改名 onTurretWarmupStart |
| `o(): boolean` | `isStayNeutral(): boolean` | 日志: **19a45ae BaseUnit 覆盖确证族**：o->isStayNeutral、p->isCreateNeutral、bd->getMaxEnergy、dk->isImageSmoothingWhenZoomedIn、dp->isS… | 重写 BaseUnit 的中立/能量/渲染开关短方法 |
| `p(): boolean` | `isCreateNeutral(): boolean` | 日志: **19a45ae BaseUnit 覆盖确证族**：o->isStayNeutral、p->isCreateNeutral、bd->getMaxEnergy、dk->isImageSmoothingWhenZoomedIn、dp->isS… | 重写 BaseUnit 的中立/能量/渲染开关短方法 |
| `p(int): float` | `getTurretImageScale(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretImageScale：炮塔渲染缩放（GameViewUtils:200） | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `q(): boolean` | `isUnrepairable(): boolean` | 日志: - q()->isUnrepairable：CustomUnit 直接 `return unitConfig.isUnrepairableUnit`；canRepairTarget/canRepairUnit 都是 `if (baseUni… | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `q(int): float` | `getDamage(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): CustomUnitConfig` | `getUnitType(): CustomUnitConfig` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `r(int): boolean` | `canTurretShoot(int): boolean` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `s(): int` | `getVisionRadiusTiles(): int` | 日志: **8b02fde OrderableUnit 注释族**：s->getVisionRadiusTiles、bo->spawnBloodParticles、bp->getBloodParticleCount、bq->spawnScorchM… | 重写 OrderableUnit 的视野/粒子/挂载短方法 |
| `s(int): boolean` | `isTurretWarmupNoReset(int): boolean` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: warmupNoReset：开火后蓄力不归零标志 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `t(): boolean` | `isUnselectable(): boolean` | 日志: - t()->isUnselectable：CustomUnit `return unitConfig.isUnselectable`（或挂载位标记）；调用点全是"排除可选中单位"。 | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `t(int): float` | `getTurretWarmupShootDelayTransfer(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: warmupShootDelayTransfer：蓄力抵扣开火延迟 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `u(int): boolean` | `isTurretActive(int): boolean` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |
| `v(BaseUnit): int` | `getReclaimRange(BaseUnit): int` | 日志: - v(BaseUnit)→getReclaimRange（2420 reclaim 分支 interactionRange，与 getRepairRange 对偶）、w(BaseUnit)→isReclaimRangeMelee（nano… | 重写纳米修复/回收族: v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `w(BaseUnit): boolean` | `isReclaimRangeMelee(BaseUnit): boolean` | 日志: - v(BaseUnit)→getReclaimRange（2420 reclaim 分支 interactionRange，与 getRepairRange 对偶）、w(BaseUnit)→isReclaimRangeMelee（nano… | 重写纳米修复/回收族: v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: turnSpeedAcceleration：转向速度插值加速度（1494 行 turnAcceleration） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `x(): float` | `getHealthRatio(): float` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `x(BaseUnit): boolean` | `isRepairRangeMelee(BaseUnit): boolean` | 日志: - v(BaseUnit)→getReclaimRange（2420 reclaim 分支 interactionRange，与 getRepairRange 对偶）、w(BaseUnit)→isReclaimRangeMelee（nano… | 重写纳米修复/回收族: v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `x(int): float` | `getTurretMaxAttackAngle(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: canAttackMaxAngle：可攻击最大角度 | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `y(): int` | `getBuildRange(): int` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `y(int): float` | `getTurretTurnSpeedDeceleration(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: turnSpeedDeceleration：转向速度上限/减速度（1500 行 velocityLimit，默认= w） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### CustomUnitActionHandler

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): FastArrayList` | `getActions(): FastArrayList` | — | 重写 custom 包的动作处理与单位类型引用 |
| `a(CustomUnit, PointF, BaseUnit): void` | `queueActions(CustomUnit, PointF, BaseUnit): void` | — | 重写 custom 包的动作处理与单位类型引用 |
| `a(CustomUnit, PointF, BaseUnit, int, int): void` | `triggerActions(CustomUnit, PointF, BaseUnit, int, int): void` | — | 重写 custom 包的动作处理与单位类型引用 |
| `a(CustomUnitConfig): void` | `preload(CustomUnitConfig): void` | — | 重写 custom 包的动作处理与单位类型引用 |
| `b(CustomUnitConfig): void` | `linkActions(CustomUnitConfig): void` | — | 重写 custom 包的动作处理与单位类型引用 |

### CustomUnitAnimation

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnit): void` | `spawnEffect(CustomUnit): void` | — | 重写本地化文本与动画配置的短方法 |
| `a(CustomUnitConfig, String, String): void` | `parseConfig(CustomUnitConfig, String, String): void` | — | 重写本地化文本与动画配置的短方法 |

### CustomUnitAnimationController

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `stop(): void` | 日志: a()->stop | 重写单位动画状态机的短方法 |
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
| `B(): UnitPrice` | `getStreamingCost(): UnitPrice` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `D(): float` | `getBuildSpeed(): float` | 日志: - `f4016b9` 创建/价格类 6 个：c()→getUnitCost（53 个枚举常量覆盖）、D()→getBuildSpeed（52 个）、h()→refreshActions、a()→createUnitInstance（cre… | 重写 UnitType 接口的创建与价格类短方法（收尾） |
| `a(): BaseUnit` | `createUnitInstance(): BaseUnit` | 日志: - `f4016b9` 创建/价格类 6 个：c()→getUnitCost（53 个枚举常量覆盖）、D()→getBuildSpeed（52 个）、h()→refreshActions、a()→createUnitInstance（cre… | 重写 UnitType 接口的创建与价格类短方法（收尾） |
| `a(BaseUnit): int` | `getExtraBuildRange(BaseUnit): int` | 日志: - `f4016b9` 创建/价格类 6 个：c()→getUnitCost（53 个枚举常量覆盖）、D()→getBuildSpeed（52 个）、h()→refreshActions、a()→createUnitInstance（cre… | 重写 UnitType 接口的创建与价格类短方法（收尾） |
| `a(int): ArrayList<AbstractUnitAction>` | `getSpecialActions(int): ArrayList<AbstractUnitAction>` | 日志: - `f4016b9` 创建/价格类 6 个：c()→getUnitCost（53 个枚举常量覆盖）、D()→getBuildSpeed（52 个）、h()→refreshActions、a()→createUnitInstance（cre… | 重写 UnitType 接口的创建与价格类短方法（收尾） |
| `b(int): int` | `getUnitCostAtLevel(int): int` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `c(): int` | `getUnitCost(): int` | 日志: - `f4016b9` 创建/价格类 6 个：c()→getUnitCost（53 个枚举常量覆盖）、D()→getBuildSpeed（52 个）、h()→refreshActions、a()→createUnitInstance（cre… | 重写 UnitType 接口的创建与价格类短方法（收尾） |
| `d(): SelectUnitTypeAction` | `getSelectAction(): SelectUnitTypeAction` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `d(int): UnitPrice` | `getUnitPriceAtLevel(int): UnitPrice` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `f(): String` | `getUnitDescription(): String` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `g(): int` | `getTechLevel(): int` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `h(): void` | `refreshActions(): void` | 日志: - `f4016b9` 创建/价格类 6 个：c()→getUnitCost（53 个枚举常量覆盖）、D()→getBuildSpeed（52 个）、h()→refreshActions、a()→createUnitInstance（cre… | 重写 UnitType 接口的创建与价格类短方法（收尾） |
| `k(): boolean` | `isIgnoredInUnitCap(): boolean` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `l(): boolean` | `isBuilder(): boolean` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `m(): boolean` | `isUsableAsBuilder(): boolean` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `n(): boolean` | `isUsableAsHarvester(): boolean` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `o(): UnitMovementType` | `getMovementType(): UnitMovementType` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `p(): boolean` | `isPlaceOnlyOnResPool(): boolean` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `q(): PlacementRules` | `getPlacementRules(): PlacementRules` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `u(): UnitPrice` | `getUnitPrice(): UnitPrice` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `v(): String` | `getTypeId(): String` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `w(): boolean` | `isLocked(): boolean` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `x(): AnimationSet` | `getAnimationSet(): AnimationSet` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `y(): boolean` | `hasCreditResourceCost(): boolean` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |
| `z(): Texture` | `getBuildIcon(): Texture` | 日志: - `e5fbe91` 查询类 20 个：w→isLocked、d()→getSelectAction、b(int)→getUnitCostAtLevel、u()→getUnitPrice、d(int)→getUnitPriceAtLeve… | 重写 UnitType 接口的查询类短方法 |

### CustomUnitData

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `d: float` | `frameValue: float` | — | 重写关键帧、动画引用、生成列表与声音列表 |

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
| `a(): void` | `resolve(): void` | — | 重写 custom 包的动作处理与单位类型引用 |
| `b(): void` | `resolveDependencies(): void` | — | 重写 custom 包的动作处理与单位类型引用 |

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
| `a(): void` | `resolve(): void` | — | 重写 custom 包的动作处理与单位类型引用 |
| `c(): CustomUnitConfig` | `getUnitType(): CustomUnitConfig` | — | 重写 custom 包的动作处理与单位类型引用 |

### LanguagePart

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(String, String): void` | `replaceAll(String, String): void` | — | 重写 custom 包的动作处理与单位类型引用 |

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

### UnitTypeReference

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `b(): void` | `resolveDependencies(): void` | — | 重写 custom 包的动作处理与单位类型引用 |
| `c(): UnitType` | `getUnitType(): UnitType` | — | 重写 custom 包的动作处理与单位类型引用 |
| `d(): String` | `getDisplayName(): String` | — | 重写 custom 包的动作处理与单位类型引用 |

## `com.corrodinggames.rts.game.units.custom.logic`

### ConfigurableCustomAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomActionDef): UnitAction` | `fromActionDef(CustomActionDef): UnitAction` | — | 重写自定义动作的工厂与锁定检查 |
| `a(CustomUnitTrigger): UnitAction` | `fromTrigger(CustomUnitTrigger): UnitAction` | — | 重写自定义动作的工厂与锁定检查 |

### CustomAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `K(): float` | `getProgressPerTick(): float` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `a(BaseUnit, int): boolean` | `isLocked(BaseUnit, int): boolean` | — | 重写自定义动作的工厂与锁定检查 |
| `a(OrderableUnit): void` | `onUnitClicked(OrderableUnit): void` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `d(): String` | `getMultiSelectDisplayName(): String` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |

### CustomActionDef

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): String` | `getDisplayName(): String` | — | 重写 CustomActionDef 的显示名方法 |

## `com.corrodinggames.rts.game.units.custom.logic.actions`

### AnimationAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 重写 7 个逻辑动作类的解析入口 |

### AttachmentAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 重写运输、挂载、内存动作与单位搜索回调 |

### ConvertResourceAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 重写 7 个逻辑动作类的解析入口 |

### MemoryAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnit, VariableScope.MemoryNames): void` | `shrinkArrays(CustomUnit, VariableScope.MemoryNames): void` | — | 重写运输、挂载、内存动作与单位搜索回调 |
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 重写运输、挂载、内存动作与单位搜索回调 |

### MessageAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnit, String): String` | `formatMessage(CustomUnit, String): String` | — | 重写 7 个逻辑动作类的解析入口 |
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 重写 7 个逻辑动作类的解析入口 |
| `g: Pattern` | `MESSAGE_PATTERN: Pattern` | — | 重写 7 个逻辑动作类的解析入口 |

### ResourceAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 重写 7 个逻辑动作类的解析入口 |

### SendMessageAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 重写 7 个逻辑动作类的解析入口 |

### SpawnUnitAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 重写 7 个逻辑动作类的解析入口 |

### TagAction

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | `parse(CustomUnitConfig, IniFile, String, String, CustomActionDef, String, boolean): void` | — | 重写 7 个逻辑动作类的解析入口 |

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

## `com.corrodinggames.rts.game.units.land`

### Artillery

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### BuilderUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turrets[i].warmup：蓄力上限（movement.speed 蓄到该值开火） | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `f(int): float` | `getTurretWarmupCooldownRate(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: warmupCallDownRate：未持续开火时 speed 向零衰减的速率 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### ExperimentalHoverTank

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `G(int): PointF` | `getTurretMuzzlePosition(int): PointF` | TSV: 炮口位置（调用点 muzzlePosition/turretOrigin + 后坐偏移插值） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `T(): Texture` | `getSpecialTurretTexture(): Texture` | 日志: **结果**：S->refreshTextures、h(int)->getTurretOffsetX、i(int)->getTurretOffsetY、T()->getSpecialTurretTexture、u(int)->isTurre… | 重写 OrderableUnit 的炮塔访问器与纹理刷新 |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turrets[i].warmup：蓄力上限（movement.speed 蓄到该值开火） | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### ExperimentalTank

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `G(int): PointF` | `getTurretMuzzlePosition(int): PointF` | TSV: 炮口位置（调用点 muzzlePosition/turretOrigin + 后坐偏移插值） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `H(int): float` | `getTurretRecoilDistance(int): float` | TSV: TurretConfig.p 后坐距离（5124 行 recoilDistance = H(...)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `I(int): float` | `getTurretRecoilInTime(int): float` | TSV: TurretConfig.q 后坐时间（5127 行 recoilInTime = I(...)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `J(int): float` | `getTurretRecoilOutTime(int): float` | TSV: TurretConfig.r 回落时间（5128 行 recoilOutTime = J(...)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turrets[i].warmup：蓄力上限（movement.speed 蓄到该值开火） | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: turnSpeedAcceleration：转向速度插值加速度（1494 行 turnAcceleration） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### HeavyHoverTank

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### HeavyTankUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `H(int): float` | `getTurretRecoilDistance(int): float` | TSV: TurretConfig.p 后坐距离（5124 行 recoilDistance = H(...)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `I(int): float` | `getTurretRecoilInTime(int): float` | TSV: TurretConfig.q 后坐时间（5127 行 recoilInTime = I(...)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `J(int): float` | `getTurretRecoilOutTime(int): float` | TSV: TurretConfig.r 回落时间（5128 行 recoilOutTime = J(...)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: turnSpeedAcceleration：转向速度插值加速度（1494 行 turnAcceleration） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### HoverLandUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### HoverTankUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `E(): boolean` | `isFixedFiring(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: turnSpeedAcceleration：转向速度插值加速度（1494 行 turnAcceleration） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### HovercraftUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(BaseUnit): boolean` | `isAvailableWithoutQueue(BaseUnit): boolean` | — | 重写 AbstractUnitAction 与 PopupQueueAction 的短方法 |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `d(BaseUnit, boolean): boolean` | `canLoadUnit(BaseUnit, boolean): boolean` | 日志: - d(BaseUnit,boolean)→canLoadUnit（装载判定，z=allowAnyTeam）、e(BaseUnit,boolean)→loadUnit（执行装载）、接口 void e(BaseUnit)→unloadUnit…；TSV: 装载判定：容量/卸载中/建造/队伍（z=allowAnyTeam 异队许可） | 重写运输装载族: d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(BaseUnit): void` | `unloadUnit(BaseUnit): void` | 日志: - d(BaseUnit,boolean)→canLoadUnit（装载判定，z=allowAnyTeam）、e(BaseUnit,boolean)→loadUnit（执行装载）、接口 void e(BaseUnit)→unloadUnit…；TSV: 从运输舱移除（transportedUnits.remove + transportContainer=null + unloadTransportedUnit） | 重写运输装载族: d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `e(BaseUnit, boolean): boolean` | `loadUnit(BaseUnit, boolean): boolean` | 日志: - d(BaseUnit,boolean)→canLoadUnit（装载判定，z=allowAnyTeam）、e(BaseUnit,boolean)→loadUnit（执行装载）、接口 void e(BaseUnit)→unloadUnit…；TSV: 执行装载（!d 则拒绝，loadTransportedUnit） | 重写运输装载族: d/e(BaseUnit,boolean) 改名 canLoadUnit/loadUnit, 接口 e(BaseUnit) 改名 unloadUnit, y(BaseUnit) 改名 isResourceNode |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### LandUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

### LaserTankUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turrets[i].warmup：蓄力上限（movement.speed 蓄到该值开火） | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### MammothTank

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turrets[i].warmup：蓄力上限（movement.speed 蓄到该值开火） | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: turnSpeedAcceleration：转向速度插值加速度（1494 行 turnAcceleration） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### MegaTankUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### TankDestroyer

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### TankUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

## `com.corrodinggames.rts.game.units.sea`

### AttackSubmarine

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `Q(): boolean` | `isSubmerged(): boolean` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turrets[i].warmup：蓄力上限（movement.speed 蓄到该值开火） | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: turnSpeedAcceleration：转向速度插值加速度（1494 行 turnAcceleration） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### BattleShip

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `C(int): float` | `getTurretRestAngle(int): float` | TSV: restAngle：炮塔闲置朝向角（932 行 restAngle = C(level)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `G(int): PointF` | `getTurretMuzzlePosition(int): PointF` | TSV: 炮口位置（调用点 muzzlePosition/turretOrigin + 后坐偏移插值） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `H(int): float` | `getTurretRecoilDistance(int): float` | TSV: TurretConfig.p 后坐距离（5124 行 recoilDistance = H(...)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `I(int): float` | `getTurretRecoilInTime(int): float` | TSV: TurretConfig.q 后坐时间（5127 行 recoilInTime = I(...)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `J(int): float` | `getTurretRecoilOutTime(int): float` | TSV: TurretConfig.r 回落时间（5128 行 recoilOutTime = J(...)） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turrets[i].warmup：蓄力上限（movement.speed 蓄到该值开火） | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: turnSpeedAcceleration：转向速度插值加速度（1494 行 turnAcceleration） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |

### BuilderShip

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `G(int): PointF` | `getTurretMuzzlePosition(int): PointF` | TSV: 炮口位置（调用点 muzzlePosition/turretOrigin + 后坐偏移插值） | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `e(int): float` | `getTurretWarmup(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turrets[i].warmup：蓄力上限（movement.speed 蓄到该值开火） | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `f(int): float` | `getTurretWarmupCooldownRate(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: warmupCallDownRate：未持续开火时 speed 向零衰减的速率 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `g(int): float` | `getTurretBarrelY(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: barrelY：炮管 Y 偏移（渲染） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |
| `v(BaseUnit): int` | `getReclaimRange(BaseUnit): int` | 日志: - v(BaseUnit)→getReclaimRange（2420 reclaim 分支 interactionRange，与 getRepairRange 对偶）、w(BaseUnit)→isReclaimRangeMelee（nano… | 重写纳米修复/回收族: v(BaseUnit) 改名 getReclaimRange, w/x 改名 isReclaimRangeMelee/isRepairRangeMelee, c(BaseUnit) 改名 getNanoRepairSpeed |
| `w(int): float` | `getTurretTurnSpeedAcceleration(int): float` | 日志: - OrderableUnit w/x/y/g(int) 改名：w→getTurretTurnSpeedAcceleration(turnSpeedAcceleration)、x→getTurretMaxAttackAngle(canAtt…；TSV: turnSpeedAcceleration：转向速度插值加速度（1494 行 turnAcceleration） | 重写炮塔转向族: w/x/y/g(int) 改名 getTurretTurnSpeedAcceleration/getTurretMaxAttackAngle/getTurretTurnSpeedDeceleration/getTurretBarrelY |
| `y(): int` | `getBuildRange(): int` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |

### GunBoat

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### MissileShip

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `B(): float` | `getTurnAcceleration(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `D(): float` | `getMoveDecelerationSpeed(): float` | 日志: - B/D/E/I/Q() 五方法改名：B→getTurnAcceleration(turnAcceleration)、D→getMoveDecelerationSpeed(moveDecelerationSpeed)、E→isFixedF… | 重写单字母无参方法族: B/D/E/I/Q() 改名 getTurnAcceleration/getMoveDecelerationSpeed/isFixedFiring/isMovable/isSubmerged |
| `b(int): float` | `getAttackDelay(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `bc(): float` | `getReverseSpeedPercentage(): float` | — | 重写炮塔闲置朝向/后坐族: A/B/C/G/H/I/J(int) 与 bb/bc/bf/bg/bm() 共 12 方法语义改名 |
| `c(int): float` | `getTurretTurnSpeed(int): float` | 日志: - OrderableUnit c/e/f/p/s/t(int) 六方法改名（CustomUnit TurretConfig 字段证据）：c→getTurretTurnSpeed(turnSpeed)、e→getTurretWarmup(w…；TSV: turretConfig.turnSpeed：1493/1507 行 rotateTowardsAngle/速度插值用 | 重写炮塔蓄力数值族: c/e/f/p/s/t(int) 改名 getTurretTurnSpeed/getTurretWarmup/getTurretWarmupCooldownRate/getTurretImageScale/isTurretWarmupNoReset/getTurretWarmupShootDelayTransfer |
| `d(): Texture` | `getBaseTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `e(): boolean` | `onDeath(): boolean` | 日志: - i()→isFlying（空中飞行状态）、y()→getBuildRange（建造半径，默认 85、CustomUnit nanoRange）、e()→onDeath（runDeathFlow javadoc "子类通过 e() 接管动… | 重写 BaseUnit 判定族: i()/y()/e() 改名 isFlying/getBuildRange/onDeath, 纠正 L() 为 playLargeExplosion 避免撞名 |
| `k(): Texture` | `getShadowTexture(): Texture` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `m(): float` | `getAttackRange(): float` | 日志: d()->getBaseTexture（队伍色基础纹理）、k()->getShadowTexture、m()->getAttackRange（170/280 等交战距离，getEngagementRange 以其为基础）。126 个声明（约… | 重写 OrderableUnit 的纹理与射程访问器 |
| `q(int): float` | `getDamage(int): float` | 日志: - OrderableUnit q(int)→getDamage、r(int)→canTurretShoot、b(int)→getAttackDelay；39 文件（含 2 个 .kt 调用点 RenderRegistry/TurretFi… | 重写炮塔数值族: OrderableUnit q/r/b(int) 改名 getDamage/canTurretShoot/getAttackDelay |
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |

### WaterUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `v(): Texture` | `getBodyTexture(): Texture` | 日志: v()->getBodyTexture（渲染 f(float) 取作机体纹理，17 处覆写返回队伍色）、aG()->isPathStuck（注释：外部提供者路径不算卡住，150/300 阈值）、I()->isMobile（canExecut… | 重写 BaseUnit.v 与 OrderableUnit.aG/I 短方法 |

## `com.corrodinggames.rts.gameFramework`

### ProfilerTimer

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `start(): void` | 日志: **改名**：a()->start | 重写 ProfilerTimer 的短方法 |
| `b(): void` | `stop(): void` | 日志: b()->stop | 重写 ProfilerTimer 的短方法 |
| `c(): String` | `formatStats(): String` | 日志: **改名**：a()->start、b()->stop、c()->formatStats、d()->stopAndLog、e()->logStats、f()->reset。`PerformanceProfiler.a()` 是另一个类的静态… | 重写 ProfilerTimer 的短方法 |
| `d(): void` | `stopAndLog(): void` | 日志: **改名**：a()->start、b()->stop、c()->formatStats、d()->stopAndLog、e()->logStats、f()->reset。`PerformanceProfiler.a()` 是另一个类的静态… | 重写 ProfilerTimer 的短方法 |
| `e(): void` | `logStats(): void` | 日志: **改名**：a()->start、b()->stop、c()->formatStats、d()->stopAndLog、e()->logStats、f()->reset。`PerformanceProfiler.a()` 是另一个类的静态… | 重写 ProfilerTimer 的短方法 |
| `f(): void` | `reset(): void` | 日志: f()->reset。`Performance | 重写 ProfilerTimer 的短方法 |

### ReplayEngine

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `togglePause(): void` | 日志: - a()→togglePause、b()→cycleGameSpeed、c()→onCommandsExecuted、d()→writeGameStateChecksum（命令执行后校验链） | ReplayEngine 改名批次 10：速度/校验族（TOKEN 模式首次实战） |
| `b(): void` | `cycleGameSpeed(): void` | 日志: - a()→togglePause、b()→cycleGameSpeed、c()→onCommandsExecuted、d()→writeGameStateChecksum（命令执行后校验链） | ReplayEngine 改名批次 10：速度/校验族（TOKEN 模式首次实战） |
| `c(): void` | `onCommandsExecuted(): void` | 日志: - a()→togglePause、b()→cycleGameSpeed、c()→onCommandsExecuted、d()→writeGameStateChecksum（命令执行后校验链） | ReplayEngine 改名批次 10：速度/校验族（TOKEN 模式首次实战） |
| `d(): void` | `writeGameStateChecksum(): void` | 日志: - a()→togglePause、b()→cycleGameSpeed、c()→onCommandsExecuted、d()→writeGameStateChecksum（命令执行后校验链） | ReplayEngine 改名批次 10：速度/校验族（TOKEN 模式首次实战） |

### ReplayWriter

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `stop(): void` | 日志: a()->stop | 重写 ReplayWriter 的短方法与字段 |
| `a(ReplayCommand): void` | `enqueueCommand(ReplayCommand): void` | 日志: **改名**：字段 d/e->commandCount/resyncCount、k->replayEngine；方法 a(ReplayCommand)->enqueueCommand、a()->stop、b()->waitForComman… | 重写 ReplayWriter 的短方法与字段 |
| `b(): void` | `waitForCommands(): void` | 日志: **改名**：字段 d/e->commandCount/resyncCount、k->replayEngine；方法 a(ReplayCommand)->enqueueCommand、a()->stop、b()->waitForComman… | 重写 ReplayWriter 的短方法与字段 |

### SizedObject

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `T(int): void` | `setWidthInt(int): void` | 日志: **`a1b5b7d` SizedObject T/U/V/W**：T->setWidthInt、U->setHeightInt、V->setWidthFloat、W->setHeightFloat（区别仅 int/float 除法），语义… | 重写 SizedObject 的 T/U/V/W 尺寸方法 |
| `U(int): void` | `setHeightInt(int): void` | 日志: **`a1b5b7d` SizedObject T/U/V/W**：T->setWidthInt、U->setHeightInt、V->setWidthFloat、W->setHeightFloat（区别仅 int/float 除法），语义… | 重写 SizedObject 的 T/U/V/W 尺寸方法 |
| `V(int): void` | `setWidthFloat(int): void` | 日志: **`a1b5b7d` SizedObject T/U/V/W**：T->setWidthInt、U->setHeightInt、V->setWidthFloat、W->setHeightFloat（区别仅 int/float 除法），语义… | 重写 SizedObject 的 T/U/V/W 尺寸方法 |
| `W(int): void` | `setHeightFloat(int): void` | 日志: **`a1b5b7d` SizedObject T/U/V/W**：T->setWidthInt、U->setHeightInt、V->setWidthFloat、W->setHeightFloat（区别仅 int/float 除法），语义… | 重写 SizedObject 的 T/U/V/W 尺寸方法 |

## `com.corrodinggames.rts.gameFramework.mission`

### MapTrigger

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): PlayerTeam` | `getTeam(): PlayerTeam` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `a(BaseUnit): boolean` | `containsUnit(BaseUnit): boolean` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `a(String): void` | `markPropertyRead(String): void` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `a(String, Exception): MapLoadException` | `error(String, Exception): MapLoadException` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `a(String, LocaleString): LocaleString` | `getLocaleString(String, LocaleString): LocaleString` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `a(String, String): String` | `getPropertyOrDefault(String, String): String` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `a(String, String, boolean): boolean` | `getBoolean(String, String, boolean): boolean` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `a(String, boolean): boolean` | `getBoolean(String, boolean): boolean` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `a(String, float): float` | `getFloat(String, float): float` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `a(String, int): int` | `getInt(String, int): int` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `b(): int` | `getPositionX(): int` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `b(BaseUnit): boolean` | `canAffectUnit(BaseUnit): boolean` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `b(String): String` | `getDescription(String): String` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `b(String, int): int` | `getTimeMillis(String, int): int` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `c(): int` | `getPositionY(): int` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `c(String): boolean` | `hasDescription(String): boolean` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `c(String, int): int` | `getColor(String, int): int` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `d(): boolean` | `isTriggered(): boolean` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `d(String): Integer` | `getInteger(String): Integer` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `e(String): Boolean` | `getBoolean(String): Boolean` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `f(String): MapLoadException` | `error(String): MapLoadException` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `g(String): void` | `reportError(String): void` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `h(String): void` | `debugLog(String): void` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `i: boolean` | `everActivated: boolean` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `v: UnitSpawner` | `unitSpawner: UnitSpawner` | — | 重写地图触发器 MapTrigger 与相关调用方 |

### MissionEngine

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `O: ArrayList` | `triggers: ArrayList<MapTrigger>` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `a(): boolean` | `isSkirmishMode(): boolean` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `a(MapTrigger): void` | `logTriggerActivation(MapTrigger): void` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `a(String): void` | `warn(String): void` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `a(boolean1): void` | `loadMap(boolean1): void` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `a(float): void` | `updateNoop(float): void` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `a(int): void` | `updateTriggers(int): void` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `a: boolean` | `debugTriggersEnabled: boolean` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `b(): boolean` | `isShareFogWithAllies(): boolean` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `b(String): void` | `logTrigger(String): void` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `c(): void` | `collectObjectives(): void` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `c(String): void` | `reportScriptError(String): void` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `d(): MissionWave` | `getActiveWave(): MissionWave` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `d(String): MapTrigger` | `findTriggerByRawId(String): MapTrigger` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `e(): void` | `refreshWaveSpawnPoint(): void` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `e(String): MapTrigger` | `findTriggerByUniqueId(String): MapTrigger` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `f(): void` | `initSurvivalUnitPools(): void` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `f(String): PointF` | `findPoint(String): PointF` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `g(): boolean` | `isDebugTriggers(): boolean` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `g(String): void` | `parseSurvivalWaves(String): void` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `h(): boolean` | `captureNeutralUnits(): boolean` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `h(String): void` | `logMapScript(String): void` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `i(String): void` | `reportScriptDesync(String): void` | — | 重写任务引擎 MissionEngine 的字段与方法名 |
| `y: int` | `waveBannerTitlePaint: Paint` | — | 重写任务引擎 MissionEngine 的字段与方法名 |

### MissionWave

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `spawn(): void` | — | 重写任务波次、触发器类型与执行器 |
| `e: int` | `scheduledTimeSeconds: int` | — | 重写任务波次、触发器类型与执行器 |
| `waveGroups(String): boolean` | `parseWaveLine(String): boolean` | — | 重写任务波次、触发器类型与执行器 |

### TriggerGroup

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): boolean` | `hasTriggers(): boolean` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `a(MapTrigger): void` | `add(MapTrigger): void` | — | 重写地图触发器 MapTrigger 与相关调用方 |
| `b(): boolean` | `anyActive(): boolean` | — | 重写地图触发器 MapTrigger 与相关调用方 |

### TriggerType

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): String` | `configName(): String` | — | 重写任务波次、触发器类型与执行器 |
| `a(String): TriggerType` | `fromConfigName(String): TriggerType` | — | 重写任务波次、触发器类型与执行器 |

## `com.corrodinggames.rts.gameFramework.network`

### NetworkEngine

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(GameRoomSettings): void` | `applyRoomSettings(GameRoomSettings): void` | — | NetworkEngine 改名批次 5：房间设置写入与玩家更新族 |
| `a(NetworkConnection, PacketData): void` | `sendPacketOnConnection(NetworkConnection, PacketData): void` | — | NetworkEngine 改名批次 3：PacketData 发送族 |
| `a(NetworkConnection, PlayerTeam, String, String): void` | `sendChatMessage(NetworkConnection, PlayerTeam, String, String): void` | 日志: - 批次 7（用户做、我验收）：j/k/l(String)→sendSystemMessage/sendCommandMessage/sendChatInput、a(NetworkConnection,PlayerTeam,String,S… | NetworkEngine 改名批次 7：聊天与系统消息族 |
| `a(NetworkConnection, PlayerTeam, String, String, NetworkConnection): void` | `sendChatMessageInternal(NetworkConnection, PlayerTeam, String, String, NetworkConnection): void` | — | NetworkEngine 改名批次 7：聊天与系统消息族 |
| `a(NetworkConnection, String): void` | `sendKick(NetworkConnection, String): void` | — | NetworkEngine 改名批次 4：连接与团队管理族 |
| `a(NetworkConnection, int, int): void` | `sendLegacySlotUpdatePacket(NetworkConnection, int, int): void` | — | NetworkEngine 改名批次 5：房间设置写入与玩家更新族 |
| `a(PlayerTeam, int): void` | `movePlayerToSlot(PlayerTeam, int): void` | — | NetworkEngine 改名批次 5：房间设置写入与玩家更新族 |
| `a(PlayerTeam, int, Integer): void` | `requestMovePlayerToSlot(PlayerTeam, int, Integer): void` | — | NetworkEngine 改名批次 5：房间设置写入与玩家更新族 |
| `a(String, String): void` | `showMessageToAll(String, String): void` | — | NetworkEngine 改名批次 9：全局消息与文本处理族 |
| `a(TeamLayoutType): void` | `setTeamLayout(TeamLayoutType): void` | — | NetworkEngine 改名批次 5：房间设置写入与玩家更新族 |
| `a(boolean): void` | `shutdownNetworkSession(boolean): void` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `a(int): String` | `getFogModeName(int): String` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `a(int, PlayerTeam): boolean` | `isPlayerColorInUse(int, PlayerTeam): boolean` | — | NetworkEngine 改名批次 11：队伍颜色占用判定族 |
| `a(long): void` | `setNextUnitId(long): void` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `b(GameRoomSettings): void` | `applyProxyRoomSettings(GameRoomSettings): void` | — | NetworkEngine 改名批次 5：房间设置写入与玩家更新族 |
| `b(NetworkConnection): void` | `removeConnectionFromSendQueue(NetworkConnection): void` | — | NetworkEngine 改名批次 4：连接与团队管理族 |
| `b(NetworkConnection, int, String, String): void` | `appendChatMessage(NetworkConnection, int, String, String): void` | 日志: - 批次 7（用户做、我验收）：j/k/l(String)→sendSystemMessage/sendCommandMessage/sendChatInput、a(NetworkConnection,PlayerTeam,String,S… | NetworkEngine 改名批次 7：聊天与系统消息族 |
| `b(PlayerTeam, int): void` | `requestSetPlayerTeam(PlayerTeam, int): void` | — | NetworkEngine 改名批次 5：房间设置写入与玩家更新族 |
| `b(TeamLayoutType): void` | `applyTeamLayout(TeamLayoutType): void` | — | NetworkEngine 改名批次 5：房间设置写入与玩家更新族 |
| `b(int): String` | `getAiDifficultyLabel(int): String` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `c(NetworkConnection): void` | `sendServerInfo(NetworkConnection): void` | — | NetworkEngine 改名批次 4：连接与团队管理族 |
| `c(PlayerTeam): NetworkConnection` | `getConnectionByPlayer(PlayerTeam): NetworkConnection` | — | NetworkEngine 改名批次 4：连接与团队管理族 |
| `c(PlayerTeam, int): void` | `movePlayerToSlotInternal(PlayerTeam, int): void` | — | NetworkEngine 改名批次 5：房间设置写入与玩家更新族 |
| `c(String): void` | `broadcastToAll(String): void` | 日志: - 批次 8（我做）：d(String)→logNetwork、c(String)→broadcastToAll、q(String)→sendToEachConnection、f(String)→reportNetworkProblem、e… | NetworkEngine 改名批次 8：日志与队列族 |
| `c(int): String` | `getAiDifficultyName(int): String` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `d(NetworkConnection): void` | `sendIncorrectPassword(NetworkConnection): void` | — | NetworkEngine 改名批次 4：连接与团队管理族 |
| `d(PacketData): void` | `sendPacketToAll(PacketData): void` | — | NetworkEngine 改名批次 3：PacketData 发送族 |
| `d(PlayerTeam): NetworkConnection` | `getActiveConnectionByPlayer(PlayerTeam): NetworkConnection` | — | NetworkEngine 改名批次 4：连接与团队管理族 |
| `d(String): void` | `logNetwork(String): void` | 日志: - 批次 8（我做）：d(String)→logNetwork、c(String)→broadcastToAll、q(String)→sendToEachConnection、f(String)→reportNetworkProblem、e… | NetworkEngine 改名批次 8：日志与队列族 |
| `d(String, String): void` | `requestChatNotification(String, String): void` | 日志: - 批次 7（用户做、我验收）：j/k/l(String)→sendSystemMessage/sendCommandMessage/sendChatInput、a(NetworkConnection,PlayerTeam,String,S… | NetworkEngine 改名批次 7：聊天与系统消息族 |
| `d(int): String` | `getStartingUnitsName(int): String` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `e(NetworkConnection): void` | `sendUpdatePlayer(NetworkConnection): void` | — | NetworkEngine 改名批次 4：连接与团队管理族 |
| `e(PacketData): void` | `sendPacketToAllIncludingRelay(PacketData): void` | — | NetworkEngine 改名批次 3：PacketData 发送族 |
| `e(PlayerTeam): void` | `kickPlayer(PlayerTeam): void` | — | NetworkEngine 改名批次 6：踢人与胜负通知族 |
| `e(String): void` | `logNetworkDebug(String): void` | 日志: - 批次 8（我做）：d(String)→logNetwork、c(String)→broadcastToAll、q(String)→sendToEachConnection、f(String)→reportNetworkProblem、e… | NetworkEngine 改名批次 8：日志与队列族 |
| `e(int): int` | `getStartingCreditsAmount(int): int` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `f(NetworkConnection): void` | `sendConnectRequest(NetworkConnection): void` | — | NetworkEngine 改名批次 4：连接与团队管理族 |
| `f(PacketData): void` | `sendPacketToServer(PacketData): void` | — | NetworkEngine 改名批次 3：PacketData 发送族 |
| `f(PlayerTeam): void` | `kickPlayerInternal(PlayerTeam): void` | — | NetworkEngine 改名批次 6：踢人与胜负通知族 |
| `f(String): void` | `reportNetworkProblem(String): void` | 日志: - 批次 8（我做）：d(String)→logNetwork、c(String)→broadcastToAll、q(String)→sendToEachConnection、f(String)→reportNetworkProblem、e… | NetworkEngine 改名批次 8：日志与队列族 |
| `f(int): boolean` | `isTeamColorIndexInUse(int): boolean` | — | NetworkEngine 改名批次 11：队伍颜色占用判定族 |
| `g(): String` | `getFogModeDisplayName(): String` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `g(NetworkConnection): void` | `sendServerInstanceInfo(NetworkConnection): void` | — | NetworkEngine 改名批次 4：连接与团队管理族 |
| `g(PacketData): void` | `sendPacketToClientsIncludingRelay(PacketData): void` | — | NetworkEngine 改名批次 3：PacketData 发送族 |
| `g(PlayerTeam): void` | `markTeamVictorious(PlayerTeam): void` | — | NetworkEngine 改名批次 6：踢人与胜负通知族 |
| `g(int): String` | `buildRoomChecksum(int): String` | 日志: - a(String,String) static→showMessageToAll（replayEngine.a + messageManager.addMessage 群发）、i(String) static→sanitizeText（… | NetworkEngine 改名批次 9：全局消息与文本处理族 |
| `h(): String` | `getStartingUnitsDisplayName(): String` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `h(PacketData): void` | `sendPacketToClients(PacketData): void` | — | NetworkEngine 改名批次 3：PacketData 发送族 |
| `h(PlayerTeam): void` | `announceTeamDefeated(PlayerTeam): void` | — | NetworkEngine 改名批次 6：踢人与胜负通知族 |
| `i(): ArrayList<Integer>` | `getStartingUnitOptionIds(): ArrayList<Integer>` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `i(PacketData): void` | `enqueuePacketToGameClients(PacketData): void` | — | NetworkEngine 改名批次 3：PacketData 发送族 |
| `i(PlayerTeam): void` | `announceTeamWipedOut(PlayerTeam): void` | — | NetworkEngine 改名批次 6：踢人与胜负通知族 |
| `i(String): String` | `sanitizeText(String): String` | — | NetworkEngine 改名批次 9：全局消息与文本处理族 |
| `j(): String` | `getStartingCreditsDisplayName(): String` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `j(String): void` | `sendSystemMessage(String): void` | — | NetworkEngine 改名批次 7：聊天与系统消息族 |
| `k(): int` | `getStartingCreditsAmount(): int` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `k(String): void` | `sendCommandMessage(String): void` | — | NetworkEngine 改名批次 7：聊天与系统消息族 |
| `l(): String` | `getSelectedMapPathDisplay(): String` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `l(String): void` | `sendChatInput(String): void` | — | NetworkEngine 改名批次 7：聊天与系统消息族 |
| `m(): void` | `initializePlatformDebugState(): void` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `n(): boolean` | `hasGameStarted(): boolean` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `o(String): void` | `addLocalChatMessage(String): void` | 日志: - 批次 7（用户做、我验收）：j/k/l(String)→sendSystemMessage/sendCommandMessage/sendChatInput、a(NetworkConnection,PlayerTeam,String,S… | NetworkEngine 改名批次 7：聊天与系统消息族 |
| `p(): long` | `getCurrentTimeMillis(): long` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `p(String): String` | `sanitizeName(String): String` | 日志: - 批次 7（用户做、我验收）：j/k/l(String)→sendSystemMessage/sendCommandMessage/sendChatInput、a(NetworkConnection,PlayerTeam,String,S… | NetworkEngine 改名批次 7：聊天与系统消息族 |
| `q(): void` | `disconnectAndResetTeams(): void` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `q(String): void` | `sendToEachConnection(String): void` | 日志: - 批次 8（我做）：d(String)→logNetwork、c(String)→broadcastToAll、q(String)→sendToEachConnection、f(String)→reportNetworkProblem、e… | NetworkEngine 改名批次 8：日志与队列族 |
| `r(): void` | `disconnectKeepingTeams(): void` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `u(): void` | `awaitQueuedDisconnect(): void` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `w(): void` | `applyQuickResyncSave(): void` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `y(): long` | `allocateUnitId(): long` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |
| `z(): long` | `peekNextUnitId(): long` | — | NetworkEngine 改名两批，GameUI 与 AIController 入严格清单 |

## `com.corrodinggames.rts.gameFramework.pathfinding`

### DirectAccessPathNodeArrayList

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): PathOpenListNode[]` | `backingArray(): PathOpenListNode[]` | — | 重写 DirectAccessPathNodeArrayList 并加入语义化重构门禁 |
| `a(int, int): IndexOutOfBoundsException` | `indexOutOfBounds(int, int): IndexOutOfBoundsException` | — | 重写 DirectAccessPathNodeArrayList 并加入语义化重构门禁 |
| `a: PathOpenListNode[]` | `EMPTY: PathOpenListNode[]` | — | 重写 DirectAccessPathNodeArrayList 并加入语义化重构门禁 |
| `b(): PathOpenListNode` | `removeLast(): PathOpenListNode` | — | 重写 DirectAccessPathNodeArrayList 并加入语义化重构门禁 |
| `b(PathOpenListNode): void` | `addFast(PathOpenListNode): void` | — | 重写 DirectAccessPathNodeArrayList 并加入语义化重构门禁 |
| `c(int): int` | `capacityFor(int): int` | — | 重写 DirectAccessPathNodeArrayList 并加入语义化重构门禁 |

## `com.corrodinggames.rts.gameFramework.statistics`

### PlaceholderUnit

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `r(): UnitTypeEnum` | `getUnitType(): UnitTypeEnum` | 日志: r()->getUnitType（50 处协变覆盖，返回 UnitTypeEnum；102 个调用点）、x()->getHealthRatio（注释：生命比例，满血 -1）、bG()->commitUnitList（静态 flush）、dn… | 重写 BaseUnit 的 r/x/bG/dn/dq/dr 方法族 |
| `t(): boolean` | `isUnselectable(): boolean` | 日志: - t()->isUnselectable：CustomUnit `return unitConfig.isUnselectable`（或挂载位标记）；调用点全是"排除可选中单位"。 | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |
| `u(): boolean` | `isHelperObject(): boolean` | 日志: - u()->isHelperObject：true 的只有 PlaceholderUnit/DamageZone/DummyUnit/EditorOrBuilder/FogRevealer/UnitSpawner，全为编辑器/辅助实体；用… | 重写 BaseUnit 的 u/t/q/P 四个判定方法 |

## `com.corrodinggames.rts.gameFramework.steam`

### DisabledSteamEngine

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): DisabledSteamEngine` | `getInstance(): DisabledSteamEngine` | 日志: **改名方法（17 个）**：a()->getInstance、b()->init、a(float)->onFrame、c()->getPersonaName、d()->disable、e()->isEnabled、f()->isSteam… | 重写 DisabledSteamEngine 的短方法 |
| `a(ModInfo): void` | `showWorkshopMod(ModInfo): void` | 日志: **改名方法（17 个）**：a()->getInstance、b()->init、a(float)->onFrame、c()->getPersonaName、d()->disable、e()->isEnabled、f()->isSteam… | 重写 DisabledSteamEngine 的短方法 |
| `a(ModInfo, boolean, String): void` | `uploadWorkshopMod(ModInfo, boolean, String): void` | 日志: **改名方法（17 个）**：a()->getInstance、b()->init、a(float)->onFrame、c()->getPersonaName、d()->disable、e()->isEnabled、f()->isSteam… | 重写 DisabledSteamEngine 的短方法 |
| `a(float): void` | `onFrame(float): void` | 日志: **改名方法（17 个）**：a()->getInstance、b()->init、a(float)->onFrame、c()->getPersonaName、d()->disable、e()->isEnabled、f()->isSteam… | 重写 DisabledSteamEngine 的短方法 |
| `b(): void` | `init(): void` | 日志: b()->init | 重写 DisabledSteamEngine 的短方法 |
| `b(ModInfo): void` | `publishWorkshopMod(ModInfo): void` | 日志: **改名方法（17 个）**：a()->getInstance、b()->init、a(float)->onFrame、c()->getPersonaName、d()->disable、e()->isEnabled、f()->isSteam… | 重写 DisabledSteamEngine 的短方法 |
| `c(): String` | `getPersonaName(): String` | 日志: **改名方法（17 个）**：a()->getInstance、b()->init、a(float)->onFrame、c()->getPersonaName、d()->disable、e()->isEnabled、f()->isSteam… | 重写 DisabledSteamEngine 的短方法 |
| `d(): void` | `disable(): void` | 日志: d()->disable | 重写 DisabledSteamEngine 的短方法 |
| `e(): boolean` | `isEnabled(): boolean` | 日志: **改名方法（17 个）**：a()->getInstance、b()->init、a(float)->onFrame、c()->getPersonaName、d()->disable、e()->isEnabled、f()->isSteam… | 重写 DisabledSteamEngine 的短方法 |
| `f(): boolean` | `isSteamBuild(): boolean` | 日志: **改名方法（17 个）**：a()->getInstance、b()->init、a(float)->onFrame、c()->getPersonaName、d()->disable、e()->isEnabled、f()->isSteam… | 重写 DisabledSteamEngine 的短方法 |
| `g(): void` | `showInviteDialog(): void` | 日志: **改名方法（17 个）**：a()->getInstance、b()->init、a(float)->onFrame、c()->getPersonaName、d()->disable、e()->isEnabled、f()->isSteam… | 重写 DisabledSteamEngine 的短方法 |
| `h(): void` | `alertNotEnabled(): void` | 日志: **改名方法（17 个）**：a()->getInstance、b()->init、a(float)->onFrame、c()->getPersonaName、d()->disable、e()->isEnabled、f()->isSteam… | 重写 DisabledSteamEngine 的短方法 |
| `i(): void` | `createLobby(): void` | 日志: **改名方法（17 个）**：a()->getInstance、b()->init、a(float)->onFrame、c()->getPersonaName、d()->disable、e()->isEnabled、f()->isSteam… | 重写 DisabledSteamEngine 的短方法 |
| `j(): void` | `leaveLobby(): void` | 日志: **改名方法（17 个）**：a()->getInstance、b()->init、a(float)->onFrame、c()->getPersonaName、d()->disable、e()->isEnabled、f()->isSteam… | 重写 DisabledSteamEngine 的短方法 |
| `k(): void` | `refreshLobby(): void` | 日志: **改名方法（17 个）**：a()->getInstance、b()->init、a(float)->onFrame、c()->getPersonaName、d()->disable、e()->isEnabled、f()->isSteam… | 重写 DisabledSteamEngine 的短方法 |
| `l(): void` | `loadWorkshopMods(): void` | 日志: **改名方法（17 个）**：a()->getInstance、b()->init、a(float)->onFrame、c()->getPersonaName、d()->disable、e()->isEnabled、f()->isSteam… | 重写 DisabledSteamEngine 的短方法 |
| `m(): void` | `showWorkshop(): void` | 日志: **改名方法（17 个）**：a()->getInstance、b()->init、a(float)->onFrame、c()->getPersonaName、d()->disable、e()->isEnabled、f()->isSteam… | 重写 DisabledSteamEngine 的短方法 |

## `com.corrodinggames.rts.gameFramework.utility`

### GameObjectArrayList

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): GameObject[]` | `backingArray(): GameObject[]` | — | 重写 GameObjectArrayList 及其迭代器 |
| `a(int, int): IndexOutOfBoundsException` | `indexOutOfBounds(int, int): IndexOutOfBoundsException` | — | 重写 GameObjectArrayList 及其迭代器 |
| `a: GameObject[]` | `EMPTY: GameObject[]` | — | 重写 GameObjectArrayList 及其迭代器 |
| `b(): void` | `clearFast(): void` | — | 重写 GameObjectArrayList 及其迭代器 |
| `c(int): int` | `capacityFor(int): int` | — | 重写 GameObjectArrayList 及其迭代器 |
| `c: GameObject[]` | `elements: GameObject[]` | — | 重写 GameObjectArrayList 及其迭代器 |

### TransactionalArrayList

| 旧签名 | 新签名 | 依据 | 批次 |
|---|---|---|---|
| `a(): void` | `commit(): void` | — | 重写 TransactionalArrayList 及其迭代器 |
| `a(Object): void` | `queueAdd(Object): void` | — | 重写 TransactionalArrayList 及其迭代器 |
| `a(int): int` | `capacityFor(int): int` | — | 重写 TransactionalArrayList 及其迭代器 |
| `a(int, int): IndexOutOfBoundsException` | `indexOutOfBounds(int, int): IndexOutOfBoundsException` | — | 重写 TransactionalArrayList 及其迭代器 |
| `b(): Object[]` | `backingArray(): Object[]` | — | 重写 TransactionalArrayList 及其迭代器 |
| `b(Object): void` | `queueRemove(Object): void` | — | 重写 TransactionalArrayList 及其迭代器 |

