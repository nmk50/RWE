package com.corrodinggames.rts.game.units.custom.hooks;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.game.TeamRelation;
import com.corrodinggames.rts.game.units.BaseUnit;
import com.corrodinggames.rts.game.units.custom.*;
import com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.GraphicsEngine;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.utility.*;
import io.github.rwx.geometry.PointF;
import io.github.rwx.geometry.Rect;
import io.github.rwx.geometry.RectF;
import io.github.rwx.render.canvas.MultiplyAddColorFilter;
import io.github.rwx.render.canvas.Paint;

import java.util.ArrayList;
import java.util.Collections;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.custom.b.c */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/custom/b/c.class */
public class CustomUnitDecalRenderer extends CustomUnitRenderHook {
    FastArrayList c = new FastArrayList();
    FastArrayList d = new FastArrayList();
    FastArrayList e = new FastArrayList();
    FastArrayList f = new FastArrayList();
    FastArrayList g = new FastArrayList();
    boolean h;
    static Paint a = new Paint();
    private static GamePaint b = new GamePaint();
    static final PointF i = new PointF();
    private static final DecalListProcessor j = new DecalListProcessor(VariableScope.nullOrMissingString);
    private static final Rect k = new Rect();
    private static final RectF l = new RectF();

    /* JADX INFO: Access modifiers changed from: private */
    public static DecalDefinition c(CustomUnitConfig customUnitConfig, String str) {
        for (DecalDefinition decalDefinition : customUnitConfig.customAttachments) {
            if (str.equalsIgnoreCase(decalDefinition.a)) {
                return decalDefinition;
            }
        }
        return null;
    }

    public static DecalListProcessor a(CustomUnitConfig customUnitConfig, String str) {
        if (str == null || str.equals(VariableScope.nullOrMissingString) || str.equalsIgnoreCase("NONE")) {
            return null;
        }
        DecalListProcessor decalListProcessor = new DecalListProcessor(str);
        customUnitConfig.registerConfigProcessor(decalListProcessor);
        return decalListProcessor;
    }

