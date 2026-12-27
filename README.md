# Телефонный справочник

Веб-версия на Spring Boot 4, Spring MVC, Spring JDBC и React 19 с Vite.
Контакт содержит фамилию, имя и до трёх телефонов. Первый номер обязателен.
Поиск работает по части фамилии, имени или любого номера. У каждого контакта свой ID, поэтому можно отдельно изменять и удалять тёзок.

## Запуск готового JAR

Нужна Java 21. Для запуска с локальной базой H2 из корня проекта выполните

```sh
java -jar phonebook.jar --spring.profiles.active=h2
```

Откройте http://localhost:8080. Интерфейс уже входит в готовый JAR.
Приложение использует файл `data/contacts_db.mv.db` относительно текущей папки. Если его нет, создаётся пустая база. Закройте консольную версию перед открытием того же файла. Сделайте копию базы, если хотите сохранить исходные записи без изменений.

## Запуск из исходников

Нужны JDK 21, Node.js 22.12+ и Docker Compose для PostgreSQL.
В Windows PowerShell используйте `.\gradlew.bat` вместо `./gradlew`.

В первом терминале из корня проекта запустите базу и сервер

```sh
docker compose up -d --wait
./gradlew bootRun
```

Во втором терминале запустите интерфейс

```sh
cd frontend
npm ci
npm run dev
```

Откройте http://localhost:5173. Vite направляет запросы с префиксом /contact на http://127.0.0.1:8080. Адрес API можно изменить через CONTACT_API_TARGET.

По умолчанию Spring подключается к PostgreSQL на localhost:5432. База, пользователь и пароль для локальной разработки — `contacts`. Параметры подключения переопределяются через DB_URL, DB_USER и DB_PASSWORD. Таблица создаётся из schema.sql при старте. Данные хранятся в томе Docker. Команда `docker compose down` останавливает базу с сохранением тома.

PostgreSQL запускается с пустым справочником. Автоматического переноса записей из H2 нет. Чтобы использовать прежнюю базу без Docker, в первом терминале выполните только

```sh
./gradlew bootRun --args='--spring.profiles.active=h2'
```

## Сборка и тестирование

```sh
npm --prefix frontend ci
npm --prefix frontend run build
./gradlew clean build
java -jar build/libs/phonebook.jar --spring.profiles.active=h2
```

Задача bootJar включает содержимое frontend/dist, если оно собрано. После изменений React пересоберите фронтенд перед сборкой JAR. Для запуска только тестов выполните `./gradlew test`. Тесты API работают с отдельной базой H2 в памяти.

Прежнее консольное приложение запускается через `./gradlew console`.

## REST API

| Метод | Путь | Результат |
| --- | --- | --- |
| GET | /contact/all | Список по фамилии, имени и первому номеру |
| GET | /contact/all?q=123 | Поиск |
| GET | /contact/{id} | Контакт по ID |
| POST | /contact | Создание, HTTP 201 |
| PUT | /contact/{id} | Полная замена полей |
| DELETE | /contact/{id} | Удаление, HTTP 204 |

Пример тела POST и PUT

```json
{"lastName":"Иванов","firstName":"Иван","phone1":"+79990000000","phone2":null,"phone3":null}
```

При ошибке заполнения сервер возвращает HTTP 400, при отсутствии контакта — HTTP 404. Текст ошибки передаётся в поле message.
