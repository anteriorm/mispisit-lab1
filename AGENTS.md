# AGENTS.md
Java 21, Spring Boot 4.1.1, Thymeleaf, PostgreSQL 16, Flyway.
Сборка: ./mvnw clean package -DskipTests; Windows — mvnw.cmd clean package -DskipTests.
Запуск: docker compose up -d, http://localhost:8080. Проверка: docs/testing.md.
Код: src/main/java/ru/vrtourney, шаблоны и миграции src/main/resources, документация docs/.
Не редактируйте старые миграции; добавляйте новую. Не перезаписывайте образы прошлых версий. Не коммитьте backup/, секреты и реальные персональные данные. Внешние материалы только через безопасный импорт и ручное одобрение. Перед Pull Request проведите проверку, зафиксируйте непроверенные сценарии.
