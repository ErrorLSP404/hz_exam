# hz_exam（在线考试服务）

基于 Spring Boot 的在线考试后端服务，面向机构管理员与考生，覆盖题库、组卷、开考、答题、阅卷查看等完整考试流程。

## 技术栈

| 组件 | 说明 |
|------|------|
| Java 8 / Spring Boot 2.5.3 | 基础框架 |
| MyBatis-Plus + Druid | 数据访问与连接池（MySQL） |
| Spring Security + JWT | 认证与鉴权 |
| Redis / Redisson | 缓存与分布式能力 |
| RabbitMQ | 异步消息 |
| EasyExcel | 题库 / 用户等 Excel 导入导出 |
| 阿里云短信 | 验证码等短信发送 |
| GeoIP2 | IP 归属地解析 |

## 功能模块

| 模块 | 路径前缀 | 说明 |
|------|----------|------|
| 注册与机构 | `/register` | 机构/用户注册、审核、找回密码、Excel 批量注册 |
| 用户 | `/user` | 用户增删改查、冻结、改密 |
| 菜单与权限 | `/menuService` | 菜单与角色菜单 |
| 科目 | `/subject` | 科目管理 |
| 题库 | `/question` | 题目 CRUD、Excel 导入导出 |
| 试卷 | `/paper` | 组卷与试卷管理 |
| 考试 | `/exam` | 创建/编辑考试、开考停考、延时、考情总览 |
| 考生答题 | `/examinee` | 参赛列表、答题、保存/交卷、成绩查看 |
| 分组 | `/group` | 考生分组 |
| 机构 | `/institution` | 机构相关 |
| 短信 | `/sms` | 短信验证码 |

## 项目结构

```
src/main/java/net/huizhu/exam/
├── common/          # 通用配置、常量、工具、异常
├── controller/      # REST 接口（按业务分包）
├── core/            # entity / dao / service
├── excel/           # EasyExcel 实体与监听器
├── job/             # 定时任务与队列任务
├── rabbit/          # RabbitMQ 消息实体
└── security/        # Security、JWT、鉴权处理器
```

资源文件：

- `src/main/resources/application.yml` — 主配置
- `src/main/resources/mybatis/mapper/` — MyBatis XML
- `geolite2.mmdb` / `GeoLite2-City.mmdb` — GeoIP 数据库

## 环境要求

- JDK 1.8+
- Maven 3.6+
- MySQL 5.7+（库名示例：`hz_exam`）
- Redis
- RabbitMQ

## 快速开始

1. **克隆 / 打开项目**，用 IDE 导入为 Maven 工程。

2. **修改配置** `src/main/resources/application.yml`：
   - `spring.datasource.druid`：MySQL 地址、账号、密码（当前启用了 Druid 密码解密 `config.decrypt=true`）
   - `spring.redis`：Redis 主机与密码
   - `spring.rabbitmq`：RabbitMQ 连接信息
   - `sms`：阿里云 AccessKey（勿提交真实密钥到公开仓库）
   - `upload.fileUrl`：文件上传服务地址
   - `jwt.*`：JWT 密钥与白名单路径

3. **初始化数据库**：准备 MySQL 库 `hz_exam` 并导入业务表结构（若团队有独立 SQL 脚本，按脚本执行）。

4. **启动**：

```bash
# Windows
.\mvnw.cmd spring-boot:run

# 或打包后运行
.\mvnw.cmd -DskipTests package
java -jar target/exam-0.0.1-SNAPSHOT.jar
```

默认端口：`8080`（见 `server.port`）。

## 认证说明

- 登录后通过 Header 传递 Token：`Authorization: Hz-<token>`
- JWT 白名单（无需登录）默认包含：`/login/**`、`/error/**`、`/sms/`、`/register/`
- Token 默认有效期 7 天（`jwt.expiration: 604800`）

## 注意事项

- `application.yml` 中含数据库、Redis、短信等敏感配置，部署前请改为环境变量或本地未提交配置，避免泄露。
- 大文件上传上限当前配置为 `1024MB`。
- 生产 / 测试数据源在 `application.yml` 中以注释切换，请按环境核对后再启动。

## License

内部项目，仅供授权使用。
