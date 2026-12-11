# Near bytecode diffs

## 1. `com.corrodinggames.rts.game.Projectile` — `public void update(float);`

ratio=0.996

```diff
--- original
+++ rewrite
@@ -393,5 +393,5 @@
 getfield # // Field targetUnit:Lgame/units/BaseUnit;
 getfield # // Field game/units/BaseUnit.posZ:F
-fstore 22
+fstore 4
 aload_0
 getfield # // Field posX:F
@@ -410,6 +410,4 @@
 invokestatic # // Method gameFramework/Utility.distanceSq:(FFFF)F
 fstore_3
-fload 22
-fstore 4
 fload 4
 aload_0
@@ -440,7 +438,4 @@
 goto ->
 aload_0
-getfield # // Field angle:F
-fstore 20
-aload_0
 getfield # // Field parentProjectile:Lgame/Projectile;
 ifnull ->
@@ -451,5 +446,5 @@
 getfield # // Field trackOffsetX:F
 fadd
-fstore 21
+fstore 20
 aload_0
 getfield # // Field parentProjectile:Lgame/Projectile;
@@ -458,15 +453,15 @@
 getfield # // Field trackOffsetY:F
 fadd
-fstore 22
+fstore 21
 aload_0
 getfield # // Field parentProjectile:Lgame/Projectile;
 getfield # // Field posZ:F
-fstore 23
+fstore 4
 aload_0
 getfield # // Field posX:F
 aload_0
 getfield # // Field posY:F
+fload 20
 fload 21
-fload 22
 invokestatic # // Method gameFramework/Utility.getAngleBetweenPoints:(FFFF)F
 fstore_2
@@ -475,10 +470,8 @@
 aload_0
 getfield # // Field posY:F
+fload 20
 fload 21
-fload 22
 invokestatic # // Method gameFramework/Utility.distanceSq:(FFFF)F
 fstore_3
-fload 23
-fstore 4
 fload 4
 aload_0
@@ -496,22 +489,22 @@
 getfield # // Field trackOffsetX:F
 fadd
+fstore 20
+aload_0
+getfield # // Field targetUnit:Lgame/units/BaseUnit;
+getfield # // Field game/units/BaseUnit.posY:F
+aload_0
+getfield # // Field trackOffsetY:F
+fadd
 fstore 21
 aload_0
 getfield # // Field targetUnit:Lgame/units/BaseUnit;
-getfield # // Field game/units/BaseUnit.posY:F
-aload_0
-getfield # // Field trackOffsetY:F
-fadd
-fstore 22
-aload_0
-getfield # // Field targetUnit:Lgame/units/BaseUnit;
 getfield # // Field game/units/BaseUnit.posZ:F
-fstore 23
+fstore 4
 aload_0
 getfield # // Field posX:F
 aload_0
 getfield # // Field posY:F
+fload 20
 fload 21
-fload 22
 invokestatic # // Method gameFramework/Utility.getAngleBetweenPoints:(FFFF)F
 fstore_2
@@ -520,10 +513,8 @@
 aload_0
 getfield # // Field posY:F
+fload 20
 fload 21
-fload 22
 invokestatic # // Method gameFramework/Utility.distanceSq:(FFFF)F
 fstore_3
-fload 23
-fstore 4
 fload 4
 aload_0
@@ -561,20 +552,20 @@
 getfield # // Field trackOffsetX:F
 fadd
+fstore 20
+aload_0
+getfield # // Field targetY:F
+aload_0
+getfield # // Field trackOffsetY:F
+fadd
 fstore 21
 aload_0
-getfield # // Field targetY:F
-aload_0
-getfield # // Field trackOffsetY:F
-fadd
-fstore 22
-aload_0
 getfield # // Field targetZ:F
-fstore 23
+fstore 4
 aload_0
 getfield # // Field posX:F
 aload_0
 getfield # // Field posY:F
+fload 20
 fload 21
-fload 22
 invokestatic # // Method gameFramework/Utility.getAngleBetweenPoints:(FFFF)F
 fstore_2
@@ -583,10 +574,8 @@
 aload_0
 getfield # // Field posY:F
+fload 20
 fload 21
-fload 22
 invokestatic # // Method gameFramework/Utility.distanceSq:(FFFF)F
 fstore_3
-fload 23
-fstore 4
 fload 4
 aload_0
@@ -600,17 +589,17 @@
 getfield # // Field trackOffsetX:F
 fadd
+fstore 20
+aload_0
+getfield # // Field targetY:F
+aload_0
+getfield # // Field trackOffsetY:F
+fadd
 fstore 21
 aload_0
-getfield # // Field targetY:F
-aload_0
-getfield # // Field trackOffsetY:F
-fadd
-fstore 22
-aload_0
 getfield # // Field posX:F
 aload_0
 getfield # // Field posY:F
+fload 20
 fload 21
-fload 22
 invokestatic # // Method gameFramework/Utility.getAngleBetweenPoints:(FFFF)F
 fstore_2
@@ -619,6 +608,6 @@
 aload_0
 getfield # // Field posY:F
+fload 20
 fload 21
-fload 22
 invokestatic # // Method gameFramework/Utility.distanceSq:(FFFF)F
 fstore_3
@@ -964,14 +953,12 @@
 istore 22
 goto ->
-fload 5
-fstore 24
 aload_0
 getfield # // Field speed:F
 fload_1
 fmul
-fstore 25
+fstore 24
 iconst_1
 istore 21
-fload 24
+fload 5
 fconst_0
 fcmpl
@@ -982,5 +969,5 @@
 dcmpl
 ifle ->
-fload 24
+fload 5
 invokestatic # // Method gameFramework/Utility.abs:(F)F
 fload_3
@@ -997,10 +984,10 @@
 fmul
 invokestatic # // Method gameFramework/Utility.clamp:(FF)F
-fstore 25
+fstore 24
 aload_0
 dup
 getfield # // Field posZ:F
 fload 5
-fload 25
+fload 24
 invokestatic # // Method gameFramework/Utility.clamp:(FF)F
 fadd
@@ -1381,8 +1368,7 @@
 getfield # // Field game/units/BaseUnit.isAlive:Z
 ifeq ->
-iconst_0
 aload 33
 invokevirtual # // Method game/units/BaseUnit.i:()Z
-if_icmpne ->
+ifne ->
 aload 33
 getfield # // Field game/units/BaseUnit.transportContainer:Lgame/units/BaseUnit;
@@ -1441,7 +1427,4 @@
 iconst_1
 istore 26
-aload_0
-getfield # // Field fliesToPosition:Z
-ifeq ->
 aload_0
 getfield # // Field revealsFog:Z
@@ -1924,10 +1907,10 @@
 invokevirtual # // Method gameFramework/effects/EffectManager.createSmallExplosionInternal:(FFFI)LgameFramework/effects/Effect;
 dup
-astore 7
-ifnull ->
-aload 7
+astore 6
+ifnull ->
+aload 6
 ldc_w # // float 10.0f
 putfield # // Field gameFramework/effects/Effect.lifeTimer:F
-aload 7
+aload 6
 ldc_w # // float 0.5f
 putfield # // Field gameFramework/effects/Effect.scaleTo:F
@@ -1935,15 +1918,15 @@
 getfield # // Field isSmallExplosion:Z
 ifeq ->
-aload 7
+aload 6
 ldc_w # // float 25.0f
 putfield # // Field gameFramework/effects/Effect.lifeTimer:F
-aload 7
+aload 6
 fconst_1
 putfield # // Field gameFramework/effects/Effect.scaleTo:F
-aload 7
+aload 6
 iconst_2
 putfield # // Field gameFramework/effects/Effect.drawLayer:S
-aload 7
-aload 7
+aload 6
+aload 6
 getfield # // Field gameFramework/effects/Effect.lifeTimer:F
 putfield # // Field gameFramework/effects/Effect.lifeMax:F
@@ -1998,7 +1981,7 @@
 invokevirtual # // Method gameFramework/effects/EffectManager.createSmallExplosionInternal:(FFFI)LgameFramework/effects/Effect;
 dup
-astore 6
-ifnull ->
-aload 6
+astore 7
+ifnull ->
+aload 7
 aload_0
 getfield # // Field explosionRadius:F
@@ -2006,5 +1989,5 @@
 fdiv
 putfield # // Field gameFramework/effects/Effect.scaleTo:F
-aload 6
+aload 7
 ldc_w # // float 0.7f
 putfield # // Field gameFramework/effects/Effect.alpha:F
@@ -2014,5 +1997,5 @@
 fcmpl
 ifle ->
-aload 6
+aload 7
 iconst_2
 putfield # // Field gameFramework/effects/Effect.drawLayer:S
```

## 2. `com.corrodinggames.rts.game.ai.BaseZone` — `public void fixOverlaps();`

ratio=0.953

```diff
--- original
+++ rewrite
@@ -47,5 +47,6 @@
 aload_2
 aload_0
-if_acmpeq ->
+if_acmpne ->
+goto ->
 aload_2
 checkcast # // class game/ai/BaseZone
@@ -61,6 +62,7 @@
 invokestatic # // Method gameFramework/Utility.distanceSq:(FFFF)F
 ldc_w # // float 400.0f
-fcmpg
-ifge ->
+fcmpl
+iflt ->
+goto ->
 aload_3
 getfield # // Field stage:Lgame/ai/BaseZoneStage;
```

## 3. `com.corrodinggames.rts.game.ai.BaseZone` — `private com.corrodinggames.rts.game.units.OrderableUnit findBuilderForUnitType(com.corrodinggames.rts.game.units.UnitType, io.github.rwx.geometry.PointF, boolean);`

ratio=0.965

```diff
--- original
+++ rewrite
@@ -63,5 +63,6 @@
 aload 10
 invokevirtual # // Method game/ai/AIController.isEligibleUnitForRandomSelection:(Lgame/units/BaseUnit;)Z
-ifeq ->
+ifne ->
+goto ->
 aload 10
 checkcast # // class game/units/OrderableUnit
@@ -74,5 +75,6 @@
 aload 11
 invokevirtual # // Method game/units/OrderableUnit.I:()Z
-ifeq ->
+ifne ->
+goto ->
 aload_0
 dup
@@ -87,5 +89,6 @@
 iconst_1
 invokevirtual # // Method game/units/OrderableUnit.canUseActionForUnitType:(Lgame/units/UnitType;Z)Z
-ifeq ->
+ifne ->
+goto ->
 iconst_0
 istore 12
@@ -128,6 +131,5 @@
 iload 12
 ifeq ->
-aload 10
-checkcast # // class game/units/OrderableUnit
+aload 11
 astore 5
 aload_2
```

## 4. `com.corrodinggames.rts.game.ai.BaseZone` — `public void refreshUnitCounts(float);`

ratio=0.979

```diff
--- original
+++ rewrite
@@ -70,5 +70,6 @@
 aload 5
 instanceof # // class game/units/OrderableUnit
-ifeq ->
+ifne ->
+goto ->
 aload 5
 checkcast # // class game/units/OrderableUnit
@@ -89,5 +90,6 @@
 aload 5
 invokevirtual # // Method game/units/BaseUnit.u:()Z
-ifne ->
+ifeq ->
+goto ->
 aload 5
 invokevirtual # // Method game/units/BaseUnit.r:()Lgame/units/UnitType;
```

## 5. `com.corrodinggames.rts.game.ai.BaseZone` — `public void repairDamagedBuildings();`

ratio=0.968

```diff
--- original
+++ rewrite
@@ -5,5 +5,6 @@
 astore_2
 aload_2
-ifnull ->
+ifnonnull ->
+return
 aload_0
 getfield # // Field tempPoint2:Lgeometry/PointF;
```

## 6. `com.corrodinggames.rts.game.ai.BaseZone` — `public io.github.rwx.geometry.PointF findClosestResource();`

ratio=0.969

```diff
--- original
+++ rewrite
@@ -49,5 +49,6 @@
 iload 8
 invokevirtual # // Method game/map/TileMap.isInBounds:(II)Z
-ifeq ->
+ifne ->
+goto ->
 aload_2
 getfield # // Field gameFramework/GameEngine.tileMap:Lgame/map/TileMap;
@@ -55,10 +56,11 @@
 iload 8
 invokevirtual # // Method game/map/TileMap.getPathingOverrideTileAt:(II)Lgame/map/MapTile;
-dup
 astore_1
+aload_1
 ifnull ->
 aload_1
 getfield # // Field game/map/MapTile.isResourcePool:Z
-ifeq ->
+ifne ->
+goto ->
 iload 7
 iload 8
```

## 7. `com.corrodinggames.rts.game.ai.BaseZone` — `public com.corrodinggames.rts.game.units.UnitType getBestBuildingToBuild();`

ratio=0.997

```diff
--- original
+++ rewrite
@@ -33,5 +33,6 @@
 aload 6
 invokevirtual # // Method canBuild:(Lgame/units/UnitType;)Z
-ifeq ->
+ifne ->
+goto ->
 aload_0
 getfield # // Field aiController:Lgame/ai/AIController;
```

## 8. `com.corrodinggames.rts.game.ai.BaseZone` — `public boolean canBuild(com.corrodinggames.rts.game.units.UnitType);`

ratio=0.978

```diff
--- original
+++ rewrite
@@ -40,5 +40,6 @@
 iload 7
 iload 8
-if_icmpge ->
+if_icmplt ->
+goto ->
 aload 6
 iload 7
```

## 9. `com.corrodinggames.rts.game.ai.BaseZone` — `public boolean tryBuildRecommendedHarvester(com.corrodinggames.rts.game.units.UnitType);`

ratio=0.944

```diff
--- original
+++ rewrite
@@ -27,14 +27,14 @@
 invokevirtual # // Method gameFramework/utility/UnitList.a:()[Lgame/units/BaseUnit;
 astore 6
-iconst_0
-istore 7
 getstatic # // Field game/units/BaseUnit.bE:LgameFramework/utility/UnitList;
 invokevirtual # // Method gameFramework/utility/UnitList.size:()I
+istore 7
+iconst_0
 istore 8
+iload 8
 iload 7
-iload 8
 if_icmpge ->
 aload 6
-iload 7
+iload 8
 aaload
 astore 9
@@ -54,23 +54,21 @@
 aload 9
 invokevirtual # // Method game/ai/AIController.isEligibleUnitForRandomSelection:(Lgame/units/BaseUnit;)Z
-ifeq ->
-aload 9
-checkcast # // class game/units/OrderableUnit
-astore 10
+ifne ->
+goto ->
 aload 9
 invokevirtual # // Method game/units/BaseUnit.r:()Lgame/units/UnitType;
-astore 11
+astore 10
 iload 5
 ifeq ->
-aload 11
+aload 10
 invokeinterface #, 1 // InterfaceMethod game/units/UnitType.n:()Z
 ifeq ->
 goto ->
-aload 11
+aload 10
 aload_2
 if_acmpeq ->
 aload_2
 getfield # // Field game/units/custom/CustomUnitConfig.relatedUnits:LgameFramework/utility/FastArrayList;
-aload 11
+aload 10
 invokevirtual # // Method gameFramework/utility/FastArrayList.contains:(LObject;)Z
 ifeq ->
@@ -81,5 +79,5 @@
 ifeq ->
 iinc 3, 1
-iinc 7, 1
+iinc 8, 1
 goto ->
 aload_2
@@ -102,5 +100,5 @@
 if_icmplt ->
 iconst_0
-goto ->
+ireturn
 aload_0
 aload_2
```

## 10. `com.corrodinggames.rts.game.ai.BaseZone` — `private com.corrodinggames.rts.game.units.OrderableUnit findHarvesterForBuildTarget(com.corrodinggames.rts.game.units.BaseUnit, io.github.rwx.geometry.PointF, boolean);`

ratio=0.936

```diff
--- original
+++ rewrite
@@ -14,15 +14,15 @@
 invokevirtual # // Method gameFramework/utility/UnitList.a:()[Lgame/units/BaseUnit;
 astore 7
-iconst_0
-istore 8
 aload_0
 getfield # // Field unitsInZone:LgameFramework/utility/UnitList;
 invokevirtual # // Method gameFramework/utility/UnitList.size:()I
+istore 8
+iconst_0
 istore 9
+iload 9
 iload 8
-iload 9
 if_icmpge ->
 aload 7
-iload 8
+iload 9
 aaload
 astore 10
@@ -38,5 +38,6 @@
 aload 10
 getfield # // Field game/units/BaseUnit.transportContainer:Lgame/units/BaseUnit;
-ifnonnull ->
+ifnull ->
+goto ->
 aload 10
 invokevirtual # // Method game/units/BaseUnit.r:()Lgame/units/UnitType;
@@ -52,5 +53,6 @@
 aload 10
 invokevirtual # // Method game/ai/AIController.isEligibleUnitForRandomSelection:(Lgame/units/BaseUnit;)Z
-ifeq ->
+ifne ->
+goto ->
 aload 10
 checkcast # // class game/units/OrderableUnit
@@ -72,7 +74,6 @@
 iconst_1
 invokevirtual # // Method game/units/OrderableUnit.h:(Lgame/units/BaseUnit;Z)Z
-ifeq ->
-iconst_0
-istore 14
+ifne ->
+goto ->
 aload 11
 instanceof # // class game/units/custom/CustomUnitConfig
@@ -80,14 +81,16 @@
 aload 11
 checkcast # // class game/units/custom/CustomUnitConfig
-astore 15
-aload 15
+astore 14
+aload 14
 getfield # // Field game/units/custom/CustomUnitConfig.onlyUseAsHarvester_ifBaseHasUnitTagged:Lgame/units/custom/AnimationSet;
 ifnull ->
 aload_0
-aload 15
+aload 14
 getfield # // Field game/units/custom/CustomUnitConfig.onlyUseAsHarvester_ifBaseHasUnitTagged:Lgame/units/custom/AnimationSet;
 invokevirtual # // Method hasUnitWithAnimationTag:(Lgame/units/custom/AnimationSet;)Z
 ifne ->
 goto ->
+iconst_0
+istore 14
 ldc # // float -1.0f
 fstore 15
@@ -128,6 +131,5 @@
 iload 14
 ifeq ->
-aload 10
-checkcast # // class game/units/OrderableUnit
+aload 12
 astore 5
 aload_2
@@ -135,5 +137,5 @@
 fload 15
 fstore 4
-iinc 8, 1
+iinc 9, 1
 goto ->
 aload 5
```

## 11. `com.corrodinggames.rts.game.ai.BaseZone` — `public void requestReinforcement();`

ratio=0.968

```diff
--- original
+++ rewrite
@@ -14,5 +14,6 @@
 dup
 astore_1
-ifnull ->
+ifnonnull ->
+return
 aload_0
 invokevirtual # // Method getRandomPointInside:()Lgeometry/PointF;
@@ -24,5 +25,6 @@
 getfield # // Field geometry/PointF.y:F
 invokestatic # // Method gameFramework/utility/GameViewUtils.a:(Lgame/units/BaseUnit;FF)Z
-ifeq ->
+ifne ->
+return
 aload_0
 getfield # // Field aiController:Lgame/ai/AIController;
@@ -39,5 +41,6 @@
 getfield # // Field aiController:Lgame/ai/AIController;
 getfield # // Field game/ai/AIController.activeTransporterGroupCount:I
-ifeq ->
+ifne ->
+return
 aload_2
 getfield # // Field gameFramework/GameEngine.commandController:LgameFramework/CommandController;
```

## 12. `com.corrodinggames.rts.game.ai.BaseZone` — `private com.corrodinggames.rts.game.units.OrderableUnit findFactoryForUnitType(com.corrodinggames.rts.game.units.UnitType, boolean, boolean);`

ratio=0.984

```diff
--- original
+++ rewrite
@@ -34,5 +34,6 @@
 aload 7
 instanceof # // class game/units/OrderableUnit
-ifeq ->
+ifne ->
+goto ->
 aload 7
 checkcast # // class game/units/OrderableUnit
```

## 13. `com.corrodinggames.rts.game.ai.BaseZone` — `public void commandUnitsToAttackClosestEnemy();`

ratio=0.965

```diff
--- original
+++ rewrite
@@ -5,5 +5,6 @@
 astore_2
 aload_2
-ifnull ->
+ifnonnull ->
+return
 aload_1
 getfield # // Field gameFramework/GameEngine.commandController:LgameFramework/CommandController;
@@ -29,5 +30,6 @@
 aload 7
 instanceof # // class game/units/OrderableUnit
-ifeq ->
+ifne ->
+goto ->
 aload 7
 checkcast # // class game/units/OrderableUnit
```

## 14. `com.corrodinggames.rts.game.map.LayerBufferManager` — `public void updateGridParams();`

ratio=0.957

```diff
--- original
+++ rewrite
@@ -5,9 +5,4 @@
 invokevirtual # // Method computeRenderScale:()F
 putfield # // Field renderScale:F
-aload_0
-getfield # // Field renderScale:F
-fconst_1
-fcmpl
-ifle ->
 aload_0
 aload_0
@@ -59,5 +54,5 @@
 getfield # // Field gridOriginWorldX:I
 i2f
-fload_2
+ldc # // float 0.05f
 fmul
 f2i
@@ -69,5 +64,5 @@
 getfield # // Field gridOriginWorldY:I
 i2f
-fload_2
+ldc # // float 0.05f
 fmul
 f2i
```

## 15. `com.corrodinggames.rts.game.map.LayerBufferManager` — `public void invalidateAllCells();`

ratio=0.947

```diff
--- original
+++ rewrite
@@ -1,5 +1,6 @@
 aload_0
 getfield # // Field gridCells:[[Lgame/map/LayerBufferCell;
-ifnull ->
+ifnonnull ->
+return
 iconst_0
 istore_1
```

## 16. `com.corrodinggames.rts.game.map.TileMap` — `public com.corrodinggames.rts.game.map.MapTile getTileVariant(com.corrodinggames.rts.game.map.MapTile, int, int);`

ratio=0.931

```diff
--- original
+++ rewrite
@@ -1,4 +1,2 @@
-iconst_0
-istore 4
 aload_1
 ifnull ->
@@ -24,5 +22,5 @@
 aload_1
 getfield # // Field game/map/MapTile.randomVariants:[Lgame/map/MapTile;
-iload 4
+iconst_0
 aaload
 areturn
```

## 17. `com.corrodinggames.rts.game.map.TileMap` — `public com.corrodinggames.rts.game.map.MapTile getTileAt(int, int);`

ratio=0.923

```diff
--- original
+++ rewrite
@@ -9,5 +9,5 @@
 iload_2
 invokevirtual # // Method game/map/MapLayer.getTileAt:(II)Lgame/map/MapTile;
-areturn
+goto ->
 aconst_null
 areturn
```

## 18. `com.corrodinggames.rts.game.units.BaseUnit` — `public final boolean isWithinRange(float, float, float);`

ratio=0.957

```diff
--- original
+++ rewrite
@@ -19,5 +19,5 @@
 ifge ->
 iconst_1
-ireturn
+goto ->
 iconst_0
 ireturn
```

## 19. `com.corrodinggames.rts.game.units.BaseUnit` — `public static com.corrodinggames.rts.game.units.BaseUnit getPrototypeForUnitType(com.corrodinggames.rts.game.units.UnitType);`

ratio=0.981

```diff
--- original
+++ rewrite
@@ -39,4 +39,6 @@
 aload_2
 invokeinterface #, 1 // InterfaceMethod util/Iterator.next:()LObject;
+astore_3
+aload_3
 checkcast # // class game/units/UnitType
 invokeinterface #, 1 // InterfaceMethod game/units/UnitType.getUnitTypeDescriptionShort:()LString;
```

## 20. `com.corrodinggames.rts.game.units.BaseUnit` — `final void bR();`

ratio=0.923

```diff
--- original
+++ rewrite
@@ -14,7 +14,5 @@
 aload_0
 getfield # // Field transportContainer:Lgame/units/BaseUnit;
-ifnull ->
-iconst_m1
-istore_1
+ifnonnull ->
 aload_0
 getfield # // Field isAlive:Z
```

## 21. `com.corrodinggames.rts.game.units.BaseUnit` — `public void bu();`

ratio=0.982

```diff
--- original
+++ rewrite
@@ -14,5 +14,5 @@
 aload_0
 invokevirtual # // Method gameFramework/utility/UnitList.remove:(LObject;)Z
-ifeq ->
+pop
 aload_0
 iconst_1
```

## 22. `com.corrodinggames.rts.game.units.BaseUnit` — `public static void loadAllUnits();`

ratio=0.964

```diff
--- original
+++ rewrite
@@ -17,4 +17,6 @@
 invokeinterface #, 1 // InterfaceMethod util/Iterator.next:()LObject;
 checkcast # // class game/units/UnitTypeEnum
+astore_1
+aload_1
 invokevirtual # // Method game/units/UnitTypeEnum.abstractMethodB:()V
 goto ->
```

## 23. `com.corrodinggames.rts.game.units.BaseUnit` — `public boolean isWithinRect(io.github.rwx.geometry.RectF);`

ratio=0.975

```diff
--- original
+++ rewrite
@@ -36,5 +36,5 @@
 ifge ->
 iconst_1
-ireturn
+goto ->
 iconst_0
 ireturn
```

## 24. `com.corrodinggames.rts.game.units.BaseUnit` — `public boolean isCollidingWith(com.corrodinggames.rts.game.units.BaseUnit);`

ratio=0.976

```diff
--- original
+++ rewrite
@@ -22,5 +22,5 @@
 ifge ->
 iconst_1
-ireturn
+goto ->
 iconst_0
 ireturn
```

## 25. `com.corrodinggames.rts.game.units.OrderableUnit` — `public com.corrodinggames.rts.game.units.TriggerDebugAction a(com.corrodinggames.rts.game.units.UnitCommand, com.corrodinggames.rts.game.units.UnitType, int, float, float);`

ratio=0.971

