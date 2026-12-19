package com.corrodinggames.rts.game;

import com.corrodinggames.rts.game.ai.AIController;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.DummyNonUnitWithTeam;
import com.corrodinggames.rts.game.units.OrderableUnit;
import com.corrodinggames.rts.game.units.UnitType;
import com.corrodinggames.rts.game.units.buildings.CommandCenter;
import com.corrodinggames.rts.game.units.custom.AnimationSet;
import com.corrodinggames.rts.game.units.custom.AnimationTag;
import com.corrodinggames.rts.game.units.custom.CustomUnitAnimationTags;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.condition.ResourceConditionChecker;
import com.corrodinggames.rts.game.units.custom.condition.StoredResources;
import com.corrodinggames.rts.game.units.custom.condition.resources.Resource;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.*;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.TeamColorTexture;
import com.corrodinggames.rts.gameFramework.graphics.TeamColoring;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.network.GameInputStream;
import com.corrodinggames.rts.gameFramework.network.GameOutputStream;
import com.corrodinggames.rts.gameFramework.network.NetworkEngine;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import com.corrodinggames.rts.gameFramework.utility.GameViewUtils;
import com.corrodinggames.rts.gameFramework.utility.SlickToAndroidKeycodes;
import io.github.rwx.render.canvas.ArgbColor;
import io.github.rwx.render.canvas.Paint;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.n */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/n.class */
/**
 * 队伍/玩家的抽象基类。
 *
 * <p>人类玩家使用 {@link GameTeam}，AI 使用 {@link AIController}。每个队伍持有：
 * <ul>
 *   <li>信用点 {@link #credits} 与能量 {@link #energy}（经济/建造资源）；</li>
 *   <li>单位数量、队伍颜色、指挥中心与主单位；</li>
 *   <li>联机共享控制、投降投票、胜利/团灭等对局状态。</li>
 * </ul>
 *
 * <p>所有队伍实例登记在 {@code teamColorArray} 中；{@link #updateAllTeams(float)} 每帧
 * 统一推进它们，{@link #tickTeams(float)} 负责刷新实例缓存。结算阶段（投降/胜利）也在这里
 * 处理，因此该方法必须只在游戏线程调用。
 */
public abstract class PlayerTeam extends Serializable implements Comparable<PlayerTeam> {

    // ---------------------------------------------------------------------
    // 身份与资源
    // ---------------------------------------------------------------------

    /** 队伍编号；负数保留给系统队伍（观察者/中立/全部）。 */
    /* JADX INFO: renamed from: k */
    public int teamId;

    /* JADX INFO: renamed from: l */
    public String MODDER_CREDITS_WARNING = "Note to modifiers: Changing credits will not allow you to cheat in multiplayer games, but it will only break sync";

    /* JADX INFO: renamed from: m */
    public boolean isTeamActive;

    /* JADX INFO: renamed from: n */
    public boolean isTeamControlledByAI;

    /** 当前信用点；由 {@link #addIncome(float)} 按经济倍率结算。 */
    /* JADX INFO: renamed from: o */
    public double credits;

    /* JADX INFO: renamed from: p */
    public double energy;

    // ---------------------------------------------------------------------
    // 单位、颜色与指挥中心
    // ---------------------------------------------------------------------

    /* JADX INFO: renamed from: q */
    public int teamUnitCount;

    /* JADX INFO: renamed from: r */
    public int teamColorId;

    /* JADX INFO: renamed from: s */
    public OrderableUnit teamCommandCenter;

    /* JADX INFO: renamed from: t */
    public OrderableUnit teamPrimaryUnit;

    // ---------------------------------------------------------------------
    // 对局状态
    // ---------------------------------------------------------------------

    /* JADX INFO: renamed from: u */
    public boolean isTeamDefeated;

    /* JADX INFO: renamed from: v */
    public String teamName;

    /* JADX INFO: renamed from: w */
    public boolean isTeamSpectator;

    /* JADX INFO: renamed from: x */
    public int teamPingTime;

    /* JADX INFO: renamed from: y */
    public boolean isTeamLocked;

    /* JADX INFO: renamed from: z */
    public Integer teamAIDifficultyOverride;

    /* JADX INFO: renamed from: A */
    public Integer startingUnitsOverride;

    /* JADX INFO: renamed from: B */
    public Integer teamAILevelOverride;

    /* JADX INFO: renamed from: C */
    public Integer playerColorOverride;

    /* JADX INFO: renamed from: D */
    public int assignedTeamColorIndex;

    /* JADX INFO: renamed from: at */
    private boolean teamSurrenderTriggered;

    /* JADX INFO: renamed from: au */
    private int surrenderVoteTimeMillis;

    /* JADX INFO: renamed from: E */
    public boolean isTeamVictory;

    /* JADX INFO: renamed from: av */
    private int teamVictoryCleanupStartTimeMillis;

    /* JADX INFO: renamed from: F */
    public boolean isTeamDefeatedTech;

    /* JADX INFO: renamed from: G */
    public boolean isTeamWipedOut;

    /* JADX INFO: renamed from: H */
    public boolean isTeamAlliedVictory;

    /* JADX INFO: renamed from: I */
    public boolean isTeamConnectionActive;

    /* JADX INFO: renamed from: J */
    public boolean isTeamNetworkActive;

    /* JADX INFO: renamed from: K */
    public final Object synchronizationLock;

    /* JADX INFO: renamed from: L */
    public int fogOfWarWidth;

    /* JADX INFO: renamed from: M */
    public int fogOfWarHeight;

    /* JADX INFO: renamed from: N */
    public byte[][] fogOfWarData;

    /* JADX INFO: renamed from: O */
    public String teamSharedControlType;

    /* JADX INFO: renamed from: P */
    public String teamAIHint;

    /* JADX INFO: renamed from: Q */
    public int hostTeamFlag;

    /* JADX INFO: renamed from: R */
    public int maxNonBuildingUnitCountIncludingQueued;

    /* JADX INFO: renamed from: S */
    public boolean isTeamReady;

    /* JADX INFO: renamed from: T */
    public TeamUnitStats teamStatistics;

    /* JADX INFO: renamed from: U */
    public boolean isTeamObserver;

    /* JADX INFO: renamed from: V */
    public byte teamColorIndex;

    /* JADX INFO: renamed from: W */
    public int teamNetworkId;

    /* JADX INFO: renamed from: X */
    public long teamLastPingTime;

    /* JADX INFO: renamed from: Y */
    public long teamLastConnectionTime;

    /* JADX INFO: renamed from: Z */
    public int teamPingCount;

    /* JADX INFO: renamed from: aa */
    public boolean isTeamAutoStart;

    /* JADX INFO: renamed from: ab */
    public boolean isTeamAutoStartQueued;

    /* JADX INFO: renamed from: ac */
    public int teamSortIndex;

    /* JADX INFO: renamed from: ad */
    int teamStatsMismatchCount;

    /* JADX INFO: renamed from: ae */
    public Paint teamColorPaint;

    /* JADX INFO: renamed from: af */
    public Paint teamTextPaint;

    /* JADX INFO: renamed from: ai */
    int defeatCheckDelayTicks;

    /* JADX INFO: renamed from: ak */
    AnimationSet teamAnimationSet;

    /* JADX INFO: renamed from: al */
    StoredResources customResources;

    /* JADX INFO: renamed from: am */
    public ResourceConditionChecker resourceShortageTracker;

    /* JADX INFO: renamed from: an */
    public float resourceShortageTrackerTimer;

    /* JADX INFO: renamed from: aq */
    long displayedCreditsCacheTimeMillis;

    /* JADX INFO: renamed from: ar */
    double cachedDisplayedCreditsTotal;

    /* JADX INFO: renamed from: a */
    static FastArrayList teamStaticHelper = new FastArrayList();

    /* JADX INFO: renamed from: b */
    static PlayerTeam[] teamInstances = new PlayerTeam[0];

    /* JADX INFO: renamed from: c */
    // ---------------------------------------------------------------------
    // 队伍注册表
    // ---------------------------------------------------------------------

    public static int TEAM_NEUTRAL = 10;

    /* JADX INFO: renamed from: d */
    public static int TEAM_ALL_NEUTRAL = 0;

    /* JADX INFO: renamed from: e */
    public static int TEAM_ALLIES = 100;

    /* JADX INFO: renamed from: f */
    public static int TEAM_ENEMIES = TEAM_NEUTRAL + TEAM_ALL_NEUTRAL;

    /* JADX INFO: renamed from: g */
    public static final PlayerTeam TEAM_NULL = new GameTeam(-1, false, "<blank>");

    /* JADX INFO: renamed from: h */
    public static final PlayerTeam TEAM_UNKNOWN = new SystemTeam(-2);

    /* JADX INFO: renamed from: i */
    public static final PlayerTeam TEAM_ALL = new SystemTeam(-1);

    /* JADX INFO: renamed from: as */
    private static PlayerTeam[] teamColorArray = new PlayerTeam[TEAM_ENEMIES];

    /* JADX INFO: renamed from: j */
    public static PlayerTeam TEAM_SELF = new WaveTeam(-99);

    /* JADX INFO: renamed from: ag */
    static int[] teamColorIds = new int[10];

    /* JADX INFO: renamed from: ah */
    static String[] teamColorNames = new String[10];

    /* JADX INFO: renamed from: aj */
    static int cachedAiDifficultyForTeamNames = -99;

    /* JADX INFO: renamed from: ao */
    public static float resourceIncomeRatePeriod = 40.0f;

    /* JADX INFO: renamed from: ap */
    public static float resourceIncomeUpdateInterval = 10.0f;

    @Override // java.lang.Comparable
    /* JADX INFO: renamed from: a, reason: merged with bridge method [inline-methods] */
    public int compareTo(PlayerTeam playerTeam) {
        int i = this.teamSortIndex - playerTeam.teamSortIndex;
        if (i != 0) {
            return i;
        }
        int i2 = this.teamId - playerTeam.teamId;
        if (i2 != 0) {
            return i2;
        }
        if (this.teamName != null && playerTeam.teamName != null) {
            return this.teamName.compareTo(playerTeam.teamName);
        }
        return 0;
    }

