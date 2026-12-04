-- 阶段 1 数据所有权：单实例、每模块独立 schema（见后端规范 5.2）
-- 该脚本只在 MySQL 数据卷首次初始化时由官方镜像入口执行。
-- 已有数据卷请手工执行本文件内容（docker exec -i ebp-mysql mysql -uroot -p... < 本文件）。

CREATE DATABASE IF NOT EXISTS ebp_platform
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS ebp_tenant
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS ebp_identity
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS ebp_organization
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS ebp_transaction
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS ebp_workflow
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS ebp_notification
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS ebp_analytics
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE DATABASE IF NOT EXISTS ebp_integration
    DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;

-- 应用账号：本地开发与 Flyway 迁移共用。生产环境应按规范 5.11 拆分
-- 应用账号（仅 DML）与迁移账号（DDL），此处为单机开发环境简化处理。
GRANT ALL PRIVILEGES ON ebp_platform.* TO 'ebp'@'%';
GRANT ALL PRIVILEGES ON ebp_tenant.* TO 'ebp'@'%';
GRANT ALL PRIVILEGES ON ebp_identity.* TO 'ebp'@'%';
GRANT ALL PRIVILEGES ON ebp_organization.* TO 'ebp'@'%';
GRANT ALL PRIVILEGES ON ebp_transaction.* TO 'ebp'@'%';
GRANT ALL PRIVILEGES ON ebp_workflow.* TO 'ebp'@'%';
GRANT ALL PRIVILEGES ON ebp_notification.* TO 'ebp'@'%';
GRANT ALL PRIVILEGES ON ebp_analytics.* TO 'ebp'@'%';
GRANT ALL PRIVILEGES ON ebp_integration.* TO 'ebp'@'%';

FLUSH PRIVILEGES;
