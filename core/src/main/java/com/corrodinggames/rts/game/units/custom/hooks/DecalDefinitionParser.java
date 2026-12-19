package com.corrodinggames.rts.game.units.custom.hooks;

import com.corrodinggames.rts.game.TeamRelation;
import com.corrodinggames.rts.game.units.custom.ConfigParseException;
import com.corrodinggames.rts.game.units.custom.CustomUnitConfig;
import com.corrodinggames.rts.game.units.custom.TurretConfig;
import com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean;
import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;
import com.corrodinggames.rts.gameFramework.Utility;
import com.corrodinggames.rts.gameFramework.graphics.GamePaint;
import com.corrodinggames.rts.gameFramework.graphics.Texture;
import com.corrodinggames.rts.gameFramework.utility.FastArrayList;
import com.corrodinggames.rts.gameFramework.utility.IniFile;
import com.corrodinggames.rts.gameFramework.utility.StringUtils;
import io.github.rwx.render.canvas.MultiplyAddColorFilter;

import java.util.ArrayList;
import java.util.Collections;

/* JADX INFO: extracted from game-lib.jar:com/corrodinggames/rts/game/units/custom/b/c.class */
final class DecalDefinitionParser {

    private DecalDefinitionParser() {
    }

    static void parse(CustomUnitConfig customUnitConfig, IniFile iniFile) throws ConfigParseException {
        String str;
        FastArrayList fastArrayList;
        CustomUnitDecalRenderer customUnitDecalRenderer = null;
        for (String str2 : iniFile.getSectionsStartingWith("decal_")) {
            customUnitConfig.a("1.15p9", 115009, str2, "decals");
            String strSubstring = str2.substring("decal_".length());
            DecalDefinition decalDefinition = new DecalDefinition();
            decalDefinition.a = strSubstring;
            if (strSubstring.contains(",")) {
                throw new ConfigParseException("[" + str2 + "]Decal name: '" + strSubstring + "' cannot have ','");
            }
            if (strSubstring.contains(" ")) {
                throw new ConfigParseException("[" + str2 + "]Decal name: '" + strSubstring + "' cannot have spaces");
            }
            if (strSubstring.contains("(")) {
                throw new ConfigParseException("[" + str2 + "]Decal name: '" + strSubstring + "' cannot have '('");
            }
            decalDefinition.G = (DecalLayer) iniFile.getEnum(str2, "layer", DecalLayer.onTop, DecalLayer.class);
            decalDefinition.H = iniFile.getFloat(str2, "order", Float.valueOf(0.0f)).floatValue();
            decalDefinition.c = iniFile.getBoolean(str2, "onlyWhenSelectedByOwnPlayer", (Boolean) false).booleanValue();
            decalDefinition.d = iniFile.getBoolean(str2, "onlyWhenSelectedByEnemyPlayer", (Boolean) false).booleanValue();
            decalDefinition.e = iniFile.getBoolean(str2, "onlyWhenSelectedByAllyNotOwnPlayer", (Boolean) false).booleanValue();
            decalDefinition.f = iniFile.getBoolean(str2, "onlyWhenSelectedByAnyPlayer", (Boolean) false).booleanValue();
            int i2 = decalDefinition.c ? 0 + 1 : 0;
            if (decalDefinition.d) {
                i2++;
            }
            if (decalDefinition.e) {
                i2++;
            }
            if (decalDefinition.f) {
                i2++;
            }
            if (i2 >= 2) {
                throw new ConfigParseException("[" + str2 + "]Doesn't make sense to set more than one onlyWhenSelectedBy* to true at a time.");
            }
            if (i2 > 0) {
                decalDefinition.b = true;
            } else {
                decalDefinition.b = false;
            }
            decalDefinition.g = iniFile.getBoolean(str2, "includeParentsSelection", (Boolean) false).booleanValue();
            decalDefinition.h = (TeamRelation) iniFile.getEnum(str2, "onlyTeam", TeamRelation.any, TeamRelation.class);
            decalDefinition.i = iniFile.getBoolean(str2, "onlyPlayersWithUnitControl", (Boolean) false).booleanValue();
            decalDefinition.j = iniFile.getFloat(str2, "onlyWithZoomLevelOrMore", Float.valueOf(0.0f)).floatValue();
            boolean z = false;
            if (decalDefinition.G == DecalLayer.beforeUI) {
                z = true;
            }
            decalDefinition.k = iniFile.getBoolean(str2, "onlyWhileActive", (Boolean) false).booleanValue();
            decalDefinition.l = iniFile.getBoolean(str2, "onlyWhileAlive", Boolean.valueOf(z)).booleanValue();
            decalDefinition.m = iniFile.getBoolean(str2, "onlyInPreview", (Boolean) false).booleanValue();
            decalDefinition.n = iniFile.getBoolean(str2, "onlyOnNonPreview", (Boolean) false).booleanValue();
            if (decalDefinition.m && decalDefinition.n) {
                throw new ConfigParseException("[" + str2 + "]decal with both onlyInPreview and onlyOnNonPreview will never be visible");
            }
            if (decalDefinition.j > 5.0f) {
                throw new ConfigParseException("[" + str2 + "]decal with onlyWithZoomLevelOrMore:" + decalDefinition.j + " will never be visible");
            }
            if (decalDefinition.j < 0.0f) {
                throw new ConfigParseException("[" + str2 + "]onlyWithZoomLevelOrMore:" + decalDefinition.j + " cannot be less than zero");
            }
            Integer logicBooleanUnit = iniFile.getInt(str2, "onlyOnBodyFrameOf", (Integer) null);
            if (logicBooleanUnit != null) {
                decalDefinition.o = logicBooleanUnit.intValue();
                if (decalDefinition.o < 0) {
                    throw new ConfigParseException("[" + str2 + "]onlyOnBodyFrameOf cannot be: " + decalDefinition.o);
                }
            }
            LogicBoolean logicBooleanNumber = iniFile.getLogicBooleanNumber(customUnitConfig, str2, "imageScale", null);
            if (logicBooleanNumber != null) {
                if (LogicBoolean.isStaticNumber(logicBooleanNumber)) {
                    decalDefinition.p = LogicBoolean.getKnownStaticNumber(logicBooleanNumber);
                } else {
                    decalDefinition.q = true;
                    decalDefinition.r = logicBooleanNumber;
                }
            }
            LogicBoolean logicBooleanNumber2 = iniFile.getLogicBooleanNumber(customUnitConfig, str2, "imageScaleX", null);
            LogicBoolean logicBooleanNumber3 = iniFile.getLogicBooleanNumber(customUnitConfig, str2, "imageScaleY", null);
            if (logicBooleanNumber2 != null || logicBooleanNumber3 != null) {
                decalDefinition.q = true;
                decalDefinition.s = logicBooleanNumber2;
                decalDefinition.t = logicBooleanNumber3;
            }
            Integer logicBooleanUnit2 = iniFile.getInt(str2, "total_frames", (Integer) null);
            if (logicBooleanUnit2 != null) {
                decalDefinition.J = logicBooleanUnit2.intValue();
                if (decalDefinition.J < 1) {
                    throw new ConfigParseException("[" + str2 + "] TOTAL_FRAMES cannot be: " + decalDefinition.J + " (must be 1 or more)");
                }
            }
            decalDefinition.M = iniFile.getBoolean(str2, "frame_verticalOrdering", (Boolean) false).booleanValue();
            decalDefinition.K = iniFile.getInt(str2, "frame_width", (Integer) (-1)).intValue();
            decalDefinition.L = iniFile.getInt(str2, "frame_height", (Integer) (-1)).intValue();
            if (decalDefinition.K != -1 && decalDefinition.J != -1) {
                throw new ConfigParseException("[" + str2 + "]TOTAL_FRAMES and frame_width cannot be both set");
            }
            if (decalDefinition.L != -1 && decalDefinition.L <= 0) {
                throw new ConfigParseException("[" + str2 + "]frame_height cannot be: " + decalDefinition.L);
            }
            if (decalDefinition.K != -1 && decalDefinition.K <= 0) {
                throw new ConfigParseException("[" + str2 + "]frame_width cannot be: " + decalDefinition.K);
            }
            if (decalDefinition.J != -1 && decalDefinition.J <= 0) {
                throw new ConfigParseException("[" + str2 + "]TOTAL_FRAMES cannot be: " + decalDefinition.J);
            }
            if (decalDefinition.L != -1 || decalDefinition.K != -1 || decalDefinition.J != -1) {
                decalDefinition.I = true;
            }
            boolean zBooleanValue = iniFile.getBoolean(str2, "teamColors", (Boolean) false).booleanValue();
            Texture textureA = customUnitConfig.a(iniFile, str2, "image");
            if (textureA != null) {
                DecalImageSlice decalImageSlice = new DecalImageSlice();
                decalImageSlice.a = textureA;
                if (decalImageSlice.a != null && zBooleanValue) {
                    decalImageSlice.b = customUnitConfig.a(textureA, customUnitConfig.teamColoringMode);
                }
                decalImageSlice.a(decalDefinition);
                decalDefinition.v = decalImageSlice;
                decalDefinition.u = true;
            }
            String string = iniFile.getString(str2, "imageStack", (String) null);
            if (string != null && !string.equals(VariableScope.nullOrMissingString)) {
                decalDefinition.u = true;
                ArrayList arrayList = new ArrayList();
                for (String str3 : string.split(",")) {
                    String strTrim = str3.trim();
                    boolean z2 = zBooleanValue;
                    String strTrim2 = null;
                    if (strTrim.contains("(") && strTrim.contains(")")) {
                        String[] strArrB = StringUtils.splitFirst(strTrim, "(");
                        if (strArrB == null) {
                            throw new ConfigParseException("[" + str2 + "]imageStack: Unexpected format for: " + string);
                        }
                        strTrim = strArrB[0];
                        strTrim2 = strArrB[1].trim();
                    }
                    String[] strArrSplit = strTrim.split("\\*");
                    String str4 = strArrSplit[0];
                    int i3 = 1;
                    if (strArrSplit.length >= 2) {
                        i3 = Integer.parseInt(strArrSplit[1]);
                    }
                    if (strTrim2 != null) {
                        if (!strTrim2.endsWith(")")) {
                            throw new ConfigParseException("[" + str2 + "]imageStack: Missing ')' in: " + string);
                        }
                        for (String str5 : StringUtils.splitWithQuotes(strTrim2.substring(0, strTrim2.length() - 1), ",", false, false)) {
                            if (!str5.trim().equals(VariableScope.nullOrMissingString)) {
                                String[] strArrB2 = StringUtils.splitFirst(str5, "=");
                                if (strArrB2 == null) {
                                    throw new RuntimeException("[" + str2 + "]imageStack: Unexpected key format for: " + string);
                                }
                                String strTrim3 = strArrB2[0].trim();
                                String strTrim4 = strArrB2[1].trim();
                                if (strTrim3.equalsIgnoreCase("teamColors")) {
                                    z2 = IniFile.parseBoolean(str2, "imageStack", strTrim4);
                                } else if (strTrim3.equalsIgnoreCase("teamColor")) {
                                    z2 = IniFile.parseBoolean(str2, "imageStack", strTrim4);
                                } else {
                                    throw new RuntimeException("[" + str2 + "]imageStack: Unknown parameter: " + strTrim3);
                                }
                            }
                        }
                    }
                    DecalImageSlice decalImageSlice2 = new DecalImageSlice();
                    decalImageSlice2.a = customUnitConfig.a(customUnitConfig.resourceLoadPath, str4, customUnitConfig.imageSmoothing, str2, "imageStack");
                    if (decalImageSlice2.a == null) {
                        throw new ConfigParseException("[" + str2 + "]failed to load image " + str4);
                    }
                    if (z2) {
                        decalImageSlice2.b = customUnitConfig.a(decalImageSlice2.a, customUnitConfig.teamColoringMode);
                    }
                    decalImageSlice2.a(decalDefinition);
                    for (int i4 = 0; i4 < i3; i4++) {
                        arrayList.add(decalImageSlice2);
                    }
                }
                if (arrayList.size() > 0) {
                    decalDefinition.w = (DecalImageSlice[]) arrayList.toArray(new DecalImageSlice[0]);
                }
            }
            decalDefinition.x = iniFile.getFloat(str2, "stack_hOffset", Float.valueOf(1.0f)).floatValue();
            decalDefinition.y = iniFile.getInt(str2, "stack_frameOffset", (Integer) 0).intValue();
            decalDefinition.A = iniFile.getLogicBooleanNumber(customUnitConfig, str2, "stack_indexStart", null);
            decalDefinition.B = iniFile.getLogicBooleanNumber(customUnitConfig, str2, "stack_indexCount", null);
            Boolean bool = iniFile.getBoolean(str2, "stack_drawInReverseOrder", (Boolean) null);
            if ((bool != null && bool.booleanValue()) || (bool == null && decalDefinition.x < 0.0f)) {
                decalDefinition.z = true;
            }
            decalDefinition.N = iniFile.getLogicBooleanWithReturnType(customUnitConfig, str2, "frame", (LogicBoolean) null, LogicBoolean.ReturnType.number);
            decalDefinition.O = iniFile.getInt(str2, "addBodyFrameMultipliedBy", (Integer) 0).intValue();
            decalDefinition.F = iniFile.getLogicBoolean(customUnitConfig, str2, "isVisible", (LogicBoolean) null);
            decalDefinition.R = iniFile.getFloat(str2, "xOffsetRelative", Float.valueOf(0.0f)).floatValue();
            decalDefinition.S = iniFile.getFloat(str2, "yOffsetRelative", Float.valueOf(0.0f)).floatValue();
            decalDefinition.W = iniFile.getLogicBooleanNumber(customUnitConfig, str2, "xOffsetAbsolute", null);
            decalDefinition.X = iniFile.getLogicBooleanNumber(customUnitConfig, str2, "yOffsetAbsolute", null);
            if (LogicBoolean.isStaticNumber(decalDefinition.W)) {
                decalDefinition.T = LogicBoolean.getKnownStaticNumber(decalDefinition.W);
                decalDefinition.W = null;
            }
            if (LogicBoolean.isStaticNumber(decalDefinition.X)) {
                decalDefinition.U = LogicBoolean.getKnownStaticNumber(decalDefinition.X);
                decalDefinition.X = null;
            }
            decalDefinition.V = iniFile.getFloat(str2, "hOffset", Float.valueOf(0.0f)).floatValue();
            decalDefinition.aa = iniFile.getFloat(str2, "dirOffset", Float.valueOf(0.0f)).floatValue();
            decalDefinition.ab = iniFile.getFloat(str2, "pivotOffset", Float.valueOf(0.0f)).floatValue();
            decalDefinition.Y = iniFile.getBooleanFromTwoKeys(str2, "alwaysStartDirAtZero", "alwayStartDirAtZero", (Boolean) false).booleanValue();
            decalDefinition.Z = iniFile.getBoolean(str2, "alwaysStartHeightAtZero", (Boolean) false).booleanValue();
            if (decalDefinition.R != 0.0f) {
            }
            decalDefinition.ac = iniFile.getInt(customUnitConfig, str2, "basePosition", null);
            decalDefinition.ad = iniFile.getInt(customUnitConfig, str2, "drawLineTo", null);
            String string2 = iniFile.getString(str2, "basePositionFromLegEnd", (String) null);
            if (string2 != null || 0 != 0) {
                if (string2 != null && 0 != 0) {
                    throw new ConfigParseException("[" + str2 + "]basePositionFromLegEnd and basePositionFromLegMiddle cannot be used at the same time");
                }
                if (0 != 0) {
                    str = null;
                    decalDefinition.af = true;
                } else {
                    str = string2;
                }
                decalDefinition.ae = customUnitConfig.findLegConfigIndex(str);
                if (decalDefinition.ae == -1) {
                    throw new ConfigParseException("[" + str2 + "]basePositionFromLeg* failed to find: " + str);
                }
            }
            String string3 = iniFile.getString(str2, "basePositionFromTurret", (String) null);
            if (string3 != null) {
                TurretConfig turretConfigFindProjectileConfigByName = customUnitConfig.findProjectileConfigByName(string3);
                if (turretConfigFindProjectileConfigByName == null) {
                    throw new ConfigParseException("[" + str2 + "]basePositionFromTurret failed to find: " + string3);
                }
                decalDefinition.ag = turretConfigFindProjectileConfigByName.turretIndex;
            }
            if (decalDefinition.ae != -1 && decalDefinition.ag != -1) {
                throw new ConfigParseException("[" + str2 + "]basePositionFromTurret and basePositionFromLeg cannot be used at the same time");
            }
            if ((decalDefinition.ae != -1 || decalDefinition.ag != -1) && decalDefinition.ac != null) {
                throw new ConfigParseException("[" + str2 + "]basePositionFromTurret/basePositionFromLeg cannot be used at the same time as basePosition");
            }
            decalDefinition.C = customUnitConfig.a(iniFile, str2, "image_shadow");
            decalDefinition.D = iniFile.getFloat(str2, "shadowOffsetX", Float.valueOf(1.0f)).floatValue();
            decalDefinition.E = iniFile.getFloat(str2, "shadowOffsetY", Float.valueOf(1.0f)).floatValue();
            decalDefinition.P = iniFile.getColorAsInt(str2, "color", (Integer) (-1)).intValue();
            decalDefinition.Q = iniFile.getFloat(str2, "lineWidth", Float.valueOf(1.0f)).floatValue();
            float f = 1.0f;
            LogicBoolean logicBooleanNumber4 = iniFile.getLogicBooleanNumber(customUnitConfig, str2, "alpha", null);
            if (logicBooleanNumber4 != null) {
                if (LogicBoolean.isStaticNumber(logicBooleanNumber4)) {
                    float knownStaticNumber = LogicBoolean.getKnownStaticNumber(logicBooleanNumber4);
                    if (knownStaticNumber < 0.0f || knownStaticNumber > 1.0f) {
                        throw new ConfigParseException("[" + str2 + "]alpha should be between 0-1");
                    }
                    f = knownStaticNumber;
                } else {
                    decalDefinition.ai = logicBooleanNumber4;
                }
            }
            if (decalDefinition.P != -1 || decalDefinition.Q != 1.0f || f != 1.0f) {
                decalDefinition.ah = new GamePaint();
                decalDefinition.ah.b(decalDefinition.P);
                if (decalDefinition.P != -1) {
                    int color = decalDefinition.ah.e();
                    decalDefinition.ah.a(new MultiplyAddColorFilter(Utility.packArgb(255, (color >> 16) & 255, (color >> 8) & 255, color & 255), 0));
                }
                int iF = (int) (decalDefinition.ah.f() * f);
                if (iF < 0) {
                    iF = 0;
                }
                if (iF > 255) {
                    iF = 255;
                }
                decalDefinition.ah.c(iF);
                decalDefinition.ah.a(decalDefinition.Q);
            }
            boolean z3 = true;
            if (LogicBoolean.isStaticFalse(decalDefinition.F)) {
                z3 = false;
            }
            if (decalDefinition.ad == null && !decalDefinition.u) {
                z3 = false;
            }
            if (f == 0.0f) {
                z3 = false;
            }
            customUnitConfig.customAttachments.add(decalDefinition);
            if (z3) {
                if (customUnitDecalRenderer == null) {
                    customUnitDecalRenderer = new CustomUnitDecalRenderer();
                    customUnitConfig.b(customUnitDecalRenderer);
                }
                if (!decalDefinition.b) {
                    customUnitDecalRenderer.h = true;
                }
                if (decalDefinition.C != null && decalDefinition.G != DecalLayer.shadow) {
                    customUnitDecalRenderer.c.add(decalDefinition);
                }
                if (decalDefinition.G == DecalLayer.afterBody) {
                    fastArrayList = customUnitDecalRenderer.f;
                } else if (decalDefinition.G == DecalLayer.beforeBody) {
                    fastArrayList = customUnitDecalRenderer.e;
                } else if (decalDefinition.G == DecalLayer.beforeUI) {
                    fastArrayList = customUnitDecalRenderer.g;
                } else if (decalDefinition.G == DecalLayer.shadow) {
                    fastArrayList = customUnitDecalRenderer.c;
                } else if (decalDefinition.G == DecalLayer.inactive) {
                    fastArrayList = null;
                } else {
                    fastArrayList = customUnitDecalRenderer.d;
                }
                if (fastArrayList != null) {
                    fastArrayList.add(decalDefinition);
                    Collections.sort(fastArrayList);
                }
            }
        }
    }
}
