# 农场游戏 - 技术实现文档

> 本文档描述后端和前端的具体实现细节，帮助理解代码中的业务逻辑。
> 需求规格见 [DESIGN.md](DESIGN.md)。

---

## 一、后端架构

### 1.1 分层结构

```
请求 → JwtAuthenticationFilter → Controller → Service → Repository → MySQL
                                      ↓
                                     DTO (请求/响应)
```

- **Controller**：接收请求、提取当前用户ID（从JWT）、调用Service、返回 `ApiResponse<T>`
- **Service**：核心业务逻辑、事务管理、数据校验
- **Repository**：Spring Data JPA 接口，自动实现 CRUD + 自定义查询

### 1.2 认证机制

采用 **JWT 无状态认证**：

1. 用户登录 → `AuthService` 验证密码（BCrypt）→ `JwtUtil` 生成 Token（有效期7天）
2. 后续请求携带 `Authorization: Bearer <token>`
3. `JwtAuthenticationFilter` 拦截每个请求，验证 Token，将 userId 存入 SecurityContext
4. Controller 通过 `Authentication.getPrincipal()` 获取当前用户ID

公开路径：`/api/auth/**` 无需认证，其余所有路径需要有效 Token。

### 1.3 全局异常处理

`GlobalExceptionHandler` 捕获所有 `RuntimeException`，统一返回：

```json
{ "code": 400, "message": "具体错误信息", "data": null }
```

业务校验失败时直接 `throw new RuntimeException("错误描述")` 即可。

---

## 二、核心业务实现

### 2.1 农场地块初始化（FarmService.getPlots）

首次查询用户地块时**懒初始化**：自动创建30块地，根据用户等级决定解锁数量。

```
用户等级 → FarmLevelConfig 查询 → 确定解锁地块数 → 创建/更新地块
```

解锁地块数默认映射（当 farm_level_configs 表无数据时的兜底）：

| 等级范围 | 解锁地块 |
|---------|---------|
| 1-4 | 4 |
| 5-9 | 6 |
| 10-14 | 10 |
| 15-19 | 15 |
| 20-29 | 20 |
| 30-39 | 25 |
| 40-49 | 28 |
| 50 | 30 |

### 2.2 种植逻辑（FarmService.plant）

流程：
1. 校验地块已解锁
2. 校验地块状态为 `empty` 或 `withered`（枯萎可直接覆盖种植）
3. 校验用户等级 >= 作物解锁等级
4. 校验用户金币 >= 种子成本
5. 扣除金币
6. **随机品质判定**（先判彩色再判金色，独立两次随机）：
   - 正常：彩色 2%，金色 8%
   - 风雨天气中：彩色 10%，金色 25%
7. 设置地块：cropConfig、cropQuality、plantedAt=now、waterCount=0、status=growing

### 2.3 浇水逻辑（FarmService.water）

1. 校验地块状态为 `growing`
2. 校验冷却：上次浇水必须超过 **5分钟**
3. waterCount +1，lastWateredAt = now

浇水不直接修改成熟时间，而是在查询地块和收获时**动态计算**实际成熟时间。

### 2.4 成熟时间计算（动态计算，非存储）

```
实际成熟分钟 = 基础时间
    - (首次浇水 ? 基础时间 × 15% : 0)
    - (后续浇水次数 × 基础时间 × 1%)
    - (雷电天气激活 ? 基础时间 × 15% : 0)
最终成熟分钟 = max(1, 实际成熟分钟)
成熟时间点 = plantedAt + 实际成熟分钟
```

在 `getPlots` 时，对每个 `growing` 状态的地块，计算其成熟时间点：
- 如果 `now > 成熟时间点`，自动将状态更新为 `mature`
- 返回给前端的 `PlotResponse` 包含 `matureAt`（预计成熟时间）和 `canWater`（是否可浇水）

### 2.5 收获逻辑（FarmService.harvest）

完整收益计算公式（与 DESIGN.md 第十一章一致）：

