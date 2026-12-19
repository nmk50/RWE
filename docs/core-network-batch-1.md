# network 结构批次施工说明（N0–N2）

> 定位：把方案里的「第 41 批 network」从纯改名升级为结构施工单。
> 基线：`dae786c`。本文件只描述施工，不改代码。
> 前置：当前沙箱没有 JDK 25、没有原版 classes，也没有可运行的网络差分；
> 所有编译/门禁/差分结论都标注为「待环境验证」。
> 总方案见 [core-refactor-plan.md](core-refactor-plan.md)；上一批见
> [core-structural-batch-1.md](core-structural-batch-1.md)。

**涉及的主要文件**

- [NetworkEngine.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/network/NetworkEngine.java)（5,643 行 / 196 方法 / 119 字段）
- [NetworkConnection.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/network/NetworkConnection.java)
- [GameOutputStream.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/network/GameOutputStream.java) / [GameInputStream.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/network/GameInputStream.java)（各 79 个 import）
- [GameRoomSettings.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/network/GameRoomSettings.java)
- [DebugGameOutputStream.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/network/debug/DebugGameOutputStream.java)
- [DebugOutputStream.java](../core/src/main/java/com/corrodinggames/rts/gameFramework/network/DebugOutputStream.java)
- [NetRudp: ReliableSocket.java](../core/src/main/java/net/rudp/ReliableSocket.java)
- [tests/SaveRoundTrip.java](../tests/SaveRoundTrip.java)（当前唯一反射使用网络 codec 的门禁）

---

## 0. 结论先行

1. **network 的差分覆盖不足。** `MATCH` 是本地整局，不跑 socket；`HeadlessBoot` 只启动会话；
   `tests/` 没有网络用例。唯一相关的是 `SaveRoundTrip` 通过反射使用
   `GameInputStream` 读档，覆盖了 codec 的存档路径，但**不覆盖**包分片、包类型分派、
   RUDP 传输、P2P 信令/传输。
2. **现有 `NetworkSocketsTest` 不能当门禁。** 它在 `debug/test` 里，做 10,000 次
   `startServerHosting`/`disconnectNetworking` 循环后 `sleep(100000)`，没有被任何脚本调用。
3. **`NetworkEngine` 是 5,643 行、196 个方法、119 个字段的巨类，但不在 strict 清单。**
   它只在 rewritten 清单里，所以「公共方法签名不变、方法体改成一行委托」不会触发
   严格字节码失败；API 门禁只关心签名。这是本批能做结构拆分的前提。
4. **同步监视器是行为的一部分。** 移动方法时如果只搬方法体、不保留
   `synchronized`/`synchronized(obj)`，锁会从 `NetworkEngine` 实例（或 `banList`）
   变成 service 实例，属于隐式行为变化。本批必须逐方法核对。
5. **本批建议范围：N0（覆盖补齐）+ N1（纯数据/格式服务）+ N2（聊天服务）。**
   N3 反同步、N4 玩家名册、N5 包路由、N6 传输/宿主只给拆分边界，不在本轮施工。

---

## 1. 范围与依赖边

### 1.1 包与规模

| 项 | 数值 |
| --- | ---: |
| `gameFramework.network` Java 文件 | 50 |
| 代码行 | 11,050 |
| `NetworkEngine` | 5,643 行 |
| `NetworkConnection` | 447 行 |
| `MasterServerClient` | 442 行 |
| `GameOutputStream` / `GameInputStream` | 437 / 372 行 |
| `network.debug` | 1 文件 / 62 行 |
| `net.rudp` | 28 文件 / 2,997 行（vendored） |
| network 内 `GameEngine.getInstance()` | 89 处（`NetworkEngine` 62 处） |
| `NetworkEngine` 内 `synchronized` | 41 处 |
| 已进 rewritten 清单 | 8 文件 |
| 已进 strict 清单 | 1 文件（`GameModeType`） |

