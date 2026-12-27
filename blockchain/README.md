# 区块链存证模块说明

本目录包含「历史事件多方考据归档平台」的区块链存证合约与部署脚本。

## 架构原则：链上存证，链下存数

```
┌─────────┐  业务数据(MySQL)   ┌──────────────┐  哈希+摘要   ┌──────────────┐
│  前端Vue  │ ────────────────▶ │  SpringBoot后端 │ ──────────▶ │ 区块链存证合约 │
└─────────┘  ◀────────────────  └──────────────┘  ◀──────────  └──────────────┘
      所有数据请求都走后端接口          后端服务与链交互，前端不直接访问链
```

- **链上**：只存 `内容SHA256哈希 + 摘要 + 时间戳 + 业务ID`（不可篡改、可追溯）
- **链下**：史料原件、考据正文等大文件与业务数据存 MySQL / 文件服务器
- 核验原理：重新计算文件哈希 → 与链上存证比对 → 一致即未被篡改

## 双模式运行

| 模式 | 配置 | 适用场景 |
|---|---|---|
| **mock（默认）** | `app.blockchain.mode: mock` | 无需任何区块链环境，本地演示、答辩、线上部署 |
| **ganache（真实链）** | `app.blockchain.mode: ganache` | 完整演示真实私有链上链流程 |

mock 模式下后端会生成仿真交易哈希与区块高度并写入 `chain_record` 表，
前端展示的存证信息、核验流程与真实链完全一致。

## 部署真实 Ganache 私有链（选做，加分项）

### 1. 启动 Ganache
```bash
npm install -g ganache
ganache -p 7545
```

### 2. 部署合约
方式一（Remix，最简单）：
1. 打开 https://remix.ethereum.org
2. 新建文件 `EvidenceContract.sol`，粘贴本目录合约代码
3. Compile → Deploy（Environment 选择 `Injected Provider` 或 `Ganache Provider`，填入 http://127.0.0.1:7545）
4. 记录部署后的合约地址

方式二（Hardhat）：
```bash
npm init -y && npm install --save-dev hardhat
npx hardhat init
# 将合约放入 contracts/ 后：
npx hardhat run scripts/deploy.js --network localhost
```

### 3. 修改后端配置（backend/src/main/resources/application.yml）
```yaml
app:
  blockchain:
    mode: ganache
    rpc-url: http://127.0.0.1:7545
    contract-address: 0x你的合约地址
```

### 4. 重启后端
```bash
cd backend && mvn spring-boot:run
```
之后所有「史料上传」「观点发布」都会真实调用合约 `storeEvidence` 上链。

## 合约核心方法

| 方法 | 说明 |
|---|---|
| `storeEvidence(bizType, bizId, contentHash, summary)` | 存证：写入哈希+摘要+时间戳，触发 `EvidenceStored` 事件 |
| `verify(bizType, bizId, contentHash)` | 核验：比对内容哈希是否与链上一致 |
| `isStored(bizType, bizId)` | 查询是否存在存证 |
| `getEvidence(bizType, bizId)` | 获取完整存证信息 |
| `revokeEvidence(bizType, bizId)` | 撤销存证（仅合约所有者，违规场景） |

## 测试命令（Ganache 交互示例）

```bash
# 使用 node 连接 ganache 调用合约
npm install web3
node -e "
const Web3 = require('web3');
(async () => {
  const web3 = new Web3('http://127.0.0.1:7545');
  const abi = [/* 合约ABI，Remix 编译后复制 */];
  const addr = '0x你的合约地址';
  const contract = new web3.eth.Contract(abi, addr);
  const [from] = await web3.eth.getAccounts();
  const tx = await contract.methods
    .storeEvidence('MATERIAL', 1, 'abc...64位hex', '测试存证')
    .send({ from });
  console.log('上链成功，交易哈希:', tx.transactionHash);
})();
"
```
