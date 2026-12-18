package com.corrodinggames.rts.game.units.custom;

import com.corrodinggames.rts.game.units.custom.hooks.ProjectileInterceptorHook;
import com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean;
import com.corrodinggames.rts.game.units.custom.price.UnitPrice;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.utility.IniFile;

/**
 * 自定义单位的炮塔配置（对应 ini 里的一个 {@code [turret_xxx]} 段）。
 * <p>
 * 一个单位可以挂多个炮塔，每个炮塔独立配置：位置、朝向、转速、射速、弹种、
 * 可攻击目标类型、待机扫视/自转、拦截来袭弹药等。
 * 炮塔之间可以建立两种关系：
 * <ul>
 *   <li>{@code attachedTo} —— 成为父炮塔的挂件（{@link #parentTurret}）；</li>
 *   <li>{@code slave} —— 完全跟随父炮塔开火（{@link #childTurret} 指回父炮塔）。</li>
 * </ul>
 * 解析入口是 {@link #a(TurretConfig, CustomUnitConfig, IniFile, String)}，
 * 顺序要求严格：先复制 {@code copyFrom} 模板，再用本段配置覆盖。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.bn */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/bn.class */
public class TurretConfig {

    // ------------------------------------------------------------------
    // 一、标识与几何
    // ------------------------------------------------------------------

    /** 炮塔名（ini 段名去掉前缀后的名字）。 */
    /* JADX INFO: renamed from: a */
    public String name;

    /** 复制来源的炮塔名（继承其全部配置后再覆盖）。 */
    /* JADX INFO: renamed from: b */
    public String copyFrom;

    /** 是否多目标（允许多个炮塔各自选择目标）。 */
    /* JADX INFO: renamed from: c */
    public boolean turretMultiTargeting;

    /** 是否已完成解析（解析开始时为 false，结束时置 true）。 */
    /* JADX INFO: renamed from: d */
    public boolean canRotate;

    /** 炮塔序号（用于绘制与开火顺序）。 */
    /* JADX INFO: renamed from: e */
    public int turretIndex;

    /** 相对单位的挂点偏移。 */
    /* JADX INFO: renamed from: f */
    public float offsetX;
    /* JADX INFO: renamed from: g */
    public float offsetY;
    /* JADX INFO: renamed from: h */
    public float offsetHeight;

    /** 待机朝向及反向（回摆）角度；{@link #hasIdleDirReversing} 标记反向角是否显式配置。 */
    /* JADX INFO: renamed from: j */
    public float idleDir;
    /* JADX INFO: renamed from: k */
    public float idleDirReversing;
    /* JADX INFO: renamed from: l */
    public boolean hasIdleDirReversing;

    /** 纵向缩放（负值可做镜像）。 */
    public float i = 1.0f;

    // ------------------------------------------------------------------
    // 二、射击节拍
    // ------------------------------------------------------------------

    /** 射击延迟（帧）；默认 -1 表示继承单位配置。 */
    public float m = -1.0f;

    /** 预热时长与冷却速率。 */
    /* JADX INFO: renamed from: n */
    public float warmup = 0.0f;
    /* JADX INFO: renamed from: o */
    public float warmupCallDownRate = 4.0f;

    /** 预热结束到真正开火的延迟转移量。 */
    /* JADX INFO: renamed from: t */
    public float warmupShootDelayTransfer;

    /** 预热不重置（连续射击时保留预热进度）。 */
    /* JADX INFO: renamed from: s */
    public boolean warmupNoReset = false;

    /** 后座偏移、外推时间、回位时间。 */
    public float p = 0.0f;
    public float q = 4.0f;
    public float r = 7.0f;

    /** 开火前的蓄力/预警阶段（时长与渲染器 id/variant）。 */
    public float preFireDuration;
    public float postFireDuration;
    public String preFireRendererId;
    public String preFireRendererVariant;
    public String postFireRendererId;
    public String postFireRendererVariant;
    public String turretFireCycleObserverId;
    public String turretFireCycleObserverVariant;

    /** 每发的能量消耗。 */
    public float u = 0.0f;

    // ------------------------------------------------------------------
    // 三、资源与目标限制
    // ------------------------------------------------------------------

    /** 每次开火消耗的资源（可选）。 */
    /* JADX INFO: renamed from: v */
    public UnitPrice resourceUsage;

    /** 是否为奴仆炮塔（跟随父炮塔开火）。 */
    /* JADX INFO: renamed from: A */
    public boolean isSlave;

    /** 挂接关系：父炮塔 / 奴仆指针（slave 模式指向父炮塔）。 */
    /* JADX INFO: renamed from: y */
    public TurretConfig parentTurret;
    /* JADX INFO: renamed from: z */
    public TurretConfig childTurret;

    /** 开火后清空目标（避免持续锁定同一目标）。 */
    /* JADX INFO: renamed from: ay */
    public boolean clearTurretTargetAfterFiring;

    /** 是否可开火（canShoot / canAttack 是同一含义的两种写法）。 */
    /* JADX INFO: renamed from: B */
    public boolean canShoot = true;