### 1.2 入边（谁依赖 network）

| 入边 | 规模 | 含义 |
| --- | ---: | --- |
| `GameOutputStream` | 79 个 Java import | 全局二进制写入口，存档与网络共用 |
| `GameInputStream` | 79 个 Java import | 全局二进制读入口 |
| `NetworkEngine` | 20 个 Java + 3 个 Kotlin | 应用层/UI 直接持有引擎 |
| `MasterServerClient` | 3 | 服务器列表 |
| `PasswordHandler` / `GameModeType` / `ConnectionStatus` | 2 / 2 / 2 | 少量 |
| Kotlin `io.github.rwx.*` | 7 文件 | 会话、地图 worker、P2P、UI 回调 |
| `tests/SaveRoundTrip` | 反射 1 处 | 只覆盖存档 codec |

### 1.3 出边（network 依赖谁）

| 出边 | 规模 | 备注 |
| --- | ---: | --- |
| `GameEngine` | 29 import / 62 `getInstance()` | 服务定位器，结构拆分的主要阻力 |
| `game.units` | 约 20 import | `BaseUnit`/`OrderableUnit`/`CustomUnitConfig`/`UnitType` |
| `game.PlayerTeam`/`GameTeam` | 8 / 3 | 玩家与队伍 |
| `io.github.rwx.ui` | 3 类 / 26 处调用（`NetworkEngine` 23 处） | `BattleRoomUiBridge`、`ServerListUiBridge` |
| `ui.widgets` | `MenuDialog`/`UIEvent`/`UIEventHandler` | 重连对话框直接建在 network 里 |
| `net.rudp` | 3 类 | `ConnectionAcceptor`、`NetworkEngine`、`SendWorker` |
| `steam.DisabledSteamEngine` | 2 | Steam socket 替身 |
| `file.FileHelper` | 4 | 地图/存档文件 |

**需要处理的依赖边：**

1. network → `io.github.rwx.ui`：约 25 处静态调用，先在 N1.4 收敛到一个门面。
2. network → `net.rudp`：只在 3 个类里；N7 决定是否隔离，本批不动。
3. network → `ui.widgets.MenuDialog`：重连对话框；本批不动，N1.5 再评估。
4. `GameSaver` → `network.DebugOutputStream`：存档代码依赖网络包，属于错位；
   本批只记录，不做跨包迁移（会碰 `GameOutputStream` 的包私有 hook）。

---

## 2. 子批拆分与先后顺序

```
N0 覆盖补齐（前置）
 ├─ N0.1 codec 往返差分
 ├─ N0.2 loopback 冒烟（可行性验证）
 ├─ N0.3 RUDP loopback
 └─ N0.4 P2P codec/信令纯函数
        ↓
N1 纯数据/格式服务（本轮）
 ├─ N1.0 network.debug 并入 network
 ├─ N1.1 NetworkBanService
 ├─ N1.2 NetworkAddressService
 ├─ N1.3 NetworkRoomInfoService
 └─ N1.4 NetworkUiFacade
        ↓
N2 聊天服务（本轮）
 └─ N2.1 NetworkChatService
        ↓
N3 反同步服务（下一批）
N4 玩家/队伍名册（下一批）
N5 包路由（后续）
N6 传输/服务端宿主（后续）
N7 net.rudp 隔离/排除（决策）
```

**停点：** N1 完成必须停下来跑全套门禁和人工双客户端冒烟；N2 完成再停一次。
N2 之后如果没有 N0.2 的 loopback，禁止进入 N3。

---

## 3. N0：覆盖补齐（前置）

### N0.1 codec 往返差分

**目标：** 用确定性输入覆盖 `GameOutputStream`/`GameInputStream` 的
`writeByte/Int/Float/String/Boolean`、`buildPacketData`、`PacketData`、
`SplitPacketData`、`GameRoomSettings.writeToStream/readFromStream`、
`NetworkEngine.writeGameSetup/a`。

