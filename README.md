# Бюро по трудоустройству

Простое desktop-приложение для курсового проекта по базам данных.

## Стек

- Java 17
- JavaFX
- JDBC
- MySQL/MariaDB
- Maven

## База данных

База называется `employment_bureau`.

Импортировать структуру можно из файла:

```text
../employment_bureau.sql
```

Перед запуском нужно убедиться, что MySQL/MariaDB запущена и база импортирована.

## Настройка подключения

Настройки подключения находятся в файле:

```text
src/main/resources/db.properties
```

Минимальные параметры:

```text
url=jdbc:mysql://localhost:3306/employment_bureau?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC
user=root
password=
```

Если в MySQL/MariaDB используется другой пользователь или пароль, нужно изменить этот файл.

## Запуск

```powershell
mvn javafx:run
```

При запуске открывается окно входа. Для входа пользователь должен уже существовать в таблице `users`.

Пароль в `users.password_hash` должен быть сохранён в виде хэша, созданного тем же алгоритмом, что и `PasswordUtil`.

В окне входа доступен переход к регистрации. Обычная регистрация разрешена только для ролей `Соискатель` и `Работодатель`; администратор создаётся не через обычную форму.

## Проверка сборки

```powershell
mvn compile
```

Проверка подключения к БД выполняется классом:

```text
ru.course.employmentbureau.db.DatabaseConnectionCheck
```

## Сборка

```powershell
mvn package
```

## Тестовые пользователи

Пока не добавлены.