```diff
--- original
+++ rewrite
@@ -239,6 +239,5 @@
 invokevirtual # // Method game/units/TriggerDebugAction.a:()Lgame/units/TriggerDebugAction;
 astore 12
-aload 8
-checkcast # // class game/units/OrderableUnit
+aload 9
 invokevirtual # // Method findNearbySameTypeUnitForPlacement:()Lgame/units/OrderableUnit;
 astore 13
@@ -249,6 +248,4 @@
 aload 7
 putfield # // Field game/units/TriggerDebugAction.action:Lgame/units/actions/AbstractUnitAction;
-aload 13
-ifnonnull ->
 aload 12
 areturn
```

## 26. `com.corrodinggames.rts.game.units.OrderableUnit` — `public io.github.rwx.render.canvas.Paint a(int, io.github.rwx.render.canvas.ColorFilter, boolean);`

ratio=0.989

```diff
--- original
+++ rewrite
@@ -7,5 +7,5 @@
 ifeq ->
 getstatic # // Field selectedTeamTint:LgameFramework/graphics/GamePaint;
-areturn
+goto ->
 getstatic # // Field baseTeamTint:LgameFramework/graphics/GamePaint;
 areturn
```

## 27. `com.corrodinggames.rts.game.units.OrderableUnit` — `private void updateRepairOrReclaimCommand(float, com.corrodinggames.rts.game.units.UnitCommand, com.corrodinggames.rts.game.units.UnitStateTracker);`

ratio=0.954

```diff
--- original
+++ rewrite
@@ -1,8 +1,8 @@
 invokestatic # // Method gameFramework/GameEngine.getInstance:()LgameFramework/GameEngine;
-astore 6
-iconst_0
-istore 7
-iconst_0
-istore 8
+astore 4
+iconst_0
+istore 5
+iconst_0
+istore 6
 aload_2
 ifnonnull ->
@@ -10,18 +10,16 @@
 aload_2
 invokevirtual # // Method game/units/UnitCommand.getTargetX:()F
+fstore 7
+aload_2
+invokevirtual # // Method game/units/UnitCommand.getTargetY:()F
+fstore 8
+aload_0
+getfield # // Field posX:F
+aload_0
+getfield # // Field posY:F
+fload 7
+fload 8
+invokestatic # // Method gameFramework/Utility.distanceSq:(FFFF)F
 fstore 9
-aload_2
-invokevirtual # // Method game/units/UnitCommand.getTargetY:()F
-fstore 10
-aload_0
-getfield # // Field posX:F
-aload_0
-getfield # // Field posY:F
-fload 9
-fload 10
-invokestatic # // Method gameFramework/Utility.distanceSq:(FFFF)F
-fstore 11
-aload_2
-ifnull ->
 aload_2
 getfield # // Field game/units/UnitCommand.commandType:Lgame/units/UnitCommandType;
@@ -38,7 +36,5 @@
 ifle ->
 iconst_1
-istore 8
-aload_2
-ifnull ->
+istore 6
 aload_2
 getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
@@ -52,8 +48,8 @@
 getfield # // Field game/units/BaseUnit.transportContainer:Lgame/units/BaseUnit;
 ifnull ->
-iload 8
-ifeq ->
-iconst_1
-istore 7
+iload 6
+ifeq ->
+iconst_1
+istore 5
 goto ->
 aload_0
@@ -63,42 +59,42 @@
 aload_2
 ifnull ->
-iload 7
-ifne ->
-iload 8
-ifeq ->
-aload_2
-getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
-ifnull ->
-iconst_1
-istore 12
+iload 5
+ifne ->
+iload 6
+ifeq ->
+aload_2
+getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
+ifnull ->
 aload_0
 getfield # // Field lastReclaimSearchTick:I
-aload 6
+aload 4
 getfield # // Field gameFramework/GameEngine.gameTimeMillis:I
 bipush 100
 isub
-if_icmpge ->
-iconst_0
-istore 12
-aload_0
-aload_2
-getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
-iload 12
+if_icmplt ->
+iconst_1
+goto ->
+iconst_0
+istore 10
+aload_0
+aload_2
+getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
+iload 10
 invokevirtual # // Method g:(Lgame/units/BaseUnit;Z)Z
 ifne ->
 iconst_1
-istore 7
-iload 7
-ifne ->
-aload_0
-aload 6
+istore 5
+iload 5
+ifne ->
+aload_0
+aload 4
 getfield # // Field gameFramework/GameEngine.gameTimeMillis:I
 putfield # // Field lastReclaimSearchTick:I
 aload_2
 ifnull ->
-iload 7
+iload 5
 ifeq ->
 aconst_null
-astore 12
+astore 10
 aload_2
 getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
@@ -107,5 +103,5 @@
 getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
 invokevirtual # // Method game/units/BaseUnit.getSimilarResourcesTag:()Lgame/units/custom/AnimationSet;
-astore 12
+astore 10
 aload_0
 aload_2
@@ -118,26 +114,26 @@
 invokevirtual # // Method getReclaimSearchRange:()I
 i2f
-aload 12
+aload 10
 invokestatic # // Method a:(Lgame/units/OrderableUnit;FFFLgame/units/custom/AnimationSet;)Lgame/units/BaseUnit;
-astore 13
-aload 13
-ifnull ->
-aload_2
-aload 13
+astore 11
+aload 11
+ifnull ->
+aload_2
+aload 11
 putfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
 aload_2
 invokevirtual # // Method game/units/UnitCommand.getTargetX:()F
+fstore 7
+aload_2
+invokevirtual # // Method game/units/UnitCommand.getTargetY:()F
+fstore 8
+aload_0
+getfield # // Field posX:F
+aload_0
+getfield # // Field posY:F
+fload 7
+fload 8
+invokestatic # // Method gameFramework/Utility.distanceSq:(FFFF)F
 fstore 9
-aload_2
-invokevirtual # // Method game/units/UnitCommand.getTargetY:()F
-fstore 10
-aload_0
-getfield # // Field posX:F
-aload_0
-getfield # // Field posY:F
-fload 9
-fload 10
-invokestatic # // Method gameFramework/Utility.distanceSq:(FFFF)F
-fstore 11
 aload_0
 invokevirtual # // Method clearTransportState:()V
@@ -163,5 +159,5 @@
 astore_2
 goto ->
-iload 8
+iload 6
 ifne ->
 aload_0
@@ -214,6 +210,4 @@
 ifnull ->
 aload_2
-ifnull ->
-aload_2
 getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
 ifnull ->
@@ -224,14 +218,8 @@
 fcmpl
 ifeq ->
-iconst_0
-istore 12
 aload_2
 getfield # // Field game/units/UnitCommand.commandType:Lgame/units/UnitCommandType;
 getstatic # // Field game/units/UnitCommandType.repair:Lgame/units/UnitCommandType;
 if_acmpne ->
-iconst_1
-istore 12
-iload 12
-ifeq ->
 aload_0
 invokevirtual # // Method advanceWaypoint:()V
@@ -257,6 +245,6 @@
 ifne ->
 iconst_1
-istore 12
-aload 6
+istore 10
+aload 4
 invokevirtual # // Method gameFramework/GameEngine.isSinglePlayerGame:()Z
 ifeq ->
@@ -269,6 +257,6 @@
 ifeq ->
 iconst_0
-istore 12
-iload 12
+istore 10
+iload 10
 ifeq ->
 aload_0
@@ -277,5 +265,9 @@
 astore_2
 aload_2
-ifnull ->
+ifnonnull ->
+return
+aload_2
+getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
+astore 10
 aload_2
 getfield # // Field game/units/UnitCommand.commandType:Lgame/units/UnitCommandType;
@@ -283,31 +275,27 @@
 if_acmpne ->
 aload_0
-aload_2
-getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
+aload 10
 invokevirtual # // Method v:(Lgame/units/BaseUnit;)I
-istore 4
-aload_0
-aload_2
-getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
+istore 11
+aload_0
+aload 10
 invokevirtual # // Method w:(Lgame/units/BaseUnit;)Z
-istore 5
-goto ->
-aload_0
-aload_2
-getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
+istore 12
+goto ->
+aload_0
+aload 10
 invokevirtual # // Method getRepairRange:(Lgame/units/BaseUnit;)I
-istore 4
-aload_0
-aload_2
-getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
+istore 11
+aload_0
+aload 10
 invokevirtual # // Method x:(Lgame/units/BaseUnit;)Z
-istore 5
+istore 12
 aload_0
 getfield # // Field transportedBy:Lgame/units/OrderableUnit;
 ifnull ->
-iload 4
+iload 11
 bipush 80
 iadd
-istore 12
+istore 13
 aload_0
 getfield # // Field transportedBy:Lgame/units/OrderableUnit;
@@ -316,9 +304,9 @@
 getfield # // Field transportedBy:Lgame/units/OrderableUnit;
 getfield # // Field posY:F
-fload 9
-fload 10
+fload 7
+fload 8
 invokestatic # // Method gameFramework/Utility.distanceSq:(FFFF)F
-iload 12
-iload 12
+iload 13
+iload 13
 imul
 i2f
@@ -331,14 +319,14 @@
 getfield # // Field transportedBy:Lgame/units/OrderableUnit;
 invokevirtual # // Method getCurrentWaypoint:()Lgame/units/UnitCommand;
-astore 13
-aload 13
+astore 14
+aload 14
 ifnonnull ->
 aload_3
 iconst_0
 putfield # // Field game/units/UnitStateTracker.isReset:Z
-aload 13
-ifnull ->
-aload_2
-aload 13
+aload 14
+ifnull ->
+aload_2
+aload 14
 invokevirtual # // Method game/units/UnitCommand.isSameCommand:(Lgame/units/UnitCommand;)Z
 ifne ->
@@ -346,20 +334,17 @@
 iconst_0
 putfield # // Field game/units/UnitStateTracker.isReset:Z
-iload 4
+iload 11
 i2f
-fstore 12
+fstore 13
 aload_0
 getfield # // Field isActing:Z
 ifeq ->
-fload 12
+fload 13
 ldc # // float 5.0f
 fadd
-fstore 12
-iload 4
-bipush 30
-if_icmpgt ->
-fload 11
-fload 12
-fload 12
+fstore 13
+fload 9
+fload 13
+fload 13
 fmul
 fcmpl
@@ -377,5 +362,5 @@
 return
 iconst_0
-istore 13
+istore 14
 aload_2
 getfield # // Field game/units/UnitCommand.attackMoveRange:F
@@ -385,15 +370,15 @@
 aload_2
 getfield # // Field game/units/UnitCommand.attackMoveRange:F
-fload 11
+fload 9
 f2i
 invokestatic # // Method gameFramework/Utility.fastSquareRootInt:(I)I
 i2f
-fload 12
+fload 13
 fsub
 fcmpg
 ifge ->
 iconst_1
-istore 13
-iload 13
+istore 14
+iload 14
 ifeq ->
 aload_0
@@ -404,18 +389,18 @@
 putfield # // Field isPathingActive:Z
 aload_0
-fload 9
+fload 7
 putfield # // Field pathTargetX:F
 aload_0
-fload 10
+fload 8
 putfield # // Field pathTargetY:F
-iload 4
+iload 11
 bipush 58
 if_icmple ->
 aload_0
-iload 4
+iload 11
 i2f
 ldc_w # // float 41.0f
 fsub
-aload 6
+aload 4
 getfield # // Field gameFramework/GameEngine.tileMap:Lgame/map/TileMap;
 getfield # // Field game/map/TileMap.tileWorldSizeX:I
@@ -430,10 +415,10 @@
 iconst_0
 putfield # // Field pathTargetRadius:I
-iload 4
+iload 11
 bipush 30
 if_icmplt ->
-iload 5
-ifeq ->
-fload 11
+iload 12
+ifeq ->
+fload 9
 ldc_w # // float 841.0f
 fcmpg
@@ -442,12 +427,12 @@
 iconst_1
 putfield # // Field canAttack:Z
-iload 4
+iload 11
 bipush 14
 iadd
 i2f
-fstore 14
-fload 11
-fload 14
-fload 14
+fstore 15
+fload 9
+fload 15
+fload 15
 fmul
 fcmpg
@@ -477,15 +462,14 @@
 putfield # // Field repathCooldown:F
 return
-return
 aload_0
 invokevirtual # // Method getDefaultTurretIndex:()I
-istore 13
-iload 13
+istore 14
+iload 14
 iconst_m1
 if_icmpne ->
 iconst_0
-istore 13
-fconst_0
-fstore 14
+istore 14
+fconst_0
+fstore 15
 aload_0
 invokevirtual # // Method requiresFacingForActions:()Z
@@ -493,11 +477,11 @@
 aload_0
 fload_1
-fload 9
-fload 10
+fload 7
+fload 8
 invokevirtual # // Method rotateTowardWorldPoint:(FFF)F
-fstore 14
-iconst_0
-istore 15
-fload 14
+fstore 15
+iconst_0
+istore 16
+fload 15
 invokestatic # // Method gameFramework/Utility.abs:(F)F
 ldc_w # // float 30.0f
@@ -515,15 +499,15 @@
 aload_0
 getfield # // Field movementLevels:[Lgame/units/UnitMovementData;
-iload 13
+iload 14
 aaload
-astore 16
-aload 16
+astore 17
+aload 17
 getfield # // Field game/units/UnitMovementData.speed:F
 aload_0
-iload 13
+iload 14
 invokevirtual # // Method e:(I)F
 fcmpg
 ifge ->
-aload 16
+aload 17
 dup
 getfield # // Field game/units/UnitMovementData.speed:F
@@ -532,21 +516,19 @@
 putfield # // Field game/units/UnitMovementData.speed:F
 goto ->
-aload 16
-aload_0
-iload 13
+aload 17
+aload_0
+iload 14
 invokevirtual # // Method e:(I)F
 putfield # // Field game/units/UnitMovementData.speed:F
 iconst_1
-istore 15
-iload 15
-ifeq ->
-aload_2
-getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
-astore 16
+istore 16
+iload 16
+ifne ->
+return
 aload_2
 getfield # // Field game/units/UnitCommand.commandType:Lgame/units/UnitCommandType;
 getstatic # // Field game/units/UnitCommandType.reclaim:Lgame/units/UnitCommandType;
 if_acmpeq ->
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.buildProgress:F
 fconst_1
@@ -556,5 +538,5 @@
 invokevirtual # // Method updateUnitMovement:()V
 aload_0
-aload 16
+aload 10
 invokevirtual # // Method getRepairProgressRate:(Lgame/units/BaseUnit;)F
 fstore 17
@@ -568,10 +550,10 @@
 istore 20
 aload_0
-aload 16
+aload 10
 invokevirtual # // Method getRepairOrReclaimPrice:(Lgame/units/BaseUnit;)Lgame/units/custom/price/UnitPrice;
 astore 21
 aload 21
 ifnull ->
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.buildProgress:F
 fload 18
@@ -581,5 +563,5 @@
 ifle ->
 fconst_1
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.buildProgress:F
 fsub
@@ -587,9 +569,9 @@
 iconst_1
 istore 19
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.buildProgress:F
 fload 18
 fadd
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.paidBuildProgress:F
 fsub
@@ -601,5 +583,5 @@
 ifeq ->
 fconst_1
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.paidBuildProgress:F
 fsub
@@ -644,6 +626,6 @@
 invokevirtual # // Method game/units/custom/price/UnitPrice.c:(Lgame/units/BaseUnit;D)Z
 ifeq ->
-aload 16
-aload 16
+aload 10
+aload 10
 getfield # // Field game/units/BaseUnit.paidBuildProgress:F
 f2d
@@ -671,9 +653,9 @@
 ifne ->
 aload_0
-aload 16
+aload 10
 fload_1
-iload 13
+iload 14
 invokevirtual # // Method a:(Lgame/units/BaseUnit;FI)V
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.buildProgress:F
 fload 18
@@ -684,5 +666,5 @@
 fconst_1
 fstore 22
-aload 16
+aload 10
 fload 22
 invokevirtual # // Method game/units/BaseUnit.r:(F)V
@@ -696,13 +678,13 @@
 dcmpg
 ifge ->
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.team:Lgame/PlayerTeam;
-aload 6
+aload 4
 getfield # // Field gameFramework/GameEngine.playerTeam:Lgame/PlayerTeam;
 if_acmpne ->
-aload 6
+aload 4
 getfield # // Field gameFramework/GameEngine.gameUI:LgameFramework/ui/GameUI;
 getfield # // Field gameFramework/ui/GameUI.warLogDisplay:LgameFramework/ui/WarLogDisplay;
-aload 16
+aload 10
 invokevirtual # // Method gameFramework/ui/WarLogDisplay.logUnitCreated:(Lgame/units/BaseUnit;)V
 aload_0
@@ -715,13 +697,13 @@
 return
 aload_0
-aload 16
+aload 10
 fload_1
-iload 13
+iload 14
 invokevirtual # // Method a:(Lgame/units/BaseUnit;FI)V
-aload 16
+aload 10
 dup
 getfield # // Field game/units/BaseUnit.currentHealth:F
 aload_0
-aload 16
+aload 10
 invokevirtual # // Method c:(Lgame/units/BaseUnit;)F
 fload_1
@@ -729,12 +711,12 @@
 fadd
 putfield # // Field game/units/BaseUnit.currentHealth:F
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.currentHealth:F
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.maxHealth:F
 fcmpl
 ifle ->
-aload 16
-aload 16
+aload 10
+aload 10
 getfield # // Field game/units/BaseUnit.maxHealth:F
 putfield # // Field game/units/BaseUnit.currentHealth:F
@@ -746,7 +728,7 @@
 return
 aload_0
-aload 16
+aload 10
 fload_1
-iload 13
+iload 14
 invokevirtual # // Method b:(Lgame/units/BaseUnit;FI)V
 aload_0
@@ -758,13 +740,12 @@
 istore 17
 aload_0
-aload 16
+aload 10
 invokevirtual # // Method y:(Lgame/units/BaseUnit;)Z
 istore 18
 aload_0
-aload 16
+aload 10
 invokevirtual # // Method calculateUnitSpeed:(Lgame/units/BaseUnit;)F
 fstore 19
-aload_2
-getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
+aload 10
 invokevirtual # // Method game/units/BaseUnit.getResourceRate:()F
 fconst_0
@@ -776,11 +757,7 @@
 istore 20
 aload_0
-aload 16
+aload 10
 invokevirtual # // Method getRepairOrReclaimPrice:(Lgame/units/BaseUnit;)Lgame/units/custom/price/UnitPrice;
 astore 21
-iload 20
-ifne ->
-aload 21
-ifnull ->
 iconst_0
 istore 22
@@ -792,7 +769,5 @@
 fcmpg
 ifge ->
-iload 20
-ifne ->
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.buildProgress:F
 f2d
@@ -805,7 +780,7 @@
 istore 22
 goto ->
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.currentHealth:F
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.maxHealth:F
 fdiv
@@ -818,5 +793,5 @@
 iload 22
 ifne ->
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.buildProgress:F
 fconst_1
@@ -824,5 +799,5 @@
 ifge ->
 aload_0
-aload 16
+aload 10
 invokevirtual # // Method getReclaimRate:(Lgame/units/BaseUnit;)F
 fload_1
@@ -830,16 +805,16 @@
 fstore 23
 fload 23
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.buildProgress:F
 fcmpl
 iflt ->
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.buildProgress:F
 fstore 23
-aload 16
+aload 10
 fconst_0
 putfield # // Field game/units/BaseUnit.buildProgress:F
 goto ->
-aload 16
+aload 10
 dup
 getfield # // Field game/units/BaseUnit.buildProgress:F
@@ -847,6 +822,6 @@
 fsub
 putfield # // Field game/units/BaseUnit.buildProgress:F
-aload 16
-aload 16
+aload 10
+aload 10
 getfield # // Field game/units/BaseUnit.buildProgress:F
 putfield # // Field game/units/BaseUnit.paidBuildProgress:F
@@ -859,5 +834,5 @@
 iconst_1
 invokevirtual # // Method game/units/custom/price/UnitPrice.a:(Lgame/units/BaseUnit;DZ)V
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.buildProgress:F
 fconst_0
@@ -872,16 +847,16 @@
 fstore 23
 fload 23
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.currentHealth:F
 fcmpl
 iflt ->
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.currentHealth:F
 fstore 23
-aload 16
+aload 10
 ldc_w # // float -1.0f
 putfield # // Field game/units/BaseUnit.currentHealth:F
 goto ->
-aload 16
+aload 10
 dup
 getfield # // Field game/units/BaseUnit.currentHealth:F
@@ -889,5 +864,5 @@
 fsub
 putfield # // Field game/units/BaseUnit.currentHealth:F
-aload 16
+aload 10
 ldc_w # // float 1000.0f
 putfield # // Field game/units/BaseUnit.damageEffectDurationTimer:F
@@ -895,12 +870,12 @@
 ifeq ->
 fload 23
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.maxHealth:F
 fdiv
 fstore 24
-aload 16
+aload 10
 invokevirtual # // Method game/units/BaseUnit.getBuildPrice:()Lgame/units/custom/price/UnitPrice;
 astore 25
-aload 16
+aload 10
 invokevirtual # // Method game/units/BaseUnit.getReclaimPrice:()Lgame/units/custom/price/UnitPrice;
 astore 26
@@ -909,8 +884,4 @@
 aload 26
 astore 25
-iload 20
-ifne ->
-aload 21
-ifnull ->
 aload 25
 invokevirtual # // Method game/units/custom/price/UnitPrice.a:()I
@@ -963,5 +934,5 @@
 iconst_1
 invokevirtual # // Method game/units/custom/price/UnitPrice.a:(Lgame/units/BaseUnit;DZ)V
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.currentHealth:F
 fconst_0
@@ -972,10 +943,10 @@
 iload 17
 ifeq ->
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.isDead:Z
 ifne ->
 iload 18
 ifne ->
-aload 16
+aload 10
 invokevirtual # // Method game/units/BaseUnit.getReclaimPrice:()Lgame/units/custom/price/UnitPrice;
 astore 23
@@ -996,11 +967,11 @@
 invokevirtual # // Method game/units/custom/price/UnitPrice.a:(Lgame/units/BaseUnit;DZ)V
 goto ->
-aload 16
+aload 10
 invokevirtual # // Method game/units/BaseUnit.getBuildPrice:()Lgame/units/custom/price/UnitPrice;
 astore 24
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.price:Lgame/units/custom/price/UnitPrice;
 ifnull ->
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.price:Lgame/units/custom/price/UnitPrice;
 astore 24
@@ -1018,5 +989,5 @@
 iconst_1
 invokevirtual # // Method game/units/custom/price/UnitPrice.a:(Lgame/units/BaseUnit;DZ)V
-aload 16
+aload 10
 getfield # // Field game/units/BaseUnit.buildProgress:F
 fconst_1
@@ -1030,23 +1001,23 @@
 iconst_1
 invokevirtual # // Method game/units/custom/price/UnitPrice.a:(Lgame/units/BaseUnit;DZ)V
-aload 16
+aload 10
 iconst_1
 putfield # // Field game/units/BaseUnit.isDead:Z
-aload 16
-aload 6
+aload 10
+aload 4
 getfield # // Field gameFramework/GameEngine.gameTimeMillis:I
 i2l
 putfield # // Field game/units/BaseUnit.unitCreationTime:J
-aload 16
+aload 10
 invokevirtual # // Method game/units/BaseUnit.removeFromGame:()V
-aload 16
+aload 10
 instanceof # // class game/units/OrderableUnit
 ifeq ->
-aload 16
+aload 10
 invokevirtual # // Method game/units/BaseUnit.bI:()Z
 ifeq ->
-aload 6
+aload 4
 getfield # // Field gameFramework/GameEngine.pathfindingEngine:LgameFramework/path/PathEngine;
-aload 16
+aload 10
 checkcast # // class game/units/OrderableUnit
 invokevirtual # // Method gameFramework/path/PathEngine.a:(Lgame/units/OrderableUnit;)V
```

## 28. `com.corrodinggames.rts.game.units.OrderableUnit` — `private void updateMoveAttackMovePatrolCommand(float, com.corrodinggames.rts.game.units.UnitCommand, com.corrodinggames.rts.game.units.UnitStateTracker, boolean);`

ratio=0.949

```diff
--- original
+++ rewrite
@@ -148,6 +148,4 @@
 getstatic # // Field game/units/UnitCommandType.attackMove:Lgame/units/UnitCommandType;
 if_acmpne ->
-iconst_0
-istore 12
 aload_0
 getfield # // Field attackTarget:Lgame/units/BaseUnit;
@@ -164,4 +162,6 @@
 ifeq ->
 iconst_1
+goto ->
+iconst_0
 istore 12
 iload 12
```

## 29. `com.corrodinggames.rts.game.units.OrderableUnit` — `private void updateGuardOrFollowCommand(float, com.corrodinggames.rts.game.units.UnitCommand, com.corrodinggames.rts.game.units.UnitStateTracker);`

ratio=0.979

