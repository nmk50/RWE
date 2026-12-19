package com.corrodinggames.rts.gameFramework;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.units.*;
import com.corrodinggames.rts.game.units.actions.AbstractUnitAction;
import com.corrodinggames.rts.game.units.actions.ActionId;
import com.corrodinggames.rts.game.units.actions.PingMapAction;
import com.corrodinggames.rts.game.units.buildings.FactoryQueueInterface;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.network.NetworkEngine;
import com.corrodinggames.rts.gameFramework.network.LagHidingManager;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import io.github.rwx.geometry.PointF;
import io.github.rwx.mod.registry.TeamActionRegistry;

import java.io.IOException;
import java.util.AbstractList;
import java.util.Iterator;

/**
 * 一条指令（玩家点击 / AI 决策 / 网络同步 / 系统命令）的统一载体。
 *
 * <p>生命周期：
 * <pre>
 *   构建：Command c = commandController.newCommandForTeam(team);
 *         c.addUnitToCommand(unit); c.setMoveTarget(x, y);  // 或 setAttackTarget / setBuildTarget …
 *   预处理：precomputeCommandTargets()   —— 仅 move/attackMove/attack 需要，为每个单位预算路径
 *   联网：  prepareForNetworkTransfer()  —— 把单位对象压成 objectId 列表，只传 id
 *   执行：  executeCommand()             —— 落地为单位的航点/动作/攻击模式
 * </pre>
 *
 * <p>三种指令形态：
 * <ul>
 *   <li><b>航点类</b>（{@code unitCommand != null}）：移动/攻击移动/攻击/建造/修理/守卫/巡逻/回收/装载。
 *       会按 {@code isInstantCommand}、{@code isQueued}、{@code isHighPriority} 决定如何插队或覆盖已有航点；</li>
 *   <li><b>动作类</b>（{@code actionId} 被指定）：地形改造、地图标记、mod 自定义动作等；</li>
 *   <li><b>系统类</b>（{@code isSystemAction}）：改游戏速度、投降、重同步、刷单位、mod 队伍动作。</li>
 * </ul>
 *
 * <p>任何跨端传输的字段都靠 {@link #serializeCommand} / {@link #deserializeCommand}，
 * 读侧按 {@code protocolVersion} 分段读取 → 老版本存档/录像仍可解析。
 */
/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.e */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/e.class */
public class Command {

    // ==================== 一、字段 ====================

    /** 是否来自录像回放（回放中只有这类指令允许执行） */
    /* JADX INFO: renamed from: a */
    public boolean isReplayCommand;

    /** 构建时的调用栈（仅调试/反作弊用） */
    /* JADX INFO: renamed from: b */
    public String debugStackTrace;

    /** 计划在哪个 tick 执行（联机同步用） */
    /* JADX INFO: renamed from: c */
    public int scheduledTick;

    /** 创建时的 tick（调试用） */
    /* JADX INFO: renamed from: d */
    public int createdTick;

    /** 下达指令的队伍（决定谁能执行、选拔哪些单位） */
    /* JADX INFO: renamed from: i */
    public PlayerTeam team;

    /** 航点类指令的载荷；与 actionId 二选一 */
    /* JADX INFO: renamed from: j */
    public UnitCommand unitCommand;

    /** 动作目标点（地图标记、mod 动作、系统命令的坐标参数） */
    /* JADX INFO: renamed from: l */
    public PointF targetPoint;

    /** 动作目标单位 */
    /* JADX INFO: renamed from: m */
    public BaseUnit targetUnit;

    /** 攻击姿态（追击/坚守等），会写到所有受影响单位上 */
    /* JADX INFO: renamed from: n */
    public AttackMode attackMode;

    /** 工厂集结点（只影响 FactoryQueueInterface 类单位） */
    /* JADX INFO: renamed from: z */
    private PointF rallyPoint;

    /** 指令的真实发起者（联网时用于"玩家 X 试图控制不属于他的单位"检测） */
    /* JADX INFO: renamed from: p */
    public PlayerTeam sourceTeam;

    /** 允许控制哪些队伍的位掩码：bit(teamId) 置位 = 该队可被本指令控制 */
    /* JADX INFO: renamed from: q */
    public short allowedTeamMask;

    /** 系统命令标记（走 executeCommand 里的系统分支） */
    /* JADX INFO: renamed from: r */
    public boolean isSystemAction;

    /** 系统命令参数：游戏速度倍率 */
    /* JADX INFO: renamed from: s */
    public float gameSpeedChange;

    /** 系统命令参数：通用浮点（mod 队伍动作用作数值参数） */
    /* JADX INFO: renamed from: t */
    public float systemFloat;

    /** 系统命令类型：1/2 调试刷怪、5 直接生成单位、100 投降、200 快速重同步、mod 自定义 */
    /* JADX INFO: renamed from: u */
    public int systemActionType;

    /** mod 的"联机世界操作"载荷（系统命令版本 1 携带） */
    public io.github.rwx.map.multiplayer.LinkedWorldOperation linkedWorldOperation;

    /** 创建本指令的控制器（非静态回调，用于反查日志/限流器） */
    /* JADX INFO: renamed from: y */
    final /* synthetic */ CommandController commandController;

    // ==================== 二、行为开关 ====================

    /** 入队：不覆盖已有航点，而是追加到队尾 */
    /* JADX INFO: renamed from: e */
    public boolean isQueued = false;

    /** 立即指令：只移除"非建造/修理"的航点，保留生产类航点 */
    /* JADX INFO: renamed from: f */
    public boolean isInstantCommand = false;