**金币：**
```
最终金币 = 基础harvestCoins
    × 类型乘数  (balanced=1.0, high_exp=0.75, high_coins=1.4)
    × 品质乘数  (normal=1.0, golden=2.0, colorful=4.5)
    × 土地乘数  (yellow=1.0, black=1.2, red=1.4)
    × 天气乘数  (blizzard=1.15, drought=0.85, 其他=1.0)
    × 周末乘数  (周六日 且 high_coins作物 → 2.0, 否则 1.0)
    - 被偷总额  (从 steal_logs 中查询该地块自种植以来被偷的 amountStolen 总和)
```

**经验：**
```
最终经验 = 基础harvestExp
    × 类型乘数  (balanced=1.0, high_exp=1.4, high_coins=0.75)
    × 品质乘数  (同上)
    × 土地乘数  (同上)
    × 天气乘数  (blizzard=1.15, drought=1.15, 其他=1.0)
```

收获后：
1. 金币加入用户账户
2. 经验加入并**循环检查升级**（经验公式：`150 × level^1.7`）
3. 地块重置为 empty 状态

### 2.6 耕地逻辑（FarmService.till）

1. 校验地块为 `empty`（不能有作物）
2. 根据 `FarmLevelConfig` 校验用户等级是否解锁了对应耕地能力
3. 升级路线：`yellow → black`（需 unlockTillageBlack）→ `red`（需 unlockTillageRed）

### 2.7 祈福逻辑（FarmService.bless）

1. 自动检查并重置每日祈福次数（零点刷新，每日10次）
2. 校验剩余次数 > 0
3. 校验地块有作物（growing 或 mature）
4. 品质判定（只升不降）：
   - 先判 5% 彩色（如果当前非彩色）
   - 再判 15% 金色（如果当前为普通）
5. 次数 -1，记录 BlessingLog
6. 返回 `BlessResponse`（旧品质、新品质、是否成功、剩余次数）

### 2.8 天气系统

**WeatherService** 提供的乘数方法：

| 方法 | 用途 | 各天气返回值 |
|---|---|---|
| `getCoinWeatherMultiplier` | 收获金币乘数 | blizzard=1.15, drought=0.85, 其他=1.0 |
| `getExpWeatherMultiplier` | 收获经验乘数 | blizzard=1.15, drought=1.15, 其他=1.0 |
| `isThunderActive` | 成熟时间减免判定 | thunder=true, 其他=false |
| `isStormActive` | 种植品质概率提升 | storm=true, 其他=false |
| `isWaterExempt` | 免浇水判定（干枯排除） | storm/thunder=true, 其他=false |

天气激活判定：最近一条 weather_event 的 `startedAt + durationHours > now` 即为激活中。

### 2.9 偷菜逻辑（StealService.steal）

1. 校验非自己
2. 校验双方是好友（双向查询 Friendship 表）
3. 校验今日对该好友偷菜次数 < 30
4. 校验目标地块为 `mature`
5. 随机偷取比例：10% ~ 20% 的基础 harvestCoins
6. 偷取金币直接加入偷菜者账户
7. 记录 StealLog（收获时根据此表扣除被偷总额）

### 2.10 好友系统（FriendService）

- **搜索**：按手机号查找用户
- **添加**：创建 Friendship 记录，status = pending，双向检查防重复
- **接受**：只有被添加方（friend_id = 当前用户）才能接受
- **列表**：同时返回已接受好友 + 待处理的好友请求（带 `incoming=true` 标识）

---

## 三、定时任务

### 3.1 干枯判定（WitherScheduler）

- 频率：每 60 秒
- 逻辑：
  1. 查询所有 `status = growing` 的地块
  2. 排除当前有免浇水天气（storm/thunder）的用户
  3. 取 `lastWateredAt`（若为空则取 `plantedAt`）
  4. 若 `now - 上次浇水 > 8小时`，设为 `withered`

### 3.2 天气生成（WeatherScheduler）

