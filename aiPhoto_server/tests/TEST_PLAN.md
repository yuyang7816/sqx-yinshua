# AI相册修复项目测试方案

## 1. 目标与范围

| 层级 | 目标 | 工具 | 通过标准 |
|------|------|------|----------|
| 单元测试 | `sqx-app` 业务 Service 层 **行覆盖率 100%** | JUnit5 + Mockito + JaCoCo | `mvn -pl sqx-modules/sqx-app verify` 通过 |
| 接口测试 | 核心 REST API 契约正确 | Postman / PowerShell E2E | 状态码 + 业务 code=0 |
| E2E 联调 | 小程序/H5 主流程可用 | `tests/e2e/run-e2e.ps1` | 按模块清单全部 PASS |

**JaCoCo 统计范围**（见 `sqx-app/pom.xml`）：
- 纳入：`com.sqx.app.**.service.**`、`com.sqx.app.utils.**`
- 排除：`controller`、`db`、`domain`、`mapper`、`config`、`enums`、`aspect`

**现状（基线）**：
- 已有单测：9 个类（UserService、PhotoOrder、PhotoPrint、PhotoInvite 等）
- 待补：`sqx-app` 约 **40+** 个 Service 实现类无测试
- 预估工作量：按模块 2~3 人日/模块，总计 **4~6 周** 达到 100%

---

## 2. 单元测试分阶段计划

### 阶段 A — 支付/钱包（P0，本周）
- [x] `UserWalletTransactionServiceImpl`
- [x] `UserWalletRechargeRefundService`
- [x] `UserWalletBizService`
- [x] `UserWalletServiceImpl`
- [x] `PhotoOrderChannelRefundService`
- [x] `PhotoOrderPayService` / `PhotoOrderLaunchPayService`
- [x] `PayQueryService` / `PayReconcileService`

### 阶段 B — 相册核心业务（P0）
- [x] `PhotoRepairServiceImpl`（核心路径 + 列表/转存）
- [x] `PhotoOrderServiceImpl`（扩展取消/修复单/地址/免费支付）
- [x] `PhotoOrderRefundApplyServiceImpl`
- [x] `PhotoOrderRefundService`
- [x] `PhotoPrintServiceImpl`（扩展报价/游客/备注）
- [x] `PhotoNotifyServiceImpl`
- [x] `UserAddressServiceImpl`
- [x] `PayNotifyBusinessServiceImpl`

### 阶段 C — 用户/认证/消息（P1）
- [x] `AppAuthServiceImpl`
- [x] `PhotoCsServiceImpl`
- [x] `PhotoInviteServiceImpl`
- [x] `MessagesServiceImpl`
- [x] `VerifyCodeServiceImpl`

### 阶段 D — 管理/配置/其他（P2）
- [x] `PhotoManageServiceImpl`
- [x] `PhotoAppServiceImpl`（补充剩余分支）
- [x] `WithdrawRecordServiceImpl`
- [x] `VipPlanServiceImpl` / `VipRightsServiceImpl`

### 阶段 E — 工具类
- [x] `WalletRechargeExtra`
- [x] `InviteCodeUtil`（已有）
- [ ] `WeatherAiService`（Mock HTTP，测分支逻辑）

**执行命令**：
```bash
cd sqx-modules/sqx-app
mvn clean test jacoco:report
# 报告：target/site/jacoco/index.html
mvn verify   # 触发 100% 门禁（当前会失败，随补测逐步通过）
```

**单测编写规范**（与现有 `UserServiceImplTest` 一致）：
1. `@ExtendWith(MockitoExtension.class)` + `@InjectMocks` + `@Mock`
2. 每个 public 方法至少：正常路径 + 异常/边界
3. private 方法通过 public 间接覆盖
4. 禁止连真实 DB/Redis/外部 HTTP

---

## 3. E2E 联调方案（按模块）

### 环境准备
| 项 | 值 |
|----|-----|
| 后端 | `http://127.0.0.1:9136/sqx_fast` |
| 小程序/H5 | `aiPhoto_uniapp` 指向同一 API |
| 测试账号 | 脚本自动 `wxJsRegister` 注册 |

### 模块与用例

