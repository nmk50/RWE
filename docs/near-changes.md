# Near diffs that need source review

## com.corrodinggames.rts.game.Projectile — `public void update(float);`

ratio=0.996 risk=ref (ref=2, const=1, other=13)

```diff
- aload S
- aload S
- ifeq ->
- getfield # // Field fliesToPosition:Z
- fload S
- fload S
- fload S
- fload S
- fload S
- getfield # // Field angle:F
- iconst_0
- fstore S
- fstore S
- fstore S
- fstore S
- fstore S
- fstore S
- if_icmpne ->
+ ifne ->
```

## com.corrodinggames.rts.game.ai.BaseZone — `public void fixOverlaps();`

ratio=0.953 risk=other (ref=0, const=0, other=2)

```diff
- if_acmpeq ->
- fcmpg
- ifge ->
+ if_acmpne ->
+ goto ->
+ goto ->
+ fcmpl
+ iflt ->
```

## com.corrodinggames.rts.game.ai.BaseZone — `private com.corrodinggames.rts.game.units.OrderableUnit findBuilderForUnitType(com.corrodinggames.rts.game.units.UnitType, io.github.rwx.geometry.PointF, boolean);`

ratio=0.965 risk=ref (ref=1, const=0, other=0)

```diff
- ifeq ->
- ifeq ->
- ifeq ->
- checkcast # // class game/units/OrderableUnit
+ ifne ->
+ ifne ->
+ ifne ->
+ goto ->
+ goto ->
+ goto ->
```

## com.corrodinggames.rts.game.ai.BaseZone — `public io.github.rwx.geometry.PointF findClosestResource();`

ratio=0.969 risk=other (ref=0, const=0, other=1)

```diff
- ifeq ->
- ifeq ->
- dup
+ aload S
+ ifne ->
+ ifne ->
+ goto ->
+ goto ->
```

## com.corrodinggames.rts.game.ai.BaseZone — `public boolean tryBuildRecommendedHarvester(com.corrodinggames.rts.game.units.UnitType);`

ratio=0.944 risk=ref (ref=1, const=0, other=3)

```diff
- aload S
- astore S
- ifeq ->
- checkcast # // class game/units/OrderableUnit
+ ifne ->
+ ireturn
```

## com.corrodinggames.rts.game.ai.BaseZone — `private com.corrodinggames.rts.game.units.OrderableUnit findHarvesterForBuildTarget(com.corrodinggames.rts.game.units.BaseUnit, io.github.rwx.geometry.PointF, boolean);`

ratio=0.936 risk=ref (ref=1, const=0, other=0)

```diff
- ifeq ->
- ifeq ->
- ifnonnull ->
- checkcast # // class game/units/OrderableUnit
+ ifne ->
+ ifne ->
+ ifnull ->
+ goto ->
+ goto ->
+ goto ->
```

## com.corrodinggames.rts.game.map.LayerBufferManager — `public void updateGridParams();`

ratio=0.957 risk=ref (ref=3, const=1, other=4)

```diff
- aload S
- getfield # // Field renderScale:F
- fconst_1
- fcmpl
- ifle ->
- fload S
- fload S
+ ldc # // float 0.05f
+ ldc # // float 0.05f
```

## com.corrodinggames.rts.game.map.TileMap — `public com.corrodinggames.rts.game.map.MapTile getTileVariant(com.corrodinggames.rts.game.map.MapTile, int, int);`

ratio=0.931 risk=other (ref=0, const=0, other=2)

```diff
- istore S
- iload S
```

## com.corrodinggames.rts.game.map.TileMap — `public com.corrodinggames.rts.game.map.MapTile getTileAt(int, int);`

ratio=0.923 risk=other (ref=0, const=0, other=1)

```diff
- areturn
+ goto ->
```

## com.corrodinggames.rts.game.units.BaseUnit — `public final boolean isWithinRange(float, float, float);`

ratio=0.957 risk=other (ref=0, const=0, other=1)

```diff
- ireturn
+ goto ->
```

## com.corrodinggames.rts.game.units.BaseUnit — `public static com.corrodinggames.rts.game.units.BaseUnit getPrototypeForUnitType(com.corrodinggames.rts.game.units.UnitType);`

ratio=0.981 risk=other (ref=0, const=0, other=2)

```diff
+ aload S
+ astore S
```

## com.corrodinggames.rts.game.units.BaseUnit — `final void bR();`

