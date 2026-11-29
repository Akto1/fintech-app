# Fintech App (Banking API)

Backend-приложение для банковских переводов и управления счетами.

##  Стек технологий

 **Язык:** Java 17
 **Фреймворки:** Spring Boot, Spring Security, Spring Data JPA
 **Безопасность:** JWT (JSON Web Tokens), BCrypt
 **База данных:** PostgreSQL, Hibernate
 **Тестирование:** JUnit 5, Mockito
 **Инфраструктура:** Docker, Docker Compose
 **Документация:** Swagger UI (OpenAPI 3)

## Реализованный функционал
 Регистрация и авторизация пользователей (JWT).
 Пополнение баланса (депозит).
 Переводы денег по номеру телефона получателя.
 Защита от Race Condition (пессимистичная блокировка строк БД с защитой от deadlock).
 Идемпотентность переводов (защита от двойного списания при повторных запросах).
 История транзакций.
 Глобальная обработка ошибок (RestControllerAdvice) с кастомными бизнес-исключениями.

## Как запустить проект (через Docker)

1. Установите [Docker] (https://www.docker.com/) и Docker Compose.
2. Клонируйте репозиторий:
   git clone https://github.com/Akto1/fintech-app.git
   cd fintech-app
   
В корне проекта есть файл docker-compose.yml (В целях безопасности пароли вымышлены)

Запустите сборку и старт контейнеров:
```
docker-compose up --build

Приложение будет доступно на http://localhost:8080
```

 Документация API (Swagger)
После запуска приложения, интерактивная документация доступна по ссылке:
```
👉 http://localhost:8080/swagger-ui/index.html
```
(Здесь вы можете тестировать эндпоинты прямо из браузера).

 Тестирование
В проекте написаны юнит-тесты с использованием JUnit и Mockito. Запуск:
```
mvn test
```

 Основные эндпоинты
 
POST /api/register — Регистрация нового пользователя.

POST /api/login — Авторизация, получение JWT токена.

POST /api/deposit — Пополнение баланса.

POST /api/transfer — Перевод средств (требует JWT + Idempotency-Key).

GET /api/myprofile — Получение информации о профиле.

GET /api/history — История транзакций.
