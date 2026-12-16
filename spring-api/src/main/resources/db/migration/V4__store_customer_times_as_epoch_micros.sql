ALTER TABLE customers
    ADD COLUMN created_at_epoch_us BIGINT,
    ADD COLUMN updated_at_epoch_us BIGINT;

-- Các DATETIME cũ đã lưu theo UTC. Giữ đủ sáu chữ số sau giây.
UPDATE customers
SET created_at_epoch_us = TIMESTAMPDIFF(MICROSECOND, '1970-01-01 00:00:00', created_at),
    updated_at_epoch_us = TIMESTAMPDIFF(MICROSECOND, '1970-01-01 00:00:00', updated_at);

ALTER TABLE customers
    MODIFY COLUMN created_at_epoch_us BIGINT NOT NULL,
    MODIFY COLUMN updated_at_epoch_us BIGINT NOT NULL,
    DROP COLUMN created_at,
    DROP COLUMN updated_at;