    /** 可攻击判定的最大夹角（度）。 */
    /* JADX INFO: renamed from: Q */
    public float canAttackMaxAngle = 5.0f;

    // ------------------------------------------------------------------
    // 四、弹种
    // ------------------------------------------------------------------

    /** 主弹种 id。 */
    /* JADX INFO: renamed from: R */
    public int projectileId = 0;

    /** 备用弹种 id（-1 表示未配置）。 */
    /* JADX INFO: renamed from: S */
    public int altProjectileId = -1;

    /** 备用弹种的启用条件（配置了 altProjectile 时必填）。 */
    /* JADX INFO: renamed from: T */
    public LogicBoolean altProjectileCondition;

    // ------------------------------------------------------------------
    // 五、可攻击目标条件
    // ------------------------------------------------------------------

    /** 是否存在任何攻击限制（供 AI/界面快速判断）。 */
    /* JADX INFO: renamed from: H */
    public boolean hasAttackRestrictions;
    /* JADX INFO: renamed from: I */
    public boolean hasRangeRestrictions;

    /** 目标类型开关（表达式，null 表示不限制）。 */
    /* JADX INFO: renamed from: J */
    public LogicBoolean canAttackFlyingUnits;
    /* JADX INFO: renamed from: K */
    public LogicBoolean canAttackLandUnits;
    /* JADX INFO: renamed from: L */
    public LogicBoolean canAttackUnderwaterUnits;
    /* JADX INFO: renamed from: M */
    public LogicBoolean canAttackNotTouchingWaterUnits;
    /* JADX INFO: renamed from: N */
    public LogicBoolean canAttackCondition;

    /** 只攻击带/不带指定标签的单位。 */
    /* JADX INFO: renamed from: O */
    public AnimationSet canOnlyAttackUnitsWithTags;
    /* JADX INFO: renamed from: P */
    public AnimationSet canOnlyAttackUnitsWithoutTags;

    // ------------------------------------------------------------------
    // 六、转向与射界
    // ------------------------------------------------------------------

    /** 转向速度（可选覆盖）。 */
    /* JADX INFO: renamed from: U */
    public Float turnSpeed;
    /* JADX INFO: renamed from: V */
    public float turnSpeedAcceleration = -1.0f;
    /* JADX INFO: renamed from: W */
    public float turnSpeedDeceleration = -1.0f;

    /** 炮管挂点（barrelY 与 size 同义，只能二选一）。 */
    /* JADX INFO: renamed from: Y */
    public float barrelX;
    /* JADX INFO: renamed from: X */
    public float barrelY;
    /* JADX INFO: renamed from: aa */
    public float barrelHeight;

    /** 单双发交替时的横向偏移。 */
    /* JADX INFO: renamed from: Z */
    public float barrelOffsetXOnOddShots = 0.0f;

    /** 射程限制与最小射程（负值表示不限制）。 */
    /* JADX INFO: renamed from: ab */
    public float limitingRange = 99999.0f;
    /* JADX INFO: renamed from: ag */
    public float limitingMinRange = -1.0f;
    /* JADX INFO: renamed from: ah */
    public float limitingMinRangeSquared = -1.0f;

    /** 射界夹角限制（负值表示不限）。 */
    /* JADX INFO: renamed from: ai */
    public float limitingAngle = -1.0f;

    /** 实际生效的射程（limitingRange 或单位最大射程）及其平方。 */
    /* JADX INFO: renamed from: ad */
    public float effectiveRange;
    /* JADX INFO: renamed from: ae */
    public float effectiveRangeSquared;

    /** 瞄准偏移散布（度）。 */
    /* JADX INFO: renamed from: af */
    public float aimOffsetSpread;

    /** 是否绘制射程指示。 */
    /* JADX INFO: renamed from: ac */
    public Boolean showRangeUIGuide;

    // ------------------------------------------------------------------
    // 七、待机动画
    // ------------------------------------------------------------------

    /** 待机自转速度（度/帧）。 */
    /* JADX INFO: renamed from: ar */
    public float idleSpin = 0.0f;

    /** 待机扫视：幅度、间隔、速度、条件、随机延迟/角度。 */
    /* JADX INFO: renamed from: as */
    public float idleSweepAngle = 0.0f;
    /* JADX INFO: renamed from: at */
    public float idleSweepDelay = 10.0f;
    /* JADX INFO: renamed from: au */
    public float idleSweepSpeed;
    /* JADX INFO: renamed from: av */
    public LogicBoolean idleSweepCondition;
    /* JADX INFO: renamed from: aw */
    public float idleSweepAddRandomDelay = -1.0f;
    /* JADX INFO: renamed from: ax */
    public float idleSweepAddRandomAngle;

    /** 停止开火后是否回到待机朝向。 */
    /* JADX INFO: renamed from: aq */
    public boolean shouldResetTurret = true;

    // ------------------------------------------------------------------
    // 八、拦截来袭弹药
    // ------------------------------------------------------------------

    /** 需要拦截的弹药标签。 */
    /* JADX INFO: renamed from: ak */
    public AnimationSet interceptProjectilesWithTags;

