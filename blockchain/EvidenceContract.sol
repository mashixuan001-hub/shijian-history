// SPDX-License-Identifier: MIT
pragma solidity ^0.8.17;

/**
 * @title EvidenceContract 史料存证合约
 * @notice 历史事件多方考据归档平台 · 链上存证合约
 * @dev 设计原则：链上只存【内容哈希 + 时间戳 + 摘要 + 业务ID】，不存原始大文件
 *      原始文件与业务数据保存在 MySQL / 对象存储（链下存数、链上存证）
 *
 * 部署说明：
 *   1. 安装 Ganache:  npm install -g ganache
 *   2. 启动私有链:   ganache -p 7545
 *   3. 使用 Remix (remix.ethereum.org) 或 Hardhat 部署本合约
 *   4. 将部署地址填入 backend application.yml 的 app.blockchain.contract-address
 *   5. 将 backend application.yml 的 app.blockchain.mode 改为 ganache
 */
contract EvidenceContract {

    // ---------- 事件定义 ----------
    event EvidenceStored(
        string indexed bizType,       // MATERIAL / CLAIM
        uint256 indexed bizId,        // 业务对象ID（史料ID / 观点ID）
        bytes32 contentHash,          // 内容 SHA256 哈希
        string summary,               // 摘要（上链固化内容）
        uint256 timestamp,            // 上链时间戳
        address operator              // 提交人地址
    );

    event EvidenceRevoked(
        string indexed bizType,
        uint256 indexed bizId,
        address operator
    );

    // ---------- 数据结构 ----------
    struct Evidence {
        bytes32 contentHash;          // 内容哈希
        string summary;               // 摘要
        uint256 timestamp;            // 上链时间
        address operator;             // 存证提交人
        bool exists;                  // 是否存在
        bool revoked;                 // 是否已撤销
    }

    // ---------- 状态 ----------
    address public owner;             // 合约所有者
    mapping(string => mapping(uint256 => Evidence)) private evidences;  // bizType => bizId => 存证
    uint256 public totalCount;        // 累计存证数

    // ---------- 修饰器 ----------
    modifier onlyOwner() {
        require(msg.sender == owner, "only owner");
        _;
    }

    constructor() {
        owner = msg.sender;
    }

    /**
     * @notice 存证一条内容（史料哈希 / 观点摘要）
     * @param bizType     业务类型：MATERIAL / CLAIM
     * @param bizId       业务对象ID
     * @param contentHash 内容SHA256哈希（hex 字符串）
     * @param summary     上链摘要
     */
    function storeEvidence(
        string calldata bizType,
        uint256 bizId,
        string calldata contentHash,
        string calldata summary
    ) external returns (bool) {
        require(bytes(bizType).length > 0, "bizType empty");
        require(bytes(contentHash).length == 64, "hash must be 64 hex chars");
        bytes32 h = _hexToBytes32(contentHash);

        // 已存在则不允许重复存证（防止覆盖，保持链上记录唯一可追溯）
        require(!evidences[bizType][bizId].exists, "already stored");

        evidences[bizType][bizId] = Evidence({
            contentHash: h,
            summary: summary,
            timestamp: block.timestamp,
            operator: msg.sender,
            exists: true,
            revoked: false
        });
        totalCount++;

        emit EvidenceStored(bizType, bizId, h, summary, block.timestamp, msg.sender);
        return true;
    }

    /**
     * @notice 查询存证是否存在（核验接口调用）
     * @param bizType  业务类型
     * @param bizId    业务对象ID
     */
    function isStored(string calldata bizType, uint256 bizId) external view returns (bool) {
        return evidences[bizType][bizId].exists;
    }

    /**
     * @notice 获取存证详情
     */
    function getEvidence(string calldata bizType, uint256 bizId)
        external
        view
        returns (
            bytes32 contentHash,
            string memory summary,
            uint256 timestamp,
            address operator,
            bool exists,
            bool revoked
        )
    {
        Evidence memory e = evidences[bizType][bizId];
        return (e.contentHash, e.summary, e.timestamp, e.operator, e.exists, e.revoked);
    }

    /**
     * @notice 核验内容哈希是否与链上存证一致
     * @param bizType     业务类型
     * @param bizId       业务对象ID
     * @param contentHash 待核验的内容哈希
     * @return 一致返回 true
     */
    function verify(
        string calldata bizType,
        uint256 bizId,
        string calldata contentHash
    ) external view returns (bool) {
        bytes32 h = _hexToBytes32(contentHash);
        Evidence storage e = evidences[bizType][bizId];
        return e.exists && !e.revoked && e.contentHash == h;
    }

    /**
     * @notice 撤销存证（管理员权限，仅极端违规场景使用）
     */
    function revokeEvidence(string calldata bizType, uint256 bizId) external onlyOwner {
        require(evidences[bizType][bizId].exists, "not found");
        evidences[bizType][bizId].revoked = true;
        emit EvidenceRevoked(bizType, bizId, msg.sender);
    }

    /**
     * @notice 存证总数
     */
    function getTotalCount() external view returns (uint256) {
        return totalCount;
    }

    // ---------- 工具函数：hex字符串转bytes32 ----------
    function _hexToBytes32(string memory s) internal pure returns (bytes32 result) {
        bytes memory b = bytes(s);
        require(b.length == 64, "invalid hex length");
        for (uint256 i = 0; i < 32; i++) {
            result = (result << 8) | bytes32(_hexVal(b[2 * i]) * 16 + _hexVal(b[2 * i + 1]));
        }
    }

    function _hexVal(bytes1 c) internal pure returns (uint8) {
        uint8 v = uint8(c);
        if (v >= 48 && v <= 57) return v - 48;      // 0-9
        if (v >= 97 && v <= 102) return v - 87;     // a-f
        if (v >= 65 && v <= 70) return v - 55;      // A-F
        revert("invalid hex char");
    }
}