ratio=0.923 risk=const (ref=0, const=1, other=1)

```diff
- istore S
- ifnull ->
- iconst_m1
+ ifnonnull ->
```

## com.corrodinggames.rts.game.units.BaseUnit — `public static void loadAllUnits();`

ratio=0.964 risk=other (ref=0, const=0, other=2)

```diff
+ astore S
+ aload S
```

## com.corrodinggames.rts.game.units.BaseUnit — `public boolean isWithinRect(io.github.rwx.geometry.RectF);`

ratio=0.975 risk=other (ref=0, const=0, other=1)

```diff
- ireturn
+ goto ->
```

## com.corrodinggames.rts.game.units.BaseUnit — `public boolean isCollidingWith(com.corrodinggames.rts.game.units.BaseUnit);`

ratio=0.976 risk=other (ref=0, const=0, other=1)

```diff
- ireturn
+ goto ->
```

## com.corrodinggames.rts.game.units.OrderableUnit — `public com.corrodinggames.rts.game.units.TriggerDebugAction a(com.corrodinggames.rts.game.units.UnitCommand, com.corrodinggames.rts.game.units.UnitType, int, float, float);`

ratio=0.971 risk=ref (ref=1, const=0, other=1)

```diff
- aload S
- ifnonnull ->
- checkcast # // class game/units/OrderableUnit
```

## com.corrodinggames.rts.game.units.OrderableUnit — `public io.github.rwx.render.canvas.Paint a(int, io.github.rwx.render.canvas.ColorFilter, boolean);`

ratio=0.989 risk=other (ref=0, const=0, other=1)

```diff
- areturn
+ goto ->
```

## com.corrodinggames.rts.game.units.OrderableUnit — `private void updateRepairOrReclaimCommand(float, com.corrodinggames.rts.game.units.UnitCommand, com.corrodinggames.rts.game.units.UnitStateTracker);`

ratio=0.954 risk=ref (ref=5, const=3, other=13)

```diff
- iconst_0
- istore S
- istore S
- istore S
- aload S
- aload S
- aload S
- aload S
- aload S
- ifnull ->
- ifnull ->
- ifnull ->
- ifnull ->
- ifnull ->
- ifnull ->
- getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
- getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
- getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
- getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
- getfield # // Field game/units/UnitCommand.targetUnit:Lgame/units/BaseUnit;
- iconst_1
- ifne ->
- ifne ->
- iload S
- iload S
- iload S
- iload S
- iload S
- ifeq ->
- ifeq ->
- if_icmpge ->
- bipush 30
- if_icmpgt ->
+ ifnonnull ->
+ return
+ goto ->
+ if_icmplt ->
```

## com.corrodinggames.rts.game.units.OrderableUnit — `private void updateMoveAttackMovePatrolCommand(float, com.corrodinggames.rts.game.units.UnitCommand, com.corrodinggames.rts.game.units.UnitStateTracker, boolean);`

ratio=0.949 risk=other (ref=0, const=0, other=1)

```diff
- istore S
+ goto ->
```

## com.corrodinggames.rts.game.units.OrderableUnit — `private void updateGuardOrFollowCommand(float, com.corrodinggames.rts.game.units.UnitCommand, com.corrodinggames.rts.game.units.UnitStateTracker);`

ratio=0.979 risk=const (ref=0, const=2, other=5)

```diff
- fstore S
- fstore S
- iconst_1
- iconst_0
- istore S
- istore S
- iload S
- ifeq ->
```

## com.corrodinggames.rts.game.units.OrderableUnit — `public void requestPathToTarget(float, float, int, boolean, boolean);`

ratio=0.998 risk=other (ref=0, const=0, other=1)

```diff
- aload S
- ifnonnull ->
```

## com.corrodinggames.rts.game.units.OrderableUnit — `public float rotateToward(float, float, boolean, boolean);`

ratio=0.994 risk=const (ref=0, const=1, other=1)

```diff
- fconst_0
- freturn
```

## com.corrodinggames.rts.game.units.OrderableUnit — `public boolean isValidNewWaypoint(com.corrodinggames.rts.game.units.UnitCommand, boolean);`

ratio=0.943 risk=const (ref=0, const=5, other=5)

```diff
- iconst_0
- iconst_0
- iconst_0
- iconst_0
- iconst_0
- ireturn
- ireturn
- ireturn
- ireturn
- ireturn
```

