ALTER TABLE accounts ADD COLUMN created_at_epoch_us BIGINT;

-- Giá trị DATETIME cũ đã lưu theo UTC. Giữ nguyên độ chính xác micro giây.
UPDATE accounts
SET created_at_epoch_us = TIMESTAMPDIFF(MICROSECOND, '1970-01-01 00:00:00', created_at);

ALTER TABLE accounts
    MODIFY COLUMN created_at_epoch_us BIGINT NOT NULL,
    DROP COLUMN created_at;
