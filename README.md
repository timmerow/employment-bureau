# Бюро по трудоустройству

Простое desktop-приложение для курсового проекта по базам данных.

## Стек

- Java 17
- JavaFX
- JDBC
- MySQL/MariaDB
- Maven

## Структура проекта

- `src/java` — исходный код Java
- `src/resources` — настройки приложения

## База данных

База данных называется `employment_bureau`.

Импортировать структуру нужно из файла основной папки проекта:

```text
../employment_bureau.sql
```

Перед запуском MySQL/MariaDB должна быть запущена, а база данных должна быть импортирована.

Файл `employment_bureau.sql` уже содержит стартовые данные для проверки приложения: роли, справочники, администратора, работодателей, соискателей и связи соискателей с профессиями.

## Настройка подключения

Настройки подключения находятся в файле:

```text
src/resources/db.properties
```

Пример настроек:

```text
url=jdbc:mysql://localhost:3306/employment_bureau?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC
user=root
password=
```

Если в MySQL/MariaDB используется другой пользователь или пароль, нужно изменить этот файл.

## Запуск через Maven

Основная команда запуска:

```powershell
mvn javafx:run
```

Если обычный `mvn` не найден в PATH, можно использовать Maven из IntelliJ IDEA и JDK 17:

```powershell
$env:JAVA_HOME='C:\Program Files\Eclipse Adoptium\jdk-17.0.19.10-hotspot'
$env:Path="$env:JAVA_HOME\bin;$env:Path"
& 'C:\Program Files\JetBrains\IntelliJ IDEA 2025.3.2\plugins\maven\lib\maven3\bin\mvn.cmd' javafx:run
```

## Сборка

Проверка компиляции:

```powershell
mvn compile
```

Сборка проекта:

```powershell
mvn package
```

После сборки JAR-файлы находятся в папке:

```text
target/
```

Обычный JAR проекта:

```text
target/employment-bureau-1.0-SNAPSHOT.jar
```

JAR для простого запуска приложения:

```text
target/employment-bureau-1.0-SNAPSHOT-app.jar
```

Запуск собранного JAR:

```powershell
java -jar target\employment-bureau-1.0-SNAPSHOT-app.jar
```

Для запуска нужна JDK 17. Если запуск через обычный JAR без суффикса `-app` не работает, используйте `mvn javafx:run` или JAR `target/employment-bureau-1.0-SNAPSHOT-app.jar`.

## Возможности

- регистрация и авторизация пользователей;
- роли: администратор, работодатель, соискатель;
- профиль пользователя;
- администрирование пользователей;
- управление работодателями и соискателями;
- справочники профессий и видов деятельности;
- вакансии;
- отклики;
- документы трудоустройства;
- простые отчёты и сводки.

Обычная регистрация доступна только для ролей `Соискатель` и `Работодатель`. Администратор создаётся не через обычную форму регистрации.

## Тестовые пользователи

После импорта `employment_bureau.sql` доступны пользователи:

```text
Администратор:
admin / Admin123!

Работодатель 1:
employer1 / Employer123!

Работодатель 2:
employer2 / Employer123!

Соискатель 1:
applicant1 / Applicant123!

Соискатель 2:
applicant2 / Applicant123!
```

## Ручная проверка

1. Импортировать `employment_bureau.sql`.
2. Проверить `src/resources/db.properties`.
3. Запустить приложение.
4. Войти администратором.
5. Проверить справочники.
6. Проверить работодателей.
7. Проверить соискателей.
8. Войти работодателем и создать вакансию.
9. Войти соискателем и создать отклик.
10. Войти работодателем и подтвердить отклик.
11. Войти администратором и создать документ трудоустройства.
12. Проверить, что вакансия закрылась.
13. Проверить отчёты.