    /** 拦截范围参数：地面下方/水平距离/高度上限（-1/2000/-999 为默认不启用）。 */
    /* JADX INFO: renamed from: al */
    public float interceptProjectilesAndTargetingGroundUnderDistance = -1.0f;
    /* JADX INFO: renamed from: am */
    public float interceptProjectilesAndUnderDistance = 2000.0f;
    /* JADX INFO: renamed from: an */
    public float interceptProjectilesAndOverHeight = -999.0f;

    /** 激光防御每次拦截的能量消耗（非 null 即启用）。 */
    /* JADX INFO: renamed from: aj */
    public Float laserDefenceEnergyUse;

    // ------------------------------------------------------------------
    // 九、渲染与开火副作用
    // ------------------------------------------------------------------

    /** 炮塔贴图及其队伍配色版本。 */
    /* JADX INFO: renamed from: aD */
    public Texture image;
    /* JADX INFO: renamed from: aE */
    public Texture[] teamColoredImages;

    /** 蓄力特效贴图。 */
    /* JADX INFO: renamed from: aF */
    public Texture chargeEffectImage;

    /** 贴图绘制偏移。 */
    /* JADX INFO: renamed from: aG */
    public float imageDrawOffsetX;
    /* JADX INFO: renamed from: aH */
    public float imageDrawOffsetY;

    /** 开火音效及其音量。 */
    /* JADX INFO: renamed from: D */
    public SoundList shootSound;

    /** 开火火焰特效。 */
    /* JADX INFO: renamed from: E */
    public CustomUnitSpawnList shootFlameEffect;

    /** 预热开始特效。 */
    /* JADX INFO: renamed from: F */
    public CustomUnitSpawnList warmupStartEffect;

    /** 开火光效颜色（可选）。 */
    /* JADX INFO: renamed from: G */
    public Integer shootLightColor;

    /** 开火时播放的动画与冻结本体移动的时长。 */
    /* JADX INFO: renamed from: aA */
    public CustomUnitAnimationReference onShootPlayAnimation;
    /* JADX INFO: renamed from: aB */
    public float onShootFreezeBodyMovementFor;

    /** 开火时触发的动作处理器。 */
    /* JADX INFO: renamed from: aC */
    public CustomUnitActionHandler onShootTriggerActions;

    /** 开火时最多卸下并赋予攻击命令的单位数。 */
    /* JADX INFO: renamed from: aI */
    public int unloadUnitsAndGiveAttackOrderCount;

    /** 不可见条件（隐藏炮塔外观）。 */
    /* JADX INFO: renamed from: C */
    public LogicBoolean invisibilityCondition;

    /** 未命名字段：解析时直接复制，语义未明。 */
    public int az;

    /** 未命名字段：解析时直接复制，语义未明。 */
    public AnimationSet aJ;

    /** 未命名字段：默认 -1。 */
    public int ap = -1;

    /** 未命名字段：默认 -1。 */
    public int x = -1;

    /** 关联的延迟炮塔与序号（linkDelayWithTurret）。 */
    /* JADX INFO: renamed from: ao */
    public TurretConfig linkedTurret;
    /* JADX INFO: renamed from: w */
    public int linkedTurretIndex = -1;

    // ------------------------------------------------------------------
    // 十、查询
    // ------------------------------------------------------------------

    /** 取本次应使用的弹种：备用弹种条件成立时优先。 */
    public int a(CustomUnit customUnit) {
        if (this.altProjectileId >= 0 && this.altProjectileCondition.read(customUnit)) {
            return this.altProjectileId;
        }
        return this.projectileId;
    }

