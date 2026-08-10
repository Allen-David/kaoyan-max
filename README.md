# 考研辅助学习平台 (kaoyan-max)

> 一个面向考研学生的综合性学习辅助平台后端，整合**题库刷题、模拟考试、学习计划打卡、院校信息查询、经验交流社区、资料分享**六大核心模块，为考研学生提供一站式备考服务。

---

## 目录

- [一、技术栈](#一技术栈)
- [二、项目结构](#二项目结构)
- [三、环境准备与启动](#三环境准备与启动)
- [四、数据库设计](#四数据库设计)
- [五、核心架构与代码讲解](#五核心架构与代码讲解)
- [六、API 接口文档](#六api-接口文档)
- [七、接口测试方法](#七接口测试方法)
- [八、默认账号](#八默认账号)

---

## 一、技术栈

| 分类 | 技术 | 版本 | 说明 |
|------|------|------|------|
| 核心框架 | Spring Boot | 3.2.5 | 主框架 |
| 安全框架 | Spring Security | 6.x | 认证鉴权 |
| 令牌 | JWT (jjwt) | 0.12.6 | 无状态认证 |
| 持久层 | MyBatis-Plus | 3.5.7 | ORM + 分页 + 逻辑删除 |
| 数据库 | MySQL | 8.0 | 主数据库 |
| 缓存 | Redis | - | 热点缓存、排行榜、限流 |
| 文件存储 | MinIO | 8.5.11 | 资料/头像上传 |
| 接口文档 | Knife4j | 4.5.0 | Swagger 增强 |
| 构建 | Maven | - | 多模块 |
| 工具库 | Lombok / Hutool / MapStruct | - | 代码简化 |

---

## 二、项目结构

```
kaoyan-max/                          # 根项目（父 POM 统一版本管理）
├── pom.xml                          # 父 POM：依赖版本管理 + Lombok/MapStruct 编译插件
├── sql/
│   └── schema.sql                   # 数据库 DDL（27 张表）
│
├── kaoyan-common/                   # 公共模块（无业务逻辑）
│   └── src/main/java/.../common/
│       ├── result/                  # 统一响应 Result + PageResult + ResultCode
│       ├── exception/               # 全局异常处理 GlobalExceptionHandler + BizException
│       ├── annotation/              # 自定义注解 @OperationLog / @RateLimit
│       ├── aop/                     # AOP 切面：操作日志 + 接口限流
│       ├── base/                    # PageQuery 分页基类
│       ├── constant/                # 常量：RedisConstants / SecurityConstants
│       ├── context/                 # UserContext（ThreadLocal 存储当前登录用户）
│       └── util/                    # WebUtils 工具类
│
├── kaoyan-model/                    # 数据模型模块
│   └── src/main/java/.../model/
│       ├── base/                    # BaseEntity（id + createTime + updateTime + deleted）
│       ├── entity/                  # 27 个实体类（对应数据库表）
│       ├── dto/                     # 请求 DTO（LoginDTO / QuestionDTO 等）
│       ├── vo/                      # 响应 VO（LoginVO / QuestionVO 等）
│       └── enums/                   # 枚举（QuestionType 题目类型）
│
├── kaoyan-api/                      # 业务共享库（Service + Mapper + 前台 Controller）
│   └── src/main/java/.../api/
│       ├── controller/              # 12 个前台 Controller（学生端接口）
│       ├── service/                 # 12 个 Service 接口 + impl 实现
│       ├── mapper/                  # 28 个 MyBatis-Plus Mapper
│       ├── security/                # Spring Security + JWT 全套配置
│       └── config/                  # 各类配置类
│
└── kaoyan-admin/                    # 启动模块 + 管理端接口
    └── src/main/
        ├── java/.../kaoyanmax/
        │   ├── KaoyanApplication.java   # 主启动类
        │   └── admin/
        │       ├── controller/          # 3 个管理端 Controller
        │       └── service/             # AdminService
        └── resources/
            ├── application.yml          # 主配置
            ├── application-dev.yml      # 开发环境
            └── application-prod.yml     # 生产环境
```

### 模块依赖关系

```
kaoyan-admin (启动模块)
    └── kaoyan-api (业务共享库)
            ├── kaoyan-model (数据模型)
            │       └── kaoyan-common (公共工具)
            └── kaoyan-common
```

> **设计说明**：`kaoyan-api` 作为业务共享库，包含 Service/Mapper/前台 Controller/安全配置，不单独启动；`kaoyan-admin` 依赖 `kaoyan-api`，是唯一的可启动模块（包含 `main` 方法），同时承担管理端 Controller 职责。

---

## 三、环境准备与启动

### 3.1 环境要求

| 软件 | 版本 | 备注 |
|------|------|------|
| JDK | 25 | JAVA_HOME 需指向 JDK 25 |
| MySQL | 8.0 | 数据库 |
| Redis | 6+ | 缓存 |
| MinIO | - | 可选，文件上传功能需要 |
| Maven | 3.8+ | 项目已内置 mvnw |

### 3.2 启动步骤

**第 1 步：初始化数据库**

```bash
# 登录 MySQL，执行 SQL 脚本
mysql -u root -p < sql/schema.sql
```

脚本会自动创建 `kaoyan_max` 数据库和 27 张表。

**第 2 步：修改配置（如需）**

编辑 `kaoyan-admin/src/main/resources/application-dev.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/kaoyan_max?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
    username: root
    password: 123456          # ← 改成你的 MySQL 密码
  data:
    redis:
      host: localhost          # ← 改成你的 Redis 地址
      port: 6379

minio:
  endpoint: http://localhost:9000
  access-key: minioadmin
  secret-key: minioadmin
  bucket: kaoyan
```

**第 3 步：编译启动**

```bash
# 方式一：Maven 直接运行
./mvnw spring-boot:run -pl kaoyan-admin

# 方式二：打包后运行 JAR
./mvnw -DskipTests package
java -jar kaoyan-admin/target/kaoyan-max.jar
```

> **JDK 要求**：项目使用 JDK 25 编译，需确保 `JAVA_HOME` 指向 JDK 25。Lombok 已升级至 1.18.46 以兼容 JDK 25。

**第 4 步：访问服务**

| 地址 | 说明 |
|------|------|
| `http://localhost:8080` | 服务地址 |
| `http://localhost:8080/doc.html` | Knife4j API 文档（可在线调试） |

---

## 四、数据库设计

### 4.1 数据库概览

- **数据库名**：`kaoyan_max`
- **字符集**：`utf8mb4`
- **表数量**：27 张
- **设计规范**：所有业务表统一包含 `id`（自增主键）、`create_time`、`update_time`、`deleted`（逻辑删除）

### 4.2 表清单

| 模块 | 表名 | 说明 |
|------|------|------|
| **用户权限** | `tb_user` | 用户表 |
| | `tb_role` | 角色表 |
| | `tb_user_role` | 用户角色关联表 |
| **题库** | `tb_subject` | 科目表 |
| | `tb_chapter` | 章节表 |
| | `tb_question` | 题目表（单选/多选/判断/简答） |
| | `tb_option` | 选项表 |
| | `tb_answer_record` | 答题记录表 |
| | `tb_wrong_question` | 错题本表 |
| | `tb_favorite_question` | 题目收藏表 |
| **模拟考试** | `tb_exam_paper` | 试卷表 |
| | `tb_exam_question` | 试卷题目关联表 |
| | `tb_exam_record` | 考试记录表 |
| | `tb_exam_answer` | 考试作答明细表 |
| **学习计划** | `tb_plan` | 学习计划表 |
| | `tb_plan_task` | 计划每日任务表 |
| | `tb_check_in` | 每日打卡表 |
| **院校** | `tb_school` | 院校表 |
| | `tb_major` | 专业表 |
| | `tb_score_line` | 历年分数线表 |
| | `tb_favorite_school` | 院校收藏表 |
| **社区** | `tb_post` | 帖子表 |
| | `tb_comment` | 评论表 |
| | `tb_post_like` | 点赞表 |
| | `tb_post_favorite` | 帖子收藏表 |
| **资料** | `tb_material` | 资料表 |
| | `tb_material_favorite` | 资料收藏表 |
| | `tb_material_comment` | 资料评论表 |

---

## 五、核心架构与代码讲解

### 5.1 统一响应结构

所有接口统一返回 `{code, message, data}` 结构：

```java
@Data
public class Result<T> implements Serializable {
    private int code;       // 状态码：200 成功，其他为错误码
    private String message; // 提示信息
    private T data;         // 业务数据
}
```

**响应码定义**（`ResultCode` 枚举）：

| 码段 | 含义 | 示例 |
|------|------|------|
| 200 | 成功 | SUCCESS |
| 400-499 | HTTP 错误 | 400 参数错误、401 未登录、403 无权限、429 限流 |
| 500 | 服务器错误 | SERVER_ERROR |
| 1xxx | 用户模块 | 1001 用户不存在、1003 密码错误 |
| 2xxx | 题库模块 | 2001 题目不存在 |
| 3xxx | 考试模块 | 3001 考试不存在 |
| 4xxx | 计划模块 | 4002 今日已打卡 |
| 5xxx | 院校模块 | 5001 院校不存在 |
| 6xxx | 社区模块 | 6001 帖子不存在 |
| 7xxx | 资料模块 | 7003 积分不足 |

### 5.2 全局异常处理

Controller 不写 `try-catch`，Service 抛出 `BizException`，由 `GlobalExceptionHandler` 统一捕获：

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    // 业务异常 → 返回业务错误码
    @ExceptionHandler(BizException.class)
    public Result<Void> handleBizException(BizException e) {
        return Result.fail(e.getCode(), e.getMessage());
    }

    // 参数校验异常 → 400
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<Void> handleValidException(MethodArgumentNotValidException e) { ... }

    // 兜底异常 → 500
    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.fail(ResultCode.SERVER_ERROR);
    }
}
```

**使用方式**：Service 中直接抛异常即可：

```java
if (user == null) {
    throw new BizException(ResultCode.USER_NOT_EXIST);
}
```

### 5.3 Spring Security + JWT 认证

#### 认证流程

```
客户端登录 → AuthController.login()
    → UserServiceImpl 校验账号密码
    → JwtUtil.generateToken() 签发 token（含 userId, username, role）
    → 返回 LoginVO { token, userId, username, role }

后续请求 → JwtAuthenticationFilter
    → 从 Header 提取 "Authorization: Bearer xxx"
    → JwtUtil.parseToken() 解析
    → 写入 SecurityContext + UserContext (ThreadLocal)
    → 请求到达 Controller
    → finally: UserContext.clear() 清理 ThreadLocal
```

#### 关键类说明

| 类 | 作用 |
|----|------|
| `SecurityConfig` | Security 配置：关闭 CSRF、无状态 Session、URL 权限规则、JWT 过滤器 |
| `JwtUtil` | JWT 签发与解析（jjwt 0.12.x） |
| `JwtAuthenticationFilter` | JWT 过滤器：解析 token → 构建认证对象 → 写入上下文 |
| `JwtAuthenticationEntryPoint` | 未登录访问受保护资源 → 返回 401 JSON |
| `JwtAccessDeniedHandler` | 权限不足 → 返回 403 JSON |
| `UserDetailsServiceImpl` | 用户认证详情加载 |
| `UserContext` | ThreadLocal 存储当前登录用户（userId, username, role） |

#### 权限规则

```java
.requestMatchers("/api/auth/**").permitAll()       // 认证接口放行
.requestMatchers("/doc.html", "/swagger-ui/**").permitAll()  // 文档放行
.requestMatchers("/api/admin/**").hasRole("ADMIN") // 管理端需 ADMIN
.anyRequest().authenticated()                       // 其他需登录
```

方法级权限（`@PreAuthorize`）：

```java
@PreAuthorize("hasRole('ADMIN')")   // 只有管理员能操作
@PostMapping
public Result<Long> add(@Valid @RequestBody QuestionDTO dto) { ... }
```

### 5.4 AOP 切面

#### 操作日志切面（`@OperationLog`）

标注在 Controller 方法上，自动记录操作人、方法、入参、耗时：

```java
@OperationLog("新增题目")
@PostMapping
public Result<Long> add(@Valid @RequestBody QuestionDTO dto) { ... }

// 日志输出：
// [操作日志] desc=新增题目 user=student(2) method=QuestionController#add args=[{...}] cost=15ms
```

#### 接口限流切面（`@RateLimit`）

基于 Redis `incr` 计数实现，支持按用户或按 IP 限流：

```java
@RateLimit(count = 10, seconds = 60, byUser = false)  // 60秒内同一IP最多10次
@PostMapping("/login")
public Result<LoginVO> login(@Valid @RequestBody LoginDTO dto) { ... }
```

### 5.5 MyBatis-Plus 配置

#### 自动填充

`BaseEntity` 定义了四个公共字段，由 `CommonMetaObjectHandler` 自动填充：

```java
@Data
public class BaseEntity {
    @TableId(type = IdType.AUTO)
    private Long id;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;          // 插入时自动填充

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;          // 插入和更新时自动填充

    @TableLogic
    @TableField(fill = FieldFill.INSERT)
    private Integer deleted;                   // 逻辑删除，插入时默认 0
}
```

#### 分页插件

```java
@Bean
public MybatisPlusInterceptor mybatisPlusInterceptor() {
    MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
    interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
    interceptor.addInnerInterceptor(new OptimisticLockerInnerInterceptor());
    return interceptor;
}
```

#### 逻辑删除

配置文件中全局开启逻辑删除，`deleteById()` 实际执行 `UPDATE SET deleted=1`：

```yaml
mybatis-plus:
  global-config:
    db-config:
      logic-delete-field: deleted
      logic-delete-value: 1
      logic-not-delete-value: 0
```

### 5.6 Redis 缓存策略

#### Cache Aside 模式（科目/章节缓存）

```java
public List<Subject> listSubjects() {
    // 1. 先查缓存
    Object cached = redisTemplate.opsForValue().get(RedisConstants.SUBJECT_LIST_KEY);
    if (cached instanceof List<?> list) {
        return (List<Subject>) list;
    }
    // 2. 缓存未命中，查数据库
    List<Subject> subjects = subjectMapper.selectList(...);
    // 3. 回写缓存
    redisTemplate.opsForValue().set(RedisConstants.SUBJECT_LIST_KEY, subjects);
    return subjects;
}
```

#### Redis ZSet 排行榜（考试排名）

交卷时写入分数到 ZSet，查询时按分数倒序取前 100 名：

```java
// 写入排行榜
stringRedisTemplate.opsForZSet().add("exam:rank:" + paperId, String.valueOf(userId), totalScore);

// 查询排行榜（倒序，取前 100）
Set<TypedTuple<String>> tuples =
    stringRedisTemplate.opsForZSet().reverseRangeWithScores(rankKey, 0, 99);
```

#### Redis Key 规划

| Key 前缀 | 用途 | TTL |
|----------|------|-----|
| `question:subject:all` | 科目列表缓存 | 永久 |
| `question:chapter:list:{id}` | 章节列表缓存 | 2 小时 |
| `exam:rank:{paperId}` | 考试排行榜 ZSet | 永久 |
| `ratelimit:{method}:{ip}` | 限流计数 | 动态（限流窗口） |

### 5.7 数据初始化

`DataInitializer` 实现 `CommandLineRunner`，启动时自动执行：

1. 创建角色：`ROLE_ADMIN`、`ROLE_STUDENT`
2. 创建默认账号：`admin/admin123`（管理员）、`student/123456`（学生）
3. 创建示例科目：政治、英语一、数学一
4. 创建示例章节和题目（单选/多选/判断各一道）

> 使用 `selectCount` 幂等检查，重复启动不会重复插入。

---

## 六、API 接口文档

### 6.1 认证模块

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| POST | `/api/auth/register` | 注册（返回 token） | 无 |
| POST | `/api/auth/login` | 登录（返回 token） | 无 |
| GET | `/api/auth/me` | 获取当前登录用户 | 登录 |

### 6.2 用户模块

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| GET | `/api/users/profile` | 个人资料 | 登录 |
| PUT | `/api/users/profile` | 修改资料 | 登录 |
| PUT | `/api/users/password` | 修改密码 | 登录 |
| POST | `/api/users/avatar` | 上传头像 | 登录 |

### 6.3 题库模块

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| GET | `/api/subjects` | 科目列表 | 登录 |
| GET | `/api/subjects/{id}/chapters` | 章节列表 | 登录 |
| GET | `/api/questions` | 分页查询题目 | 登录 |
| GET | `/api/questions/{id}` | 题目详情（含选项） | 登录 |
| POST | `/api/questions` | 新增题目 | ADMIN |
| PUT | `/api/questions/{id}` | 修改题目 | ADMIN |
| DELETE | `/api/questions/{id}` | 删除题目 | ADMIN |
| GET | `/api/practice/sequential` | 顺序刷题 | 登录 |
| GET | `/api/practice/random` | 随机刷题 | 登录 |
| POST | `/api/practice/submit` | 提交答案（返回正误+解析） | 登录 |
| GET | `/api/practice/stats` | 答题统计 | 登录 |
| GET | `/api/wrong-questions` | 错题本列表 | 登录 |
| GET | `/api/wrong-questions/practice` | 错题刷题 | 登录 |
| DELETE | `/api/wrong-questions/{id}` | 标记已掌握 | 登录 |

### 6.4 模拟考试模块

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| GET | `/api/exams` | 分页查询已发布试卷 | 登录 |
| GET | `/api/exams/{id}` | 试卷详情（含题目选项） | 登录 |
| POST | `/api/exams/{id}/start` | 开始考试 | 登录 |
| POST | `/api/exams/submit` | 交卷（自动判分） | 登录 |
| GET | `/api/exams/{id}/rank` | 考试排行榜 | 登录 |
| POST | `/api/exams` | 创建试卷 | ADMIN |
| PUT | `/api/exams/{id}/publish` | 发布试卷 | ADMIN |

### 6.5 学习计划模块

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| GET | `/api/plans` | 我的计划列表 | 登录 |
| GET | `/api/plans/{id}` | 计划详情 | 登录 |
| POST | `/api/plans` | 创建计划 | 登录 |
| PUT | `/api/plans/{id}` | 修改计划 | 登录 |
| DELETE | `/api/plans/{id}` | 删除计划 | 登录 |
| GET | `/api/plans/{id}/tasks` | 计划任务列表 | 登录 |
| PUT | `/api/plans/tasks/{taskId}/done` | 标记任务完成 | 登录 |
| POST | `/api/plans/check-in` | 每日打卡 | 登录 |
| GET | `/api/plans/stats` | 打卡统计 | 登录 |

### 6.6 院校模块

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| GET | `/api/schools` | 院校分页查询 | 登录 |
| GET | `/api/schools/{id}` | 院校详情 | 登录 |
| GET | `/api/schools/{id}/score-lines` | 历年分数线 | 登录 |
| GET | `/api/schools/compare?ids=1,2,3` | 院校对比 | 登录 |
| GET | `/api/schools/favorites` | 我的收藏 | 登录 |
| POST | `/api/schools/{id}/favorite` | 收藏院校 | 登录 |
| DELETE | `/api/schools/{id}/favorite` | 取消收藏 | 登录 |

### 6.7 社区模块

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| GET | `/api/posts` | 帖子分页（支持关键词搜索） | 登录 |
| GET | `/api/posts/{id}` | 帖子详情 | 登录 |
| POST | `/api/posts` | 发帖 | 登录 |
| PUT | `/api/posts/{id}` | 修改帖子 | 登录 |
| DELETE | `/api/posts/{id}` | 删除帖子 | 登录 |
| POST | `/api/posts/{id}/like` | 点赞帖子 | 登录 |
| POST | `/api/posts/{id}/favorite` | 收藏帖子 | 登录 |
| GET | `/api/comments/posts/{postId}` | 帖子评论列表 | 登录 |
| POST | `/api/comments` | 发表评论 | 登录 |

### 6.8 资料模块

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| GET | `/api/materials` | 资料分页查询 | 登录 |
| GET | `/api/materials/{id}` | 资料详情 | 登录 |
| POST | `/api/materials/upload` | 上传资料（multipart） | 登录 |
| GET | `/api/materials/{id}/download` | 下载资料 | 登录 |
| POST | `/api/materials/{id}/favorite` | 收藏资料 | 登录 |
| DELETE | `/api/materials/{id}/favorite` | 取消收藏 | 登录 |
| POST | `/api/materials/{id}/comments` | 评价资料 | 登录 |
| GET | `/api/materials/my` | 我上传的资料 | 登录 |

### 6.9 管理端模块

| 方法 | 路径 | 说明 | 鉴权 |
|------|------|------|------|
| GET | `/api/admin/stats/overview` | 平台数据概览 | ADMIN |
| GET | `/api/admin/users` | 用户分页 | ADMIN |
| PUT | `/api/admin/users/{id}/status` | 启用/禁用用户 | ADMIN |
| PUT | `/api/admin/materials/{id}/audit` | 审核资料 | ADMIN |

---

## 七、接口测试方法

### 方式一：Knife4j 在线调试（推荐）

1. 启动项目后访问 `http://localhost:8080/doc.html`
2. 文档分两个分组：**学生端**（`/api/**`）和 **�理端**（`/api/admin/**`）
3. 先调用 `POST /api/auth/login` 登录，复制返回的 `token`
4. 点击右上角「**Authorize**」按钮，输入 `Bearer {token}`
5. 之后所有请求会自动携带 token，可直接「调试」每个接口

### 方式二：curl 命令行

```bash
# 1. 登录获取 token
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"student","password":"123456"}'

# 返回示例：
# {"code":200,"message":"ok","data":{"token":"eyJhbG...","userId":2,"username":"student","role":"ROLE_STUDENT"}}

# 2. 携带 token 访问接口
TOKEN="eyJhbG..."   # 替换为上一步获取的 token

# 获取科目列表
curl http://localhost:8080/api/subjects -H "Authorization: Bearer $TOKEN"

# 顺序刷题
curl "http://localhost:8080/api/practice/sequential?subjectId=1&offset=0" -H "Authorization: Bearer $TOKEN"

# 提交答案
curl -X POST http://localhost:8080/api/practice/submit \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"questionId":1,"userAnswer":"2"}'

# 管理员登录
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 管理端 - 数据概览（需管理员 token）
curl http://localhost:8080/api/admin/stats/overview -H "Authorization: Bearer $ADMIN_TOKEN"
```

### 方式三：完整测试流程示例

```bash
TOKEN="你的token"

# === 题库刷题流程 ===
# 1. 查看科目
curl http://localhost:8080/api/subjects -H "Authorization: Bearer $TOKEN"

# 2. 顺序刷第一题
curl "http://localhost:8080/api/practice/sequential?subjectId=1" -H "Authorization: Bearer $TOKEN"

# 3. 提交答案（userAnswer 填正确选项的 optionId）
curl -X POST http://localhost:8080/api/practice/submit \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"questionId":1,"userAnswer":"2"}'

# 4. 查看答题统计
curl http://localhost:8080/api/practice/stats -H "Authorization: Bearer $TOKEN"

# 5. 查看错题本
curl http://localhost:8080/api/wrong-questions -H "Authorization: Bearer $TOKEN"

# === 社区发帖流程 ===
# 1. 发帖
curl -X POST http://localhost:8080/api/posts \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"考研政治复习经验","content":"马原部分要注重理解...","tags":"政治,经验"}'

# 2. 查看帖子列表
curl "http://localhost:8080/api/posts?page=1&size=10" -H "Authorization: Bearer $TOKEN"

# 3. 点赞帖子
curl -X POST http://localhost:8080/api/posts/1/like -H "Authorization: Bearer $TOKEN"

# === 学习计划流程 ===
# 1. 创建计划
curl -X POST http://localhost:8080/api/plans \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"title":"政治一轮复习","subjectId":1,"target":"完成马原+毛中特","startDate":"2026-08-08","endDate":"2026-09-08"}'

# 2. 每日打卡
curl -X POST http://localhost:8080/api/plans/check-in \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -d '{"planId":1,"studyDuration":120,"memo":"今天复习了马原第一章"}'

# 3. 查看打卡统计
curl http://localhost:8080/api/plans/stats -H "Authorization: Bearer $TOKEN"
```

---

## 八、默认账号

项目启动时 `DataInitializer` 自动创建以下账号：

| 账号 | 密码 | 角色 | 积分 | 说明 |
|------|------|------|------|------|
| `admin` | `admin123` | `ROLE_ADMIN` | 9999 | 管理员，可访问 `/api/admin/**` |
| `student` | `123456` | `ROLE_STUDENT` | 100 | 学生账号 |

同时自动初始化：
- 3 个科目：政治、英语一、数学一
- 3 个章节（政治科目下）：马克思主义基本原理、毛泽东思想和中国特色社会主义理论体系概论、中国近现代史纲要
- 3 道示例题目：单选题、多选题、判断题（含选项和解析）

---

## 附：构建验证

```bash
# 编译（跳过测试）
./mvnw -DskipTests clean compile

# 打包
./mvnw -DskipTests package
# 产物：kaoyan-admin/target/kaoyan-max.jar
```

构建结果：

```
kaoyan-max ......................................... SUCCESS
kaoyan-common ...................................... SUCCESS
kaoyan-model ....................................... SUCCESS
kaoyan-api ......................................... SUCCESS
kaoyan-admin ....................................... SUCCESS
BUILD SUCCESS
```
