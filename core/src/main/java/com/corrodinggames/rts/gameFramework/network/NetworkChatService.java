package com.corrodinggames.rts.gameFramework.network;

import com.corrodinggames.rts.game.PlayerTeam;
import com.corrodinggames.rts.gameFramework.GameEngine;
import com.corrodinggames.rts.gameFramework.local.Locale;

import java.io.IOException;

/**
 * 聊天/系统消息的发送、包编码与本地回显。
 *
 * <p>从 {@link NetworkEngine} 拆出的结构整理。包类型 140 的字节序
 * （writeStringUTF + writeByte(0)）与 141 的字段顺序
 * （message、前缀 3、sender、connectionId、teamId）保持不变。
 */
final class NetworkChatService {

    private final NetworkEngine engine;
    private final NetworkUiFacade uiFacade;

    NetworkChatService(NetworkEngine engine, NetworkUiFacade uiFacade) {
        this.engine = engine;
        this.uiFacade = uiFacade;
    }

    void sendSystemMessage(String str) {
        if (!this.engine.isServer) {
            this.engine.logNetwork("cannot send sendSystemMessage:" + str + ", we are not a server");
        } else if (!this.engine.networkGameActive || this.engine.singleplayerServer) {
            this.engine.logNetwork("cannot send sendSystemMessage:" + str + ", not networked");
        } else {
            GameEngine.log("sendSystemMessage:" + str);
            sendChatMessage((NetworkConnection) null, (PlayerTeam) null, (String) null, str);
        }
    }

    void sendCommandMessage(String str) {
        sendChatMessage("-qc " + str);
    }

    void sendChatInput(String str) {
        boolean z = true;
        String lowerCase = null;
        if (str != null) {
            String strTrim = str.trim();
            if ((strTrim.startsWith("-") || strTrim.startsWith(".") || strTrim.startsWith("_")) && strTrim.length() >= 2) {
                String strTrim2 = strTrim.substring(1).trim();
                int iIndexOf = strTrim2.indexOf(" ");
                if (iIndexOf == -1) {
                    iIndexOf = strTrim2.length();
                }
                lowerCase = strTrim2.substring(0, iIndexOf).toLowerCase(java.util.Locale.ENGLISH);
            }
        }
        if ("share".equals(lowerCase)) {
            z = false;
        }
        if ("t".equals(lowerCase)) {
            z = false;
        }
        if (z) {
            str = "-t " + str;
        }
        sendChatMessage(str);
    }