```diff
--- original
+++ rewrite
@@ -1,16 +1,16 @@
 aload_2
 invokevirtual # // Method game/units/UnitCommand.getTargetX:()F
-fstore 8
+fstore 4
 aload_2
 invokevirtual # // Method game/units/UnitCommand.getTargetY:()F
-fstore 9
+fstore 5
 aload_0
 getfield # // Field posX:F
 aload_0
 getfield # // Field posY:F
-fload 8
-fload 9
+fload 4
+fload 5
 invokestatic # // Method gameFramework/Utility.distanceSq:(FFFF)F
-fstore 10
+fstore 6
 aload_2
 getfield # // Field game/units/UnitCommand.commandType:Lgame/units/UnitCommandType;
@@ -24,5 +24,5 @@
 goto ->
 iconst_0
-istore 11
+istore 7
 aload_2
 getfield # // Field game/units/UnitCommand.commandType:Lgame/units/UnitCommandType;
@@ -32,13 +32,13 @@
 goto ->
 iconst_0
-istore 12
+istore 8
 aload_2
 getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
-astore 13
-iload 11
-ifeq ->
-aload 13
-ifnull ->
-aload 13
+astore 9
+iload 7
+ifeq ->
+aload 9
+ifnull ->
+aload 9
 getfield # // Field game/units/BaseUnit.isDead:Z
 ifeq ->
@@ -49,12 +49,12 @@
 aload_2
 ifnull ->
-aload 13
-ifnull ->
-aload 13
+aload 9
+ifnull ->
+aload 9
 invokevirtual # // Method game/units/BaseUnit.isVisibleToEnemies:()Z
 ifne ->
 aload_0
 getfield # // Field team:Lgame/PlayerTeam;
-aload 13
+aload 9
 getfield # // Field game/units/BaseUnit.team:Lgame/PlayerTeam;
 invokevirtual # // Method game/PlayerTeam.c:(Lgame/PlayerTeam;)Z
@@ -67,15 +67,15 @@
 ifnull ->
 iconst_0
-istore 14
+istore 13
 aload_0
 getfield # // Field radius:F
-fstore 15
-iload 11
-ifeq ->
-fload 15
-aload 13
+fstore 14
+iload 7
+ifeq ->
+fload 14
+aload 9
 getfield # // Field game/units/BaseUnit.radius:F
 fadd
-fstore 15
+fstore 14
 aload_2
 getfield # // Field game/units/UnitCommand.commandType:Lgame/units/UnitCommandType;
@@ -85,40 +85,38 @@
 getfield # // Field isMoving:Z
 ifeq ->
-fload 15
+fload 14
 ldc_w # // float 30.0f
 fadd
-fstore 4
-goto ->
-fload 15
+goto ->
+fload 14
 ldc_w # // float 50.0f
 fadd
-fstore 4
+fstore 15
 goto ->
 aload_0
 getfield # // Field isMoving:Z
 ifeq ->
-fload 15
+fload 14
 ldc_w # // float 80.0f
 fadd
-fstore 4
-goto ->
-fload 15
+goto ->
+fload 14
 ldc_w # // float 100.0f
 fadd
-fstore 4
-fload 10
+fstore 15
+fload 6
+fload 15
+fload 15
+fmul
+fcmpl
+ifle ->
+aload_0
+iconst_1
+putfield # // Field isPathingActive:Z
+aload_0
 fload 4
-fload 4
-fmul
-fcmpl
-ifle ->
-aload_0
-iconst_1
-putfield # // Field isPathingActive:Z
-aload_0
-fload 8
 putfield # // Field pathTargetX:F
 aload_0
-fload 9
+fload 5
 putfield # // Field pathTargetY:F
 aload_0
@@ -160,6 +158,4 @@
 getfield # // Field game/units/BaseUnit.isDead:Z
 ifne ->
-iconst_0
-istore 16
 aload_0
 aload_0
@@ -167,8 +163,4 @@
 iconst_0
 invokevirtual # // Method b:(Lgame/units/BaseUnit;Z)Z
-ifeq ->
-iconst_1
-istore 16
-iload 16
 ifeq ->
 aload_0
@@ -183,23 +175,23 @@
 getfield # // Field game/units/BaseUnit.posY:F
 invokestatic # // Method gameFramework/Utility.distanceSq:(FFFF)F
+fstore 16
+aload_0
+aload_0
+getfield # // Field attackTarget:Lgame/units/BaseUnit;
+invokevirtual # // Method getEngagementRange:(Lgame/units/BaseUnit;)F
 fstore 17
-aload_0
-aload_0
-getfield # // Field attackTarget:Lgame/units/BaseUnit;
-invokevirtual # // Method getEngagementRange:(Lgame/units/BaseUnit;)F
-fstore 18
+iconst_0
+istore 18
 iconst_0
 istore 19
-iconst_0
-istore 20
+fload 16
 fload 17
-fload 18
-fload 18
+fload 17
 fmul
 fcmpg
 ifge ->
 iconst_1
-istore 20
-iload 20
+istore 18
+iload 18
 ifeq ->
 aload_0
@@ -207,6 +199,6 @@
 ifne ->
 iconst_0
-istore 20
-fload 10
+istore 18
+fload 6
 ldc_w # // float 22500.0f
 fcmpg
@@ -215,5 +207,5 @@
 iconst_0
 putfield # // Field longRangePathing:I
-iload 20
+iload 18
 ifne ->
 aload_0
@@ -221,5 +213,5 @@
 iconst_1
 if_icmpeq ->
-fload 10
+fload 6
 ldc_w # // float 122500.0f
 fcmpl
@@ -230,5 +222,5 @@
 iconst_1
 putfield # // Field longRangePathing:I
-fload 10
+fload 6
 ldc_w # // float 302500.0f
 fcmpl
@@ -238,5 +230,5 @@
 iconst_1
 if_icmpne ->
-fload 10
+fload 6
 ldc_w # // float 202500.0f
 fcmpl
@@ -250,9 +242,9 @@
 ifne ->
 iconst_1
-istore 14
+istore 13
 aload_0
 iconst_0
 putfield # // Field longRangePathing:I
-iload 20
+iload 18
 ifeq ->
 aload_0
@@ -287,9 +279,9 @@
 iconst_1
 putfield # // Field canAttack:Z
-iload 12
-ifeq ->
-iload 14
-ifne ->
-aload 13
+iload 8
+ifeq ->
+iload 13
+ifne ->
+aload 9
 fconst_2
 invokevirtual # // Method game/units/BaseUnit.q:(F)Lgame/units/BaseUnit;
@@ -326,5 +318,5 @@
 ifnull ->
 iconst_1
-istore 14
+istore 13
 aload_0
 getfield # // Field repathCooldown:F
@@ -352,19 +344,19 @@
 iconst_1
 putfield # // Field canAttack:Z
-iload 12
-ifeq ->
-iload 14
-ifne ->
-aload_0
-aload 13
+iload 8
+ifeq ->
+iload 13
+ifne ->
+aload_0
+aload 9
 invokevirtual # // Method canRepairTarget:(Lgame/units/BaseUnit;)Z
 ifeq ->
-aload 13
+aload 9
 getfield # // Field game/units/BaseUnit.currentHealth:F
-aload 13
+aload 9
 getfield # // Field game/units/BaseUnit.maxHealth:F
 fcmpg
 iflt ->
-aload 13
+aload 9
 getfield # // Field game/units/BaseUnit.buildProgress:F
 fconst_1
@@ -372,5 +364,5 @@
 ifge ->
 aload_0
-aload 13
+aload 9
 invokevirtual # // Method canRepairTarget:(Lgame/units/BaseUnit;)Z
 ifeq ->
@@ -378,14 +370,14 @@
 invokevirtual # // Method queueNextWaypoint:()Lgame/units/UnitCommand;
 dup
-astore 7
-ifnull ->
-aload 7
-aload 13
+astore 10
+ifnull ->
+aload 10
+aload 9
 invokevirtual # // Method game/units/UnitCommand.setRepairCommand:(Lgame/units/BaseUnit;)V
-aload 7
+aload 10
 iconst_1
 putfield # // Field game/units/UnitCommand.isRepeating:Z
 iconst_1
-istore 14
+istore 13
 aload_0
 getfield # // Field repathCooldown:F
@@ -396,22 +388,22 @@
 ldc_w # // float 20.0f
 putfield # // Field repathCooldown:F
-iload 12
-ifeq ->
-iload 14
+iload 8
+ifeq ->
+iload 13
 ifne ->
 aload_0
 invokevirtual # // Method canMove:()Z
 ifeq ->
-aload 13
+aload 9
 instanceof # // class game/units/OrderableUnit
 ifeq ->
-aload 13
+aload 9
 checkcast # // class game/units/OrderableUnit
 invokevirtual # // Method getCurrentRepairOrReclaimTarget:()Lgame/units/BaseUnit;
 dup
-astore 5
-ifnull ->
-aload_0
-aload 5
+astore 12
+ifnull ->
+aload_0
+aload 12
 invokevirtual # // Method canRepairTarget:(Lgame/units/BaseUnit;)Z
 ifeq ->
@@ -419,10 +411,10 @@
 invokevirtual # // Method queueNextWaypoint:()Lgame/units/UnitCommand;
 dup
-astore 6
-ifnull ->
-aload 6
-aload 5
+astore 11
+ifnull ->
+aload 11
+aload 12
 invokevirtual # // Method game/units/UnitCommand.setRepairCommand:(Lgame/units/BaseUnit;)V
-aload 6
+aload 11
 iconst_1
 putfield # // Field game/units/UnitCommand.isRepeating:Z
```

## 30. `com.corrodinggames.rts.game.units.OrderableUnit` — `public void requestPathToTarget(float, float, int, boolean, boolean);`

ratio=0.998

```diff
--- original
+++ rewrite
@@ -315,6 +315,4 @@
 astore 14
 aload 14
-ifnonnull ->
-aload 14
 ifnull ->
 aload 14
```

## 31. `com.corrodinggames.rts.game.units.OrderableUnit` — `public float rotateToward(float, float, boolean, boolean);`

ratio=0.994

```diff
--- original
+++ rewrite
@@ -21,6 +21,4 @@
 iconst_0
 putfield # // Field isRotating:Z
-fconst_0
-freturn
 fconst_0
 freturn
```

## 32. `com.corrodinggames.rts.game.units.OrderableUnit` — `private void syncAttackTargetToMovementLevels(com.corrodinggames.rts.gameFramework.GameEngine, float);`

ratio=0.986

```diff
--- original
+++ rewrite
@@ -36,5 +36,6 @@
 invokevirtual # // Method getLinkedTurretIndex:(I)I
 iconst_m1
-if_icmpne ->
+if_icmpeq ->
+goto ->
 aload_0
 iload 5
```

## 33. `com.corrodinggames.rts.game.units.OrderableUnit` — `public boolean isValidNewWaypoint(com.corrodinggames.rts.game.units.UnitCommand, boolean);`

ratio=0.943

```diff
--- original
+++ rewrite
@@ -5,6 +5,4 @@
 ldc_w # // String isValidNewWaypoint: Skipping null waypoint
 invokestatic # // Method gameFramework/GameEngine.logColored:(LString;)V
-iconst_0
-ireturn
 iconst_0
 ireturn
@@ -20,6 +18,4 @@
 ldc_w # // String isValidNewWaypoint: Skipping build waypoint with no buildType
 invokestatic # // Method gameFramework/GameEngine.logColored:(LString;)V
-iconst_0
-ireturn
 iconst_0
 ireturn
@@ -46,6 +42,4 @@
 iconst_0
 ireturn
-iconst_0
-ireturn
 aload_1
 getfield # // Field game/units/UnitCommand.isForceMove:Z
@@ -66,6 +60,4 @@
 iconst_0
 ireturn
-iconst_0
-ireturn
 aload_3
 aload_0
@@ -83,6 +75,4 @@
 iconst_0
 ireturn
-iconst_0
-ireturn
 iconst_1
 ireturn
```

## 34. `com.corrodinggames.rts.game.units.OrderableUnit` — `private void updateLoadIntoCommand(float, com.corrodinggames.rts.game.units.UnitCommand, com.corrodinggames.rts.game.units.UnitStateTracker);`

ratio=0.982

```diff
--- original
+++ rewrite
@@ -35,5 +35,6 @@
 invokevirtual # // Method advanceWaypoint:()V
 aload_2
-ifnull ->
+ifnonnull ->
+return
 aload_2
 getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
@@ -159,6 +160,5 @@
 iconst_0
 putfield # // Field game/units/UnitStateTracker.isReset:Z
-iload 8
-ifeq ->
+return
 aload_2
 getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
```

## 35. `com.corrodinggames.rts.game.units.OrderableUnit` — `private void updateLoadUpCommand(float, com.corrodinggames.rts.game.units.UnitCommand, com.corrodinggames.rts.game.units.UnitStateTracker);`

ratio=0.982

```diff
--- original
+++ rewrite
@@ -39,5 +39,6 @@
 invokevirtual # // Method advanceWaypoint:()V
 aload_2
-ifnull ->
+ifnonnull ->
+return
 aload_0
 aload_2
@@ -102,5 +103,4 @@
 putfield # // Field game/units/UnitStateTracker.isReset:Z
 return
-return
 aload_0
 aload_2
```

## 36. `com.corrodinggames.rts.game.units.OrderableUnit` — `public static com.corrodinggames.rts.gameFramework.graphics.GamePaint a(boolean);`

ratio=0.949

```diff
--- original
+++ rewrite
@@ -3,24 +3,12 @@
 invokespecial # // Method gameFramework/graphics/GamePaint."<init>":()V
 astore_1
+aload_1
 iload_0
-ifeq ->
-aload_1
-iconst_1
 invokevirtual # // Method gameFramework/graphics/GamePaint.a:(Z)V
 aload_1
-iconst_1
+iload_0
 invokevirtual # // Method gameFramework/graphics/GamePaint.d:(Z)V
 aload_1
-iconst_1
-invokevirtual # // Method gameFramework/graphics/GamePaint.b:(Z)V
-goto ->
-aload_1
-iconst_0
-invokevirtual # // Method gameFramework/graphics/GamePaint.a:(Z)V
-aload_1
-iconst_0
-invokevirtual # // Method gameFramework/graphics/GamePaint.d:(Z)V
-aload_1
-iconst_0
+iload_0
 invokevirtual # // Method gameFramework/graphics/GamePaint.b:(Z)V
 aload_1
```

## 37. `com.corrodinggames.rts.game.units.OrderableUnit` — `public float a(float, float, int);`

ratio=0.913

```diff
--- original
+++ rewrite
@@ -3,26 +3,26 @@
 iload_3
 aaload
-astore 5
-aload 5
+astore 4
+aload 4
 getfield # // Field game/units/UnitMovementData.targetX:F
 fload_2
 ldc_w # // float 360.0f
 invokestatic # // Method gameFramework/Utility.rotateTowardsAngle:(FFF)F
-fstore 6
-fload 6
+fstore 5
+fload 5
 fconst_0
 fcmpl
 ifne ->
-fload 6
+fload 5
 freturn
 aload_0
 iload_3
 invokevirtual # // Method w:(I)F
-fstore 7
-fload 7
+fstore 6
+fload 6
 fconst_0
 fcmpg
 ifgt ->
-aload 5
+aload 4
 getfield # // Field game/units/UnitMovementData.targetX:F
 fload_2
@@ -33,19 +33,18 @@
 fmul
 invokestatic # // Method gameFramework/Utility.rotateTowardsAngle:(FFF)F
-fstore 8
+fstore 7
 aload_0
 iload_3
-fload 8
+fload 7
 invokevirtual # // Method a:(IF)V
-fload 6
-fload 8
+fload 5
+fload 7
 fsub
-fstore 4
-goto ->
+freturn
 aload_0
 iload_3
 invokevirtual # // Method y:(I)F
-fstore 8
-fload 6
+fstore 7
+fload 5
 fconst_0
 fcmpl
@@ -54,12 +53,12 @@
 goto ->
 ldc_w # // float -1.0f
-fstore 9
-aload 5
+fstore 8
+aload 4
 getfield # // Field game/units/UnitMovementData.velocityX:F
 invokestatic # // Method gameFramework/Utility.abs:(F)F
-fload 8
+fload 7
 fdiv
-fstore 10
-fload 6
+fstore 9
+fload 5
 fconst_0
 fcmpl
@@ -67,30 +66,9 @@
 iconst_1
 goto ->
-fload 6
-fconst_0
-fcmpl
-ifne ->
 iconst_0
-goto ->
-iconst_m1
-ifle ->
-iconst_1
-goto ->
-iconst_0
-aload 5
+aload 4
 getfield # // Field game/units/UnitMovementData.velocityX:F
 fconst_0
 fcmpl
-ifle ->
-iconst_1
-goto ->
-aload 5
-getfield # // Field game/units/UnitMovementData.velocityX:F
-fconst_0
-fcmpl
-ifne ->
-iconst_0
-goto ->
-iconst_m1
 ifle ->
 iconst_1
@@ -101,31 +79,17 @@
 goto ->
 iconst_0
-istore 11
-fload 6
+istore 10
+fload 5
 invokestatic # // Method gameFramework/Utility.abs:(F)F
-fload 10
+fload 9
 fcmpg
 ifge ->
-iload 11
+iload 10
 ifeq ->
-aload 5
-aload 5
+aload 4
+aload 4
 getfield # // Field game/units/UnitMovementData.velocityX:F
-fload 9
 fload 8
-fmul
-fload 8
-fload_1
-fmul
-invokestatic # // Method gameFramework/Utility.distanceSq:(FFF)F
-putfield # // Field game/units/UnitMovementData.velocityX:F
-goto ->
-aload 5
-aload 5
-getfield # // Field game/units/UnitMovementData.velocityX:F
-fload 9
-aload_0
-iload_3
-invokevirtual # // Method c:(I)F
+fload 7
 fmul
 fload 7
@@ -134,28 +98,40 @@
 invokestatic # // Method gameFramework/Utility.distanceSq:(FFF)F
 putfield # // Field game/units/UnitMovementData.velocityX:F
-aload 5
+goto ->
+aload 4
+aload 4
+getfield # // Field game/units/UnitMovementData.velocityX:F
+fload 8
+aload_0
+iload_3
+invokevirtual # // Method c:(I)F
+fmul
+fload 6
+fload_1
+fmul
+invokestatic # // Method gameFramework/Utility.distanceSq:(FFF)F
+putfield # // Field game/units/UnitMovementData.velocityX:F
+aload 4
 getfield # // Field game/units/UnitMovementData.velocityX:F
 fload_1
 fmul
-fstore 12
-fload 12
+fstore 11
+fload 11
 invokestatic # // Method gameFramework/Utility.abs:(F)F
-fload 6
+fload 5
 invokestatic # // Method gameFramework/Utility.abs:(F)F
 fcmpl
 ifle ->
-aload 5
+aload 4
 fconst_0
 putfield # // Field game/units/UnitMovementData.velocityX:F
-fload 6
-fstore 12
+fload 5
+fstore 11
 aload_0
 iload_3
-fload 12
+fload 11
 invokevirtual # // Method a:(IF)V
-fload 6
-fload 12
+fload 5
+fload 11
 fsub
-fstore 4
-fload 4
 freturn
```

## 38. `com.corrodinggames.rts.game.units.OrderableUnit` — `public void bx();`

ratio=0.920

```diff
--- original
+++ rewrite
@@ -3,8 +3,4 @@
 ifnonnull ->
 return
-aload_0
-getfield # // Field parentEntity:Lgame/units/OrderableUnit;
-getfield # // Field isDead:Z
-ifeq ->
 aload_0
 getfield # // Field parentEntity:Lgame/units/OrderableUnit;
```

## 39. `com.corrodinggames.rts.game.units.OrderableUnit` — `public com.corrodinggames.rts.game.units.custom.price.UnitPrice getRepairOrReclaimPriceDelta();`

ratio=0.932

```diff
--- original
+++ rewrite
@@ -1,17 +1,17 @@
 aload_0
 invokevirtual # // Method getCurrentRepairOrReclaimTarget:()Lgame/units/BaseUnit;
+astore_1
+aload_1
+ifnull ->
+aload_0
+invokevirtual # // Method getCurrentWaypoint:()Lgame/units/UnitCommand;
+dup
 astore_2
+ifnull ->
 aload_2
-ifnull ->
-aload_0
-invokevirtual # // Method getCurrentWaypoint:()Lgame/units/UnitCommand;
-dup
-astore_1
-ifnull ->
-aload_1
 getfield # // Field game/units/UnitCommand.commandType:Lgame/units/UnitCommandType;
 getstatic # // Field game/units/UnitCommandType.repair:Lgame/units/UnitCommandType;
 if_acmpne ->
-aload_2
+aload_1
 getfield # // Field game/units/BaseUnit.buildProgress:F
 fconst_1
@@ -19,9 +19,9 @@
 ifge ->
 aload_0
-aload_2
+aload_1
 invokevirtual # // Method getRepairOrReclaimPrice:(Lgame/units/BaseUnit;)Lgame/units/custom/price/UnitPrice;
 astore_3
 aload_0
-aload_2
+aload_1
 invokevirtual # // Method getRepairProgressRate:(Lgame/units/BaseUnit;)F
 ldc_w # // float 60.0f
@@ -35,5 +35,5 @@
 invokestatic # // Method game/units/custom/price/UnitPrice.a:(Lgame/units/custom/price/UnitPrice;F)Lgame/units/custom/price/UnitPrice;
 areturn
-aload_1
+aload_2
 getfield # // Field game/units/UnitCommand.commandType:Lgame/units/UnitCommandType;
 getstatic # // Field game/units/UnitCommandType.reclaim:Lgame/units/UnitCommandType;
@@ -41,5 +41,5 @@
 aconst_null
 areturn
-aload_2
+aload_1
 getfield # // Field game/units/BaseUnit.buildProgress:F
 fconst_1
@@ -47,9 +47,9 @@
 ifge ->
 aload_0
-aload_2
+aload_1
 invokevirtual # // Method getRepairOrReclaimPrice:(Lgame/units/BaseUnit;)Lgame/units/custom/price/UnitPrice;
 astore_3
 aload_0
-aload_2
+aload_1
 invokevirtual # // Method getReclaimRate:(Lgame/units/BaseUnit;)F
 ldc_w # // float 60.0f
@@ -65,15 +65,15 @@
 areturn
 aload_0
-aload_2
+aload_1
 invokevirtual # // Method y:(Lgame/units/BaseUnit;)Z
 ifeq ->
 aload_0
-aload_2
+aload_1
 invokevirtual # // Method calculateUnitSpeed:(Lgame/units/BaseUnit;)F
 fstore_3
-aload_2
+aload_1
 invokevirtual # // Method game/units/BaseUnit.getBuildPrice:()Lgame/units/custom/price/UnitPrice;
 astore 4
-aload_2
+aload_1
 invokevirtual # // Method game/units/BaseUnit.getReclaimPrice:()Lgame/units/custom/price/UnitPrice;
 astore 5
@@ -86,5 +86,5 @@
 ldc_w # // float 60.0f
 fmul
-aload_2
+aload_1
 getfield # // Field game/units/BaseUnit.maxHealth:F
 fdiv
```

## 40. `com.corrodinggames.rts.game.units.OrderableUnit` — `private void updateAttackTargetState(float, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.game.units.UnitStateTracker, boolean);`

ratio=0.994

```diff
--- original
+++ rewrite
@@ -147,6 +147,5 @@
 fcmpg
 ifge ->
-aload_0
-invokevirtual # // Method be:()Lgame/units/UnitBehaviorType;
+aload 5
 getstatic # // Field game/units/UnitBehaviorType.bomber:Lgame/units/UnitBehaviorType;
 if_acmpeq ->
```

## 41. `com.corrodinggames.rts.game.units.actions.AbstractUnitAction` — `public void renderDisplayText(com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.ui.TextRenderQueue, io.github.rwx.render.canvas.Paint, io.github.rwx.render.canvas.Paint);`

ratio=0.947

```diff
--- original
+++ rewrite
@@ -1,5 +1,5 @@
 aload_2
 getfield # // Field gameFramework/ui/TextRenderQueue.currentPaint:Lrender/canvas/Paint;
-astore 6
+astore 5
 aload_3
 ifnull ->
@@ -8,23 +8,23 @@
 invokevirtual # // Method gameFramework/ui/TextRenderQueue.setCurrentPaint:(Lrender/canvas/Paint;)V
 aload_0
+aload_1
+invokevirtual # // Method getDisplayTextForUnitWithQueueCount:(Lgame/units/BaseUnit;)LString;
+astore 6
+aload_0
 invokevirtual # // Method shouldShowDisplayText:()Z
 ifeq ->
-aload_0
-aload_1
-invokevirtual # // Method getDisplayTextForUnitWithQueueCount:(Lgame/units/BaseUnit;)LString;
-dup
-astore 5
+aload 6
 ifnull ->
-aload 5
+aload 6
 ldc # // String
 invokevirtual # // Method String.equals:(LObject;)Z
 ifne ->
 aload_2
-aload 5
+aload 6
 invokevirtual # // Method gameFramework/ui/TextRenderQueue.addText:(LString;)V
 aload_3
 ifnull ->
 aload_2
-aload 6
+aload 5
 invokevirtual # // Method gameFramework/ui/TextRenderQueue.setCurrentPaint:(Lrender/canvas/Paint;)V
 aload_0
```

## 42. `com.corrodinggames.rts.game.units.buildings.turrets.TurretFactory` — `public void updateTurretRotation(float);`

ratio=0.983

```diff
--- original
+++ rewrite
@@ -70,5 +70,5 @@
 invokevirtual # // Method a:(FFI)F
 pop
-return
+goto ->
 aload_0
 fload_1
@@ -83,5 +83,4 @@
 pop
 return
-return
 aload_0
 iconst_1
```

## 43. `com.corrodinggames.rts.game.units.buildings.turrets.TurretFactory` — `public boolean c(float);`

ratio=0.978

```diff
--- original
+++ rewrite
@@ -10,6 +10,4 @@
 aload_0
 invokevirtual # // Method drawTurret:()V
-iconst_1
-ireturn
 iconst_1
 ireturn
```

## 44. `com.corrodinggames.rts.game.units.buildings.turrets.TurretFactory` — `public void setTurretTypeInternal(java.lang.String);`

ratio=0.919

```diff
--- original
+++ rewrite
@@ -3,5 +3,6 @@
 aload_1
 invokevirtual # // Method game/units/buildings/turrets/TurretImplementation.isSameType:(LString;)Z
-ifne ->
+ifeq ->
+return
 aload_0
 getfield # // Field turretImplementation:Lgame/units/buildings/turrets/TurretImplementation;
```

