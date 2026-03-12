# 🌾 农场游戏 - 完整开发文档

## 一、项目概述

类似QQ农场的休闲种菜游戏，安卓 App。

### 技术栈
| 层 | 技术 |
|---|---|
| 前端 | Flutter |
| 后端 | Java Spring Boot |
| 数据库 | MySQL |
| 游戏引擎 | 不使用 |

---

## 二、用户系统

### 2.1 注册/登录
- 注册：手机号 + 密码，无需验证
- 登录：手机号 + 密码
- 无忘记密码功能

### 2.2 用户属性
| 属性 | 说明 |
|---|---|
| farm_level | 农场等级 |
| farm_exp | 农场经验 |
| farm_coins | 农场金币 |
| blessing_count | 今日剩余祈福次数（每日10次，零点刷新） |

---

## 三、农场系统

### 3.1 地块
- 总共 **30块地**
- 根据农场等级逐步解锁

### 3.2 土地品质
| 品质 | 解锁条件 | 产量加成 |
|---|---|---|
| 黄土地 | 默认 | 无 |
| 黑土地 | 农场等级解锁耕地功能后，耕地1次 | +20% |
| 红土地 | 农场等级解锁后，耕地2次 | +40% |

> 注：土地品质只影响产量，不影响金色/彩色概率

---

## 四、农作物系统

### 4.1 农作物属性
| 属性 | 说明 |
|---|---|
| name | 名称 |
| level_required | 解锁所需农场等级 |
| base_mature_time | 基础成熟时间 |
| seed_cost | 种子成本（金币） |
| harvest_exp | 收获经验 |
| harvest_coins | 收获金币 |
| crop_type | 类型：平衡型 / 高经验型 / 高金币型 |

### 4.2 成熟时间档位
- 1小时 / 6小时 / 12小时 / 16小时 / 32小时

### 4.3 农作物基础数值（按成熟时间分档）

| 成熟时间 | 种子成本 | 收获金币 | 收获经验 | 净收益 | 时薪 |
|---|---|---|---|---|---|
| 1h | 15 | 30 | 20 | 15 | 15/h |
| 6h | 120 | 240 | 130 | 120 | 20/h |
| 12h | 300 | 580 | 320 | 280 | 23.3/h |
| 16h | 500 | 950 | 520 | 450 | 28.1/h |
| 32h | 1200 | 2200 | 1200 | 1000 | 31.3/h |

> 设计思路：长时作物时薪更高，奖励规划型玩家；短时作物灵活但效率低，适合频繁操作。

### 4.4 高级作物涨幅（同档位内，按解锁等级递增）

每10级解锁的新作物，数值 **+60%**：

| 解锁等级 | 成本倍数 | 收益倍数 | 示例（6h基准120成本） |
|---|---|---|---|
| Lv.1 | 1x | 1x | 成本120，收益240 |
| Lv.10 | 1.6x | 1.6x | 成本192，收益384 |
| Lv.20 | 2.5x | 2.5x | 成本300，收益600 |
| Lv.30 | 4x | 4x | 成本480，收益960 |
| Lv.40 | 6x | 6x | 成本720，收益1440 |
| Lv.50 | 10x | 10x | 成本1200，收益2400 |

### 4.5 农作物类型调整

| 类型 | 经验调整 | 金币调整 |
|---|---|---|
| 平衡型 | 基准 | 基准 |
| 高经验型 | **+40%** | -25% |
| 高金币型 | -25% | **+40%** |

### 4.6 农作物品质

| 品质 | 产量倍数 | 示例（基础100） |
|---|---|---|
| 普通 | 1x | 100 |
| 金色 | 2x | 200 |
| 彩色 | 4.5x | 450 |

### 4.7 品质概率

| 场景 | 金色概率 | 彩色概率 |
|---|---|---|
| 普通种植 | 8% | 2% |
| 祈福 | 15% | 5% |
| 风雨天气 | 25% | 10% |

> 注：概率独立计算，先判断彩色，未中再判断金色。土地品质不影响金色/彩色概率。

---

## 五、浇水系统

