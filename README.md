# ruoyi-business-platform

[English](./README_EN.md) | 中文

基于若依 Vue3 前后端分离版改造升级的企业级业务开发平台，面向真实项目交付场景，重点优化了模块拆分、第三方能力接入和二次开发效率。

## 项目定位

这个仓库不是单纯的若依原版搬运，而是在保留若依后台管理能力的基础上，进一步面向业务项目落地做了以下增强：

- 新增 `ruoyi-core` 业务核心模块，用于承载实际业务代码，降低 `ruoyi-admin` 与业务逻辑的耦合
- 对前后端若依默认标题和文案做了统一调整，方便后续快速查找替换项目名称
- 精简 `ruoyi-admin` 的职责边界，让该模块更聚焦于启动入口与接口层
- 调整初始化数据，默认提供 `admin666` 与 `admin` 两套管理员账号，便于项目交付时区分权限
- 以可插拔方式集成微信生态、阿里云 OSS、微信支付等扩展能力
- 增强代码生成器，支持父子表关系生成，更适合复杂业务场景

## 核心亮点

### 1. 微信生态集成 `ruoyi-wechat`

- 支持小程序登录，封装 `code -> openid` 认证流程
- 基于 Spring Security 实现无密码登录认证
- 提供微信消息推送与用户敏感信息获取能力
- 独立模块化设计，可按需启用

### 2. 阿里云 OSS 集成 `ruoyi-aliyun-oss`

- 支持 Web 端与小程序端上传签名
- 支持客户端直传 OSS，减轻服务端压力
- 对阿里云 OSS SDK 做了二次封装，便于项目接入
- 独立配置文件，便于区分环境

### 3. 微信支付预留能力 `ruoyi-wechat-pay`

- 预留小程序支付接入能力
- 便于后续继续扩展支付流程和回调逻辑

### 4. 代码生成器增强

- 在若依原生代码生成器基础上补充父子表关系支持
- 可生成带父子关联的 CRUD 代码
- 更适合订单、明细、关联表等复杂业务建模

### 5. 项目结构优化

- `core` 模块专门承载业务逻辑
- 启动模块和业务模块职责更清晰
- 更利于二开、维护和项目交付

## 模块说明

| 模块 | 说明 |
| --- | --- |
| `ruoyi-admin` | 后端启动入口与接口层 |
| `ruoyi-framework` | 框架核心模块 |
| `ruoyi-system` | 系统管理能力 |
| `ruoyi-common` | 公共工具与通用组件 |
| `ruoyi-core` | 业务核心模块，建议将新增业务代码放在这里 |
| `ruoyi-quartz` | 定时任务模块 |
| `ruoyi-generator` | 代码生成器模块 |
| `ruoyi-wechat` | 微信生态模块，可选 |
| `ruoyi-aliyun-oss` | 阿里云 OSS 模块，可选 |
| `ruoyi-wechat-pay` | 微信支付模块，可选 |
| `ruoyi-vue3` | Vue 3 前端工程 |
| `sql` | 初始化数据库脚本 |

## 技术栈

### 后端

- Spring Boot 2.5.15
- Spring Security 5.7.14
- MyBatis
- Druid
- JWT
- FastJson2
- PageHelper
- Quartz

### 前端

- Vue 3
- Element Plus
- Vite
- Pinia
- Axios

## 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.0+
- MySQL 5.7+
- Redis
- Node.js 14+
- Yarn

### 1. 初始化数据库

默认建议导入以下脚本：

- `sql/db.sql`
- `sql/quartz.sql`

### 2. 修改后端配置

主要检查以下配置文件：

- `ruoyi-admin/src/main/resources/application-druid.yml`
- `ruoyi-admin/src/main/resources/application-wechat.yml`
- `ruoyi-admin/src/main/resources/application-aliyun-oss.yml`
- `ruoyi-admin/src/main/resources/application-wechat-pay.yml`

注意：当前 `application.yml` 默认启用了 `druid,aliyun-oss,wechat-pay,wechat` 四个 profile。如果你暂时不需要微信、OSS 或支付模块，建议先把 `spring.profiles.active` 精简为 `druid`，再按需开启对应扩展。