## 45. `com.corrodinggames.rts.game.units.custom.UnitStats` — `public static com.corrodinggames.rts.game.units.custom.CustomUnitDataField[] a(com.corrodinggames.rts.gameFramework.utility.IniFile, java.lang.String, java.lang.String, com.corrodinggames.rts.game.units.custom.CustomUnitDataField[]);`

ratio=0.974

```diff
--- original
+++ rewrite
@@ -3,5 +3,4 @@
 aload_2
 aconst_null
-checkcast # // class String
 invokevirtual # // Method gameFramework/utility/IniFile.getString:(LString;LString;LString;)LString;
 aload_3
```

## 46. `com.corrodinggames.rts.game.units.custom.condition.StoredResources` — `public java.lang.String a(com.corrodinggames.rts.game.units.BaseUnit, java.lang.String, int, boolean);`

ratio=0.953

```diff
--- original
+++ rewrite
@@ -22,5 +22,5 @@
 astore 12
 iload 4
-ifne ->
+ifeq ->
 aload 12
 getfield # // Field game/units/custom/condition/StoredResourceEntry.a:Lgame/units/custom/condition/resources/Resource;
@@ -49,20 +49,15 @@
 ifge ->
 aload 12
-getfield # // Field game/units/custom/condition/StoredResourceEntry.b:D
-dload 5
-dsub
-dstore 13
-aload 12
 getfield # // Field game/units/custom/condition/StoredResourceEntry.a:Lgame/units/custom/condition/resources/Resource;
 invokevirtual # // Method game/units/custom/condition/resources/Resource.i:()LString;
-astore 15
+astore 13
 aload 7
 ifnonnull ->
-aload 15
+aload 13
 astore 7
 goto ->
 aload 7
 aload_2
-aload 15
+aload 13
 invokedynamic #, 0 // InvokeDynamic #:makeConcatWithConstants:(LString;LString;LString;)LString;
 astore 7
```

## 47. `com.corrodinggames.rts.game.units.custom.condition.StoredResources` — `public void a(com.corrodinggames.rts.gameFramework.ui.TextRenderQueue, boolean, boolean, int, boolean, boolean, com.corrodinggames.rts.game.units.BaseUnit, int);`

ratio=0.996

```diff
--- original
+++ rewrite
@@ -43,5 +43,5 @@
 astore 15
 iload 5
-ifne ->
+ifeq ->
 aload 15
 invokevirtual # // Method game/units/custom/condition/resources/Resource.a:()Z
```

## 48. `com.corrodinggames.rts.gameFramework.Command` — `public void precomputeCommandTargets();`

ratio=0.981

```diff
--- original
+++ rewrite
@@ -31,5 +31,6 @@
 aload_0
 getfield # // Field unitCommand:Lgame/units/UnitCommand;
-ifnull ->
+ifnonnull ->
+return
 aload_0
 getfield # // Field unitCommand:Lgame/units/UnitCommand;
@@ -83,5 +84,6 @@
 aload 7
 invokevirtual # // Method game/units/OrderableUnit.getCurrentWaypoint:()Lgame/units/UnitCommand;
-ifnonnull ->
+ifnull ->
+goto ->
 iconst_0
 istore 8
```

## 49. `com.corrodinggames.rts.gameFramework.Command` — `public void executeCommand();`

ratio=0.965

```diff
--- original
+++ rewrite
@@ -387,19 +387,19 @@
 ifnull ->
 aconst_null
-astore 4
+astore_2
 aconst_null
-astore 5
+astore 4
 aload_0
 getfield # // Field selectedUnits:LgameFramework/utility/FastArrayList;
 invokevirtual # // Method gameFramework/utility/FastArrayList.iterator:()Lutil/Iterator;
+astore 5
+aload 5
+invokeinterface #, 1 // InterfaceMethod util/Iterator.hasNext:()Z
+ifeq ->
+aload 5
+invokeinterface #, 1 // InterfaceMethod util/Iterator.next:()LObject;
+checkcast # // class game/units/OrderableUnit
 astore 6
 aload 6
-invokeinterface #, 1 // InterfaceMethod util/Iterator.hasNext:()Z
-ifeq ->
-aload 6
-invokeinterface #, 1 // InterfaceMethod util/Iterator.next:()LObject;
-checkcast # // class game/units/OrderableUnit
-astore 7
-aload 7
 getfield # // Field game/units/OrderableUnit.team:Lgame/PlayerTeam;
 aload_0
@@ -409,39 +409,39 @@
 aload_0
 getfield # // Field sourceTeam:Lgame/PlayerTeam;
-aload 7
+aload 6
 getfield # // Field game/units/OrderableUnit.team:Lgame/PlayerTeam;
 invokevirtual # // Method canIssueOrdersToTeam:(Lgame/PlayerTeam;Lgame/PlayerTeam;)Z
 ifne ->
-aload 4
+aload_2
 ifnonnull ->
 ldc_w # // String
 astore_2
 goto ->
-aload 4
+aload_2
 invokedynamic #, 0 // InvokeDynamic #:makeConcatWithConstants:(LString;)LString;
 astore_2
-aload 5
+aload 4
 ifnonnull ->
-aload 7
-astore 5
+aload 6
+astore 4
 aload_2
-aload 7
+aload 6
 getfield # // Field game/units/OrderableUnit.objectId:J
 invokedynamic #, 0 // InvokeDynamic #:makeConcatWithConstants:(LString;J)LString;
-astore 4
-aload 6
+astore_2
+aload 5
 invokeinterface #, 1 // InterfaceMethod util/Iterator.remove:()V
 goto ->
-aload 7
+aload 6
 invokevirtual # // Method game/units/OrderableUnit.canNotBeGivenOrdersByPlayer:()Z
 ifeq ->
-aload 7
+aload 6
 getfield # // Field game/units/OrderableUnit.objectId:J
 invokedynamic #, 0 // InvokeDynamic #:makeConcatWithConstants:(J)LString;
 invokestatic # // Method gameFramework/CommandController.logWithRateLimit:(LString;)V
-aload 6
+aload 5
 invokeinterface #, 1 // InterfaceMethod util/Iterator.remove:()V
 goto ->
-aload 4
+aload_2
 ifnull ->
 aload_0
@@ -451,25 +451,25 @@
 getfield # // Field sourceTeam:Lgame/PlayerTeam;
 getfield # // Field game/PlayerTeam.teamName:LString;
-aload 4
+aload_2
 invokedynamic #, 0 // InvokeDynamic #:makeConcatWithConstants:(ILString;LString;)LString;
 iconst_1
 invokestatic # // Method gameFramework/network/NetworkEngine.reportDesyncVerbose:(LString;Z)V
-aload 5
+aload 4
 ifnull ->
 ldc_w # // String
-astore 7
-aload 5
+astore 6
+aload 4
 getfield # // Field game/units/OrderableUnit.team:Lgame/PlayerTeam;
 ifnull ->
-aload 7
-aload 5
+aload 6
+aload 4
 getfield # // Field game/units/OrderableUnit.team:Lgame/PlayerTeam;
 getfield # // Field game/PlayerTeam.teamId:I
-aload 5
+aload 4
 getfield # // Field game/units/OrderableUnit.team:Lgame/PlayerTeam;
 getfield # // Field game/PlayerTeam.teamName:LString;
 invokedynamic #, 0 // InvokeDynamic #:makeConcatWithConstants:(LString;ILString;)LString;
-astore 7
-aload 7
+astore 6
+aload 6
 invokestatic # // Method gameFramework/CommandController.logWithRateLimit:(LString;)V
 aload_0
@@ -533,5 +533,6 @@
 getfield # // Field game/units/OrderableUnit.isTransportAttached:Z
 iload 6
-if_icmpne ->
+if_icmpeq ->
+goto ->
 aload_0
 getfield # // Field isInstantCommand:Z
```

## 50. `com.corrodinggames.rts.gameFramework.GameEngine` — `public static final boolean hasTimeElapsed(long, long);`

ratio=0.944

```diff
--- original
+++ rewrite
@@ -14,5 +14,5 @@
 ifge ->
 iconst_1
-ireturn
+goto ->
 iconst_0
 ireturn
```

## 51. `com.corrodinggames.rts.gameFramework.GameEngine` — `public float getScreenScale();`

ratio=0.962

```diff
--- original
+++ rewrite
@@ -9,8 +9,8 @@
 getfield # // Field settingsEngine:LgameFramework/SettingsEngine;
 getfield # // Field gameFramework/SettingsEngine.renderDensity:F
-fmul
 aload_0
 getfield # // Field settingsEngine:LgameFramework/SettingsEngine;
 getfield # // Field gameFramework/SettingsEngine.uiRenderScale:F
+fmul
 fmul
 fstore_1
```

## 52. `com.corrodinggames.rts.gameFramework.GameEngine` — `public java.lang.String getPlatformName();`

ratio=0.952

```diff
--- original
+++ rewrite
@@ -11,5 +11,5 @@
 aload_1
 invokedynamic #, 0 // InvokeDynamic #:makeConcatWithConstants:(LString;)LString;
-areturn
+goto ->
 ldc_w # // String IOS
 areturn
```

## 53. `com.corrodinggames.rts.gameFramework.GameEngine` — `public boolean isInGameOrLobby();`

ratio=0.900

```diff
--- original
+++ rewrite
@@ -1,7 +1,5 @@
 aload_0
 getfield # // Field networkEngine:LgameFramework/network/NetworkEngine;
-ifnonnull ->
-iconst_0
-ireturn
+ifnull ->
 aload_0
 getfield # // Field networkEngine:LgameFramework/network/NetworkEngine;
```

## 54. `com.corrodinggames.rts.gameFramework.GameEngine` — `public void setViewpoint(float, float);`

ratio=0.986

```diff
--- original
+++ rewrite
@@ -39,9 +39,9 @@
 fdiv
 putfield # // Field viewpointYSnapped:F
-bipush 90
-istore_3
 invokestatic # // Method isSpaceGame:()Z
 ifeq ->
 sipush 210
+goto ->
+bipush 90
 istore_3
 aload_0
```

## 55. `com.corrodinggames.rts.gameFramework.SettingsEngine` — `public synchronized boolean save();`

ratio=0.991

```diff
--- original
+++ rewrite
@@ -57,10 +57,4 @@
 pop
 aload_1
-ldc # // String enableMouseCapture
-aload_0
-getfield # // Field enableMouseCapture:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
 ldc # // String androidNoSoundPrioritiesDebug
 aload_0
@@ -105,5 +99,11 @@
 pop
 aload_1
-ldc # // String scrollSpeed
+ldc # // String shownAudioWarning
+aload_0
+getfield # // Field shownAudioWarning:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String scrollSpeed
 aload_0
 getfield # // Field scrollSpeed:F
@@ -117,4 +117,118 @@
 pop
 aload_1
+ldc_w # // String batterySaving
+aload_0
+getfield # // Field batterySaving:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String highRefreshRate
+aload_0
+getfield # // Field highRefreshRate:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String slick2dFullScreen
+aload_0
+getfield # // Field slick2dFullScreen:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String renderVsync
+aload_0
+getfield # // Field renderVsync:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String renderSmoothDelta
+aload_0
+getfield # // Field renderSmoothDelta:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String renderBackground
+aload_0
+getfield # // Field renderBackground:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String renderExtraLayers
+aload_0
+getfield # // Field renderExtraLayers:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String renderControls
+aload_0
+getfield # // Field renderControls:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String renderDoubleScale
+aload_0
+getfield # // Field renderDoubleScale:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String renderWithLineWidth
+aload_0
+getfield # // Field renderWithLineWidth:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String renderClouds
+aload_0
+getfield # // Field renderClouds:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String softFogFading
+aload_0
+getfield # // Field softFogFading:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String newRender
+aload_0
+getfield # // Field newRender:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String shaderEffects
+aload_0
+getfield # // Field shaderEffects:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String teamShaders
+aload_0
+getfield # // Field teamShaders:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String unlockedScreenRotation
+aload_0
+getfield # // Field unlockedScreenRotation:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String immersiveFullScreen
+aload_0
+getfield # // Field immersiveFullScreen:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String displayOverCutout
+aload_0
+getfield # // Field displayOverCutout:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String landscapeOrientation
+aload_0
+getfield # // Field landscapeOrientation:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
 ldc_w # // String onscreenControls
 aload_0
@@ -135,76 +249,4 @@
 pop
 aload_1
-ldc_w # // String batterySaving
-aload_0
-getfield # // Field batterySaving:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String highRefreshRate
-aload_0
-getfield # // Field highRefreshRate:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String slick2dFullScreen
-aload_0
-getfield # // Field slick2dFullScreen:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String renderVsync
-aload_0
-getfield # // Field renderVsync:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String renderSmoothDelta
-aload_0
-getfield # // Field renderSmoothDelta:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String unlockedScreenRotation
-aload_0
-getfield # // Field unlockedScreenRotation:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String renderBackground
-aload_0
-getfield # // Field renderBackground:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String renderExtraLayers
-aload_0
-getfield # // Field renderExtraLayers:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String renderControls
-aload_0
-getfield # // Field renderControls:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String immersiveFullScreen
-aload_0
-getfield # // Field immersiveFullScreen:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String displayOverCutout
-aload_0
-getfield # // Field displayOverCutout:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String renderDoubleScale
-aload_0
-getfield # // Field renderDoubleScale:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
 ldc_w # // String showUnitGroups
 aload_0
@@ -213,22 +255,4 @@
 pop
 aload_1
-ldc_w # // String renderWithLineWidth
-aload_0
-getfield # // Field renderWithLineWidth:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String renderClouds
-aload_0
-getfield # // Field renderClouds:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String softFogFading
-aload_0
-getfield # // Field softFogFading:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
 ldc_w # // String showUnitWaypoints
 aload_0
@@ -333,22 +357,4 @@
 pop
 aload_1
-ldc_w # // String newRender
-aload_0
-getfield # // Field newRender:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String shaderEffects
-aload_0
-getfield # // Field shaderEffects:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String teamShaders
-aload_0
-getfield # // Field teamShaders:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
 ldc_w # // String sendReports
 aload_0
@@ -357,7 +363,19 @@
 pop
 aload_1
-ldc_w # // String shownAudioWarning
-aload_0
-getfield # // Field shownAudioWarning:Z
+ldc_w # // String showChatAndPingShortcuts
+aload_0
+getfield # // Field showChatAndPingShortcuts:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String smartSelection_v2
+aload_0
+getfield # // Field smartSelection_v2:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String enableMouseCapture
+aload_0
+getfield # // Field enableMouseCapture:Z
 invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
 pop
@@ -375,289 +393,271 @@
 pop
 aload_1
+ldc_w # // String mouseOrders
+aload_0
+getfield # // Field mouseOrders:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String mousePlacement
+aload_0
+getfield # // Field mousePlacement:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String locationDpad
+aload_0
+getfield # // Field locationDpad:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String locationAction
+aload_0
+getfield # // Field locationAction:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String keyAction
+aload_0
+getfield # // Field keyAction:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String keyJump
+aload_0
+getfield # // Field keyJump:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String keyLeft
+aload_0
+getfield # // Field keyLeft:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String keyRight
+aload_0
+getfield # // Field keyRight:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String keyDown
+aload_0
+getfield # // Field keyDown:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String saveMultiplayerReplays
+aload_0
+getfield # // Field saveMultiplayerReplays:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String replaysShowRecordedChat
+aload_0
+getfield # // Field replaysShowRecordedChat:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String lastNetworkPlayerName
+aload_0
+getfield # // Field lastNetworkPlayerName:LString;
+invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
+pop
+aload_1
+ldc_w # // String lastNetworkIP
+aload_0
+getfield # // Field lastNetworkIP:LString;
+invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
+pop
+aload_1
+ldc_w # // String lastP2PRoomId
+aload_0
+getfield # // Field lastP2PRoomId:LString;
+invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
+pop
+aload_1
+ldc_w # // String lastDebugOption
+aload_0
+getfield # // Field lastDebugOption:LString;
+invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
+pop
+aload_1
+ldc_w # // String networkPort
+aload_0
+getfield # // Field networkPort:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String udpInMultiplayer
+aload_0
+getfield # // Field udpInMultiplayer:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String banTimeInSecondsAfterKick
+aload_0
+getfield # // Field banTimeInSecondsAfterKick:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String uuid
+aload_0
+getfield # // Field uuid:LString;
+invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
+pop
+aload_1
+ldc_w # // String networkClientId
+aload_0
+getfield # // Field networkClientId:LString;
+invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
+pop
+aload_1
+ldc_w # // String networkServerId
+aload_0
+getfield # // Field networkServerId:LString;
+invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
+pop
+aload_1
+ldc_w # // String numIncompleteLoadAttempts
+aload_0
+getfield # // Field numIncompleteLoadAttempts:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String numLoadsSinceRunningGameOrNormalExit
+aload_0
+getfield # // Field numLoadsSinceRunningGameOrNormalExit:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String numberOfWins
+aload_0
+getfield # // Field numberOfWins:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String rateGameShown
+aload_0
+getfield # // Field rateGameShown:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String lastSeenMessageId
+aload_0
+getfield # // Field lastSeenMessageId:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String lastSeenMessageIds
+aload_0
+getfield # // Field lastSeenMessageIds:LString;
+invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
+pop
+aload_1
+ldc_w # // String nextBackgroundMap
+aload_0
+getfield # // Field nextBackgroundMap:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String teamUnitCapSinglePlayer
+aload_0
+getfield # // Field teamUnitCapSinglePlayer:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String teamUnitCapHostedGame
+aload_0
+getfield # // Field teamUnitCapHostedGame:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String autosaving
+aload_0
+getfield # // Field autosaving:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String modSettings
+aload_0
+getfield # // Field modSettings:LString;
+invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
+pop
+aload_1
+ldc_w # // String modSettingsVersion
+aload_0
+getfield # // Field modSettingsVersion:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String storageType
+aload_0
+getfield # // Field storageType:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String hasSelectedAStorageType
+aload_0
+getfield # // Field hasSelectedAStorageType:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String hadStoragePermissionInPast
+aload_0
+getfield # // Field hadStoragePermissionInPast:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String loadDisabledModData
+aload_0
+getfield # // Field loadDisabledModData:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String lastModCount
+aload_0
+getfield # // Field lastModCount:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
+ldc_w # // String modSAFlinks
+aload_0
+getfield # // Field modSAFlinks:LString;
+invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
+pop
+aload_1
+ldc_w # // String externalSAFWorking
+aload_0
+getfield # // Field externalSAFWorking:Z
+invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
+pop
+aload_1
+ldc_w # // String externalSAFLink
+aload_0
+getfield # // Field externalSAFLink:LString;
+invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
+pop
+aload_1
+ldc_w # // String externalSAFPathShown
+aload_0
+getfield # // Field externalSAFPathShown:LString;
+invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
+pop
+aload_1
+ldc_w # // String externalSAFPathExtra
+aload_0
+getfield # // Field externalSAFPathExtra:LString;
+invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
+pop
+aload_1
+ldc_w # // String aiDifficulty
+aload_0
+getfield # // Field aiDifficulty:I
+invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
+pop
+aload_1
 ldc_w # // String forceEnglish
 aload_0
 getfield # // Field forceEnglish:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String saveMultiplayerReplays
-aload_0
-getfield # // Field saveMultiplayerReplays:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String replaysShowRecordedChat
-aload_0
-getfield # // Field replaysShowRecordedChat:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String lastNetworkPlayerName
-aload_0
-getfield # // Field lastNetworkPlayerName:LString;
-invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
-pop
-aload_1
-ldc_w # // String lastNetworkIP
-aload_0
-getfield # // Field lastNetworkIP:LString;
-invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
-pop
-aload_1
-ldc_w # // String lastP2PRoomId
-aload_0
-getfield # // Field lastP2PRoomId:LString;
-invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
-pop
-aload_1
-ldc_w # // String lastDebugOption
-aload_0
-getfield # // Field lastDebugOption:LString;
-invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
-pop
-aload_1
-ldc_w # // String aiDifficulty
-aload_0
-getfield # // Field aiDifficulty:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String locationDpad
-aload_0
-getfield # // Field locationDpad:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String locationAction
-aload_0
-getfield # // Field locationAction:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String keyAction
-aload_0
-getfield # // Field keyAction:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String keyJump
-aload_0
-getfield # // Field keyJump:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String keyLeft
-aload_0
-getfield # // Field keyLeft:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String keyRight
-aload_0
-getfield # // Field keyRight:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String keyDown
-aload_0
-getfield # // Field keyDown:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String landscapeOrientation
-aload_0
-getfield # // Field landscapeOrientation:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String networkPort
-aload_0
-getfield # // Field networkPort:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String udpInMultiplayer
-aload_0
-getfield # // Field udpInMultiplayer:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String banTimeInSecondsAfterKick
-aload_0
-getfield # // Field banTimeInSecondsAfterKick:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String numIncompleteLoadAttempts
-aload_0
-getfield # // Field numIncompleteLoadAttempts:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String numLoadsSinceRunningGameOrNormalExit
-aload_0
-getfield # // Field numLoadsSinceRunningGameOrNormalExit:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String numberOfWins
-aload_0
-getfield # // Field numberOfWins:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String rateGameShown
-aload_0
-getfield # // Field rateGameShown:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String uuid
-aload_0
-getfield # // Field uuid:LString;
-invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
-pop
-aload_1
-ldc_w # // String networkClientId
-aload_0
-getfield # // Field networkClientId:LString;
-invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
-pop
-aload_1
-ldc_w # // String networkServerId
-aload_0
-getfield # // Field networkServerId:LString;
-invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
-pop
-aload_1
-ldc_w # // String lastSeenMessageId
-aload_0
-getfield # // Field lastSeenMessageId:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String lastSeenMessageIds
-aload_0
-getfield # // Field lastSeenMessageIds:LString;
-invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
-pop
-aload_1
-ldc_w # // String nextBackgroundMap
-aload_0
-getfield # // Field nextBackgroundMap:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String showChatAndPingShortcuts
-aload_0
-getfield # // Field showChatAndPingShortcuts:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String modSettings
-aload_0
-getfield # // Field modSettings:LString;
-invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
-pop
-aload_1
-ldc_w # // String modSettingsVersion
-aload_0
-getfield # // Field modSettingsVersion:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String storageType
-aload_0
-getfield # // Field storageType:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String hasSelectedAStorageType
-aload_0
-getfield # // Field hasSelectedAStorageType:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String hadStoragePermissionInPast
-aload_0
-getfield # // Field hadStoragePermissionInPast:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String teamUnitCapSinglePlayer
-aload_0
-getfield # // Field teamUnitCapSinglePlayer:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String teamUnitCapHostedGame
-aload_0
-getfield # // Field teamUnitCapHostedGame:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String loadDisabledModData
-aload_0
-getfield # // Field loadDisabledModData:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String lastModCount
-aload_0
-getfield # // Field lastModCount:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String modSAFlinks
-aload_0
-getfield # // Field modSAFlinks:LString;
-invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
-pop
-aload_1
-ldc_w # // String externalSAFWorking
-aload_0
-getfield # // Field externalSAFWorking:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String externalSAFLink
-aload_0
-getfield # // Field externalSAFLink:LString;
-invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
-pop
-aload_1
-ldc_w # // String externalSAFPathShown
-aload_0
-getfield # // Field externalSAFPathShown:LString;
-invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
-pop
-aload_1
-ldc_w # // String externalSAFPathExtra
-aload_0
-getfield # // Field externalSAFPathExtra:LString;
-invokeinterface #, 3 // InterfaceMethod Preference.putString:(LString;LString;)LPreference;
-pop
-aload_1
-ldc_w # // String smartSelection_v2
-aload_0
-getfield # // Field smartSelection_v2:Z
-invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
-pop
-aload_1
-ldc_w # // String mouseOrders
-aload_0
-getfield # // Field mouseOrders:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String mousePlacement
-aload_0
-getfield # // Field mousePlacement:I
-invokeinterface #, 3 // InterfaceMethod Preference.putInt:(LString;I)LPreference;
-pop
-aload_1
-ldc_w # // String autosaving
-aload_0
-getfield # // Field autosaving:Z
 invokeinterface #, 3 // InterfaceMethod Preference.putBoolean:(LString;Z)LPreference;
 pop
```

## 56. `com.corrodinggames.rts.gameFramework.effects.BuildPreview` — `public com.corrodinggames.rts.gameFramework.effects.BuildPreview();`

ratio=0.923

```diff
--- original
+++ rewrite
@@ -1,7 +1,4 @@
 aload_0
 invokespecial # // Method Object."<init>":()V
-aload_0
-iconst_1
-putfield # // Field previewUnitLevel:I
 aload_0
 iconst_0
@@ -10,4 +7,7 @@
 iconst_0
 putfield # // Field forceDraw:Z
+aload_0
+iconst_1
+putfield # // Field previewUnitLevel:I
 aload_0
 ldc # // float 0.04f
@@ -23,4 +23,4 @@
 pop
 getstatic # // Field activePreviews:LgameFramework/utility/TransactionalArrayList;
-invokevirtual # // Method gameFramework/utility/TransactionalArrayList.a:()V
+invokevirtual # // Method gameFramework/utility/TransactionalArrayList.commit:()V
 return
```

## 57. `com.corrodinggames.rts.gameFramework.effects.BuildPreview` — `public static com.corrodinggames.rts.gameFramework.effects.BuildPreview findClosestPreview(com.corrodinggames.rts.game.PlayerTeam, float, float);`

ratio=0.970

```diff
--- original
+++ rewrite
@@ -15,5 +15,6 @@
 aload 4
 getfield # // Field isBuilding:Z
-ifeq ->
+ifne ->
+goto ->
 aload 4
 getfield # // Field worldX:F
```

