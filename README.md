# ORM Academy

Учебная платформа для управления онлайн-курсами.

Итоговый проект по дисциплине «ORM-фреймворки для Java».

## Описание проекта

Приложение позволяет создавать курсы, организовывать учебные материалы,
записывать студентов на обучение, выдавать и проверять домашние задания,
проводить тестирование и отслеживать прогресс.

## Стек технологий

- Java 17
- Spring Boot 3.3.5
- Spring Data JPA, Hibernate
- PostgreSQL 16
- Maven
- Swagger / OpenAPI
- JUnit 5, Spring Boot Test, H2
- Docker Compose
- GitHub Actions

## Архитектура

Приложение разделено на следующие пакеты:

| Пакет | Назначение |
|---|---|
| entity | JPA-сущности и перечисления |
| repository | Репозитории Spring Data JPA |
| service | CRUD и бизнес-логика |
| controller | REST API |
| dto | Объекты входных запросов |
| exception | Централизованная обработка ошибок |
| config | Демонстрационные данные |

Общие CRUD-операции вынесены в CrudService и CrudController.
Бизнес-операции обучения реализованы в LearningService.
Сервисы управляют транзакциями, контроллеры принимают запросы,
а репозитории отвечают за доступ к базе данных.

## Модель данных

В проекте реализовано 17 JPA-сущностей:

1. User — пользователь.
2. Profile — профиль пользователя.
3. Category — категория курса.
4. Tag — тег курса.
5. Course — курс.
6. Enrollment — запись студента на курс.
7. Module — модуль курса.
8. Lesson — урок.
9. Assignment — домашнее задание.
10. Submission — решение студента.
11. Quiz — тест.
12. Question — вопрос теста.
13. AnswerOption — вариант ответа.
14. QuizSubmission — результат тестирования.
15. CourseReview — отзыв о курсе.
16. LessonProgress — прогресс студента.
17. LessonSchedule — расписание уроков.

### Схема связей

```mermaid
erDiagram
    USER ||--o| PROFILE : has
    USER ||--o{ COURSE : teaches
    CATEGORY ||--o{ COURSE : contains
    COURSE }o--o{ TAG : tagged
    USER ||--o{ ENROLLMENT : enrolls
    COURSE ||--o{ ENROLLMENT : includes
    COURSE ||--o{ MODULE : contains
    MODULE ||--o{ LESSON : contains
    LESSON ||--o{ ASSIGNMENT : includes
    ASSIGNMENT ||--o{ SUBMISSION : receives
    USER ||--o{ SUBMISSION : submits
    MODULE ||--o{ QUIZ : contains
    QUIZ ||--o{ QUESTION : contains
    QUESTION ||--o{ ANSWER_OPTION : includes
    QUIZ ||--o{ QUIZ_SUBMISSION : receives
    USER ||--o{ QUIZ_SUBMISSION : takes
    COURSE ||--o{ COURSE_REVIEW : receives
    USER ||--o{ COURSE_REVIEW : writes
    LESSON ||--o{ LESSON_PROGRESS : tracks
    USER ||--o{ LESSON_PROGRESS : completes
    LESSON ||--o{ LESSON_SCHEDULE : scheduled
```

Используются связи OneToOne, OneToMany, ManyToOne и ManyToMany.
Запись на курс оформлена отдельной сущностью Enrollment, поскольку
она хранит дату регистрации и статус обучения.

Для связанных коллекций применяется FetchType.LAZY.
Open Session in View отключён. Чтение связанных данных и
формирование ответов выполняются внутри транзакций сервисного слоя.
Для снижения числа дополнительных запросов настроен batch fetching.

Уникальность email, записи на курс, решения задания, отзыва и прогресса
поддерживается ограничениями базы данных.

Каскадное удаление применяется к зависимым элементам структуры курса.
Если существуют связанные результаты или записи студентов,
удаление может быть отклонено с HTTP 409.

## Запуск

### Необходимое ПО

- JDK 17 или выше
- Maven 3.9+ или встроенный Maven IntelliJ IDEA
- Docker Desktop с Docker Compose

Все Java-зависимости автоматически загружаются Maven из pom.xml.

### Настройка окружения

Скопируйте `.env.example` в `.env` и задайте собственный пароль БД.

PowerShell:

```powershell
Copy-Item .env.example .env
```

Linux/macOS:

```bash
cp .env.example .env
```

Переменные окружения:

| Переменная | Назначение |
|---|---|
| DB_USER | Пользователь PostgreSQL |
| DB_PASSWORD | Пароль PostgreSQL |
| DB_URL | JDBC URL, при необходимости |

Файл .env исключён из Git. Реальные пароли не должны попадать в репозиторий.

### Вариант 1. Запуск из IDE

```bash
docker compose up -d
mvn spring-boot:run
```

Также можно запустить класс OrmApplication в IntelliJ IDEA.

PostgreSQL доступен на localhost:5433, приложение — на localhost:8080.

