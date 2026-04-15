# ruoyi-business-platform

English | [中文](./README.md)

`ruoyi-business-platform` is a business-oriented extension of the RuoYi Vue 3 separated frontend/backend framework. It keeps the standard RuoYi management capabilities while adding a clearer business-module layout and several optional integration modules for real delivery projects.

## Overview

Compared with a plain RuoYi-Vue3 starter, this repository adds:

- `ruoyi-core` as a dedicated business module for custom domain logic
- a cleaner responsibility split for the admin startup module
- optional plug-in style integrations for WeChat, Aliyun OSS, and WeChat Pay
- enhanced code generation with parent-child table support
- adjusted initial data for delivery-oriented administrator accounts

## Highlights

### WeChat module `ruoyi-wechat`

- Mini Program login support with `code -> openid`
- Spring Security based passwordless authentication flow
- message push and sensitive user info support

### Aliyun OSS module `ruoyi-aliyun-oss`

- signed upload support for web and mini program clients
- direct-to-OSS uploads to reduce backend pressure
- isolated configuration for multi-environment deployment

### WeChat Pay module `ruoyi-wechat-pay`

- reserved extension point for mini program payment scenarios

### Enhanced code generator

- parent-child table generation support
- better fit for order/detail and other relational business models

## Modules

| Module | Purpose |
| --- | --- |
| `ruoyi-admin` | backend startup entry and controller layer |
| `ruoyi-framework` | framework core |
| `ruoyi-system` | system management module |
| `ruoyi-common` | shared utilities |
| `ruoyi-core` | business core module for custom development |
| `ruoyi-quartz` | scheduled task module |
| `ruoyi-generator` | code generator |
| `ruoyi-wechat` | optional WeChat integration |
| `ruoyi-aliyun-oss` | optional Aliyun OSS integration |
| `ruoyi-wechat-pay` | optional WeChat Pay integration |
| `ruoyi-vue3` | Vue 3 frontend project |
| `sql` | database initialization scripts |

## Tech Stack

### Backend

- Spring Boot 2.5.15
- Spring Security 5.7.14
- MyBatis
- Druid
- JWT
- FastJson2
- Quartz

### Frontend

- Vue 3
- Element Plus
- Vite
- Pinia
- Axios

## Quick Start

### Requirements

- JDK 1.8+
- Maven 3.0+
- MySQL 5.7+
- Redis
- Node.js 14+
- Yarn

### 1. Initialize the database

Import:

- `sql/db.sql`
- `sql/quartz.sql`

### 2. Configure the backend

Review these files first:

- `ruoyi-admin/src/main/resources/application-druid.yml`
- `ruoyi-admin/src/main/resources/application-wechat.yml`
- `ruoyi-admin/src/main/resources/application-aliyun-oss.yml`
- `ruoyi-admin/src/main/resources/application-wechat-pay.yml`

Important: `application.yml` currently enables `druid,aliyun-oss,wechat-pay,wechat` by default. If you do not need the optional integrations yet, simplify the active profiles to `druid` first and enable the others later.

### 3. Start the backend

```bash
mvn clean install
mvn -pl ruoyi-admin -am spring-boot:run
```

Or run the main class in your IDE:

- `ruoyi-admin/src/main/java/com/ruoyi/Application.java`

Backend default URL:

- `http://localhost:8080`

### 4. Start the frontend

```bash
cd ruoyi-vue3
yarn --registry=https://registry.npmmirror.com
yarn dev
```

Frontend default URL:

- `http://localhost:80`

## Default Accounts

Based on `sql/db.sql` and the default login page preset:

| Role | Username | Password |
| --- | --- | --- |
| Super Admin | `admin666` | `123456` |
| Admin | `admin` | `123456` |

## Optional Integrations

### WeChat

To enable the mini program login flow, you should at least:

1. configure `application-wechat.yml`
2. add the `openid` field to `sys_user`
3. implement user lookup by `openid`
4. register the Spring Security authentication flow

### Aliyun OSS

To enable direct uploads:

1. configure `application-aliyun-oss.yml`
2. keep the `aliyun-oss` profile enabled
3. use the upload-signature endpoints from the client

### WeChat Pay

To enable payments:

1. configure `application-wechat-pay.yml`
2. prepare the payment certificate
3. keep the `wechat-pay` profile enabled

## Documentation

- Chinese README: [README.md](./README.md)
- Code generator guide: [generator_readme.md](./generator_readme.md)

## Contact

- Author: 詹炜祖
- WeChat: `fact20060120`
- Email: `2241761945@qq.com`
- QQ: `2241761945`

## License

This project is described in the README as following the MIT license.
