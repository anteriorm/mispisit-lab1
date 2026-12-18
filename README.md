# VR-Tourney — 0.0.6

**Учебная платформа управления турнирами и новостями VR-спорта**

Лабораторная работа №6 по дисциплине «Методы и средства проектирования информационных систем»  
ИСТбд-41 · Клянченков Михаил и Пирогов Павел

[Репозиторий](https://github.com/anteriorm/mispisit-lab1) · [Сборки GitHub Actions](https://github.com/anteriorm/mispisit-lab1/actions) · [История версий](CHANGELOG.md)

## О проекте

VR-Tourney объединяет соревнования и новости VR-спорта в одном веб-приложении. Организатор создаёт турниры, редактор публикует новости, зритель просматривает карточки, даты и уведомления. Данные постоянно хранятся в PostgreSQL.

### Что нового в 0.0.6

- Объединены модули турниров и новостей.
- Добавлено описание турнира. У старых записей появляется значение «Не указано».
- Переход на Flyway: миграции при запуске, Hibernate только проверяет схему.
- Реализованы резервное копирование и восстановление PostgreSQL средствами Docker Compose.

## Быстрый запуск

**Требования:** Git, запущенный Docker Desktop (Linux containers), Docker Compose v2, свободный локальный порт 8080.

~~~powershell
git clone --branch lab6 https://github.com/anteriorm/mispisit-lab1.git
cd mispisit-lab1
docker compose pull
docker compose up -d
docker compose ps
~~~

Откройте **http://localhost:8080**. Образ для Linux/AMD64: `ghcr.io/anteriorm/mispisit-lab1:0.0.6`. Публикация этого тега выполняется только после успешной сборки и проверок в Actions. Если пакет ограничен по доступу, потребуется авторизация в GHCR.

### Сборка из исходников

Если образ ещё не опубликован, можно собрать его локально:

~~~powershell
docker build --platform linux/amd64 -t vr-tourney-local:0.0.6 .
$env:APP_IMAGE = "vr-tourney-local:0.0.6"
docker compose pull db
docker compose up -d --pull never
~~~

Для остановки сервисов без потери данных: `docker compose down`. Для диагностики: `docker compose logs --tail=100 app`.

## Возможности приложения

| Раздел | Адрес | Возможности |
|---|---|---|
| Главная | / | Переход к турнирам и новостям |
| Турниры | /tournaments | Список, карточки и создание соревнований |
| Новости | /news | Просмотр и добавление материалов |
| Уведомления | /notifications | События создания турнира и публикации новости |

Название турнира обязательно, выбираются дисциплина, формат и дата. Описание — до 500 символов. Событие сохраняется в одной транзакции с соответствующей записью.

## Архитектура и технологии

~~~text
Браузер ── HTTP / Thymeleaf ── Spring Boot
                                   │
                            Spring Data JPA
                                   │
                             PostgreSQL 16
                      Flyway Migrations · pg_dump
~~~

| Компонент | Технология |
|---|---|
| Backend | Java 21, Spring Boot 4.1.1, Spring MVC, Spring Data JPA |
| Frontend | Thymeleaf, Bootstrap 5.3.3, CSS |
| База данных | PostgreSQL 16 |
| Миграции | Flyway, версия управляется Spring Boot |
| Сборка и запуск | Maven Wrapper, Docker, Docker Compose |
| CI/CD | GitHub Actions, GitHub Container Registry |

## Миграции базы данных

| Миграция | Назначение |
|---|---|
| V1 | Базовая схема турниров, новостей и уведомлений; совместима с таблицами лабораторной №5 |
| V2 | Поле описания турнира со значением по умолчанию |

Flyway запускается автоматически при старте приложения. История хранится в `flyway_schema_history`. Для существующей базы без истории используется baseline версии 0; V1 не удаляет прежние данные. Старые миграции при следующих выпусках не изменяются.

~~~powershell
docker compose exec db psql -U app -d app -c "SELECT version, description, success FROM flyway_schema_history ORDER BY installed_rank;"
~~~

### Резервное копирование

~~~powershell
docker compose stop app
docker compose run --rm backup
Get-Item .\backup\app.sql
Copy-Item .\backup\app.sql .\backup\before-update.sql
docker compose up -d
~~~

Сохраните отдельный экземпляр резервной копии вне сервера. В Git каталог `backup/` не включается.

### Обновление и восстановление

Перед переходом на новую ветку сделайте резервную копию. Сохраняйте одно и то же имя проекта Compose и один том базы данных. После обновления выполните `docker compose pull`, затем `docker compose up -d`; проверьте историю миграций и карточки.

**Внимание:** restore заменяет содержимое схемы public данными из `backup/app.sql`. Остановите приложение, проверьте нужную копию, сохраните текущую базу отдельно, затем восстановите.

~~~powershell
docker compose stop app
docker compose up -d db
docker compose run --rm restore
docker compose up -d
~~~

Не выполняйте `docker compose down -v` для рабочей базы. Проверка полного восстановления проводится на отдельном тестовом томе в CI.

## Проверка и публикация

Workflow [release.yml](.github/workflows/release.yml) запускается при push в ветку выпуска и выполняет:

1. Сборку Docker-образа для linux/amd64.
2. Обновление реальной схемы лабораторной №5 с тестовыми данными.
3. Проверку HTTP-страниц, данных и истории Flyway.
4. Создание резервной копии, восстановление в пустой тестовой базе и повторную проверку данных.
5. Чистый запуск на отдельной пустой базе.
6. Публикацию нового тега в GHCR, только если все проверки прошли. Существующий тег не перезаписывается.

Результаты и HTML-отчёты проверок доступны в [GitHub Actions](https://github.com/anteriorm/mispisit-lab1/actions). Само наличие workflow не подтверждает успешную сборку — смотрите итог конкретного запуска.

## Структура репозитория

~~~text
src/main/java/ru/vrtourney/     контроллеры, сервисы, модели, репозитории
src/main/resources/templates/   веб-страницы
src/main/resources/db/migration SQL-миграции
src/test/                       автоматические тесты
scripts/                       проверка выпуска в CI
.github/workflows/              автоматическая сборка и публикация
docker-compose.yml              приложение, БД, backup и restore
Dockerfile                     сборка контейнера
~~~

## Ограничения

Учебное приложение предназначено для локального запуска. Роли организатора, редактора и зрителя условные; полноценная система аккаунтов и разграничение доступа не реализованы. Турнирная сетка и импорт RSS относятся к следующей версии. Доступ к БД и HTTP ограничен настройками локального Compose. Для публичной эксплуатации нужны отдельная аутентификация, HTTPS, управление секретами и дополнительные проверки безопасности.
