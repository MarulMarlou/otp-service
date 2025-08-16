# OTP Service

Простой backend-сервис для защиты операций с помощью временных кодов (OTP) на Java.

## Содержание
1. [Описание проекта](#описание-проекта)
2. [Требования](#требования)
3. [Установка и запуск](#установка-и-запуск)
4. [API](#api)
5. [Тестирование](#тестирование)
6. [Развёртывание](#развёртывание)

## Описание проекта
Сервис позволяет:
- Регистрация и аутентификация пользователей (JWT)
- Настройка параметров генерации OTP (админ)
- Генерация и рассылка OTP-кодов через:
    - SMS (эмулятор SMPPSim)
    - Email (JavaMail)
    - Telegram (Bot API)
    - Сохранение в файл
- Валидация OTP-кодов
- Автоматическое помечание просроченных кодов

## Требования
- Java 17
- Maven
- PostgreSQL 17
- SMPPSim для эмуляции SMS
- Доступ в Интернет для Telegram и SMTP (или локальный эмулятор)

## Установка и запуск
1. Склонировать репозиторий:
   ```bash
   git clone <URL>
   cd otp-service
   ```
2. Установить PostgreSQL 17 и запустить:
   ```sql
   -- создать БД и пользователя
   CREATE DATABASE otpdb;
   CREATE USER otp_user WITH ENCRYPTED PASSWORD 'otp_password';
   GRANT ALL PRIVILEGES ON DATABASE otpdb TO otp_user;
   ```
3. Выполнить скрипт инициализации:
   ```bash
   psql -U otp_user -d otpdb -f scripts/init_db.sql
   ```
4. Настроить `src/main/resources/application.properties` и `email.properties`.
5. Запустить SMPPSim: `startsmppsim.bat`.
6. Собрать и запустить сервис:
   ```bash
   mvn clean package
   java -jar target/otp-service-0.1.0.jar
   ```

## API
- POST `/api/auth/register` — регистрация
- POST `/api/auth/login` — логин, возвращает JWT

**Admin** (JWT с role=ADMIN):
- GET/PUT `/api/admin/config`
- GET `/api/admin/users`
- DELETE `/api/admin/users/{id}`

**User** (JWT с role=USER):
- POST `/api/otp/generate`
- POST `/api/otp/validate`

## Тестирование
См. раздел "Тестирование и отладка" в документации. Используйте curl или Postman.