    /**
     * 从模板炮塔复制全部可继承字段（{@code copyFrom} 用）。
     * <p>
     * 只复制"行为/外观"参数，不复制名字、序号与挂接关系。
     */
    public void a(TurretConfig source) {
        // 几何与待机朝向
        this.offsetX = source.offsetX;
        this.offsetY = source.offsetY;
        this.offsetHeight = source.offsetHeight;
        this.idleDir = source.idleDir;
        this.idleDirReversing = source.idleDirReversing;
        this.hasIdleDirReversing = source.hasIdleDirReversing;

        // 射击节拍
        this.m = source.m;
        this.warmup = source.warmup;
        this.warmupCallDownRate = source.warmupCallDownRate;
        this.u = source.u;
        this.resourceUsage = source.resourceUsage;
        this.unloadUnitsAndGiveAttackOrderCount = source.unloadUnitsAndGiveAttackOrderCount;
        this.aJ = source.aJ;
        this.warmupNoReset = source.warmupNoReset;
        this.warmupShootDelayTransfer = source.warmupShootDelayTransfer;
        this.p = source.p;
        this.q = source.q;
        this.r = source.r;

        // 挂接与开火开关
        this.parentTurret = source.parentTurret;
        this.isSlave = source.isSlave;
        this.canShoot = source.canShoot;
        this.invisibilityCondition = source.invisibilityCondition;
        this.shootSound = source.shootSound;
        this.shootFlameEffect = source.shootFlameEffect;
        this.shootLightColor = source.shootLightColor;
        this.warmupStartEffect = source.warmupStartEffect;

        // 蓄力/观察者渲染
        this.preFireDuration = source.preFireDuration;
        this.postFireDuration = source.postFireDuration;
        this.preFireRendererId = source.preFireRendererId;
        this.preFireRendererVariant = source.preFireRendererVariant;
        this.postFireRendererId = source.postFireRendererId;
        this.postFireRendererVariant = source.postFireRendererVariant;
        this.turretFireCycleObserverId = source.turretFireCycleObserverId;
        this.turretFireCycleObserverVariant = source.turretFireCycleObserverVariant;

        // 目标限制
        this.canAttackFlyingUnits = source.canAttackFlyingUnits;
        this.canAttackLandUnits = source.canAttackLandUnits;
        this.canAttackUnderwaterUnits = source.canAttackUnderwaterUnits;
        this.canAttackNotTouchingWaterUnits = source.canAttackNotTouchingWaterUnits;
        this.canAttackCondition = source.canAttackCondition;
        this.canOnlyAttackUnitsWithTags = source.canOnlyAttackUnitsWithTags;
        this.canOnlyAttackUnitsWithoutTags = source.canOnlyAttackUnitsWithoutTags;
        this.canAttackMaxAngle = source.canAttackMaxAngle;

        // 外观
        this.image = source.image;
        this.teamColoredImages = source.teamColoredImages;
        this.chargeEffectImage = source.chargeEffectImage;

        // 弹种
        this.projectileId = source.projectileId;
        this.altProjectileId = source.altProjectileId;
        this.altProjectileCondition = source.altProjectileCondition;

        // 转向与炮管
        this.turnSpeed = source.turnSpeed;
        this.turnSpeedAcceleration = source.turnSpeedAcceleration;
        this.turnSpeedDeceleration = source.turnSpeedDeceleration;
        this.barrelY = source.barrelY;
        this.barrelX = source.barrelX;
        this.barrelOffsetXOnOddShots = source.barrelOffsetXOnOddShots;
        this.barrelHeight = source.barrelHeight;
        this.linkedTurret = source.linkedTurret;
        this.shouldResetTurret = source.shouldResetTurret;

        // 待机动画
        this.idleSweepAngle = source.idleSweepAngle;
        this.idleSweepDelay = source.idleSweepDelay;
        this.idleSweepSpeed = source.idleSweepSpeed;
        this.idleSweepCondition = source.idleSweepCondition;
        this.idleSweepAddRandomDelay = source.idleSweepAddRandomDelay;
        this.idleSweepAddRandomAngle = source.idleSweepAddRandomAngle;

        // 射界与散布
        this.limitingRange = source.limitingRange;
        this.limitingMinRange = source.limitingMinRange;
        this.limitingAngle = source.limitingAngle;
        this.aimOffsetSpread = source.aimOffsetSpread;
        this.clearTurretTargetAfterFiring = source.clearTurretTargetAfterFiring;
        this.az = source.az;

        // 拦截
        this.interceptProjectilesWithTags = source.interceptProjectilesWithTags;
        this.interceptProjectilesAndTargetingGroundUnderDistance = source.interceptProjectilesAndTargetingGroundUnderDistance;
        this.interceptProjectilesAndUnderDistance = source.interceptProjectilesAndUnderDistance;
        this.interceptProjectilesAndOverHeight = source.interceptProjectilesAndOverHeight;

        // 开火副作用与贴图偏移
        this.onShootPlayAnimation = source.onShootPlayAnimation;
        this.imageDrawOffsetX = source.imageDrawOffsetX;
        this.imageDrawOffsetY = source.imageDrawOffsetY;
    }