### 3. 启动后端

可任选一种方式：

```bash
mvn clean install
mvn -pl ruoyi-admin -am spring-boot:run
```

或直接在 IDE 中运行：

- `ruoyi-admin/src/main/java/com/ruoyi/Application.java`

后端默认地址：

- `http://localhost:8080`

### 4. 启动前端

```bash
cd ruoyi-vue3
yarn --registry=https://registry.npmmirror.com
yarn dev
```

前端默认地址：

- `http://localhost:80`

开发环境默认通过 Vite 代理转发到后端 `http://localhost:8080`。

## 默认账号

根据 `sql/db.sql` 和前端登录页默认值，初始化后可使用以下账号登录：

| 角色 | 用户名 | 密码 |
| --- | --- | --- |
| 超级管理员 | `admin666` | `123456` |
| 管理员 | `admin` | `123456` |

## 可选模块接入说明

### 微信模块 `ruoyi-wechat`

若需启用小程序登录能力，需要至少完成以下动作：

1. 配置 `application-wechat.yml`
2. 在 `sys_user` 表中补充 `openid` 字段
3. 在用户查询链路中增加 `openid` 查询支持
4. 在 Spring Security 中注册小程序登录认证逻辑

### 阿里云 OSS 模块 `ruoyi-aliyun-oss`

若需启用直传能力，需要：

1. 配置 `application-aliyun-oss.yml`
2. 保持 `aliyun-oss` profile 启用
3. 调用上传签名接口获取直传参数

### 微信支付模块 `ruoyi-wechat-pay`

若需启用支付能力，需要：

1. 配置 `application-wechat-pay.yml`
2. 准备支付证书文件
3. 开启 `wechat-pay` profile

## 文档导航

- 中文主页文档：`README.md`
- 英文说明文档：[README_EN.md](./README_EN.md)
- 代码生成器快速指南：[generator_readme.md](./generator_readme.md)

## 二次开发说明

### 项目改名

如果你需要把项目中的 `ruoyi` 改成自己的品牌或包名，除了修改目录和模块名，还需要同步检查：

- Java 包路径中的 `com.ruoyi`
- 常量类中与 `ruoyi` 相关的序列化、任务标识等内容
- `application.yml` 中的 `typeAliasesPackage: com.ruoyi.**.domain`

### 模块按需裁剪

本项目采用模块化设计，可按需裁剪：

- 不需要微信能力时，可移除 `ruoyi-wechat` 及相关依赖
- 不需要 OSS 能力时，可移除 `ruoyi-aliyun-oss` 及相关依赖
- 不需要支付能力时，可移除 `ruoyi-wechat-pay` 及相关依赖

## 常见问题

### 1. 项目启动时提示缺少微信、OSS 或支付配置

通常是因为默认启用了扩展 profile，但本地尚未完成配置。可先在 `application.yml` 中只保留 `druid`，确认基础模块能正常启动后再逐步启用扩展模块。

### 2. Maven 模块依赖报错

先在项目根目录执行：

```bash
mvn clean install
```

### 3. 前端请求后端失败

请确认：

- 后端已启动在 `http://localhost:8080`
- 前端通过 `yarn dev` 启动
- 前端开发代理配置未被修改

## 项目结构

```text
ruoyi-business-platform
├── ruoyi-admin
├── ruoyi-framework
├── ruoyi-system
├── ruoyi-common
├── ruoyi-core
├── ruoyi-quartz
├── ruoyi-generator
├── ruoyi-wechat
├── ruoyi-aliyun-oss
├── ruoyi-wechat-pay
├── ruoyi-vue3
├── sql
└── generator_readme.md
```

## 联系方式

- 作者：詹炜祖
- 微信：`fact20060120`
- 邮箱：`2241761945@qq.com`
- QQ：`2241761945`

## 开源协议

本项目基于若依框架开发，README 中按 MIT 协议说明使用。

## 致谢

感谢若依团队提供的优秀开源框架。