## com.corrodinggames.rts.game.units.OrderableUnit — `private void updateLoadIntoCommand(float, com.corrodinggames.rts.game.units.UnitCommand, com.corrodinggames.rts.game.units.UnitStateTracker);`

ratio=0.982 risk=other (ref=0, const=0, other=1)

```diff
- ifnull ->
- ifeq ->
- iload S
+ ifnonnull ->
+ return
+ return
```

## com.corrodinggames.rts.game.units.OrderableUnit — `public static com.corrodinggames.rts.gameFramework.graphics.GamePaint a(boolean);`

ratio=0.949 risk=ref (ref=3, const=6, other=5)

```diff
- ifeq ->
- aload S
- aload S
- aload S
- iconst_1
- iconst_1
- iconst_1
- invokevirtual # // Method gameFramework/graphics/GamePaint.a:(Z)V
- invokevirtual # // Method gameFramework/graphics/GamePaint.d:(Z)V
- invokevirtual # // Method gameFramework/graphics/GamePaint.b:(Z)V
- goto ->
- iconst_0
- iconst_0
- iconst_0
+ iload S
+ iload S
```

## com.corrodinggames.rts.game.units.OrderableUnit — `public float a(float, float, int);`

ratio=0.913 risk=ref (ref=1, const=8, other=8)

```diff
- aload S
- fload S
- fload S
- fstore S
- fstore S
- fconst_0
- fconst_0
- fcmpl
- fcmpl
- ifne ->
- ifne ->
- goto ->
- goto ->
- goto ->
- goto ->
- goto ->
- ifle ->
- ifle ->
- getfield # // Field game/units/UnitMovementData.velocityX:F
- iconst_1
- iconst_1
- iconst_0
- iconst_0
- iconst_m1
- iconst_m1
+ freturn
```

## com.corrodinggames.rts.game.units.OrderableUnit — `public void bx();`

ratio=0.920 risk=ref (ref=2, const=0, other=1)

```diff
- aload S
- getfield # // Field parentEntity:Lgame/units/OrderableUnit;
- getfield # // Field isDead:Z
- ifeq ->
```

## com.corrodinggames.rts.game.units.OrderableUnit — `private void updateAttackTargetState(float, com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.game.units.UnitStateTracker, boolean);`

ratio=0.994 risk=ref (ref=1, const=0, other=0)

```diff
- invokevirtual # // Method be:()Lgame/units/UnitBehaviorType;
```

## com.corrodinggames.rts.game.units.actions.AbstractUnitAction — `public void renderDisplayText(com.corrodinggames.rts.game.units.BaseUnit, com.corrodinggames.rts.gameFramework.ui.TextRenderQueue, io.github.rwx.render.canvas.Paint, io.github.rwx.render.canvas.Paint);`

ratio=0.947 risk=other (ref=0, const=0, other=1)

```diff
- dup
+ aload S
```

## com.corrodinggames.rts.game.units.buildings.turrets.TurretFactory — `public boolean c(float);`

ratio=0.978 risk=const (ref=0, const=1, other=1)

```diff
- ireturn
- iconst_1
```

## com.corrodinggames.rts.game.units.custom.UnitStats — `public static com.corrodinggames.rts.game.units.custom.CustomUnitDataField[] a(com.corrodinggames.rts.gameFramework.utility.IniFile, java.lang.String, java.lang.String, com.corrodinggames.rts.game.units.custom.CustomUnitDataField[]);`

ratio=0.974 risk=ref (ref=1, const=0, other=0)

```diff
- checkcast # // class String
```

## com.corrodinggames.rts.game.units.custom.condition.StoredResources — `public java.lang.String a(com.corrodinggames.rts.game.units.BaseUnit, java.lang.String, int, boolean);`

ratio=0.953 risk=ref (ref=1, const=0, other=4)

```diff
- aload S
- ifne ->
- dstore S
- dload S
- getfield # // Field game/units/custom/condition/StoredResourceEntry.b:D
- dsub
+ ifeq ->
```

## com.corrodinggames.rts.gameFramework.GameEngine — `public static final boolean hasTimeElapsed(long, long);`

ratio=0.944 risk=other (ref=0, const=0, other=1)

```diff
- ireturn
+ goto ->
```

## com.corrodinggames.rts.gameFramework.GameEngine — `public java.lang.String getPlatformName();`

ratio=0.952 risk=other (ref=0, const=0, other=1)

```diff
- areturn
+ goto ->
```

