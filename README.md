# Бюро по трудоустройству

## База данных

Перед запуском нужно импортировать базу данных из файла:

```text
../employment_bureau.sql
```

База данных должна называться:

```text
employment_bureau
```

Настройки подключения находятся в файле:

```text
src/resources/db.properties
```

Если в MySQL используется другой логин или пароль, нужно изменить этот файл.

## Запуск через Maven

Запуск приложения:

```powershell
mvn javafx:run
```

Сборка проекта:

```powershell
mvn package
```

## Тестовые пользователи

```text
admin / Admin123!

employer1 / Employer123!
employer2 / Employer123!

applicant1 / Applicant123!
applicant2 / Applicant123!
applicant3 / Applicant123!
```
