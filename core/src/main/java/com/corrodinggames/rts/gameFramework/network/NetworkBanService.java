package com.corrodinggames.rts.gameFramework.network;

import com.corrodinggames.rts.gameFramework.GameEngine;

import java.util.Iterator;

/**
 * 封禁列表的读写与过期清理。
 *
 * <p>从 {@link NetworkEngine} 拆出的结构整理，方法体与调用顺序保持原样。
 * 锁对象仍然是 {@code NetworkEngine.banList} —— 所有访问方共用同一把锁，
 * 不能把它换成 service 实例锁。
 */
final class NetworkBanService {

    private final NetworkEngine engine;

    NetworkBanService(NetworkEngine engine) {
        this.engine = engine;
    }

    BanEntry getActiveBanForConnection(NetworkConnection networkConnection) {
        String ipAddress = networkConnection.getIpAddress();
        long jCurrentTimeMillis = System.currentTimeMillis();
        if (ipAddress == null) {
            networkConnection.logDebug("Is banned: No target");
            return null;
        }
        synchronized (this.engine.banList) {
            for (BanEntry banEntry : this.engine.banList) {
                if (ipAddress.equals(banEntry.ipAddress) && banEntry.expiryTimeMs > jCurrentTimeMillis) {
                    return banEntry;
                }
            }
            return null;
        }
    }

    boolean banConnection(NetworkConnection networkConnection, String str, int i) {
        if (networkConnection == null) {
            GameEngine.logColored("Ban failed: No connection");
            return false;
        }
        String ipAddress = networkConnection.getIpAddress();
        if (ipAddress == null) {
            networkConnection.logDebug("Ban failed: No target");
            return false;
        }
        BanEntry banEntry = new BanEntry();
        banEntry.ipAddress = networkConnection.getIpAddress();
        banEntry.expiryTimeMs = System.currentTimeMillis() + ((long) (i * 1000));
        banEntry.reason = str;
        synchronized (this.engine.banList) {
            pruneExpiredBans();
            this.engine.banList.add(banEntry);
        }
        networkConnection.logInfo("Banned " + ipAddress + " for " + i + "s");
        return true;
    }

    void clearBans() {
        synchronized (this.engine.banList) {
            this.engine.banList.clear();
        }
    }

    void pruneExpiredBans() {
        synchronized (this.engine.banList) {
            int i = 0;
            long jCurrentTimeMillis = System.currentTimeMillis();
            Iterator it = this.engine.banList.iterator();
            while (it.hasNext()) {
                i++;
                boolean z = false;
                if (((BanEntry) it.next()).expiryTimeMs < jCurrentTimeMillis) {
                    z = true;
                }
                if (i > 1000) {
                    z = true;
                }
                if (z) {
                    it.remove();
                }
            }
        }
    }
}
