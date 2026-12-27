-- =====================================================================
-- 历史事件多方考据归档平台 · 数据库结构脚本
-- 数据库: MySQL 8.0+  字符集: utf8mb4
-- =====================================================================

DROP DATABASE IF EXISTS history_evidence;
CREATE DATABASE history_evidence DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE history_evidence;

-- ---------------------------------------------------------------------
-- 1. 用户表（多端角色：1-历史爱好者 2-考据撰稿人 3-系统管理员）
-- ---------------------------------------------------------------------
CREATE TABLE `user` (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
  username      VARCHAR(50)  NOT NULL COMMENT '登录名',
  password      VARCHAR(64)  NOT NULL COMMENT '密码(MD5)',
  real_name     VARCHAR(50)  NOT NULL COMMENT '真实姓名/笔名',
  role          TINYINT      NOT NULL DEFAULT 1 COMMENT '角色 1-爱好者 2-考据撰稿人 3-管理员',
  avatar        VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
  bio           VARCHAR(500) DEFAULT NULL COMMENT '个人简介/研究方向',
  status        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 1-正常 0-封禁',
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  PRIMARY KEY (id),
  UNIQUE KEY uk_username (username)
) ENGINE=InnoDB COMMENT='用户表';

-- ---------------------------------------------------------------------
-- 2. 历史事件表
-- ---------------------------------------------------------------------
CREATE TABLE `history_event` (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '事件ID',
  title         VARCHAR(120) NOT NULL COMMENT '事件名称',
  dynasty       VARCHAR(30)  NOT NULL COMMENT '所属朝代',
  start_year    VARCHAR(20)  DEFAULT NULL COMMENT '起始时间(可约数，如 755年/约前221年)',
  end_year      VARCHAR(20)  DEFAULT NULL COMMENT '结束时间',
  location      VARCHAR(120) DEFAULT NULL COMMENT '发生地点/区域',
  category      VARCHAR(30)  NOT NULL DEFAULT '政治' COMMENT '分类：政治/军事/文化/科技/经济/民生/外交',
  summary       VARCHAR(1000) DEFAULT NULL COMMENT '事件概述',
  background    TEXT         COMMENT '历史背景',
  view_count    INT          NOT NULL DEFAULT 0 COMMENT '浏览量',
  status        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 1-公开 0-下架',
  create_user_id BIGINT      NOT NULL COMMENT '建档用户ID',
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建档时间',
  PRIMARY KEY (id),
  KEY idx_dynasty (dynasty),
  KEY idx_category (category)
) ENGINE=InnoDB COMMENT='历史事件表';

-- ---------------------------------------------------------------------
-- 3. 史料来源表（多方史料：史书、笔记、实物影像、考古报告等）
-- ---------------------------------------------------------------------
CREATE TABLE `source_material` (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '史料ID',
  event_id      BIGINT       NOT NULL COMMENT '关联事件ID',
  title         VARCHAR(150) NOT NULL COMMENT '史料标题',
  source_type   VARCHAR(30)  NOT NULL COMMENT '类型：史书/私人笔记/实物影像/考古报告/地方志/碑刻/口述记录/官方档案',
  source_book   VARCHAR(150) DEFAULT NULL COMMENT '出处（如《明史·成祖本纪》卷五）',
  author        VARCHAR(80)  DEFAULT NULL COMMENT '作者/记录者',
  content_excerpt TEXT       COMMENT '关键内容摘录',
  file_url      VARCHAR(255) DEFAULT NULL COMMENT '原件/影像文件地址',
  file_sha256   CHAR(64)     DEFAULT NULL COMMENT '文件哈希(上链依据)',
  upload_user_id BIGINT      NOT NULL COMMENT '上传用户ID',
  status        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 1-正常 2-待审 3-驳回',
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '上传时间',
  PRIMARY KEY (id),
  KEY idx_event (event_id),
  KEY idx_type (source_type)
) ENGINE=InnoDB COMMENT='史料来源表';

-- ---------------------------------------------------------------------
-- 4. 考据观点表（关键结论可上链固化）
-- ---------------------------------------------------------------------
CREATE TABLE `evidence_claim` (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '观点ID',
  event_id      BIGINT       NOT NULL COMMENT '关联事件ID',
  claim_title   VARCHAR(150) NOT NULL COMMENT '观点标题',
  claim_content TEXT         NOT NULL COMMENT '考据论证内容',
  author_user_id BIGINT      NOT NULL COMMENT '作者(考据撰稿人)ID',
  evidence_summary VARCHAR(500) DEFAULT NULL COMMENT '上链摘要（200字内）',
  chain_tx_hash VARCHAR(80)  DEFAULT NULL COMMENT '区块链交易哈希',
  chain_status  TINYINT      NOT NULL DEFAULT 0 COMMENT '上链状态 0-未上链 1-已上链 2-上链失败',
  support_count INT          NOT NULL DEFAULT 0 COMMENT '支持数',
  oppose_count  INT          NOT NULL DEFAULT 0 COMMENT '反对数',
  status        TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 0-草稿 1-已发布 2-被驳回',
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '发布时间',
  update_time   DATETIME     DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (id),
  KEY idx_event (event_id),
  KEY idx_author (author_user_id)
) ENGINE=InnoDB COMMENT='考据观点表';