    /** 执行动作时是否先停掉当前动作 */
    /* JADX INFO: renamed from: g */
    public boolean stopCurrentAction = false;

    /** 高优先级：若目标与最后一个航点近似相同，则替换掉那个航点而不是再追加一条 */
    /* JADX INFO: renamed from: h */
    public boolean isHighPriority = false;

    /** 动作 id；{@link AbstractUnitAction#NONE_ACTION_ID} 表示没有动作 */
    /* JADX INFO: renamed from: k */
    public ActionId actionId = AbstractUnitAction.NONE_ACTION_ID;

    /** 执行前清空所有航点与攻击目标 */
    /* JADX INFO: renamed from: o */
    public boolean clearExistingOrders = false;

    // ==================== 三、单位与命令目标 ====================

    /** 只有 objectId 的单位列表（联网传输形态；执行前由 resolvePendingUnitIds 解析回对象） */
    /* JADX INFO: renamed from: A */
    private FastArrayList pendingUnitIds = new FastArrayList();

    /** 已解析的单位对象 */
    /* JADX INFO: renamed from: v */
    FastArrayList<OrderableUnit> selectedUnits = new FastArrayList();

    /** 每个单位预计算的路径（move/attackMove/attack 才非空） */
    /* JADX INFO: renamed from: w */
    FastArrayList commandTargets = new FastArrayList();

    /** precomputeCommandTargets 是否已跑过 */
    /* JADX INFO: renamed from: x */
    public boolean hasProcessedTargets = false;

    public Command(CommandController commandController) {
        this.commandController = commandController;
    }

    // ==================== 四、预处理：预算路径 ====================

    /** 是否所有预计算路径都已解析完成（有一条为 null 就返回 false） */
    /* JADX INFO: renamed from: a */
    public boolean hasValidCommandTargetPaths() {
        Iterator it = this.commandTargets.iterator();
        while (it.hasNext()) {
            if (((CommandTarget) it.next()).path.a() == null) {
                return false;
            }
        }
        return true;
    }

