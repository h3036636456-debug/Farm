# 农场游戏

类似QQ农场的休闲种菜游戏，安卓 App。

## 技术栈

| 层 | 技术 | 版本 |
|---|---|---|
| 前端 | Flutter | >= 2.19 |
| 后端 | Java Spring Boot | 2.7.18 |
| 数据库 | MySQL | 8.x |
| 认证 | JWT (jjwt 0.11.5) | - |
| 安全 | Spring Security + BCrypt | - |

## 项目结构

```
Farm/
├── backend/                          # Spring Boot 后端
│   ├── pom.xml
│   └── src/main/java/com/farm/
│       ├── FarmApplication.java      # 启动入口
│       ├── config/                   # 配置层（7个文件）
│       │   ├── SecurityConfig        #   JWT + Spring Security 配置
│       │   ├── JwtUtil               #   JWT 令牌工具
│       │   ├── JwtAuthenticationFilter #  请求拦截认证
│       │   ├── WebConfig             #   CORS 跨域
│       │   ├── SchedulerConfig       #   @EnableScheduling
│       │   ├── GlobalExceptionHandler #  全局异常 -> ApiResponse
│       │   └── DataInitializer       #   启动时自动初始化30种作物+50级配置
│       ├── controller/               # 控制器层（6个，18个API端点）
│       │   ├── AuthController        #   注册/登录
│       │   ├── UserController        #   用户信息
│       │   ├── FarmController        #   地块/种植/浇水/收获/耕地/祈福
│       │   ├── WeatherController     #   当前天气
│       │   ├── FriendController      #   好友/偷菜
│       │   └── ShopController        #   商店种子/售卖
│       ├── service/                  # 业务逻辑层（7个）
│       │   ├── AuthService           #   注册登录 + BCrypt哈希
│       │   ├── UserService           #   经验/升级/祈福次数重置
│       │   ├── FarmService           #   核心农场逻辑（完整收益公式）
│       │   ├── WeatherService        #   天气查询 + 各类乘数
│       │   ├── FriendService         #   好友增删查
│       │   ├── StealService          #   偷菜（好友校验/次数限制/随机比例）
│       │   └── ShopService           #   种子列表（按等级过滤）
│       ├── dto/                      # 数据传输对象（16个）
│       ├── entity/                   # JPA 实体（8个）
│       ├── entity/enums/             # 枚举（6个）
│       ├── entity/converter/         # 枚举转换器（6个）
│       ├── repository/               # 数据访问（8个）
│       └── scheduler/                # 定时任务（2个）
│           ├── WitherScheduler       #   每分钟：干枯判定
│           └── WeatherScheduler      #   每小时：随机天气
│
├── frontend/                         # Flutter 前端
│   ├── pubspec.yaml
│   └── lib/
│       ├── main.dart                 # 入口 + 路由 + 底部导航
│       ├── models/models.dart        # 数据模型（对应后端DTO）
│       ├── services/api_service.dart # HTTP客户端（封装全部API）
│       ├── screens/
│       │   ├── login_screen.dart     # 登录/注册页
│       │   ├── farm_screen.dart      # 农场主页（地块网格+操作）
│       │   ├── shop_screen.dart      # 种子商店
│       │   ├── friends_screen.dart   # 好友列表
│       │   └── friend_farm_screen.dart # 好友农场（偷菜）
│       ├── widgets/plot_tile.dart    # 地块格子组件
│       └── utils/constants.dart      # 常量（API地址等）
│
├── assets/                           # UI 资源 (Kenney UI Pack)
└── docs/
    ├── DESIGN.md                     # 需求设计文档
    └── IMPLEMENTATION.md             # 实现说明文档（技术细节）
```

## 快速开始

### 1. 数据库

```sql
CREATE DATABASE farm_game CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

默认连接配置见 `backend/src/main/resources/application.yml`：
- 地址：`localhost:3306/farm_game`
- 用户：`root` / 密码：`farm123`

### 2. 后端

```bash
cd backend
mvn spring-boot:run
```

启动后自动完成：
- Hibernate 自动建表（`ddl-auto: update`）
- DataInitializer 自动填充 30 种作物配置 + 50 级等级配置

后端运行在 `http://localhost:8080`

### 3. 前端

```bash
cd frontend
flutter pub get
flutter run
```

> 前端默认连接 `http://10.0.2.2:8080`（Android 模拟器映射 localhost），
> 如需修改请编辑 `frontend/lib/utils/constants.dart`

## API 总览

所有接口统一返回格式：`{ "code": 200, "message": "success", "data": ... }`

### 公开接口（无需 Token）

| 接口 | 方法 | 说明 |
|---|---|---|
| `/api/auth/register` | POST | 注册（phone + password） |
| `/api/auth/login` | POST | 登录，返回 JWT token |

### 需认证接口（Header: `Authorization: Bearer <token>`）

| 接口 | 方法 | 说明 |
|---|---|---|
| `/api/user/info` | GET | 当前用户信息 |
| `/api/farm/plots` | GET | 获取30块地块状态 |
| `/api/farm/plant` | POST | 种植（plotIndex + cropConfigId） |
| `/api/farm/water` | POST | 浇水（plotIndex） |
| `/api/farm/harvest` | POST | 收获（plotIndex） |
| `/api/farm/till` | POST | 耕地（plotIndex） |
| `/api/farm/bless` | POST | 祈福（plotIndex） |
| `/api/weather/current` | GET | 当前天气 |
| `/api/friend/search` | GET | 搜索用户（phone） |
| `/api/friend/add` | POST | 添加好友（friendId） |
| `/api/friend/accept` | POST | 接受好友（friendshipId） |
| `/api/friend/list` | GET | 好友列表（含待处理请求） |
| `/api/friend/farm` | GET | 查看好友农场（friendId） |
| `/api/friend/steal` | POST | 偷菜（friendId + plotIndex） |
| `/api/shop/seeds` | GET | 可购种子列表 |
| `/api/shop/sell` | POST | 售卖/收获（plotIndex） |

## 文档

- 需求设计文档：[docs/DESIGN.md](docs/DESIGN.md)
- 技术实现文档：[docs/IMPLEMENTATION.md](docs/IMPLEMENTATION.md)

## License

MIT
