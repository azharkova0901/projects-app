# Project Desk — вариант 10 «Проекты»

**Практическое занятие 7.** Индивидуальный CRUD-проект на Spring Boot: управление портфелем проектов (название, руководитель, дедлайн).

![Главная страница приложения](docs/screenshot-main.png)

## Тема варианта

| Параметр | Значение |
|---|---|
| № варианта | 10 |
| Тематика | Проекты |
| Таблица | `projects` |
| Столбцы | `id`, `project_name`, `manager`, `deadline` |

## Соответствие заданию

| Требование | Реализация |
|---|---|
| Maven, Java 21 | `pom.xml`, `<java.version>21</java.version>` |
| Spring Boot 3.5.x | `3.5.16` |
| Group / Artifact | `mpt.it` / `projects-app` |
| Spring Web | `spring-boot-starter-web` |
| Spring Data JPA | `spring-boot-starter-data-jpa` |
| Thymeleaf | `spring-boot-starter-thymeleaf` |
| H2 Database | `com.h2database:h2` |
| Spring Boot DevTools | `spring-boot-devtools` |
| Своё CSS-оформление | `src/main/resources/static/css/style.css` (без Bootstrap и других CSS-фреймворков) |
| Дополнительно | `spring-boot-starter-validation` — серверная валидация обязательных полей |

## Запуск

Требуется **JDK 21**. Maven устанавливать не нужно: в проекте есть Maven Wrapper (`mvnw`, `mvnw.cmd`).

### Windows

```powershell
cd C:\Users\Админ\Downloads\Курсач\projects-app
.\run.cmd
```

`run.cmd` сам подставляет JDK 21 из `%USERPROFILE%\.jdks\temurin-21.0.13.1+2` (если он там есть) и запускает `spring-boot:run`. Можно использовать и стандартный wrapper:

```powershell
$env:JAVA_HOME = "$env:USERPROFILE\.jdks\temurin-21.0.13.1+2"
.\mvnw.cmd spring-boot:run
```

### Linux / macOS

```bash
cd projects-app
JAVA_HOME=/path/to/jdk-21 ./mvnw spring-boot:run
```

После старта откройте **<http://localhost:8080/items>**. Корень <http://localhost:8080/> перенаправляет на `/items`.

### Тесты и сборка

```powershell
.\run.cmd test                 # 11 тестов: контекст, схема БД, CRUD, валидация, 404
.\run.cmd clean package        # сборка target/projects-app-0.0.1-SNAPSHOT.jar
```

Запуск собранного JAR (нужен JDK 21; на этой машине он лежит в `%USERPROFILE%\.jdks\temurin-21.0.13.1+2`):

```powershell
& "$env:USERPROFILE\.jdks\temurin-21.0.13.1+2\bin\java.exe" -jar target\projects-app-0.0.1-SNAPSHOT.jar
```

На машине с JDK 21 в `PATH` достаточно `java -jar target/projects-app-0.0.1-SNAPSHOT.jar`.

### Консоль H2

- URL: <http://localhost:8080/h2-console>
- JDBC URL: `jdbc:h2:mem:testdb`
- Пользователь: `sa`
- Пароль: пустой

База данных in-memory (`jdbc:h2:mem:testdb`), как требуется в задании: при каждом запуске создаётся заново. Схема создаётся Hibernate благодаря `spring.jpa.hibernate.ddl-auto=update`.

## Структура проекта

```text
projects-app/
├── docs/
│   └── screenshot-main.png          # скриншот итоговой страницы для отчёта
├── src/main/java/mpt/it/projects/
│   ├── ProjectsAppApplication.java  # точка входа Spring Boot
│   ├── controller/
│   │   ├── HomeController.java      # GET / → redirect:/items
│   │   └── ProjectWebController.java# CRUD-контроллер (/items)
│   ├── model/Project.java           # JPA-сущность → таблица projects
│   ├── repository/ProjectRepository.java
│   └── service/ProjectService.java
├── src/main/resources/
│   ├── application.properties       # H2, JPA, H2 console
│   ├── static/css/style.css         # собственное оформление «Project Desk»
│   └── templates/items.html         # Thymeleaf: форма + таблица
├── src/test/java/mpt/it/projects/   # 11 тестов
├── run.cmd                          # запуск на Windows с локальным JDK 21
├── mvnw / mvnw.cmd                  # Maven Wrapper
├── pom.xml
├── ОТВЕТЫ_НА_КОНТРОЛЬНЫЕ_ВОПРОСЫ.md
└── README.md
```