## 58. `com.corrodinggames.rts.gameFramework.effects.BuildPreview` — `public static boolean isRectOverBlueprint(com.corrodinggames.rts.game.PlayerTeam, io.github.rwx.geometry.RectF, int);`

ratio=0.953

```diff
--- original
+++ rewrite
@@ -20,5 +20,6 @@
 aload 6
 getfield # // Field isBuilding:Z
-ifeq ->
+ifne ->
+goto ->
 iload_2
 iconst_m1
@@ -27,5 +28,6 @@
 aload 6
 getfield # // Field buildQueueId:I
-if_icmpne ->
+if_icmpeq ->
+goto ->
 aload 6
 getfield # // Field unitType:Lgame/units/UnitType;
```

## 59. `com.corrodinggames.rts.gameFramework.effects.Effect` — `public void reset();`

ratio=0.957

```diff
--- original
+++ rewrite
@@ -1,5 +1,6 @@
 aload_0
 getfield # // Field isActive:Z
-ifeq ->
+ifne ->
+return
 aload_0
 iconst_0
@@ -21,5 +22,6 @@
 getfield # // Field emitRecursionDepth:S
 bipush 20
-if_icmpge ->
+if_icmplt ->
+return
 aload_0
 getfield # // Field posX:F
```

## 60. `com.corrodinggames.rts.gameFramework.effects.Effect` — `public boolean update(com.corrodinggames.rts.gameFramework.GameEngine, boolean);`

ratio=0.964

```diff
--- original
+++ rewrite
@@ -1,6 +1,6 @@
 getstatic # // Field gameFramework/effects/EffectManager.rect:Lgeometry/Rect;
-astore 7
+astore_3
 getstatic # // Field gameFramework/effects/EffectManager.rectF:Lgeometry/RectF;
-astore 8
+astore 4
 aload_0
 getfield # // Field delayedStartTimer:F
@@ -33,5 +33,5 @@
 getfield # // Field template:Lgame/units/custom/EffectTemplate;
 getfield # // Field game/units/custom/EffectTemplate.imageStrip:LgameFramework/effects/SpriteSheet;
-astore_3
+astore 5
 goto ->
 getstatic # // Field gameFramework/effects/EffectManager.effectTemplates:[LgameFramework/effects/SpriteSheet;
@@ -39,21 +39,21 @@
 getfield # // Field stripIndex:I
 aaload
-astore_3
+astore 5
+aload 5
+getfield # // Field gameFramework/effects/SpriteSheet.singleFrame:Z
+ifne ->
+aload_0
+getfield # // Field frameIndex:I
+aload 5
 aload_3
-getfield # // Field gameFramework/effects/SpriteSheet.singleFrame:Z
-ifne ->
-aload_0
-getfield # // Field frameIndex:I
+invokestatic # // Method computeSpriteRect:(ILgameFramework/effects/SpriteSheet;Lgeometry/Rect;)V
+goto ->
 aload_3
-aload 7
-invokestatic # // Method computeSpriteRect:(ILgameFramework/effects/SpriteSheet;Lgeometry/Rect;)V
-goto ->
-aload 7
-iconst_0
-iconst_0
-aload_3
+iconst_0
+iconst_0
+aload 5
 getfield # // Field gameFramework/effects/SpriteSheet.texture:LgameFramework/graphics/Texture;
 invokevirtual # // Method gameFramework/graphics/Texture.m:()I
-aload_3
+aload 5
 getfield # // Field gameFramework/effects/SpriteSheet.texture:LgameFramework/graphics/Texture;
 invokevirtual # // Method gameFramework/graphics/Texture.l:()I
@@ -68,5 +68,5 @@
 getfield # // Field posZ:F
 invokestatic # // Method gameFramework/Utility.createPointWithOffset:(FFF)Lgeometry/PointF;
-astore 4
+astore 6
 goto ->
 aload_0
@@ -76,5 +76,5 @@
 fconst_0
 invokestatic # // Method gameFramework/Utility.createPointWithOffset:(FFF)Lgeometry/PointF;
-astore 4
+astore 6
 aload_0
 getfield # // Field drawLayer:S
@@ -84,7 +84,7 @@
 goto ->
 iconst_0
-istore 9
-fconst_1
-fstore 10
+istore 7
+fconst_1
+fstore 8
 aload_0
 getfield # // Field scaleFrom:F
@@ -112,5 +112,5 @@
 fsub
 invokestatic # // Method gameFramework/Utility.lerp:(FFF)F
-fstore 10
+fstore 8
 aload_0
 getfield # // Field drawLayer:S
@@ -120,11 +120,11 @@
 goto ->
 iconst_0
-istore 11
+istore 9
 aload_0
 getfield # // Field scaleWithZoom:Z
 ifeq ->
-iload 11
-ifeq ->
-fload 10
+iload 9
+ifeq ->
+fload 8
 fconst_1
 aload_1
@@ -135,5 +135,5 @@
 getfield # // Field gameFramework/GameEngine.screenScale:F
 fmul
-fstore 10
+fstore 8
 fconst_1
 aload_0
@@ -143,10 +143,10 @@
 fdiv
 fsub
-fstore 11
+fstore 9
 aload_0
 getfield # // Field scaleXFrom:F
 invokestatic # // Method Float.isNaN:(F)Z
 ifeq ->
-fload 10
+fload 8
 goto ->
 aload_0
@@ -154,12 +154,12 @@
 aload_0
 getfield # // Field scaleXTo:F
-fload 11
+fload 9
 invokestatic # // Method gameFramework/Utility.lerp:(FFF)F
-fstore 12
+fstore 10
 aload_0
 getfield # // Field scaleYFrom:F
 invokestatic # // Method Float.isNaN:(F)Z
 ifeq ->
-fload 10
+fload 8
 goto ->
 aload_0
@@ -167,21 +167,21 @@
 aload_0
 getfield # // Field scaleYTo:F
-fload 11
+fload 9
 invokestatic # // Method gameFramework/Utility.lerp:(FFF)F
-fstore 13
-aload 8
-aload 4
+fstore 11
+aload 4
+aload 6
 getfield # // Field geometry/PointF.x:F
-aload 4
+aload 6
 getfield # // Field geometry/PointF.y:F
-aload 4
+aload 6
 getfield # // Field geometry/PointF.x:F
-aload 7
+aload_3
 invokevirtual # // Method geometry/Rect.b:()I
 i2f
 fadd
-aload 4
+aload 6
 getfield # // Field geometry/PointF.y:F
-aload 7
+aload_3
 invokevirtual # // Method geometry/Rect.c:()I
 i2f
@@ -191,11 +191,11 @@
 getfield # // Field isCentered:Z
 ifeq ->
-aload 8
-aload 8
+aload 4
+aload 4
 invokevirtual # // Method geometry/RectF.b:()F
 fneg
 fconst_2
 fdiv
-aload 8
+aload 4
 invokevirtual # // Method geometry/RectF.c:()F
 fneg
@@ -208,12 +208,12 @@
 fcmpl
 ifeq ->
-aload 8
-fconst_0
-aload 8
+aload 4
+fconst_0
+aload 4
 invokevirtual # // Method geometry/RectF.c:()F
 aload_0
 getfield # // Field verticalAnchorOffset:F
 fmul
-fload 10
+fload 8
 fmul
 invokevirtual # // Method geometry/RectF.a:(FF)V
@@ -223,7 +223,7 @@
 fcmpl
 ifeq ->
-aload 8
-fconst_0
-aload 8
+aload 4
+fconst_0
+aload 4
 invokevirtual # // Method geometry/RectF.c:()F
 ldc # // float 0.5f
@@ -241,5 +241,5 @@
 getfield # // Field ignoreParentZ:Z
 ifne ->
-aload 8
+aload 4
 aload_0
 getfield # // Field parentObject:LgameFramework/GameObject;
@@ -254,5 +254,5 @@
 invokevirtual # // Method geometry/RectF.a:(FF)V
 goto ->
-aload 8
+aload 4
 aload_0
 getfield # // Field parentObject:LgameFramework/GameObject;
@@ -262,5 +262,5 @@
 getfield # // Field gameFramework/GameObject.posY:F
 invokevirtual # // Method geometry/RectF.a:(FF)V
-iload 9
+iload 7
 ifeq ->
 aload_0
@@ -269,5 +269,5 @@
 aload_1
 getfield # // Field gameFramework/GameEngine.bufferedVisibleWorldRect:Lgeometry/Rect;
-aload 8
+aload 4
 invokestatic # // Method gameFramework/Utility.rectanglesOverlap:(Lgeometry/Rect;Lgeometry/RectF;)Z
 ifne ->
@@ -277,5 +277,5 @@
 getfield # // Field showInFog:Z
 ifne ->
-iload 9
+iload 7
 ifne ->
 aload_0
@@ -284,7 +284,7 @@
 aload_1
 getfield # // Field gameFramework/GameEngine.tileMap:Lgame/map/TileMap;
-aload 8
+aload 4
 invokevirtual # // Method geometry/RectF.d:()F
-aload 8
+aload 4
 invokevirtual # // Method geometry/RectF.e:()F
 aload_1
@@ -297,7 +297,7 @@
 iconst_1
 putfield # // Field visibilityChecked:Z
-iload 9
-ifne ->
-aload 8
+iload 7
+ifne ->
+aload 4
 aload_1
 getfield # // Field gameFramework/GameEngine.viewpointXSnapped:F
@@ -312,5 +312,5 @@
 fcmpl
 ifeq ->
-aload 8
+aload 4
 fconst_0
 aload_0
@@ -334,4 +334,8 @@
 getfield # // Field lifeTimer:F
 fsub
+fstore 12
+fconst_1
+fstore 13
+fconst_1
 fstore 14
 fconst_1
@@ -339,8 +343,4 @@
 fconst_1
 fstore 16
-fconst_1
-fstore 17
-fconst_1
-fstore 18
 aload_0
 getfield # // Field colorPaint:LgameFramework/graphics/GamePaint;
@@ -350,5 +350,5 @@
 goto ->
 iconst_0
-istore 19
+istore 17
 aload_0
 getfield # // Field startColor:I
@@ -361,28 +361,38 @@
 ldc_w # // float 0.003921569f
 fmul
-fstore 15
+fstore 13
 aload_0
 getfield # // Field startColor:I
 invokestatic # // Method render/canvas/ArgbColor.b:(I)I
-istore 20
+istore 18
 aload_0
 getfield # // Field startColor:I
 invokestatic # // Method render/canvas/ArgbColor.c:(I)I
-istore 21
+istore 19
 aload_0
 getfield # // Field startColor:I
 invokestatic # // Method render/canvas/ArgbColor.d:(I)I
-istore 22
+istore 20
+iload 18
+sipush 255
+if_icmpne ->
+iload 19
+sipush 255
+if_icmpne ->
 iload 20
 sipush 255
-if_icmpne ->
-iload 21
-sipush 255
-if_icmpne ->
-iload 22
-sipush 255
 if_icmpeq ->
 iconst_1
-istore 19
+istore 17
+iload 18
+i2f
+ldc_w # // float 0.003921569f
+fmul
+fstore 14
+iload 19
+i2f
+ldc_w # // float 0.003921569f
+fmul
+fstore 15
 iload 20
 i2f
@@ -390,14 +400,4 @@
 fmul
 fstore 16
-iload 21
-i2f
-ldc_w # // float 0.003921569f
-fmul
-fstore 17
-iload 22
-i2f
-ldc_w # // float 0.003921569f
-fmul
-fstore 18
 aload_0
 getfield # // Field endColorTransitionTime:F
@@ -411,5 +411,5 @@
 ldc_w # // float 0.003921569f
 fmul
-fstore 20
+fstore 18
 aload_0
 getfield # // Field endColor:I
@@ -418,5 +418,5 @@
 ldc_w # // float 0.003921569f
 fmul
-fstore 21
+fstore 19
 aload_0
 getfield # // Field endColor:I
@@ -425,5 +425,5 @@
 ldc_w # // float 0.003921569f
 fmul
-fstore 22
+fstore 20
 aload_0
 getfield # // Field endColor:I
@@ -432,97 +432,97 @@
 ldc_w # // float 0.003921569f
 fmul
-fstore 23
+fstore 21
 aload_0
 getfield # // Field endColorTransitionTime:F
-fload 14
+fload 12
 fcmpg
 ifgt ->
+fload 18
+fstore 13
+iconst_1
+istore 17
+fload 19
+fstore 14
 fload 20
 fstore 15
-iconst_1
-istore 19
 fload 21
 fstore 16
+goto ->
+fload 12
+aload_0
+getfield # // Field endColorTransitionTime:F
+fdiv
+fstore 22
+fconst_1
 fload 22
-fstore 17
+fsub
+fstore 23
+fload 13
 fload 23
-fstore 18
-goto ->
+fmul
+fload 18
+fload 22
+fmul
+fadd
+fstore 13
+iconst_1
+istore 17
 fload 14
-aload_0
-getfield # // Field endColorTransitionTime:F
-fdiv
-fstore 24
-fconst_1
-fload 24
-fsub
-fstore 25
+fload 23
+fmul
+fload 19
+fload 22
+fmul
+fadd
+fstore 14
 fload 15
-fload 25
+fload 23
 fmul
 fload 20
-fload 24
+fload 22
 fmul
 fadd
 fstore 15
-iconst_1
-istore 19
 fload 16
-fload 25
+fload 23
 fmul
 fload 21
-fload 24
+fload 22
 fmul
 fadd
 fstore 16
-fload 17
-fload 25
-fmul
-fload 22
-fload 24
-fmul
-fadd
-fstore 17
-fload 18
-fload 25
-fmul
-fload 23
-fload 24
-fmul
-fadd
+aload_0
+getfield # // Field fadeIn:Z
+ifeq ->
+fload 12
+aload_0
+getfield # // Field fadeDuration:F
+fcmpl
+iflt ->
+fload 13
+aload_0
+getfield # // Field lifeTimer:F
+aload_0
+getfield # // Field lifeMax:F
+aload_0
+getfield # // Field fadeDuration:F
+fsub
+fdiv
+fmul
+aload_0
+getfield # // Field alpha:F
+fmul
 fstore 18
-aload_0
-getfield # // Field fadeIn:Z
-ifeq ->
-fload 14
-aload_0
-getfield # // Field fadeDuration:F
-fcmpl
-iflt ->
-fload 15
-aload_0
-getfield # // Field lifeTimer:F
-aload_0
-getfield # // Field lifeMax:F
-aload_0
-getfield # // Field fadeDuration:F
-fsub
-fdiv
-fmul
-aload_0
-getfield # // Field alpha:F
-fmul
-fstore 5
 goto ->
 aload_0
 getfield # // Field fadeOut:Z
 ifeq ->
-fload 14
+fload 12
 aload_0
 getfield # // Field fadeDuration:F
 fcmpg
 ifge ->
-fload 15
-fload 14
+fload 13
+fload 12
 aload_0
 getfield # // Field fadeDuration:F
@@ -532,28 +532,28 @@
 getfield # // Field alpha:F
 fmul
-fstore 5
-goto ->
-fload 15
+fstore 18
+goto ->
+fload 13
 aload_0
 getfield # // Field alpha:F
 fmul
-fstore 5
-fload 5
+fstore 18
+fload 18
 fconst_1
 fcmpl
 ifle ->
 fconst_1
-fstore 5
-fload 5
+fstore 18
+fload 18
 fconst_0
 fcmpg
 ifge ->
 fconst_0
-fstore 5
-iconst_0
-istore 20
+fstore 18
+iconst_0
+istore 19
 aload_1
 getfield # // Field gameFramework/GameEngine.renderGraphicsEngine:LgameFramework/graphics/GraphicsEngine;
-astore 21
+astore 20
 aload_0
 getfield # // Field rotation:F
@@ -562,42 +562,42 @@
 ifeq ->
 iconst_1
-istore 20
-aload 21
+istore 19
+aload 20
 invokeinterface #, 1 // InterfaceMethod gameFramework/graphics/GraphicsEngine.k:()V
-aload 21
+aload 20
 aload_0
 getfield # // Field rotation:F
 ldc_w # // float 90.0f
 fadd
-aload 8
+aload 4
 invokevirtual # // Method geometry/RectF.d:()F
-aload 8
+aload 4
 invokevirtual # // Method geometry/RectF.e:()F
 invokeinterface #, 4 // InterfaceMethod gameFramework/graphics/GraphicsEngine.a:(FFF)V
-fload 12
-fconst_1
-fcmpl
-ifne ->
-fload 13
-fconst_1
-fcmpl
-ifeq ->
-iload 20
-ifne ->
-iconst_1
-istore 20
-aload 21
+fload 10
+fconst_1
+fcmpl
+ifne ->
+fload 11
+fconst_1
+fcmpl
+ifeq ->
+iload 19
+ifne ->
+iconst_1
+istore 19
+aload 20
 invokeinterface #, 1 // InterfaceMethod gameFramework/graphics/GraphicsEngine.k:()V
-aload 21
-fload 12
-fload 13
-aload 8
+aload 20
+fload 10
+fload 11
+aload 4
 invokevirtual # // Method geometry/RectF.d:()F
-aload 8
+aload 4
 invokevirtual # // Method geometry/RectF.e:()F
 invokeinterface #, 5 // InterfaceMethod gameFramework/graphics/GraphicsEngine.a:(FFFF)V
 iload_2
 ifeq ->
-fload 5
+fload 18
 ldc_w # // float 3.0f
 fdiv
@@ -605,16 +605,16 @@
 fconst_1
 invokestatic # // Method gameFramework/Utility.clampTo255:(FFF)F
-fstore 5
+fstore 18
+fconst_0
+fstore 14
+fconst_0
+fstore 15
 fconst_0
 fstore 16
-fconst_0
-fstore 17
-fconst_0
-fstore 18
-iconst_1
-istore 19
-iload 19
-ifeq ->
-aload 21
+iconst_1
+istore 17
+iload 17
+ifeq ->
+aload 20
 invokeinterface #, 1 // InterfaceMethod gameFramework/graphics/GraphicsEngine.backendCapabilities:()LgameFramework/graphics/GraphicsBackendCapabilities;
 invokevirtual # // Method gameFramework/graphics/GraphicsBackendCapabilities.getRequiresImageTintColorFilter:()Z
@@ -626,22 +626,22 @@
 ifnonnull ->
 sipush 255
+fload 14
+ldc_w # // float 255.0f
+fmul
+f2i
+fload 15
+ldc_w # // float 255.0f
+fmul
+f2i
 fload 16
 ldc_w # // float 255.0f
 fmul
 f2i
-fload 17
-ldc_w # // float 255.0f
-fmul
-f2i
-fload 18
-ldc_w # // float 255.0f
-fmul
-f2i
 invokestatic # // Method gameFramework/Utility.packArgb:(IIII)I
-istore 22
+istore 21
 getstatic # // Field cachedLightingColorFilter:Lrender/canvas/MultiplyAddColorFilter;
 ifnull ->
 getstatic # // Field cachedLightingColorFilterColor:I
-iload 22
+iload 21
 if_icmpne ->
 aload_0
@@ -651,9 +651,9 @@
 new # // class render/canvas/MultiplyAddColorFilter
 dup
-iload 22
+iload 21
 iconst_0
 invokespecial # // Method render/canvas/MultiplyAddColorFilter."<init>":(II)V
 putstatic # // Field cachedLightingColorFilter:Lrender/canvas/MultiplyAddColorFilter;
-iload 22
+iload 21
 putstatic # // Field cachedLightingColorFilterColor:I
 aload_0
@@ -662,6 +662,6 @@
 aload_0
 getfield # // Field lightingColorFilter:Lrender/canvas/MultiplyAddColorFilter;
-astore 22
-aload 22
+astore 21
+aload 21
 ifnull ->
 aload_0
@@ -670,5 +670,5 @@
 aload_0
 getfield # // Field colorPaint:LgameFramework/graphics/GamePaint;
-aload 22
+aload 21
 invokevirtual # // Method gameFramework/graphics/GamePaint.a:(Lrender/canvas/ColorFilter;)Lrender/canvas/ColorFilter;
 pop
@@ -677,5 +677,5 @@
 putfield # // Field hasColorFilterApplied:Z
 iconst_1
-istore 19
+istore 17
 goto ->
 aload_0
@@ -711,8 +711,8 @@
 putstatic # // Field gameFramework/effects/EffectManager.shader:LgameFramework/graphics/ShaderProgram;
 goto ->
-astore 23
+astore 22
 new # // class RuntimeException
 dup
-aload 23
+aload 22
 invokespecial # // Method RuntimeException."<init>":(LThrowable;)V
 athrow
@@ -722,6 +722,6 @@
 ifnull ->
 getstatic # // Field gameFramework/effects/EffectManager.displacementEffect:Lrender/canvas/DisplacementEffect;
-astore 23
-aload 23
+astore 22
+aload 22
 aload_0
 getfield # // Field effectManager:LgameFramework/effects/EffectManager;
@@ -734,9 +734,9 @@
 aload_0
 getfield # // Field colorPaint:LgameFramework/graphics/GamePaint;
-aload 23
+aload 22
 invokevirtual # // Method gameFramework/graphics/GamePaint.a:(Lrender/canvas/DisplacementEffect;)V
 getstatic # // Field gameFramework/effects/EffectManager.shader:LgameFramework/graphics/ShaderProgram;
-astore 24
-aload 24
+astore 23
+aload 23
 ldc_w # // String screenBase
 aload_0
@@ -744,5 +744,5 @@
 getfield # // Field gameFramework/effects/EffectManager.texture:LgameFramework/graphics/Texture;
 invokevirtual # // Method gameFramework/graphics/ShaderProgram.a:(LString;LgameFramework/graphics/Texture;)V
-aload 24
+aload 23
 ldc_w # // String screenBaseSize
 aload_0
@@ -750,5 +750,5 @@
 getfield # // Field gameFramework/effects/EffectManager.texture:LgameFramework/graphics/Texture;
 invokevirtual # // Method gameFramework/graphics/ShaderProgram.b:(LString;LgameFramework/graphics/Texture;)V
-aload 24
+aload 23
 ldc_w # // String u_resolution
 aload_1
@@ -757,5 +757,5 @@
 getfield # // Field gameFramework/GameEngine.screenHeight:F
 invokevirtual # // Method gameFramework/graphics/ShaderProgram.a:(LString;FF)V
-aload 24
+aload 23
 ldc_w # // String u_offsetBy
 ldc_w # // float 0.12f
@@ -764,5 +764,5 @@
 fmul
 invokevirtual # // Method gameFramework/graphics/ShaderProgram.a:(LString;F)V
-aload 24
+aload 23
 ldc_w # // String u_uiScaling
 fconst_1
@@ -770,28 +770,28 @@
 aload_0
 getfield # // Field colorPaint:LgameFramework/graphics/GamePaint;
-aload 24
+aload 23
 invokevirtual # // Method gameFramework/graphics/GamePaint.a:(LgameFramework/graphics/ShaderProgram;)V
 iconst_1
-istore 19
-iload 19
-ifne ->
-aload_0
-fload 5
+istore 17
+iload 17
+ifne ->
+aload_0
+fload 18
 invokevirtual # // Method getTexture:(F)LgameFramework/graphics/GamePaint;
-astore 6
+astore 22
 goto ->
 aload_0
 getfield # // Field colorPaint:LgameFramework/graphics/GamePaint;
-astore 6
+astore 22
 sipush 255
+fload 14
+ldc_w # // float 255.0f
+fmul
+f2i
+fload 15
+ldc_w # // float 255.0f
+fmul
+f2i
 fload 16
-ldc_w # // float 255.0f
-fmul
-f2i
-fload 17
-ldc_w # // float 255.0f
-fmul
-f2i
-fload 18
 ldc_w # // float 255.0f
 fmul
@@ -801,5 +801,5 @@
 aload_0
 getfield # // Field cachedAlpha:F
-fload 5
+fload 18
 fsub
 fstore 24
@@ -817,5 +817,5 @@
 if_icmpeq ->
 aload_0
-fload 5
+fload 18
 putfield # // Field cachedAlpha:F
 aload_0
@@ -824,17 +824,17 @@
 aload_0
 getfield # // Field colorPaint:LgameFramework/graphics/GamePaint;
-fload 5
+fload 18
+ldc_w # // float 255.0f
+fmul
+f2i
+fload 14
+ldc_w # // float 255.0f
+fmul
+f2i
+fload 15
 ldc_w # // float 255.0f
 fmul
 f2i
 fload 16
-ldc_w # // float 255.0f
-fmul
-f2i
-fload 17
-ldc_w # // float 255.0f
-fmul
-f2i
-fload 18
 ldc_w # // float 255.0f
 fmul
@@ -845,5 +845,5 @@
 getfield # // Field text:LString;
 ifnull ->
-aload 6
+aload 22
 astore 23
 aload_0
@@ -853,13 +853,13 @@
 getfield # // Field textPaint:Lrender/canvas/Paint;
 astore 23
-aload 21
+aload 20
 aload_0
 getfield # // Field text:LString;
-aload 8
+aload 4
 invokevirtual # // Method geometry/RectF.d:()F
 aload_0
 getfield # // Field textXOffset:F
 fadd
-aload 8
+aload 4
 invokevirtual # // Method geometry/RectF.e:()F
 aload_0
@@ -879,8 +879,8 @@
 invokestatic # // Method gameFramework/Utility.createPointWithOffset:(FFF)Lgeometry/PointF;
 astore 23
-aload 21
-aload 8
+aload 20
+aload 4
 getfield # // Field geometry/RectF.a:F
-aload 8
+aload 4
 getfield # // Field geometry/RectF.b:F
 aload 23
@@ -901,28 +901,26 @@
 iload_2
 ifeq ->
-aload_3
+aload 5
 getfield # // Field gameFramework/effects/SpriteSheet.shadowTexture:LgameFramework/graphics/Texture;
 ifnull ->
-aload 21
+aload 20
+aload 5
+getfield # // Field gameFramework/effects/SpriteSheet.shadowTexture:LgameFramework/graphics/Texture;
 aload_3
-getfield # // Field gameFramework/effects/SpriteSheet.shadowTexture:LgameFramework/graphics/Texture;
-aload 7
-aload 8
-aload 6
+aload 4
+aload 22
 invokeinterface #, 5 // InterfaceMethod gameFramework/graphics/GraphicsEngine.a:(LgameFramework/graphics/Texture;Lgeometry/Rect;Lgeometry/RectF;Lrender/canvas/Paint;)V
 goto ->
-aload 21
+aload 20
+aload 5
+getfield # // Field gameFramework/effects/SpriteSheet.texture:LgameFramework/graphics/Texture;
 aload_3
-getfield # // Field gameFramework/effects/SpriteSheet.texture:LgameFramework/graphics/Texture;
-aload 7
-aload 8
-aload 6
+aload 4
+aload 22
 invokeinterface #, 5 // InterfaceMethod gameFramework/graphics/GraphicsEngine.a:(LgameFramework/graphics/Texture;Lgeometry/Rect;Lgeometry/RectF;Lrender/canvas/Paint;)V
-iload 20
-ifeq ->
-aload 21
+iload 19
+ifeq ->
+aload 20
 invokeinterface #, 1 // InterfaceMethod gameFramework/graphics/GraphicsEngine.l:()V
-iconst_1
-ireturn
 iconst_1
 ireturn
```

