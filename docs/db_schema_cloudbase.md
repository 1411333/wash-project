## 微信云开发数据库表结构设计

基于微信云开发 Cloudbase，采用「集合（Collection）」形式存储数据。以下为核心集合及字段设计，默认每条记录都有 `_id`, `createTime`, `updateTime` 等系统字段。

---

## 1. 集合：`users`

**用途**：存储用户基础信息、角色与统计摘要。

- `openid` (string, unique, index)
  - 微信唯一用户标识。
- `nickName` (string)
  - 昵称（从微信获取，可更新）。
- `avatarUrl` (string)
  - 头像地址。
- `role` (string)
  - 用户角色：`"user"` / `"admin"`。
- `totalMatches` (number)
  - 总对战次数（账号生命周期）。
- `totalWins` (number)
  - 总胜场。
- `totalLosses` (number)
  - 总败场。
- `aiStats` (object)
  - AI 各等级统计：
  - `easy` / `medium` / `hard`：
    - `matches` (number)
    - `wins` (number)
    - `losses` (number)
- `friendStats` (object)
  - 好友对战统计：
    - `matches` (number)
    - `wins` (number)
    - `losses` (number)

索引建议：

- 唯一索引：`openid`

---

## 2. 集合：`rooms`

**用途**：存储好友对战房间信息与当前游戏状态（不含完整回合记录）。

- `roomNo` (string, unique, index)
  - 房间编号，分享与加入时使用（可短码，如 6 位数字/字母）。
- `ownerOpenid` (string, index)
  - 房主 openid。
- `status` (string)
  - 房间状态：
    - `"waiting"`：等待玩家加入。
    - `"setting"`：双方设置数字中。
    - `"playing"`：游戏对战中。
    - `"finished"`：对局正常结束。
    - `"closed"`：房主解散或超时失效等异常结束。
- `digitLength` (number)
  - 数字位数：3 / 4 / 5。
- `players` (array<object>)
  - 最多 2 人：
    - `openid` (string)
    - `nickName` (string)
    - `avatarUrl` (string)
- `playerSecrets` (object)
  - 仅存放双方设置的数字（可视情况加密存储）：
    - `p1` / `p2`：
      - `openid` (string)
      - `secret` (string) 例如 `"012"`。
- `currentTurnOpenid` (string)
  - 当前轮到出手的玩家 openid。
- `firstPlayerOpenid` (string)
  - 本局先手玩家 openid（开局随机决定）。
- `createdAt` (timestamp)
  - 房间创建时间。
- `lastActiveAt` (timestamp, index)
  - 房间最近活跃时间（用于超时处理）。
- `settingStartAt` (timestamp, nullable)
  - 进入数字设置阶段的起始时间。
- `gameStartAt` (timestamp, nullable)
  - 游戏正式开始时间。
- `gameEndAt` (timestamp, nullable)
  - 游戏结束时间。
- `result` (object, nullable)
  - 对局结果（仅正常结束时写入）：
    - `winnerOpenid` (string)
    - `loserOpenid` (string)
    - `rounds` (number) 实际对战回合数。

索引建议：

- 唯一索引：`roomNo`
- 普通索引：`ownerOpenid`, `lastActiveAt`, `status`

---

## 3. 集合：`friend_matches`

**用途**：好友对战的历史对局记录（仅记录“正常完成”的对局，异常结束如离线、超时等不计入）。

- `roomNo` (string, index)
  - 对应房间编号。
- `digitLength` (number)
  - 数字位数。
- `players` (array<object>)
  - 两名玩家信息：
    - `openid` (string)
    - `nickName` (string)
    - `avatarUrl` (string)
- `winnerOpenid` (string)
  - 获胜方 openid。
- `loserOpenid` (string)
  - 失败方 openid。
- `rounds` (number)
  - 实际对战回合数。
- `startedAt` (timestamp)
  - 对战开始时间。
- `endedAt` (timestamp)
  - 对战结束时间。
- `moves` (array<object>)
  - 可选：完整回合记录，用于结束后展示和调试：
    - `turn` (number) 回合序号，从 1 开始。
    - `playerOpenid` (string)
    - `guess` (string) 猜测数字。
    - `hitCount` (number) 命中位数。

> 注意：根据 PRD，“对战记录页面仅展示，不可点击深入详情”。若未来无需在前端展开完整回合，可仅在后台/日志使用 `moves` 字段。

索引建议：

- 组合索引：`players.openid + startedAt`（用于查询用户对战记录）
- 索引：`winnerOpenid`, `loserOpenid`

---

## 4. 集合：`ai_matches`

**用途**：人机对战历史记录与统计。

- `userOpenid` (string, index)
  - 玩家 openid。
- `aiLevel` (string)
  - `"easy"` / `"medium"` / `"hard"`。
- `digitLength` (number)
  - 数字位数。
- `result` (string)
  - `"win"` / `"lose"`。
- `rounds` (number)
  - 实际对战回合数。
- `startedAt` (timestamp)
- `endedAt` (timestamp)
- `moves` (array<object>, optional)
  - 同 `friend_matches`，记录对战过程（可选）。

索引建议：

- 组合索引：`userOpenid + aiLevel + startedAt`

---

## 5. 集合：`stats_daily`（可选）

**用途**：按日汇总的全局统计（便于后台管理系统查看）。

- `date` (string, index)
  - 形如 `"2026-02-25"`。
- `totalMatches` (number)
  - 当日总对战次数（AI + 好友）。
- `friendMatches` (number)
  - 好友对战场次。
- `aiMatches` (object)
  - 分等级场次：
    - `easy` / `medium` / `hard`：
      - `matches` (number)
      - `userWins` (number)
      - `aiWins` (number)
- `newUsers` (number)
  - 当日新增用户数。

---

## 6. 集合：`ws_sessions`（可选）

**用途**：记录 WebSocket 连接状态与重连信息（也可以只放在内存/缓存中，本集合用于调试和异常恢复）。

- `openid` (string, index)
  - 用户标识。
- `roomNo` (string, nullable)
  - 当前所在房间编号。
- `connectionId` (string)
  - 当前 WebSocket 连接标识（取决于实现）。
- `lastHeartbeatAt` (timestamp)
  - 最近一次心跳时间。

---

## 7. JWT / 登录相关（说明）

JWT 本身可由云函数签发并在客户端本地存储，是否在数据库单独持久化由实现决定。若需要在服务端支持“手动作废某些 token”，可增加如下集合：

### 集合：`tokens_blacklist`（可选）

- `tokenId` (string, index)
  - JWT 中的 jti 或自定义标识。
- `expiredAt` (timestamp)
  - 该条黑名单记录失效时间（超过后可清理）。

---

## 8. 统计更新原则

- 只有**正常结束**的对局（非离线、非房主解散、非超时退出）才：
  - 在 `friend_matches` / `ai_matches` 中写入记录。
  - 更新 `users` 中对应的总场次与胜负统计。
- 统计为账号生命周期维度，不提供“清空战绩”入口。

