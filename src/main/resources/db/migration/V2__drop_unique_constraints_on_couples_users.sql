-- Allow couple history rows (DISCONNECTED + ACTIVE) for the same users.
-- Previous @OneToOne mapping created unique indexes on user1_id and user2_id.
-- This migration removes those unique indexes and adds regular indexes.

SET @schema_name = DATABASE();
SET @has_couples_table = (
    SELECT COUNT(*)
    FROM information_schema.tables
    WHERE table_schema = @schema_name
      AND table_name = 'couples'
);

-- Add regular indexes first to avoid FK/index dependency issues during unique index drop.
SET @has_idx_user1 = 0;
SELECT COUNT(*) INTO @has_idx_user1
FROM information_schema.statistics
WHERE table_schema = @schema_name
  AND table_name = 'couples'
  AND index_name = 'idx_couples_user1_id';

SET @sql = IF(
    @has_couples_table = 1 AND @has_idx_user1 = 0,
    'CREATE INDEX idx_couples_user1_id ON couples (user1_id)',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @has_idx_user2 = 0;
SELECT COUNT(*) INTO @has_idx_user2
FROM information_schema.statistics
WHERE table_schema = @schema_name
  AND table_name = 'couples'
  AND index_name = 'idx_couples_user2_id';

SET @sql = IF(
    @has_couples_table = 1 AND @has_idx_user2 = 0,
    'CREATE INDEX idx_couples_user2_id ON couples (user2_id)',
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Drop unique index on couples.user1_id if present.
SET @idx_user1 = NULL;
SELECT s.index_name INTO @idx_user1
FROM information_schema.statistics s
WHERE s.table_schema = @schema_name
  AND s.table_name = 'couples'
  AND s.column_name = 'user1_id'
  AND s.non_unique = 0
  AND s.index_name <> 'PRIMARY'
LIMIT 1;

SET @sql = IF(
    @has_couples_table = 1 AND @idx_user1 IS NOT NULL,
    CONCAT('ALTER TABLE couples DROP INDEX `', @idx_user1, '`'),
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Drop unique index on couples.user2_id if present.
SET @idx_user2 = NULL;
SELECT s.index_name INTO @idx_user2
FROM information_schema.statistics s
WHERE s.table_schema = @schema_name
  AND s.table_name = 'couples'
  AND s.column_name = 'user2_id'
  AND s.non_unique = 0
  AND s.index_name <> 'PRIMARY'
LIMIT 1;

SET @sql = IF(
    @has_couples_table = 1 AND @idx_user2 IS NOT NULL,
    CONCAT('ALTER TABLE couples DROP INDEX `', @idx_user2, '`'),
    'SELECT 1'
);
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