## 61. `com.corrodinggames.rts.gameFramework.effects.EffectEmitter` — `public void update(float);`

ratio=0.995

```diff
--- original
+++ rewrite
@@ -77,6 +77,6 @@
 getfield # // Field effectQuality:LgameFramework/effects/EffectQuality;
 invokevirtual # // Method gameFramework/effects/EffectManager.createEffectInternal:(FFFLgameFramework/effects/EffectType;ZLgameFramework/effects/EffectQuality;)LgameFramework/effects/Effect;
-dup
 astore_2
+aload_2
 ifnull ->
 aload_2
```

## 62. `com.corrodinggames.rts.gameFramework.effects.EffectEmitter` — `public com.corrodinggames.rts.gameFramework.effects.EffectEmitter(com.corrodinggames.rts.gameFramework.effects.EffectManager);`

ratio=0.905

```diff
--- original
+++ rewrite
@@ -4,4 +4,7 @@
 iconst_1
 putfield # // Field isEmitting:Z
+aload_0
+iconst_0
+putfield # // Field emitWhenOffscreen:Z
 aload_0
 iconst_0
@@ -14,7 +17,4 @@
 putfield # // Field endColorTransitionTime:I
 aload_0
-iconst_0
-putfield # // Field emitWhenOffscreen:Z
-aload_0
 aload_1
 putfield # // Field effectManager:LgameFramework/effects/EffectManager;
```

## 63. `com.corrodinggames.rts.gameFramework.effects.EffectManager` — `public com.corrodinggames.rts.gameFramework.effects.Effect createFlameEffectInternal(float, float, float, float, int, int);`

ratio=0.986

```diff
--- original
+++ rewrite
@@ -28,5 +28,5 @@
 putfield # // Field gameFramework/effects/Effect.currentFrame:F
 aload 7
-ldc # // float 0.4f
+ldc_w # // float 0.4f
 putfield # // Field gameFramework/effects/Effect.animateFrameSpeed:F
 aload 7
```

## 64. `com.corrodinggames.rts.gameFramework.effects.EffectManager` — `public void createDirectedExplosion(float, float, float, int, float, float, float);`

ratio=0.940

```diff
--- original
+++ rewrite
@@ -22,5 +22,5 @@
 fload 9
 invokestatic # // Method gameFramework/Utility.fastCos:(F)F
-ldc_w # // float -5.0f
+ldc # // float -5.0f
 fmul
 fadd
@@ -28,5 +28,5 @@
 fload 9
 invokestatic # // Method gameFramework/Utility.fastSin:(F)F
-ldc_w # // float -5.0f
+ldc # // float -5.0f
 fmul
 fadd
@@ -44,5 +44,5 @@
 putfield # // Field gameFramework/effects/Effect.fadeOut:Z
 aload 10
-ldc_w # // float 7.0f
+ldc # // float 7.0f
 putfield # // Field gameFramework/effects/Effect.fadeDuration:F
 iinc 8, 45
```

## 65. `com.corrodinggames.rts.gameFramework.effects.EffectManager` — `public com.corrodinggames.rts.gameFramework.effects.Effect createBloodEffectInternal(float, float, float, float, float);`

ratio=0.990

```diff
--- original
+++ rewrite
@@ -60,5 +60,5 @@
 invokestatic # // Method gameFramework/Utility.randomFloatInRange:(FF)F
 fstore 8
-ldc # // float 0.4f
+ldc_w # // float 0.4f
 ldc_w # // float 1.2f
 invokestatic # // Method gameFramework/Utility.randomFloatInRange:(FF)F
```

## 66. `com.corrodinggames.rts.gameFramework.effects.EffectManager` — `public com.corrodinggames.rts.gameFramework.effects.Effect createMuzzleFlash(float, float, float, float, int);`

ratio=0.986

```diff
--- original
+++ rewrite
@@ -40,5 +40,5 @@
 putfield # // Field gameFramework/effects/Effect.velocityY:F
 aload 6
-ldc_w # // float 30.0f
+ldc # // float 30.0f
 putfield # // Field gameFramework/effects/Effect.lifeTimer:F
 aload 6
```

## 67. `com.corrodinggames.rts.gameFramework.effects.EffectManager` — `public com.corrodinggames.rts.gameFramework.effects.Effect getNewEffect(com.corrodinggames.rts.gameFramework.effects.EffectQuality);`

ratio=0.995

```diff
--- original
+++ rewrite
@@ -69,5 +69,4 @@
 iconst_1
 aconst_null
-checkcast # // class gameFramework/effects/EffectQuality
 invokevirtual # // Method findFreeEffect:(ZLgameFramework/effects/EffectQuality;)LgameFramework/effects/Effect;
 astore 5
```

## 68. `com.corrodinggames.rts.gameFramework.effects.EffectManager` — `public com.corrodinggames.rts.gameFramework.effects.Effect createRedLaserEffect(float, float, float, int, float, float);`

ratio=0.984

```diff
--- original
+++ rewrite
@@ -27,5 +27,5 @@
 putfield # // Field gameFramework/effects/Effect.fadeIn:Z
 aload 7
-ldc_w # // float 0.2f
+ldc # // float 0.2f
 putfield # // Field gameFramework/effects/Effect.scaleFrom:F
 aload 7
```

## 69. `com.corrodinggames.rts.gameFramework.path.PathEngine` — `public void a();`

ratio=0.902

```diff
--- original
+++ rewrite
@@ -168,35 +168,27 @@
 iload 20
 ifeq ->
+iload 16
+aload_0
+getfield # // Field heightTiles:S
+imul
+iload 17
+iadd
+istore 21
 aload 5
 getfield # // Field gameFramework/pathfinding/PathCostMap.d:[B
-iload 16
-aload_0
-getfield # // Field heightTiles:S
-imul
-iload 17
-iadd
-baload
-istore 21
+iload 21
+baload
+istore 22
 aload 5
 getfield # // Field gameFramework/pathfinding/PathCostMap.e:[B
-iload 16
-aload_0
-getfield # // Field heightTiles:S
-imul
-iload 17
-iadd
-baload
-istore 22
+iload 21
+baload
+istore 23
 aload 5
 getfield # // Field gameFramework/pathfinding/PathCostMap.f:[B
-iload 16
-aload_0
-getfield # // Field heightTiles:S
-imul
-iload 17
-iadd
-baload
-istore 23
-iload 21
+iload 21
+baload
+istore 24
+iload 22
 iconst_m1
 if_icmpne ->
@@ -204,9 +196,9 @@
 istore_1
 goto ->
-iload 21
+iload 22
 iconst_2
 imul
 istore_1
-iload 22
+iload 23
 iconst_m1
 if_icmpne ->
@@ -214,9 +206,9 @@
 istore_2
 goto ->
-iload 22
+iload 23
 iconst_2
 imul
 istore_2
-iload 23
+iload 24
 iconst_m1
 if_icmpne ->
@@ -224,8 +216,8 @@
 istore_3
 goto ->
-iload 23
-ifeq ->
-iinc 23, 30
-iload 23
+iload 24
+ifeq ->
+iinc 24, 30
+iload 24
 iconst_2
 imul
@@ -253,10 +245,5 @@
 aload 5
 getfield # // Field gameFramework/pathfinding/PathCostMap.f:[B
-iload 16
-aload_0
-getfield # // Field heightTiles:S
-imul
-iload 17
-iadd
+iload 21
 baload
 invokedynamic #, 0 // InvokeDynamic #:makeConcatWithConstants:(I)LString;
```

## 70. `com.corrodinggames.rts.gameFramework.path.PathEngine` — `public void c(float);`

ratio=0.983

```diff
--- original
+++ rewrite
@@ -18,5 +18,5 @@
 getstatic # // Field d:Z
 ifeq ->
-iconst_1
+iconst_0
 istore_2
 invokestatic # // Method gameFramework/GameEngine.getInstance:()LgameFramework/GameEngine;
```

## 71. `com.corrodinggames.rts.gameFramework.pathfinding.PathCostMap` — `public void c(com.corrodinggames.rts.game.units.OrderableUnit);`

ratio=0.908

```diff
--- original
+++ rewrite
@@ -15,6 +15,4 @@
 putfield # // Field o:Z
 return
-invokestatic # // Method gameFramework/GameEngine.getCurrentTimeMillis:()J
-pop2
 aload_0
 aload_0
@@ -27,5 +25,5 @@
 aload_0
 getfield # // Field e:[B
-astore_3
+astore_2
 aload_0
 getfield # // Field a:Lgame/units/UnitMovementType;
@@ -37,38 +35,38 @@
 getfield # // Field q:LgameFramework/path/PathEngine;
 getfield # // Field gameFramework/path/PathEngine.tileMap:Lgame/map/TileMap;
+astore_3
+getstatic # // Field game/units/BaseUnit.bE:LgameFramework/utility/UnitList;
+invokevirtual # // Method gameFramework/utility/UnitList.a:()[Lgame/units/BaseUnit;
 astore 4
 getstatic # // Field game/units/BaseUnit.bE:LgameFramework/utility/UnitList;
-invokevirtual # // Method gameFramework/utility/UnitList.a:()[Lgame/units/BaseUnit;
-astore 5
-getstatic # // Field game/units/BaseUnit.bE:LgameFramework/utility/UnitList;
 invokevirtual # // Method gameFramework/utility/UnitList.size:()I
+istore 5
+iconst_0
 istore 6
-iconst_0
-istore 7
-iload 7
 iload 6
+iload 5
 if_icmpge ->
-aload 5
-iload 7
+aload 4
+iload 6
 aaload
-astore 8
-aload 8
+astore 7
+aload 7
 invokevirtual # // Method game/units/BaseUnit.bI:()Z
 ifeq ->
-aload 8
+aload 7
 getfield # // Field game/units/BaseUnit.isDead:Z
 ifne ->
-aload 8
-aload 4
+aload 7
+aload_3
 aload_0
 getfield # // Field n:Lgeometry/Point;
 invokevirtual # // Method game/units/BaseUnit.a:(Lgame/map/TileMap;Lgeometry/Point;)Lgeometry/Point;
-astore 9
-aload 9
+astore 8
+aload 8
 getfield # // Field geometry/Point.worldX:I
+istore 9
+aload 8
+getfield # // Field geometry/Point.worldY:I
 istore 10
-aload 9
-getfield # // Field geometry/Point.worldY:I
-istore 11
 aload_0
 getfield # // Field a:Lgame/units/UnitMovementType;
@@ -76,39 +74,38 @@
 invokevirtual # // Method game/units/UnitMovementType.equals:(LObject;)Z
 ifeq ->
-aload 8
+aload 7
 invokevirtual # // Method game/units/BaseUnit.cd:()Lgeometry/Rect;
-astore_2
 goto ->
-aload 8
+aload 7
 invokevirtual # // Method game/units/BaseUnit.cc:()Lgeometry/Rect;
-astore_2
-iload 10
-aload_2
+astore 11
+iload 9
+aload 11
 getfield # // Field geometry/Rect.a:I
 iadd
 istore 12
 iload 12
-iload 10
-aload_2
+iload 9
+aload 11
 getfield # // Field geometry/Rect.c:I
 iadd
 if_icmpgt ->
-iload 11
-aload_2
+iload 10
+aload 11
 getfield # // Field geometry/Rect.b:I
 iadd
 istore 13
 iload 13
-iload 11
-aload_2
+iload 10
+aload 11
 getfield # // Field geometry/Rect.d:I
 iadd
 if_icmpgt ->
-aload 4
+aload_3
 iload 12
 iload 13
 invokevirtual # // Method game/map/TileMap.isInBounds:(II)Z
 ifeq ->
-aload_3
+aload_2
 iload 12
 aload_0
@@ -123,5 +120,5 @@
 iinc 12, 1
 goto ->
-iinc 7, 1
+iinc 6, 1
 goto ->
 return
```

## 72. `com.corrodinggames.rts.gameFramework.pathfinding.PathCostMap` — `public void e();`

ratio=0.954

```diff
--- original
+++ rewrite
@@ -1,4 +1,2 @@
-invokestatic # // Method gameFramework/GameEngine.getCurrentTimeMillis:()J
-pop2
 aload_0
 getfield # // Field height:I
@@ -160,12 +158,8 @@
 aload_0
 getfield # // Field f:[B
-astore 18
-iload 17
-istore 19
-aload 18
-iload 19
+iload 17
 dup2
 baload
-bipush 6
+iload 16
 iadd
 i2b
@@ -180,12 +174,13 @@
 aload_0
 getfield # // Field f:[B
-astore 18
-iload 17
-istore 19
-aload 18
-iload 19
+iload 17
 dup2
 baload
-iconst_1
+iload 16
+i2d
+ldc2_w # // double 0.333d
+dmul
+d2i
+i2b
 iadd
 i2b
```

## 73. `com.corrodinggames.rts.gameFramework.pathfinding.PathCostMap` — `final void a(com.corrodinggames.rts.game.map.TileMap, short, short, byte[]);`

ratio=0.975

```diff
--- original
+++ rewrite
@@ -2,26 +2,26 @@
 iconst_3
 isub
-istore 6
+istore 5
 iload_3
 iconst_3
 isub
-istore 7
+istore 6
 iload_2
 iconst_3
 iadd
-istore 8
+istore 7
 iload_3
 iconst_3
 iadd
-istore 9
-iload 6
-ifge ->
-iconst_0
-istore 6
-iload 7
-ifge ->
-iconst_0
-istore 7
-iload 8
+istore 8
+iload 5
+ifge ->
+iconst_0
+istore 5
+iload 6
+ifge ->
+iconst_0
+istore 6
+iload 7
 aload_1
 getfield # // Field game/map/TileMap.tileCountX:I
@@ -33,6 +33,6 @@
 iconst_1
 isub
-istore 8
-iload 9
+istore 7
+iload 8
 aload_1
 getfield # // Field game/map/TileMap.tileCountY:I
@@ -44,5 +44,10 @@
 iconst_1
 isub
-istore 9
+istore 8
+iload 5
+istore 9
+iload 9
+iload 7
+if_icmpgt ->
 iload 6
 istore 10
@@ -50,16 +55,13 @@
 iload 8
 if_icmpgt ->
-iload 7
-istore 11
-iload 11
-iload 9
-if_icmpgt ->
-aload 4
-iload 10
+iload 9
 aload_0
 getfield # // Field height:I
 imul
-iload 11
-iadd
+iload 10
+iadd
+istore 11
+aload 4
+iload 11
 baload
 istore 12
@@ -68,24 +70,19 @@
 iload_2
 iload_3
-iload 10
-iload 11
+iload 9
+iload 10
 invokestatic # // Method gameFramework/Utility.chebyshevDistance:(IIII)I
-dup
-istore 5
+istore 13
+iload 13
 iload 12
 if_icmpge ->
 aload 4
-iload 10
-aload_0
-getfield # // Field height:I
-imul
-iload 11
-iadd
-iload 5
+iload 11
+iload 13
 i2b
 bastore
-iinc 11, 1
-goto ->
 iinc 10, 1
+goto ->
+iinc 9, 1
 goto ->
 return
```

## 74. `com.corrodinggames.rts.gameFramework.pathfinding.PathCostMap` — `final byte a(com.corrodinggames.rts.game.map.TileMap, short, short);`

ratio=0.989

```diff
--- original
+++ rewrite
@@ -15,41 +15,41 @@
 iconst_3
 isub
-istore 5
+istore 4
 iload_2
 iconst_3
 iadd
-istore 6
+istore 5
 iload_3
 iconst_3
 iadd
+istore 6
+iconst_4
 istore 7
-iconst_4
-istore 8
 iload_2
 iconst_3
 isub
+istore 8
+iload 8
+iload 5
+if_icmpgt ->
+iload 4
 istore 9
 iload 9
 iload 6
 if_icmpgt ->
-iload 5
+iconst_0
 istore 10
-iload 10
-iload 7
-if_icmpgt ->
-iconst_0
-istore 11
 aload_1
+iload 8
 iload 9
-iload 10
 invokevirtual # // Method game/map/TileMap.isInBounds:(II)Z
 ifeq ->
 aload_0
 getfield # // Field d:[B
-iload 9
+iload 8
 aload_0
 getfield # // Field height:I
 imul
-iload 10
+iload 9
 iadd
 baload
@@ -57,12 +57,12 @@
 if_icmpne ->
 iconst_1
-istore 11
+istore 10
 aload_0
 getfield # // Field e:[B
-iload 9
+iload 8
 aload_0
 getfield # // Field height:I
 imul
-iload 10
+iload 9
 iadd
 baload
@@ -70,26 +70,26 @@
 if_icmpne ->
 iconst_1
-istore 11
+istore 10
 goto ->
 iconst_1
-istore 11
-iload 11
+istore 10
+iload 10
 ifeq ->
 iload_2
 iload_3
+iload 8
 iload 9
-iload 10
 invokestatic # // Method gameFramework/Utility.chebyshevDistance:(IIII)I
-dup
-istore 4
-iload 8
+istore 11
+iload 11
+iload 7
 if_icmpge ->
-iload 4
-istore 8
-iinc 10, 1
-goto ->
+iload 11
+istore 7
 iinc 9, 1
 goto ->
-iload 8
+iinc 8, 1
+goto ->
+iload 7
 i2b
 ireturn
```

## 75. `com.corrodinggames.rts.gameFramework.ui.Minimap` — `public void draw(float);`

ratio=0.915