    /* JADX INFO: renamed from: b */
    public void writeBasicTeamState(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeByte(this.teamId);
        gameOutputStream.writeInt((int) this.credits);
        gameOutputStream.writeInt(this.teamColorId);
        gameOutputStream.writeStringNullable(this.teamName);
        gameOutputStream.writeBoolean(this.isTeamObserver);
        if (gameOutputStream.getStreamVersion() > 26) {
            gameOutputStream.writeInt(getTeamId());
            gameOutputStream.writeDebugMessage("lastPingTimeReceivedAt");
            gameOutputStream.writeLong(this.teamLastPingTime);
        }
        if (gameOutputStream.getStreamVersion() >= 55) {
            gameOutputStream.writeBoolean(this.isTeamSpectator);
            gameOutputStream.writeInt(this.teamPingTime);
        }
        if (gameOutputStream.getStreamVersion() >= 91) {
            gameOutputStream.writeInt(this.teamSortIndex);
            gameOutputStream.writeByte(0);
        }
        if (gameOutputStream.getStreamVersion() >= 97) {
            gameOutputStream.writeBoolean(this.isTeamConnectionActive);
            gameOutputStream.writeBoolean(this.isTeamNetworkActive);
        }
        if (gameOutputStream.getStreamVersion() >= 125) {
            gameOutputStream.writeBoolean(this.isTeamVictory);
            gameOutputStream.writeBoolean(this.teamSurrenderTriggered);
            gameOutputStream.writeInt(this.surrenderVoteTimeMillis);
        }
        if (gameOutputStream.getStreamVersion() >= 149) {
            gameOutputStream.writeStringNullable(this.teamAIHint);
            gameOutputStream.writeInt(this.hostTeamFlag);
        }
        if (gameOutputStream.getStreamVersion() >= 156) {
            gameOutputStream.writeIntNullable(this.teamAIDifficultyOverride);
            gameOutputStream.writeIntNullable(this.startingUnitsOverride);
            gameOutputStream.writeIntNullable(this.teamAILevelOverride);
            gameOutputStream.writeIntNullable(this.playerColorOverride);
            gameOutputStream.writeInt(this.assignedTeamColorIndex);
        }
    }

    /* JADX INFO: renamed from: c */
    public void writeNetworkTeamUpdate(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeByte(0);
        gameOutputStream.writeInt(getTeamId());
        gameOutputStream.writeBoolean(this.isTeamConnectionActive);
        gameOutputStream.writeBoolean(this.isTeamNetworkActive);
    }

    /* JADX INFO: renamed from: a */
    public void readNetworkTeamUpdate(GameInputStream gameInputStream) throws IOException {
        gameInputStream.readByte();
        this.teamNetworkId = gameInputStream.readInt();
        this.teamLastPingTime = System.currentTimeMillis();
        this.isTeamConnectionActive = gameInputStream.readBoolean();
        this.isTeamNetworkActive = gameInputStream.readBoolean();
    }

    /* JADX INFO: renamed from: b */
    public void readBasicTeamState(GameInputStream gameInputStream) throws IOException {
        readBasicTeamState(gameInputStream, false);
    }

    /* JADX INFO: renamed from: a */
    public void readBasicTeamState(GameInputStream gameInputStream, boolean z) throws IOException {
        if (!z) {
            setTeamId((int) gameInputStream.readByte());
            this.credits = gameInputStream.readInt();
            this.energy = 0.0d;
            this.teamUnitCount = 0;
            this.teamColorId = gameInputStream.readInt();
            this.teamName = gameInputStream.readNullableString();
            this.isTeamObserver = gameInputStream.readBoolean();
        } else {
            gameInputStream.readByte();
            gameInputStream.readInt();
            gameInputStream.readInt();
            gameInputStream.readNullableString();
            gameInputStream.readBoolean();
        }
        if (gameInputStream.getProtocolVersion() >= 14) {
            this.teamNetworkId = gameInputStream.readInt();
            gameInputStream.readLong();
            this.teamLastPingTime = System.currentTimeMillis();
        }
        if (gameInputStream.getProtocolVersion() >= 34 && gameInputStream.getStreamVersion() >= 55) {
            boolean z2 = gameInputStream.readBoolean();
            int i = gameInputStream.readInt();
            if (!z) {
                this.isTeamSpectator = z2;
                this.teamPingTime = i;
            }
        } else if (GameEngine.getInstance().networkEngine.networkGameActive) {
            NetworkEngine.reportDesync("AI was skipping in networked game, steam version:" + gameInputStream.getStreamVersion());
        }
        if (gameInputStream.getProtocolVersion() >= 50 && gameInputStream.getStreamVersion() >= 91) {
            this.teamSortIndex = gameInputStream.readInt();
            gameInputStream.readByte();
        }
        if (gameInputStream.getProtocolVersion() >= 52 && gameInputStream.getStreamVersion() >= 97) {
            this.isTeamConnectionActive = gameInputStream.readBoolean();
            this.isTeamNetworkActive = gameInputStream.readBoolean();
        }
        if (gameInputStream.getProtocolVersion() >= 70 && gameInputStream.getStreamVersion() >= 125) {
            boolean z3 = gameInputStream.readBoolean();
            boolean z4 = gameInputStream.readBoolean();
            int i2 = gameInputStream.readInt();
            if (!z) {
                this.isTeamVictory = z3;
                this.teamSurrenderTriggered = z4;
                this.surrenderVoteTimeMillis = i2;
            }
        }
        if (gameInputStream.getProtocolVersion() >= 90 && gameInputStream.getStreamVersion() >= 149) {
            String nullableString = gameInputStream.readNullableString();
            int i3 = gameInputStream.readInt();
            if (!z) {
                this.teamAIHint = nullableString;
                this.hostTeamFlag = i3;
            }
        }
        if (gameInputStream.getProtocolVersion() >= 93 && gameInputStream.getStreamVersion() >= 156) {
            Integer nullableInt = gameInputStream.readNullableInt();
            Integer nullableInt2 = gameInputStream.readNullableInt();
            Integer nullableInt3 = gameInputStream.readNullableInt();
            Integer nullableInt4 = gameInputStream.readNullableInt();
            int i4 = gameInputStream.readInt();
            if (!z) {
                if (this.teamAIDifficultyOverride != nullableInt) {
                    logTeam("readIn aiDifficultyOverride was:" + this.teamAIDifficultyOverride + " now:  " + nullableInt);
                }
                this.teamAIDifficultyOverride = nullableInt;
                this.startingUnitsOverride = nullableInt2;
                this.teamAILevelOverride = nullableInt3;
                this.playerColorOverride = nullableInt4;
                this.assignedTeamColorIndex = i4;
            }
        }
    }

    @Override // com.corrodinggames.rts.gameFramework.Serializable
    public void a(GameOutputStream gameOutputStream) throws IOException {
        gameOutputStream.writeDebugMessage("Writing team: " + this.teamName);
        writeBasicTeamState(gameOutputStream);
        if (gameOutputStream.getStreamVersion() >= 44) {
            gameOutputStream.writeByte(4);
            gameOutputStream.writeBoolean(this.isTeamWipedOut);
            gameOutputStream.writeBoolean(this.isTeamDefeatedTech);
            gameOutputStream.writeBoolean(true);
            writeFogState(gameOutputStream);
            this.customResources.write(gameOutputStream);
            AnimationTag.a(this.teamAnimationSet, gameOutputStream);
            gameOutputStream.writeBoolean(this.isTeamLocked);
        }
    }

    /* JADX INFO: renamed from: c */
    public void readExtendedTeamState(GameInputStream gameInputStream) throws IOException {
        readBasicTeamState(gameInputStream);
        if (gameInputStream.getProtocolVersion() >= 26) {
            byte b = gameInputStream.readByte();
            this.isTeamWipedOut = gameInputStream.readBoolean();
            if (b >= 1) {
                this.isTeamDefeatedTech = gameInputStream.readBoolean();
            }
            if (gameInputStream.readBoolean()) {
                readFogState(gameInputStream);
            }
            if (b >= 2) {
                this.customResources.read(gameInputStream);
            }
            if (b >= 3) {
                setTeamAnimationSet(AnimationTag.a(gameInputStream));
            }
            if (b >= 4) {
                this.isTeamLocked = gameInputStream.readBoolean();
            }
        }
    }

    /* JADX INFO: renamed from: d */
    public void writeFogState(GameOutputStream gameOutputStream) throws IOException {
        GameEngine.getInstance();
        gameOutputStream.writeDebugMessage("-- Saving fog --");
        gameOutputStream.writeBoolean(this.fogOfWarData != null);
        if (this.fogOfWarData != null) {
            gameOutputStream.writeInt(this.fogOfWarWidth);
            gameOutputStream.writeInt(this.fogOfWarHeight);
            for (int i = 0; i < this.fogOfWarWidth; i++) {
                for (int i2 = 0; i2 < this.fogOfWarHeight; i2++) {
                    gameOutputStream.writeByte(this.fogOfWarData[i][i2]);
                }
            }
        }
        gameOutputStream.writeDebugMessage("--End fog--");
    }