## com.corrodinggames.rts.gameFramework.GameEngine — `public boolean isInGameOrLobby();`

ratio=0.900 risk=const (ref=0, const=1, other=1)

```diff
- ifnonnull ->
- iconst_0
- ireturn
+ ifnull ->
```

## com.corrodinggames.rts.gameFramework.GameEngine — `public void setViewpoint(float, float);`

ratio=0.986 risk=other (ref=0, const=0, other=1)

```diff
- istore S
+ goto ->
```

## com.corrodinggames.rts.gameFramework.SettingsEngine — `public synchronized boolean save();`

ratio=0.991 risk=ref (ref=6, const=0, other=0)

```diff
- ldc # // String enableMouseCapture
- ldc # // String scrollSpeed
- ldc_w # // String shownAudioWarning
+ ldc # // String shownAudioWarning
+ ldc_w # // String scrollSpeed
+ ldc_w # // String enableMouseCapture
```

## com.corrodinggames.rts.gameFramework.effects.BuildPreview — `public com.corrodinggames.rts.gameFramework.effects.BuildPreview();`

ratio=0.923 risk=ref (ref=2, const=0, other=0)

```diff
- invokevirtual # // Method gameFramework/utility/TransactionalArrayList.a:()V
+ invokevirtual # // Method gameFramework/utility/TransactionalArrayList.commit:()V
```

## com.corrodinggames.rts.gameFramework.effects.Effect — `public boolean update(com.corrodinggames.rts.gameFramework.GameEngine, boolean);`

ratio=0.964 risk=const (ref=0, const=1, other=1)

```diff
- ireturn
- iconst_1
```

## com.corrodinggames.rts.gameFramework.effects.EffectEmitter — `public void update(float);`

ratio=0.995 risk=other (ref=0, const=0, other=1)

```diff
- dup
+ aload S
```

## com.corrodinggames.rts.gameFramework.effects.EffectManager — `public com.corrodinggames.rts.gameFramework.effects.Effect createFlameEffectInternal(float, float, float, float, int, int);`

ratio=0.986 risk=ref (ref=2, const=0, other=0)

```diff
- ldc # // float 0.4f
+ ldc_w # // float 0.4f
```

## com.corrodinggames.rts.gameFramework.effects.EffectManager — `public void createDirectedExplosion(float, float, float, int, float, float, float);`

ratio=0.940 risk=ref (ref=6, const=0, other=0)

```diff
- ldc_w # // float -5.0f
- ldc_w # // float -5.0f
- ldc_w # // float 7.0f
+ ldc # // float -5.0f
+ ldc # // float -5.0f
+ ldc # // float 7.0f
```

## com.corrodinggames.rts.gameFramework.effects.EffectManager — `public com.corrodinggames.rts.gameFramework.effects.Effect createBloodEffectInternal(float, float, float, float, float);`

ratio=0.990 risk=ref (ref=2, const=0, other=0)

```diff
- ldc # // float 0.4f
+ ldc_w # // float 0.4f
```

## com.corrodinggames.rts.gameFramework.effects.EffectManager — `public com.corrodinggames.rts.gameFramework.effects.Effect createMuzzleFlash(float, float, float, float, int);`

ratio=0.986 risk=ref (ref=2, const=0, other=0)

```diff
- ldc_w # // float 30.0f
+ ldc # // float 30.0f
```

## com.corrodinggames.rts.gameFramework.effects.EffectManager — `public com.corrodinggames.rts.gameFramework.effects.Effect getNewEffect(com.corrodinggames.rts.gameFramework.effects.EffectQuality);`

ratio=0.995 risk=ref (ref=1, const=0, other=0)

```diff
- checkcast # // class gameFramework/effects/EffectQuality
```

## com.corrodinggames.rts.gameFramework.effects.EffectManager — `public com.corrodinggames.rts.gameFramework.effects.Effect createRedLaserEffect(float, float, float, int, float, float);`

ratio=0.984 risk=ref (ref=2, const=0, other=0)

```diff
- ldc_w # // float 0.2f
+ ldc # // float 0.2f
```

## com.corrodinggames.rts.gameFramework.path.PathEngine — `public void a();`

ratio=0.902 risk=ref (ref=3, const=0, other=12)

```diff
- aload S
- aload S
- aload S
- iload S
- iload S
- getfield # // Field heightTiles:S
- getfield # // Field heightTiles:S
- getfield # // Field heightTiles:S
- iadd
- iadd
- iadd
- imul
- imul
- imul
+ istore S
```

