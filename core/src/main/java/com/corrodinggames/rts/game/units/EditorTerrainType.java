package com.corrodinggames.rts.game.units;

/* JADX INFO: renamed from: com.corrodinggames.rts.game.units.r */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/game/units/r.class */
public enum EditorTerrainType {
    grass { // from class: com.corrodinggames.rts.game.units.r.1

        @Override // com.corrodinggames.rts.game.units.EditorTerrainType
        public String getTerrainTilesetPath() {
            return "terrain/Long Grass.tsx";
        }

        @Override // com.corrodinggames.rts.game.units.EditorTerrainType
        public String getRidgeTilesetPath() {
            return null;
        }
    },
    sea { // from class: com.corrodinggames.rts.game.units.r.2

        @Override // com.corrodinggames.rts.game.units.EditorTerrainType
        public String getTerrainTilesetPath() {
            return "terrain/Water.tsx";
        }

        @Override // com.corrodinggames.rts.game.units.EditorTerrainType
        public String getRidgeTilesetPath() {
            return null;
        }
    },
    sand { // from class: com.corrodinggames.rts.game.units.r.3

        @Override // com.corrodinggames.rts.game.units.EditorTerrainType
        public String getTerrainTilesetPath() {
            return "terrain/Sand.tsx";
        }

        @Override // com.corrodinggames.rts.game.units.EditorTerrainType
        public String getRidgeTilesetPath() {
            return "ridges/Sand Nothing - Flat.tsx";
        }
    },
    dust { // from class: com.corrodinggames.rts.game.units.r.4

        @Override // com.corrodinggames.rts.game.units.EditorTerrainType
        public String getTerrainTilesetPath() {
            return "terrain/Dust.tsx";
        }

        @Override // com.corrodinggames.rts.game.units.EditorTerrainType
        public String getRidgeTilesetPath() {
            return "ridges/Nothing Dust - Flat.tsx";
        }
    };

    public abstract String getRidgeTilesetPath();

    public abstract String getTerrainTilesetPath();
}
