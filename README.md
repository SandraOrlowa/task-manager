# Task Manager

REST API для управления задачами с JWT-аутентификацией, ролями и миграциями Flyway.

## Стек
- Java 21, Spring Boot 4.2.0
- Spring Security + JWT (JJWT)
- Spring Data JPA / Hibernate
- PostgreSQL 16, Flyway
- Docker / Docker Compose
- Gradle, JUnit 5 + Mockito
- GitHub Actions (CI)

## Функциональность
- Регистрация и логин (`/auth/register`, `/auth/login`)
- JWT-аутентификация (Bearer token)
- CRUD задач (`/api/tasks`)
- Роли: USER — только свои задачи, ADMIN — все задачи и удаление
- Валидация входных данных
- Глобальная обработка ошибок (400, 403, 404, 409, 500)
- Swagger UI (`/swagger-ui.html`)

## Запуск

### Через Docker Compose
```bash
docker compose up --build -d