### 5.1 浇水规则
| 规则 | 数值 |
|---|---|
| 首次浇水（干枯状态） | 减少成熟时长的 **15%** |
| 后续浇水 | 每次减少成熟时长的 **1%** |
| 浇水冷却 | **5分钟** |

### 5.2 干枯判定
- 最后一次浇水超过 **8小时** → 作物枯死
- 任意连续8小时不浇水就会枯死
- 特殊天气（风雨、雷电）期间免浇水，不计入干枯时间

### 5.3 浇水示例
以6小时（360分钟）作物为例：
- 首次浇水：减少 360 × 15% = 54分钟
- 后续每次：减少 360 × 1% = 3.6分钟
- 理论上8小时内可浇 96 次（每5分钟一次）
- 最多额外减少：96 × 3.6 = 345.6分钟

---

## 六、天气系统

### 6.1 基本规则
- 每场天气持续 **最多8小时**
- 天气范围：**每个玩家农场独立**

### 6.2 天气类型及效果
| 天气 | 持续时间 | 效果 |
|---|---|---|
| **风雨** | 8小时 | 品质概率提升（金25%/彩10%）+ 免浇水 |
| **雷电** | 8小时 | 减少 **15%** 成熟时长 + 免浇水 |
| **暴雪** | 8小时 | 经验/金币 **+15%** |
| **干旱** | 8小时 | 经验 **+15%**，金币 **-15%** |

---

## 七、祈福系统

### 7.1 规则
- 对自己的农作物祈福，有概率提升品质
- 每天 **10次** 祈福机会
- **无冷却**，用完即止
- 每日 **零点刷新**

### 7.2 祈福概率
| 目标品质 | 概率 |
|---|---|
| 金色 | 15% |
| 彩色 | 5% |

> 祈福只能提升品质，不能降级

---

## 八、周末活动机制 🎉

### 8.1 规则
| 规则 | 说明 |
|---|---|
| 生效时间 | **周六 00:00 ~ 周日 23:59:59** |
| 生效作物 | **高金币型**农作物 |
| 效果 | 收获金币 **×2** |
| 叠加 | 可与天气加成、土地加成叠加 |

### 8.2 周末叠加收益示例

**最佳情况：周末 + 红土地 + 暴雪 + 彩色品质 + 高金币型**
```
最终金币 = 基础金币 × 1.4(高金币型) × 4.5(彩色) × 1.4(红土地) × 1.15(暴雪) × 2(周末)
         = 基础 × 20.286
```

---

## 九、社交系统

### 9.1 好友系统
- 通过搜索对方账号添加好友
- 需对方同意后成为好友

### 9.2 偷菜规则
| 规则 | 数值 |
|---|---|
| 前提条件 | 必须是好友 |
| 作物状态 | 必须已成熟 |
| 每好友每天次数 | **30次** |
| 每次偷取比例 | **10%~20%**（随机） |

---

## 十、农场等级系统

### 10.1 升级经验公式（肝版）
```
升级所需经验 = 150 × (等级 ^ 1.7)
```

### 10.2 等级成长表
| 等级 | 升级所需 | 累计经验 | 解锁内容 |
|---|---|---|---|
| 1→2 | 150 | 150 | - |
| 5 | 900 | 2,500 | 6块地、2种作物 |
| 10 | 3,000 | 12,000 | 10块地、黑土地耕地 |
| 15 | 6,500 | 35,000 | 15块地、新作物 |
| 20 | 12,000 | 75,000 | 20块地、红土地耕地 |
| 30 | 30,000 | 220,000 | 25块地 |
| 40 | 60,000 | 500,000 | 28块地 |
| 50 | 110,000 | 1,000,000 | 30块地全解锁 |

---

## 十一、完整收益公式

### 11.1 金币计算
```
最终金币 = 基础金币
         × 作物类型调整（平衡1/高经验0.75/高金币1.4）
         × 品质倍数（普通1/金色2/彩色4.5）
         × 土地加成（黄1/黑1.2/红1.4）
         × 天气加成（暴雪1.15/干旱0.85/其他1）
         × 周末加成（高金币型作物在周末×2，否则×1）
         - 被偷数量
```