    /* JADX INFO: renamed from: d */
    public void readFogState(GameInputStream gameInputStream) throws IOException {
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameInputStream.readBoolean()) {
            this.fogOfWarWidth = gameInputStream.readInt();
            this.fogOfWarHeight = gameInputStream.readInt();
            int i = this.fogOfWarWidth;
            int i2 = this.fogOfWarHeight;
            if (gameEngine.tileMap != null) {
                i = gameEngine.tileMap.tileCountX;
                i2 = gameEngine.tileMap.tileCountY;
                if (this.fogOfWarWidth != i || this.fogOfWarHeight != i2) {
                    GameEngine.logColored("Map size does not match fog size: " + this.fogOfWarWidth + "!=" + i + "|" + this.fogOfWarHeight + "!=" + i2);
                }
            }
            this.fogOfWarData = new byte[i][i2];
            for (int i3 = 0; i3 < this.fogOfWarWidth; i3++) {
                for (int i4 = 0; i4 < this.fogOfWarHeight; i4++) {
                    this.fogOfWarData[i3][i4] = gameInputStream.readByte();
                }
            }
            return;
        }
        this.fogOfWarData = (byte[][]) null;
    }

    /* JADX INFO: renamed from: a */
    public void resetFogOfWar() {
        if (this.fogOfWarData != null) {
            for (int i = 0; i < this.fogOfWarWidth; i++) {
                for (int i2 = 0; i2 < this.fogOfWarHeight; i2++) {
                    this.fogOfWarData[i][i2] = 0;
                }
            }
        }
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine.playerTeam == this) {
            gameEngine.minimap.isFogRefreshPending = true;
            if (gameEngine.tileMap != null) {
                gameEngine.tileMap.resetFogToInvisible();
                gameEngine.tileMap.invalidateAllLayerCells();
            }
        }
    }

    /* JADX INFO: renamed from: b */
    public boolean isSpectatorTeamColor() {
        return this.teamColorId == -3;
    }

    /* JADX INFO: renamed from: a */
    public static ArrayList<PlayerTeam> getSortedTeams(boolean z) {
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < TEAM_ENEMIES; i++) {
            PlayerTeam playerTeam = teamColorArray[i];
            if (playerTeam != null && (z || playerTeam.isSpectatorTeamColor())) {
                arrayList.add(playerTeam);
            }
        }
        Collections.sort(arrayList);
        return arrayList;
    }

    /* JADX INFO: renamed from: c */
    public static ArrayList<PlayerTeam> getTeams() {
        return getTeams(false);
    }

    /* JADX INFO: renamed from: b */
    public static ArrayList getTeams(boolean includeSpectatorTeamColor) {
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < TEAM_ENEMIES; i++) {
            PlayerTeam playerTeam = teamColorArray[i];
            if (playerTeam != null && (includeSpectatorTeamColor || !playerTeam.isSpectatorTeamColor())) {
                arrayList.add(playerTeam);
            }
        }
        return arrayList;
    }

    /* JADX INFO: renamed from: d */
    public static PlayerTeam[] getTeamInstances() {
        return teamInstances;
    }

    /* JADX INFO: renamed from: e */
    public static void refreshTeamInstances() {
        FastArrayList fastArrayList = teamStaticHelper;
        fastArrayList.clear();
        fastArrayList.add(TEAM_ALL);
        fastArrayList.add(TEAM_UNKNOWN);
        for (int i = 0; i < TEAM_NEUTRAL; i++) {
            PlayerTeam playerTeam = teamColorArray[i];
            if (playerTeam != null) {
                fastArrayList.add(playerTeam);
            }
        }
        if (teamInstances.length != fastArrayList.size) {
            teamInstances = new PlayerTeam[fastArrayList.size];
        }
        int i2 = fastArrayList.size;
        Object[] objArrA = fastArrayList.backingArray();
        for (int i3 = 0; i3 < i2; i3++) {
            teamInstances[i3] = (PlayerTeam) objArrA[i3];
        }
    }

    /* JADX INFO: renamed from: f */
    public static ArrayList<Integer> getTeamColorIds() {
        ArrayList arrayList = new ArrayList();
        for (int i = 0; i < TEAM_NEUTRAL; i++) {
            PlayerTeam playerTeam = teamColorArray[i];
            if (playerTeam != null && !playerTeam.isSpectatorTeamColor() && !arrayList.contains(Integer.valueOf(playerTeam.teamColorId))) {
                arrayList.add(Integer.valueOf(playerTeam.teamColorId));
            }
        }
        Collections.sort(arrayList);
        return arrayList;
    }

    /* JADX INFO: renamed from: a */
    public static int countPlayersWithTeamColor(int teamColorId, boolean excludeSpectators) {
        int i2 = 0;
        for (int i3 = 0; i3 < TEAM_NEUTRAL; i3++) {
            PlayerTeam playerTeam = teamColorArray[i3];
            if (playerTeam != null && playerTeam.teamColorId == teamColorId && !playerTeam.isSpectatorTeamColor() && (!excludeSpectators || !playerTeam.isTeamSpectator)) {
                i2++;
            }
        }
        return i2;
    }

    /* JADX INFO: renamed from: g */
    public static int getRemainingPlayerCount() {
        int i = 0;
        for (int i2 = 0; i2 < TEAM_NEUTRAL; i2++) {
            PlayerTeam playerTeam = teamColorArray[i2];
            if (playerTeam != null && !playerTeam.isSpectatorTeamColor() && !playerTeam.isTeamDefeatedTech && !playerTeam.isTeamWipedOut) {
                i++;
            }
        }
        return i;
    }

    /* JADX INFO: renamed from: b */
    public static void setMaxTeamId(int maxTeamId, boolean allowShrink) throws IOException {
        if (maxTeamId < 10 || maxTeamId == TEAM_NEUTRAL) {
            return;
        }
        if (maxTeamId > TEAM_ALLIES) {
            throw new IOException("setMaxTeamId: " + maxTeamId + " is over limit of:" + TEAM_ALLIES);
        }
        if (!allowShrink && maxTeamId <= TEAM_NEUTRAL) {
            return;
        }
        int teamArraySize = maxTeamId + TEAM_ALL_NEUTRAL;
        PlayerTeam[] resizedTeams = new PlayerTeam[teamArraySize];
        for (int index = 0; index < teamColorArray.length; index++) {
            PlayerTeam playerTeam = teamColorArray[index];
            if (index < resizedTeams.length) {
                resizedTeams[index] = playerTeam;
            }
        }
        teamColorArray = resizedTeams;
        TEAM_NEUTRAL = maxTeamId;
        TEAM_ENEMIES = teamArraySize;
    }

    /* JADX INFO: renamed from: a */
    public static String getTeamSlotLabel(int i) {
        return i == 0 ? "A" : i == 1 ? "B" : i == 2 ? "C" : i == 3 ? "D" : i == 4 ? "E" : i == 5 ? "F" : i == 6 ? "G" : i == 7 ? "H" : i == 8 ? "I" : i == 9 ? "J" : i == 10 ? "K" : i == -3 ? "S" : VariableScope.nullOrMissingString + i;
    }

    /* JADX INFO: renamed from: h */
    public String getTeamSlotLabel() {
        return getTeamSlotLabel(this.teamColorId);
    }

    /* JADX INFO: renamed from: i */
    public void resetVictoryAndSurrenderState() {
        this.isTeamVictory = false;
        this.teamSurrenderTriggered = false;
        this.surrenderVoteTimeMillis = -9999;
    }

    /* JADX INFO: renamed from: j */
    public boolean hasTeamVictory() {
        return this.isTeamVictory;
    }

    /* JADX INFO: renamed from: k */
    public boolean hasSurrenderVote() {
        return this.surrenderVoteTimeMillis >= 0;
    }

    /* JADX INFO: renamed from: l */
    public void recordSurrenderVote() {
        this.surrenderVoteTimeMillis = GameEngine.getInstance().gameTimeMillis;
    }

    /* JADX INFO: renamed from: m */
    public boolean canVoteToSurrender() {
        GameEngine gameEngine = GameEngine.getInstance();
        // A worker's viewer socket does not determine room membership or its surrender quorum.
        boolean disconnectedFromRoom = gameEngine.networkEngine.mapWorkerAdmission == null && isTeamDisconnected();
        if (((this.isTeamDefeatedTech || this.isTeamWipedOut) && !gameEngine.networkEngine.roomSettings.sharedControl) || this.isTeamSpectator || disconnectedFromRoom) {
            return false;
        }
        if (this.isTeamAutoStartQueued && !hasSurrenderVote()) {
            return false;
        }
        return true;
    }

    /* JADX INFO: renamed from: b */
    public static int getSurrenderVoteCount(int teamColorId) {
        int i2 = 0;
        for (int i3 = 0; i3 < TEAM_NEUTRAL; i3++) {
            PlayerTeam playerTeam = teamColorArray[i3];
            if (playerTeam != null && playerTeam.teamColorId == teamColorId && playerTeam.hasSurrenderVote() && playerTeam.canVoteToSurrender()) {
                i2++;
            }
        }
        return i2;
    }

    /* JADX INFO: renamed from: c */
    public static int getSurrenderEligibleCount(int teamColorId) {
        int i2 = 0;
        for (int i3 = 0; i3 < TEAM_NEUTRAL; i3++) {
            PlayerTeam playerTeam = teamColorArray[i3];
            if (playerTeam != null && playerTeam.teamColorId == teamColorId && playerTeam.canVoteToSurrender()) {
                i2++;
            }
        }
        return i2;
    }

    /* JADX INFO: renamed from: n */
    public static void resetAllTeamStates() {
        for (int i = 0; i < TEAM_NEUTRAL; i++) {
            PlayerTeam playerTeam = teamColorArray[i];
            if (playerTeam != null) {
                playerTeam.resetTeamState();
            }
        }
        resetSpecialTeamStates();
    }

    /* JADX INFO: renamed from: o */
    public static void clearSurrenderVotes() {
        for (int index = 0; index < TEAM_NEUTRAL; index++) {
            PlayerTeam playerTeam = teamColorArray[index];
            if (playerTeam != null) {
                playerTeam.surrenderVoteTimeMillis = -9999;
            }
        }
    }

    public static void triggerSurrender(int i) {
        GameEngine gameEngine = GameEngine.getInstance();
        if (!gameEngine.networkEngine.isServer || gameEngine.replayEngine.isReplaying()) {
            return;
        }
        for (int i2 = 0; i2 < TEAM_NEUTRAL; i2++) {
            PlayerTeam playerTeam = teamColorArray[i2];
            if (playerTeam != null && playerTeam.teamColorId == i && !playerTeam.teamSurrenderTriggered) {
                playerTeam.teamSurrenderTriggered = true;
                Command commandCreateCommand = gameEngine.commandController.createCommand();
                commandCreateCommand.team = playerTeam;
                commandCreateCommand.isSystemAction = true;
                commandCreateCommand.systemActionType = 100;
                gameEngine.networkEngine.scheduleNetworkCommand(commandCreateCommand);
            }
        }
    }

    /* JADX INFO: renamed from: e */
    public static void pruneExpiredSurrenderVotes(int teamColorId) {
        int latestSurrenderVoteTime = -9999;
        for (int index = 0; index < TEAM_NEUTRAL; index++) {
            PlayerTeam playerTeam = teamColorArray[index];
            if (playerTeam != null && playerTeam.teamColorId == teamColorId && playerTeam.hasSurrenderVote() && playerTeam.canVoteToSurrender() && playerTeam.surrenderVoteTimeMillis > latestSurrenderVoteTime) {
                latestSurrenderVoteTime = playerTeam.surrenderVoteTimeMillis;
            }
        }
        if (latestSurrenderVoteTime >= 0 && GameViewUtils.hasTimerElapsed(latestSurrenderVoteTime, 120000)) {
            for (PlayerTeam playerTeam : teamColorArray) {
                if (playerTeam != null && playerTeam.teamColorId == teamColorId) {
                    playerTeam.surrenderVoteTimeMillis = -9999;
                }
            }
        }
    }

    public boolean canShareControlWith(PlayerTeam playerTeam) {
        if (isSharedControlEnabled() && playerTeam != null && isSameTeam(playerTeam)) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: p */
    public boolean isSharedControlEnabled() {
        if (this.isTeamConnectionActive || this.isTeamNetworkActive) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: q */
    public boolean isCurrentPlayerTeam() {
        if (GameEngine.getInstance().playerTeam == this) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: c */
    public void setHostTeam(boolean z) {
        if (z) {
            this.hostTeamFlag = 1;
        } else {
            this.hostTeamFlag = 0;
        }
    }

    /* JADX INFO: renamed from: r */
    public boolean isHostTeam() {
        return this.hostTeamFlag == 1;
    }

    /* JADX INFO: renamed from: a */
    public final int getUnitCount(boolean z, boolean z2) {
        TeamUnitStats teamUnitStats = this.teamStatistics;
        int i = teamUnitStats.completedUnitCount;
        if (z) {
            i += teamUnitStats.incompleteUnitCount;
        }
        if (z2) {
            i += teamUnitStats.factoryQueueCount;
        }
        return i;
    }

    /* JADX INFO: renamed from: s */
    public final int getTotalUnitCountIncludingQueued() {
        return this.teamStatistics.completedUnitCount + this.teamStatistics.incompleteUnitCount + this.teamStatistics.factoryQueueCount;
    }

    public int getTeamUnitCountInt() {
        return this.teamStatistics.unitCount;
    }

    public int getTeamBuildingCountInt() {
        return this.teamStatistics.a;
    }

    /* JADX INFO: renamed from: a */
    public final int getUnitCountWithTag(AnimationTag animationTag, boolean z, boolean z2) {
        TeamUnitStats teamUnitStats = this.teamStatistics;
        if (teamUnitStats.totalUnitCount == 0) {
            return 0;
        }
        AnimationTagEntry animationTagEntryA = null;
        AnimationTagList animationTagList = teamUnitStats.p;
        AnimationTagEntry[] animationTagEntryArr = animationTagList.b;
        int i = 0;
        int i2 = animationTagList.c;
        while (true) {
            if (i >= i2) {
                break;
            }
            AnimationTagEntry animationTagEntry = animationTagEntryArr[i];
            if (animationTagEntry.a != animationTag) {
                i++;
            } else {
                animationTagEntryA = animationTagEntry;
                break;
            }
        }
        if (animationTagEntryA == null) {
            animationTagEntryA = teamUnitStats.a(animationTag);
            if (animationTagEntryA.e > 50) {
                animationTagList.a(animationTagEntryA);
            }
            animationTagEntryA.e = (short) (animationTagEntryA.e + 1);
        }
        int i3 = animationTagEntryA.b;
        if (z) {
            i3 += animationTagEntryA.c;
        }
        if (z2) {
            i3 += animationTagEntryA.d;
        }
        return i3;
    }

    /* JADX INFO: renamed from: t */
    public boolean hasTeamStatsCacheMismatch() {
        boolean z = false;
        TeamUnitStats teamUnitStatsE = computeTeamUnitStats(false);
        if (this.teamStatistics.unitCount != teamUnitStatsE.unitCount) {
            GameEngine.logColored("unitCountExcludingBuildingsIncludingQueued: " + this.teamStatistics.unitCount + "!=" + teamUnitStatsE.unitCount + " (team:" + this.teamId + " fails: " + this.teamStatsMismatchCount + ")");
            this.teamStatsMismatchCount++;
            z = true;
        }
        if (this.teamStatistics.a != teamUnitStatsE.a) {
            GameEngine.logColored("unitsMax: " + this.teamStatistics.a + "!=" + teamUnitStatsE.a + " (team:" + this.teamId + " fails: " + this.teamStatsMismatchCount + ")");
            this.teamStatsMismatchCount++;
            z = true;
        }
        if (this.teamStatistics.creditIncomeRate != teamUnitStatsE.creditIncomeRate) {
            GameEngine.logColored("incomeRate: " + this.teamStatistics.creditIncomeRate + "!=" + teamUnitStatsE.creditIncomeRate + " (team:" + this.teamId + " fails: " + this.teamStatsMismatchCount + ")");
            this.teamStatsMismatchCount++;
            z = true;
        }
        if (this.teamStatistics.incompleteUnitCount != teamUnitStatsE.incompleteUnitCount) {
            GameEngine.logColored("incompleteUnitCountOfAllTypes: " + this.teamStatistics.incompleteUnitCount + "!=" + teamUnitStatsE.incompleteUnitCount + " (team:" + this.teamId + " fails: " + this.teamStatsMismatchCount + ")");
            this.teamStatsMismatchCount++;
            z = true;
        }
        if (this.teamStatistics.factoryQueueCount != teamUnitStatsE.factoryQueueCount) {
            GameEngine.logColored("queuedCountOfAllTypes: " + this.teamStatistics.factoryQueueCount + "!=" + teamUnitStatsE.factoryQueueCount + " (team:" + this.teamId + " fails: " + this.teamStatsMismatchCount + ")");
            this.teamStatsMismatchCount++;
            z = true;
        }
        if (this.teamStatistics.completedUnitCount != teamUnitStatsE.completedUnitCount) {
            GameEngine.logColored("unitCountOfAllTypesOnlyCompleted: " + this.teamStatistics.completedUnitCount + "!=" + teamUnitStatsE.completedUnitCount + " (team:" + this.teamId + " fails: " + this.teamStatsMismatchCount + ")");
            this.teamStatsMismatchCount++;
            z = true;
        }
        if (!this.teamStatistics.h.contentEquals(teamUnitStatsE.h)) {
            GameEngine.logColored("customIncomeRate: " + this.teamStatistics.h + "!=" + teamUnitStatsE.h + " (team:" + this.teamId + " fails: " + this.teamStatsMismatchCount + ")");
            GameEngine.logColored("currentCaches:" + this.teamStatistics.h.formatText(false, true, 30, true, true));
            GameEngine.logColored("targetUnitCache:" + teamUnitStatsE.h.formatText(false, true, 30, true, true));
            this.teamStatsMismatchCount++;
            z = true;
        }
        if (!this.teamStatistics.l.contentEquals(teamUnitStatsE.l)) {
            GameEngine.logColored("streamingRateNegative (team:" + this.teamId + " fails: " + this.teamStatsMismatchCount + ")");
            GameEngine.logColored("currentCaches:" + this.teamStatistics.l.formatText(false, true, 30, true, true));
            GameEngine.logColored("targetUnitCache:" + teamUnitStatsE.l.formatText(false, true, 30, true, true));
            this.teamStatsMismatchCount++;
            z = true;
        }
        if (!this.teamStatistics.k.contentEquals(teamUnitStatsE.k)) {
            GameEngine.logColored("streamingRatePositive (team:" + this.teamId + " fails: " + this.teamStatsMismatchCount + ")");
            GameEngine.logColored("currentCaches:" + this.teamStatistics.k.formatText(false, true, 30, true, true));
            GameEngine.logColored("targetUnitCache:" + teamUnitStatsE.k.formatText(false, true, 30, true, true));
            this.teamStatsMismatchCount++;
            z = true;
        }
        if (z) {
        }
        return z;
    }

    private TeamUnitStats computeTeamUnitStats(boolean z) {
        GameEngine gameEngine = GameEngine.getInstance();
        TeamUnitStats teamUnitStats = new TeamUnitStats();
        teamUnitStats.a = gameEngine.currentUnitCap;
        BaseUnit[] baseUnitArrA = BaseUnit.bE.a();
        int size = BaseUnit.bE.size();
        for (int i = 0; i < size; i++) {
            BaseUnit baseUnit = baseUnitArrA[i];
            if (baseUnit.team == this && !baseUnit.isTransferUnavailable()) {
                teamUnitStats.a(baseUnit);
                if (z) {
                    baseUnit.isHidden = true;
                }
            }
        }
        if (teamUnitStats.a > gameEngine.maxUnitCap) {
            teamUnitStats.a = gameEngine.maxUnitCap;
        }
        return teamUnitStats;
    }

    public void refreshTeamStats(boolean z) {
        if (!z && !this.isTeamReady) {
            return;
        }
        this.teamStatistics = computeTeamUnitStats(true);
        this.isTeamReady = false;
        if (this.maxNonBuildingUnitCountIncludingQueued < this.teamStatistics.unitCount) {
            this.maxNonBuildingUnitCountIncludingQueued = this.teamStatistics.unitCount;
        }
        if (!this.isTeamControlledByAI && this.teamStatistics.hasAdvancedUnit) {
            this.isTeamControlledByAI = true;
        }
        if (!this.isTeamActive && getTotalUnitCountIncludingQueued() > 0) {
            this.isTeamActive = true;
        }
        onTeamActivated();
    }

    /* JADX INFO: renamed from: u */
    public int getEconomyScaledIncomeRate() {
        return (int) (this.teamStatistics.creditIncomeRate * getEconomyMultiplier());
    }

    /* JADX INFO: renamed from: v */
    public int getScaledIncomeRate() {
        return (int) ((getEconomyScaledIncomeRate() * getSpectatorEnergyFactor()) + 0.5f);
    }

    /* JADX INFO: renamed from: a */
    public int getResourceDrainRate(Resource resource) {
        return 0 - ((int) this.teamStatistics.l.getAmount(resource));
    }

    public int getResourceIncomeRate(Resource resource) {
        int iA;
        if (resource == Resource.D) {
            iA = this.teamStatistics.creditIncomeRate;
        } else {
            iA = (int) this.teamStatistics.h.getAmount(resource);
        }
        int iA2 = iA + ((int) this.teamStatistics.k.getAmount(resource));
        GameEngine.getInstance();
        boolean z = false;
        if (resource == Resource.D) {
            z = true;
        }
        if (z) {
            iA2 = (int) (iA2 * getEconomyMultiplier());
        }
        return iA2;
    }

    /* JADX INFO: renamed from: w */
    public int getNonBuildingUnitCountIncludingQueued() {
        return this.teamStatistics.unitCount;
    }

    /* JADX INFO: renamed from: x */
    public int getUnitCap() {
        return this.teamStatistics.a;
    }

    /* JADX INFO: renamed from: y */
    public String getPlayerListTeamSuffix() {
        int teamId = getTeamId();
        if (teamId == -99 || this.isTeamSpectator) {
            return VariableScope.nullOrMissingString;
        }
        if (teamId == -2 || teamId == -1) {
            return "(disconnected)";
        }
        return "(" + teamId + ")";
    }

    public String formatTeamStatusLabel() {
        int teamId = getTeamId();
        if (teamId == -99) {
            return "HOST";
        }
        if (this.isTeamSpectator) {
            return "-";
        }
        if (teamId == -1) {
            return "N/A";
        }
        if (teamId == -2) {
            return "-";
        }
        if (isHostTeam()) {
            return teamId + " (HOST)";
        }
        return VariableScope.nullOrMissingString + teamId;
    }

    /* JADX INFO: renamed from: A */
    public int getTeamId() {
        if (this.teamLastPingTime == -1) {
            return -2;
        }
        if (this.teamLastPingTime < System.currentTimeMillis() - 5000) {
            return -1;
        }
        return this.teamNetworkId;
    }

    /* JADX INFO: renamed from: B */
    public boolean isTeamDisconnected() {
        if (this.teamLastPingTime != -99 && this.teamLastPingTime != -1 && this.teamLastPingTime < System.currentTimeMillis() - 15000) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: P */
    public static void markTeamStatsDirtyFromMetadataChange() {
        if (GameEngine.getInstance().isNetworkGameActive()) {
            GameEngine.log("Skipping updateAllCachesFromChangedMetadata due to desync risk");
            return;
        }
        for (int i = 0; i < TEAM_NEUTRAL; i++) {
            PlayerTeam playerTeam = teamColorArray[i];
            if (playerTeam != null) {
                playerTeam.isTeamReady = true;
            }
        }
    }

    /* JADX INFO: renamed from: C */
    public final int getTeamColorId() {
        if (this.isTeamLocked) {
            return this.teamPingTime;
        }
        GameEngine gameEngine = GameEngine.getInstance();
        if ((gameEngine.networkEngine.networkGameActive || gameEngine.replayEngine.isActive()) && !gameEngine.networkEngine.singleplayerServer) {
            if (this.teamAIDifficultyOverride != null && this.teamAIDifficultyOverride.intValue() != this.teamPingTime) {
                logTeam("aiDifficultyOverride:  " + this.teamAIDifficultyOverride + "!=" + this.teamPingTime);
            }
            return this.teamPingTime;
        }
        if (this.teamAIDifficultyOverride != null) {
            return this.teamAIDifficultyOverride.intValue();
        }
        return GameEngine.getInstance().settingsEngine.aiDifficulty;
    }

    /* JADX INFO: renamed from: D */
    public final float getEconomyMultiplier() {
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine.isInGameOrLobby()) {
            return gameEngine.networkEngine.roomSettings.incomeMultiplier;
        }
        return 1.0f;
    }

    /* JADX INFO: renamed from: E */
    public final float getSpectatorEnergyFactor() {
        float f;
        if (!this.isTeamSpectator) {
            return 1.0f;
        }
        int teamColorId = getTeamColorId();
        if (teamColorId > 0) {
            f = 1.0f + (teamColorId * 0.4f);
        } else {
            f = 1.0f + (teamColorId * 0.3f);
        }
        if (teamColorId == 3) {
            f += 1.5f;
        }
        if (f < 0.1f) {
            f = 0.1f;
        }
        return f;
    }

    /** 结算本帧收入；观战者按观战系数获得信用点。 */
    public final void addIncome(float income) {
        if (!this.isTeamSpectator) {
            addCreditsWithEconomyMultiplier(income);
        } else {
            addCreditsWithEconomyMultiplier(getSpectatorEnergyFactor() * income);
        }
    }

    /** 应用当前经济倍率后增加信用点。 */
    /* JADX INFO: renamed from: c */
    public final void addCreditsWithEconomyMultiplier(float income) {
        addCredits(income * getEconomyMultiplier());
    }

    /** 直接增加信用点，并限制在反编译版本使用的上限内。 */
    public final void addCredits(float amount) {
        this.credits += amount;
        if (this.credits > MAX_CREDITS) {
            this.credits = MAX_CREDITS;
        }
    }

    /** 信用点上限，保持与反编译版本一致，避免改变联机同步结果。 */
    private static final double MAX_CREDITS = 9.99999999E8d;

    /* JADX INFO: renamed from: F */
    public static void resetTeamRegistry() {
        try {
            setMaxTeamId(10, true);
            for (int i = 0; i < teamColorArray.length; i++) {
                teamColorArray[i] = null;
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    /* JADX INFO: renamed from: a */
    public static GameTeam findGameTeamBySharedControlId(String str) {
        if (str == null || str.equals(VariableScope.nullOrMissingString)) {
            GameEngine.logColored("findExistingPlayer: No clientId id");
            return null;
        }
        for (int i = 0; i < teamColorArray.length; i++) {
            PlayerTeam playerTeam = teamColorArray[i];
            if (playerTeam != null && str.equals(playerTeam.teamSharedControlType)) {
                if (playerTeam instanceof GameTeam) {
                    return (GameTeam) playerTeam;
                }
                GameEngine.logColored("Player:" + i + " with matching clientId is not an instanceof player");
            }
        }
        return null;
    }

    public static GameTeam findGameTeamByAiHint(String str) {
        if (str == null || str.equals(VariableScope.nullOrMissingString)) {
            GameEngine.logColored("No id");
            return null;
        }
        for (int i = 0; i < teamColorArray.length; i++) {
            PlayerTeam playerTeam = teamColorArray[i];
            if (playerTeam != null && str.equals(playerTeam.teamAIHint)) {
                if (playerTeam instanceof GameTeam) {
                    return (GameTeam) playerTeam;
                }
                GameEngine.logColored("Player:" + i + " with matching clientId is not an instanceof player");
            }
        }
        return null;
    }

    /* JADX INFO: renamed from: G */
    public static int getFirstFreePlayerTeamId() {
        for (int i = 0; i < TEAM_NEUTRAL; i++) {
            if (teamColorArray[i] == null) {
                return i;
            }
        }
        return -1;
    }

    /* JADX INFO: renamed from: H */
    public static int getFirstFreeTeamSlotId() {
        for (int i = TEAM_NEUTRAL; i < TEAM_ENEMIES; i++) {
            if (teamColorArray[i] == null) {
                return i;
            }
        }
        for (int i2 = TEAM_NEUTRAL - 1; i2 >= 0; i2--) {
            if (teamColorArray[i2] == null) {
                return i2;
            }
        }
        return -1;
    }

    /* JADX INFO: renamed from: I */
    public void removeFromTeamRegistry() {
        for (int i = 0; i < teamColorArray.length; i++) {
            if (teamColorArray[i] == this) {
                teamColorArray[i] = null;
            }
        }
    }

    public PlayerTeam() {
        this.teamId = -1;
        this.MODDER_CREDITS_WARNING = "Note to modifiers: Changing credits will not allow you to cheat in multiplayer games, but it will only break sync";
        this.credits = 4000.0d;
        this.energy = 0.0d;
        this.teamUnitCount = 0;
        this.teamCommandCenter = DummyNonUnitWithTeam.a(this);
        this.teamPrimaryUnit = DummyNonUnitWithTeam.a(this);
        this.isTeamDefeated = false;
        this.assignedTeamColorIndex = -1;
        this.surrenderVoteTimeMillis = -9999;
        this.teamVictoryCleanupStartTimeMillis = -9999;
        this.synchronizationLock = new Object();
        this.isTeamReady = true;
        this.teamStatistics = new TeamUnitStats();
        this.teamNetworkId = -1;
        this.teamLastPingTime = -1L;
        this.teamLastConnectionTime = -1L;
        this.teamPingCount = -1;
        this.teamSortIndex = 0;
        this.teamColorPaint = new GamePaint();
        this.teamTextPaint = new GamePaint();
        this.defeatCheckDelayTicks = -2;
        this.teamAnimationSet = AnimationTag.d;
        this.customResources = new StoredResources();
        this.resourceShortageTracker = new ResourceConditionChecker();
        this.displayedCreditsCacheTimeMillis = -9999L;
        this.isTeamSpectator = this instanceof AIController;
    }

    public PlayerTeam(int i) {
        this(i, true);
    }

    public PlayerTeam(int i, boolean z) {
        this();
        assignTeamId(i, z);
    }

    /* JADX INFO: renamed from: f */
    public void setTeamId(int i) {
        assignTeamId(i, true);
    }

    public void assignTeamId(int i, boolean z) {
        if (this.teamId != i) {
            if (z) {
                removeFromTeamRegistry();
            }
            this.teamId = i;
            this.teamColorId = i;
            if (z && i != -3) {
                PlayerTeam playerTeam = teamColorArray[i];
                if (playerTeam != null) {
                    playerTeam.logTeam("Being replaced");
                }
                teamColorArray[i] = this;
            }
            refreshTeamColorPaints();
        }
    }

    /* JADX INFO: renamed from: J */
    public void refreshTeamColorPaints() {
        int teamColorArgb = getTeamColorArgb();
        this.teamColorPaint.b(teamColorArgb);
        this.teamTextPaint.b(ArgbColor.a(ArgbColor.a(teamColorArgb), (int) (ArgbColor.b(teamColorArgb) * 0.5f), (int) (ArgbColor.c(teamColorArgb) * 0.5f), (int) (ArgbColor.d(teamColorArgb) * 0.5f)));
    }

    /* JADX INFO: renamed from: a */
    public boolean hasCredits(double d) {
        if (this.credits >= d || d == 0.0d) {
            return true;
        }
        return false;
    }

    /* JADX INFO: renamed from: g */
    public boolean hasCreditsIncludingAntiLagCredit(int i) {
        if (this.credits + this.energy >= i || i == 0) {
            return true;
        }
        return false;
    }

    public final boolean isEnemyTeam(PlayerTeam playerTeam) {
        return (playerTeam == TEAM_ALL || this == TEAM_ALL || this.teamColorId == playerTeam.teamColorId) ? false : true;
    }

    public final boolean isSameTeam(PlayerTeam playerTeam) {
        if (playerTeam == TEAM_ALL && this == TEAM_ALL) {
            return true;
        }
        return (playerTeam == TEAM_ALL || this == TEAM_ALL || this.teamColorId != playerTeam.teamColorId) ? false : true;
    }

    /* JADX INFO: renamed from: K */
    public int getTeamColorArgb() {
        return getTeamColorArgbByIndex(getTeamColorIndex());
    }

    /* JADX INFO: renamed from: L */
    public static void loadTeamColorSettings() {
        GameEngine gameEngine = GameEngine.getInstance();
        try {
            parseTeamColors(gameEngine.settingsEngine.teamColors);
        } catch (IllegalArgumentException e) {
            GameEngine.log("initColors: Failed to read setting: '" + gameEngine.settingsEngine.teamColors + "': " + e.getMessage(), (Throwable) e);
            parseTeamColors("#00ff00,#d02013,#0463f3,#ffff40,#00ffff,#d0f8f7,#000000,#ff00ea,#ff7f18,#9368c4");
        }
        try {
            parseTeamColorNames(gameEngine.settingsEngine.teamColorsNames);
        } catch (IllegalArgumentException e2) {
            GameEngine.log("initColors: Failed to read setting: '" + gameEngine.settingsEngine.teamColorsNames + "': " + e2.getMessage(), (Throwable) e2);
            parseTeamColorNames("GREEN,RED,BLUE,YELLOW,CYAN,WHITE,BLACK,PINK,ORANGE,PURPLE");
        }
    }

    private static void parseTeamColors(String str) {
        String[] strArrSplit = str.split(",");
        if (strArrSplit.length != 10) {
            throw new IllegalArgumentException("Expected 10 hex colors");
        }
        for (int i = 0; i < 10; i++) {
            teamColorIds[i] = ArgbColor.a(strArrSplit[i]);
        }
    }

    private static void parseTeamColorNames(String str) {
        String[] strArrSplit = str.split(",");
        if (strArrSplit.length != 10) {
            throw new IllegalArgumentException("Expected 10 team color names");
        }
        for (int i = 0; i < 10; i++) {
            teamColorNames[i] = strArrSplit[i];
        }
    }

    /* JADX INFO: renamed from: M */
    public int getTeamSlotColorArgb() {
        if (this.teamColorId == -3) {
            return getTeamColorArgbByIndex(-3);
        }
        return getTeamSlotColorArgbForId(this.teamId);
    }

    public static int getTeamSlotColorArgbForId(int i) {
        if (i >= TEAM_NEUTRAL) {
            return getTeamColorArgbByIndex(-3);
        }
        return getTeamColorArgbByIndex(i % 2);
    }

    public static int getTeamColorArgbByIndex(int i) {
        if (i >= 0 && i < 10) {
            return teamColorIds[i];
        }
        if (i == -3) {
            return ArgbColor.a(SlickToAndroidKeycodes.AndroidCodes.KEYCODE_PROG_YELLOW, 90, 90, 90);
        }
        return -7829368;
    }

    /* JADX INFO: renamed from: N */
    public String getTeamColorDisplayName() {
        if (this.teamId == -1 || this.teamId == -2) {
            return "GRAY";
        }
        return getTeamColorNameByIndex(getTeamColorIndex());
    }

    public static String getTeamColorNameByIndex(int i) {
        if (i >= 0 && i < 10) {
            return teamColorNames[i];
        }
        return "GRAY";
    }

    /* JADX INFO: renamed from: a */
    public static Texture[] getTeamColorTextures(Texture texture) {
        return getTeamColorTextures(texture, ColorMode.pureGreen, false);
    }

    /* JADX INFO: renamed from: a */
    public static Texture[] getTeamColorTextures(Texture texture, ColorMode colorMode, boolean z) {
        if (!z || texture.A()) {
            return buildRecoloredTeamTextures(texture, colorMode);
        }
        return createTeamColorTextures(texture, colorMode);
    }

    public static Texture[] createTeamColorTextures(Texture texture, ColorMode colorMode) {
        Texture[] textureArr = new Texture[10];
        if ((GameEngine.isNonAndroidVersion && !GameEngine.isPCOrIOSVersion) || colorMode == ColorMode.disabled || texture.A()) {
            for (int i = 0; i < textureArr.length; i++) {
                textureArr[i] = texture;
            }
            return textureArr;
        }
        Texture[] textureArrA = texture.a(colorMode);
        if (textureArrA != null) {
            return textureArrA;
        }
        for (int i2 = 0; i2 < textureArr.length; i2++) {
            int i3 = getTeamColorArgbByIndex(i2);
            if (i2 == 0) {
                textureArr[i2] = texture;
            } else {
                textureArr[i2] = new TeamColorTexture(texture, i3, colorMode, i2);
            }
        }
        texture.a(colorMode, textureArr);
        return textureArr;
    }

    public static Texture[] buildRecoloredTeamTextures(Texture texture, ColorMode colorMode) {
        Texture[] textureArr = new Texture[10];
        if ((GameEngine.isNonAndroidVersion && !GameEngine.isPCOrIOSVersion) || colorMode == ColorMode.disabled || texture.A()) {
            for (int i = 0; i < textureArr.length; i++) {
                textureArr[i] = texture;
            }
            return textureArr;
        }
        Texture[] textureArrA = texture.a(colorMode);
        if (textureArrA != null) {
            return textureArrA;
        }
        PerformanceProfiler performanceProfiler = GameEngine.getInstance().performanceProfiler;
        performanceProfiler.a(ProfilerSection.init_unitcolour);
        int[] teamColors = new int[10];
        int[] teamIndexes = new int[10];
        for (int i = 0; i < teamColors.length; i++) {
            teamColors[i] = getTeamColorArgbByIndex(i);
            teamIndexes[i] = i;
        }
        texture.j();
        int[] sourcePixels = texture.getArgbPixelsCopy();
        for (int i = 1; i < textureArr.length; i++) {
            textureArr[i] = texture.a(texture.m(), texture.l(), false);
            textureArr[i].a("color(" + i + "):" + texture.a());
        }
        if (sourcePixels != null) {
            for (int i = 1; i < textureArr.length; i++) {
                int[] coloredPixels = new int[sourcePixels.length];
                int teamColor = teamColors[i];
                for (int pixelIndex = 0; pixelIndex < sourcePixels.length; pixelIndex++) {
                    int sourceColor = sourcePixels[pixelIndex];
                    if (colorMode == ColorMode.hueAdd) {
                        coloredPixels[pixelIndex] = TeamColoring.hueAdd(sourceColor, teamColor);
                    } else if (colorMode == ColorMode.hueShift) {
                        coloredPixels[pixelIndex] = TeamColoring.hueShift(sourceColor, teamColor);
                    } else {
                        coloredPixels[pixelIndex] = TeamColoring.pureGreen(sourceColor, teamColor);
                    }
                }
                textureArr[i].setCommittedArgbPixels(coloredPixels);
            }
        } else {
            if (colorMode == ColorMode.hueAdd) {
                applyHueAddColoring(texture, textureArr, teamColors);
            } else if (colorMode == ColorMode.hueShift) {
                applyHueShiftColoring(texture, textureArr, teamColors, teamIndexes);
            } else {
                applyPureGreenColoring(texture, textureArr, teamColors);
            }
        }
        for (Texture teamTexture : textureArr) {
            if (teamTexture != null) {
                teamTexture.p();
                teamTexture.s();
            }
        }
        texture.r();
        textureArr[0] = texture;
        performanceProfiler.b(ProfilerSection.init_unitcolour);
        texture.a(colorMode, textureArr);
        return textureArr;
    }

    public static void applyPureGreenColoring(Texture texture, Texture[] textureArr, int[] teamColors) {
        int width = texture.m();
        int height = texture.l();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int color = texture.a(x, y);
                for (int i = 0; i < textureArr.length; i++) {
                    if (textureArr[i] != null) {
                        textureArr[i].a(x, y, TeamColoring.pureGreen(color, teamColors[i]));
                    }
                }
            }
        }
    }

    public static void applyHueShiftColoring(Texture texture, Texture[] textureArr, int[] teamColors, int[] teamIndexes) {
        int width = texture.m();
        int height = texture.l();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int color = texture.a(x, y);
                for (int i = 0; i < textureArr.length; i++) {
                    if (textureArr[i] != null) {
                        textureArr[i].a(x, y, TeamColoring.hueShift(color, teamColors[i]));
                    }
                }
            }
        }
    }

    public static void applyHueAddColoring(Texture texture, Texture[] textureArr, int[] teamColors) {
        int width = texture.m();
        int height = texture.l();
        for (int x = 0; x < width; x++) {
            for (int y = 0; y < height; y++) {
                int color = texture.a(x, y);
                for (int i = 0; i < textureArr.length; i++) {
                    if (textureArr[i] != null) {
                        textureArr[i].a(x, y, TeamColoring.hueAdd(color, teamColors[i]));
                    }
                }
            }
        }
    }

    public static PlayerTeam getTeamById(int i) {
        if (i == -1) {
            return TEAM_ALL;
        }
        if (i == -2) {
            return TEAM_UNKNOWN;
        }
        if (i >= TEAM_ENEMIES) {
            GameEngine.logWarningAndStack("team index too high: " + i);
            return null;
        }
        if (i < 0) {
            GameEngine.logWarningAndStack("team index too low: " + i);
            return null;
        }
        return teamColorArray[i];
    }

    public void updateDefeatCheck(float f) {
        GameEngine gameEngine = GameEngine.getInstance();
        if (gameEngine.missionEngine != null && gameEngine.missionEngine.linkedWorldState != null) return;
        if (this.defeatCheckDelayTicks > 0) {
            this.defeatCheckDelayTicks--;
            return;
        }
        if (this.defeatCheckDelayTicks == -2) {
            this.defeatCheckDelayTicks = this.teamId;
        } else {
            this.defeatCheckDelayTicks = 10;
        }
        if (!this.isTeamWipedOut && !gameEngine.replayEngine.isReplaying()) {
            boolean z = false;
            boolean z2 = false;
            boolean z3 = false;
            boolean z4 = gameEngine.networkEngine.roomSettings.sharedControl;
            boolean z5 = false;
            BaseUnit[] baseUnitArrA = BaseUnit.bE.a();
            int size = BaseUnit.bE.size();
            for (int i = 0; i < size; i++) {
                BaseUnit baseUnit = baseUnitArrA[i];
                if (baseUnit.team == this) {
                    if (!baseUnit.isExcludedFromDefeatCheck()) {
                        z = true;
                        if (!this.isTeamDefeatedTech && (baseUnit.canBuildUnits() || baseUnit.canMove())) {
                            z2 = true;
                            break;
                        }
                    } else {
                        z5 = true;
                    }
                } else if (z4 && baseUnit.team != null && baseUnit.team.isSameTeam(this) && !baseUnit.isExcludedFromDefeatCheck()) {
                    z3 = true;
                }
            }
            if (!z && !z3) {
                boolean z6 = false;
                if (z5 && gameEngine.currentTick < 100 && gameEngine.isGameStarted) {
                    z6 = true;
                }
                this.isTeamWipedOut = true;
                resetFogOfWar();
                for (BaseUnit baseUnit2 : BaseUnit.bE) {
                    if (baseUnit2.team == this && !baseUnit2.isHelperObject()) {
                        if (z6 && !baseUnit2.isDead && baseUnit2.isExcludedFromDefeatCheck()) {
                            UnitType unitTypeR = baseUnit2.getUnitType();
                            String str = baseUnit2.getUnitShortName() + " Warning: This unit got ignored in defeated check and now being removed";
                            if ((unitTypeR instanceof CustomUnitConfig) && ((CustomUnitConfig) unitTypeR).canNotBeDirectlyAttacked) {
                                str = str + " (Likely due to canNotBeDirectlyAttacked:true)";
                            }
                            NetworkEngine.showMessageToAll((String) null, str);
                        }
                        baseUnit2.markForDeath();
                    }
                }
                gameEngine.networkEngine.announceTeamWipedOut(this);
            }
            if (!z2 && !this.isTeamDefeatedTech && !this.isTeamWipedOut) {
                this.isTeamDefeatedTech = true;
                gameEngine.networkEngine.announceTeamDefeated(this);
            }
        }
    }

    /* JADX INFO: renamed from: a */
    public void onUnitBuilt(OrderableUnit orderableUnit) {
    }

    public static void broadcastUnitBuilt(OrderableUnit orderableUnit) {
        for (int i = 0; i < TEAM_NEUTRAL; i++) {
            PlayerTeam playerTeam = teamColorArray[i];
            if (playerTeam != null) {
                playerTeam.onUnitBuilt(orderableUnit);
            }
        }
    }

    public static void revealUnit(BaseUnit baseUnit) {
        if (baseUnit.pendingPortalTransfer != null) return;
        if (baseUnit.team != null && baseUnit.isHidden && baseUnit.isHighlighted) {
            PlayerTeam playerTeam = baseUnit.team;
            baseUnit.isHidden = false;
            playerTeam.teamStatistics.b(baseUnit);
            baseUnit.restoreBorrowedResources();
        }
    }

    public static void showUnit(BaseUnit baseUnit) {
        revealUnit(baseUnit);
    }

    public static void hideUnit(BaseUnit baseUnit) {
        if (baseUnit.isTransferUnavailable()) return;
        if (baseUnit.team != null && !baseUnit.isHidden && baseUnit.isHighlighted && !baseUnit.isDead) {
            baseUnit.isHidden = true;
            PlayerTeam playerTeam = baseUnit.team;
            playerTeam.teamStatistics.a(baseUnit);
            baseUnit.applyBorrowedResources();
            if (!playerTeam.isTeamControlledByAI && playerTeam.teamStatistics.hasAdvancedUnit) {
                playerTeam.isTeamControlledByAI = true;
            }
            if (!playerTeam.isTeamActive) {
                playerTeam.isTeamActive = true;
            }
            playerTeam.onTeamActivated();
        }
    }

    /* JADX INFO: renamed from: O */
    public static void markAllTeamsReady() {
        TEAM_ALL.isTeamReady = true;
        TEAM_UNKNOWN.isTeamReady = true;
        Iterator it = getTeams().iterator();
        while (it.hasNext()) {
            ((PlayerTeam) it.next()).isTeamReady = true;
        }
    }

    /* JADX INFO: renamed from: a */
    public void updateTeam(float f) {
        this.resourceShortageTrackerTimer += f;
        if (this.resourceShortageTrackerTimer > 90.0f) {
            this.resourceShortageTrackerTimer = 0.0f;
            this.resourceShortageTracker.a();
        }
        this.teamUnitCount++;
        if (this.teamUnitCount > 1000 && this.energy != 0.0d) {
            GameEngine.log("Warning: anti-lag credits is still: " + this.energy + " (force clearing)");
            this.energy = 0.0d;
        }
    }

    /**
     * 每帧推进所有队伍：资源、投降投票、胜利后的单位清理、AI 名称。
     *
     * <p>胜利清理是渐进的：胜利 2 秒后开始，前 2 秒只摧毁 2 个单位，6 秒后 20 个，
     * 10 秒后直接清空剩余单位；指挥中心总是立即被摧毁。
     */
    /* JADX INFO: renamed from: f */
    public static void updateAllTeams(float delta) {
        GameEngine gameEngine = GameEngine.getInstance();
        TEAM_ALL.updateTeam(delta);
        TEAM_UNKNOWN.updateTeam(delta);
        for (int teamIndex = 0; teamIndex < TEAM_NEUTRAL; teamIndex++) {
            PlayerTeam team = teamColorArray[teamIndex];
            if (team == null) {
                continue;
            }
            team.updateTeam(delta);
            team.updateDefeatCheck(delta);
            int surrenderVoteCount = getSurrenderVoteCount(team.teamColorId);
            if (!team.teamSurrenderTriggered && surrenderVoteCount > 0) {
                if (surrenderVoteCount >= getSurrenderEligibleCount(team.teamColorId)) {
                    triggerSurrender(team.teamColorId);
                    clearSurrenderVotes();
                } else {
                    pruneExpiredSurrenderVotes(team.teamColorId);
                }
            }
            if (team.isTeamVictory && (gameEngine.missionEngine == null
                    || gameEngine.missionEngine.linkedWorldState == null)) {
                if (team.teamVictoryCleanupStartTimeMillis < 0) {
                    team.teamVictoryCleanupStartTimeMillis = gameEngine.gameTimeMillis;
                }
                if (!team.isTeamWipedOut) {
                    int destroyedCount = 0;
                    for (BaseUnit unit : BaseUnit.bE) {
                        if (unit.team != team || unit.isHelperObject()) {
                            continue;
                        }
                        boolean shouldDestroy = false;
                        int destroyBudget = 1;
                        if (GameViewUtils.hasTimerElapsed(team.teamVictoryCleanupStartTimeMillis, 10000)) {
                            shouldDestroy = true;
                            destroyBudget = 50;
                        } else if (GameViewUtils.hasTimerElapsed(team.teamVictoryCleanupStartTimeMillis, 6000)) {
                            shouldDestroy = Utility.getDeterministicRandomInt(unit, 0, 100) > 90;
                            destroyBudget = 20;
                        } else if (GameViewUtils.hasTimerElapsed(team.teamVictoryCleanupStartTimeMillis, 2000)) {
                            shouldDestroy = Utility.getDeterministicRandomInt(unit, 0, 100) > 98;
                            destroyBudget = 2;
                        }
                        if (unit instanceof CommandCenter) {
                            shouldDestroy = true;
                        }
                        if (shouldDestroy) {
                            unit.currentHealth = -1.0f;
                            destroyedCount++;
                            if (destroyedCount > destroyBudget) {
                                break;
                            }
                        }
                    }
                }
            }
        }
        if (gameEngine.isSinglePlayerGame()
                && gameEngine.settingsEngine.aiDifficulty != cachedAiDifficultyForTeamNames) {
            gameEngine.networkEngine.updateAiTeamNames();
            cachedAiDifficultyForTeamNames = gameEngine.settingsEngine.aiDifficulty;
        }
    }

    /** 刷新队伍实例缓存并推进其资源；保留短名以兼容旧调用点。 */
    public static void tickTeams(float delta) {
        updateTeamInstances(delta);
    }

    /** 每帧刷新队伍实例缓存，并让每个实例推进自身资源/状态。 */
    public static void updateTeamInstances(float delta) {
        refreshTeamInstances();
        for (PlayerTeam team : getTeamInstances()) {
            team.refreshTeamStats(false);
        }
    }

    /* JADX INFO: renamed from: Q */
    public static void markRemainingTeamsVictorious() {
        TEAM_ALL.refreshTeamStats(false);
        for (int i = 0; i < TEAM_NEUTRAL; i++) {
            PlayerTeam playerTeam = teamColorArray[i];
            if (playerTeam != null && !playerTeam.isSpectatorTeamColor() && !playerTeam.isTeamWipedOut && !playerTeam.isTeamDefeatedTech && !playerTeam.isTeamVictory) {
                GameEngine.getInstance().networkEngine.markTeamVictorious(playerTeam);
            }
        }
    }

    public static void renderAiDebugOverlays(float f) {
        for (int i = 0; i < TEAM_NEUTRAL; i++) {
            PlayerTeam playerTeam = teamColorArray[i];
            if (playerTeam != null && (playerTeam instanceof AIController)) {
                ((AIController) playerTeam).renderDebugOverlay(f);
            }
        }
    }

    /* JADX INFO: renamed from: R */
    public int getTeamColorIndex() {
        if (this.assignedTeamColorIndex == -1) {
            return getDefaultTeamColorIndex();
        }
        return this.assignedTeamColorIndex;
    }

    /* JADX INFO: renamed from: S */
    public int getDefaultTeamColorIndex() {
        PlayerTeam playerTeam;
        if (this.teamId == -1 || this.teamId == -2) {
            return 5;
        }
        int i = this.teamId;
        if (i >= 10) {
            i %= 10;
        }
        if (TEAM_NEUTRAL > 10 && (playerTeam = GameEngine.getInstance().networkEngine.localPlayerTeam) != null && playerTeam != this && playerTeam.getTeamColorIndex() == i) {
            if (i != 5) {
                i = 5;
            } else {
                i = 4;
            }
        }
        return i;
    }

    /* JADX INFO: renamed from: T */
    public void onTeamActivated() {
    }

    public void setTeamAnimationSet(AnimationSet animationSet) {
        this.teamAnimationSet = animationSet;
    }

    /* JADX INFO: renamed from: U */
    public AnimationSet getTeamAnimationSet() {
        return this.teamAnimationSet;
    }

    public void addTeamAnimationSet(AnimationSet animationSet) {
        AnimationSet teamAnimationSet = getTeamAnimationSet();
        if (teamAnimationSet == null || teamAnimationSet.b() == 0) {
            setTeamAnimationSet(animationSet);
        } else {
            if (AnimationTag.b(teamAnimationSet, animationSet)) {
                return;
            }
            CustomUnitAnimationTags customUnitAnimationTags = new CustomUnitAnimationTags(teamAnimationSet);
            if (customUnitAnimationTags.a(animationSet)) {
                setTeamAnimationSet(customUnitAnimationTags.a());
            }
        }
    }

    public void removeTeamAnimationSet(AnimationSet animationSet) {
        AnimationSet teamAnimationSet = getTeamAnimationSet();
        if (teamAnimationSet == null || teamAnimationSet.b() == 0 || !AnimationTag.a(animationSet, teamAnimationSet)) {
            return;
        }
        CustomUnitAnimationTags customUnitAnimationTags = new CustomUnitAnimationTags(teamAnimationSet);
        if (customUnitAnimationTags.b(animationSet)) {
            setTeamAnimationSet(customUnitAnimationTags.a());
        }
    }

    /* JADX INFO: renamed from: V */
    public StoredResources getCustomResources() {
        return this.customResources;
    }

    public double getCustomResourceAmount(Resource resource) {
        return this.customResources.getAmount(resource);
    }

    public boolean matchesTeamRelation(TeamRelation teamRelation, PlayerTeam playerTeam) {
        if (teamRelation == TeamRelation.own) {
            return playerTeam == this;
        }
        if (teamRelation == TeamRelation.any) {
            return true;
        }
        if (teamRelation == TeamRelation.ally) {
            return isSameTeam(playerTeam);
        }
        if (teamRelation == TeamRelation.allyNotOwn) {
            return playerTeam != this && isSameTeam(playerTeam);
        }
        if (teamRelation == TeamRelation.enemy) {
            return isEnemyTeam(playerTeam);
        }
        if (teamRelation == TeamRelation.neutral) {
            return playerTeam == TEAM_ALL;
        }
        if (teamRelation == TeamRelation.notOwn) {
            return playerTeam != this;
        }
        throw new RuntimeException("Unsupported type: " + teamRelation);
    }

    /* JADX INFO: renamed from: d */
    public void onUnitRemoved(BaseUnit baseUnit) {
    }

    /* JADX INFO: renamed from: W */
    public void debugLogUnitCountsByType() {
        GameEngine.log("debugUnitCountByType for team:" + this.teamId);
        FastArrayList<UnitTypeCount> fastArrayList = new FastArrayList();
        BaseUnit[] baseUnitArrA = BaseUnit.bE.a();
        int size = BaseUnit.bE.size();
        for (int i = 0; i < size; i++) {
            BaseUnit baseUnit = baseUnitArrA[i];
            if (baseUnit.team == this && !baseUnit.isDead) {
                UnitType unitType = baseUnit.unitType;
                boolean z = false;
                Iterator it = fastArrayList.iterator();
                while (true) {
                    if (!it.hasNext()) {
                        break;
                    }
                    UnitTypeCount unitTypeCount = (UnitTypeCount) it.next();
                    if (unitTypeCount.unitType == unitType) {
                        unitTypeCount.count++;
                        z = true;
                        break;
                    }
                }
                if (!z) {
                    UnitTypeCount unitTypeCount2 = new UnitTypeCount();
                    unitTypeCount2.unitType = unitType;
                    unitTypeCount2.count = 1;
                    fastArrayList.add(unitTypeCount2);
                }
            }
        }
        GameEngine.log("--- Units ---");
        int i2 = 0;
        for (UnitTypeCount unitTypeCount3 : fastArrayList) {
            if (!unitTypeCount3.unitType.isIgnoredInUnitCap()) {
                GameEngine.log(unitTypeCount3.unitType.getUnitTypeDescriptionShort() + " - count:" + unitTypeCount3.count);
                i2 += unitTypeCount3.count;
            }
        }
        GameEngine.log("total:" + i2);
        GameEngine.log("--- Buildings/Ignored in count ---");
        int i3 = 0;
        for (UnitTypeCount unitTypeCount4 : fastArrayList) {
            if (unitTypeCount4.unitType.isIgnoredInUnitCap()) {
                GameEngine.log(unitTypeCount4.unitType.getUnitTypeDescriptionShort() + " - count:" + unitTypeCount4.count);
                i3 += unitTypeCount4.count;
            }
        }
        GameEngine.log("total:" + i3);
    }

    public void logTeam(String str) {
        GameEngine.log("Team(id: " + this.teamId + ", name:" + this.teamName + "):" + str);
    }

    public int countEnemyUnits(AnimationTag animationTag, boolean z, boolean z2) {
        int iCanAffordResource = 0;
        if (this == TEAM_ALL) {
            return 0;
        }
        PlayerTeam[] playerTeamArr = teamColorArray;
        int i = TEAM_NEUTRAL;
        for (int i2 = 0; i2 < i; i2++) {
            PlayerTeam playerTeam = playerTeamArr[i2];
            if (playerTeam != null && this != playerTeam && this.teamColorId != playerTeam.teamColorId) {
                if (animationTag == null) {
                    iCanAffordResource += playerTeam.getUnitCount(z, z2);
                } else {
                    iCanAffordResource += playerTeam.getUnitCountWithTag(animationTag, z, z2);
                }
            }
        }
        return iCanAffordResource;
    }

    public int countAlliedUnits(AnimationTag animationTag, boolean z, boolean z2) {
        int iCanAffordResource = 0;
        PlayerTeam[] playerTeamArr = teamColorArray;
        int i = TEAM_NEUTRAL;
        for (int i2 = 0; i2 < i; i2++) {
            PlayerTeam playerTeam = playerTeamArr[i2];
            if (playerTeam != null && this != playerTeam && isSameTeam(playerTeam)) {
                if (animationTag == null) {
                    iCanAffordResource += playerTeam.getUnitCount(z, z2);
                } else {
                    iCanAffordResource += playerTeam.getUnitCountWithTag(animationTag, z, z2);
                }
            }
        }
        return iCanAffordResource;
    }

    /* JADX INFO: renamed from: X */
    public static void syncAllTeamUnitCaps() {
        GameEngine gameEngine = GameEngine.getInstance();
        TEAM_ALL.teamStatistics.a = gameEngine.currentUnitCap;
        TEAM_UNKNOWN.teamStatistics.a = gameEngine.currentUnitCap;
        for (int i = 0; i < TEAM_NEUTRAL; i++) {
            PlayerTeam playerTeam = teamColorArray[i];
            if (playerTeam != null) {
                playerTeam.teamStatistics.a = gameEngine.currentUnitCap;
            }
        }
    }

    /* JADX INFO: renamed from: Y */
    public static void resetSpecialTeamStates() {
        TEAM_ALL.resetTeamState();
        TEAM_UNKNOWN.resetTeamState();
    }

    /* JADX INFO: renamed from: Z */
    public void resetTeamState() {
        this.isTeamActive = false;
        this.isTeamControlledByAI = false;
        this.credits = 4000.0d;
        this.energy = 0.0d;
        this.teamUnitCount = 0;
        this.defeatCheckDelayTicks = -2;
        this.teamSurrenderTriggered = false;
        this.surrenderVoteTimeMillis = -9999;
        this.isTeamVictory = false;
        this.teamVictoryCleanupStartTimeMillis = -9999;
        this.isTeamDefeatedTech = false;
        this.isTeamWipedOut = false;
        this.isTeamAlliedVictory = false;
        this.isTeamConnectionActive = false;
        this.isTeamNetworkActive = false;
        this.resourceShortageTracker.a();
        this.resourceShortageTrackerTimer = 0.0f;
        this.teamStatsMismatchCount = 0;
        this.maxNonBuildingUnitCountIncludingQueued = 0;
        this.isTeamReady = true;
        this.teamStatistics = new TeamUnitStats();
        this.teamStatistics.a = GameEngine.getInstance().currentUnitCap;
        this.teamAnimationSet = AnimationTag.d;
        this.customResources = new StoredResources();
    }

    /* JADX INFO: renamed from: aa */
    public double getDisplayedCreditsTotal() {
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (Utility.abs(this.displayedCreditsCacheTimeMillis - jCurrentTimeMillis) > 166.66666f) {
            this.displayedCreditsCacheTimeMillis = jCurrentTimeMillis;
            this.cachedDisplayedCreditsTotal = this.credits + this.energy;
        }
        return this.cachedDisplayedCreditsTotal;
    }

    /* JADX INFO: renamed from: ab */
    public StoredResources getDisplayedCustomResources() {
        return getCustomResources();
    }
}
