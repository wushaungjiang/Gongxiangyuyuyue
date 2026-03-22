
# 高校实验室资源共享与预约管理平台 - 开发规范指南

> **作者**：deqi1
> **生成时间**：2026-03-04 15:03:23
> **项目路径**：E:\aaaruanjian\Gongxiangyuyuyue

为保证代码质量、可维护性、安全性与可扩展性，请在开发过程中严格遵循以下规范。

## 一、项目环境与配置

### 1.1 基本信息
- **工作目录**：`E:\aaaruanjian\Gongxiangyuyuyue`
- **构建工具**：Maven
- **JDK 版本**：Java 17 (环境建议 JDK 21.0.8)
- **主框架**：Spring Boot 3.2.0

### 1.2 核心依赖版本
| 依赖组件 | 版本号 | 用途说明 |
|---------|--------|----------|
| Spring Boot | 3.2.0 | 基础框架 |
| MySQL Connector | - | 数据库驱动 |
| JJWT (io.jsonwebtoken) | 0.12.3 | JWT 令牌生成与解析 |
| Hutool | 5.8.24 | Java 工具类库 |
| FastJSON2 | 2.0.43 | JSON 序列化与反序列化 |
| Apache POI | 5.2.5 | Excel 文件导入导出 |
| Lombok | - | 简化实体类代码 |

### 1.3 项目目录结构
```text
Gongxiangyuyuyue
    ├── sql                     # 数据库脚本文件
    └── src
        └── main
            ├── java
            │   └── com
            │       └── shiyanshiziyuan
            │           ├── annotation        # 自定义注解
            │           ├── common            # 公共模块
            │           │   ├── constant      # 公共常量
            │           │   ├── exception     # 全局异常定义
            │           │   └── util          # 通用工具类
            │           ├── config            # 配置类 (Security, JWT, Web等)
            │           ├── constant          # 业务常量
            │           ├── controller        # 控制层
            │           ├── dto               # 数据传输对象
            │           ├── entity            # JPA 实体类
            │           ├── filter            # 过滤器 (如 JWT 过滤器)
            │           ├── interceptor       # 拦截器
            │           ├── repository        # 数据访问层
            │           └── service           # 业务逻辑接口
            │               └── impl          # 业务逻辑实现类
            └── resources            # 配置文件 (application.yml, static等)
```

## 二、分层架构规范

| 层级        | 职责说明                         | 开发约束与注意事项                                               |
|-------------|----------------------------------|----------------------------------------------------------------|
| **Controller** | 处理 HTTP 请求与响应，定义 API 接口 | 不得直接访问数据库，必须通过 Service 层调用；统一返回格式      |
| **Service**    | 实现业务逻辑、事务管理与数据校验   | 必须通过 Repository 层访问数据库；返回 DTO 而非 Entity        |
| **Repository** | 数据库访问与持久化操作             | 继承 `JpaRepository`；使用 `@EntityGraph` 避免 N+1 查询问题     |
| **Entity**     | 映射数据库表结构                   | 不得直接返回给前端（需转换为 DTO）；包名统一为 `entity`         |

### 接口与实现分离
- 所有接口实现类需放在接口所在包下的 `impl` 子包中（例如：`service.impl`）。

## 三、安全与性能规范

### 认证与授权
- 使用 **Spring Security** + **JWT** 进行无状态认证。
- JWT 配置：Header 为 `Authorization`，Prefix 为 `Bearer`，有效期 24 小时 (86400000ms)。
- 敏感接口需配置相应的权限校验。

### 输入校验
- 使用 `@Valid` 与 JSR-303 校验注解（如 `@NotBlank`, `@Size` 等）。
  - 注意：Spring Boot 3.x 中校验注解位于 `jakarta.validation.constraints.*`。
- 禁止手动拼接 SQL 字符串，防止 SQL 注入攻击。

### 事务管理
- `@Transactional` 注解仅用于 **Service 层**方法。
- 避免在循环中频繁提交事务，影响性能。

### 数据库连接池
- 使用 **HikariCP** 作为连接池。
- 最大连接数：20，最小空闲连接：5。

## 四、代码风格规范

### 命名规范
| 类型       | 命名方式             | 示例                  |
|------------|----------------------|-----------------------|
| 类名       | UpperCamelCase       | `UserServiceImpl`     |
| 方法/变量  | lowerCamelCase       | `saveUser()`          |
| 常量       | UPPER_SNAKE_CASE     | `MAX_LOGIN_ATTEMPTS`  |

### 注释规范
- **强制要求**：所有类、方法、字段需添加 **Javadoc** 注释。
- **注释语言**：请使用**中文**进行注释说明，确保团队成员能够快速理解业务逻辑。

### 类型命名规范（阿里巴巴风格）
| 后缀 | 用途说明                     | 示例         |
|------|------------------------------|--------------|
| DTO  | 数据传输对象                 | `UserDTO`    |
| DO   | 数据库实体对象 (本项目为 Entity) | `UserDO`     |
| BO   | 业务逻辑封装对象             | `UserBO`     |
| VO   | 视图展示对象                 | `UserVO`     |
| Query| 查询参数封装对象             | `UserQuery`  |

### 实体类简化工具
- 使用 Lombok 注解替代手动编写 getter/setter/构造方法：
  - `@Data`
  - `@NoArgsConstructor`
  - `@AllArgsConstructor`

## 五、扩展性与日志规范

### 接口优先原则
- 所有业务逻辑通过接口定义（如 `UserService`），具体实现放在 `impl` 包中（如 `UserServiceImpl`）。

### 日志记录
- 使用 `@Slf4j` 注解代替 `System.out.println`。
- 日志文件位置：`logs/lab-resource.log`。
- 开发环境 SQL 日志级别设为 `DEBUG`，生产环境请调整为 `INFO` 或 `WARN`。

### 工具库使用
- 优先使用 **Hutool** 工具类库处理日期、字符串、文件等通用操作。
- JSON 处理统一使用 **FastJSON2**。

## 六、编码原则总结

| 原则       | 说明                                       |
|------------|--------------------------------------------|
| **SOLID**  | 高内聚、低耦合，增强可维护性与可扩展性     |
| **DRY**    | 避免重复代码，提高复用性                   |
| **KISS**   | 保持代码简洁易懂                           |
| **YAGNI**  | 不实现当前不需要的功能                     |
| **OWASP**  | 防范常见安全漏洞，如 SQL 注入、XSS 等      |