```diff
--- original
+++ rewrite
@@ -1,7 +1,7 @@
 invokestatic # // Method gameFramework/GameEngine.getInstance:()LgameFramework/GameEngine;
+astore_2
+aload_2
+getfield # // Field gameFramework/GameEngine.renderGraphicsEngine:LgameFramework/graphics/GraphicsEngine;
 astore_3
-aload_3
-getfield # // Field gameFramework/GameEngine.renderGraphicsEngine:LgameFramework/graphics/GraphicsEngine;
-astore 4
 aload_0
 invokevirtual # // Method updateMinimapPosition:()V
@@ -46,5 +46,5 @@
 aload_0
 invokevirtual # // Method updateElementPositions:()V
-aload_3
+aload_2
 getfield # // Field gameFramework/GameEngine.tileMap:Lgame/map/TileMap;
 getfield # // Field game/map/TileMap.fogEnabled:Z
@@ -103,5 +103,5 @@
 ldc_w # // float 0.005f
 fsub
-fstore 5
+fstore 4
 aload_0
 aload_0
@@ -112,10 +112,10 @@
 d2f
 putfield # // Field fogRefreshProgress:F
-fload 5
+fload 4
 fconst_0
 fcmpg
 ifge ->
 fconst_0
-fstore 5
+fstore 4
 aload_0
 getfield # // Field fogRefreshProgress:F
@@ -130,9 +130,9 @@
 putfield # // Field isFogRefreshActive:Z
 aload_0
-fload 5
+fload 4
 aload_0
 getfield # // Field fogRefreshProgress:F
 invokevirtual # // Method drawFog:(FF)V
-aload 4
+aload_3
 aload_0
 getfield # // Field unitsTexture:LgameFramework/graphics/Texture;
@@ -169,22 +169,22 @@
 invokevirtual # // Method geometry/Rect.a:(IIII)V
 iconst_0
+istore 4
+iconst_0
 istore 5
 iconst_0
 istore 6
-iconst_0
-istore 7
 getstatic # // Field game/Projectile.a:LgameFramework/utility/FastArrayList;
 invokevirtual # // Method gameFramework/utility/FastArrayList.a:()[LObject;
-astore 8
+astore 7
 getstatic # // Field game/Projectile.a:LgameFramework/utility/FastArrayList;
 getfield # // Field gameFramework/utility/FastArrayList.size:I
+istore 8
+iconst_0
 istore 9
-iconst_0
-istore 10
-iload 10
 iload 9
+iload 8
 if_icmpge ->
-aload 8
-iload 10
+aload 7
+iload 9
 aaload
 checkcast # // class game/Projectile
@@ -192,36 +192,36 @@
 ifeq ->
 iconst_1
-istore 7
+istore 6
 iconst_1
-istore 6
-iinc 10, 1
+istore 5
+iinc 9, 1
 goto ->
 aload_0
 getfield # // Field activeEffects:Lutil/ArrayList;
 invokevirtual # // Method util/ArrayList.iterator:()Lutil/Iterator;
-astore 10
-aload 10
+astore 9
+aload 9
 invokeinterface #, 1 // InterfaceMethod util/Iterator.hasNext:()Z
 ifeq ->
-aload 10
+aload 9
 invokeinterface #, 1 // InterfaceMethod util/Iterator.next:()LObject;
 checkcast # // class gameFramework/ui/MinimapEffect
-astore 11
-aload 11
+astore 10
+aload 10
 getfield # // Field gameFramework/ui/MinimapEffect.type:LgameFramework/ui/MinimapEffectType;
 getstatic # // Field gameFramework/ui/MinimapEffectType.unit:LgameFramework/ui/MinimapEffectType;
 if_acmpeq ->
 iconst_1
-istore 5
-aload 11
+istore 4
+aload 10
 getfield # // Field gameFramework/ui/MinimapEffect.type:LgameFramework/ui/MinimapEffectType;
 getstatic # // Field gameFramework/ui/MinimapEffectType.message:LgameFramework/ui/MinimapEffectType;
 if_acmpeq ->
 iconst_1
-istore 6
-goto ->
-iload 5
-ifne ->
-iload 7
+istore 5
+goto ->
+iload 4
+ifne ->
+iload 6
 ifne ->
 aload_0
@@ -272,6 +272,6 @@
 getfield # // Field borderPulsePhase:F
 invokestatic # // Method gameFramework/Utility.fastSin:(F)F
-fstore 10
-iload 7
+fstore 9
+iload 6
 ifeq ->
 aload_0
@@ -280,5 +280,5 @@
 iconst_0
 fconst_0
-fload 10
+fload 9
 ldc_w # // float 230.0f
 fmul
@@ -288,5 +288,5 @@
 invokevirtual # // Method render/canvas/Paint.a:(IIII)V
 goto ->
-iload 6
+iload 5
 ifne ->
 aload_0
@@ -295,5 +295,5 @@
 bipush 12
 fconst_0
-fload 10
+fload 9
 ldc_w # // float 220.0f
 fmul
@@ -301,5 +301,5 @@
 f2i
 fconst_0
-fload 10
+fload 9
 ldc_w # // float 220.0f
 fmul
@@ -312,5 +312,5 @@
 sipush 255
 fconst_0
-fload 10
+fload 9
 ldc_w # // float 230.0f
 fmul
@@ -324,5 +324,5 @@
 fconst_2
 invokevirtual # // Method render/canvas/Paint.a:(F)V
-aload 4
+aload_3
 aload_0
 getfield # // Field minimapBoundsRect:Lgeometry/Rect;
@@ -333,31 +333,31 @@
 getfield # // Field strategicPoints:Lutil/ArrayList;
 invokevirtual # // Method util/ArrayList.iterator:()Lutil/Iterator;
-astore 10
-aload 10
+astore 9
+aload 9
 invokeinterface #, 1 // InterfaceMethod util/Iterator.hasNext:()Z
 ifeq ->
-aload 10
+aload 9
 invokeinterface #, 1 // InterfaceMethod util/Iterator.next:()LObject;
 checkcast # // class gameFramework/ui/StrategicPoint
-astore 11
-aload 11
+astore 10
+aload 10
 getfield # // Field gameFramework/ui/StrategicPoint.isVisible:Z
 ifeq ->
 aload_0
 getfield # // Field tempDrawRect:Lgeometry/Rect;
-aload 11
+aload 10
 getfield # // Field gameFramework/ui/StrategicPoint.screenX:I
-aload 11
+aload 10
 getfield # // Field gameFramework/ui/StrategicPoint.screenY:I
-aload 11
+aload 10
 getfield # // Field gameFramework/ui/StrategicPoint.screenX:I
 iconst_2
 iadd
-aload 11
+aload 10
 getfield # // Field gameFramework/ui/StrategicPoint.screenY:I
 iconst_2
 iadd
 invokevirtual # // Method geometry/Rect.a:(IIII)V
-aload 4
+aload_3
 aload_0
 getfield # // Field tempDrawRect:Lgeometry/Rect;
@@ -367,5 +367,5 @@
 goto ->
 aload_0
-aload 4
+aload_3
 iconst_0
 iconst_0
@@ -380,45 +380,45 @@
 getfield # // Field trackedUnits:Lutil/ArrayList;
 invokevirtual # // Method util/ArrayList.iterator:()Lutil/Iterator;
-astore 10
-aload 10
+astore 9
+aload 9
 invokeinterface #, 1 // InterfaceMethod util/Iterator.hasNext:()Z
 ifeq ->
-aload 10
+aload 9
 invokeinterface #, 1 // InterfaceMethod util/Iterator.next:()LObject;
 checkcast # // class gameFramework/ui/MinimapTrackedUnit
-astore 11
-aload 11
+astore 10
+aload 10
 getfield # // Field gameFramework/ui/MinimapTrackedUnit.unit:Lgame/units/BaseUnit;
 getfield # // Field game/units/BaseUnit.isDead:Z
 ifeq ->
-aload 10
+aload 9
 invokeinterface #, 1 // InterfaceMethod util/Iterator.remove:()V
 goto ->
-aload 11
+aload 10
 getfield # // Field gameFramework/ui/MinimapTrackedUnit.unit:Lgame/units/BaseUnit;
-astore 12
-aload_0
-aload 12
+astore 11
+aload_0
+aload 11
 getfield # // Field game/units/BaseUnit.posX:F
-aload 12
+aload 11
 getfield # // Field game/units/BaseUnit.posY:F
 invokevirtual # // Method worldToScreen:(FF)Lgeometry/Point;
-astore 13
+astore 12
+aload 11
 aload 12
-aload 13
-getfield # // Field geometry/Point.worldX:I
-aload 13
+getfield # // Field geometry/Point.worldX:I
+aload 12
 getfield # // Field geometry/Point.worldY:I
 invokevirtual # // Method game/units/BaseUnit.a:(II)Z
 ifne ->
-aload 4
-aload 13
-getfield # // Field geometry/Point.worldX:I
-i2f
-aload 13
+aload_3
+aload 12
+getfield # // Field geometry/Point.worldX:I
+i2f
+aload 12
 getfield # // Field geometry/Point.worldY:I
 i2f
 ldc_w # // float 4.0f
-aload 12
+aload 11
 getfield # // Field game/units/BaseUnit.team:Lgame/PlayerTeam;
 getfield # // Field game/PlayerTeam.teamColorPaint:Lrender/canvas/Paint;
@@ -427,63 +427,86 @@
 getstatic # // Field game/Projectile.a:LgameFramework/utility/FastArrayList;
 getfield # // Field gameFramework/utility/FastArrayList.size:I
+istore 9
+iconst_0
 istore 10
-iconst_0
-istore 11
-iload 11
 iload 10
+iload 9
 if_icmpge ->
-aload 8
-iload 11
+aload 7
+iload 10
 aaload
 checkcast # // class game/Projectile
-astore 12
-aload 12
+astore 11
+aload 11
 getfield # // Field game/Projectile.isNuke:Z
 ifne ->
-aload 12
+aload 11
 getfield # // Field game/Projectile.parentProjectile:Lgame/Projectile;
 ifnull ->
-aload 12
+aload 11
 getfield # // Field game/Projectile.parentProjectile:Lgame/Projectile;
 getfield # // Field game/Projectile.isNuke:Z
 ifeq ->
-aload 12
+aload 11
 getfield # // Field game/Projectile.sourceUnit:Lgame/units/BaseUnit;
 ifnull ->
 aload_0
-aload 12
+aload 11
 getfield # // Field game/Projectile.posX:F
-aload 12
+aload 11
 getfield # // Field game/Projectile.posY:F
 invokevirtual # // Method worldToScreen:(FF)Lgeometry/Point;
-astore 13
+astore 12
 fconst_2
-fstore 14
+fstore 13
+aload 11
+getfield # // Field game/Projectile.isNuke:Z
+ifeq ->
+ldc_w # // float 4.0f
+fstore 13
+aload_3
 aload 12
-getfield # // Field game/Projectile.isNuke:Z
-ifeq ->
-ldc_w # // float 4.0f
-fstore 14
-aload 4
-aload 13
-getfield # // Field geometry/Point.worldX:I
-i2f
-aload 13
-getfield # // Field geometry/Point.worldY:I
-i2f
-fload 14
+getfield # // Field geometry/Point.worldX:I
+i2f
 aload 12
+getfield # // Field geometry/Point.worldY:I
+i2f
+fload 13
+aload 11
 getfield # // Field game/Projectile.sourceUnit:Lgame/units/BaseUnit;
 getfield # // Field game/units/BaseUnit.team:Lgame/PlayerTeam;
 getfield # // Field game/PlayerTeam.teamColorPaint:Lrender/canvas/Paint;
 invokeinterface #, 5 // InterfaceMethod gameFramework/graphics/GraphicsEngine.a:(FFFLrender/canvas/Paint;)V
-iinc 11, 1
-goto ->
-aload_0
-aload_3
+iinc 10, 1
+goto ->
+aload_0
+aload_2
 getfield # // Field gameFramework/GameEngine.viewpointXSnapped:F
-aload_3
+aload_2
 getfield # // Field gameFramework/GameEngine.viewpointYSnapped:F
 invokevirtual # // Method worldToScreen:(FF)Lgeometry/Point;
+astore 10
+aload_0
+getfield # // Field cameraViewportRect:Lgeometry/Rect;
+aload 10
+getfield # // Field geometry/Point.worldX:I
+putfield # // Field geometry/Rect.a:I
+aload_0
+getfield # // Field cameraViewportRect:Lgeometry/Rect;
+aload 10
+getfield # // Field geometry/Point.worldY:I
+putfield # // Field geometry/Rect.b:I
+aload_0
+aload_2
+getfield # // Field gameFramework/GameEngine.viewpointXSnapped:F
+aload_2
+getfield # // Field gameFramework/GameEngine.visibleWorldWidth:F
+fadd
+aload_2
+getfield # // Field gameFramework/GameEngine.viewpointYSnapped:F
+aload_2
+getfield # // Field gameFramework/GameEngine.visibleWorldHeight:F
+fadd
+invokevirtual # // Method worldToScreen:(FF)Lgeometry/Point;
 astore 11
 aload_0
@@ -491,31 +514,8 @@
 aload 11
 getfield # // Field geometry/Point.worldX:I
-putfield # // Field geometry/Rect.a:I
-aload_0
-getfield # // Field cameraViewportRect:Lgeometry/Rect;
-aload 11
-getfield # // Field geometry/Point.worldY:I
-putfield # // Field geometry/Rect.b:I
-aload_0
-aload_3
-getfield # // Field gameFramework/GameEngine.viewpointXSnapped:F
-aload_3
-getfield # // Field gameFramework/GameEngine.visibleWorldWidth:F
-fadd
-aload_3
-getfield # // Field gameFramework/GameEngine.viewpointYSnapped:F
-aload_3
-getfield # // Field gameFramework/GameEngine.visibleWorldHeight:F
-fadd
-invokevirtual # // Method worldToScreen:(FF)Lgeometry/Point;
-astore 12
-aload_0
-getfield # // Field cameraViewportRect:Lgeometry/Rect;
-aload 12
-getfield # // Field geometry/Point.worldX:I
 putfield # // Field geometry/Rect.c:I
 aload_0
 getfield # // Field cameraViewportRect:Lgeometry/Rect;
-aload 12
+aload 11
 getfield # // Field geometry/Point.worldY:I
 putfield # // Field geometry/Rect.d:I
@@ -572,5 +572,5 @@
 getfield # // Field geometry/Rect.d:I
 putfield # // Field geometry/Rect.d:I
-aload 4
+aload_3
 aload_0
 getfield # // Field cameraViewportRect:Lgeometry/Rect;
@@ -600,27 +600,27 @@
 getfield # // Field activeEffects:Lutil/ArrayList;
 invokevirtual # // Method util/ArrayList.iterator:()Lutil/Iterator;
-astore 13
-aload 13
+astore 12
+aload 12
 invokeinterface #, 1 // InterfaceMethod util/Iterator.hasNext:()Z
 ifeq ->
-aload 13
+aload 12
 invokeinterface #, 1 // InterfaceMethod util/Iterator.next:()LObject;
 checkcast # // class gameFramework/ui/MinimapEffect
+astore 13
+aload_0
+aload 13
+getfield # // Field gameFramework/ui/MinimapEffect.x:I
+i2f
+aload 13
+getfield # // Field gameFramework/ui/MinimapEffect.y:I
+i2f
+invokevirtual # // Method worldToScreen:(FF)Lgeometry/Point;
 astore 14
-aload_0
-aload 14
-getfield # // Field gameFramework/ui/MinimapEffect.x:I
-i2f
-aload 14
-getfield # // Field gameFramework/ui/MinimapEffect.y:I
-i2f
-invokevirtual # // Method worldToScreen:(FF)Lgeometry/Point;
-astore 15
-aload 14
+aload 13
 getfield # // Field gameFramework/ui/MinimapEffect.intensity:F
+fstore 15
+ldc_w # // float 0.05f
 fstore 16
-ldc_w # // float 0.05f
-fstore 17
-aload 14
+aload 13
 getfield # // Field gameFramework/ui/MinimapEffect.type:LgameFramework/ui/MinimapEffectType;
 getstatic # // Field gameFramework/ui/MinimapEffectType.unit:LgameFramework/ui/MinimapEffectType;
@@ -628,12 +628,12 @@
 aload_0
 getfield # // Field unitEffectPaint:Lrender/canvas/Paint;
-astore_2
+astore 17
 ldc_w # // float 0.03f
-fstore 17
+fstore 16
 aload_0
 getfield # // Field effectPulsePhase:F
 invokestatic # // Method gameFramework/Utility.fastSin:(F)F
 fstore 18
-aload_2
+aload 17
 ldc_w # // float 50.0f
 fload 18
@@ -652,5 +652,5 @@
 invokevirtual # // Method render/canvas/Paint.a:(IIII)V
 goto ->
-aload 14
+aload 13
 getfield # // Field gameFramework/ui/MinimapEffect.type:LgameFramework/ui/MinimapEffectType;
 getstatic # // Field gameFramework/ui/MinimapEffectType.message:LgameFramework/ui/MinimapEffectType;
@@ -658,14 +658,14 @@
 aload_0
 getfield # // Field messageEffectPaint:Lrender/canvas/Paint;
-astore_2
+astore 17
 goto ->
 aload_0
 getfield # // Field alertEffectPaint:Lrender/canvas/Paint;
-astore_2
+astore 17
 aload_0
 getfield # // Field effectPulsePhase:F
 invokestatic # // Method gameFramework/Utility.fastSin:(F)F
 fstore 18
-aload_2
+aload 17
 ldc_w # // float 50.0f
 fload 18
@@ -683,10 +683,10 @@
 iconst_0
 invokevirtual # // Method render/canvas/Paint.a:(IIII)V
+fload 15
 fload 16
-fload 17
 fconst_1
 invokestatic # // Method gameFramework/Utility.clampTo255:(FFF)F
 fstore 18
-aload 14
+aload 13
 getfield # // Field gameFramework/ui/MinimapEffect.type:LgameFramework/ui/MinimapEffectType;
 getstatic # // Field gameFramework/ui/MinimapEffectType.unit:LgameFramework/ui/MinimapEffectType;
@@ -702,7 +702,7 @@
 fmul
 fstore 20
-aload 4
-aload_0
-aload 15
+aload_3
+aload_0
+aload 14
 getfield # // Field geometry/Point.worldX:I
 i2f
@@ -711,5 +711,5 @@
 invokevirtual # // Method clampX:(F)F
 aload_0
-aload 15
+aload 14
 getfield # // Field geometry/Point.worldY:I
 i2f
@@ -718,5 +718,5 @@
 invokevirtual # // Method clampY:(F)F
 aload_0
-aload 15
+aload 14
 getfield # // Field geometry/Point.worldX:I
 i2f
@@ -725,5 +725,5 @@
 invokevirtual # // Method clampX:(F)F
 aload_0
-aload 15
+aload 14
 getfield # // Field geometry/Point.worldY:I
 i2f
@@ -731,9 +731,9 @@
 fadd
 invokevirtual # // Method clampY:(F)F
-aload_2
+aload 17
 invokeinterface #, 6 // InterfaceMethod gameFramework/graphics/GraphicsEngine.a:(FFFFLrender/canvas/Paint;)V
-aload 4
-aload_0
-aload 15
+aload_3
+aload_0
+aload 14
 getfield # // Field geometry/Point.worldX:I
 i2f
@@ -742,5 +742,5 @@
 invokevirtual # // Method clampX:(F)F
 aload_0
-aload 15
+aload 14
 getfield # // Field geometry/Point.worldY:I
 i2f
@@ -749,5 +749,5 @@
 invokevirtual # // Method clampY:(F)F
 aload_0
-aload 15
+aload 14
 getfield # // Field geometry/Point.worldX:I
 i2f
@@ -756,5 +756,5 @@
 invokevirtual # // Method clampX:(F)F
 aload_0
-aload 15
+aload 14
 getfield # // Field geometry/Point.worldY:I
 i2f
@@ -762,10 +762,10 @@
 fadd
 invokevirtual # // Method clampY:(F)F
-aload_2
+aload 17
 invokeinterface #, 6 // InterfaceMethod gameFramework/graphics/GraphicsEngine.a:(FFFFLrender/canvas/Paint;)V
 goto ->
-aload 4
-aload_0
-aload 15
+aload_3
+aload_0
+aload 14
 getfield # // Field geometry/Point.worldX:I
 i2f
@@ -777,10 +777,10 @@
 invokevirtual # // Method clampX:(F)F
 aload_0
-aload 15
+aload 14
 getfield # // Field geometry/Point.worldY:I
 i2f
 invokevirtual # // Method clampY:(F)F
 aload_0
-aload 15
+aload 14
 getfield # // Field geometry/Point.worldX:I
 i2f
@@ -792,18 +792,18 @@
 invokevirtual # // Method clampX:(F)F
 aload_0
-aload 15
+aload 14
 getfield # // Field geometry/Point.worldY:I
 i2f
 invokevirtual # // Method clampY:(F)F
-aload_2
+aload 17
 invokeinterface #, 6 // InterfaceMethod gameFramework/graphics/GraphicsEngine.a:(FFFFLrender/canvas/Paint;)V
-aload 4
-aload_0
-aload 15
+aload_3
+aload_0
+aload 14
 getfield # // Field geometry/Point.worldX:I
 i2f
 invokevirtual # // Method clampX:(F)F
 aload_0
-aload 15
+aload 14
 getfield # // Field geometry/Point.worldY:I
 i2f
@@ -815,10 +815,10 @@
 invokevirtual # // Method clampY:(F)F
 aload_0
-aload 15
+aload 14
 getfield # // Field geometry/Point.worldX:I
 i2f
 invokevirtual # // Method clampX:(F)F
 aload_0
-aload 15
+aload 14
 getfield # // Field geometry/Point.worldY:I
 i2f
@@ -829,8 +829,8 @@
 fadd
 invokevirtual # // Method clampY:(F)F
-aload_2
+aload 17
 invokeinterface #, 6 // InterfaceMethod gameFramework/graphics/GraphicsEngine.a:(FFFFLrender/canvas/Paint;)V
-aload 14
-aload 14
+aload 13
+aload 13
 getfield # // Field gameFramework/ui/MinimapEffect.intensity:F
 ldc_w # // float 0.04f
@@ -839,11 +839,11 @@
 invokestatic # // Method gameFramework/Utility.moveTowardsZero:(FF)F
 putfield # // Field gameFramework/ui/MinimapEffect.intensity:F
-aload 14
+aload 13
 getfield # // Field gameFramework/ui/MinimapEffect.intensity:F
 fconst_0
 fcmpl
 ifne ->
-aload 14
-aload 14
+aload 13
+aload 13
 getfield # // Field gameFramework/ui/MinimapEffect.duration:F
 ldc_w # // float 0.005f
@@ -852,10 +852,10 @@
 invokestatic # // Method gameFramework/Utility.moveTowardsZero:(FF)F
 putfield # // Field gameFramework/ui/MinimapEffect.duration:F
-aload 14
+aload 13
 getfield # // Field gameFramework/ui/MinimapEffect.duration:F
 fconst_0
 fcmpl
 ifne ->
-aload 13
+aload 12
 invokeinterface #, 1 // InterfaceMethod util/Iterator.remove:()V
 goto ->
```

## 76. `com.corrodinggames.rts.gameFramework.utility.FastArrayList` — `public T get(int);`

ratio=0.929

```diff
--- original
+++ rewrite
@@ -6,6 +6,6 @@
 aload_0
 getfield # // Field size:I
-invokestatic # // Method a:(II)LIndexOutOfBoundsException;
-pop
+invokestatic # // Method indexOutOfBounds:(II)LIndexOutOfBoundsException;
+athrow
 aload_0
 getfield # // Field elements:[LObject;
```

## 77. `com.corrodinggames.rts.gameFramework.utility.FastArrayList` — `public java.lang.Object clone();`

ratio=0.971

```diff
--- original
+++ rewrite
@@ -14,4 +14,5 @@
 new # // class AssertionError
 dup
-invokespecial # // Method AssertionError."<init>":()V
+aload_1
+invokespecial # // Method AssertionError."<init>":(LObject;)V
 athrow
```

## 78. `com.corrodinggames.rts.gameFramework.utility.FastArrayListIterator` — `public void remove();`

ratio=0.901

```diff
--- original
+++ rewrite
@@ -8,5 +8,5 @@
 aload_0
 getfield # // Field list:LgameFramework/utility/FastArrayList;
-invokestatic # // Method gameFramework/utility/FastArrayList.e:(LgameFramework/utility/FastArrayList;)I
+invokestatic # // Method gameFramework/utility/FastArrayList.modCountOf:(LgameFramework/utility/FastArrayList;)I
 aload_0
 getfield # // Field expectedModCount:I
@@ -33,15 +33,14 @@
 aload_0
 getfield # // Field list:LgameFramework/utility/FastArrayList;
-astore_3
-aload_3
 getfield # // Field gameFramework/utility/FastArrayList.size:I
 iconst_1
 isub
-istore 4
-aload_3
-iload 4
+istore_3
+aload_0
+getfield # // Field list:LgameFramework/utility/FastArrayList;
+iload_3
 putfield # // Field gameFramework/utility/FastArrayList.size:I
 aload_1
-iload 4
+iload_3
 aconst_null
 aastore
@@ -52,5 +51,5 @@
 aload_0
 getfield # // Field list:LgameFramework/utility/FastArrayList;
-invokestatic # // Method gameFramework/utility/FastArrayList.d:(LgameFramework/utility/FastArrayList;)I
+invokestatic # // Method gameFramework/utility/FastArrayList.incrementModCount:(LgameFramework/utility/FastArrayList;)I
 putfield # // Field expectedModCount:I
 return
```

## 79. `com.corrodinggames.rts.gameFramework.utility.GameViewUtils` — `public static final boolean a(int, int);`

ratio=0.941

```diff
--- original
+++ rewrite
@@ -13,5 +13,5 @@
 if_icmpge ->
 iconst_1
-ireturn
+goto ->
 iconst_0
 ireturn
```

## 80. `com.corrodinggames.rts.gameFramework.utility.GameViewUtils` — `public static boolean a(float, float, float, float, com.corrodinggames.rts.game.units.UnitMovementType);`

ratio=0.925

```diff
--- original
+++ rewrite
@@ -23,8 +23,8 @@
 bipush -3
 if_icmpne ->
+aload 4
+ifnonnull ->
 ldc_w # // String null
-astore 7
-aload 4
-ifnull ->
+goto ->
 aload 4
 invokevirtual # // Method game/units/UnitMovementType.name:()LString;
@@ -49,5 +49,5 @@
 if_icmpne ->
 iconst_1
-ireturn
+goto ->
 iconst_0
 ireturn
```

## 81. `com.corrodinggames.rts.gameFramework.utility.GameViewUtils` — `public static final boolean b(int, int);`

ratio=0.941

```diff
--- original
+++ rewrite
@@ -13,5 +13,5 @@
 if_icmpgt ->
 iconst_1
-ireturn
+goto ->
 iconst_0
 ireturn
```

## 82. `com.corrodinggames.rts.gameFramework.utility.GameViewUtils` — `public static void b(float);`

ratio=0.944

```diff
--- original
+++ rewrite
@@ -1,5 +1,5 @@
 getstatic # // Field c:Lutil/ArrayList;
-invokevirtual # // Method util/ArrayList.size:()I
-ifne ->
+invokevirtual # // Method util/ArrayList.isEmpty:()Z
+ifeq ->
 return
 invokestatic # // Method gameFramework/GameEngine.getInstance:()LgameFramework/GameEngine;
@@ -35,20 +35,20 @@
 ifeq ->
 fload 4
-invokestatic # // Method gameFramework/GameEngine.getInstance:()LgameFramework/GameEngine;
+aload_1
 getfield # // Field gameFramework/GameEngine.viewpointXSnapped:F
 fsub
 fstore 4
 fload 5
-invokestatic # // Method gameFramework/GameEngine.getInstance:()LgameFramework/GameEngine;
+aload_1
 getfield # // Field gameFramework/GameEngine.viewpointYSnapped:F
 fsub
 fstore 5
 fload 6
-invokestatic # // Method gameFramework/GameEngine.getInstance:()LgameFramework/GameEngine;
+aload_1
 getfield # // Field gameFramework/GameEngine.viewpointXSnapped:F
 fsub
 fstore 6
 fload 7
-invokestatic # // Method gameFramework/GameEngine.getInstance:()LgameFramework/GameEngine;
+aload_1
 getfield # // Field gameFramework/GameEngine.viewpointYSnapped:F
 fsub
@@ -67,7 +67,4 @@
 invokeinterface #, 6 // InterfaceMethod gameFramework/graphics/GraphicsEngine.a:(FFFFLrender/canvas/Paint;)V
 goto ->
-aload_3
-getfield # // Field gameFramework/utility/DebugDrawItem.d:Z
-ifeq ->
 aload_1
 getfield # // Field gameFramework/GameEngine.renderGraphicsEngine:LgameFramework/graphics/GraphicsEngine;
```

## 83. `com.corrodinggames.rts.gameFramework.utility.GameViewUtils` — `public static short b(float, float, com.corrodinggames.rts.game.units.UnitMovementType);`

ratio=0.952

```diff
--- original
+++ rewrite
@@ -1,9 +1,9 @@
 invokestatic # // Method gameFramework/GameEngine.getInstance:()LgameFramework/GameEngine;
-getfield # // Field gameFramework/GameEngine.pathfindingEngine:LgameFramework/path/PathEngine;
 astore_3
-invokestatic # // Method gameFramework/GameEngine.getInstance:()LgameFramework/GameEngine;
+aload_3
 getfield # // Field gameFramework/GameEngine.tileMap:Lgame/map/TileMap;
 astore 4
 aload_3
+getfield # // Field gameFramework/GameEngine.pathfindingEngine:LgameFramework/path/PathEngine;
 aload_2
 invokevirtual # // Method gameFramework/path/PathEngine.a:(Lgame/units/UnitMovementType;)LgameFramework/pathfinding/PathCostMap;
```

## 84. `com.corrodinggames.rts.gameFramework.utility.GameViewUtils` — `public static void a(float);`

ratio=0.976

```diff
--- original
+++ rewrite
@@ -1,5 +1,5 @@
 getstatic # // Field c:Lutil/ArrayList;
-invokevirtual # // Method util/ArrayList.size:()I
-ifne ->
+invokevirtual # // Method util/ArrayList.isEmpty:()Z
+ifeq ->
 return
 getstatic # // Field c:Lutil/ArrayList;
```

## 85. `com.corrodinggames.rts.gameFramework.utility.GameViewUtils` — `public static boolean d(float, float);`

ratio=0.907

```diff
--- original
+++ rewrite
@@ -24,7 +24,5 @@
 aload 4
 getfield # // Field game/map/MapTile.isLava:Z
-ifeq ->
-iconst_1
-ireturn
+ifne ->
 aload_2
 getfield # // Field gameFramework/GameEngine.pathfindingEngine:LgameFramework/path/PathEngine;
@@ -40,3 +38,7 @@
 f2i
 invokevirtual # // Method gameFramework/path/PathEngine.a:(II)Z
+ifeq ->
+iconst_1
+goto ->
+iconst_0
 ireturn
```

## 86. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public java.lang.String getValueFromTwoKeys(java.lang.String, java.lang.String, java.lang.String, java.lang.String);`

ratio=0.971

```diff
--- original
+++ rewrite
@@ -3,5 +3,4 @@
 aload_2
 aconst_null
-checkcast # // class String
 invokevirtual # // Method getString:(LString;LString;LString;)LString;
 astore 5
@@ -10,5 +9,4 @@
 aload_3
 aconst_null
-checkcast # // class String
 invokevirtual # // Method getString:(LString;LString;LString;)LString;
 astore 6
```

## 87. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public com.corrodinggames.rts.gameFramework.utility.FastArrayList<java.lang.String> getSectionsWithKey(java.lang.String);`

ratio=0.968

```diff
--- original
+++ rewrite
@@ -19,7 +19,7 @@
 aload 4
 invokevirtual # // Method util/LinkedHashMap.get:(LObject;)LObject;
-checkcast # // class util/Map
+checkcast # // class util/LinkedHashMap
 aload_1
-invokeinterface #, 2 // InterfaceMethod util/Map.get:(LObject;)LObject;
+invokevirtual # // Method util/LinkedHashMap.get:(LObject;)LObject;
 ifnull ->
 aload_2
```

## 88. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public io.github.rwx.geometry.Rect getRect(java.lang.String, java.lang.String, io.github.rwx.geometry.Rect);`

ratio=0.992