    /**
     * 为 move / attackMove / attack 三种航点指令预计算每个单位的路径。
     *
     * <p>先按阵型（{@code formationEngine.c()}）把单位排到目标附近，再对每个能走、没被卡住的单位
     * 生成路径并标记 {@code isTimedOut = true / allowedDelayMs = 120ms}：
     * —— 这是"路径预算"机制，允许路径最多迟到 120ms 先用旧路径，避免卡帧。
     * 队列模式（{@code isQueued}）下只给还没有航点的单位算。
     */
    /* JADX INFO: renamed from: b */
    public void precomputeCommandTargets() {
        resolvePendingUnitIds();
        if (hasUnavailableTarget()) {
            return;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        this.hasProcessedTargets = true;
        FormationGroup formationGroup = gameEngine.formationEngine.c();
        Iterator it = this.selectedUnits.iterator();
        while (it.hasNext()) {
            formationGroup.units.add((OrderableUnit) it.next());
        }
        if (this.unitCommand == null) {
            return;
        }
        float targetX = this.unitCommand.getTargetX();
        float targetY = this.unitCommand.getTargetY();
        if (this.unitCommand.getCommandType() != UnitCommandType.move
                && this.unitCommand.getCommandType() != UnitCommandType.attackMove
                && this.unitCommand.getCommandType() != UnitCommandType.attack) {
            return;
        }
        for (OrderableUnit orderableUnit : formationGroup.a(targetX, targetY, this.unitCommand.isQueued)) {
            if (orderableUnit.isCurrentTileBlocked() || !orderableUnit.isMovable()
                    || (this.isQueued && orderableUnit.getCurrentWaypoint() != null)) {
                continue;
            }
            int pathingTargetRadiusTiles = 0;
            if (this.unitCommand.getCommandType() == UnitCommandType.attack) {
                pathingTargetRadiusTiles = orderableUnit.getPathingTargetRadiusTiles(this.unitCommand.getTargetUnit());
            }
            CommandTarget commandTarget = new CommandTarget();
            commandTarget.unitId = orderableUnit.objectId;
            commandTarget.startX = orderableUnit.posX;
            commandTarget.startY = orderableUnit.posY;
            commandTarget.targetX = targetX;
            commandTarget.targetY = targetY;
            commandTarget.createdTick = gameEngine.currentTick;
            commandTarget.movementType = orderableUnit.getMovementType();
            commandTarget.path = orderableUnit.createPathToTarget(targetX, targetY, pathingTargetRadiusTiles, true, false, false);
            commandTarget.path.remainingTimeMs = 120.0f;
            commandTarget.path.allowedDelayMs = commandTarget.path.remainingTimeMs;
            commandTarget.path.isTimedOut = true;
            this.commandTargets.add(commandTarget);
        }
    }

    /** 指令所属队伍 */
    /* JADX INFO: renamed from: c */
    public PlayerTeam getTeam() {
        return this.team;
    }

    /** 受影响单位数（已解析 + 待解析） */
    /* JADX INFO: renamed from: d */
    public int getAffectedUnitCount() {
        return this.pendingUnitIds.size() + this.selectedUnits.size();
    }

    /** 没有任何动作也没有任何单位 → 视为系统指令（如只改游戏速度） */
    /* JADX INFO: renamed from: e */
    public boolean isSystemCommand() {
        if (!AbstractUnitAction.isActionIdSpecified(this.actionId) && getAffectedUnitCount() == 0) {
            return true;
        }
        return false;
    }

    // ==================== 五、序列化 ====================

    /**
     * 深拷贝：走一遍序列化/反序列化。
     * 拷贝出来的指令保留 {@code scheduledTick}，其余状态由字节流重建（这也是网络传输的同一条路径）。
     */
    /* JADX INFO: renamed from: f */
    public synchronized Command cloneCommand() {
        try {
            GameOutputStream gameOutputStream = new GameOutputStream();
            serializeCommand(gameOutputStream);
            GameInputStream gameInputStream = new GameInputStream(gameOutputStream.toByteArray());
            Command command = new Command(this.commandController);
            command.scheduledTick = this.scheduledTick;
            command.deserializeCommand(gameInputStream);
            return command;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * 联网前置处理：把单位对象替换成 objectId 列表。
     * 同时对航点里的目标单位做一次"对象→id"的固化（updateTargetUnitIdFromUnit）。
     */
    /* JADX INFO: renamed from: g */
    public void prepareForNetworkTransfer() {
        if (this.unitCommand != null) {
            Iterator it = this.selectedUnits.iterator();
            while (it.hasNext()) {
                this.pendingUnitIds.add(Long.valueOf(((OrderableUnit) it.next()).objectId));
            }
            this.selectedUnits.clear();
            this.unitCommand.updateTargetUnitIdFromUnit();
        }
    }

    /**
     * 写出指令。字段顺序即线上格式，不能随意调整：
     * <pre>
     *   teamId | 有无航点 | (航点) | isQueued | stopCurrentAction | -1(旧 actionId 占位)
     *   | attackMode | 有无集结点 | (x,y) | clearExistingOrders | 单位数 + id 列表
     *   | 有无 sourceTeam | | 有无 targetPoint | (x,y) | targetUnit | actionId 字符串
     *   | isInstantCommand | allowedTeamMask | isSystemAction | (系统载荷) | 命令目标列表 | isHighPriority
     * </pre>
     * 那个写死为 -1 的 int 是旧版"数字 actionId"，新协议用后面的字符串 actionId 取代。
     */
    /* JADX INFO: renamed from: a */
    public synchronized void serializeCommand(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.startBlock("c");
        gameOutputStream.writeByte(this.team.teamId);
        gameOutputStream.writeBoolean(this.unitCommand != null);
        if (this.unitCommand != null) {
            this.unitCommand.serialize(gameOutputStream);
        }
        gameOutputStream.writeBoolean(this.isQueued);
        gameOutputStream.writeBoolean(this.stopCurrentAction);
        gameOutputStream.writeInt(-1); // 旧版 actionId 占位
        gameOutputStream.writeEnumOrdinal(this.attackMode);
        gameOutputStream.writeBoolean(this.rallyPoint != null);
        if (this.rallyPoint != null) {
            gameOutputStream.writeFloat(this.rallyPoint.x);
            gameOutputStream.writeFloat(this.rallyPoint.y);
        }
        gameOutputStream.writeBoolean(this.clearExistingOrders);
        gameOutputStream.writeInt(this.selectedUnits.size() + this.pendingUnitIds.size());
        Iterator it = this.selectedUnits.iterator();
        while (it.hasNext()) {
            gameOutputStream.writeLong(((OrderableUnit) it.next()).objectId);
        }
        Iterator it2 = this.pendingUnitIds.iterator();
        while (it2.hasNext()) {
            gameOutputStream.writeLong(((Long) it2.next()).longValue());
        }
        gameOutputStream.writeBoolean(this.sourceTeam != null);
        if (this.sourceTeam != null) {
            gameOutputStream.writeTeamIdByte(this.sourceTeam);
        }
        gameOutputStream.writeBoolean(this.targetPoint != null);
        if (this.targetPoint != null) {
            gameOutputStream.writeFloat(this.targetPoint.x);
            gameOutputStream.writeFloat(this.targetPoint.y);
        }
        gameOutputStream.writeUnitIdOrNullBaseUnit(this.targetUnit);
        gameOutputStream.writeStringUTF(this.actionId.getId());
        gameOutputStream.writeBoolean(this.isInstantCommand);
        gameOutputStream.writeShort(this.allowedTeamMask);
        gameOutputStream.writeBoolean(this.isSystemAction);
        if (this.isSystemAction) {
            // 系统载荷版本：0 = 无 linkedWorldOperation，1 = 携带
            gameOutputStream.writeByte(this.linkedWorldOperation == null ? 0 : 1);
            gameOutputStream.writeFloat(this.gameSpeedChange);
            gameOutputStream.writeFloat(this.systemFloat);
            gameOutputStream.writeInt(this.systemActionType);
            if (this.linkedWorldOperation != null) {
                gameOutputStream.writeBytesWithLength(this.linkedWorldOperation.encode());
            }
        }
        gameOutputStream.writeInt(this.commandTargets.size());
        for (int i = 0; i < this.commandTargets.size(); i++) {
            ((CommandTarget) this.commandTargets.get(i)).serialize(gameOutputStream);
        }
        gameOutputStream.writeBoolean(this.isHighPriority);
        gameOutputStream.endBlock("c");
    }

    /**
     * 读取指令，按协议版本分段：
     * <ul>
     *   <li>≥16 sourceTeam；≥29 目标点/目标单位；≥33 字符串 actionId；≥37 立即指令；</li>
     *   <li>≥52 allowedTeamMask；≥53 系统载荷 + 命令目标列表；≥80 isHighPriority。</li>
     * </ul>
     * 系统载荷版本 0/1 之外的值为"未来版本"，直接以 IOException 拒绝，
     * 避免把未知字段读错位导致后续数据全乱。
     */
    /* JADX INFO: renamed from: a */
    public void deserializeCommand(GameInputStream gameInputStream) throws IOException {
        gameInputStream.startBlockNamed("c");
        this.team = PlayerTeam.getTeamById(gameInputStream.readByte());
        if (this.team == null) {
            throw new IOException("team==null");
        }
        if (gameInputStream.readBoolean()) {
            this.unitCommand = new UnitCommand();
            this.unitCommand.deserialize(gameInputStream);
        }
        this.isQueued = gameInputStream.readBoolean();
        this.stopCurrentAction = gameInputStream.readBoolean();
        this.actionId = ActionId.intern(String.valueOf(gameInputStream.readInt())); // 旧版数字 id，已被下方字符串覆盖
        this.attackMode = (AttackMode) gameInputStream.readEnumOrdinalOrNull(AttackMode.class);
        if (gameInputStream.readBoolean()) {
            this.rallyPoint = new PointF();
            this.rallyPoint.x = gameInputStream.readFloat();
            this.rallyPoint.y = gameInputStream.readFloat();
        }
        this.clearExistingOrders = gameInputStream.readBoolean();
        int unitIdCount = gameInputStream.readInt();
        for (int i = 0; i < unitIdCount; i++) {
            this.pendingUnitIds.add(gameInputStream.readUnitId());
        }
        if (gameInputStream.getProtocolVersion() >= 16) {
            this.sourceTeam = null;
            if (gameInputStream.readBoolean()) {
                this.sourceTeam = gameInputStream.readOptionalPlayerTeam();
            }
        }
        if (gameInputStream.getProtocolVersion() >= 29) {
            if (gameInputStream.readBoolean()) {
                this.targetPoint = new PointF();
                this.targetPoint.x = gameInputStream.readFloat();
                this.targetPoint.y = gameInputStream.readFloat();
            }
            this.targetUnit = gameInputStream.readBaseUnit();
        }
        if (gameInputStream.getProtocolVersion() >= 33) {
            this.actionId = ActionId.intern(gameInputStream.readUTF());
        }
        if (gameInputStream.getProtocolVersion() >= 37) {
            this.isInstantCommand = gameInputStream.readBoolean();
        }
        if (gameInputStream.getProtocolVersion() >= 52) {
            this.allowedTeamMask = gameInputStream.readShortValue();
        }
        if (gameInputStream.getProtocolVersion() >= 53) {
            this.isSystemAction = gameInputStream.readBoolean();
            if (this.isSystemAction) {
                int systemVersion = gameInputStream.readByte();
                if (systemVersion < 0 || systemVersion > 1) {
                    throw new IOException("Unsupported system command version");
                }
                this.gameSpeedChange = gameInputStream.readFloat();
                this.systemFloat = gameInputStream.readFloat();
                this.systemActionType = gameInputStream.readInt();
                if (systemVersion == 1) {
                    int length = gameInputStream.readInt();
                    if (length < 1 || length > 1024 * 1024) {
                        throw new IOException("Invalid linked command size"); // 上限 1MiB，防恶意长度
                    }
                    byte[] payload = new byte[length];
                    new java.io.DataInputStream(gameInputStream.getActiveInputStream()).readFully(payload);
                    this.linkedWorldOperation = io.github.rwx.map.multiplayer.LinkedWorldOperation.decode(payload);
                }
            }
            int targetCount = gameInputStream.readInt();
            this.commandTargets.clear();
            for (int i = 0; i < targetCount; i++) {
                CommandTarget commandTarget = new CommandTarget();
                commandTarget.deserialize(gameInputStream);
                this.commandTargets.add(commandTarget);
            }
        }
        if (gameInputStream.getProtocolVersion() >= 80) {
            this.isHighPriority = gameInputStream.readBoolean();
        }
        gameInputStream.d("c");
    }

    // ==================== 六、添加单位 ====================

    /** 批量添加 */
    /* JADX INFO: renamed from: a */
    public void addUnitsToCommand(AbstractList abstractList) {
        Iterator it = abstractList.iterator();
        while (it.hasNext()) {
            addUnitToCommand((OrderableUnit) it.next());
        }
    }

    /**
     * 添加一个单位。观众（旁观者）队伍控制非本队单位时会打警告 —— 这是联机反作弊的探测点，
     * 只在"指令发起者就是该观众"时记录，避免把自己坑自己。
     */
    /* JADX INFO: renamed from: a */
    public void addUnitToCommand(OrderableUnit orderableUnit) {
        if (orderableUnit == null) {
            throw new RuntimeException("unit cannot be null");
        }
        if (orderableUnit.team != this.team) {
            // 原版空块：这里曾有队伍不符的调试分支
        }
        if (this.team.isTeamSpectator) {
            if (orderableUnit.team != this.team && GameEngine.getInstance().playerTeam != this.team) {
                GameEngine.log("CommandController", "Warning AI: " + this.team.teamId
                        + " gave an order to unit with team:" + orderableUnit.team.teamId
                        + " type:" + orderableUnit.getUnitType().getUnitTypeDescriptionShort());
                GameEngine.logWarningAndStack(VariableScope.nullOrMissingString);
            }
            if (orderableUnit.canNotBeGivenOrdersByPlayer()) {
                GameEngine.log("CommandController", "Warning AI: " + this.team.teamId
                        + " gave an order to unit with canNotBeGivenOrdersByPlayer: "
                        + orderableUnit.getUnitType().getUnitTypeDescriptionShort());
            }
        }
        this.selectedUnits.add(orderableUnit);
    }

    // ==================== 七、便捷设值（全部只是 new UnitCommand + 一次 setter） ====================

    /* JADX INFO: renamed from: h */
    public void setClearExistingOrders() {
        this.clearExistingOrders = true;
    }

    /* JADX INFO: renamed from: a */
    public void setMoveTarget(float x, float y) {
        this.unitCommand = new UnitCommand();
        this.unitCommand.setMoveTarget(x, y);
    }

    /* JADX INFO: renamed from: b */
    public void setAttackMoveTarget(float x, float y) {
        this.unitCommand = new UnitCommand();
        this.unitCommand.setAttackMoveTarget(x, y);
    }

    /* JADX INFO: renamed from: a */
    public void setAttackTarget(BaseUnit baseUnit) {
        this.unitCommand = new UnitCommand();
        this.unitCommand.setAttackTarget(baseUnit);
    }

    /* JADX INFO: renamed from: a */
    public void setAttackMoveTarget(float x, float y, boolean queued) {
        this.unitCommand = new UnitCommand();
        this.unitCommand.setAttackMoveTarget(x, y);
        this.unitCommand.isQueued = queued;
    }

    /* JADX INFO: renamed from: a */
    public void setAttackTarget(BaseUnit baseUnit, boolean queued) {
        this.unitCommand = new UnitCommand();
        this.unitCommand.setAttackTarget(baseUnit);
        this.unitCommand.isQueued = queued;
    }

    /* JADX INFO: renamed from: a */
    public void setBuildTarget(float x, float y, UnitType unitType, int queueSize) {
        this.unitCommand = new UnitCommand();
        this.unitCommand.setBuildCommand(x, y, unitType, queueSize);
    }

    /* JADX INFO: renamed from: b */
    public void setRepairTarget(BaseUnit baseUnit) {
        this.unitCommand = new UnitCommand();
        this.unitCommand.setRepairCommand(baseUnit);
    }

    /* JADX INFO: renamed from: c */
    public void setGuardTarget(BaseUnit baseUnit) {
        this.unitCommand = new UnitCommand();
        this.unitCommand.setGuardCommand(baseUnit);
    }

    /* JADX INFO: renamed from: c */
    public void setPatrolTarget(float x, float y) {
        this.unitCommand = new UnitCommand();
        this.unitCommand.setPatrolPoint(x, y);
    }

    /* JADX INFO: renamed from: d */
    public void setReclaimTarget(BaseUnit baseUnit) {
        this.unitCommand = new UnitCommand();
        this.unitCommand.setReclaimTargetUnit(baseUnit);
    }

    /* JADX INFO: renamed from: e */
    public void setLoadIntoTarget(BaseUnit baseUnit) {
        this.unitCommand = new UnitCommand();
        this.unitCommand.setLoadIntoTargetUnit(baseUnit);
    }

    /* JADX INFO: renamed from: f */
    public void setLoadUpTarget(BaseUnit baseUnit) {
        this.unitCommand = new UnitCommand();
        this.unitCommand.setLoadUpTargetUnit(baseUnit);
    }

    /* JADX INFO: renamed from: a */
    public void setActionId(ActionId actionId) {
        this.actionId = actionId;
    }

    /** 动作 + 可选的目标点/目标单位（地图标记、mod 动作、系统命令都用它） */
    /* JADX INFO: renamed from: a */
    public void setActionTarget(ActionId actionId, PointF pointF, BaseUnit baseUnit) {
        this.actionId = actionId;
        this.targetPoint = pointF;
        this.targetUnit = baseUnit;
    }

    /* JADX INFO: renamed from: a */
    public void setAttackMode(AttackMode attackMode) {
        this.attackMode = attackMode;
    }

    /* JADX INFO: renamed from: a */
    public void setRallyPoint(PointF pointF) {
        this.rallyPoint = pointF;
    }

    // ==================== 八、单位 id → 对象 ====================

    /**
     * 把 pendingUnitIds 解析成对象并合并进 selectedUnits，顺带剔除已死亡/不可传输的单位。
     * 注意这里是"就地删除"迭代器，selectedUnits 是 FastArrayList（支持 remove）。
     */
    /* JADX INFO: renamed from: i */
    public synchronized void resolvePendingUnitIds() {
        Iterator it = this.pendingUnitIds.iterator();
        while (it.hasNext()) {
            OrderableUnit resolved = GameObject.b(((Long) it.next()).longValue(), true);
            if (resolved != null) {
                this.selectedUnits.add(resolved);
            }
        }
        this.pendingUnitIds.clear();
        Iterator it2 = this.selectedUnits.iterator();
        while (it2.hasNext()) {
            OrderableUnit unit = (OrderableUnit) it2.next();
            if (unit.isDead || unit.isTransferUnavailable()) {
                it2.remove();
            }
        }
    }

    // ==================== 九、执行 ====================

    /** 仅执行"动作类"部分：让所有单位停下去做该动作（用于不需要航点的即时动作） */
    /* JADX INFO: renamed from: j */
    public void applyCommandToUnits() {
        resolvePendingUnitIds();
        if (hasUnavailableTarget()) {
            return;
        }
        if (AbstractUnitAction.isActionIdSpecified(this.actionId)) {
            for (OrderableUnit orderableUnit : this.selectedUnits) {
                orderableUnit.stopMoving(orderableUnit.validateActionId(this.actionId), this.stopCurrentAction);
            }
        }
    }

    /** 目标单位是否已"不可用"（例如已被装载/销毁），这类指令直接作废 */
    private boolean hasUnavailableTarget() {
        if (this.targetUnit != null && this.targetUnit.isTransferUnavailable()) {
            return true;
        }
        if (this.unitCommand != null) {
            this.unitCommand.resolveTargetUnitFromId();
            BaseUnit target = this.unitCommand.getTargetUnit();
            return target != null && target.isTransferUnavailable();
        }
        return false;
    }

    /**
     * 执行指令（唯一的落地入口）。顺序：
     * <ol>
     *   <li>回放保护：录像回放中只接受回放指令；</li>
     *   <li>剧情/联机世界状态：结果未定则延迟执行、已投降则丢弃；</li>
     *   <li>系统指令分支（linkedWorldOperation / 改速度 / 刷单位 / 投降 / 重同步 / mod 队伍动作 / 直接生成单位）；</li>
     *   <li>普通指令：先做"玩家不能控制这些单位"的联机校验并剔除，再按
     *       {@code clearExistingOrders} → 航点插入规则（立即/队列/高优先级）→ 追加航点；
     *       没有航点时走动作 / 攻击姿态 / 集结点。</li>
     * </ol>
     */
    /* JADX INFO: renamed from: k */
    public void executeCommand() {
        UnitCommand lastWaypoint;
        String badUnitIds;
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine.replayEngine.isReplaying() && !this.isReplayCommand) {
            return;
        }

        // ---- 9.1 联机世界状态：结果未定则延后，已投降则丢弃 ----
        if (gameEngine.missionEngine != null && gameEngine.missionEngine.linkedWorldState != null
                && this.linkedWorldOperation == null) {
            if (gameEngine.missionEngine.linkedWorldState.isOutcomeFenced()) {
                gameEngine.missionEngine.linkedWorldState.deferCommand(this);
                return;
            }
            if (this.team != null && gameEngine.missionEngine.linkedWorldState.getSurrendered().contains(this.team.teamId)) {
                return;
            }
        }
        resolvePendingUnitIds();

        // ---- 9.2 系统指令 ----
        if (this.isSystemAction) {
            if (this.linkedWorldOperation != null) {
                if (gameEngine.missionEngine == null || gameEngine.missionEngine.linkedWorldState == null) {
                    throw new IllegalStateException("Linked command has no world state");
                }
                gameEngine.missionEngine.linkedWorldState.apply(this.linkedWorldOperation);
                return;
            }
            if (this.gameSpeedChange != 0.0f) {
                GameEngine.log("issueCommand: changeStepRate:" + this.gameSpeedChange);
                gameEngine.networkEngine.applyChangedSetup(this.gameSpeedChange, "command");
                return;
            }
            if (this.systemActionType != 0) {
                GameEngine.log("system action:" + this.systemActionType);
                if (this.systemActionType == 1) {
                    // 调试：生成一个全队单位（用于失步检测）
                    GameEngine.log("new DebugDesyncDetector");
                    new UnitSpawner(false).setUnitTeam(PlayerTeam.TEAM_ALL);
                    return;
                }
                if (this.systemActionType == 2) {
                    // 调试：压力测试刷怪
                    GameEngine.log("new DebugDesyncDetector (stress test)");
                    UnitSpawner unitSpawner = new UnitSpawner(false);
                    unitSpawner.setUnitTeam(PlayerTeam.TEAM_ALL);
                    unitSpawner.stressTestMode = true;
                    return;
                }
                if (this.systemActionType == 100) {
                    // 投降
                    GameEngine.log("team surrender");
                    if (this.team == null) {
                        GameEngine.log("team not found");
                        return;
                    }
                    if (gameEngine.networkEngine.isServer) {
                        gameEngine.networkEngine.sendSystemMessage("'" + this.team.teamName + "' has surrendered");
                    }
                    if (gameEngine.missionEngine != null && gameEngine.missionEngine.linkedWorldState != null) {
                        gameEngine.missionEngine.linkedWorldState.surrender(this.team.teamId);
                        return;
                    }
                    this.team.isTeamVictory = true;
                    for (Object o : BaseUnit.bE) {
                        BaseUnit baseUnit = (BaseUnit) o;
                        if (baseUnit.team == this.team && (baseUnit instanceof OrderableUnit)) {
                            ((OrderableUnit) baseUnit).c(false);
                        }
                    }
                    return;
                }
                if (this.systemActionType == 200) {
                    GameEngine.log("queue quick resync");
                    gameEngine.networkEngine.quickResyncRequested = true;
                    return;
                }
                if (this.systemActionType == TeamActionRegistry.SYSTEM_ACTION_TYPE) {
                    // mod 队伍动作：由注册表执行，参数为 (team, actionId, point, float)
                    if (this.team == null || this.actionId == null) {
                        GameEngine.log("mod team action command missing team or action id");
                        return;
                    }
                    TeamActionRegistry.execute(this.team, this.actionId.getId(), this.targetPoint, this.systemFloat);
                    return;
                }
                if (this.systemActionType == 5) {
                    // 直接生成单位（不经过工厂）：坐标来自航点的建造目标
                    GameEngine.log("system command spawn");
                    if (this.unitCommand == null || this.unitCommand.getCommandType() != UnitCommandType.build
                            || this.unitCommand.getBuildUnitType() == null) {
                        GameEngine.log("system command spawn - failed");
                        return;
                    }
                    int buildQueueSize = this.unitCommand.getBuildQueueSize();
                    UnitType buildUnitType = this.unitCommand.getBuildUnitType();
                    boolean ownPlayerHasNoUnits = false;
                    if (this.team != null && this.team == gameEngine.playerTeam
                            && gameEngine.playerTeam.getUnitCount(false, false) == 0) {
                        ownPlayerHasNoUnits = true;
                    }
                    BaseUnit spawnedUnit = buildUnitType.createUnitInstance();
                    spawnedUnit.posX = this.unitCommand.getTargetX();
                    spawnedUnit.posY = this.unitCommand.getTargetY();
                    if (this.team != null) {
                        spawnedUnit.applyUnitTeam(this.team);
                    } else {
                        spawnedUnit.applyUnitTeam(PlayerTeam.TEAM_ALL);
                    }
                    spawnedUnit.setCommandTargetUnit(null);
                    if (buildQueueSize != 1 && (spawnedUnit instanceof OrderableUnit)) {
                        ((OrderableUnit) spawnedUnit).applyUpgradeLevel(buildQueueSize);
                    }
                    spawnedUnit.onUnitSpawned();
                    if (spawnedUnit instanceof OrderableUnit) {
                        OrderableUnit orderableUnit = (OrderableUnit) spawnedUnit;
                        orderableUnit.clearDebrisAroundFootprint();
                        if (spawnedUnit.isBuildingInstance()) {
                            gameEngine.pathfindingEngine.updateDynamicCosts(orderableUnit);
                        }
                    }
                    PlayerTeam.hideUnit(spawnedUnit);
                    if (gameEngine.playerTeam == spawnedUnit.team && spawnedUnit.team != PlayerTeam.TEAM_ALL
                            && !spawnedUnit.isHelperObject() && ownPlayerHasNoUnits) {
                        // 玩家自己的第一个单位：镜头转过去并选中
                        gameEngine.centerViewpoint(spawnedUnit.posX, spawnedUnit.posY);
                        gameEngine.gameUI.selectUnit(spawnedUnit);
                        return;
                    }
                    return;
                }
                GameEngine.log("issueCommand: unknown system action:" + this.systemActionType);
                return;
            }
            GameEngine.log("issueCommand: Null System action");
            return;
        }

        // ---- 9.3 普通指令 ----
        if (hasUnavailableTarget()) {
            return;
        }

        // 记录发起者的活跃时间（用于踢线/延迟统计）
        if (this.sourceTeam != null) {
            this.sourceTeam.teamLastConnectionTime = System.currentTimeMillis();
            this.sourceTeam.teamPingCount = gameEngine.gameTimeMillis;
        }

        // 剔除"发起者无权控制"的单位，并把违规情况上报（这是失步/作弊排查的主要来源）
        if (this.sourceTeam != null) {
            badUnitIds = null;
            OrderableUnit firstBadUnit = null;
            Iterator it = this.selectedUnits.iterator();
            while (it.hasNext()) {
                OrderableUnit candidate = (OrderableUnit) it.next();
                if (candidate.team != this.sourceTeam && !canIssueOrdersToTeam(this.sourceTeam, candidate.team)) {
                    if (badUnitIds == null) {
                        badUnitIds = VariableScope.nullOrMissingString;
                    } else {
                        badUnitIds = badUnitIds + ", ";
                    }
                    if (firstBadUnit == null) {
                        firstBadUnit = candidate;
                    }
                    badUnitIds = badUnitIds + candidate.objectId;
                    it.remove();
                } else if (candidate.canNotBeGivenOrdersByPlayer()) {
                    CommandController.logWithRateLimit("Warning unit: " + candidate.objectId + " has canNotBeGivenOrdersByPlayer set");
                    it.remove();
                }
            }
            if (badUnitIds != null) {
                NetworkEngine.reportDesyncVerbose("Player(" + this.sourceTeam.teamId + ") " + this.sourceTeam.teamName
                        + " cannot control units: " + badUnitIds, true);
                if (firstBadUnit != null) {
                    String detail = VariableScope.nullOrMissingString;
                    if (firstBadUnit.team != null) {
                        detail = detail + " targetUnitTeamId: " + firstBadUnit.team.teamId
                                + " targetUnitTeamName: " + firstBadUnit.team.teamName;
                    }
                    CommandController.logWithRateLimit(detail);
                }
            }
        }

        // 清空已有指令
        if (this.clearExistingOrders) {
            for (OrderableUnit orderableUnit : this.selectedUnits) {
                orderableUnit.clearAllWaypoints();
                orderableUnit.attackTarget = null;
            }
        }

        // ---- 9.4 航点类 ----
        if (this.unitCommand != null) {
            this.unitCommand.resolveTargetUnitFromId();
            FormationGroup formationGroup = gameEngine.formationEngine.b();
            formationGroup.commandTargets = this.commandTargets;

            // 分两轮处理：0 = 未被运输船挂载的单位，1 = 已挂载的（挂载单位要特殊处理航点）
            int pass = 0;
            while (pass <= 1) {
                boolean transportAttached = pass == 1;
                for (OrderableUnit orderableUnit : this.selectedUnits) {
                    if (orderableUnit.isTransportAttached != transportAttached) {
                        continue;
                    }
                    if (this.isInstantCommand) {
                        // 立即指令：只清掉非建造/修理航点，保留生产队列
                        orderableUnit.removeNonBuildRepairWaypoints();
                    } else if (!this.isQueued) {
                        orderableUnit.clearAllWaypoints();
                    } else if (this.isHighPriority && this.unitCommand != null
                            && (lastWaypoint = orderableUnit.getLastWaypoint()) != null
                            && this.unitCommand.isApproximatelySameTarget(lastWaypoint)
                            && (lastWaypoint.getCommandType() == UnitCommandType.attackMove
                                || lastWaypoint.getCommandType() == UnitCommandType.move)) {
                        // 高优先级且目标几乎相同：替换最后一条移动航点，而不是再排一条
                        if (this.unitCommand.getCommandType() == UnitCommandType.attackMove
                                || this.unitCommand.getCommandType() == UnitCommandType.move) {
                            orderableUnit.removeLastWaypoint();
                        }
                    }
                }
                pass++;
            }

            for (OrderableUnit orderableUnit : this.selectedUnits) {
                if (!orderableUnit.isValidNewWaypoint(this.unitCommand, CommandController.logRateLimitCounter < 5)) {
                    String prefix = VariableScope.nullOrMissingString;
                    if (this.sourceTeam != null) {
                        prefix = "Player(" + this.sourceTeam.teamId + ") " + this.sourceTeam.teamName + ": ";
                    }
                    CommandController.logWithRateLimit(prefix + "isValidNewWaypoint==false on: " + orderableUnit.getUnitShortName());
                } else {
                    UnitCommand appended = orderableUnit.appendWaypointCopy(this.unitCommand);
                    formationGroup.a(orderableUnit, appended);
                    orderableUnit.a(appended);
                }
            }
            formationGroup.b();
            return;
        }

        // ---- 9.5 动作类 ----
        if (AbstractUnitAction.isActionIdSpecified(this.actionId)) {
            for (OrderableUnit orderableUnit : this.selectedUnits) {
                AbstractUnitAction action = orderableUnit.validateActionId(this.actionId);
                if (action == null) {
                    CommandController.logWithRateLimit("Could not find specialAction:" + this.actionId.getId()
                            + " on " + orderableUnit.getUnitType().getUnitTypeDescriptionShort());
                } else if (!action.isAvailableWithoutQueue(orderableUnit)) {
                    CommandController.logWithRateLimit("!isAvailable specialAction:" + this.actionId.getId()
                            + " on " + orderableUnit.getUnitType().getUnitTypeDescriptionShort() + " (action being skipped)");
                    if (CommandController.DEBUG_TRACE_ENABLED) {
                        CommandController.logWithRateLimit("Command source:" + this.debugStackTrace);
                    }
                } else {
                    orderableUnit.a(action);
                    LagHidingManager.onUnitActionStarted(orderableUnit, action);
                    orderableUnit.a(action, this.stopCurrentAction, this.targetPoint, this.targetUnit);
                }
            }
            // 地图标记动作需要额外的 UI 广播（只对同盟/自己可见）
            PingMapAction pingMapAction = PingMapAction.a(this.actionId);
            if (pingMapAction != null) {
                if (gameEngine.playerTeam != null && this.team != null) {
                    if (this.team.isSameTeam(gameEngine.playerTeam)) {
                        gameEngine.gameUI.sendMapPing(this.targetPoint.x, this.targetPoint.y, this.team, pingMapAction);
                    }
                } else {
                    CommandController.logWithRateLimit("PingMapAction failed: game.playerTeam==null or this.team==null");
                }
            }
        }

        // ---- 9.6 攻击姿态 / 集结点 ----
        if (this.attackMode != null) {
            Iterator it2 = this.selectedUnits.iterator();
            while (it2.hasNext()) {
                ((OrderableUnit) it2.next()).attackMode = this.attackMode;
            }
        }
        if (this.rallyPoint != null) {
            for (Object obj : this.selectedUnits) {
                if (obj instanceof FactoryQueueInterface) {
                    ((FactoryQueueInterface) obj).a(this.rallyPoint);
                }
            }
        }
    }

    /**
     * 发起者能否控制目标队伍：目标队认发起者为上级（同盟/共享控制），
     * 且 {@code allowedTeamMask} 里该队对应位被置位（共享控制队伍在 prepareAndValidateCommand 里填）。
     */
    /* JADX INFO: renamed from: a */
    public boolean canIssueOrdersToTeam(PlayerTeam source, PlayerTeam target) {
        if (source != null && target != null && target.isSameTeam(source) && (this.allowedTeamMask & (1 << target.teamId)) != 0) {
            return true;
        }
        return false;
    }

    /**
     * 执行前的最终校验（在指令进入队列/网络前调用）：
     * <ol>
     *   <li>重建 {@code allowedTeamMask}：所有开启了共享控制的队伍；</li>
     *   <li>老客户端（版本 &lt; 127）拒收"建造目标不是 OrderableUnit"的指令 —— 旧版会崩；</li>
     *   <li>拒绝 {@code isForceMove} 的航点（force move 不能由玩家指令带入，防协议滥用）。</li>
     * </ol>
     */
    /* JADX INFO: renamed from: l */
    public boolean prepareAndValidateCommand() {
        UnitType buildUnitType;
        BaseUnit turretTemplate;
        this.allowedTeamMask = (short) 0;
        for (int teamId = 0; teamId < PlayerTeam.TEAM_NEUTRAL; teamId++) {
            PlayerTeam playerTeam = PlayerTeam.getTeamById(teamId);
            if (playerTeam != null && playerTeam.isSharedControlEnabled()) {
                this.allowedTeamMask = (short) (this.allowedTeamMask | (1 << teamId));
            }
        }
        if (GameEngine.getInstance().getVersionCode(true) < 127 && this.unitCommand != null
                && this.unitCommand.getCommandType() == UnitCommandType.build
                && (buildUnitType = this.unitCommand.getBuildUnitType()) != null
                && (turretTemplate = BaseUnit.findTurretPosition(buildUnitType)) != null
                && !(turretTemplate instanceof OrderableUnit)) {
            GameEngine.log("Rejecting non OrderableUnit build order: " + buildUnitType.getUnitTypeDescriptionShort());
            return false;
        }
        if (this.unitCommand != null && this.unitCommand.isForceMove) {
            GameEngine.log("Rejecting waypoint with addedByAction true");
            return false;
        }
        return true;
    }
}