- 频率：每 3600 秒（1小时）
- 逻辑：
  1. 遍历所有用户
  2. 如果该用户当前无激活天气，**15% 概率**触发
  3. 随机天气类型（storm/thunder/blizzard/drought 四选一）
  4. 随机持续时间 1-8 小时

---

## 四、数据初始化

`DataInitializer` 在应用启动时自动执行（仅当表为空时）：

### 4.1 作物配置（30种）

按 5 个成熟时间档 × 等级段 × 3 种类型（平衡/高经验/高金币）组合：

| 档位 | Lv.1 作物 | Lv.10 | Lv.20 | Lv.30 | Lv.40 | Lv.50 |
|---|---|---|---|---|---|---|
| **1h** | 白萝卜/胡萝卜/土豆 | 草莓 | 蘑菇 | - | - | - |
| **6h** | 白菜/菠菜/番茄 | 西瓜/辣椒/茄子 | 葡萄 | 人参 | - | - |
| **12h** | - | 黄瓜/南瓜/冬瓜 | 芒果/莲藕 | 灵芝 | 何首乌 | - |
| **16h** | - | - | 甘蔗/榴莲/菠萝 | 雪莲/火龙果 | 天山雪莲 | 万年人参 |
| **32h** | - | - | - | - | 千年灵芝 | 仙桃/龙涎草 |

数值规则：高等级作物 = 基础值 × 等级倍数（Lv10=1.6x, Lv20=2.5x, Lv30=4x, Lv40=6x, Lv50=10x）

### 4.2 等级配置（1-50级）

每级自动计算：
- `exp_required` = round(150 × level^1.7)
- `plots_unlocked` = 按等级阶梯（4/6/10/15/20/25/28/30）
- `unlock_tillage_black` = level >= 10
- `unlock_tillage_red` = level >= 20

---

## 五、前端架构

### 5.1 技术选型

- **HTTP 请求**：`http` 包
- **Token 持久化**：`shared_preferences`
- **状态管理**：各页面独立 `setState`（轻量级方案）

### 5.2 页面结构

```
SplashScreen（检查Token）
  ├─ 已登录 → HomePage（底部导航）
  │   ├── FarmScreen       农场主页
  │   ├── ShopScreen       种子商店
  │   └── FriendsScreen    好友列表
  │         └── FriendFarmScreen  好友农场（偷菜）
  └─ 未登录 → LoginScreen
```

### 5.3 ApiService（单例）

- 自动管理 JWT Token（存储到 SharedPreferences）
- 所有请求自动附带 `Authorization` Header
- 统一错误处理：后端返回 `code != 200` 时抛出 `ApiException`

### 5.4 农场主页交互

**地块网格**：6列 x 5行 = 30格，每格一个 `PlotTile` 组件

点击地块弹出 BottomSheet，根据状态显示不同操作：

| 地块状态 | 可用操作 |
|---------|---------|
| empty | 种植（选择种子）、耕地 |
| withered | 种植（覆盖枯萎作物）、耕地 |
| growing | 浇水（显示冷却状态）、祈福（显示剩余次数） |
| mature | 收获（显示金币/经验奖励） |
| locked | 提示未解锁 |

**状态栏**：顶部显示等级、经验、金币、祈福次数

**天气横幅**：有激活天气时显示类型和结束时间

---

## 六、开发进度

| Phase | 内容 | 状态 |
|---|---|---|
| Phase 1 MVP | 用户注册/登录、基础农场、作物配置、基础 UI | **已完成** |
| Phase 2 核心玩法 | 土地升级、品质系统、祈福、天气、周末活动 | **已完成** |
| Phase 3 社交 | 好友系统、偷菜、好友农场访问 | **已完成** |
| Phase 4 打磨 | UI 美化、动画效果、推送通知、测试优化 | 待开发 |

后端已通过 `mvn compile` 编译验证。

---

*文档版本：v1.0*
*最后更新：2026-03-12*