**做法：**

1. 新增 `tests/NetworkCodecDiff.java`，全部通过反射访问（和 `SaveRoundTrip` 一样），
   这样同一份测试能在原版和重写版 classpath 下运行。
2. 启动 headless session（复用 `SaveRoundTrip` 的 `HeadlessGameSession` 启动方式）。
3. 固定种子，构造：
   - 一组基本类型写入，输出 hex；
   - `GameRoomSettings` 的 `readFromStream` version 0..4 分支；
   - `NetworkEngine.writeGameSetup` 写出的字节；
   - 若干 `PacketData`（固定 `packetType` + bytes）的分片/重组。
4. 原版/重写版各跑一次，比较 `CODEC_HASH` 与 hex；差异即失败。
5. 生成 `tests/network-codec.golden.txt`，纳入 `check.sh` 的一个新开关
   （建议 `NETWORK_CODEC=1`，默认不在 `quick` 里）。

**覆盖：** codec 基础类型、房间设置、游戏设置、包分片。
**不覆盖：** socket、RUDP、P2P、包类型分派。

### N0.2 loopback 冒烟（可行性验证）

**目标：** 在本机启动 server + client，走通
`startServerHosting` → `connectSocket`/`connectToServer` → register → chat → start。
**难点：** 一个进程一个 `GameEngine`；`NetworkEngine` 直接调
`BattleRoomUiBridge.updateUI()`，headless 下可能 NPE；`NetworkEngine` 有 4 条线程。
**建议：**

- 先做 1 个 spike：单进程 server + 单进程 client 的子进程模式，或两个 headless
  进程通过 localhost 端口通信。
- 如果 spike 超过可控范围，**不阻塞 N1**；N1 只做纯数据服务，不做 N2 聊天。
- 成功后再把 `NETWORK_LOOPBACK=1` 加入 `check.sh` 的可选阶段。

**这是本批最大的未知项；需要用户确认是否投入。**

### N0.3 RUDP loopback

**目标：** 不经过 `NetworkEngine`，直接用 `net.rudp.ReliableServerSocket` /
`ReliableSocket` 做一次字节往返，覆盖 vendored RUDP 的连接/收发/关闭。
**价值：** 如果以后要把 `net.rudp` 隔离成模块，这是唯一低成本回归。
**范围：** 只测 `net.rudp`，不测 `NetworkEngine` 集成。

### N0.4 P2P codec/信令纯函数

**目标：** `io.github.rwx.p2p.transfer.TransferProtocol`、
`FeatureMessageFramer`、`TransferAdvertisement` 的编码/解码往返。
**不测：** WebRTC、NAT 穿透、真实 P2P 连接（CI 无原生环境）。
**结论：** P2P 的差分覆盖只能做到 codec 层，传输层必须靠人工/ staging。

---

## 4. N1：纯数据/格式服务

### N1.0 `network.debug` 并入 `network`

**现状：** `network/debug/DebugGameOutputStream.java`（62 行）只被
`UnitInfoAction` 引用；上一批 S1.4 尚未执行。

**动作：**

| 文件 | 改动 |
| --- | --- |
| `network/debug/DebugGameOutputStream.java` | 移到 `network/DebugGameOutputStream.java`，改 `package` |
| `game/units/actions/UnitInfoAction.java` | import 改为 `...network.DebugGameOutputStream` |

**并入后的遗留（必须记录）：**

1. `network` 里同时有 `DebugOutputStream`（382 行，存档压缩，被 `GameSaver` 用）
   和 `DebugGameOutputStream`（62 行，包调试），名字相近、职责不同。
2. `DebugOutputStream extends GameOutputStream`，并覆盖包私有的
   `useMainStream()`；它必须留在 `network`，除非把
   `GameOutputStream/GameInputStream` 整体抽到 `serialization` 包（79 个 importer，
   不在本批）。
