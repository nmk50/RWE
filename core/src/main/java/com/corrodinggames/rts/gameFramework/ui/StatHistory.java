package com.corrodinggames.rts.gameFramework.ui;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.f.ad */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/f/ad.class */
/**
 * 一组统计值的快照，用于排行榜/历史图表按比例绘制。
 * 数值数组按固定大小创建；
 * {@link #getRatio(int)} 首次调用时缓存所有正数之和。
 */
public class StatHistory {

    /** 该快照对应的历史长度/条目数（由调用方维护）。 */
    /* JADX INFO: renamed from: a */
    public int historySize;

    /** 每个队伍/条目的原始统计值。 */
    /* JADX INFO: renamed from: b */
    private int[] values;

    /** 正数总和缓存；-1 表示尚未计算。 */
    /* JADX INFO: renamed from: c */
    private int cachedTotal;

    public StatHistory(int size) {
        this.cachedTotal = -1;
        this.historySize = 0;
        this.values = new int[size];
    }

    /** 复制构造：保留数值数组，但使用调用方指定的历史长度。 */
    public StatHistory(int historySize, StatHistory source) {
        this.cachedTotal = -1;
        this.historySize = historySize;
        this.values = new int[source.values.length];
        System.arraycopy(source.values, 0, this.values, 0, this.values.length);
    }

    /** 写入某个条目的统计值。 */
    /* JADX INFO: renamed from: a */
    public void setValue(int index, int value) {
        this.values[index] = value;
    }

    /** 该条目占所有正数总和的比例；总和为 0 或条目非正时返回 0。 */
    public float getRatio(int index) {
        if (this.cachedTotal < 0) {
            this.cachedTotal = 0;
            for (int value : this.values) {
                if (value > 0) {
                    this.cachedTotal += value;
                }
            }
        }
        if (this.cachedTotal == 0 || this.values[index] <= 0) {
            return 0.0f;
        }
        return this.values[index] / (float) this.cachedTotal;
    }
}
