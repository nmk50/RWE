package com.corrodinggames.rts.game.units.air;

import com.corrodinggames.rts.R;
import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.Projectile;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.UnitMovementType;
import com.corrodinggames.rts.game.units.UnitTypeEnum;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.actions.NoneAction;
import com.corrodinggames.rts.game.units.land.MammothTank;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.audio.SoundEngine;
import com.corrodinggames.rts.gameFramework.effects.Effect;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.utility.GameViewUtils;
import com.corrodinggames.rts.gameFramework.utility.SlickToAndroidKeycodes;
import io.github.rwx.geometry.PointF;
import io.github.rwx.geometry.Rect;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.Paint;

import java.io.IOException;
import java.util.ArrayList;

/**
 * 两栖战机（amphibiousJet）：会飞，也能"潜"到水面下当船用。
 *
 * <p>核心状态机只有两个布尔：
 * <ul>
 *   <li>{@link #hasWaterEffect} —— 当前是否以"水面单位"形态运行（贴水飞行、被当作海军）；</li>
 *   <li>{@link #isSubmerged} —— 是否已处于水下（由 {@code posZ < -1} 判定，见 {@link #Q()}）。</li>
 * </ul>
 * 两者组合决定 {@link #getMovementType()}（WATER/AIR）、移动速度、转向速度以及
 * 能否打到飞行/水面/水下目标（见 {@code canAttack*Units} 一组）。
 *
 * <p>三个"机体"炮塔位（{@code getTechLevel() == 3}）：
 * <pre>
 *   index 0 / 1 —— 机翼两侧的可动吊舱（p1/p2 贴图，可各自转向）
 *   index 2     —— 机身本体（{@code getHullTurretIndex()} 返回的索引），不参与炮塔旋转
 * </pre>
 *
 * <p>字段名 {@code t}/{@code u}/{@code x}/{@code a..g}/{@code o}/{@code p}/{@code y}/{@code z}/{@code A}
 * 都是反编译短名且为 public/包级引用，保持不变。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.b.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/b/c.class */
public class AmphibiousJet extends AirUnit {

    // ==================== 一、飞行动画与状态 ====================

    /** 上下浮动相位（0..360 度），每帧推进，用于计算 {@code posZ} 的目标高度 */
    /* JADX INFO: renamed from: q */
    float bobPhase;

    /** 是否处于水面形态（true = 浮在水面/贴水飞，false = 已转入下潜形态） */
    /* JADX INFO: renamed from: r */
    boolean hasWaterEffect;

    /** 是否已经完成下潜（与 {@code Q()} 同步，用于避免重复播放入水特效） */
    /* JADX INFO: renamed from: s */
    boolean isSubmerged;

    /** 当前高度变化速度（每帧向目标高度逼近的系数上限） */
    float t;

    /** 入水/出水过渡进度 0..1（0 = 完全出水，1 = 完全入水），影响贴图偏移与姿态 */
    float u;

    /** 画"水面倒影/水花"时使用的半透明画笔（alpha 可动态调整） */
    /* JADX INFO: renamed from: v */
    protected Paint waterPaint;

    /** 炮塔位置计算的复用点，避免每帧 new */
    /* JADX INFO: renamed from: w */
    PointF tempPoint;

    /** 原版保留但未使用的矩形（保持字段布局不变） */
    Rect x;

    /** 死亡贴图 */
    static Texture a = null;

    /** 机身贴图（按队伍着色的原始图） */
    static Texture b = null;

    /** 阴影贴图 */
    static Texture c = null;

    /** 原版保留但未赋值的贴图槽（保持字段布局不变） */
    static Texture d = null;

    /** 机身贴图（按队伍色索引，10 种颜色） */
    static Texture[] e = new Texture[10];

    /** 左吊舱贴图（按队伍色） */
    static Texture[] f = new Texture[10];

    /** 右吊舱贴图（按队伍色） */
    static Texture[] g = new Texture[10];

    /** 右吊舱的"阴影/水面形态"贴图 */
    static Texture o = null;