3. `GameSaver → network.DebugOutputStream` 是错位依赖；本批只记录，不迁移。
4. `UnitInfoAction` 在 strict 清单里；如果包移动导致方法体 DIFF，回退 N1.0，
   不改 strict 清单。

**验证：** 编译、`verify-bytecode-rewritten.sh`、`run-differential-smoke.sh`、
`headlessVerification`。

---

### N1.1 `NetworkBanService`

**范围：** `NetworkEngine` 第 368–437 行，4 个方法：

- `getActiveBanForConnection(NetworkConnection)`
- `banConnection(NetworkConnection, String, int)`
- `clearBans()`
- `pruneExpiredBans()`

**依赖：** 字段 `public ArrayList<BanEntry> banList`；4 个方法都
`synchronized (this.banList)`。

**做法：**

1. 新建 `final class NetworkBanService`（同包，package-private），持有
   `private final NetworkEngine engine`。
2. 方法体逐行搬移，`this.banList` → `engine.banList`；**保留
   `synchronized (engine.banList)`**，不要改成 `synchronized (this)`。
3. `NetworkEngine` 原 4 个方法保留 public 签名，改为一行委托。
4. `banList` 字段留在 `NetworkEngine`，不改可见性。

**行为边界：** 锁对象仍是同一个 `banList`；遍历/删除顺序不变；
`BanEntry` 的时间判断不变。

**风险：** 低。无网络差分，但有代码级锁对象一致性可审。

---

### N1.2 `NetworkAddressService`

**范围：** `NetworkEngine` 第 4470–4592 行，5 个方法：

- `getPrimaryLocalIpAddress()`
- `getLocalIpAddressSummary()`
- `getLocalIpAddressList()`
- `getHardwareAddressHash()`
- `getLocalNetworkAddresses(boolean)`

**依赖：** `NetworkInterface`、`InetAddress`、`Utility`；无字段写入。

**做法：** 同 N1.1，service 持有 engine；方法体逐行搬移；`NetworkEngine`
保留 5 个 public 委托。没有 `synchronized`，但 `getLocalNetworkAddresses`
内部可能捕获异常并返回空列表，异常文本/顺序不变。

**验证：** 编译、`headlessVerification`、人工在双网卡机器上对比一次输出
（可选，因为本机无网络差分）。

**风险：** 低。纯平台查询。

---

### N1.3 `NetworkRoomInfoService`

**范围：** `NetworkEngine` 第 595–742 行，10 个方法：

- `getFogModeDisplayName()`、`getFogModeName(int)`
- `getAiDifficultyLabel(int)`、`getAiDifficultyName(int)`
- `getStartingUnitsDisplayName()`、`getStartingUnitOptionIds()`
- `getStartingUnitsName(int)`、`getStartingCreditsDisplayName()`
- `getStartingCreditsAmount()`、`getStartingCreditsAmount(int)`
- `getSelectedMapPathDisplay()`

**依赖：** `roomSettings`、`Locale`、`GameEngine.isNonAndroidVersion`；
只读，不写状态。

**做法：** service 持有 engine；`this.roomSettings` → `engine.roomSettings`；
`NetworkEngine` 保留 public 委托。注意 `getStartingCreditsAmount(int)`
有多个分支，逐行搬移，不改分支顺序。

**验证：** `N0.1` 的 room settings codec + 编译 + `headlessVerification`；
这些方法主要被 UI 调用，建议补一个 golden 字符串快照（可选）。

**风险：** 低。纯格式化。

---

### N1.4 `NetworkUiFacade`

**目标：** 把 `network` 包对 `io.github.rwx.ui` 的 26 处静态调用收敛到 1 个类，
先降低依赖面，不做接口注入。

**范围（调用点）：**

- `NetworkEngine`：`BattleRoomUiBridge.updateUI()` 约 20 处、
  `finishActivity`、`setupGame`、`startGame`、`addMessageToChatLog`、
  `isActivityOpen`、`showPasswordDialog`，以及 `ServerListUiBridge.refreshUI()`。
