package com.corrodinggames.rts.gameFramework;

import com.corrodinggames.rts.game.units.custom.logicBooleans.VariableScope;

import java.io.IOException;
import java.util.concurrent.ConcurrentLinkedQueue;

/* JADX INFO: renamed from: com.corrodinggames.rts.gameFramework.bb */
/* JADX INFO: loaded from: game-lib.jar:com/corrodinggames/rts/gameFramework/bb.class */
class ReplayWriter implements Runnable {

    /* JADX INFO: renamed from: b */
    volatile int stopFrame;

    /* JADX INFO: renamed from: c */
    int stopGameTime;

    /* JADX INFO: renamed from: d */
    int commandCount;
    /* JADX INFO: renamed from: e */
    int resyncCount;

    /* JADX INFO: renamed from: f */
    int lastCommandFrame;

    /* JADX INFO: renamed from: g */
    int lastWrittenFrame;

    /* JADX INFO: renamed from: k */
    final /* synthetic */ ReplayEngine replayEngine;

    /* JADX INFO: renamed from: a */
    volatile boolean running = true;

    /* JADX INFO: renamed from: h */
    boolean stopped = false;

    /* JADX INFO: renamed from: i */
    public ConcurrentLinkedQueue commandQueue = new ConcurrentLinkedQueue();

    /* JADX INFO: renamed from: j */
    public long lastFlushTime = 0;

    ReplayWriter(ReplayEngine replayEngine) {
        this.replayEngine = replayEngine;
    }

    /* JADX INFO: renamed from: a */
    public synchronized void enqueueCommand(ReplayCommand replayCommand) {
        if (this.stopped) {
            GameEngine.log("Replay:addCommand skipped due to stopped recording");
        }
        this.commandQueue.add(replayCommand);
        this.lastCommandFrame = replayCommand.tick;
        if (replayCommand.command != null) {
            this.replayEngine.recordedCommandCount++;
        }
        if (replayCommand.resyncData != null) {
            this.replayEngine.recordedResyncCount++;
        }
        notifyAll();
    }

    /* JADX INFO: renamed from: a */
    public synchronized void stop() {
        this.running = false;
        GameEngine gameEngine = GameEngine.getInstance();
        ReplayEngine.log("stop requested at:" + gameEngine.currentTick);
        if (!this.replayEngine.P) {
            ReplayEngine.log("Replay stop: warning: active==false");
        }
        if (this.replayEngine.isReplaying) {
            ReplayEngine.log("Replay stop: warning: replaying==true");
        }
        this.stopFrame = gameEngine.currentTick;
        this.stopGameTime = gameEngine.gameTimeMillis;
        this.commandCount = this.replayEngine.recordedCommandCount;
        this.resyncCount = this.replayEngine.recordedResyncCount;
        if (this.stopFrame < this.lastCommandFrame) {
            GameEngine.log("Replay: stoppedFrame<lastCommandFrame: " + this.stopFrame + "<" + this.lastCommandFrame);
            this.stopFrame = this.lastCommandFrame;
        }
        this.lastFlushTime = 0L;
        notifyAll();
    }

    /* JADX INFO: renamed from: b */
    private synchronized void waitForCommands() {
        try {
            if (this.running) {
                wait();
            }
        } catch (InterruptedException e) {
        }
    }