### Вариант 2. Запуск полностью в Docker

```bash
docker compose --profile app up -d --build
```

Остановить контейнеры:

```bash
docker compose --profile app down
```

Данные PostgreSQL сохраняются в Docker volume.

## API

Swagger UI:

http://localhost:8080/swagger-ui/index.html

OpenAPI JSON:

http://localhost:8080/v3/api-docs

### CRUD-операции

Для каждого ресурса доступны GET, GET по ID, POST, PUT и DELETE.

| Ресурс | URL |
|---|---|
| Пользователи | /api/users |
| Профили | /api/profiles |
| Категории | /api/categories |
| Теги | /api/tags |
| Курсы | /api/courses |
| Модули | /api/modules |
| Уроки | /api/lessons |
| Задания | /api/assignments |
| Тесты | /api/quizzes |
| Вопросы | /api/questions |
| Ответы | /api/answer-options |
| Расписание | /api/schedules |

Например, POST /api/users:

```json
{
  "name": "Student",
  "email": "newstudent@example.com",
  "role": "STUDENT"
}
```

### Операции обучения

| Метод | URL | Назначение |
|---|---|---|
| POST | /api/courses/{id}/enroll?user={userId} | Записаться на курс |
| DELETE | /api/courses/{id}/enroll?user={userId} | Отписаться |
| GET | /api/courses/{id}/students | Студенты курса |
| GET | /api/users/{id}/courses | Курсы студента |
| POST | /api/assignments/{id}/submit | Отправить решение |
| PUT | /api/submissions/{id}/grade | Оценить решение |
| GET | /api/assignments/{id}/submissions | Решения задания |
| GET | /api/users/{id}/assignments | Решения студента |
| GET | /api/quizzes/{id}/take | Получить вопросы теста |
| POST | /api/quizzes/{id}/submit | Пройти тест |
| GET | /api/quizzes/{id}/results | Результаты теста |
| GET | /api/users/{id}/quiz-results | Результаты студента |
| PUT | /api/courses/{id}/reviews | Оставить или обновить отзыв |
| GET | /api/courses/{id}/reviews | Отзывы курса |
| PUT | /api/lessons/{id}/progress | Обновить прогресс |
| GET | /api/users/{id}/progress | Прогресс студента |

### HTTP-коды

- 200 — успешный запрос.
- 201 — объект создан.
- 204 — объект удалён.
- 400 — некорректные данные.
- 403 — нарушение правил бизнес-логики.
- 404 — объект не найден.
- 409 — конфликт или повторная запись.

Для проверки ролей используются идентификаторы пользователей.
Полноценная аутентификация и авторизация не входят в базовый
учебный функционал. Приложение не предназначено для публичного
использования без добавления механизмов безопасности.

## Сценарий проверки

При первом запуске с профилем dev создаются демонстрационные
пользователи, курсы, модули, уроки, задания, тесты и результаты.

1. Получить список пользователей через GET /api/users.
2. Получить структуру курса через GET /api/courses.
3. Записать второго студента на курс.
4. Отправить решение через POST /api/assignments/{id}/submit.
5. Выставить оценку через PUT /api/submissions/{id}/grade.
6. Получить вопросы теста через GET /api/quizzes/{id}/take.
7. Отправить выбранные ответы через POST /api/quizzes/{id}/submit.
8. Проверить результаты студента.

Пример отправки задания:

```json
{
  "studentId": 3,
  "content": "My assignment solution"
}
```

Пример оценивания:

```json
{
  "teacherId": 1,
  "score": 90,
  "feedback": "Good work"
}
```

Пример прохождения теста:

```json
{
  "studentId": 3,
  "answers": {
    "1": [1]
  }
}
```

Идентификаторы необходимо уточнять через GET-запросы.
Оценка теста рассчитывается как процент правильно отвеченных вопросов.
Для вопросов с несколькими ответами требуется точное совпадение
набора выбранных и правильных вариантов.

## Тестирование

```bash
mvn clean test
```

В проекте предусмотрено 25 автоматических тестов:

- 5 модульных тестов расчёта результата тестирования;
- 20 интеграционных тестов CRUD, REST API и бизнес-логики.

Интеграционные тесты запускают Spring Boot с профилем test
и используют отдельную H2 Database в режиме PostgreSQL.
Рабочие данные при тестировании не изменяются.

Проверяются создание, чтение, изменение и удаление объектов,
валидация, повторная запись на курс, повторная отправка задания,
оценивание, прохождение теста, отзывы и прогресс.

Отдельный тест демонстрирует LazyInitializationException после
отсоединения сущности от контекста персистентности и корректное
получение данных внутри транзакционного сервиса.

## Автоматизация

GitHub Actions автоматически выполняет сборку, тестирование,
базовую проверку стиля кода, сборку Docker-образа и проверку
доступности REST API с PostgreSQL.

Конфигурация находится в .github/workflows/ci.yml.