    void sendChatMessage(String str) {
        if (!this.engine.networkGameActive) {
            GameEngine.log("sendChatMessage: not networked:" + str);
            appendChatMessage((NetworkConnection) null, -1, (String) null, str);
        } else {
            if (this.engine.isServer) {
                sendChatMessage((NetworkConnection) null, this.engine.localPlayerTeam, this.engine.playerName, str);
                this.engine.b((NetworkConnection) null, this.engine.localPlayerTeam, this.engine.playerName, str);
                return;
            }
            try {
                GameOutputStream gameOutputStream = new GameOutputStream();
                gameOutputStream.writeStringUTF(str);
                gameOutputStream.writeByte(0);
                this.engine.sendPacketToServer(gameOutputStream.buildPacketData(140));
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
    }

    void sendChatMessage(NetworkConnection networkConnection, PlayerTeam playerTeam, String str, String str2) {
        sendChatMessageInternal(networkConnection, playerTeam, str, str2, null);
    }

    void sendChatMessageInternal(NetworkConnection networkConnection, PlayerTeam playerTeam, String str, String str2, NetworkConnection networkConnection2) {
        com.corrodinggames.rts.game.GameTeam gameTeam;
        try {
            boolean z = false;
            boolean z2 = false;
            String strN = n(str2);
            if ("t".equalsIgnoreCase(strN)) {
                if (playerTeam != null) {
                    z = true;
                    str2 = "[TEAM] " + str2.substring("-t".length());
                } else {
                    GameEngine.logColored("toOnlyTeams failed team==null");
                }
            }
            if (playerTeam != null && "surrender".equalsIgnoreCase(strN)) {
                z = true;
                str2 = "[TEAM] " + str2;
            }
            if (playerTeam != null && "i".equalsIgnoreCase(strN)) {
                z2 = true;
                str2 = "[INFO] " + str2.substring("-i".length());
            }
            if (playerTeam != null && "qc".equalsIgnoreCase(strN)) {
                z2 = true;
                str2 = "[COMMAND] " + str2.substring("-qc".length());
            }
            if (!z2 && playerTeam != null && playerTeam != this.engine.spectatorGameTeam && playerTeam != this.engine.adminGameTeam && !this.engine.callbacks.a(networkConnection, playerTeam, str2, z)) {
                z2 = true;
            }
            GameOutputStream gameOutputStream = new GameOutputStream();
            gameOutputStream.writeStringUTF(str2);
            gameOutputStream.writeByte(3);
            gameOutputStream.writeStringNullable(str);
            gameOutputStream.writeConnectionIdInt(networkConnection);
            int i = -1;
            if (playerTeam != null) {
                i = playerTeam.teamId;
            }
            gameOutputStream.writeInt(i);
            PacketData packetDataBuildPacketData = gameOutputStream.buildPacketData(141);
            if (z) {
                for (NetworkConnection networkConnection3 : this.engine.sendQueue) {
                    if (networkConnection3.allowLargeIncomingPackets && !networkConnection3.isDisconnecting && (gameTeam = networkConnection3.player) != null && gameTeam.isSameTeam(playerTeam)) {
                        networkConnection3.enqueuePacket(packetDataBuildPacketData);
                    }
                }
                PlayerTeam playerTeam2 = this.engine.localPlayerTeam;
                if (playerTeam2 != null && playerTeam2.isSameTeam(playerTeam)) {
                    appendChatMessage(networkConnection, i, str, str2);
                }
            } else if (z2) {
                GameEngine.logColored("info message:" + formatChatMessage(str, str2));
            } else {
                if (networkConnection2 != null) {
                    this.engine.sendPacketOnConnection(networkConnection2, packetDataBuildPacketData);
                } else {
                    this.engine.sendPacketToClientsIncludingRelay(packetDataBuildPacketData);
                }
                appendChatMessage(networkConnection, i, str, str2);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    static String n(String str) {
        if (str == null) {
            return null;
        }
        String strTrim = str.trim();
        if ((strTrim.startsWith("-") || strTrim.startsWith(".") || strTrim.startsWith("_")) && strTrim.length() >= 2) {
            String strTrim2 = strTrim.substring(1).trim();
            int iIndexOf = strTrim2.indexOf(" ");
            if (iIndexOf == -1) {
                iIndexOf = strTrim2.length();
            }
            return strTrim2.substring(0, iIndexOf).toLowerCase(java.util.Locale.ENGLISH);
        }
        return null;
    }

    static String formatChatMessage(String str, String str2) {
        if (str != null) {
            return str + ": " + str2;
        }
        return str2;
    }

    void addLocalChatMessage(String str) {
        String strConvertInlineBlocks = Locale.convertInlineBlocks(str);
        this.engine.chatLog.addMessage(-1, null, strConvertInlineBlocks, null);
        this.engine.callbacks.a(-1, (String) null, strConvertInlineBlocks, (NetworkConnection) null);
        boolean z = false;
        if (this.engine.gameHasBeenStarted) {
            z = true;
        }
        if (!this.engine.networkGameActive) {
            z = true;
        }
        if (z) {
            NetworkEngine.showMessageToAll((String) null, strConvertInlineBlocks);
            return;
        }
        String strC = formatChatMessage((String) null, strConvertInlineBlocks);
        if (!GameEngine.isNonAndroidVersion) {
            this.uiFacade.addChatLog(strC);
        }
    }

    void appendChatMessage(NetworkConnection networkConnection, int i, String str, String str2) {
        if (!this.engine.networkGameActive && str2.startsWith("-i ")) {
            return;
        }
        if (!this.engine.networkGameActive && str2.startsWith("-qc ")) {
            return;
        }
        String strConvertInlineBlocks = Locale.convertInlineBlocks(str2);
        if (str != null) {
            if (strConvertInlineBlocks != null) {
                if (strConvertInlineBlocks.equals("-surrender")) {
                }
                if (this.engine.localPlayerTeam == null || i < 0 || this.engine.localPlayerTeam.teamId == i) {
                }
            }
            if (1 != 0) {
                this.engine.requestChatNotification("New Message", str + ": " + strConvertInlineBlocks);
            }
        }
        NetworkConnection networkConnection2 = null;
        if (this.engine.isServer) {
            networkConnection2 = networkConnection;
        }
        this.engine.chatLog.addMessage(i, str, strConvertInlineBlocks, networkConnection2);
        this.engine.callbacks.a(i, str, strConvertInlineBlocks, networkConnection);
        boolean z = false;
        if (this.engine.gameHasBeenStarted) {
            z = true;
        }
        if (!this.engine.networkGameActive) {
            z = true;
        }
        if (z) {
            NetworkEngine.showMessageToAll(str, strConvertInlineBlocks);
            return;
        }
        String strC = formatChatMessage(str, strConvertInlineBlocks);
        if (!GameEngine.isNonAndroidVersion) {
            this.uiFacade.addChatLog(strC);
        }
    }
}