## com.corrodinggames.rts.gameFramework.path.PathEngine — `public void c(float);`

ratio=0.983 risk=const (ref=0, const=2, other=0)

```diff
- iconst_1
+ iconst_0
```

## com.corrodinggames.rts.gameFramework.pathfinding.PathCostMap — `public void c(com.corrodinggames.rts.game.units.OrderableUnit);`

ratio=0.908 risk=ref (ref=1, const=0, other=1)

```diff
- invokestatic # // Method gameFramework/GameEngine.getCurrentTimeMillis:()J
- pop2
- astore S
```

## com.corrodinggames.rts.gameFramework.pathfinding.PathCostMap — `public void e();`

ratio=0.954 risk=ref (ref=2, const=2, other=7)

```diff
- invokestatic # // Method gameFramework/GameEngine.getCurrentTimeMillis:()J
- pop2
- aload S
- aload S
- istore S
- istore S
- astore S
- astore S
- iconst_1
- bipush 6
+ i2b
+ i2d
+ ldc2_w # // double 0.333d
+ dmul
+ d2i
```

## com.corrodinggames.rts.gameFramework.pathfinding.PathCostMap — `final void a(com.corrodinggames.rts.game.map.TileMap, short, short, byte[]);`

ratio=0.975 risk=ref (ref=1, const=0, other=5)

```diff
- iadd
- aload S
- getfield # // Field height:I
- imul
- dup
+ iload S
+ istore S
```

## com.corrodinggames.rts.gameFramework.pathfinding.PathCostMap — `final byte a(com.corrodinggames.rts.game.map.TileMap, short, short);`

ratio=0.989 risk=other (ref=0, const=0, other=1)

```diff
- dup
+ iload S
```

## com.corrodinggames.rts.gameFramework.utility.FastArrayList — `public T get(int);`

ratio=0.929 risk=ref (ref=2, const=0, other=0)

```diff
- invokestatic # // Method a:(II)LIndexOutOfBoundsException;
- pop
+ invokestatic # // Method indexOutOfBounds:(II)LIndexOutOfBoundsException;
+ athrow
```

## com.corrodinggames.rts.gameFramework.utility.FastArrayList — `public java.lang.Object clone();`

ratio=0.971 risk=ref (ref=2, const=0, other=1)

```diff
- invokespecial # // Method AssertionError."<init>":()V
+ aload S
+ invokespecial # // Method AssertionError."<init>":(LObject;)V
```

## com.corrodinggames.rts.gameFramework.utility.FastArrayListIterator — `public void remove();`

ratio=0.901 risk=ref (ref=5, const=0, other=2)

```diff
- aload S
- astore S
- invokestatic # // Method gameFramework/utility/FastArrayList.e:(LgameFramework/utility/FastArrayList;)I
- invokestatic # // Method gameFramework/utility/FastArrayList.d:(LgameFramework/utility/FastArrayList;)I
+ getfield # // Field list:LgameFramework/utility/FastArrayList;
+ invokestatic # // Method gameFramework/utility/FastArrayList.modCountOf:(LgameFramework/utility/FastArrayList;)I
+ invokestatic # // Method gameFramework/utility/FastArrayList.incrementModCount:(LgameFramework/utility/FastArrayList;)I
```

## com.corrodinggames.rts.gameFramework.utility.GameViewUtils — `public static final boolean a(int, int);`

ratio=0.941 risk=other (ref=0, const=0, other=1)

```diff
- ireturn
+ goto ->
```

## com.corrodinggames.rts.gameFramework.utility.GameViewUtils — `public static boolean a(float, float, float, float, com.corrodinggames.rts.game.units.UnitMovementType);`

ratio=0.925 risk=other (ref=0, const=0, other=2)

```diff
- ireturn
- astore S
- ifnull ->
+ ifnonnull ->
+ goto ->
+ goto ->
```

## com.corrodinggames.rts.gameFramework.utility.GameViewUtils — `public static final boolean b(int, int);`

ratio=0.941 risk=other (ref=0, const=0, other=1)

```diff
- ireturn
+ goto ->
```

## com.corrodinggames.rts.gameFramework.utility.GameViewUtils — `public static void b(float);`

ratio=0.944 risk=ref (ref=7, const=0, other=3)