```diff
--- original
+++ rewrite
@@ -3,5 +3,4 @@
 aload_2
 aconst_null
-checkcast # // class String
 invokevirtual # // Method getString:(LString;LString;LString;)LString;
 astore 4
```

## 89. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public com.corrodinggames.rts.game.units.custom.CustomUnitActionHandler getCustomUnitAction(com.corrodinggames.rts.game.units.custom.CustomUnitConfig, java.lang.String, java.lang.String, com.corrodinggames.rts.game.units.custom.CustomUnitActionHandler);`

ratio=0.970

```diff
--- original
+++ rewrite
@@ -3,5 +3,4 @@
 aload_3
 aconst_null
-checkcast # // class String
 invokevirtual # // Method getString:(LString;LString;LString;)LString;
 astore 5
```

## 90. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public java.lang.String getStringRawStrict(java.lang.String, java.lang.String);`

ratio=0.966

```diff
--- original
+++ rewrite
@@ -3,5 +3,4 @@
 aload_2
 aconst_null
-checkcast # // class String
 invokevirtual # // Method getStringRaw:(LString;LString;LString;)LString;
 astore_3
```

## 91. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public java.lang.Enum getEnum(java.lang.String, java.lang.String, java.lang.Enum, java.lang.Class);`

ratio=0.995

```diff
--- original
+++ rewrite
@@ -3,5 +3,4 @@
 aload_2
 aconst_null
-checkcast # // class String
 invokevirtual # // Method getString:(LString;LString;LString;)LString;
 aload_3
```

## 92. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public java.lang.Float getFloatStrict(java.lang.String, java.lang.String);`

ratio=0.971

```diff
--- original
+++ rewrite
@@ -3,5 +3,4 @@
 aload_2
 aconst_null
-checkcast # // class Float
 invokevirtual # // Method getTime:(LString;LString;LFloat;)LFloat;
 astore_3
```

## 93. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public java.lang.Float getTimeAsFrames(java.lang.String, java.lang.String, java.lang.Float);`

ratio=0.971

```diff
--- original
+++ rewrite
@@ -3,5 +3,4 @@
 aload_2
 aconst_null
-checkcast # // class Float
 iconst_0
 invokevirtual # // Method getFloatOrTime:(LString;LString;LFloat;Z)LFloat;
```

## 94. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean getLogicBooleanWithReturnType(com.corrodinggames.rts.game.units.custom.CustomUnitConfig, java.lang.String, java.lang.String, com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean, com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean$ReturnType);`

ratio=0.960

```diff
--- original
+++ rewrite
@@ -3,5 +3,4 @@
 aload_3
 aconst_null
-checkcast # // class String
 invokevirtual # // Method getString:(LString;LString;LString;)LString;
 aload_1
```

## 95. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public boolean hasKey(java.lang.String, java.lang.String);`

ratio=0.900

```diff
--- original
+++ rewrite
@@ -6,5 +6,5 @@
 ifnull ->
 iconst_1
-ireturn
+goto ->
 iconst_0
 ireturn
```

## 96. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public void merge(com.corrodinggames.rts.gameFramework.utility.IniFile);`

ratio=0.955

```diff
--- original
+++ rewrite
@@ -28,9 +28,9 @@
 aload_3
 ldc_w # // String @copyFrom_skipThisSection
-iconst_0
-invokestatic # // Method Boolean.valueOf:(Z)LBoolean;
+getstatic # // Field Boolean.FALSE:LBoolean;
 invokevirtual # // Method getBoolean:(LString;LString;LBoolean;)LBoolean;
 invokevirtual # // Method Boolean.booleanValue:()Z
-ifne ->
+ifeq ->
+goto ->
 aload_0
 getfield # // Field sections:Lutil/LinkedHashMap;
@@ -71,4 +71,5 @@
 aload 7
 invokevirtual # // Method util/LinkedHashMap.get:(LObject;)LObject;
+checkcast # // class String
 invokevirtual # // Method util/LinkedHashMap.put:(LObject;LObject;)LObject;
 pop
```

## 97. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public com.corrodinggames.rts.game.units.custom.AnimationSet getAnimationSet(com.corrodinggames.rts.game.units.custom.CustomUnitConfig, java.lang.String, java.lang.String, com.corrodinggames.rts.game.units.custom.AnimationSet);`

ratio=0.941

```diff
--- original
+++ rewrite
@@ -3,5 +3,4 @@
 aload_3
 aconst_null
-checkcast # // class String
 invokevirtual # // Method getString:(LString;LString;LString;)LString;
 aload 4
```

## 98. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean getLogicBoolean(com.corrodinggames.rts.game.units.custom.CustomUnitConfig, java.lang.String, java.lang.String, com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean);`

ratio=0.976

```diff
--- original
+++ rewrite
@@ -4,5 +4,4 @@
 aload_3
 aconst_null
-checkcast # // class String
 invokevirtual # // Method getString:(LString;LString;LString;)LString;
 aload 4
```

## 99. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public java.lang.String getValueStrict(java.lang.String, java.lang.String);`

ratio=0.966

```diff
--- original
+++ rewrite
@@ -3,5 +3,4 @@
 aload_2
 aconst_null
-checkcast # // class String
 invokevirtual # // Method getString:(LString;LString;LString;)LString;
 astore_3
```

## 100. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public boolean getBooleanStrict(java.lang.String, java.lang.String);`

ratio=0.968

```diff
--- original
+++ rewrite
@@ -3,5 +3,4 @@
 aload_2
 aconst_null
-checkcast # // class Boolean
 invokevirtual # // Method getBoolean:(LString;LString;LBoolean;)LBoolean;
 astore_3
```

## 101. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public boolean hasKeyStartingWith(java.lang.String, java.lang.String);`

ratio=0.909

```diff
--- original
+++ rewrite
@@ -16,4 +16,6 @@
 aload 4
 invokeinterface #, 1 // InterfaceMethod util/Iterator.next:()LObject;
+astore 5
+aload 5
 checkcast # // class String
 aload_2
@@ -22,6 +24,5 @@
 iconst_1
 ireturn
+goto ->
 iconst_0
 ireturn
-iconst_0
-ireturn
```

## 102. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public void checkForUnusedKeys();`

ratio=0.908

```diff
--- original
+++ rewrite
@@ -24,5 +24,6 @@
 ldc # // String template_
 invokevirtual # // Method String.startsWith:(LString;)Z
-ifne ->
+ifeq ->
+goto ->
 iconst_0
 istore_3
@@ -55,5 +56,6 @@
 ldc # // String @global
 invokevirtual # // Method String.startsWith:(LString;)Z
-ifne ->
+ifeq ->
+goto ->
 aload_0
 getfield # // Field usedKeys:Lutil/LinkedHashSet;
@@ -62,16 +64,17 @@
 invokedynamic #, 0 // InvokeDynamic #:makeConcatWithConstants:(LString;LString;)LString;
 invokevirtual # // Method util/LinkedHashSet.contains:(LObject;)Z
-ifne ->
+ifeq ->
+iconst_1
+istore_3
+goto ->
 ldc # // String IGNORE
 aload 5
 aload 7
 invokeinterface #, 2 // InterfaceMethod util/Map.get:(LObject;)LObject;
-checkcast # // class String
 invokevirtual # // Method String.equals:(LObject;)Z
 ifne ->
 aload 4
-ifnonnull ->
-aload 7
 ifnull ->
+goto ->
 aload 7
 invokevirtual # // Method String.trim:()LString;
@@ -92,9 +95,7 @@
 astore 4
 goto ->
-iconst_1
-istore_3
+aload 4
+ifnonnull ->
 goto ->
-aload 4
-ifnull ->
 iload_3
 ifne ->
@@ -117,4 +118,3 @@
 invokespecial # // Method RuntimeException."<init>":(LString;)V
 athrow
-goto ->
 return
```

## 103. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public java.lang.Integer getColorAsInt(java.lang.String, java.lang.String, java.lang.Integer);`

ratio=0.986

```diff
--- original
+++ rewrite
@@ -3,5 +3,4 @@
 aload_2
 aconst_null
-checkcast # // class String
 invokevirtual # // Method getString:(LString;LString;LString;)LString;
 astore 4
```

## 104. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public com.corrodinggames.rts.game.units.custom.condition.resources.Resource getAttachmentData(com.corrodinggames.rts.game.units.custom.CustomUnitConfig, java.lang.String, java.lang.String, com.corrodinggames.rts.game.units.custom.condition.resources.Resource, boolean);`

ratio=0.958

```diff
--- original
+++ rewrite
@@ -3,8 +3,7 @@
 aload_3
 aconst_null
-checkcast # // class String
 invokevirtual # // Method getString:(LString;LString;LString;)LString;
-astore 7
-aload 7
+astore 6
+aload 6
 ifnonnull ->
 aload 4
@@ -12,16 +11,16 @@
 iload 5
 ifeq ->
+aload 6
+invokestatic # // Method game/units/custom/condition/resources/Resource.a:(LString;)Lgame/units/custom/condition/resources/Resource;
+astore 7
 aload 7
-invokestatic # // Method game/units/custom/condition/resources/Resource.a:(LString;)Lgame/units/custom/condition/resources/Resource;
-dup
-astore 6
 ifnull ->
-aload 6
+aload 7
 areturn
 aload_1
+aload 6
+invokevirtual # // Method game/units/custom/CustomUnitConfig.findCustomResourceInList:(LString;)Lgame/units/custom/condition/resources/Resource;
+astore 7
 aload 7
-invokevirtual # // Method game/units/custom/CustomUnitConfig.findCustomResourceInList:(LString;)Lgame/units/custom/condition/resources/Resource;
-astore 8
-aload 8
 ifnonnull ->
 new # // class game/units/custom/logicBooleans/BooleanParseException
@@ -29,8 +28,8 @@
 aload_2
 aload_3
-aload 7
+aload 6
 invokedynamic #, 0 // InvokeDynamic #:makeConcatWithConstants:(LString;LString;LString;)LString;
 invokespecial # // Method game/units/custom/logicBooleans/BooleanParseException."<init>":(LString;)V
 athrow
-aload 8
+aload 7
 areturn
```

## 105. `com.corrodinggames.rts.gameFramework.utility.IniFile` — `public com.corrodinggames.rts.game.units.custom.LocaleString getLocaleString(java.lang.String, java.lang.String, java.lang.String, boolean);`

ratio=0.975

```diff
--- original
+++ rewrite
@@ -5,5 +5,4 @@
 aload_2
 aconst_null
-checkcast # // class String
 invokevirtual # // Method getStringRaw:(LString;LString;LString;)LString;
 astore 5
@@ -13,5 +12,4 @@
 aload_2
 aconst_null
-checkcast # // class String
 invokevirtual # // Method getString:(LString;LString;LString;)LString;
 astore 5
@@ -26,27 +24,27 @@
 aload 5
 invokestatic # // Method unescape:(LString;)LString;
-astore 7
+astore 6
 new # // class game/units/custom/LocaleString
 dup
 invokespecial # // Method game/units/custom/LocaleString."<init>":()V
-astore 8
-aload 7
+astore 7
+aload 6
 ifnull ->
-aload 7
+aload 6
 ldc_w # // String i:
 invokevirtual # // Method String.startsWith:(LString;)Z
 ifeq ->
-aload 8
 aload 7
+aload 6
 ldc_w # // String i:
 invokevirtual # // Method String.length:()I
 invokevirtual # // Method String.substring:(I)LString;
 putfield # // Field game/units/custom/LocaleString.text:LString;
-aload 8
-aload 8
+aload 7
+aload 7
 getfield # // Field game/units/custom/LocaleString.text:LString;
 invokevirtual # // Method String.trim:()LString;
 putfield # // Field game/units/custom/LocaleString.text:LString;
-aload 8
+aload 7
 getfield # // Field game/units/custom/LocaleString.text:LString;
 iconst_0
@@ -54,80 +52,77 @@
 invokestatic # // Method gameFramework/local/Locale.get:(LString;[LObject;)LString;
 pop
-aload 8
+aload 7
 areturn
 new # // class util/ArrayList
 dup
 invokespecial # // Method util/ArrayList."<init>":()V
-astore 9
+astore 8
 new # // class game/units/custom/LanguagePart
 dup
 invokespecial # // Method game/units/custom/LanguagePart."<init>":()V
-astore 10
-aload 10
+astore 9
+aload 9
 aconst_null
 putfield # // Field game/units/custom/LanguagePart.locale:LString;
-aload 10
-aload 7
+aload 9
+aload 6
 putfield # // Field game/units/custom/LanguagePart.text:LString;
+aload 8
 aload 9
-aload 10
 invokevirtual # // Method util/ArrayList.add:(LObject;)Z
 pop
 aload_2
 invokedynamic #, 0 // InvokeDynamic #:makeConcatWithConstants:(LString;)LString;
-astore 11
+astore 10
 aload_0
 aload_1
-aload 11
+aload 10
 invokevirtual # // Method getKeysStartingWith:(LString;LString;)LgameFramework/utility/FastArrayList;
 invokevirtual # // Method gameFramework/utility/FastArrayList.iterator:()Lutil/Iterator;
+astore 11
+aload 11
+invokeinterface #, 1 // InterfaceMethod util/Iterator.hasNext:()Z
+ifeq ->
+aload 11
+invokeinterface #, 1 // InterfaceMethod util/Iterator.next:()LObject;
+checkcast # // class String
 astore 12
 aload 12
-invokeinterface #, 1 // InterfaceMethod util/Iterator.hasNext:()Z
-ifeq ->
-aload 12
-invokeinterface #, 1 // InterfaceMethod util/Iterator.next:()LObject;
-checkcast # // class String
-astore 13
-aload 13
-aload 11
+aload 10
 invokevirtual # // Method String.length:()I
 invokevirtual # // Method String.substring:(I)LString;
 getstatic # // Field util/Locale.ROOT:Lutil/Locale;
 invokevirtual # // Method String.toLowerCase:(Lutil/Locale;)LString;
-astore 14
+astore 13
 iload 4
 ifeq ->
 aload_0
 aload_1
-aload 13
+aload 12
 invokevirtual # // Method getStringRawStrict:(LString;LString;)LString;
-astore 6
 goto ->
 aload_0
 aload_1
-aload 13
+aload 12
 invokevirtual # // Method getValueStrict:(LString;LString;)LString;
-astore 6
-aload 6
-invokestatic # // Method unescape:(LString;)LString;
-astore 15
+astore 14
 new # // class game/units/custom/LanguagePart
 dup
 invokespecial # // Method game/units/custom/LanguagePart."<init>":()V
-astore 16
-aload 16
+astore 15
+aload 15
+aload 13
+putfield # // Field game/units/custom/LanguagePart.locale:LString;
+aload 15
 aload 14
-putfield # // Field game/units/custom/LanguagePart.locale:LString;
-aload 16
+invokestatic # // Method unescape:(LString;)LString;
+putfield # // Field game/units/custom/LanguagePart.text:LString;
+aload 8
 aload 15
-putfield # // Field game/units/custom/LanguagePart.text:LString;
-aload 9
-aload 16
 invokevirtual # // Method util/ArrayList.add:(LObject;)Z
 pop
 goto ->
+aload 7
 aload 8
-aload 9
 iconst_0
 anewarray # // class game/units/custom/LanguagePart
@@ -135,7 +130,7 @@
 checkcast # // class "[Lgame/units/custom/LanguagePart;"
 putfield # // Field game/units/custom/LocaleString.localizedItems:[Lgame/units/custom/LanguagePart;
-aload 8
+aload 7
 invokevirtual # // Method game/units/custom/LocaleString.resolveText:()LString;
 pop
-aload 8
+aload 7
 areturn
```

## 106. `com.corrodinggames.rts.gameFramework.utility.StringUtils` — `public static java.lang.String[] a(java.lang.String, char);`

ratio=0.990

```diff
--- original
+++ rewrite
@@ -68,6 +68,4 @@
 iload 5
 ifne ->
-iload 4
-ifne ->
 aload_2
 aload 6
```

## 107. `com.corrodinggames.rts.gameFramework.utility.StringUtils` — `public static java.util.ArrayList<java.lang.String> a(java.lang.String, java.lang.String, boolean);`

ratio=0.991

```diff
--- original
+++ rewrite
@@ -71,20 +71,17 @@
 iconst_5
 iadd
-istore 15
-iload 15
 newarray char
-astore 16
+astore 15
 aload 4
 iconst_0
-aload 16
+aload 15
 iconst_0
 iload 14
 invokestatic # // Method System.arraycopy:(LObject;ILObject;II)V
-aload 16
+aload 15
 astore 4
 aload 4
 iload_3
 iload 12
-i2c
 castore
 goto ->
```

## 108. `com.corrodinggames.rts.gameFramework.utility.StringUtils` — `public static java.util.ArrayList<java.lang.String> a(java.lang.String, java.lang.String, boolean, boolean);`

ratio=0.989

```diff
--- original
+++ rewrite
@@ -25,11 +25,7 @@
 iconst_0
 istore 12
-iconst_0
-istore 13
 aload_1
 ldc # // String -
 invokevirtual # // Method String.equals:(LObject;)Z
-ifeq ->
-iconst_1
 istore 13
 iconst_0
@@ -58,11 +54,11 @@
 invokevirtual # // Method String.charAt:(I)C
 istore 19
-iload 15
+iload 14
 bipush 32
 if_icmpeq ->
-iload 15
+iload 14
+istore 15
+iload 18
 istore 14
-iload 18
-istore 15
 iload 10
 istore 20
@@ -148,11 +144,11 @@
 iload 13
 ifeq ->
-iload 14
+iload 15
 bipush 42
 if_icmpeq ->
-iload 14
+iload 15
 bipush 47
 if_icmpeq ->
-iload 14
+iload 15
 bipush 43
 if_icmpeq ->
```

## 109. `com.corrodinggames.rts.gameFramework.utility.StringUtils` — `public static java.lang.String a(java.lang.String[]);`

ratio=0.924

```diff
--- original
+++ rewrite
@@ -6,22 +6,19 @@
 istore_2
 aload_0
+astore_3
+aload_3
 arraylength
-istore_3
-aload_0
-astore 4
-aload 4
-arraylength
+istore 4
+iconst_0
 istore 5
-iconst_0
-istore 6
-iload 6
 iload 5
+iload 4
 if_icmpge ->
-aload 4
-iload 6
+aload_3
+iload 5
 aaload
+astore 6
+aload 6
 astore 7
-aload 7
-astore 8
 iload_2
 ifeq ->
@@ -33,27 +30,27 @@
 invokevirtual # // Method StringBuilder.append:(LString;)LStringBuilder;
 pop
-aload 8
+aload 7
 ldc # // String \\
 invokevirtual # // Method String.contains:(LCharSequence;)Z
 ifeq ->
-aload 8
+aload 7
 ldc # // String \\
 ldc # // String \\\\
 invokevirtual # // Method String.replace:(LCharSequence;LCharSequence;)LString;
-astore 8
-aload 8
+astore 7
+aload 7
 ldc # // String ,
 invokevirtual # // Method String.contains:(LCharSequence;)Z
 ifeq ->
-aload 8
+aload 7
 ldc # // String ,
 ldc # // String \\,
 invokevirtual # // Method String.replace:(LCharSequence;LCharSequence;)LString;
-astore 8
+astore 7
 aload_1
-aload 8
+aload 7
 invokevirtual # // Method StringBuilder.append:(LString;)LStringBuilder;
 pop
-iinc 6, 1
+iinc 5, 1
 goto ->
 aload_1
```

## 110. `com.corrodinggames.rts.gameFramework.utility.UnitList` — `public void add(int, com.corrodinggames.rts.game.units.BaseUnit);`

ratio=0.986

```diff
--- original
+++ rewrite
@@ -1,4 +1,4 @@
 aload_0
-getfield # // Field c:[Lgame/units/BaseUnit;
+getfield # // Field elements:[Lgame/units/BaseUnit;
 astore_3
 aload_0
@@ -12,6 +12,6 @@
 iload_1
 iload 4
-invokestatic # // Method a:(II)LIndexOutOfBoundsException;
-pop
+invokestatic # // Method indexOutOfBounds:(II)LIndexOutOfBoundsException;
+athrow
 iload 4
 aload_3
@@ -30,5 +30,5 @@
 goto ->
 iload 4
-invokestatic # // Method c:(I)I
+invokestatic # // Method capacityFor:(I)I
 anewarray # // class game/units/BaseUnit
 astore 5
@@ -53,5 +53,5 @@
 aload_0
 aload 5
-putfield # // Field c:[Lgame/units/BaseUnit;
+putfield # // Field elements:[Lgame/units/BaseUnit;
 aload_3
 iload_1
```

## 111. `com.corrodinggames.rts.gameFramework.utility.UnitList` — `public com.corrodinggames.rts.game.units.BaseUnit get(int);`

ratio=0.929

```diff
--- original
+++ rewrite
@@ -6,8 +6,8 @@
 aload_0
 getfield # // Field b:I
-invokestatic # // Method a:(II)LIndexOutOfBoundsException;
-pop
+invokestatic # // Method indexOutOfBounds:(II)LIndexOutOfBoundsException;
+athrow
 aload_0
-getfield # // Field c:[Lgame/units/BaseUnit;
+getfield # // Field elements:[Lgame/units/BaseUnit;
 iload_1
 aaload
```

## 112. `com.corrodinggames.rts.gameFramework.utility.UnitList` — `public com.corrodinggames.rts.game.units.BaseUnit remove(int);`

ratio=0.978

```diff
--- original
+++ rewrite
@@ -1,4 +1,4 @@
 aload_0
-getfield # // Field c:[Lgame/units/BaseUnit;
+getfield # // Field elements:[Lgame/units/BaseUnit;
 astore_2
 aload_0
@@ -10,6 +10,6 @@
 iload_1
 iload_3
-invokestatic # // Method a:(II)LIndexOutOfBoundsException;
-pop
+invokestatic # // Method indexOutOfBounds:(II)LIndexOutOfBoundsException;
+athrow
 aload_2
 iload_1
```

## 113. `com.corrodinggames.rts.gameFramework.utility.UnitList` — `public com.corrodinggames.rts.game.units.BaseUnit set(int, com.corrodinggames.rts.game.units.BaseUnit);`

ratio=0.955

```diff
--- original
+++ rewrite
@@ -1,4 +1,4 @@
 aload_0
-getfield # // Field c:[Lgame/units/BaseUnit;
+getfield # // Field elements:[Lgame/units/BaseUnit;
 astore_3
 iload_1
@@ -9,6 +9,6 @@
 aload_0
 getfield # // Field b:I
-invokestatic # // Method a:(II)LIndexOutOfBoundsException;
-pop
+invokestatic # // Method indexOutOfBounds:(II)LIndexOutOfBoundsException;
+athrow
 aload_3
 iload_1
```

## 114. `com.corrodinggames.rts.gameFramework.utility.UnitList` — `public java.lang.Object clone();`

ratio=0.971

```diff
--- original
+++ rewrite
@@ -5,8 +5,8 @@
 aload_1
 aload_0
-getfield # // Field c:[Lgame/units/BaseUnit;
+getfield # // Field elements:[Lgame/units/BaseUnit;
 invokevirtual # // Method "[Lgame/units/BaseUnit;".clone:()LObject;
 checkcast # // class "[Lgame/units/BaseUnit;"
-putfield # // Field c:[Lgame/units/BaseUnit;
+putfield # // Field elements:[Lgame/units/BaseUnit;
 aload_1
 areturn
@@ -14,4 +14,5 @@
 new # // class AssertionError
 dup
-invokespecial # // Method AssertionError."<init>":()V
+aload_1
+invokespecial # // Method AssertionError."<init>":(LObject;)V
 athrow
```

## 115. `com.corrodinggames.rts.gameFramework.utility.UnitListIterator` — `public void remove();`

ratio=0.901

```diff
--- original
+++ rewrite
@@ -1,5 +1,5 @@
 aload_0
-getfield # // Field a:LgameFramework/utility/UnitList;
-getfield # // Field gameFramework/utility/UnitList.c:[Lgame/units/BaseUnit;
+getfield # // Field list:LgameFramework/utility/UnitList;
+getfield # // Field gameFramework/utility/UnitList.elements:[Lgame/units/BaseUnit;
 astore_1
 aload_0
@@ -7,6 +7,6 @@
 istore_2
 aload_0
-getfield # // Field a:LgameFramework/utility/UnitList;
-invokestatic # // Method gameFramework/utility/UnitList.e:(LgameFramework/utility/UnitList;)I
+getfield # // Field list:LgameFramework/utility/UnitList;
+invokestatic # // Method gameFramework/utility/UnitList.modCountOf:(LgameFramework/utility/UnitList;)I
 aload_0
 getfield # // Field expectedModCount:I
@@ -32,16 +32,15 @@
 invokestatic # // Method System.arraycopy:(LObject;ILObject;II)V
 aload_0
-getfield # // Field a:LgameFramework/utility/UnitList;
-astore_3
-aload_3
+getfield # // Field list:LgameFramework/utility/UnitList;
 getfield # // Field gameFramework/utility/UnitList.b:I
 iconst_1
 isub
-istore 4
-aload_3
-iload 4
+istore_3
+aload_0
+getfield # // Field list:LgameFramework/utility/UnitList;
+iload_3
 putfield # // Field gameFramework/utility/UnitList.b:I
 aload_1
-iload 4
+iload_3
 aconst_null
 aastore
@@ -51,6 +50,6 @@
 aload_0
 aload_0
-getfield # // Field a:LgameFramework/utility/UnitList;
-invokestatic # // Method gameFramework/utility/UnitList.d:(LgameFramework/utility/UnitList;)I
+getfield # // Field list:LgameFramework/utility/UnitList;
+invokestatic # // Method gameFramework/utility/UnitList.incrementModCount:(LgameFramework/utility/UnitList;)I
 putfield # // Field expectedModCount:I
 return
```

