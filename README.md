# ORM Academy

Итоговый проект по дисциплине «ORM-фреймворки для Java».

Приложение представляет собой учебную платформу для управления онлайн-курсами.

## Возможности

- Создание курсов, модулей и уроков.
- Управление студентами и преподавателями.
- Запись студентов на курсы.
- Выдача и проверка домашних заданий.
- Создание и прохождение тестов.
- Просмотр результатов обучения.
- Расписание занятий, отзывы и прогресс студентов.

## Технологии

Java 17, Spring Boot, Spring Data JPA, Hibernate, PostgreSQL,
Maven, Swagger, JUnit 5, H2, Docker.

## Структура проекта

- `entity` — сущности базы данных;
- `repository` — работа с базой данных;
- `service` — бизнес-логика;
- `controller` — REST API;
- `dto` — данные запросов;
- `exception` — обработка ошибок;
- `config` — начальные данные.

Модель содержит 17 JPA-сущностей. Реализованы связи OneToOne,
OneToMany, ManyToOne и ManyToMany.

Для записи студентов используется отдельная сущность Enrollment,
которая хранит дату и статус записи. Связанные коллекции загружаются
лениво. Работа с ними выполняется внутри транзакций сервисного слоя.

## Запуск приложения

Для запуска необходимы Java 17, Maven и Docker.

Создать файл `.env` на основе `.env.example` и указать пароль БД.

Запустить PostgreSQL:

```bash
docker compose up -d
```

Запустить приложение:

```bash
mvn spring-boot:run
```

Также приложение можно запустить через OrmApplication в IntelliJ IDEA.

Запуск приложения и базы данных в Docker:

```bash
docker compose --profile app up -d --build
```

Основная база данных работает на порту 5433.
Приложение запускается на порту 8080.

При первом запуске автоматически создаются демонстрационные данные.

## REST API

Swagger: http://localhost:8080/swagger-ui/index.html

CRUD-операции доступны для следующих ресурсов:

- `/api/users`
- `/api/profiles`
- `/api/categories`
- `/api/tags`
- `/api/courses`
- `/api/modules`
- `/api/lessons`
- `/api/assignments`
- `/api/quizzes`
- `/api/questions`
- `/api/answer-options`
- `/api/schedules`

Основные операции:

- `POST /api/courses/{id}/enroll?user={userId}` — запись на курс.
- `DELETE /api/courses/{id}/enroll?user={userId}` — отмена записи.
- `GET /api/courses/{id}/students` — список студентов курса.
- `GET /api/users/{id}/courses` — курсы студента.
- `POST /api/assignments/{id}/submit` — отправка решения.
- `PUT /api/submissions/{id}/grade` — выставление оценки.
- `GET /api/assignments/{id}/submissions` — решения задания.
- `GET /api/users/{id}/assignments` — решения студента.
- `GET /api/quizzes/{id}/take` — получение вопросов.
- `POST /api/quizzes/{id}/submit` — прохождение теста.
- `GET /api/quizzes/{id}/results` — результаты теста.
- `GET /api/users/{id}/quiz-results` — результаты студента.
- `GET /api/courses/{id}/reviews` — отзывы.
- `PUT /api/courses/{id}/reviews` — добавление или изменение отзыва.
- `PUT /api/lessons/{id}/progress` — обновление прогресса.
- `GET /api/users/{id}/progress` — прогресс студента.

Пример отправки домашнего задания:

```json
{
  "studentId": 3,
  "content": "Assignment solution"
}
```

Пример выставления оценки:

```json
{
  "teacherId": 1,
  "score": 90,
  "feedback": "Good work"
}
```

Актуальные ID можно получить через GET-запросы в Swagger.

Предусмотрены проверки входных данных, обработка отсутствующих
объектов и конфликтов при повторной записи или отправке решения.
Полноценная аутентификация в рамках учебного проекта не реализована.

## Тестирование

```bash
mvn clean test
```

Реализовано 25 тестов: 5 модульных и 20 интеграционных.

Проверяются CRUD-операции, запись на курс, выполнение заданий,
расчёт результатов тестирования, валидация и ленивая загрузка.

Для тестирования используется отдельный профиль test с базой H2.
Основное приложение использует PostgreSQL с профилем dev.

Автоматическая сборка и тестирование настроены через GitHub Actions.
Для проверки стиля кода используется Checkstyle.
