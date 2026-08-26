# MiniDB

**MiniDB** — учебная реляционная СУБД, написанная на Java. Проект реализует основные этапы обработки SQL-запроса: от разбора SQL-строки до построения плана выполнения и чтения данных из собственного файлового хранилища.

Система работает по клиент-серверной модели: SQL-запросы отправляются на сервер через TCP, проходят полный пайплайн обработки и выполняются с использованием собственного storage layer.

## Возможности

* создание таблиц через `CREATE TABLE`
* вставка данных через `INSERT INTO`
* выполнение `SELECT`
* поддержка `SELECT *`
* выбор отдельных колонок
* фильтрация через `WHERE`
* операторы сравнения:

  * `=`
  * `!=`
  * `<>`
  * `<`
  * `>`
  * `<=`
  * `>=`
* логические операторы `AND` и `OR`
* собственный Lexer и Parser
* построение AST
* семантический анализ
* построение логического плана
* построение физического плана
* Volcano-модель выполнения `open() / next() / close()`
* файловое хранение таблиц
* страничная организация данных
* Buffer Pool Manager
* алгоритмы вытеснения LRU и Clock
* сохранение данных между перезапусками
* TCP server и CLI client
* Hash Index
* B+ Tree Index
* автоматические unit и integration тесты

## Архитектура

SQL-запрос проходит через полный pipeline:

```text
SQL
 │
 ▼
Lexer
 │
 ▼
Parser
 │
 ▼
AST
 │
 ▼
Semantic Analyzer
 │
 ▼
Query Tree
 │
 ▼
Planner
 │
 ▼
Logical Plan
 │
 ▼
Optimizer
 │
 ▼
Physical Plan
 │
 ▼
Executor Factory
 │
 ▼
Volcano Executors
 │
 ▼
Storage / Index
```

Главной точкой обработки запросов является `SqlProcessor`.

## Основные компоненты

### Lexer

Разбивает SQL-строку на токены:

```sql
SELECT name FROM users WHERE id > 10;
```

### Parser

На основе токенов строит AST и поддерживает основные операции:

```sql
CREATE TABLE
INSERT INTO
SELECT
```

### Semantic Analyzer

Преобразует AST в семантически подготовленное дерево запроса `QueryTree` и связывает запрос с объектами каталога.

### Planner

Преобразует `QueryTree` в логический план.

Например:

```text
Project
   │
Filter
   │
Scan
```

### Optimizer

Преобразует логический план в физический.

На текущем этапе используется прямое сопоставление логических и физических операторов.

### Executors

Выполнение построено по Volcano Iterator Model:

```java
open()
next()
close()
```

Реализованы:

* `CreateTableExecutor`
* `InsertExecutor`
* `SeqScanExecutor`
* `FilterExecutor`
* `ProjectExecutor`
* `HashIndexScanExecutor`
* `BTreeIndexScanExecutor`

## Хранилище

В проекте реализован собственный storage layer.

Он включает:

* страницы `HeapPage`
* сериализацию строк
* файловый менеджер страниц
* Buffer Pool Manager
* dirty pages
* pin/unpin страниц
* алгоритмы вытеснения LRU и Clock

Данные таблиц сохраняются в файлы, поэтому они доступны после перезапуска сервера.

Каталог таблиц, колонок и типов также хранится на диске.

## Индексы

Реализованы два типа индексов:

### Hash Index

Используется для поиска по точному значению.

Реализованы:

* buckets
* overflow pages
* split buckets
* поиск по ключу

### B+ Tree Index

Поддерживает:

* поиск по ключу
* диапазонный поиск
* поиск значений больше заданного
* поиск значений меньше заданного
* обход листьев дерева

## Client / Server

СУБД может работать по TCP.

```text
CLI Client
    │
    │ TCP
    ▼
Database Server
    │
    ▼
SQL Processor
    │
    ▼
Storage
```

Сервер поддерживает клиентские подключения и возвращает результат через простой протокол:

```text
OK
Rows: ...
...
END
```

При ошибке:

```text
ERROR
error message
END
```

## Пример работы

Создание таблицы:

```sql
CREATE TABLE users (
    id INT,
    name STRING
);
```

Добавление данных:

```sql
INSERT INTO users VALUES (1, 'Alice');
INSERT INTO users VALUES (2, 'Bob');
INSERT INTO users VALUES (3, 'Charlie');
```

Получение всех записей:

```sql
SELECT * FROM users;
```

Фильтрация:

```sql
SELECT name FROM users WHERE id > 1;
```

Также поддерживаются составные условия:

```sql
SELECT name FROM users
WHERE id > 1 AND id < 10;
```

## Структура проекта

```text
src/main/java/ru/open/cu/student
│
├── ast
├── catalog
├── client
├── execution
│   └── executors
├── index
│   ├── btree
│   └── hash
├── lexer
├── memory
│   ├── buffer
│   ├── io
│   ├── manager
│   ├── model
│   ├── page
│   ├── replacer
│   └── serializer
├── optimizer
├── parser
├── planner
├── semantic
├── server
└── SqlProcessor.java
```

## Технологии

* Java
* Gradle 8.12
* JUnit 5
* TCP Sockets
* Java NIO
* собственное файловое хранилище

Проект не использует готовую СУБД: хранение данных, обработка SQL, планирование и выполнение запросов реализованы непосредственно внутри приложения.

## Сборка

Linux / macOS:

```bash
./gradlew build
```

Windows:

```bash
gradlew.bat build
```

## Запуск тестов

Linux / macOS:

```bash
./gradlew test
```

Windows:

```bash
gradlew.bat test
```

В проекте присутствуют unit и integration тесты для:

* `CREATE TABLE`
* `INSERT`
* `SELECT`
* storage layer
* сериализации
* страниц
* индексов
* полного SQL pipeline
* TCP client/server

## Запуск сервера

Сначала соберите проект:

```bash
./gradlew build
```

Затем запустите:

```bash
java -cp build/classes/java/main ru.open.cu.student.server.DatabaseServerMain
```

По умолчанию сервер использует порт:

```text
5432
```

Можно передать другой порт и директорию хранения данных:

```bash
java -cp build/classes/java/main ru.open.cu.student.server.DatabaseServerMain 15432 my_data
```

> Порт `5432` здесь используется собственным TCP-сервером проекта. Это не сервер PostgreSQL.

## Запуск клиента

После запуска сервера:

```bash
java -cp build/classes/java/main ru.open.cu.student.client.DatabaseClient localhost 5432
```

После подключения можно вводить SQL-запросы:

```text
> CREATE TABLE users (id INT, name STRING);
> INSERT INTO users VALUES (1, 'Alice');
> SELECT * FROM users;
```

Для завершения:

```text
EXIT
```

## Ограничения

Проект является учебной реализацией СУБД и не претендует на функциональность промышленной базы данных.

На текущем этапе:

* поддерживается ограниченное подмножество SQL
* отсутствуют `UPDATE` и `DELETE`
* отсутствуют `JOIN`
* нет транзакций
* нет полноценного cost-based optimizer
* индексы пока не выбираются автоматически оптимизатором
* `CREATE INDEX` не интегрирован в SQL pipeline

## Цель проекта

Цель проекта — на практике реализовать внутреннее устройство реляционной СУБД и пройти полный путь выполнения SQL-запроса:

```text
SQL → Parser → Planner → Optimizer → Executor → Storage
```

Проект демонстрирует работу с архитектурой СУБД, алгоритмами хранения данных, индексами, буферным менеджером, сетевым взаимодействием и построением собственного SQL engine.