```diff
- invokevirtual # // Method util/ArrayList.size:()I
- ifne ->
- invokestatic # // Method gameFramework/GameEngine.getInstance:()LgameFramework/GameEngine;
- invokestatic # // Method gameFramework/GameEngine.getInstance:()LgameFramework/GameEngine;
- invokestatic # // Method gameFramework/GameEngine.getInstance:()LgameFramework/GameEngine;
- invokestatic # // Method gameFramework/GameEngine.getInstance:()LgameFramework/GameEngine;
- getfield # // Field gameFramework/utility/DebugDrawItem.d:Z
+ invokevirtual # // Method util/ArrayList.isEmpty:()Z
+ aload S
+ aload S
+ aload S
```

## com.corrodinggames.rts.gameFramework.utility.GameViewUtils — `public static short b(float, float, com.corrodinggames.rts.game.units.UnitMovementType);`

ratio=0.952 risk=ref (ref=1, const=0, other=1)

```diff
- invokestatic # // Method gameFramework/GameEngine.getInstance:()LgameFramework/GameEngine;
+ aload S
```

## com.corrodinggames.rts.gameFramework.utility.GameViewUtils — `public static void a(float);`

ratio=0.976 risk=ref (ref=2, const=0, other=0)

```diff
- invokevirtual # // Method util/ArrayList.size:()I
- ifne ->
+ invokevirtual # // Method util/ArrayList.isEmpty:()Z
+ ifeq ->
```

## com.corrodinggames.rts.gameFramework.utility.GameViewUtils — `public static boolean d(float, float);`

ratio=0.907 risk=const (ref=0, const=1, other=1)

```diff
- ireturn
+ iconst_0
+ ifne ->
+ goto ->
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public java.lang.String getValueFromTwoKeys(java.lang.String, java.lang.String, java.lang.String, java.lang.String);`

ratio=0.971 risk=ref (ref=2, const=0, other=0)

```diff
- checkcast # // class String
- checkcast # // class String
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public com.corrodinggames.rts.gameFramework.utility.FastArrayList<java.lang.String> getSectionsWithKey(java.lang.String);`

ratio=0.968 risk=ref (ref=4, const=0, other=0)

```diff
- checkcast # // class util/Map
- invokeinterface #, 2 // InterfaceMethod util/Map.get:(LObject;)LObject;
+ invokevirtual # // Method util/LinkedHashMap.get:(LObject;)LObject;
+ checkcast # // class util/LinkedHashMap
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public io.github.rwx.geometry.Rect getRect(java.lang.String, java.lang.String, io.github.rwx.geometry.Rect);`

ratio=0.992 risk=ref (ref=1, const=0, other=0)

```diff
- checkcast # // class String
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public com.corrodinggames.rts.game.units.custom.CustomUnitActionHandler getCustomUnitAction(com.corrodinggames.rts.game.units.custom.CustomUnitConfig, java.lang.String, java.lang.String, com.corrodinggames.rts.game.units.custom.CustomUnitActionHandler);`

ratio=0.970 risk=ref (ref=1, const=0, other=0)

```diff
- checkcast # // class String
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public java.lang.String getStringRawStrict(java.lang.String, java.lang.String);`

ratio=0.966 risk=ref (ref=1, const=0, other=0)

```diff
- checkcast # // class String
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public java.lang.Enum getEnum(java.lang.String, java.lang.String, java.lang.Enum, java.lang.Class);`

ratio=0.995 risk=ref (ref=1, const=0, other=0)

```diff
- checkcast # // class String
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public java.lang.Float getFloatStrict(java.lang.String, java.lang.String);`

ratio=0.971 risk=ref (ref=1, const=0, other=0)

```diff
- checkcast # // class Float
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public java.lang.Float getTimeAsFrames(java.lang.String, java.lang.String, java.lang.Float);`

ratio=0.971 risk=ref (ref=1, const=0, other=0)

```diff
- checkcast # // class Float
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean getLogicBooleanWithReturnType(com.corrodinggames.rts.game.units.custom.CustomUnitConfig, java.lang.String, java.lang.String, com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean, com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean$ReturnType);`

ratio=0.960 risk=ref (ref=1, const=0, other=0)

```diff
- checkcast # // class String
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public boolean hasKey(java.lang.String, java.lang.String);`

ratio=0.900 risk=other (ref=0, const=0, other=1)

```diff
- ireturn
+ goto ->
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public void merge(com.corrodinggames.rts.gameFramework.utility.IniFile);`

