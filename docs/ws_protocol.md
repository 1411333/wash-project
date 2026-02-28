## WebSocket 消息协议设计

本文定义《今天你洗碗》小程序的 WebSocket 消息格式、事件类型及基本时序，用于好友实时对战的房间同步。

---

## 1. 连接与通用约定

- **连接 URL（示例）**
  - `wss://your-domain.com/ws?token=JWT_TOKEN`
  - 服务端在握手阶段校验 JWT，失败则拒绝连接。
- **消息格式**
  - 所有消息使用 JSON 文本：
  - 通用顶层结构：
    - `type` (string)：事件类型。
    - `roomNo` (string, optional)：房间编号（房间相关事件必带）。
    - `payload` (object)：具体数据。
    - `ts` (number, optional)：客户端发送时间戳（毫秒）。
- **服务端鉴权**
  - WebSocket 连接建立后，服务器解析 JWT 获取 `openid`，将其与连接 `connectionId` 绑定。
  - 同一 `openid` 新连接建立时，踢掉旧连接。

---

## 2. 客户端 -> 服务端 消息类型

### 2.1 加入房间：`join_room`

用于用户通过分享链接或房间号加入房间。

```json
{
  "type": "join_room",
  "roomNo": "ABC123",
  "payload": {}
}
```

服务端行为：

- 校验房间是否存在、是否超时、人数是否已满。
- 将当前连接加入房间会话，更新房间状态。
- 向房间内其他成员广播 `room_user_joined`。

---

### 2.2 退出房间：`leave_room`

用户主动退出当前房间（不一定结束对局）。

```json
{
  "type": "leave_room",
  "roomNo": "ABC123",
  "payload": {}
}
```

服务端行为：

- 将该玩家从房间会话中移除。
- 根据业务规则：
  - 若尚未开始游戏，可将房间状态标记为 `"closed"`。
  - 若游戏中，可按“异常结束”处理，不计入对战记录。
- 广播 `room_user_left` 或 `room_closed`。

---

### 2.3 设置数字完成通知（客户端主动）：`set_secret_done`

前端在成功调用 HTTP 接口设置数字后，可通过 WS 通知对手（也可以纯后端驱动，这里为补充显式通知）。

```json
{
  "type": "set_secret_done",
  "roomNo": "ABC123",
  "payload": {}
}
```

服务端行为：

- 可选：验证当前用户在后端已完成设置数字。
- 若两位玩家均设置完成，更新房间状态为 `"playing"`，并广播 `game_ready`。

---

### 2.4 请求开始游戏：`start_game`

通常由房主在双方设置数字完成后点击“开始”触发。

```json
{
  "type": "start_game",
  "roomNo": "ABC123",
  "payload": {}
}
```

服务端行为：

- 校验当前用户是否为房主、双方数字是否设置完成。
- 设置房间状态为 `"playing"`，随机决定先手玩家，记录 `firstPlayerOpenid` 与 `currentTurnOpenid`。
- 广播 `game_started`。

---

### 2.5 提交猜测：`submit_guess`

玩家在自己的回合提交猜测数字（命中计算通过 HTTP/云函数进行，WS 只用于同步结果；也可以由 WS 直接驱动服务端逻辑，具体实现可选，这里以“HTTP + WS 推送结果”为主）。

```json
{
  "type": "submit_guess",
  "roomNo": "ABC123",
  "payload": {
    "guess": "123"
  }
}
```

服务端行为（若基于 WS 驱动）：

- 校验当前轮到该玩家、数字合法。
- 计算命中数、更新对局状态与回合记录。
- 判断是否结束：
  - 若未结束：更新 `currentTurnOpenid`，广播 `round_result`。
  - 若结束：记录结果，广播 `game_ended`。

> 若采用“HTTP 提交 + WS 推送结果”，则 `submit_guess` 可省略，由后端在 HTTP 成功处理后，通过 WS 直接发送 `round_result` 消息。

---

### 2.6 房主踢人：`kick_user`

房主在等待页中踢出某个玩家。

```json
{
  "type": "kick_user",
  "roomNo": "ABC123",
  "payload": {
    "targetOpenid": "OPENID_X"
  }
}
```

服务端行为：

- 校验发送者是否房主。
- 将 `targetOpenid` 对应连接从房间移除，必要时关闭房间。
- 通知被踢用户 `kicked`，并向房间内剩余成员广播 `room_user_kicked`。

---

### 2.7 房主解散房间：`dismiss_room`

房主在确认弹窗后解散房间。

```json
{
  "type": "dismiss_room",
  "roomNo": "ABC123",
  "payload": {}
}
```

服务端行为：

- 校验发送者是否房主。
- 标记房间状态为 `"closed"`，不计入战绩。
- 向房间内所有成员广播 `room_closed`。

---

### 2.8 心跳包：`ping`

保持连接与在线状态探测。

```json
{
  "type": "ping",
  "payload": {
    "ts": 1700000000000
  }
}
```

服务端行为：

- 更新该连接的 `lastHeartbeatAt`。
- 可按需回 `pong`。

---

## 3. 服务端 -> 客户端 消息类型

### 3.1 房间状态类

#### 3.1.1 房间加入成功：`room_joined`

发送给当前加入房间的用户。

```json
{
  "type": "room_joined",
  "roomNo": "ABC123",
  "payload": {
    "roomNo": "ABC123",
    "status": "waiting",
    "digitLength": 4,
    "ownerOpenid": "OPENID_OWNER",
    "players": [
      {
        "openid": "OPENID_OWNER",
        "nickName": "房主",
        "avatarUrl": "https://..."
      },
      {
        "openid": "OPENID_ME",
        "nickName": "我",
        "avatarUrl": "https://..."
      }
    ]
  }
}
```