### 11.2 经验计算
```
最终经验 = 基础经验
         × 作物类型调整（平衡1/高经验1.4/高金币0.75）
         × 品质倍数（普通1/金色2/彩色4.5）
         × 土地加成（黄1/黑1.2/红1.4）
         × 天气加成（暴雪1.15/干旱1.15/其他1）
```

### 11.3 成熟时间计算
```
实际成熟时间 = 基础时间
             - 首次浇水减免（基础时间 × 15%）
             - 后续浇水减免（基础时间 × 1% × 浇水次数）
             - 雷电天气减免（基础时间 × 15%）
```

---

## 十二、服务端核心逻辑

### 12.1 干枯判定（定时任务）
```
每分钟检查：
IF 当前无免浇水天气（风雨/雷电）
   AND 当前时间 - 最后浇水时间 > 8小时
   AND 状态为 growing
THEN 状态改为 withered
```

### 12.2 天气生成（定时任务）
```
每小时检查每个用户：
IF 当前无天气 AND 随机触发（概率待定）
THEN 随机生成一种天气，持续1-8小时
```

### 12.3 周末判定
```
IF 当前时间为周六00:00 ~ 周日23:59:59
   AND 作物类型为高金币型
THEN 收获金币 × 2
```

---

## 十三、数据库设计

