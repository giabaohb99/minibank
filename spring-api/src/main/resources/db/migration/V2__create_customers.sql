-- F1: hồ sơ khách hàng. Quy ước: docs/quy-uoc/02-co-so-du-lieu.md
CREATE TABLE customers (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    cif_no       CHAR(8)       NULL,                       -- NULL trong tích tắc giữa INSERT và lúc có id
    full_name    VARCHAR(100)  NOT NULL,
    national_id  CHAR(12)      NOT NULL,                   -- CCCD: chuỗi, không phải số (giữ số 0 đầu)
    phone        CHAR(10)      NOT NULL,
    status       VARCHAR(20)   NOT NULL,
    created_at   DATETIME(6)   NOT NULL,
    updated_at   DATETIME(6)   NOT NULL,
    version      BIGINT        NOT NULL DEFAULT 0,
    CONSTRAINT pk_customers PRIMARY KEY (id),
    CONSTRAINT uk_customers_cif_no UNIQUE (cif_no),
    -- Chốt chặn duy nhất chống trùng CCCD, kể cả khi 2 request đến cùng lúc.
    -- Code bắt lỗi theo đúng tên này để trả 409 (CustomerService.register).
    CONSTRAINT uk_customers_national_id UNIQUE (national_id),
    CONSTRAINT ck_customers_status CHECK (status IN ('ACTIVE', 'LOCKED')),
    INDEX ix_customers_phone (phone),
    INDEX ix_customers_full_name (full_name)                -- cho tìm theo phần đầu họ tên: LIKE 'tran%'
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_0900_ai_ci;                             -- so sánh không phân biệt dấu: 'tran' khớp 'Trần'