ratio=0.955 risk=ref (ref=3, const=1, other=0)

```diff
- iconst_0
- invokestatic # // Method Boolean.valueOf:(Z)LBoolean;
- ifne ->
+ ifeq ->
+ checkcast # // class String
+ getstatic # // Field Boolean.FALSE:LBoolean;
+ goto ->
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public com.corrodinggames.rts.game.units.custom.AnimationSet getAnimationSet(com.corrodinggames.rts.game.units.custom.CustomUnitConfig, java.lang.String, java.lang.String, com.corrodinggames.rts.game.units.custom.AnimationSet);`

ratio=0.941 risk=ref (ref=1, const=0, other=0)

```diff
- checkcast # // class String
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean getLogicBoolean(com.corrodinggames.rts.game.units.custom.CustomUnitConfig, java.lang.String, java.lang.String, com.corrodinggames.rts.game.units.custom.logicBooleans.LogicBoolean);`

ratio=0.976 risk=ref (ref=1, const=0, other=0)

```diff
- checkcast # // class String
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public java.lang.String getValueStrict(java.lang.String, java.lang.String);`

ratio=0.966 risk=ref (ref=1, const=0, other=0)

```diff
- checkcast # // class String
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public boolean getBooleanStrict(java.lang.String, java.lang.String);`

ratio=0.968 risk=ref (ref=1, const=0, other=0)

```diff
- checkcast # // class Boolean
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public boolean hasKeyStartingWith(java.lang.String, java.lang.String);`

ratio=0.909 risk=const (ref=0, const=1, other=3)

```diff
- ireturn
- iconst_0
+ aload S
+ astore S
+ goto ->
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public void checkForUnusedKeys();`

ratio=0.908 risk=ref (ref=1, const=0, other=1)

```diff
- aload S
- ifne ->
- ifne ->
- ifne ->
- checkcast # // class String
- ifnull ->
+ ifeq ->
+ ifeq ->
+ ifeq ->
+ goto ->
+ goto ->
+ goto ->
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public java.lang.Integer getColorAsInt(java.lang.String, java.lang.String, java.lang.Integer);`

ratio=0.986 risk=ref (ref=1, const=0, other=0)

```diff
- checkcast # // class String
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public com.corrodinggames.rts.game.units.custom.condition.resources.Resource getAttachmentData(com.corrodinggames.rts.game.units.custom.CustomUnitConfig, java.lang.String, java.lang.String, com.corrodinggames.rts.game.units.custom.condition.resources.Resource, boolean);`

ratio=0.958 risk=ref (ref=1, const=0, other=1)

```diff
- checkcast # // class String
- dup
+ aload S
```

## com.corrodinggames.rts.gameFramework.utility.IniFile — `public com.corrodinggames.rts.game.units.custom.LocaleString getLocaleString(java.lang.String, java.lang.String, java.lang.String, boolean);`

ratio=0.975 risk=ref (ref=2, const=0, other=3)

```diff
- aload S
- checkcast # // class String
- checkcast # // class String
- astore S
- astore S
```

## com.corrodinggames.rts.gameFramework.utility.StringUtils — `public static java.lang.String[] a(java.lang.String, char);`

ratio=0.990 risk=other (ref=0, const=0, other=1)

```diff
- iload S
- ifne ->
```

## com.corrodinggames.rts.gameFramework.utility.StringUtils — `public static java.util.ArrayList<java.lang.String> a(java.lang.String, java.lang.String, boolean);`

ratio=0.991 risk=other (ref=0, const=0, other=2)

```diff
- istore S
- iload S
- i2c
```

## com.corrodinggames.rts.gameFramework.utility.StringUtils — `public static java.util.ArrayList<java.lang.String> a(java.lang.String, java.lang.String, boolean, boolean);`

ratio=0.989 risk=const (ref=0, const=2, other=1)

```diff
- iconst_0
- istore S
- ifeq ->
- iconst_1
```

## com.corrodinggames.rts.gameFramework.utility.StringUtils — `public static java.lang.String a(java.lang.String[]);`

ratio=0.924 risk=other (ref=0, const=0, other=3)

```diff
- istore S
- aload S
- arraylength
```

## com.corrodinggames.rts.gameFramework.utility.UnitList — `public void add(int, com.corrodinggames.rts.game.units.BaseUnit);`

ratio=0.986 risk=ref (ref=8, const=0, other=0)

