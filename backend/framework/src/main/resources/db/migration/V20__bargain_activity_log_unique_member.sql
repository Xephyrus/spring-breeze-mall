-- 补齐砍价参与日志的唯一约束：同一砍价活动同一会员只允许一条参与记录。
-- 该约束此前只存在于个别本地开发库，缺失于 Flyway 迁移链。

SET @bargain_idx_exists := (
  SELECT COUNT(*) FROM information_schema.statistics
  WHERE table_schema = DATABASE()
    AND table_name = 'breeze_bargain_activity_log'
    AND index_name = 'uk_bargain_activity_member'
);
SET @bargain_idx_sql := IF(
  @bargain_idx_exists = 0,
  'ALTER TABLE `breeze_bargain_activity_log` ADD UNIQUE KEY `uk_bargain_activity_member` (`bargain_activity_id`, `bargain_member_id`)',
  'SELECT 1'
);
PREPARE bargain_idx_stmt FROM @bargain_idx_sql;
EXECUTE bargain_idx_stmt;
DEALLOCATE PREPARE bargain_idx_stmt;
