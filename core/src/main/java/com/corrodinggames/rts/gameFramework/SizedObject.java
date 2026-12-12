package com.corrodinggames.rts.gameFramework;

import com.corrodinggames.rts.gameFramework.graphics.Texture;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.ay */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/ay.class */
public abstract class SizedObject extends PositionedObject {
    public int es;
    public int et;
    public float eu;
    public float ev;
    public boolean ew;

    public void b(Texture texture) {
        setWidthInt(texture.p);
        setHeightInt(texture.q);
        this.ew = true;
    }

    public void a(Texture texture, int i) {
        setWidthInt(texture.p / i);
        setHeightInt(texture.q);
        this.ew = false;
    }

    /* JADX INFO: renamed from: T */
    public void setWidthInt(int i) {
        this.es = i;
        this.eu = i / 2;
    }

    /* JADX INFO: renamed from: U */
    public void setHeightInt(int i) {
        this.et = i;
        this.ev = i / 2;
    }

    /* JADX INFO: renamed from: V */
    public void setWidthFloat(int i) {
        this.es = i;
        this.eu = i / 2.0f;
    }

    /* JADX INFO: renamed from: W */
    public void setHeightFloat(int i) {
        this.et = i;
        this.ev = i / 2.0f;
    }

    protected SizedObject(boolean z) {
        super(z);
    }

    @Override // com.corrodinggames.rts.gameFramework.GameObject
    /* JADX INFO: renamed from: a */
    public void remove() {
        super.remove();
    }
}