    @Override // java.lang.Runnable
    public void run() {
        GameEngine.setupUncaughtExceptionHandler();
        while (this.running) {
            if (this.commandQueue.size() > 0) {
                ReplayCommand replayCommand = (ReplayCommand) this.commandQueue.remove();
                try {
                    if (replayCommand.command != null) {
                        this.replayEngine.gameOutputStream.startBlock("rc");
                        this.replayEngine.gameOutputStream.writeInt(replayCommand.tick);
                        replayCommand.command.serializeCommand(this.replayEngine.gameOutputStream);
                        this.replayEngine.gameOutputStream.endBlock("rc");
                        this.lastWrittenFrame = replayCommand.tick;
                    } else if (replayCommand.checksum != null) {
                        this.replayEngine.gameOutputStream.startBlock("cs");
                        this.replayEngine.gameOutputStream.writeInt(replayCommand.tick);
                        this.replayEngine.gameOutputStream.writeLong(replayCommand.checksum.longValue());
                        this.replayEngine.gameOutputStream.endBlock("cs");
                    } else if (replayCommand.checksumData != null) {
                        this.replayEngine.gameOutputStream.startBlock("wait");
                        this.replayEngine.gameOutputStream.writeInt(replayCommand.tick);
                        this.replayEngine.gameOutputStream.endBlock("wait");
                        this.replayEngine.gameOutputStream.startBlock("es");
                        this.replayEngine.gameOutputStream.writeInt(replayCommand.tick);
                        this.replayEngine.gameOutputStream.writeBytesWithLength(replayCommand.checksumData);
                        this.replayEngine.gameOutputStream.endBlock("es");
                    } else if (replayCommand.resyncData != null) {
                        this.replayEngine.gameOutputStream.startBlock("wait");
                        this.replayEngine.gameOutputStream.writeInt(replayCommand.tick);
                        this.replayEngine.gameOutputStream.endBlock("wait");
                        this.replayEngine.gameOutputStream.startBlock("resync");
                        this.replayEngine.gameOutputStream.writeInt(replayCommand.tick);
                        this.replayEngine.gameOutputStream.writeInt(replayCommand.resyncTick);
                        this.replayEngine.gameOutputStream.writeInt(replayCommand.resyncGameTimeMillis);
                        this.replayEngine.gameOutputStream.writeFloat(replayCommand.resyncStepRate);
                        this.replayEngine.gameOutputStream.writeFloat(replayCommand.k);
                        this.replayEngine.gameOutputStream.writeBytesWithLength(replayCommand.resyncData);
                        this.replayEngine.gameOutputStream.endBlock("resync");
                    } else if (replayCommand.chatMessage != null) {
                        this.replayEngine.gameOutputStream.startBlock("chat");
                        this.replayEngine.gameOutputStream.writeInt(replayCommand.tick);
                        this.replayEngine.gameOutputStream.writeInt(replayCommand.chatMessage.a);
                        this.replayEngine.gameOutputStream.writeStringNullable(replayCommand.chatMessage.b);
                        this.replayEngine.gameOutputStream.writeStringNullable(replayCommand.chatMessage.c);
                        this.replayEngine.gameOutputStream.endBlock("chat");
                    } else {
                        throw new RuntimeException("Unknown saved command");
                    }
                    if (this.lastFlushTime == 0 || this.lastFlushTime + 3000 < System.currentTimeMillis()) {
                        this.lastFlushTime = System.currentTimeMillis();
                        this.replayEngine.gameOutputStream.flushAllBuffers();
                    }
                } catch (IOException e) {
                    GameEngine gameEngine = GameEngine.getInstance();
                    GameEngine.log("Replay error", (Throwable) e);
                    gameEngine.gameUI.messageManager.addMessage(VariableScope.nullOrMissingString, "IO error recording replay, disabling record");
                    this.replayEngine.P = false;
                    this.stopped = true;
                    return;
                }
            }
            if (this.commandQueue.size() == 0) {
                waitForCommands();
            }
        }
        try {
            this.replayEngine.gameOutputStream.startBlock("wait");
            this.replayEngine.gameOutputStream.writeInt(this.stopFrame);
            this.replayEngine.gameOutputStream.endBlock("wait");
            this.replayEngine.gameOutputStream.startBlock("end");
            this.replayEngine.gameOutputStream.endBlock("end");
            this.replayEngine.gameOutputStream.startBlock("endReplayMetaData");
            this.replayEngine.gameOutputStream.writeByte(0);
            this.replayEngine.gameOutputStream.writeInt(this.stopFrame);
            this.replayEngine.gameOutputStream.writeInt(this.stopGameTime);
            this.replayEngine.gameOutputStream.writeInt(this.commandCount);
            this.replayEngine.gameOutputStream.writeInt(this.resyncCount);
            this.replayEngine.gameOutputStream.writeStringUTF("{frames:" + this.stopFrame + ",time:" + this.stopGameTime + ",commandCount:" + this.commandCount + ",resyncCount:" + this.resyncCount + "}");
            this.replayEngine.gameOutputStream.endBlock("endReplayMetaData");
            this.replayEngine.gameOutputStream.flushAllBuffers();
            ReplayEngine.log("Background writer stopping");
            ReplayEngine.log("Remainding commands: " + this.commandQueue.size());
            ReplayEngine.log("last command: " + this.lastCommandFrame);
            ReplayEngine.log("last command write: " + this.lastWrittenFrame);
            ReplayEngine.log("Commands issued: " + this.commandCount);
            this.stopped = true;
        } catch (IOException e2) {
            throw new RuntimeException(e2);
        }
    }
}