    /** 左吊舱的"阴影/水面形态"贴图 */
    static Texture p = null;

    // ==================== 二、两个特殊动作（浮出水面 / 下潜） ====================

    /** 动作 151：Fly —— 从水面形态切回飞行（仅当还没切时可用） */
    public static final AbstractUnitAction y = new NoneAction(151) { // from class: com.corrodinggames.rts.game.units.b.c.1
        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public String getDescription() {
            return "-Surface unit.";
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: b */
        public String getDisplayName() {
            return "Fly";
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public boolean canAfford(BaseUnit baseUnit, boolean z2) {
            return !((AmphibiousJet) baseUnit).hasWaterEffect;
        }
    };

    /** 动作 152：Dive —— 切到水面形态并下潜（必须已在水面上方） */
    public static final AbstractUnitAction z = new NoneAction(152) { // from class: com.corrodinggames.rts.game.units.b.c.2
        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public String getDescription() {
            return "-Dive unit underwater.";
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: b */
        public String getDisplayName() {
            return "Dive";
        }

        @Override // com.corrodinggames.rts.game.units.actions.AbstractUnitAction
        /* JADX INFO: renamed from: a */
        public boolean canAfford(BaseUnit baseUnit, boolean z2) {
            return ((AmphibiousJet) baseUnit).hasWaterEffect && ((OrderableUnit) baseUnit).isOverWater();
        }
    };

    /** 单位可用动作列表（静态共享：Fly + Dive） */
    static ArrayList A = new ArrayList();

    static {
        A.add(y);
        A.add(z);
    }

    // ==================== 三、存档 ====================

    /** 只存"水面形态 + 两个动画计时器"，其余由基类处理 */
    @Override
    // com.corrodinggames.rts.game.units.air.AirUnit, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject, com.corrodinggames.rts.gameFramework.Serializable
    public void a(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeBoolean(this.hasWaterEffect);
        gameOutputStream.writeFloat(this.t);
        gameOutputStream.writeFloat(this.u);
        super.a(gameOutputStream);
    }

    /**
     * 读档：{@code isSubmerged} 由当前高度反推（{@code !Q()}），
     * 两个计时器是协议 21/22 才加的，老存档缺省为 0。
     */
    @Override
    // com.corrodinggames.rts.game.units.air.AirUnit, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.PositionedObject, com.corrodinggames.rts.gameFramework.GameObject
    public void a(GameInputStream gameInputStream) throws IOException {
        this.hasWaterEffect = gameInputStream.readBoolean();
        this.isSubmerged = !isSubmerged();
        if (gameInputStream.getProtocolVersion() >= 21) {
            this.t = gameInputStream.readFloat();
        }
        if (gameInputStream.getProtocolVersion() >= 22) {
            this.u = gameInputStream.readFloat();
        }
        syncAnimationFrame(); // 按 isSubmerged 恢复动画帧
        super.a(gameInputStream);
    }

    // ==================== 四、形态判定 ====================

    /** 是否已在水面之下（高度低于 -1 视为完全没入） */
    @Override // com.corrodinggames.rts.game.units.MovableUnit, com.corrodinggames.rts.game.units.BaseUnit
    public boolean isSubmerged() {
        return this.posZ < -1.0f;
    }

    /**
     * 是否"按水面单位处理"：处于下潜形态，或已经沉到水面以下。
     * 名字虽短，实际是 {@link #getMovementType()} 与速度/转向选择的开关。
     */
    public boolean isWaterMovementMode() {
        if (!this.hasWaterEffect || this.posZ < 0.0f) {
            return true;
        }
        return false;
    }

    /** 移动类型：被麻痹时强制 AIR（避免被当成船锁在原地），其余看 {@link #isWaterMovementMode()} */
    @Override // com.corrodinggames.rts.game.units.air.AirUnit, com.corrodinggames.rts.game.units.BaseUnit
    public UnitMovementType getMovementType() {
        if (this.isUnitParalyzed) {
            return UnitMovementType.AIR;
        }
        if (isWaterMovementMode()) {
            return UnitMovementType.WATER;
        }
        return UnitMovementType.AIR;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: f, reason: merged with bridge method [inline-methods] */
    public UnitTypeEnum getUnitType() {
        return UnitTypeEnum.amphibiousJet;
    }

    // ==================== 五、静态资源加载 ====================

    /** 载入所有贴图（机身/阴影/死亡/两个吊舱 + 队伍色变体） */
    public static void loadTextures() {
        GameEngine gameEngine = GameEngine.getInstance();
        b = gameEngine.renderGraphicsEngine.a(R.drawable.amphibious_jet);
        c = gameEngine.renderGraphicsEngine.a(R.drawable.amphibious_jet_shadow);
        a = gameEngine.renderGraphicsEngine.a(R.drawable.amphibious_jet_dead);
        e = PlayerTeam.getTeamColorTextures(b);
        Texture p1 = gameEngine.renderGraphicsEngine.a(R.drawable.amphibious_jet_p1);
        Texture p2 = gameEngine.renderGraphicsEngine.a(R.drawable.amphibious_jet_p2);
        f = PlayerTeam.getTeamColorTextures(p1);
        g = PlayerTeam.getTeamColorTextures(p2);
        o = getUnitTextureSize(p1);
        p = getUnitTextureSize(p2);
    }

    // ==================== 六、渲染 ====================

    /** 阴影：先让基类画普通阴影，再额外画一层水面倒影（{@link #drawPods(boolean)} 传 true） */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: aQ */
    public boolean drawShadow() {
        if (super.drawShadow()) {
            drawPods(true);
            return true;
        }
        return false;
    }

    /**
     * 每帧绘制：基类画完机体后，再为每个"可动炮塔位"补画旋转的吊舱
     * （{@code movementLevels[i].speed} 是该炮塔的转动速度，0 表示该位不动）。
     *
     * <p>这里用 {@code MammothTank.e} 这张通用"炮塔连接处"小贴图画旋转基座。
     */
    @Override
    // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    public boolean c(float deltaMs) {
        if (!super.c(deltaMs)) {
            return false;
        }
        if (this.isDead) {
            return true;
        }
        drawPods(false); // 画两个吊舱
        if (!this.isDead) {
            for (int turretIndex = 0; turretIndex < getTechLevel(); turretIndex++) {
                if (turretIndex != getHullTurretIndex()) {
                    float turnSpeed = this.movementLevels[turretIndex].speed / getTurretWarmup(turretIndex);
                    if (turnSpeed != 0.0f) {
                        GameEngine gameEngine = GameEngine.getInstance();
                        PointF turretPoint = getTurretAimPoint(turretIndex);
                        gameEngine.renderGraphicsEngine.i();
                        gameEngine.renderGraphicsEngine.b(turretPoint.x - gameEngine.viewpointXSnapped,
                                (turretPoint.y - gameEngine.viewpointYSnapped) - this.posZ);
                        gameEngine.renderGraphicsEngine.a(turnSpeed * 0.7f, turnSpeed * 0.7f);
                        gameEngine.renderGraphicsEngine.a(MammothTank.e, 0.0f, 0.0f, (Paint) null);
                        gameEngine.renderGraphicsEngine.j();
                    }
                }
            }
            return true;
        }
        return true;
    }

    /**
     * 画两个侧吊舱。
     *
     * @param waterForm true 时画"水面/阴影形态"（半透明白色 + 不带高度偏移），
     *                  否则画正常的队伍色吊舱并做 {@code posZ} 高度偏移。
     *
     * <p>两次循环的旋转偏移都是 {@code +0.0f / -0.0f}（原版留的对称偏移位，实际不生效），
     * 保留以维持绘制顺序与浮点结果完全一致。
     */
    public void drawPods(boolean waterForm) {
        Paint paint;
        Texture texture;
        float renderAngle;
        GameEngine gameEngine = GameEngine.getInstance();
        if (!waterForm) {
            paint = getRenderPaint();
        } else {
            this.waterPaint.a(50, 255, 255, 255); // 半透明白
            paint = this.waterPaint;
        }
        for (int podIndex = 0; podIndex <= 1; podIndex++) {
            PointF podPoint = getPodPosition(podIndex, waterForm);
            float screenX = podPoint.x - gameEngine.viewpointXSnapped;
            float screenY = podPoint.y - gameEngine.viewpointYSnapped;
            float bodyAngle = getRenderRotation(false) - 90.0f;
            if (!waterForm) {
                screenY -= this.posZ;
            }
            if (podIndex == 0) {
                if (waterForm) {
                    texture = p;
                } else {
                    texture = g[this.team.getTeamColorIndex()];
                }
                renderAngle = bodyAngle + 0.0f;
            } else {
                if (waterForm) {
                    texture = o;
                } else {
                    texture = f[this.team.getTeamColorIndex()];
                }
                renderAngle = bodyAngle - 0.0f;
            }
            gameEngine.renderGraphicsEngine.a(texture, screenX, screenY, renderAngle, paint);
        }
    }

    /** 三个炮塔位（左右吊舱 + 机身） */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: bl */
    public int getTechLevel() {
        return 3;
    }

    /**
     * 炮口位置：机身位直接交给基类，吊舱位在吊舱中心再沿朝向前推 5 像素。
     */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public PointF getTurretMuzzlePosition(int turretIndex) {
        if (turretIndex == getHullTurretIndex()) {
            return super.getTurretMuzzlePosition(turretIndex);
        }
        float bodyAngle = getRenderRotation(false) - 90.0f;
        PointF podPoint = getPodPosition(turretIndex, false);
        float podX = podPoint.x;
        float podY = podPoint.y;
        tempPointF3.a(podX + (Utility.fastCos(bodyAngle) * 5.0f), podY + (Utility.fastSin(bodyAngle) * 5.0f));
        return tempPointF3;
    }

    /**
     * 计算吊舱中心位置。
     *
     * <p>入水进度 {@link #u} 会同时缩短"机身到吊舱"和"机身外扩"的距离
     * （{@code 7 - 5u} 与 {@code 12 - 5u'}），视觉上就是落水时两个吊舱向机身收拢。
     * 两个吊舱的方位差是固定的 ±90°（{@code KEYCODE_STB_INPUT × i}）。
     *
     * @throws RuntimeException 传 {@code getHullTurretIndex()}（机身位）时抛错 —— 机身没有吊舱坐标
     */
    public PointF getPodPosition(int podIndex, boolean waterForm) {
        float bodyAngle = getRenderRotation(false) - 90.0f;
        if (podIndex == getHullTurretIndex()) {
            throw new RuntimeException("index==2 is for base");
        }
        float baseX = this.posX;
        float baseY = this.posY;
        float retract1 = Utility.clampTo255(this.u * 4.0f, 0.0f, 1.0f);
        float retract2 = Utility.clampTo255((this.u * 2.0f) - 1.0f, 0.0f, 1.0f);
        float shoulderX = baseX + (Utility.fastCos(bodyAngle) * (7.0f - (5.0f * retract1)));
        float shoulderY = baseY + (Utility.fastSin(bodyAngle) * (7.0f - (5.0f * retract1)));
        float podAngle = (-90) + (SlickToAndroidKeycodes.AndroidCodes.KEYCODE_STB_INPUT * podIndex);
        this.tempPoint.a(
                shoulderX + (Utility.fastCos(bodyAngle + podAngle) * (12.0f - (5.0f * retract2))),
                shoulderY + (Utility.fastSin(bodyAngle + podAngle) * (12.0f - (5.0f * retract2))));
        return this.tempPoint;
    }

    /** 机体贴图：死亡用残骸图，否则按队伍色 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public Texture getBaseTexture() {
        if (this.isDead) {
            return a;
        }
        return e[this.team.getTeamColorIndex()];
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public Texture getShadowTexture() {
        return c;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public Texture getTurretTexture(int turretIndex) {
        return d;
    }

    // ==================== 七、构造与死亡 ====================

    public AmphibiousJet(boolean z2) {
        super(z2);
        this.hasWaterEffect = true;
        this.isSubmerged = true;
        this.t = 0.0f;
        this.u = 0.0f;
        this.waterPaint = new GamePaint();
        this.tempPoint = new PointF();
        this.x = new Rect();
        b(b); // 初始化贴图/碰撞框
        this.radius = 12.0f;
        this.displayRadius = this.radius + 1.0f;
        this.maxHealth = 530.0f;
        this.currentHealth = this.maxHealth;
        this.baseTexture = b;
        this.shadowTexture = c;
        this.posZ = 0.0f;
        S(5);
    }

    /** 死亡：小爆炸 + 换残骸贴图 + 关掉存活标志（返回 true 表示已处理） */
    @Override // com.corrodinggames.rts.game.units.air.AirUnit, com.corrodinggames.rts.game.units.BaseUnit
    public boolean onDeath() {
        GameEngine.getInstance().effectManager.createSmallExplosion(this.posX, this.posY, this.posZ);
        this.baseTexture = a;
        S(0);
        this.isAlive = false;
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.MovableUnit, com.corrodinggames.rts.game.units.BaseUnit
    public boolean isFlying() {
        return !isWaterMovementMode();
    }

    /** 按 {@link #isSubmerged} 选择动画：水上 1 帧、水下/沉没 5 帧 */
    public void syncAnimationFrame() {
        if (!this.isSubmerged) {
            S(1);
        } else {
            S(5);
        }
    }

    // ==================== 八、每帧更新（高度 / 入水过渡 / 形态切换） ====================

    /**
     * 高度与形态状态机：
     * <ol>
     *   <li>{@code bobPhase} 每帧 +2°（回绕到 0..360），水面形态下用它算上下浮动目标高度；
     *       飞行形态固定压到 -8（略低于 0，视觉上"贴着地面飞"）；</li>
     *   <li>{@link #u} 用 0.018/帧 的速度在 0（出水）与 1（入水）之间过渡；</li>
     *   <li>{@link #t} 是接近目标高度的速度：离得远就用大值 0.6（潜水时 0.1），
     *       离得近就降到 0.07 做微调；</li>
     *   <li>形态切换：已潜但浮出水面 → 自动出水；未潜但沉下去 → 自动入水；
     *       每次切换都放一道红色激光 + 一圈 8 个烟雾（每 45° 一个）。</li>
     * </ol>
     *
     * <p>注意 {@code Utility.distanceSq(a, b, step)} 在这份代码里是"朝目标逼近的插值"函数
     * （名字是历史遗留的反编译结果），不是几何距离。
     */
    @Override
    // com.corrodinggames.rts.game.units.air.AirUnit, com.corrodinggames.rts.game.units.OrderableUnit, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void update(float deltaMs) {
        float targetZ;
        super.update(deltaMs);
        if (!isAlive() || this.isDead) {
            return;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        this.bobPhase += 2.0f * deltaMs;
        if (this.bobPhase > 360.0f) {
            this.bobPhase -= 360.0f;
        }
        if (this.hasWaterEffect) {
            targetZ = 20.0f + (Utility.fastSin(this.bobPhase) * 1.5f);
        } else {
            targetZ = -8.0f;
        }
        // 入水进度：已潜且在水面下 → 趋向 0（出水形态）；否则趋向 1（入水形态）
        if (this.hasWaterEffect && !isSubmerged()) {
            this.u = Utility.distanceSq(this.u, 0.0f, 0.018f * deltaMs);
        } else {
            this.u = Utility.distanceSq(this.u, 1.0f, 0.018f * deltaMs);
        }
        if (Utility.abs(this.posZ - targetZ) > 3.0f) {
            float approachSpeed = 0.6f;
            if (isSubmerged()) {
                approachSpeed = 0.6f / 6.0f; // 水下时升降更慢
            }
            this.t = Utility.clamp(this.t, approachSpeed);
            this.t = Utility.distanceSq(this.t, approachSpeed, 0.006f * deltaMs);
        } else {
            this.t = Utility.distanceSq(this.t, 0.07f, 0.006f * deltaMs);
        }
        this.posZ = Utility.distanceSq(this.posZ, targetZ, this.t * deltaMs);

        boolean formChanged = false;
        if (this.isSubmerged && isSubmerged()) {
            if (!isOverWater()) {
                this.hasWaterEffect = true; // 不在水上：强制回到水面形态（防止卡在水下）
            } else {
                this.isSubmerged = false;
                syncAnimationFrame();
                formChanged = true;
            }
        }
        if (!this.isSubmerged && !isSubmerged()) {
            this.isSubmerged = true;
            syncAnimationFrame();
            formChanged = true;
        }
        if (formChanged) {
            gameEngine.effectManager.createRedLaserEffect(this.posX, this.posY, 0.0f, 0, 0.0f, 0.0f);
            for (int angleOffset = -180; angleOffset < 180; angleOffset += 45) {
                float smokeAngle = this.rotationSpeed + angleOffset;
                Effect smoke = gameEngine.effectManager.createSmokeEffect(
                        (float) (((double) this.posX) + (Math.cos(Math.toRadians(smokeAngle)) * (-5.0d))),
                        (float) (((double) this.posY) + (Math.sin(Math.toRadians(smokeAngle)) * (-5.0d))),
                        0.0f, smokeAngle);
                if (smoke != null) {
                    smoke.drawLayer = (short) 2;
                    smoke.fadeOut = true;
                    smoke.fadeDuration = 7.0f;
                }
            }
        }
    }

    // ==================== 九、战斗参数 ====================

    /** 单发伤害：机身位 0，吊舱位 45 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public float getDamage(int turretIndex) {
        if (turretIndex == getHullTurretIndex()) {
            return 0.0f;
        }
        return 45.0f;
    }

    /**
     * 开火：从吊舱位置发射一发"瞬中"小爆炸弹（isInstantHit），
     * 带轻微对建筑减伤（0.5）与 0.1 溅射，并在命中点补一道光照与音效。
     */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public void fireProjectile(BaseUnit baseUnit, int turretIndex) {
        if (turretIndex == getHullTurretIndex()) {
            return;
        }
        PointF muzzle = getTurretAimPoint(turretIndex);
        Projectile projectile = Projectile.a(this, muzzle.x, muzzle.y, this.posZ, turretIndex);
        projectile.color = ArgbColor.a(255, 247, SlickToAndroidKeycodes.AndroidCodes.KEYCODE_EISU, 129);
        projectile.damage = getDamage(turretIndex);
        projectile.targetUnit = baseUnit;
        projectile.lifeTimer = 10.0f;
        projectile.speed = 4.0f;
        projectile.renderScale = 2.0f;
        projectile.isSmallExplosion = false;
        projectile.isInstantHit = true;
        projectile.renderJitter = true;
        projectile.damageToBuildings = 0.5f;
        projectile.targetDamageMultiplier = 1.0f;
        projectile.splashDamageMultiplier = 0.1f;
        GameEngine gameEngine = GameEngine.getInstance();
        gameEngine.effectManager.createLightEffect(muzzle.x, muzzle.y, this.posZ, -1118482);
        gameEngine.soundEngine.playSound(SoundEngine.lightingBurstSound, 0.2f, this.posX, this.posY);
    }

    /** 射程：水面形态 100，飞行形态 170 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public float getAttackRange() {
        if (isWaterMovementMode()) {
            return 100.0f;
        }
        return 170.0f;
    }

    /** 索敌半径 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public float getAttackDelay(int turretIndex) {
        return 110.0f;
    }

    /** 炮塔转速（机身位与吊舱位共用）：25 + 10×index */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public float getTurretWarmup(int turretIndex) {
        return 25 + (turretIndex * 10);
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public float getTurretWarmupCooldownRate(int turretIndex) {
        return 0.2f;
    }

    /** 移动速度：未下潜 1.4，已下潜 0.4 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: z */
    public float getMoveSpeed() {
        if (!isSubmerged()) {
            return 1.4f;
        }
        return 0.4f;
    }

    /** 最大转向速度：未下潜 3.8，已下潜 1.5 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: A */
    public float getMaxTurnSpeed() {
        if (!isSubmerged()) {
            return 3.8f;
        }
        return 1.5f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public float getTurnAcceleration() {
        return 0.3f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public float getTurretTurnSpeed(int turretIndex) {
        return 4.0f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public float getTurretTurnSpeedAcceleration(int turretIndex) {
        return 0.35f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public float getTurretTurnSpeedDeceleration(int turretIndex) {
        return 0.38f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public boolean isFixedFiring() {
        return false;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: C */
    public float getMoveAccelerationSpeed() {
        return 0.03f;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public float getMoveDecelerationSpeed() {
        return 0.1f;
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: l */
    public boolean canAttack() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: bi */
    public boolean isSlidingMovement() {
        return true;
    }

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: bj */
    public boolean isIgnoreMoveOrders() {
        return true;
    }

    /**
     * 转向：没有攻击目标时走基类（正常转向）；
     * 有目标时把增量直接累加进 {@code rotationSpeed} —— 也就是"螺旋桨/机身持续旋转"的观感，
     * 原版行为，保留。
     */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: i */
    public void addRotation(float angleDelta) {
        if (!hasAttackTarget()) {
            super.addRotation(angleDelta);
            return;
        }
        this.rotationSpeed += angleDelta;
        if (this.rotationSpeed > 180.0f) {
            this.rotationSpeed -= 360.0f;
        }
        if (this.rotationSpeed < -180.0f) {
            this.rotationSpeed += 360.0f;
        }
    }

    /** 机身（本体）炮塔索引：0/1 是吊舱，2 是机身 */
    public int getHullTurretIndex() {
        return 2;
    }

    /** 渲染朝向取机身炮塔的目标角（+90 抵消贴图朝向） */
    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: d */
    public float getRenderRotation(boolean z2) {
        return this.movementLevels[getHullTurretIndex()].targetX + 90.0f;
    }

    // ==================== 十、目标类型限制 ====================

    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    public boolean canAttackTargetsNotTouchingWater() {
        if (!isSubmerged()) {
            return true;
        }
        return false;
    }

    /** 只有潜到水下才能打潜艇 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: ae */
    public boolean canAttackSubmergedUnits() {
        if (!isSubmerged()) {
            return false;
        }
        return true;
    }

    /** 只有飞到空中才能打飞机 */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: af */
    public boolean canAttackFlyingUnits() {
        if (!isSubmerged()) {
            return true;
        }
        return false;
    }

    /** 水面目标两种形态都能打（两个分支都返回 true，原版如此） */
    @Override // com.corrodinggames.rts.game.units.OrderableUnit
    /* JADX INFO: renamed from: ag */
    public boolean canAttackSurfaceUnits() {
        if (!isSubmerged()) {
            return true;
        }
        return true;
    }

    // ==================== 十一、动作 ====================

    /** Fly（y）→ 浮出水面；Dive（z）→ 转入下潜形态（置 {@code hasWaterEffect=false}） */
    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: a */
    public void performUnitAction(AbstractUnitAction abstractUnitAction, boolean z2) {
        if (abstractUnitAction == y) {
            this.hasWaterEffect = true;
        }
        if (abstractUnitAction == z) {
            this.hasWaterEffect = false;
        }
    }

    @Override // com.corrodinggames.rts.game.units.BaseUnit
    /* JADX INFO: renamed from: N */
    public ArrayList getAvailableActions() {
        return A;
    }

    /** 每帧位置更新后同步给视野系统（用当前射程作为视野半径参考） */
    @Override // com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.GameObject
    public void e(float deltaMs) {
        super.e(deltaMs);
        GameViewUtils.drawRangeCircle(this, getAttackRange());
    }
}