-- ---------------------------------------------------------------------
-- 5. 观点-证据关联表（证据链核心）
-- ---------------------------------------------------------------------
CREATE TABLE `claim_evidence_rel` (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '关联ID',
  claim_id      BIGINT       NOT NULL COMMENT '观点ID',
  material_id   BIGINT       NOT NULL COMMENT '史料ID',
  evidence_type TINYINT      NOT NULL DEFAULT 1 COMMENT '证据性质 1-直接证据 2-间接证据 3-反证',
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '关联时间',
  PRIMARY KEY (id),
  KEY idx_claim (claim_id),
  KEY idx_material (material_id)
) ENGINE=InnoDB COMMENT='观点-证据关联表';

-- ---------------------------------------------------------------------
-- 6. 区块链存证记录表
-- ---------------------------------------------------------------------
CREATE TABLE `chain_record` (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '记录ID',
  biz_type      VARCHAR(20)  NOT NULL COMMENT '业务类型：MATERIAL史料 / CLAIM观点',
  biz_id        BIGINT       NOT NULL COMMENT '业务对象ID',
  content_hash  CHAR(64)     NOT NULL COMMENT '内容哈希(SHA256)',
  tx_hash       VARCHAR(80)  NOT NULL COMMENT '交易哈希',
  block_number  BIGINT       DEFAULT NULL COMMENT '区块高度',
  chain_time    DATETIME     NOT NULL COMMENT '上链时间',
  chain_status  TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 1-成功 0-失败',
  PRIMARY KEY (id),
  KEY idx_biz (biz_type, biz_id),
  KEY idx_hash (content_hash)
) ENGINE=InnoDB COMMENT='区块链存证记录表';

-- ---------------------------------------------------------------------
-- 7. 档案核验日志表
-- ---------------------------------------------------------------------
CREATE TABLE `verification_log` (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '日志ID',
  material_id   BIGINT       NOT NULL COMMENT '被核验史料ID',
  file_hash     CHAR(64)     NOT NULL COMMENT '本次计算哈希',
  verify_result TINYINT      NOT NULL COMMENT '结果 1-未被篡改 0-已被篡改',
  operator_id   BIGINT       NOT NULL COMMENT '核验人ID',
  chain_tx_hash VARCHAR(80)  DEFAULT NULL COMMENT '链上对照交易哈希',
  verify_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '核验时间',
  PRIMARY KEY (id),
  KEY idx_material (material_id)
) ENGINE=InnoDB COMMENT='档案核验日志表';

-- ---------------------------------------------------------------------
-- 8. 评论协作表（考据讨论）
-- ---------------------------------------------------------------------
CREATE TABLE `comment` (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '评论ID',
  claim_id      BIGINT       NOT NULL COMMENT '关联观点ID',
  user_id       BIGINT       NOT NULL COMMENT '评论用户ID',
  content       VARCHAR(1000) NOT NULL COMMENT '评论内容',
  parent_id     BIGINT       DEFAULT 0 COMMENT '父评论ID 0-顶级',
  like_count    INT          NOT NULL DEFAULT 0 COMMENT '点赞数',
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '评论时间',
  PRIMARY KEY (id),
  KEY idx_claim (claim_id)
) ENGINE=InnoDB COMMENT='评论协作表';

-- ---------------------------------------------------------------------
-- 9. 消息通知表
-- ---------------------------------------------------------------------
CREATE TABLE `notification` (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '通知ID',
  user_id       BIGINT       NOT NULL COMMENT '接收用户ID',
  type          VARCHAR(30)  NOT NULL COMMENT '类型：存证成功/核验结果/观点被评论/观点被驳回/系统公告',
  title         VARCHAR(150) NOT NULL COMMENT '通知标题',
  content       VARCHAR(500) DEFAULT NULL COMMENT '通知内容',
  is_read       TINYINT      NOT NULL DEFAULT 0 COMMENT '是否已读 0-未读 1-已读',
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '通知时间',
  PRIMARY KEY (id),
  KEY idx_user (user_id)
) ENGINE=InnoDB COMMENT='消息通知表';

-- ---------------------------------------------------------------------
-- 10. 违规举报表（伪造史料治理）
-- ---------------------------------------------------------------------
CREATE TABLE `report` (
  id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '举报ID',
  report_user_id BIGINT      NOT NULL COMMENT '举报人ID',
  target_type   VARCHAR(20)  NOT NULL COMMENT '对象类型：MATERIAL史料/CLAIM观点/COMMENT评论',
  target_id     BIGINT       NOT NULL COMMENT '对象ID',
  reason        VARCHAR(500) NOT NULL COMMENT '举报理由',
  status        TINYINT      NOT NULL DEFAULT 0 COMMENT '状态 0-待处理 1-已处理 2-已驳回',
  handle_user_id BIGINT      DEFAULT NULL COMMENT '处理管理员ID',
  handle_time   DATETIME     DEFAULT NULL COMMENT '处理时间',
  create_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '举报时间',
  PRIMARY KEY (id),
  KEY idx_target (target_type, target_id)
) ENGINE=InnoDB COMMENT='违规举报表';
