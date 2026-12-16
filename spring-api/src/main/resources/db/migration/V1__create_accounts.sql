-- Flyway chạy file này đúng một lần, ghi lại vào bảng flyway_schema_history.
-- Muốn đổi bảng thì viết file mới V2__..., KHÔNG sửa file đã chạy (Flyway sẽ báo lệch checksum).
-- Quy ước đặt tên và chọn kiểu: docs/quy-uoc/02-co-so-du-lieu.md
CREATE TABLE accounts (
    id          BIGINT         NOT NULL AUTO_INCREMENT,
    number      VARCHAR(9)     NULL,                      -- NULL trong tích tắc giữa lúc INSERT và lúc có id
    owner_name  VARCHAR(100)   NOT NULL,
    balance     DECIMAL(19, 2) NOT NULL,                  -- tiền: DECIMAL, không bao giờ FLOAT/DOUBLE
    created_at  DATETIME(6)    NOT NULL,                  -- lưu giờ UTC, 6 chữ số = micro giây
    CONSTRAINT pk_accounts PRIMARY KEY (id),
    CONSTRAINT uk_accounts_number UNIQUE (number),
    CONSTRAINT ck_accounts_balance_not_negative CHECK (balance >= 0)   -- lớp chặn cuối, kể cả khi code sai
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;
