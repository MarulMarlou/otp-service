-- БД и пользователь
CREATE DATABASE otpdb;
CREATE USER otp_user WITH ENCRYPTED PASSWORD 'otp_password';
GRANT ALL PRIVILEGES ON DATABASE otpdb TO otp_user;

\c otpdb

-- Таблица пользователей
CREATE TYPE user_role AS ENUM ('USER','ADMIN');
CREATE TABLE users (
    id SERIAL PRIMARY KEY,
    login VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role user_role NOT NULL
);

-- Конфигурация OTP (singleton)
CREATE TABLE otp_config (
    id INT PRIMARY KEY CHECK (id = 1),
    code_length INT NOT NULL,
    ttl_seconds INT NOT NULL
);
INSERT INTO otp_config(id, code_length, ttl_seconds) VALUES (1, 6, 300);

-- Таблица операций (опционально)
CREATE TABLE operations (
    id UUID PRIMARY KEY,
    description TEXT
);

-- Таблица OTP-кодов
CREATE TYPE otp_status AS ENUM ('ACTIVE','USED','EXPIRED');
CREATE TABLE otp_codes (
    id SERIAL PRIMARY KEY,
    operation_id UUID NOT NULL REFERENCES operations(id) ON DELETE CASCADE,
    user_id INT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    code VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT NOW(),
    expires_at TIMESTAMP NOT NULL,
    status otp_status NOT NULL
);