---

#### 3.1.2 有用户加入：`room_user_joined`

向房间内**其他成员**广播。

```json
{
  "type": "room_user_joined",
  "roomNo": "ABC123",
  "payload": {
    "user": {
      "openid": "OPENID_NEW",
      "nickName": "某某",
      "avatarUrl": "https://..."
    }
  }
}
```

---

#### 3.1.3 有用户离开：`room_user_left`

```json
{
  "type": "room_user_left",
  "roomNo": "ABC123",
  "payload": {
    "openid": "OPENID_LEAVE"
  }
}
```

---

#### 3.1.4 被踢出房间：`kicked`

发送给被踢用户。

```json
{
  "type": "kicked",
  "roomNo": "ABC123",
  "payload": {
    "reason": "房主将你移出房间"
  }
}
```

---

#### 3.1.5 房间关闭：`room_closed`

房主解散/超时失效等。

```json
{
  "type": "room_closed",
  "roomNo": "ABC123",
  "payload": {
    "reason": "dismissed" // 或 "timeout"
  }
}
```

---

### 3.2 设置数字与开局

#### 3.2.1 玩家设置数字完成：`secret_set`

广播给房间内所有成员，提示某玩家已完成设置。

```json
{
  "type": "secret_set",
  "roomNo": "ABC123",
  "payload": {
    "openid": "OPENID_X"
  }
}
```

---

#### 3.2.2 双方设置完成，准备开始：`game_ready`

```json
{
  "type": "game_ready",
  "roomNo": "ABC123",
  "payload": {}
}
```

---

#### 3.2.3 游戏开始：`game_started`

```json
{
  "type": "game_started",
  "roomNo": "ABC123",
  "payload": {
    "firstPlayerOpenid": "OPENID_FIRST",
    "currentTurnOpenid": "OPENID_FIRST"
  }
}
```

---

### 3.3 对战回合类

#### 3.3.1 回合结果：`round_result`

每次合法猜测后，广播给房间内所有成员。

```json
{
  "type": "round_result",
  "roomNo": "ABC123",
  "payload": {
    "turn": 5,
    "playerOpenid": "OPENID_X",
    "guess": "123",
    "hitCount": 2,
    "nextTurnOpenid": "OPENID_Y",
    "isFinished": false
  }
}
```

若本次猜测使一方完全命中：

```json
{
  "type": "round_result",
  "roomNo": "ABC123",
  "payload": {
    "turn": 7,
    "playerOpenid": "OPENID_X",
    "guess": "987",
    "hitCount": 3,
    "nextTurnOpenid": null,
    "isFinished": true
  }
}
```

---

#### 3.3.2 游戏结束：`game_ended`

```json
{
  "type": "game_ended",
  "roomNo": "ABC123",
  "payload": {
    "winnerOpenid": "OPENID_WIN",
    "loserOpenid": "OPENID_LOSE",
    "winnerSecret": "123",
    "loserSecret": "456",
    "rounds": 7
  }
}
```

客户端据此展示双方真实数字、完整回合记录与胜负特效。

---

### 3.4 离线与超时

#### 3.4.1 对手离线：`opponent_offline`

当检测到对方 WebSocket 断开时通知。

```json
{
  "type": "opponent_offline",
  "roomNo": "ABC123",
  "payload": {
    "openid": "OPENID_OFFLINE"
  }
}
```

> 后端仍允许在 3 分钟内重连，逻辑上对局尚未立即结束。

---

#### 3.4.2 对手重连成功：`opponent_reconnected`

```json
{
  "type": "opponent_reconnected",
  "roomNo": "ABC123",
  "payload": {
    "openid": "OPENID_BACK"
  }
}
```

---

#### 3.4.3 异常结束（对手超时未重连 / 主动认输等）：`game_aborted`

用于提示当前局以“非正常方式”结束（不计入战绩）。

```json
{
  "type": "game_aborted",
  "roomNo": "ABC123",
  "payload": {
    "reason": "opponent_timeout" // 或 "owner_dismiss", "user_leave"
  }
}
```

---

### 3.5 心跳回应：`pong`

```json
{
  "type": "pong",
  "payload": {
    "ts": 1700000000000
  }
}
```

---

## 4. 基本时序示意

### 4.1 房间创建与加入（简化）

1. 房主通过 HTTP/云函数创建房间，拿到 `roomNo`。
2. 好友点击分享链接进入：
   - HTTP 校验房间并加入；
   - WebSocket 发送 `join_room`；
   - 服务端返回 `room_joined`，并向房主广播 `room_user_joined`。

### 4.2 设置数字与开始游戏

1. 双方在前端调用 HTTP 完成数字设置。
2. 后端更新房间状态，并通过 WS 广播 `secret_set`。
3. 双方都设置完成后，后端广播 `game_ready`。
4. 房主发送 `start_game`，后端随机先手，广播 `game_started`。

### 4.3 游戏对战流程

1. 当前轮到的玩家提交猜测（HTTP 或 `submit_guess`）；
2. 后端计算命中数，更新对局记录：
   - 若未结束：广播 `round_result`，切换 `currentTurnOpenid`。
   - 若结束：广播最终 `round_result` 与 `game_ended`。

### 4.4 离线与重连

1. 若某玩家连接断开，后端立刻向对手发送 `opponent_offline`。
2. 3 分钟内重新通过 JWT 建立连接并 join 同一房间：
   - 恢复房间状态，发送 `opponent_reconnected`。
3. 超过 3 分钟未重连：
   - 判定其弃权，对方获胜；
   - 通过 HTTP/数据库完成结果记录与统计（正常胜负），并向在线玩家发送 `game_ended` 或 `game_aborted`（根据最终定义）。