- `NetworkConnection`：1 处 `BattleRoomUiBridge.updateUI()`。
- `MasterServerClient`：1 处 `ServerListUiBridge.refreshUI()`。
- `GetOwnInfoRunnable`：1 处 `ServerListUiBridge.refreshUI()`。

**做法：**

1. 新建 `final class NetworkUiFacade`（同包，package-private），提供静态方法：
   `updateBattleRoomUi()`、`refreshServerListUi()`、`finishActivity(String, String)`、
   `setupGame()`、`startGame()`、`addMessageToChatLog(String)`、
   `isActivityOpen()`、`showPasswordDialog(PasswordHandler)`。
2. 方法体只做一行转发到原 bridge。
3. 替换上述调用点；**保留原有条件判断**（例如
   `!GameEngine.isNonAndroidVersion`）在调用方，不要移进门面。
4. `MenuDialog`/`UIEvent`/`UIEventHandler`（重连对话框，约 3624–3650 行）
   **不放进本项**；它创建的是具体 UI 控件，留给 N1.5 单独评估。

**行为边界：** 静态转发，调用顺序、条件、参数完全不变；只是把
`io.github.rwx.ui` 的 import 从 4 个类收敛到 1 个类。

**收益：** network 包对 UI 的编译期依赖点从 4 个类/26 处降到 1 个类。

**风险：** 低–中。调用点机械替换，但 UI 更新顺序敏感；必须逐处保留原顺序。

**验证：** 编译、`headlessVerification`、人工进一次战斗室/断线重连。

---

## 5. N2：聊天服务

### N2.1 `NetworkChatService`

**范围：** `NetworkEngine` 第 4034–4256 行，约 10 个方法：

- `sendSystemMessage(String)`
- `sendCommandMessage(String)`
- `sendChatInput(String)`
- `sendChatMessage(String)`
- `sendChatMessage(NetworkConnection, PlayerTeam, String, String)`
- `sendChatMessageInternal(...)`
- `n(String)` / `formatChatMessage(String, String)`（静态）
- `addLocalChatMessage(String)`
- `appendChatMessage(NetworkConnection, int, String, String)`（private）

**依赖：**

- `chatLog`、`callbacks`、`localPlayerTeam`、`playerName`、`networkGameActive`、
  `gameHasBeenStarted`、`isServer`
- `sendPacketToServer(PacketData)`（包 140）
- `b(NetworkConnection, PlayerTeam, String, String)`（public boolean 重载，
  返回被忽略）
- `Locale.convertInlineBlocks`
- `NetworkUiFacade.addMessageToChatLog`（N1.4 之后）
- `GameEngine.isNonAndroidVersion`

**做法：**

1. 新建 `final class NetworkChatService`（同包，package-private），持有 engine。
2. 方法体逐行搬移；`this.chatLog` → `engine.chatLog`，
   `this.callbacks` → `engine.callbacks`；`sendPacketToServer` 等调用
   `engine.xxx`。
3. `NetworkEngine` 保留 public 方法签名，改为一行委托；private
   `appendChatMessage` 由 `NetworkEngine` 内部改为 `chatService.appendChatMessage`。
4. **包 140 的写入顺序不变**：`writeStringUTF(str)` 后 `writeByte(0)`。
5. UI 调用仍走 `NetworkUiFacade`，且保留 `!GameEngine.isNonAndroidVersion` 判断。
6. `sanitizeText` 不搬：它同时被 `NetworkConnection` 和包解析使用，留在
   `NetworkEngine` 作为静态工具。

**行为边界：**

- 聊天消息前缀（`-t`、`-qc`、`-i`、`-s`）的解析顺序不变；
- `chatLog.addMessage` → `callbacks.a(...)` → `showMessageToAll` /
  `addMessageToChatLog` 的调用顺序不变；