    /**
     * 解析一个炮塔段。
     * <p>
     * 顺序固定：
     * <ol>
     *   <li>先读必填的 x/y（早失败早报错），再按 {@code copyFrom} 继承基类参数；</li>
     *   <li>逐个键覆盖继承值；缺省项回落到单位级默认（射击延迟、散布、炮管尺寸等）；</li>
     *   <li>最后统一做交叉校验与派生计算（射程平方、攻击限制标记、投影物存在性）；</li>
     *   <li>置 {@link #canRotate} 为 true，表示本炮塔解析完成。</li>
     * </ol>
     *
     * @param section ini 段名（如 {@code turret_1}）
     */
    public static void a(TurretConfig config, CustomUnitConfig unitConfig, IniFile ini, String section) throws ConfigParseException {
        // 阶段 1：基础标记与前置读取
        config.turretMultiTargeting = true;
        if (config.canRotate) {
            return;
        }
        Float parsedOffsetX = Float.valueOf(ini.getFloatStrictRaw(section, "x"));
        Float parsedOffsetY = Float.valueOf(ini.getFloatStrictRaw(section, "y"));

        // 阶段 2：copyFrom 继承（带循环检测）
        String copyFromName = ini.getString(section, "copyFrom", null);
        if (copyFromName != null) {
            TurretConfig template = unitConfig.findProjectileConfigByName(copyFromName);
            if (template == null) {
                throw new RuntimeException("[" + section + "] Could not find copy turret target with name:" + copyFromName);
            }
            if (template.turretMultiTargeting && !template.canRotate) {
                throw new RuntimeException("[" + section + "] Infinite loop detected with turret copies:" + copyFromName);
            }
            // 模板自身还没解析过就先递归解析它
            if (!template.canRotate) {
                a(template, unitConfig, ini, template.copyFrom);
            }
            config.a(template);
        } else {
            // 没有模板时用单位级默认值打底
            config.aimOffsetSpread = unitConfig.aimOffsetSpread;
            config.barrelY = unitConfig.turretSize;
        }
        config.offsetX = parsedOffsetX.floatValue();
        config.offsetY = parsedOffsetY.floatValue();

        // 阶段 3：几何与缩放
        config.offsetHeight = ini.getFloat(section, "height", Float.valueOf(0.0f)).floatValue();
        config.i = ini.getFloat(section, "yAxisScaling", Float.valueOf(1.0f)).floatValue();

        // 阶段 4：与另一炮塔联动延迟
        String linkDelayName = ini.getString(section, "linkDelayWithTurret", null);
        if (linkDelayName != null) {
            config.linkedTurret = unitConfig.findProjectileConfigByName(linkDelayName);
            if (config.linkedTurret == null) {
                throw new RuntimeException("[" + section + "] Could not find 'linkDelayWithTurret' turret target with name:" + linkDelayName);
            }
            config.m = 9000.0f;
        }
        Float delay = ini.getTime(section, "delay", null);
        if (delay != null) {
            config.m = delay.floatValue();
        }
        if (config.m == -1.0f) {
            config.m = unitConfig.shootDelay;
        }

        // 阶段 5：预热参数
        Float warmup = ini.getTime(section, "warmup", null);
        if (warmup != null) {
            config.warmup = warmup.floatValue();
        }
        Float warmupCallDownRate = ini.getFloat(section, "warmupCallDownRate", null);
        if (warmupCallDownRate != null) {
            config.warmupCallDownRate = warmupCallDownRate.floatValue();
        }
        Boolean warmupNoReset = ini.getBoolean(section, "warmupNoReset", null);
        if (warmupNoReset != null) {
            config.warmupNoReset = warmupNoReset.booleanValue();
        }
        Float warmupShootDelayTransfer = ini.getFloat(section, "warmupShootDelayTransfer", null);
        if (warmupShootDelayTransfer != null) {
            config.warmupShootDelayTransfer = warmupShootDelayTransfer.floatValue();
        }

        // 阶段 6：后座与能量
        config.p = ini.getFloat(section, "recoilOffset", Float.valueOf(config.p)).floatValue();
        config.q = ini.getFloat(section, "recoilOutTime", Float.valueOf(config.q)).floatValue();
        config.r = ini.getTime(section, "recoilReturnTime", Float.valueOf(config.r)).floatValue();
        Float energyUsage = ini.getFloat(section, "energyUsage", null);
        if (energyUsage != null) {
            config.u = energyUsage.floatValue();
        }
        config.unloadUnitsAndGiveAttackOrderCount = ini.getInt(
                section, "unloadUpToXUnitsAndGiveAttackOrder",
                Integer.valueOf(config.unloadUnitsAndGiveAttackOrderCount)).intValue();

        // 阶段 7：资源消耗
        UnitPrice price = UnitPrice.parsePriceFromIni(unitConfig, ini, section, "resourceUsage", true);
        if (price != null && price.hasAnyConfig()) {
            config.resourceUsage = price;
            unitConfig.a(price);
        }

        // 阶段 8：挂接父炮塔
        String attachedToName = ini.getString(section, "attachedTo", null);
        if (attachedToName != null) {
            config.parentTurret = unitConfig.findProjectileConfigByName(attachedToName);
            if (config.parentTurret == null) {
                throw new RuntimeException("[" + section + "] Could not find attachedTo turret target:" + attachedToName);
            }
            if (config.parentTurret == config) {
                throw new RuntimeException("Turret cannot be attachedTo self");
            }
            unitConfig.hasAttachedTurrets = true;
        }

        // 阶段 9：待机朝向（未显式配置反向角时按是否挂接推导）
        Float idleDir = ini.getFloat(section, "idleDir", null);
        if (idleDir != null) {
            config.idleDir = idleDir.floatValue();
        }
        Float idleDirReversing = ini.getFloat(section, "idleDirReversing", null);
        if (idleDirReversing != null) {
            config.idleDirReversing = idleDirReversing.floatValue();
            config.hasIdleDirReversing = true;
        } else if (!config.hasIdleDirReversing) {
            if (config.parentTurret != null) {
                config.idleDirReversing = 0.0f;
            } else {
                config.idleDirReversing = config.idleDir + 180.0f;
            }
        }

        // 阶段 10：开火开关（canShoot / canAttack 同义，禁止同时出现）
        Boolean canShoot = ini.getBoolean(section, "canShoot", null);
        Boolean canAttack = ini.getBoolean(section, "canAttack", null);
        if (canShoot != null && canAttack != null) {
            throw new RuntimeException("[" + section + "] Cannot use canShoot and canAttack at the same time, they have the same meaning");
        }
        if (canShoot != null) {
            config.canShoot = canShoot.booleanValue();
        } else if (canAttack != null) {
            config.canShoot = canAttack.booleanValue();
        }

        // 阶段 11：音效与火焰/光效
        config.shootSound = SoundList.parse(unitConfig, ini.getString(section, "shoot_sound", null), config.shootSound);
        Float shootSoundVolume = ini.getFloat(section, "shoot_sound_vol", null);
        if (shootSoundVolume != null) {
            config.shootSound.setVolume(shootSoundVolume.floatValue());
        }
        config.shootFlameEffect = unitConfig.addConfigExtension(ini.getString(section, "shoot_flame", null), config.shootFlameEffect);
        config.shootLightColor = ini.getColorAsInt(section, "shoot_light", config.shootLightColor);
        config.warmupStartEffect = unitConfig.addConfigExtension(ini.getString(section, "warmupStartEffect", null), config.warmupStartEffect);

        // 阶段 12：奴仆模式（必须已挂接父炮塔）
        config.isSlave = ini.getBoolean(section, "slave", Boolean.valueOf(config.isSlave)).booleanValue();
        if (config.isSlave) {
            if (config.parentTurret == null) {
                throw new RuntimeException("Turret cannot be a slave without being 'attachedTo' to another turret");
            }
            config.childTurret = config.parentTurret;
        }

        // 阶段 13：目标类型条件
        config.invisibilityCondition = ini.getLogicBoolean(unitConfig, section, "invisible", config.invisibilityCondition);
        config.canAttackFlyingUnits = ini.getLogicBoolean(unitConfig, section, "canAttackFlyingUnits", config.canAttackFlyingUnits);
        config.canAttackLandUnits = ini.getLogicBoolean(unitConfig, section, "canAttackLandUnits", config.canAttackLandUnits);
        config.canAttackUnderwaterUnits = ini.getLogicBoolean(unitConfig, section, "canAttackUnderwaterUnits", config.canAttackUnderwaterUnits);
        config.canAttackNotTouchingWaterUnits = ini.getLogicBoolean(unitConfig, section, "canAttackNotTouchingWaterUnits", config.canAttackNotTouchingWaterUnits);
        config.canAttackCondition = ini.getLogicBoolean(unitConfig, section, "canAttackCondition", config.canAttackCondition);
        config.canOnlyAttackUnitsWithTags = ini.getAnimationSet(unitConfig, section, "canOnlyAttackUnitsWithTags", config.canOnlyAttackUnitsWithTags);
        config.canOnlyAttackUnitsWithoutTags = ini.getAnimationSet(unitConfig, section, "canOnlyAttackUnitsWithoutTags", config.canOnlyAttackUnitsWithoutTags);

        // 阶段 14：主弹种（"0" 在只有 1 个模板时视为默认弹的兼容写法）
        String projectileName = ini.getString(section, "projectile", null);
        if (projectileName != null) {
            CustomProjectileTemplate projectileTemplate = unitConfig.findProjectileTemplateByName(projectileName);
            if (projectileTemplate == null) {
                if ("0".equals(projectileName) && unitConfig.projectileTemplates.size() == 1
                        && unitConfig.findProjectileTemplateByName("1") != null) {
                    config.projectileId = 0;
                } else {
                    throw new RuntimeException("[" + section + "] Could not find projectile with name:" + projectileName);
                }
            } else {
                config.projectileId = projectileTemplate.projectileId;
            }
        }

        // 阶段 15：备用弹种（必须同时提供启用条件）
        String altProjectileName = ini.getString(section, "altProjectile", null);
        if (altProjectileName != null) {
            CustomProjectileTemplate altProjectileTemplate = unitConfig.findProjectileTemplateByName(altProjectileName);
            if (altProjectileTemplate == null) {
                throw new RuntimeException("[" + section + "]altProjectile: Could not find projectile with name:" + altProjectileName);
            }
            config.altProjectileId = altProjectileTemplate.projectileId;
        }
        config.altProjectileCondition = ini.getLogicBoolean(unitConfig, section, "altProjectileCondition", config.altProjectileCondition);
        if (config.altProjectileId >= 0 && config.altProjectileCondition == null) {
            throw new RuntimeException("[" + section + "]altProjectileCondition is required with altProjectile");
        }

        // 阶段 16：转向与炮管几何
        config.canAttackMaxAngle = ini.getFloat(section, "canAttackMaxAngle", Float.valueOf(config.canAttackMaxAngle)).floatValue();
        config.turnSpeed = ini.getFloat(section, "turnSpeed", config.turnSpeed);
        config.turnSpeedAcceleration = ini.getFloat(section, "turnSpeedAcceleration", Float.valueOf(config.turnSpeedAcceleration)).floatValue();
        config.turnSpeedDeceleration = ini.getFloat(section, "turnSpeedDeceleration", Float.valueOf(config.turnSpeedDeceleration)).floatValue();

        Float barrelY = ini.getFloat(section, "barrelY", null);
        Float turretSize = ini.getFloat(section, "size", null);
        if (barrelY != null && turretSize != null) {
            throw new RuntimeException("Turret [" + section + "]: barrelY and size can not both be used at the same time as they have the same meaning");
        }
        if (barrelY != null) {
            config.barrelY = barrelY.floatValue();
        }
        if (turretSize != null) {
            config.barrelY = turretSize.floatValue();
        }
        config.barrelX = ini.getFloat(section, "barrelX", Float.valueOf(config.barrelX)).floatValue();
        config.barrelOffsetXOnOddShots = ini.getFloat(section, "barrelOffsetX_onOddShots", Float.valueOf(config.barrelOffsetXOnOddShots)).floatValue();
        config.barrelHeight = ini.getFloat(section, "barrelHeight", Float.valueOf(config.barrelHeight)).floatValue();

        // 阶段 17：射界与射程（派生平方值）
        config.limitingRange = ini.getFloat(section, "limitingRange", Float.valueOf(config.limitingRange)).floatValue();
        config.limitingAngle = ini.getFloat(section, "limitingAngle", Float.valueOf(config.limitingAngle)).floatValue();
        config.limitingMinRange = ini.getFloat(section, "limitingMinRange", Float.valueOf(config.limitingMinRange)).floatValue();
        config.aimOffsetSpread = ini.getFloat(section, "aimOffsetSpread", Float.valueOf(config.aimOffsetSpread)).floatValue();

        if (config.limitingAngle >= 0.0f) {
            unitConfig.hasTurretWithLimitingAngle = true;
        }
        if (config.limitingRange < 99999.0f) {
            config.effectiveRange = config.limitingRange;
        } else {
            config.effectiveRange = unitConfig.unitStats.maxAttackRange;
        }
        config.effectiveRangeSquared = config.effectiveRange * config.effectiveRange;
        if (config.limitingMinRange > 0.0f) {
            config.limitingMinRangeSquared = config.limitingMinRange * config.limitingMinRange;
        } else {
            config.limitingMinRangeSquared = -1.0f;
        }

        // 阶段 18：射程指示与激光防御
        config.showRangeUIGuide = ini.getBoolean(section, "showRangeUIGuide", null);
        config.laserDefenceEnergyUse = ini.getFloat(section, "laserDefenceEnergyUse", config.laserDefenceEnergyUse);
        if (config.laserDefenceEnergyUse != null) {
            unitConfig.hasLaserDefenceTurret = true;
            unitConfig.a(ProjectileInterceptorHook.a);
        }

        // 阶段 19：拦截来袭弹药（三个范围参数只在启用拦截时读取）
        config.interceptProjectilesWithTags = AnimationTag.a(
                ini.getString(section, "interceptProjectiles_withTags", null), config.interceptProjectilesWithTags);
        if (config.interceptProjectilesWithTags != null) {
            unitConfig.hasProjectileInterceptorTurret = true;
            unitConfig.a(ProjectileInterceptorHook.a);
            config.interceptProjectilesAndTargetingGroundUnderDistance = ini.getFloat(
                    section, "interceptProjectiles_andTargetingGroundUnderDistance",
                    Float.valueOf(config.interceptProjectilesAndTargetingGroundUnderDistance)).floatValue();
            config.interceptProjectilesAndUnderDistance = ini.getFloat(
                    section, "interceptProjectiles_andUnderDistance",
                    Float.valueOf(config.interceptProjectilesAndUnderDistance)).floatValue();
            config.interceptProjectilesAndOverHeight = ini.getFloat(
                    section, "interceptProjectiles_andOverHeight",
                    Float.valueOf(config.interceptProjectilesAndOverHeight)).floatValue();
        }

        // 阶段 20：待机动画
        config.shouldResetTurret = ini.getBoolean(section, "shouldResetTurret", Boolean.valueOf(config.shouldResetTurret)).booleanValue();
        config.idleSpin = ini.getFloat(section, "idleSpin", Float.valueOf(config.idleSpin)).floatValue();
        config.idleSweepAngle = ini.getFloat(section, "idleSweepAngle", Float.valueOf(config.idleSweepAngle)).floatValue();
        config.idleSweepDelay = ini.getFloat(section, "idleSweepDelay", Float.valueOf(config.idleSweepDelay)).floatValue();
        config.idleSweepSpeed = ini.getFloat(section, "idleSweepSpeed", Float.valueOf(config.idleSweepSpeed)).floatValue();
        config.idleSweepCondition = ini.getLogicBoolean(unitConfig, section, "idleSweepCondition", config.idleSweepCondition);
        // 恒真条件等价于"无条件"，存 null 以减少运行时求值
        config.idleSweepCondition = LogicBoolean.convertAlwaysTrueToNull(config.idleSweepCondition);

        config.idleSweepAddRandomDelay = ini.getFloat(section, "idleSweepAddRandomDelay", Float.valueOf(config.idleSweepAddRandomDelay)).floatValue();
        if (config.idleSweepAddRandomDelay < 0.0f) {
            // 未配置时按扫视间隔选一个合理抖动幅度
            float defaultRandomDelay = 1.0f;
            if (config.idleSweepDelay > 200.0f) {
                defaultRandomDelay = 20.0f;
            } else if (config.idleSweepDelay > 50.0f) {
                defaultRandomDelay = 5.0f;
            }
            config.idleSweepAddRandomDelay = defaultRandomDelay;
        }
        config.idleSweepAddRandomAngle = ini.getFloat(section, "idleSweepAddRandomAngle", Float.valueOf(config.idleSweepAddRandomAngle)).floatValue();
        if (config.idleSweepAddRandomAngle < 0.0f) {
            throw new RuntimeException("Turret [" + section + "]: idleSweepAddRandomAngle must be >= 0");
        }
        if (config.idleSweepAngle < 0.0f) {
            throw new RuntimeException("Turret [" + section + "]: idleSweepAngle must be >= 0");
        }
        config.clearTurretTargetAfterFiring = ini.getBoolean(
                section, "clearTurretTargetAfterFiring", Boolean.valueOf(config.clearTurretTargetAfterFiring)).booleanValue();

        // 阶段 21：开火副作用
        config.onShootPlayAnimation = unitConfig.loadCore(ini.getString(section, "onShoot_playAnimation", null), config.onShootPlayAnimation);
        config.onShootFreezeBodyMovementFor = ini.getTime(section, "onShoot_freezeBodyMovementFor", Float.valueOf(config.onShootFreezeBodyMovementFor)).floatValue();
        config.onShootTriggerActions = ini.getCustomUnitAction(unitConfig, section, "onShoot_triggerActions", config.onShootTriggerActions);

        if (ini.getBoolean(section, "isMainNanoTurret", Boolean.FALSE).booleanValue()) {
            unitConfig.mainNanoTurret = config;
        }

        // 阶段 22：贴图与队伍配色
        Texture turretImage = unitConfig.a(ini, section, "image");
        if (turretImage != null) {
            config.image = turretImage;
            boolean applyTeamColors = unitConfig.teamColorsOnTurret;
            Boolean imageApplyTeamColors = ini.getBoolean(section, "image_applyTeamColors", null);
            if (imageApplyTeamColors != null) {
                applyTeamColors = imageApplyTeamColors.booleanValue();
            }
            if (applyTeamColors) {
                config.teamColoredImages = unitConfig.a(config.image, unitConfig.teamColoringMode);
            } else {
                config.teamColoredImages = null;
            }
        }
        config.imageDrawOffsetX = ini.getFloat(section, "image_drawOffsetX", Float.valueOf(config.imageDrawOffsetX)).floatValue();
        config.imageDrawOffsetY = ini.getFloat(section, "image_drawOffsetY", Float.valueOf(config.imageDrawOffsetY)).floatValue();

        Texture chargeImage = unitConfig.a(ini, section, "chargeEffectImage");
        if (chargeImage != null) {
            config.chargeEffectImage = chargeImage;
            unitConfig.hasTurretChargeEffectImage = true;
        }

        // 阶段 23：弹种存在性校验
        if (unitConfig.projectileTemplatesById[config.projectileId] == null) {
            throw new RuntimeException("Turret [" + section + "]: cannot find linked projectile:" + config.projectileId);
        }
        if (config.altProjectileId >= 0 && unitConfig.projectileTemplatesById[config.altProjectileId] == null) {
            throw new RuntimeException("Turret [" + section + "]altProjectile: cannot find linked projectile");
        }

        // 阶段 24：归一化恒真条件，并汇总"是否有攻击限制"
        config.canAttackFlyingUnits = LogicBoolean.convertAlwaysTrueToNull(config.canAttackFlyingUnits);
        config.canAttackLandUnits = LogicBoolean.convertAlwaysTrueToNull(config.canAttackLandUnits);
        config.canAttackUnderwaterUnits = LogicBoolean.convertAlwaysTrueToNull(config.canAttackUnderwaterUnits);
        config.canAttackNotTouchingWaterUnits = LogicBoolean.convertAlwaysTrueToNull(config.canAttackNotTouchingWaterUnits);
        config.canAttackCondition = LogicBoolean.convertAlwaysTrueToNull(config.canAttackCondition);

        if (config.limitingAngle != -1.0f
                || config.canAttackFlyingUnits != null
                || config.canAttackLandUnits != null
                || config.canAttackUnderwaterUnits != null
                || config.canAttackNotTouchingWaterUnits != null
                || config.canAttackCondition != null) {
            config.hasAttackRestrictions = true;
        }
        if (config.limitingRange < 99999.0f || config.limitingMinRange > 0.0f) {
            config.hasAttackRestrictions = true;
            config.hasRangeRestrictions = true;
        }
        if (config.canOnlyAttackUnitsWithTags != null || config.canOnlyAttackUnitsWithoutTags != null) {
            config.hasAttackRestrictions = true;
        }

        config.canRotate = true;
    }
}