```diff
- getfield # // Field c:[Lgame/units/BaseUnit;
- invokestatic # // Method a:(II)LIndexOutOfBoundsException;
- pop
- invokestatic # // Method c:(I)I
- putfield # // Field c:[Lgame/units/BaseUnit;
+ getfield # // Field elements:[Lgame/units/BaseUnit;
+ invokestatic # // Method indexOutOfBounds:(II)LIndexOutOfBoundsException;
+ athrow
+ invokestatic # // Method capacityFor:(I)I
+ putfield # // Field elements:[Lgame/units/BaseUnit;
```

## com.corrodinggames.rts.gameFramework.utility.UnitList — `public com.corrodinggames.rts.game.units.BaseUnit get(int);`

ratio=0.929 risk=ref (ref=4, const=0, other=0)

```diff
- invokestatic # // Method a:(II)LIndexOutOfBoundsException;
- pop
- getfield # // Field c:[Lgame/units/BaseUnit;
+ invokestatic # // Method indexOutOfBounds:(II)LIndexOutOfBoundsException;
+ athrow
+ getfield # // Field elements:[Lgame/units/BaseUnit;
```

## com.corrodinggames.rts.gameFramework.utility.UnitList — `public com.corrodinggames.rts.game.units.BaseUnit remove(int);`

ratio=0.978 risk=ref (ref=4, const=0, other=0)

```diff
- getfield # // Field c:[Lgame/units/BaseUnit;
- invokestatic # // Method a:(II)LIndexOutOfBoundsException;
- pop
+ getfield # // Field elements:[Lgame/units/BaseUnit;
+ invokestatic # // Method indexOutOfBounds:(II)LIndexOutOfBoundsException;
+ athrow
```

## com.corrodinggames.rts.gameFramework.utility.UnitList — `public com.corrodinggames.rts.game.units.BaseUnit set(int, com.corrodinggames.rts.game.units.BaseUnit);`

ratio=0.955 risk=ref (ref=4, const=0, other=0)

```diff
- getfield # // Field c:[Lgame/units/BaseUnit;
- invokestatic # // Method a:(II)LIndexOutOfBoundsException;
- pop
+ getfield # // Field elements:[Lgame/units/BaseUnit;
+ invokestatic # // Method indexOutOfBounds:(II)LIndexOutOfBoundsException;
+ athrow
```

## com.corrodinggames.rts.gameFramework.utility.UnitList — `public java.lang.Object clone();`

ratio=0.971 risk=ref (ref=6, const=0, other=1)

```diff
- getfield # // Field c:[Lgame/units/BaseUnit;
- putfield # // Field c:[Lgame/units/BaseUnit;
- invokespecial # // Method AssertionError."<init>":()V
+ aload S
+ getfield # // Field elements:[Lgame/units/BaseUnit;
+ putfield # // Field elements:[Lgame/units/BaseUnit;
+ invokespecial # // Method AssertionError."<init>":(LObject;)V
```

## com.corrodinggames.rts.gameFramework.utility.UnitListIterator — `public void remove();`

ratio=0.901 risk=ref (ref=15, const=0, other=2)

```diff
- aload S
- getfield # // Field a:LgameFramework/utility/UnitList;
- getfield # // Field a:LgameFramework/utility/UnitList;
- getfield # // Field a:LgameFramework/utility/UnitList;
- getfield # // Field a:LgameFramework/utility/UnitList;
- getfield # // Field gameFramework/utility/UnitList.c:[Lgame/units/BaseUnit;
- astore S
- invokestatic # // Method gameFramework/utility/UnitList.e:(LgameFramework/utility/UnitList;)I
- invokestatic # // Method gameFramework/utility/UnitList.d:(LgameFramework/utility/UnitList;)I
+ getfield # // Field list:LgameFramework/utility/UnitList;
+ getfield # // Field list:LgameFramework/utility/UnitList;
+ getfield # // Field list:LgameFramework/utility/UnitList;
+ getfield # // Field list:LgameFramework/utility/UnitList;
+ getfield # // Field list:LgameFramework/utility/UnitList;
+ getfield # // Field gameFramework/utility/UnitList.elements:[Lgame/units/BaseUnit;
+ invokestatic # // Method gameFramework/utility/UnitList.modCountOf:(LgameFramework/utility/UnitList;)I
+ invokestatic # // Method gameFramework/utility/UnitList.incrementModCount:(LgameFramework/utility/UnitList;)I
```

