# TMC 中药在线交易商城

TMC 是一个基于 **Spring Boot + Vue** 的中药在线交易商城项目，包含用户端、医生端和后台管理端。项目围绕中药商品浏览、下单购买、支付状态处理、退款审核、在线咨询、资质管理和 AI 智能导购等业务场景展开。

这个项目不仅实现了基础商城功能，还重点强化了订单并发安全、订单超时取消、登录认证安全、订单分页查询优化、Redis 商品缓存、下单防重复提交和 AI 流式问答等后端能力。

---

## 项目亮点

- **并发下单防超卖**：使用 MySQL 条件更新实现库存原子扣减，避免高并发下库存扣成负数。
- **事务一致性**：下单时将扣库存和创建订单放在同一个 Spring 事务中，保证订单与库存数据一致。
- **订单超时取消**：基于 Spring Task 定时扫描超时未支付订单，在事务内完成订单取消与库存归还。
- **任务幂等控制**：取消订单时使用条件更新，避免定时任务重复执行导致库存重复归还。
- **JWT 登录态校验**：订单相关接口以后端解析出的当前用户为准，避免前端伪造 userId。
- **BCrypt 密码安全**：用户注册、登录、重置密码、修改密码均使用 BCrypt 完成加密存储和校验。
- **订单分页 N+1 优化**：将循环单查商品、用户、退款信息优化为批量查询和 Map 回填，减少 SQL 次数。
- **Redis 商品缓存**：缓存商品详情、商品分页、热销商品等热点数据，采用 Cache Aside 策略降低数据库压力。
- **Redis 防重复提交**：基于 `setIfAbsent` 实现短期幂等 key，防止用户短时间重复点击下单。
- **AI 智能导购**：基于 Spring AI 实现中药知识问答、基于关键词的商品库上下文检索、多轮会话和 SSE 流式回复。
- **AI 接口限流**：使用 Redis 按用户维度进行分钟级限流，避免 AI 接口被高频调用。
- **JMeter 测试验证**：通过 JMeter 模拟并发抢购场景，验证库存扣减逻辑未出现超卖和负库存问题。

---

## 技术栈

| 模块 | 技术 |
| --- | --- |
| 后端 | Java 17、Spring Boot 3、MyBatis-Plus、Spring Task、Spring Cache |
| 安全 | JWT、BCrypt |
| 数据库 | MySQL 8.x |
| 缓存 | Redis |
| AI | Spring AI、OpenAI Compatible API、SSE |
| 前端 | Vue 2、Vue Router、Element UI、Axios、ECharts、WangEditor |
| 测试 | JMeter |
| 构建 | Maven、npm |

---

## 功能模块

### 用户端

- 用户注册、登录、修改个人信息
- 商品首页、商品分类、商品详情
- 商品收藏、商品评论
- 创建订单、支付状态处理
- 我的订单、退款申请
- 在线咨询医生
- AI 智能导购问答

### 医生端

- 医生工作台
- 咨询回复
- 医生个人信息管理

### 管理端

- 用户管理
- 商品管理
- 商品分类管理
- 轮播图管理
- 订单管理
- 退款审核
- 评论管理
- 中药资质管理
- 数据统计看板

---

## 核心实现说明

### 1. 并发下单与库存扣减

下单时没有采用“先查库存，再在 Java 中判断，再扣库存”的方式，而是使用 MySQL 条件更新完成原子扣减：

```sql
update chinese_medicine
set store = store - #{nums},
    sales = ifnull(sales, 0) + #{nums}
where id = #{goodsId}
  and store >= #{nums}
```

只有库存充足时 SQL 才会更新成功。并发请求更新同一商品时，MySQL InnoDB 会对相关记录加行锁，避免库存被扣成负数。

### 2. 订单超时取消

订单创建后默认进入待付款状态。系统使用 Spring Task 定时扫描超过 30 分钟未支付的订单，并执行条件取消：

```text
pay_state = 0
state = 待付款
create_time < 当前时间 - 30 分钟
```

只有取消成功的订单才会归还库存，且订单取消和库存归还放在同一个事务中，保证重复执行不会重复归还库存。

### 3. 订单分页 N+1 查询优化

订单分页原始写法会对每条订单循环查询商品、用户、退款信息，容易产生 N+1 查询问题。

优化后流程：

```text
1. 分页查询订单列表
2. 收集当前页 goodsId、userId、orderId
3. 批量查询商品信息
4. 批量查询用户信息
5. 批量查询退款信息
6. 转成 Map 后回填到订单对象
```

在 `pageSize=20` 场景下，单次分页查询 SQL 次数由约 61 次降低至约 4 次。

### 4. Redis 缓存与一致性

项目使用 Redis 缓存商品详情、商品分页和热销商品等读多写少数据。

缓存策略采用 Cache Aside：

```text
查询：先查 Redis，未命中再查 MySQL，并写入 Redis。
更新：先更新 MySQL，再删除 Redis 缓存。
```