- `requestChatNotification` 的触发条件不变；
- 不改包类型、不改字段、不改字符串格式。

**验证：**

- `N0.1` 增加 chat 包 codec 用例（类型 140）；
- 如果 `N0.2` loopback 可用，跑一次双客户端聊天；
- 否则只能编译 + 代码审阅 + 人工双客户端冒烟，**不能声称行为已验证**。

**风险：** 中。聊天跨 UI/包/回调三条路径，且没有自动差分。

---

## 6. 本轮不做的拆分（只给边界）

| 子批 | 目标 | 为什么不在本轮 |
| --- | --- | --- |
| N3 | `NetworkDesyncService`：`resetSyncChecksumState`、`queueQuickResyncCommand`、`applyQuickResyncSave`、`x`、`updateDesyncResyncTimer`、`resetResyncTracking`、`reportDesync*` | 涉及 `synchronized` 方法、存档流、重同步状态机；没有 loopback 不能做 |
| N4 | `NetworkPlayerRosterService`：队伍排序、颜色、玩家更新、踢人、AI、team layout、胜负公告 | 20+ 方法，依赖 `PlayerTeam`/`GameTeam`/`AIController`，扇出大 |
| N5 | `NetworkPacketRouter`：`processGamePacket`（236 行）+ `sendPacket*` | 包类型分派是协议核心，必须先在 N0.1 建立包 golden |
| N6 | `NetworkTransport`/`ServerHost`：`connectToServer`、`startServerHosting`、`SocketConnector`、`ConnectionAcceptor` | 直接碰 RUDP/Steam/线程，风险最高 |
| N7 | `net.rudp` 隔离/排除 | 需要用户先确认第三方边界 |

---

## 7. 行为保持边界（全批统一）

1. **公共方法签名不变。** `NetworkEngine` 的 196 个方法中，凡是 public 的，
   继续留在 `NetworkEngine`，只把方法体改成一行委托。
2. **锁语义不变。** 原方法/代码块 `synchronized` 的对象必须保持一致：
   - `synchronized (banList)` 仍是同一个 `banList`；
   - `public synchronized` 的委托方法继续在 `NetworkEngine` 上加 `synchronized`；
   - service 内部不得额外加锁，除非原逻辑就有。
3. **线程模型不变。** 不新建线程、不改变 `connectionAcceptorThread1/2`、
   `workerThread`、`generalTimer`、`keepAliveTimer` 的创建/关闭顺序。
4. **包字节序不变。** `GameOutputStream` 的写入顺序、包类型、
   `buildPacketData` 调用点不变。
5. **UI 调用顺序不变。** `NetworkUiFacade` 只做静态转发，条件判断留在调用方。
6. **字符串/日志/异常文本不变。** 包括 `Locale.get` key、聊天前缀、重连提示。
7. **字段可见性不变。** 本批不把 public 字段改成 package-private；
   `NetworkEngine` 的 119 个字段保持原样。
8. **不碰 `GameOutputStream`/`GameInputStream` 的方法体。**
   它们是 79 个文件的公共入口，且存档门禁依赖；本批只通过门面/服务调用。

---

## 8. 对 API / strict / 账本 / 基线的影响

