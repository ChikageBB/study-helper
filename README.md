[![Review Assignment Due Date](https://classroom.github.com/assets/deadline-readme-button-22041afd0340ce965d47ae6ef1cefeee28c7c493a6346c4f15d667ab976d596c.svg)](https://classroom.github.com/a/gYdPT_hR)

# StudyHelper

Веб-приложение для взаимопомощи студентов: вопросы по предметам, обмен учебными материалами, рейтинг помощников.

## Стек

- **Java 17**, **Spring Boot 3.3.5**
- **Spring MVC** + **Freemarker** (MPA) и **REST API** (`/api/**`) с **OpenAPI / Swagger UI**
- **Spring Security** — форменная аутентификация, BCrypt, роли `USER` / `MODERATOR`, CSRF
- **Spring Data JPA** + **Hibernate**, ручные **JPQL**-запросы и **CriteriaBuilder** (фильтр предметов по факультету/семестру), подзапрос (топ пользователей по репутации)
- **PostgreSQL** + **Liquibase** (миграции в `db/changelog/`)
- **Redis** + Spring Cache (`@Cacheable` на справочниках)
- **OkHttp** — внешний REST API Mailgun для приветственных писем и уведомлений (без SDK)
- **Lombok**, **Bean Validation**, AJAX на vanilla JS

## Функциональность

- Регистрация / вход, личный кабинет с аватаром
- Каталог дисциплин с поиском и фильтрами, подписка с уровнем владения (`LEARNING` / `KNOWS` / `EXPERT`)
- Форум вопросов: создание, ответы, принятие лучшего ответа → начисление репутации автору
- Библиотека материалов: загрузка файлов / ссылок на видео, скачивание, отзывы с рейтингом 1–5
- Модераторская роль: редактирование / удаление чужих материалов и предметов
- REST API с полным CRUD по материалам (документация — `/swagger-ui`)
- Глобальный обработчик ошибок: HTML-страница для MVC, JSON для AJAX и `/api/**`

## Запуск

```bash
# 1. PostgreSQL и Redis локально (или docker-compose)
# 2. Настроить application.yaml (БД, Mailgun)
mvn spring-boot:run
```

Приложение поднимется на `http://localhost:8080`, Swagger — `/swagger-ui`.