### Модель `Project`

| Поле Java | Тип | Столбец БД | Ограничения |
|---|---|---|---|
| `id` | `Long` | `id` | PK, `IDENTITY` |
| `projectName` | `String` | `project_name` | `NOT NULL`, до 150 символов |
| `manager` | `String` | `manager` | `NOT NULL`, до 120 символов |
| `deadline` | `LocalDate` | `deadline` | `NOT NULL`, формат ISO `yyyy-MM-dd` |

## Маршруты приложения

| Метод | URL | Назначение |
|---|---|---|
| `GET` | `/` | Редирект на `/items` |
| `GET` | `/items` | Список всех проектов, сводка и пустая форма добавления |
| `POST` | `/items/save` | Создание записи (без `id`) или обновление (с `id`); редирект на `/items` |
| `GET` | `/items/edit/{id}` | Форма, предзаполненная данными проекта; 404, если записи нет |
| `GET` | `/items/delete/{id}` | Удаление записи и редирект на `/items` |
| `GET` | `/css/style.css` | Собственная таблица стилей |
| `GET` | `/h2-console` | Веб-консоль H2 |

## Оформление

Интерфейс называется **Project Desk** и стилизован под рабочий стол руководителя портфеля проектов: тёплая «бумажная» основа с тонкой сеткой, тёмная хвойная панель сводки, коралловый акцент для действий редактирования и удаления, шрифты с засечками для заголовков и моноширинные подписи. Всё оформление написано в одном собственном файле `style.css` (CSS-переменные, Grid/Flexbox, адаптивность, состояния `:hover`/`:focus-visible`, анимации с учётом `prefers-reduced-motion`), сторонние UI-библиотеки не используются.

Элементы интерфейса:

- шапка с названием и отметкой «Вариант 10 · projects»;
- hero-блок с заголовком и сводкой: всего проектов, ближайший дедлайн, число уникальных руководителей;
- форма слева: поля «Название проекта», «Руководитель», «Дедлайн», сообщения валидации, кнопка «Добавить в реестр» / «Сохранить изменения» / «Отменить»;
- реестр справа: таблица `ID · Проект · Руководитель · Дедлайн · Действия`, плашка выбранной при редактировании строки, пустое состояние до добавления первой записи;
- подтверждение удаления через `confirm()`.

## Проверка работы (задание 5.1)

CRUD проверен двумя способами: автоматическими тестами (`MockMvc` + H2) и «живыми» HTTP-запросами к запущенному приложению на порту 8080.

| Сценарий | Как проверено | Результат |
|---|---|---|
| Добавление записи | `POST /items/save` с названием, руководителем и датой; затем `GET /items` | 302 → `/items`, запись появилась в таблице, `id` присвоен |
| Отображение списка | `GET /items` | 200, все записи и даты в формате `ДД.ММ.ГГГГ`, сводка пересчитана |
| Редактирование | `GET /items/edit/{id}` → проверка предзаполнения → `POST /items/save` с `id` | 302 → `/items`, поля изменились, дубликат не создан |
| Удаление | `GET /items/delete/{id}` → `GET /items` | 302 → `/items`, запись исчезла |
| Валидация | `POST /items/save` с пустыми полями | 200, три сообщения об ошибках, запись не сохранена |
| Несуществующая запись | `GET /items/edit/999999` | 404 |
| Схема БД | запрос к `information_schema.columns` | таблица `projects` содержит ровно `id`, `project_name`, `manager`, `deadline` |

Итог автоматических тестов: **11 тестов, 0 ошибок, 0 пропусков** (`Tests run: 11, Failures: 0, Errors: 0, Skipped: 0`).

Скриншот итоговой страницы с пятью проектами: [`docs/screenshot-main.png`](docs/screenshot-main.png). Демо-записи на скриншоте добавлены через форму; автозаполнения в коде нет — после каждого запуска реестр пуст, так как H2 работает в памяти.

## Контрольные вопросы

Ответы на все шесть контрольных вопросов вынесены в отдельный файл: [ОТВЕТЫ_НА_КОНТРОЛЬНЫЕ_ВОПРОСЫ.md](ОТВЕТЫ_НА_КОНТРОЛЬНЫЕ_ВОПРОСЫ.md).

## Примечание к практике 8

Проект готов к продолжению: на следующем занятии добавляются Spring Security, аутентификация и роли. Сейчас в `pom.xml` намеренно нет зависимости Spring Security, а удаление сделано через `GET`-ссылку, как в задании.
