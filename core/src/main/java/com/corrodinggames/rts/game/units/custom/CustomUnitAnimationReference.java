package com.corrodinggames.rts.game.units.custom;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.o */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/o.class */
/** 动画配置的延迟引用：按名字查找一次后缓存。 */
public class CustomUnitAnimationReference {

    /* JADX INFO: renamed from: a */
    String animationName;

    /* JADX INFO: renamed from: b */
    AnimationConfig animationConfig;

    /* JADX INFO: renamed from: c */
    final /* synthetic */ CustomUnitConfig customUnitConfig;

    public CustomUnitAnimationReference(CustomUnitConfig customUnitConfig) {
        this.customUnitConfig = customUnitConfig;
    }

    /** 名字存在但找不到动画时抛出异常。 */
    public void validate() {
        if (this.animationName != null && resolve() == null) {
            throw new RuntimeException("Failed to find animation:" + this.animationName);
        }
    }

    /** 按名字查找并缓存动画配置。 */
    public AnimationConfig resolve() {
        if (this.animationName == null) {
            return null;
        }
        if (this.animationConfig != null) {
            return this.animationConfig;
        }
        for (AnimationConfig animationConfig : this.customUnitConfig.animations) {
            if (animationConfig.animationName.equalsIgnoreCase(this.animationName)) {
                this.animationConfig = animationConfig;
                return animationConfig;
            }
        }
        return null;
    }
}
