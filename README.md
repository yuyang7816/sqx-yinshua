<div align="center">

# **省钱兄 JAVA AI 相册修复项目全套开源系统（JAVA + Uni-app + Vue）**

**服务端 · 管理端 · 用户端**

[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![JDK](https://img.shields.io/badge/JDK-1.8-orange.svg)](docs/服务端-功能说明.md)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.6.11-6DB33F.svg)](docs/服务端-功能说明.md)
[![Vue](https://img.shields.io/badge/Vue-3-42b883.svg)](aiPhoto_admin/package.json)
[![uni-app](https://img.shields.io/badge/uni--app-用户端-2b9939.svg)](aiPhoto_uniapp/manifest.json)

八年沉淀，分批次开源由 AI 辅助开发的系统源码。  
开源为生态，服务才是根基。欢迎各位开发者一同交流。

</div>

---
⭐ 如果觉得项目不错，请点击右上角 Star 收藏支持！您的 Star 是我们持续开源迭代的最大动力！

## **1. 项目简介**

**省钱兄 AI 相册修复项目全套开源系统**是一套面向老照片修复与冲印的三端系统，内置 **老照片修复、高清超清、黑白上色、无损放大**，采用前后端分离架构，服务端、管理端、用户端全套代码开源。

服务端基于 **Spring Boot 2.6.11**（**Java 8**）与 **MyBatis-Plus** 构建，负责接口、数据库，以及短信、对象存储、支付、豆包图生图等外部能力。
管理端基于 **Vue 3 + Element Plus + Vite** 开发，供运营人员在电脑浏览器中维护修复服务、修复任务、冲印商品、订单售后、会员、案例与系统设置。
用户端基于 **uni-app（Vue 3）** 开发，覆盖 H5 与微信小程序。用户可上传照片发起 AI 修复、查看修复前后对比、下单冲印，并管理订单、会员、钱包与邀请。

本仓库为服务端、管理端、用户端全套源码。线上 H5 演示见 [https://aixiangce.xianmaxiong.com](https://aixiangce.xianmaxiong.com)（与仓库用户端同源，窗口标题为「AI照片修复」）。

- **官方网站开源计划**：[https://www.xiansqx.com](https://www.xiansqx.com)
- **开源计划**：[https://opensource.xiansqx.cn](https://opensource.xiansqx.cn)
- **官方文档**：[功能说明与运行教程](docs/服务端-运行教程.md)
- **Gitee 仓库**：[https://gitee.com/maxiaodong1996/sqx-aiphoto.git](https://gitee.com/maxiaodong1996/sqx-aiphoto.git)
- **GitHub 仓库**：[https://github.com/yuyang7816/sqx-aiphoto.git](https://github.com/yuyang7816/sqx-aiphoto.git)

### 在线演示

| 端 | 地址 | 账号 | 密码 |
|---|---|---|---|
| 用户端 H5 | [https://aixiangce.xianmaxiong.com](https://aixiangce.xianmaxiong.com) | 自行注册 | — |
| 管理端 | [https://aixcadmin.xianmaxiong.com](https://aixcadmin.xianmaxiong.com) | `admin` | `123456` |

开源 SQL 导入后，本地管理端账号为 `admin` / `123456`。用户端没有预置账号，注册后使用。线上管理端若已修改密码，以实际环境为准。

## **2. 移动端界面预览**

截图来自本项目用户端（与 `aiPhoto_uniapp` 界面一致），手机视口截取。

<div align="center">

| 首页 | 上传修复 | 案例详情 |
| :---: | :---: | :---: |
| <img src="https://tu.mianyazuju.com/2026/11/13/c12f2543-80d5-4895-ada8-f3e876755215.png" width="180" alt="首页" /> | <img src="https://tu.mianyazuju.com/2026/11/13/83c07e49-bac3-436f-97a0-a83f222d8cf4.png" width="180" alt="上传修复" /> | <img src="https://tu.mianyazuju.com/2026/11/13/0a657f49-384d-43e1-b3e9-35d5c297661f.png" width="180" alt="案例详情" /> |

| 我的 | 我的订单 | 冲印订单 |
| :---: | :---: | :---: |
| <img src="https://tu.mianyazuju.com/2026/11/13/ec1ea94f-1b86-4a5d-84bc-4f8759d6714e.png" width="180" alt="我的" /> | <img src="https://tu.mianyazuju.com/2026/11/13/98b8b1e8-7f59-4b02-b02d-a994d841a9a0.png" width="180" alt="我的订单" /> | <img src="https://tu.mianyazuju.com/2026/11/13/a9c0dc05-3db8-40d2-be5d-ce0547fe4805.png" width="180" alt="冲印订单" /> |

</div>

## **3. 开源说明**

> **【省钱兄科技｜开源计划启动】**
>
> 八年沉淀，我们将分批次开源全套由 AI 辅助开发的系统源码。  
> 本项目采用 **Apache 2.0** 许可协议，源码供学习、技术研究、商业使用、二次开发与参考使用。  
> **开源为生态，服务才是根基；** 欢迎各位开发者一同交流。

## **4. 快速开始**

建议顺序：**先服务端，再管理端，最后用户端。** 管理端和用户端都要等服务端已经启动，才能登录和加载数据。

**说明：** 仓库里**不包含** `node_modules`（体积大、随系统生成）。克隆或下载后，在 **`aiPhoto_admin`** 目录下**必须先执行一次** `npm install`，再启动开发命令。用户端用 HBuilderX 打开 `aiPhoto_uniapp` 运行到浏览器或微信开发者工具。详细步骤见下方与 [docs](docs/管理端-运行教程.md) 中的运行教程。

### **4.1 服务端**

安装 **JDK 8**、**Maven**、**MySQL 8**。新建数据库 `aixiangce`，导入 [`aiPhoto_server/db/xiangcexiufu.sql`](aiPhoto_server/db/xiangcexiufu.sql)。

本地开发时，将 [`aiPhoto_server/sqx-application/src/main/resources/application.yml`](aiPhoto_server/sqx-application/src/main/resources/application.yml) 中的 `spring.profiles.active` 改为 **`dev`**，并按本机环境修改 [`application-dev.yml`](aiPhoto_server/sqx-application/src/main/resources/application-dev.yml) 里的数据库地址与账号密码（库名 `aixiangce`）。

在 `aiPhoto_server` 目录执行 Maven 启动。默认 **端口 9154**，上下文路径 **`/sqx_fast`**。接口文档：`http://127.0.0.1:9154/sqx_fast/doc.html`（Knife4j）。启动成功时控制台会打印「相册修复项目启动成功」。

启动前请先开启本机 Redis（登录态、系统配置缓存与验证码会用到，开发配置默认 `127.0.0.1:6379`，库号 `5`）。开发配置见 `application-dev.yml` 中的 `redisson` 段。

更完整的模块划分与接口约定见 [服务端功能说明](docs/服务端-功能说明.md)。

### **4.2 管理端**

安装 **Node.js 18+**。进入 `aiPhoto_admin` 目录，**首次运行前**安装依赖并启动：

```bash
cd aiPhoto_admin
npm install
npm run dev
```

`npm install` 会根据 `package.json` / `package-lock.json` 在本机生成 `node_modules`，只需在依赖变更或新克隆后执行。

开发站点默认端口 **5180**。API 地址由 `VITE_API_BASE_URL` 决定。本地联调请把 [`aiPhoto_admin/.env.development`](aiPhoto_admin/.env.development) 改为本机服务端，例如 `http://127.0.0.1:9154/sqx_fast/`。

演示管理端账号：`admin` / `123456`（以库中数据为准，登录还需填写图片验证码）。

### **4.3 用户端**

**HBuilderX：** 打开 `aiPhoto_uniapp` 目录，运行到浏览器或微信开发者工具。应用名称为「AI照片修复」，底部三个入口：**首页、修复、我的**。

开发时请确认 [`aiPhoto_uniapp/common/config.js`](aiPhoto_uniapp/common/config.js) 中的接口地址指向本机或已部署的服务端。仓库当前默认是线上地址 `https://aixiangce.xianmaxiong.com/sqx_fast`。本地联调可改为 `http://127.0.0.1:9154/sqx_fast`。

短信、微信、支付、对象存储、豆包图生图等密钥需自行申请，并在管理端「系统配置」中填写。

## **5. 文档**

| 想做的事 | 打开哪一份 |
|---|---|
| 把服务端跑起来 | [服务端运行教程](docs/服务端-运行教程.md) |
| 看服务端能做什么 | [服务端功能说明](docs/服务端-功能说明.md) |
| 把管理端跑起来 | [管理端运行教程](docs/管理端-运行教程.md) |
| 看管理端能做什么 | [管理端功能说明](docs/管理端-功能说明.md) |
| 把用户端跑起来 | [用户端运行教程](docs/用户端-运行教程.md) |
| 看用户端能做什么 | [用户端功能说明](docs/用户端-功能说明.md) |

## **6. 目录结构**

仓库根目录只放三端代码、说明和协议。编译出来的 `target`、`dist`、`unpackage`、`node_modules` 是运行时生成的，不需要改。

### **6.1 仓库根目录**

| 路径 | 是什么 |
|---|---|
| `aiPhoto_server` | **服务端**。接口、数据库脚本、支付、短信、AI 修复等能力都在这里 |
| `aiPhoto_admin` | **管理端**。运营人员在电脑浏览器里打开的后台 |
| `aiPhoto_uniapp` | **用户端**。用户用的手机应用，也可在浏览器 H5 预览 |
| `docs` | 功能说明与运行教程 |
| `LICENSE` | Apache License 2.0 全文 |

### **6.2 服务端 `aiPhoto_server`**

| 路径 | 是什么 |
|---|---|
| `sqx-application` | 启动入口与应用配置。主程序在 `com.sqx.SqxApplication` |
| `sqx-modules/sqx-app` | C 端与相册业务：修复、冲印、订单、会员、钱包、邀请、支付、文件上传等 |
| `sqx-modules/sqx-system` | 系统模块：管理员、配置、权限、菜单、字典、日志 |
| `sqx-modules/sqx-generator` | 代码生成器 |
| `sqx-common` | 公共组件：Web、MyBatis、Redis、短信、支付、文件、文档、WebSocket 等 |
| `sqx-application/src/main/resources` | `application.yml` 与各环境配置 |
| `db/xiangcexiufu.sql` | 要导入的数据库脚本，库名是 `aixiangce` |

### **6.3 管理端 `aiPhoto_admin`**

| 路径 | 是什么 |
|---|---|
| `src/views/business` | 修复服务、任务、记录、冲印、订单、售后、会员、案例、评价、反馈、钱包、提现等 |
| `src/views/user` | C 端用户 |
| `src/views/system` | 系统配置、管理员、角色、菜单、权限、字典、日志 |
| `src/views/DashboardView.vue` | 数据统计 |
| `src/router` | 页面地址和菜单对应关系 |
| `src/api` / `src/utils` | 请求封装与工具；API 根地址见 `VITE_API_BASE_URL` |

### **6.4 用户端 `aiPhoto_uniapp`**

| 路径 | 是什么 |
|---|---|
| `pages` | 底部三个主入口：首页、修复、我的 |
| `package/repair` | 修复进度、修复结果、冲印下单、合并冲印、邀请好友 |
| `package/user` | 订单、修复记录、冲印进度、会员、钱包、地址、设置等 |
| `package/case` | 修复案例详情与前后对比 |
| `package/auth` | 登录、注册、找回密码 |
| `package/service` | 在线客服、帮助中心、意见反馈、协议 |
| `package/pay` | 支付结果 |
| `common` | 接口地址、登录态、钱包、会员等公共逻辑 |
| `components` | 页面里重复使用的组件 |
| `static` | 图标与默认图片 |
| `pages.json` | 页面路由与底部导航 |
| `manifest.json` | 应用名称、小程序 AppId、H5 等配置 |

界面组件使用 **uView Plus**。

## **7. 核心特性与技术栈**

### **7.1 核心特性**

· **首页修复服务：老照片修复、高清超清、黑白上色、无损放大（以后台配置的服务为准）**  
· **相册选图或拍照上传，查看修复进度与修复结果**  
· **修复案例：修复前后对比、案例故事**  
· **修复订单与冲印订单：下单、合并冲印、物流、退款**  
· **会员套餐、邀请好友得修复次数**  
· **钱包充值、余额支付、提现（可在系统配置中开关）**  
· **在线客服、帮助中心、意见反馈**  
· **管理端维护修复服务、任务、冲印商品、订单售后与首页案例**  
· **短信注册、手机号密码登录、微信登录**

业务细节见 [服务端功能说明](docs/服务端-功能说明.md) 与 Knife4j `doc.html`。

版本以仓库里的配置文件为准。没写死版本号的，按上文快速开始安装对应大版本即可。

### **7.2 服务端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 语言 | **Java** | **1.8** | 整个服务端。不能换成 11 或 17 |
| 框架 | **Spring Boot** | **2.6.11** | 提供网页接口，端口 `9154`，路径 `/sqx_fast` |
| 持久化 | **MyBatis-Plus** | **3.5.3.2** | 读写 MySQL |
| 构建 | **Maven** | 3.6 及以上 | 下载依赖、编译、启动 |
| 数据库 | **MySQL** | 8.0 及以上 | 业务数据。库名 `aixiangce`，脚本是 `aiPhoto_server/db/xiangcexiufu.sql` |
| 连接池 | **Druid** | 1.2.19 | 管理数据库连接 |
| 缓存 | **Redis / Redisson** | 3.18.0 | 登录态、系统配置缓存、验证码等；开发默认 `127.0.0.1:6379`，库号 `5` |
| 权限 | **Apache Shiro** | 1.4.0 | 管理端登录与接口鉴权 |
| 接口文档 | **Knife4j / springdoc** | 随工程 | 浏览器打开 `doc.html` |
| 登录验证码 | **Kaptcha** | 0.0.9 | 管理端登录页上的图片验证码 |
| 对象存储 | **阿里云 OSS**（可选） | 随工程 | 不填密钥时图片可走本地或宝塔路径 |
| 支付 | 微信支付、支付宝等 | 随工程 | 修复解锁、冲印、会员、充值。密钥要自己申请 |
| AI 修图 | **豆包 Seedream 图生图** | 可配置 | 老照片修复、上色、清晰化等。密钥在系统配置中填写 |

### **7.3 管理端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 运行环境 | **Node.js** | **18+** | 安装依赖、启动开发网站 |
| 页面框架 | **Vue** | **3.5** | 后台每一个页面 |
| 构建 | **Vite** | **5.x** | 开发时热更新，默认端口 `5180` |
| 界面组件 | **Element Plus** | **2.x** | 表格、表单、弹窗、菜单 |
| 页面跳转 | **Vue Router** | **4.x** | 登录页、数据统计和各业务页的地址 |
| 状态 | **Pinia** | **3.x** | 记住登录等信息 |
| 请求 | **Axios** | **1.x** | 把操作发给服务端 |
| 图表 | **ECharts** | **6.x** | 数据统计页的图表 |

### **7.4 用户端**

| 类别 | 技术 | 版本 | 用来做什么 |
|---|---|---|---|
| 框架 | **uni-app** | Vue 3 | 同一套页面可运行到浏览器、微信小程序 |
| 开发工具 | **HBuilderX** | 正式版 | 编译并运行到 Chrome 或微信开发者工具 |
| 界面组件 | **uView Plus** | 3.x | 按钮、输入框、弹窗等 |
| 浏览器预览 | H5 | 以控制台为准 | 电脑上看用户端 |
| 微信小程序 | 微信开发者工具 | 可选 | 要自己的小程序 AppId 才能真机预览 |

## **8. 开源协议**

<div align="center">

本仓库使用 **Apache License 2.0**

全文见 [LICENSE](LICENSE)

</div>

## **9. 社区与支持**

运行、二次开发或商务合作，可以联系 **省钱兄科技**。

使用过程中如果接口起不来、页面打不开，先按本文 **4. 快速开始** 和 `docs` 里的运行教程排查。短信、微信、支付、对象存储、豆包图生图等密钥需要自行申请，并在管理端系统配置中填写。仍解决不了时，可通过官方渠道说明你的环境和报错。

当前项目正在测试中，如遇到 BUG，可自行修复或者留言反馈，我们将第一时间进行版本迭代。  
欢迎一起交流学习。开源是把源码开放出来，具体落地、定制和长期维护仍由服务来承接。

<div align="center">

<img src="docs/images/community-qr.jpg" alt="省钱兄科技二维码" width="220" />

**省钱兄科技**

</div>