商品变更、下单扣减库存后会主动删除相关缓存，避免前端展示旧库存。

### 5. Redis 防重复提交

下单时使用 Redis 短期幂等 key 防止用户重复点击：

```text
tmc:order:submit:{userId}:{goodsId}:{nums}
```

核心操作：

```text
setIfAbsent(key, "1", 3, TimeUnit.SECONDS)
```

如果 3 秒内同一用户对同一商品和数量重复提交，后续请求会被拦截。

### 6. AI 智能导购

AI 模块基于 Spring AI 实现：

- 中药知识问答
- 基于关键词的商品库上下文检索
- 多轮会话管理
- SSE 流式回复
- Redis 用户维度限流

当前商品检索方式为关键词检索，不是向量 RAG。用户提问后，系统会从商品名称、功效、内容、营销描述等字段中检索相关商品，并将商品上下文拼接到 Prompt 中，让 AI 回答尽量基于商城真实商品信息。

---

## 项目结构

```text
TMC
├── docs/
│   └── database.sql                 # MySQL 初始化脚本和演示数据
├── picture/                         # 项目展示图片
├── springboot/                      # Spring Boot 后端
│   ├── src/main/java/com/example/springboot
│   │   ├── common/                  # 通用配置、拦截器、返回结果
│   │   ├── controller/              # 接口层
│   │   ├── entity/                  # 实体类
│   │   ├── mapper/                  # MyBatis-Plus Mapper
│   │   ├── service/                 # 业务逻辑
│   │   ├── task/                    # 定时任务
│   │   └── utils/                   # 工具类
│   └── src/main/resources
└── vue/                             # Vue 前端
    ├── src
    │   ├── router/
    │   ├── utils/
    │   └── views/
    └── package.json
```

---

## 快速启动

### 1. 环境准备

请先安装：

```text
JDK 17
Maven 3.8+
Node.js 16+
MySQL 8.x
Redis
```

默认端口：

```text
后端：http://localhost:9999
前端：http://localhost:8080
MySQL：localhost:3306
Redis：localhost:6379
```

### 2. 初始化数据库

创建并导入数据库脚本：

```sql
source docs/database.sql;
```

也可以使用 Navicat、DataGrip、MySQL Workbench 等工具导入：

```text
docs/database.sql
```

演示账号：

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 管理员 | `admin001` | `123456` |
| 医生 | `doctor01` | `123456` |
| 用户 | `user001` | `123456` |

### 3. 配置后端环境变量

项目不会提交真实密码和 AI Key。请根据本地环境配置：

```powershell
$env:SPRING_DATASOURCE_PASSWORD="your_mysql_password"
$env:AI_API_KEY="your_ai_api_key"
$env:AI_BASE_URL="your_ai_base_url"
$env:AI_MODEL="your_model_name"
```

如果你的数据库地址、用户名或 Redis 配置不是默认值，可以参考：

```text
springboot/src/main/resources/application-example.yml
```

也可以额外设置：

```powershell
$env:SPRING_DATASOURCE_URL="jdbc:mysql://localhost:3306/medicine?useSSL=false&useUnicode=true&characterEncoding=UTF-8&serverTimezone=GMT%2b8"
$env:SPRING_DATASOURCE_USERNAME="root"
$env:SPRING_REDIS_HOST="localhost"
$env:SPRING_REDIS_PORT="6379"
```

### 4. 启动后端

```powershell
cd springboot
mvn spring-boot:run
```

### 5. 启动前端

```powershell
cd vue
npm install
npm run serve
```

启动后访问：

```text
http://localhost:8080
```

---

## 测试说明

### 并发下单测试

使用 JMeter 请求下单接口，测试重点：

```text
1. 成功订单数不能超过商品库存。
2. 商品库存不能小于 0。
3. 并发请求下不会出现超卖。
```

### 订单分页优化测试

在相同数据量、相同 `pageSize` 下，对比优化前后：

```text
SQL 次数：约 61 次 → 约 4 次
Average：38 ms → 9 ms
响应时间降低约 76%
```

---

## 开源说明

本仓库用于学习、课程项目、求职项目展示。

本项目中使用的商品图片、处方示例图片及文案素材仅用于非商业学习展示，部分来源于公开网络页面，部分由 AI 生成；如相关权利人认为素材使用不当，请联系删除或替换。

公开仓库中不包含真实生产密钥。启动 AI 功能前，请自行配置模型服务的 API Key、Base URL 和 Model。

如果只体验商城基础功能，可以不配置 AI Key，但 AI 智能导购接口将无法正常调用大模型。

---

## 后续可优化方向

- 使用 MQ 延迟消息替代 Spring Task 扫描超时订单。
- 将 AI 商品检索从关键词检索升级为 Embedding + VectorStore 的向量 RAG。
- 完善缓存穿透、缓存击穿和缓存雪崩处理。
- 补充更完整的单元测试和集成测试。
- 使用 Docker Compose 一键启动 MySQL、Redis、后端和前端。

