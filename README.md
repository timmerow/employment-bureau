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

Подключение к базе будет вынесено в отдельный класс на следующем этапе разработки.

Планируемые параметры:

```text
url: jdbc:mysql://localhost:3306/employment_bureau
user: root
password:
```

## Запуск

```powershell
mvn javafx:run
```

## Сборка

```powershell
mvn package
```

## Тестовые пользователи

Пока не добавлены.
