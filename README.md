# 史鉴 · 历史事件多方考据归档平台

基于区块链的历史爱好者考据协作平台：**史料哈希上链存证、档案一键核验、考据观点证据链可视化、多角色多端管理**。

> 课程设计完整交付：前端源码 + 后端源码 + 数据库脚本 + Solidity 合约 + 产品开发文档 + 课程论文 + 讲解视频脚本

## ✨ 核心亮点

- 🧱 **区块链存证**：史料文件 SHA256 哈希 + 考据结论摘要写入区块链（Solidity 合约），防篡改、防抄袭、可溯源
- 🔍 **档案核验**：上传文件重算哈希与链上存证比对，一键判断"是否被篡改"
- 🕸️ **证据链可视化**：ECharts 力导向图展示"观点—考据人—直接/间接/反证"证据网络
- 👥 **多角色多端**：历史爱好者 / 考据撰稿人 / 管理员三端，13 个前端页面
- 📊 **古风可视化大屏**：朝代分布、史料类型、存证趋势、热门事件、管理看板
- 🚀 **双模式区块链**：默认模拟链零依赖可跑；可切换 Ganache 私有链真实上链

## 📁 项目结构

```
历史考据平台/
├── backend/            Spring Boot 后端（端口 8100）
│   └── src/main/java/com/history/evidence/
│       ├── controller/ 12 个 REST 控制器
│       ├── service/    AuthService / BlockchainService / StatsService
│       ├── entity/    10 张表实体
│       └── config/     JWT 鉴权 / CORS / 全局异常 / 分页
├── frontend/           Vue3 前端（端口 5173，代理到 8100）
│   └── src/views/      首页、事件、证据链、存证、核验、发布、个人中心、管理后台
├── sql/                schema.sql 建库 + data.sql 假数据（960条）
│   └── generate_data.py 假数据生成脚本
├── blockchain/         EvidenceContract.sol 存证合约 + 部署说明
└── docs/               产品开发文档 / 课程论文 / 讲解视频脚本
```

## 🚀 快速启动

### 1. 初始化数据库（MySQL 8.0+）
```bash
mysql -u root -p < sql/schema.sql
mysql -u root -p < sql/data.sql
```

### 2. 启动后端
```bash
cd backend
mvn spring-boot:run          # 默认 http://localhost:8100
```
> 如需修改数据库连接：编辑 `backend/src/main/resources/application.yml`

### 3. 启动前端
```bash
cd frontend
npm install
npm run dev                  # http://localhost:5173
```

### 4. 演示账号
| 角色 | 账号 | 密码 |
|---|---|---|
| 管理员 | h001 | 123456 |
| 考据撰稿人 | h003 | 123456 |
| 历史爱好者 | h018 | 123456 |

## 🔗 区块链

- 默认 `app.blockchain.mode: mock`（模拟链，零依赖可演示）
- 切换 `ganache` 真实私有链：见 `blockchain/README.md`
- 合约方法：`storeEvidence` / `verify` / `isStored` / `getEvidence` / `revokeEvidence`

## 📄 文档

- 产品开发文档：`docs/产品开发文档.md`
- 课程论文：`docs/课程论文.md`
- 讲解视频脚本：`docs/讲解视频脚本.md`

## 🛠️ 技术栈

| 层 | 技术 |
|---|---|
| 前端 | Vue 3 · Vite · Element Plus · ECharts · Axios · Vue Router |
| 后端 | Spring Boot 2.7 · MyBatis-Plus · JWT · Lombok |
| 数据库 | MySQL 8.0（10 表 / 960 条演示数据） |
| 区块链 | Solidity 0.8 · Ganache（可选） |