#### M1 认证模块
1. 微信/手机号注册登录 → 返回 token
2. 未登录访问需登录接口 → 401
3. 登录后访问 `/app/base/user/info` → code=0

#### M2 首页/案例（可游客）
1. `GET /app/photo/home/cases` 无需登录
2. `GET /app/photo/case/info` 查看详情
3. 案例页「体验同款修复」→ 需登录后跳转修复 Tab

#### M3 修复模块
1. `POST /app/photo/repair/createTask` 创建任务
2. `POST /app/photo/repair/recordPage` 分页 < 1s
3. `POST /app/photo/repair/saveOrigin` 保存原图

#### M4 订单/支付
1. 修复/冲印/会员下单
2. `POST /app/photo/order/page` 分页
3. 支付回调模拟（沙箱）

#### M5 钱包
1. `POST /app/userWalletTransaction/page` 资金明细
2. 充值 → 余额变动
3. 充值原路退款（admin）

#### M6 地址/通知
1. `POST /app/base/user/address/list` 分页
2. 地址增删改、设默认
3. `POST /app/photo/notify/list` 分页

#### M7 客服/消息
1. 客服会话创建与消息分页
2. 站内消息已读

### E2E 执行
```powershell
cd tests/e2e
.\run-e2e.ps1 -Module all        # 全模块
.\run-e2e.ps1 -Module auth       # 单模块
.\run-e2e.ps1 -Module repair -Verbose
```

---

## 4. 缺陷分级与退出标准

| 级别 | 定义 | 处理 |
|------|------|------|
| P0 | 无法登录/支付/下单 | 阻塞发布 |
| P1 | 核心列表错误/超时 >3s | 24h 内修复 |
| P2 | UI/文案/非核心边界 | 排期修复 |

**发布门禁**：
1. `sqx-app` JaCoCo Service 层行覆盖率 = 100%
2. E2E M1~M6 全部 PASS
3. 无 open P0/P1 缺陷

---

## 5. 本次已交付

- 测试方案文档（本文）
- E2E 脚本：`tests/e2e/run-e2e.ps1`
- **E2E 执行结果（2026-07-07）**：`PASS=13 FAIL=0`（auth/home/address/notify/repair/wallet/user）
- 新增单测（33 个测试类，含阶段 D 4 个新增 + 3 个扩展）：
  - `PhotoOrderRefundServiceTest`
  - `PayNotifyBusinessServiceImplTest`
  - 扩展 `PhotoOrderServiceImplTest` / `PhotoRepairServiceImplTest` / `PhotoPrintServiceImplTest`
  - `UserWalletTransactionServiceImplTest`
  - `UserWalletRechargeRefundServiceTest`
  - `UserWalletBizServiceTest`
  - `UserWalletServiceImplTest`
  - `PhotoOrderChannelRefundServiceTest`
  - `PhotoOrderLaunchPayServiceTest`
  - `PayQueryServiceTest`
  - `PayReconcileServiceTest`
  - `PhotoRepairServiceImplTest`
  - `PhotoNotifyServiceImplTest`
  - `UserAddressServiceImplTest`
  - `PhotoOrderRefundApplyServiceImplTest`
  - `WalletRechargeExtraTest`
  - `AppAuthServiceImplTest`
  - `PhotoCsServiceImplTest`
  - `MessagesServiceImplTest`
  - `VerifyCodeServiceImplTest`
  - `PhotoInviteServiceImplTest`（阶段 C 前已有）
  - `PhotoManageServiceImplTest`
  - `WithdrawRecordServiceImplTest`
  - `VipPlanServiceImplTest`
  - `VipRightsServiceImplTest`
  - 扩展 `PhotoAppServiceImplTest` / `PhotoManageServiceImplNotifyTest`

## 6. 覆盖率现状说明

| 指标 | 现状 |
|------|------|
| 单测类数量 | 33 / 预估需 50+ |
| JaCoCo 门禁 | `sqx-app/pom.xml` 已配置 **100% 行覆盖**（verify 阶段） |
| 本地 Maven | CLI 因 SSL 证书问题暂无法拉取插件，请在 IDE 内执行 `mvn verify` 或修复证书后运行 |
| 100% 达成预估 | 按模块 2~3 人日，总计 **4~6 周**（见阶段 A~E 待办） |