| 对象 | 影响 | 处理 |
| --- | --- | --- |
| `NetworkEngine` | public 签名不变；方法体变委托 | rewritten 清单保留；API 门禁 PASS |
| strict 清单 | 只有 `GameModeType`，不动 | strict DIFF 0 |
| `NetworkConnection` | 只替换 1 处 UI 调用 | rewritten 保留；API PASS |
| `MasterServerClient` / `GetOwnInfoRunnable` | 只替换 UI 调用 | 同上 |
| 新增 service 类 | package-private | 不进 API-MAP、不进 rewritten 清单 |
| `network.debug` 并入 | `DebugGameOutputStream` FQCN 变化 | `UnitInfoAction` 在 strict，需 `--all` 确认；失败则回退 |
| `DebugOutputStream` | 不动 | 记录「存档 codec 错位」为后续 topic |
| `api-baseline.txt` | 只有 FQCN 变化会触发 | `SEMANTIC=1` 降级 WARN；无 public 成员签名变化 |
| `INHERITED-SYMBOLS.md` | 只记录 `network.debug` 包迁移 | service 是新代码，不是继承符号 |
| `rewritten-files.txt` | `NetworkEngine` 路径不变；`network.debug` 文件路径不在此清单 | 不新增 package-private 服务 |
| `bytecode-strict-files.txt` | 不新增、不删除 | 保持现有 69 项 |
| `differential-smoke.golden.txt` | 不动 | network 不在此链路 |
| 新增 `network-codec.golden.txt` | N0.1 生成 | 只在 `NETWORK_CODEC=1` 阶段比较 |
| 覆盖率报告 | 新增 service 会降低「JADX 标记文件」比例，但不代表债务减少 | 报告里单列「新增 fork 代码」 |

---

## 9. 验证矩阵

| 阶段 | 编译 | API | 字节码 | codec | loopback | RUDP | headless | smoke | 人工双客户端 |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| N0.1 | 必跑 | — | — | 必跑 | — | — | 必跑 | — | — |
| N0.2 | 必跑 | — | — | — | 必跑（若可行） | — | 必跑 | — | — |
| N0.3 | 必跑 | — | — | — | — | 必跑 | — | — | — |
| N1.0 | 必跑 | 必跑 | 必跑 | — | — | — | 必跑 | 必跑 | — |
| N1.1 | 必跑 | 必跑 | — | — | — | — | 必跑 | 必跑 | — |
| N1.2 | 必跑 | 必跑 | — | — | — | — | 必跑 | 必跑 | — |
| N1.3 | 必跑 | 必跑 | — | 必跑 | — | — | 必跑 | 必跑 | — |
| N1.4 | 必跑 | 必跑 | — | — | — | — | 必跑 | 必跑 | 必跑 |
| N2.1 | 必跑 | 必跑 | — | 必跑 | 可选 | — | 必跑 | 必跑 | 必跑 |

命令：

```bash
./gradlew --no-daemon :core:compileJava :desktop:compileKotlin
SEMANTIC=1 bash scripts/verify-api-rewritten.sh
bash scripts/verify-bytecode-rewritten.sh
bash scripts/verify-bytecode-rewritten.sh --all      # N1.0 必跑
NETWORK_CODEC=1 bash scripts/check.sh                # N0.1 新增开关
./gradlew --no-daemon :desktop:headlessVerification
bash scripts/run-differential-smoke.sh
JAVA_HOME=<jdk25> GRADLE=./gradlew bash scripts/gates-all.sh full
```

**明确：** `MATCH=1` 对本批没有判据价值（网络不参与整局）；不要用
「MATCH 通过」来宣称网络行为已验证。

---

## 10. 回滚点

- N0 与 N1/N2 分开提交；N0 的 harness 可以先落地，后续服务拆分失败时保留。
- N1 每个服务一个提交（N1.0–N1.4 共 5 个）；回退只回退对应提交。
- N2 聊天一个提交；如果 codec/人工冒烟失败，回退，不回退 N1。
- N1.0 若让 `UnitInfoAction` 出现 strict 方法体 DIFF，直接回退 N1.0。
- 任何阶段都不写 `bytecode-baseline.txt` / `differential-smoke.golden.txt`；
  新增的 `network-codec.golden.txt` 只在原版/重写版都通过后记录。
- 服务抽取后若发现锁对象变化（例如 `synchronized(this)` 变成
  `synchronized(service)`），按行为回归处理，回退该服务。

---

## 11. 需要用户确认的取舍