### 13.1 用户表 (users)
```sql
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    phone VARCHAR(20) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    farm_level INT DEFAULT 1,
    farm_exp BIGINT DEFAULT 0,
    farm_coins BIGINT DEFAULT 0,
    blessing_count INT DEFAULT 10,
    blessing_reset_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

### 13.2 地块表 (plots)
```sql
CREATE TABLE plots (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    plot_index INT NOT NULL,
    unlocked BOOLEAN DEFAULT FALSE,
    soil_type VARCHAR(10) DEFAULT 'yellow',
    crop_config_id BIGINT,
    crop_quality VARCHAR(10) DEFAULT 'normal',
    planted_at TIMESTAMP NULL,
    last_watered_at TIMESTAMP NULL,
    water_count INT DEFAULT 0,
    status VARCHAR(20) DEFAULT 'empty',
    UNIQUE KEY uk_user_plot (user_id, plot_index),
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

### 13.3 农作物配置表 (crop_configs)
```sql
CREATE TABLE crop_configs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(50) NOT NULL,
    level_required INT DEFAULT 1,
    base_mature_minutes INT NOT NULL,
    seed_cost INT NOT NULL,
    harvest_exp INT NOT NULL,
    harvest_coins INT NOT NULL,
    crop_type VARCHAR(20)
);
```

### 13.4 天气表 (weather_events)
```sql
CREATE TABLE weather_events (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    weather_type VARCHAR(20) NOT NULL,
    started_at TIMESTAMP NOT NULL,
    duration_hours INT DEFAULT 8,
    FOREIGN KEY (user_id) REFERENCES users(id)
);
```

### 13.5 好友表 (friendships)
```sql
CREATE TABLE friendships (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    friend_id BIGINT NOT NULL,
    status VARCHAR(20) DEFAULT 'pending',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_friendship (user_id, friend_id),
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (friend_id) REFERENCES users(id)
);
```

### 13.6 偷菜记录表 (steal_logs)
```sql
CREATE TABLE steal_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    stealer_id BIGINT NOT NULL,
    victim_id BIGINT NOT NULL,
    plot_id BIGINT NOT NULL,
    crop_name VARCHAR(50),
    amount_stolen INT,
    steal_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (stealer_id) REFERENCES users(id),
    FOREIGN KEY (victim_id) REFERENCES users(id),
    FOREIGN KEY (plot_id) REFERENCES plots(id)
);
```

### 13.7 农场等级配置表 (farm_level_configs)
```sql
CREATE TABLE farm_level_configs (
    level INT PRIMARY KEY,
    exp_required BIGINT NOT NULL,
    plots_unlocked INT,
    unlock_tillage_black BOOLEAN DEFAULT FALSE,
    unlock_tillage_red BOOLEAN DEFAULT FALSE,
    unlocked_crops TEXT
);
```

### 13.8 祈福记录表 (blessing_logs)
```sql
CREATE TABLE blessing_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    plot_id BIGINT NOT NULL,
    old_quality VARCHAR(10),
    new_quality VARCHAR(10),
    success BOOLEAN,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES users(id),
    FOREIGN KEY (plot_id) REFERENCES plots(id)
);
```

---

## 十四、核心 API 设计

### 14.1 用户模块
| 接口 | 方法 | 说明 |
|---|---|---|
| /api/auth/register | POST | 注册 |
| /api/auth/login | POST | 登录 |
| /api/user/info | GET | 获取用户信息 |

### 14.2 农场模块
| 接口 | 方法 | 说明 |
|---|---|---|
| /api/farm/plots | GET | 获取所有地块状态 |
| /api/farm/plant | POST | 种植 |
| /api/farm/water | POST | 浇水 |
| /api/farm/harvest | POST | 收获 |
| /api/farm/till | POST | 耕地（升级土地品质） |
| /api/farm/bless | POST | 祈福 |

### 14.3 天气模块
| 接口 | 方法 | 说明 |
|---|---|---|
| /api/weather/current | GET | 获取当前天气 |

### 14.4 社交模块
| 接口 | 方法 | 说明 |
|---|---|---|
| /api/friend/search | GET | 搜索用户 |
| /api/friend/add | POST | 添加好友 |
| /api/friend/accept | POST | 接受好友请求 |
| /api/friend/list | GET | 好友列表 |
| /api/friend/farm | GET | 查看好友农场 |
| /api/friend/steal | POST | 偷菜 |

### 14.5 商店模块
| 接口 | 方法 | 说明 |
|---|---|---|
| /api/shop/seeds | GET | 种子列表 |
| /api/shop/sell | POST | 售卖农作物 |

---

## 十五、项目结构

```
Farm/
├── backend/                    # Spring Boot 后端
│   ├── src/main/java/
│   │   └── com/farm/
│   │       ├── controller/     # API 控制器
│   │       ├── service/        # 业务逻辑
│   │       ├── repository/     # 数据访问
│   │       ├── entity/         # 实体类
│   │       ├── dto/            # 数据传输对象
│   │       ├── config/         # 配置类
│   │       └── scheduler/      # 定时任务
│   └── src/main/resources/
│       └── application.yml
│
├── frontend/                   # Flutter 前端
│   ├── lib/
│   │   ├── main.dart
│   │   ├── screens/            # 页面
│   │   ├── widgets/            # 组件
│   │   ├── models/             # 数据模型
│   │   ├── services/           # API 服务
│   │   └── utils/              # 工具类
│   └── pubspec.yaml
│
├── assets/                     # UI 资源
│   ├── crops/
│   ├── plots/
│   ├── weather/
│   ├── ui/
│   └── backgrounds/
│
├── docs/
│   └── DESIGN.md               # 本文档
│
└── README.md
```

---

## 十六、开发计划建议

### Phase 1: MVP（2-3周）
- [x] 用户注册/登录
- [x] 基础农场（种植、浇水、收获）
- [x] 农作物配置
- [x] 基础 UI

### Phase 2: 核心玩法（2周）
- [x] 土地升级系统
- [x] 农作物品质系统（普通/金色/彩色）
- [x] 祈福功能
- [x] 天气系统
- [x] 周末金币翻倍活动

### Phase 3: 社交（2周）
- [x] 好友系统
- [x] 偷菜功能
- [x] 好友农场访问

### Phase 4: 打磨（1-2周）
- [ ] UI 美化
- [ ] 动画效果
- [ ] 推送通知
- [ ] 测试优化

---

## 十七、注意事项

1. **服务端权威时间**：所有时间计算在服务端完成，不信任客户端
2. **并发控制**：收获、偷菜等操作需要加锁防止重复
3. **幂等设计**：API 需要防重复提交
4. **配置化**：农作物、等级、概率等数值走配置表，不硬编码
5. **日志记录**：关键操作（收获、偷菜、祈福）需要记录日志
6. **周末判定**：使用服务器时区（Asia/Shanghai UTC+8），周六00:00 ~ 周日23:59:59

---

*文档版本：v2.1*
*最后更新：2026-03-12*