    public static void a(CustomUnitConfig customUnitConfig, IniFile iniFile) throws ConfigParseException {
        DecalDefinitionParser.parse(customUnitConfig, iniFile);
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    public void b(CustomUnit customUnit, float f) {
        GameEngine.getInstance();
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    public void a(CustomUnit customUnit) {
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    public void d(CustomUnit customUnit, float f) {
        a(customUnit, f, DecalLayer.shadow, this.c);
        a(customUnit, f, DecalLayer.beforeBody, this.e);
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    public void e(CustomUnit customUnit, float f) {
        a(customUnit, f, DecalLayer.afterBody, this.f);
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    public void c(CustomUnit customUnit, float f) {
        a(customUnit, f, DecalLayer.onTop, this.d);
    }

    @Override // com.corrodinggames.rts.game.units.custom.hooks.CustomUnitRenderHook
    public void f(CustomUnit customUnit, float f) {
        a(customUnit, f, DecalLayer.beforeUI, this.g);
    }

    public static Rect a(DecalDefinition decalDefinition, DecalImageSlice decalImageSlice, Texture texture, int i2) {
        int i3 = decalImageSlice.c;
        int i4 = decalImageSlice.d;
        int i5 = 0;
        int i6 = 0;
        if (i2 > 0) {
            if (!decalDefinition.M) {
                int i7 = 0;
                int i8 = i2;
                int i9 = decalImageSlice.f;
                if (i2 >= i9) {
                    i7 = 0 + (i2 / i9);
                    i8 = i2 % i9;
                }
                i5 = i8 * i3;
                i6 = i7 * i4;
            } else {
                int i10 = i2;
                int i11 = 0;
                int i12 = decalImageSlice.e;
                if (i2 >= i12) {
                    i11 = 0 + (i2 / i12);
                    i10 = i2 % i12;
                }
                i5 = i11 * i3;
                i6 = i10 * i4;
            }
        }
        Rect rect = k;
        rect.a = i5;
        rect.b = i6;
        rect.c = i5 + i3;
        rect.d = i6 + i4;
        return rect;
    }

    public static RectF a(DecalDefinition decalDefinition, DecalImageSlice decalImageSlice, Texture texture, float f, float f2) {
        int i2 = decalImageSlice.c;
        int i3 = decalImageSlice.d;
        float f3 = f - (i2 / 2);
        float f4 = f2 - (i3 / 2);
        RectF rectF = l;
        rectF.a = f3;
        rectF.c = f3 + i2;
        rectF.b = f4;
        rectF.d = f4 + i3;
        return rectF;
    }

    public final void a(CustomUnit customUnit, float f, DecalLayer decalLayer, FastArrayList fastArrayList) {
        a(customUnit, f, decalLayer, fastArrayList, (PointF) null);
    }


    public static final void a(
            CustomUnit jx, float float2, DecalLayer fx, FastArrayList m, PointF pointF
    ) {
        int var5 = m.size;
        if (var5 != 0) {
            boolean var6 = jx.isSelected;
            boolean var7 = false;
            BaseUnit var8 = jx.getParentUnit();
            if (var8 != null) {
                if (var8.isSelected) {
                    var7 = true;
                }

                BaseUnit var9 = var8.getParentUnit();
                if (var9 != null && var9.isSelected) {
                    var7 = true;
                }
            }

            GameEngine var39 = GameEngine.getInstance();
            float var10 = var39.zoom;
            boolean var11 = fx == DecalLayer.shadow;
            Object[] var12 = m.backingArray();

            for (int var13 = 0; var13 < var5; var13++) {
                DecalDefinition var14 = (DecalDefinition) var12[var13];
                if ((!var14.b || var6 || var7) && !(var14.j > var10) && (!var14.k || jx.isAlive()) && (!var14.l || !jx.isDead)) {
                    if (var14.b) {
                        boolean var15 = var6;
                        if (var14.g && var7) {
                            var15 = true;
                        }

                        if (!var15) {
                            continue;
                        }

                        PlayerTeam var16 = var39.playerTeam;
                        PlayerTeam var17 = jx.team;
                        if (var16 != null && (var14.c && var17 != var16 || var14.d && !var17.isEnemyTeam(var39.playerTeam) || var14.e && (!var17.isSameTeam(var39.playerTeam) || var17 == var16))) {
                            continue;
                        }
                    }

                    if ((var14.F == null || var14.F.read(jx))
                            && (var14.o < 0 || jx.animationFrameIndex == var14.o)
                            && (!var14.i || var39.gameUI.canControlUnit(jx))
                            && (var14.h == TeamRelation.any || var14.h == null || var39.playerTeam == null || var39.playerTeam.matchesTeamRelation(var14.h, jx.team))
                            && (!var14.m || jx.isUnitParalyzed)
                            && (!var14.n || !jx.isUnitParalyzed)) {
                        float var18;
                        float var19;
                        float var40;
                        float var42;
                        float var44;
                        if (var14.ae != -1) {
                            LegInstance[] var20 = jx.legInstances;
                            LegConfig[] var21 = jx.unitConfig.legConfig;
                            if (var20 == null || var20.length <= var14.ae || var21 == null || var21.length <= var14.ae) {
                                continue;
                            }

                            LegInstance var22 = var20[var14.ae];
                            LegConfig var23 = var21[var14.ae];
                            var40 = jx.posX + var22.b;
                            var42 = jx.posY + var22.c;
                            var44 = jx.posZ + var22.d;
                            var18 = var22.i + var22.r + var23.R + 90.0F;
                            var19 = var22.i + var22.r + var23.R;
                            if (var14.af) {
                                float var24 = jx.rotationSpeed;
                                if (jx.unitConfig.lockLegRotationWithMainTurret) {
                                    var24 = jx.movementLevels[jx.unitConfig.mainTurretIndex].targetX;
                                }

                                float var25 = Utility.fastCos(var24);
                                float var26 = Utility.fastSin(var24);
                                float var27 = var25 * var23.k - var26 * var23.j;
                                float var28 = var26 * var23.k + var25 * var23.j;
                                float var29 = Utility.getAngleBetweenPoints(var22.b, var22.c, var27, var28);
                                float var30 = Utility.distanceSq(var22.b, var22.c, var27, var28);
                                var18 = var29 + 90.0F;
                                var19 = var29 + 90.0F;
                            }
                        } else if (var14.ag != -1) {
                            if (var14.ag >= jx.movementLevels.length) {
                                continue;
                            }

                            int var49 = var14.ag;
                            Vector3D var55 = jx.F(var49);
                            var40 = var55.x;
                            var42 = var55.y;
                            var44 = jx.posZ + var55.z;
                            var18 = jx.movementLevels[var49].targetX + 90.0F;
                            var19 = jx.movementLevels[var49].targetX;
                        } else {
                            Object var50;
                            if (var14.ac == null) {
                                var50 = jx;
                            } else {
                                var50 = var14.ac.readUnit(jx);
                                if (var50 == null) {
                                    continue;
                                }
                            }

                            var40 = ((BaseUnit) var50).posX;
                            var42 = ((BaseUnit) var50).posY;
                            var44 = ((BaseUnit) var50).posZ;
                            if (pointF != null && var14.ac == null) {
                                var40 = pointF.x;
                                var42 = pointF.y;
                                var18 = 0.0F;
                            }

                            var18 = ((BaseUnit) var50).rotationSpeed + 90.0F;
                            var19 = ((BaseUnit) var50).rotationSpeed;
                            if (var14.ac == null && jx.unitConfig.lockBodyRotationWithMainTurret) {
                                float var56 = jx.movementLevels[jx.unitConfig.mainTurretIndex].targetX;
                                var18 = var56 + 90.0F;
                                var19 = var56;
                            }
                        }

                        if (var14.Y) {
                            var18 = 0.0F;
                        }

                        if (var14.Z) {
                            var44 = 0.0F;
                        }

                        var19 += var14.ab;
                        var18 += var14.aa;
                        var40 += var14.T;
                        var42 += var14.U;
                        if (var14.W != null) {
                            var40 += var14.W.readNumber(jx);
                        }

                        if (var14.X != null) {
                            var42 += var14.X.readNumber(jx);
                        }

                        if (var14.R != 0.0F || var14.S != 0.0F) {
                            float var51 = Utility.fastCos(var19);
                            float var57 = Utility.fastSin(var19);
                            float var61 = var14.R;
                            float var65 = var14.S;
                            var40 += var51 * var65 - var57 * var61;
                            var42 += var57 * var65 + var51 * var61;
                        }

                        var44 += var14.V;
                        if (var11 && var14.C != null) {
                            GraphicsEngine var54 = var39.renderGraphicsEngine;
                            float var60 = var40 - var39.viewpointXSnapped + var14.D;
                            float var64 = var42 - var39.viewpointYSnapped + var14.E;
                            Paint var70 = jx.getSelectionPaint();
                            Texture var75 = var14.C;
                            var54.k();
                            var54.a(var18, var60, var64);
                            var54.a(var75, var60, var64, var70);
                            var54.l();
                            return;
                        }

                        if (var14.u) {
                            GraphicsEngine var52 = var39.renderGraphicsEngine;
                            float var58 = var40 - var39.viewpointXSnapped;
                            float var62 = var42 - var39.viewpointYSnapped - var44;
                            float var66 = var18;
                            Paint var68 = var14.ah;
                            if (var68 == null) {
                                var68 = jx.getRenderPaint();
                            }

                            if (var14.ai != null) {
                                float var71 = var14.ai.readNumber(jx);
                                if (var71 != 1.0F) {
                                    Paint var76 = a;
                                    var76.b(var68.e());
                                    var76.a(var68.c());
                                    int var80 = (int) (var68.f() * var71);
                                    if (var80 < 0) {
                                        var80 = 0;
                                    }

                                    if (var80 > 255) {
                                        var80 = 255;
                                    }

                                    var76.c(var80);
                                    var68 = var76;
                                }
                            }

                            int var72;
                            if (var14.N != null) {
                                var72 = (int) var14.N.readNumber(jx);
                            } else {
                                var72 = 0;
                            }

                            var72 += jx.animationFrameIndex * var14.O;
                            if (var14.v != null) {
                                DecalImageSlice var77 = var14.v;
                                Texture var81;
                                if (var77.b != null) {
                                    var81 = var77.b[jx.team.getTeamColorIndex()];
                                } else {
                                    var81 = var77.a;
                                }

                                var52.k();
                                var52.a(var18, var58, var62);
                                float var84 = var14.p;
                                float var88 = var14.p;
                                if (var14.q) {
                                    if (var14.r != null) {
                                        float var90 = var14.r.readNumber(jx);
                                        var84 = var90;
                                        var88 = var90;
                                    }

                                    if (var14.s != null) {
                                        var84 *= var14.s.readNumber(jx);
                                    }

                                    if (var14.t != null) {
                                        var88 *= var14.t.readNumber(jx);
                                    }
                                }

                                if (var84 != 1.0F || var88 != 1.0F) {
                                    var52.a(var84, var88, var58, var62);
                                }

                                if (!var14.I) {
                                    var52.a(var81, var58, var62, (Paint) var68);
                                } else {
                                    Rect var91 = a(var14, var77, var81, var72);
                                    RectF var31 = a(var14, var77, var81, var58, var62);
                                    var52.a(var81, var91, var31, (Paint) var68);
                                }

                                var52.l();
                            }

                            if (var14.w != null) {
                                float var78 = var14.p;
                                float var82 = var14.p;
                                if (var14.q) {
                                    if (var14.r != null) {
                                        float var85 = var14.r.readNumber(jx);
                                        var78 = var85;
                                        var82 = var85;
                                    }

                                    if (var14.s != null) {
                                        var78 *= var14.s.readNumber(jx);
                                    }

                                    if (var14.t != null) {
                                        var82 *= var14.t.readNumber(jx);
                                    }
                                }

                                DecalImageSlice[] var86 = var14.w;
                                int var89 = 0;
                                int var92 = var86.length;
                                if (var14.A != null) {
                                    var89 = (int) var14.A.readNumber(jx);
                                    if (var89 < 0) {
                                        var89 = 0;
                                    }

                                    if (var89 >= var86.length) {
                                        var89 = var86.length;
                                    }
                                }

                                if (var14.B != null) {
                                    int var93 = (int) var14.B.readNumber(jx);
                                    var92 = var89 + var93;
                                    if (var92 < 0) {
                                        var92 = 0;
                                    }

                                    if (var92 >= var86.length) {
                                        var92 = var86.length;
                                    }
                                }

                                for (int var94 = var89; var94 < var92; var94++) {
                                    int var32 = var94;
                                    if (var14.z) {
                                        var32 = var14.w.length - 1 - var94;
                                    }

                                    DecalImageSlice var33 = var86[var32];
                                    Texture var34;
                                    if (var33.b != null) {
                                        var34 = var33.b[jx.team.getTeamColorIndex()];
                                    } else {
                                        var34 = var33.a;
                                    }

                                    float var35 = var32 * var14.x;
                                    var52.k();
                                    var52.a(var66, var58, var62 - var35);
                                    if (var78 != 1.0F || var82 != 1.0F) {
                                        var52.a(var78, var82, var58, var62 - var35);
                                    }

                                    int var36 = var72 + var32 * var14.y;
                                    Rect var37 = a(var14, var33, var34, var36);
                                    RectF var38 = a(var14, var33, var34, var58, var62 - var35);
                                    var52.a(var34, var37, var38, (Paint) var68);
                                    var52.l();
                                }
                            }
                        }

                        BaseUnit var53 = null;
                        if (var14.ad != null) {
                            var53 = var14.ad.readUnit(jx);
                        }

                        if (var53 != null) {
                            float var59 = var40 - var39.viewpointXSnapped;
                            float var63 = var42 - var39.viewpointYSnapped - var44;
                            float var67 = var53.posX - var39.viewpointXSnapped;
                            float var69 = var53.posY - var39.viewpointYSnapped - var53.posZ;
                            Paint var74 = var14.ah;
                            if (var74 == null) {
                                var74 = b;
                            }

                            if (var14.ai != null) {
                                float var79 = var14.ai.readNumber(jx);
                                if (var79 != 1.0F) {
                                    Paint var83 = a;
                                    var83.b(var74.e());
                                    int var87 = (int) (var74.f() * var79);
                                    if (var87 < 0) {
                                        var87 = 0;
                                    }

                                    if (var87 > 255) {
                                        var87 = 255;
                                    }

                                    var83.c(var87);
                                    var74 = var83;
                                }
                            }

                            var39.renderGraphicsEngine.a(var59, var63, var67, var69, (Paint) var74);
                        }
                    }
                }
            }
        }
    }
}