1. **`net.rudp` 是否排除在 core 改造之外？**
   建议：排除。它是 vendored 的第三方 RUDP（28 文件/2,997 行），已经语义命名，
   重写收益低；本批不动，只在覆盖率和命名 lint 里排除。
   备选：后续拆成独立 Gradle 模块，但那会改构建与打包，不属于本批。
2. **`network.debug` 现在就并入 `network` 吗？**
   建议：并入（N1.0）。当前 `S1.4` 未执行，晚并会让两批都改
   `UnitInfoAction`。并入后 `DebugOutputStream` 与 `DebugGameOutputStream`
   名字相近，本批只记录、不改名；`GameSaver` 的错位依赖也不动。
3. **P2P/RUDP 的差分覆盖是否足够？**
   不够。现有 `NetworkSocketsTest` 不在门禁里，`MATCH` 不跑网络。
   建议先做 N0.1（codec）和 N0.3（RUDP loopback）；N0.2（NetworkEngine
   loopback）先做 spike，失败就把本轮止步于 N1，不做 N2/N3。
4. **是否接受「公共方法全部保留为委托」？**
   建议：接受。这样 API 不变、strict 不受影响；代价是 `NetworkEngine` 仍然很大，
   但方法体已经搬走，后续可以再决定是否把 public 方法迁到服务（那会是 API 变更）。
5. **UI 依赖怎么处理？**
   建议：N1.4 只做 `NetworkUiFacade` 静态收敛，不做 `NetworkUiPort` 接口注入。
   接口注入需要 app 层装配、headless 替身和 UI 调用顺序验证，放到 N1.5/N2 之后。
6. **`MenuDialog`/重连对话框是否本批处理？**
   建议：不处理。它直接创建 `ui.widgets` 控件，属于 UI 职责；需要先把
   重连流程上移到 app 层，属于独立批次。
7. **是否新增 `NETWORK_CODEC` 门禁开关？**
   建议：新增，默认不进 `quick`，在 `full` 或网络批次专用阶段跑。
8. **人工双客户端冒烟的负责人和网络环境？**
   N1.4/N2.1 需要真实 socket/UI；CI 不能替代。需要确认由谁在什么环境执行，
   以及是否接受「无自动差分、仅人工冒烟」的风险。
9. **N2 之后是否立即进入 N3？**
   建议：不。先看 N0.2 是否成功；如果 loopback 仍不可用，N3 的重同步状态机
   不应在没有行为金标的情况下拆。
10. **`GameOutputStream/GameInputStream` 是否未来抽到 `serialization` 包？**
    建议：作为独立议题。它们被 79 个文件引用，且 `DebugOutputStream` 依赖
    包私有 `useMainStream()`；本批不动，避免把网络批次变成全局序列化改造。

---

## 12. 施工检查清单

- [ ] JDK 25 可用，`./gradlew :core:compileJava :desktop:compileKotlin` 通过。
- [ ] `gates-all.sh quick` 通过，记录 API/字节码 WARN 基线。
- [ ] N0.1 `NetworkCodecDiff` 在原版/重写版输出一致，golden 已记录。
- [ ] N0.2 loopback spike 有明确结论（可行/不可行）；不可行则本轮止步 N1。
- [ ] N0.3 RUDP loopback 通过。
- [ ] N1.0 `network.debug` 合并后 `UnitInfoAction` 的 strict 检查通过。
- [ ] N1.1–N1.4 每个服务一次提交；`NetworkEngine` public 签名 diff 为 0。
- [ ] 所有 `synchronized`/`synchronized(obj)` 的锁对象未变。
- [ ] N2 聊天包类型 140 的字节序未变。
- [ ] 每阶段跑 `headlessVerification` + `run-differential-smoke.sh`。
- [ ] N1/N2 各做一次人工双客户端冒烟（建房、加入、聊天、断线重连）。
- [ ] 基线只在全部通过后按顺序更新；本批不写 `bytecode-baseline.txt`。
