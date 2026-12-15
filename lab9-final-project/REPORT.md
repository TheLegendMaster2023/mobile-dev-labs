# Отчёт по итоговому проекту (Лабораторная работа №9)

## «Итоговое занятие. Выбор стека и защита проекта»

### Информация о студенте
- **ФИО:** Мухамеджанов Эльёр Тимурович
- **Группа:** ПИН-б-о-24-1 (2)
- **Направление подготовки:** 09.03.03 Прикладная информатика
- **Дисциплина:** Программирование мобильных устройств
- **Дата защиты:** 10.12.2026

---

## 1. Название проекта
**«Final To-Do Pro»** — нативное мобильное Android-приложение для управления задачами с локальной базой данных, сетевой синхронизацией, многоэкранной навигацией и аналитикой.

---

## 2. Технологический стек
- **Язык программирования:** Kotlin 2.0 (JVM 17)
- **UI-фреймворк:** Jetpack Compose (BOM 2024.09.00) + Material Design 3
- **Архитектура:** MVVM + Clean Architecture (Presentation / Domain / Data + Use Cases)
- **База данных:** Room Persistence Library 2.6.1 (SQLite + KSP)
- **Сетевой слой:** Retrofit 2.11.0 + Gson + OkHttp Logging Interceptor 4.12.0
- **Асинхронность и реактивность:** Kotlin Coroutines + Flow + StateFlow
- **Навигация:** Navigation Compose 2.7.7 (3 экрана)
- **Тестирование:** JUnit 4 (юнит-тесты доменного слоя `TaskUseCasesTest`)
- **CI/CD и версионный контроль:** Git + GitHub + GitHub Actions (автосборка APK и публикация Releases)

---

## 3. Обоснование выбора технологий

Выбран нативный стек **Android + Kotlin + Jetpack Compose** по следующим причинам:
1. **Максимальная производительность и плавность UI:** нативный рендеринг без промежуточных мостов (Bridge) и системного WebView.
2. **Единый современный язык (Kotlin 2.0):** Null Safety, корутины, `data class` и `sealed class` минимизируют количество ошибок времени выполнения.
3. **Декларативный UI (Jetpack Compose):** сокращение кода вёрстки, автоматическая рекомпозиция и встроенная поддержка Material 3 + динамических тем.
4. **Надёжное офлайн-хранение (Room + Retrofit):** стратегия Single Source of Truth обеспечивает мгновенный запуск приложения и работу без интернета.
5. **Чистая архитектура (MVVM + Clean Architecture):** доменный слой полностью независим от Android SDK, что позволяет писать быстрые модульные тесты на JVM без эмулятора.

---

## 4. Трудности и их решения

### Трудность 1: Организация офлайн-кеширования и синхронизации
При запуске пользователь должен видеть задачи мгновенно, даже без интернета, а при наличии сети — получать актуальный список с сервера.
- **Решение:** В `TaskRepositoryImpl` применена стратегия Single Source of Truth: UI всегда подписан на `Flow` из локальной таблицы Room (`observeTasks()`), а сетевой запрос `syncFromNetwork()` обновляет таблицу в фоне через `upsertAll()`.

### Трудность 2: Обработка ошибок сети и офлайн-создание задач
При отсутствии интернета приложение не должно падать или терять созданные пользователем задачи.
- **Решение:** Все сетевые запросы обёрнуты в `try-catch` с доменным типом `SyncResult.Error`. При ошибке UI показывает `Snackbar` с кнопкой «Повторить». Новые задачи в офлайне сохраняются в Room с отрицательным временным ID и флагом `isSynced = false`.

### Трудность 3: Разделение слоёв Clean Architecture
Необходимо было отделить модели базы данных (`TaskEntity`) и сети (`TaskDTO`) от чистой бизнес-логики.
- **Решение:** Создан независимый слой `domain/` (`Task`, `TaskRepository`, `TaskUseCases`) и функции-мапперы (`toDomain()`, `toEntity()`).

---

## 5. Ответы на контрольные вопросы к защите

### 5.1. Вопросы по технологии

1. **Почему вы выбрали Android (Kotlin + Jetpack Compose) для своего проекта?**  
   Нативный Android даёт максимальную производительность, полный доступ к системным API, строгую типобезопасность Kotlin и официальную долгосрочную поддержку Google. Jetpack Compose позволяет разрабатывать интерфейсы быстрее и чище, чем устаревший XML.

2. **Какие альтернативные технологии вы рассматривали и почему от них отказались?**  
   - *Flutter / React Native:* отличны для быстрого стартапа на 2 платформы сразу, но добавляют накладные расходы (собственный движок или JS-мост) и требуют изучения Dart/JS; для Android-ориентированного приложения натив надёжнее.
   - *PWA / Capacitor (исследовано в ЛР №8):* самый быстрый Time-to-Market, но WebView уступает в плавности сложных списков и доступе к низкоуровневым API ОС.

3. **Какой подход к управлению состоянием вы использовали и почему?**  
   Однонаправленный поток данных (UDF) на базе `ViewModel` и `StateFlow<TaskUiState>`. Состояние неизменяемо (`data class`), UI подписывается через `collectAsState()` и переживает поворот экрана без потери данных.

4. **Как организована работа с базой данных в вашем приложении?**  
   Через ORM-библиотеку **Room** (`TaskEntity`, `TaskDao`, `AppDatabase` как Singleton) с кодогенерацией через **KSP**. Запросы записи выполняются в `suspend`-функциях, а чтение возвращает реактивный `Flow`.

5. **Как выполняются сетевые запросы? Какая библиотека использована?**  
   Используется **Retrofit 2.11** поверх **OkHttp** с конвертером **Gson** и `HttpLoggingInterceptor`. В `ApiService` описаны `suspend`-методы `GET /todos`, `POST /todos`, `DELETE /todos/{id}` к API JSONPlaceholder.

6. **Как реализована навигация между экранами?**  
   С помощью **Navigation Compose** (`NavHost` + `NavController`) в `FinalNavGraph`: три маршрута (`task_list`, `task_detail/{taskId}` с типизированным аргументом `NavType.IntType`, и `stats`).

7. **Какие паттерны проектирования вы использовали?**  
   MVVM, Clean Architecture (Use Cases), Repository, Singleton (`AppDatabase`, `RetrofitClient`), Factory (`TaskViewModelFactory`), Observer/Reactive Streams (`Flow`/`StateFlow`), Mapper (`Entity <-> Domain <-> DTO`).

8. **Как обеспечена безопасность данных в приложении?**  
   Использование HTTPS (`https://jsonplaceholder.typicode.com/`), параметризованные SQL-запросы в Room (полная защита от SQL-инъекций), валидация пользовательского ввода в `SaveTaskUseCase`, минимально необходимые разрешения в `AndroidManifest.xml`.

### 5.2. Вопросы по архитектуре

1. **Схема MVVM + Clean Architecture приложения:**  
   `Compose UI (Screens)` ⇄ `TaskViewModel (StateFlow)` → `TaskUseCases (Domain)` → `TaskRepository (Interface)` ⇠ `TaskRepositoryImpl (Data)` → `Room (Local) + Retrofit (Remote)`.

2. **Как ViewModel взаимодействует с Repository?**  
   Через прослойку доменных сценариев использования (`TaskUseCases`), которые зависят от абстрактного интерфейса `TaskRepository`. ViewModel не знает о Room или Retrofit.

3. **Как организовано кеширование данных?**  
   По модели Offline-First (Single Source of Truth): `observeTasks()` всегда читает локальную БД Room, а `syncFromNetwork()` обновляет её из Retrofit.

4. **Как обрабатываются ошибки (сеть, БД)?**  
   Сетевые исключения (`IOException`, HTTP-ошибки) перехватываются в репозитории и преобразуются в `SyncResult.Error`, после чего ViewModel публикует сообщение в `uiState.errorMessage`, а UI отображает `Snackbar` с кнопкой «Повторить». Валидация доменного слоя защищает от пустых данных.

5. **Как тестируется ваш код?**  
   Доменный слой покрыт модульными тестами (`TaskUseCasesTest.kt` на JUnit 4) с использованием поддельной реализации `FakeTaskRepository` — тесты запускаются на локальной JVM без эмулятора.

### 5.3. Вопросы по перспективам

1. **Что бы вы улучшили в приложении при наличии большего времени?**  
   Добавил бы авторизацию (JWT/OAuth2), фоновую отложенную синхронизацию офлайн-задач через **WorkManager**, локальные напоминания о дедлайнах (AlarmManager + Notifications) и внедрение зависимостей через **Hilt / Koin**.

2. **Как бы вы адаптировали приложение под iOS?**  
   С помощью **Kotlin Multiplatform (KMP) + Compose Multiplatform**: доменный слой, ViewModel и сетевой слой (при замене Retrofit на Ktor и Room KMP) переиспользуются на 85–95% для Android и iOS одновременно.

3. **Какие новые технологии вы хотели бы изучить в будущем?**  
   Compose Multiplatform, Ktor Client, Kotlin/Wasm, Hilt/Dagger, Paging 3 и Jetpack Glance (виджеты рабочего стола).

4. **Как бы вы организовали CI/CD для вашего проекта?**  
   CI/CD **уже организован** в данном репозитории через **GitHub Actions** (`.github/workflows/build-apks.yml`): при каждом `push` в `main` автоматически выполняются юнит-тесты, сборка APK-файлов и публикация релиза на GitHub Releases. В production можно добавить Firebase App Distribution и автопубликацию в Google Play.

---

## 6. Выводы
Итоговый проект систематизировал все знания курса «Программирование мобильных устройств»: от основ Kotlin и декларативного UI Jetpack Compose до многоэкранной навигации, локальных БД Room, сетевых запросов Retrofit, архитектуры MVVM + Clean Architecture, юнит-тестирования и автоматизированной сборки в GitHub Actions.

---

## 7. Использованные источники
1. [Android Developers — Guide to app architecture](https://developer.android.com/topic/architecture)
2. [Jetpack Compose Documentation](https://developer.android.com/jetpack/compose)
3. [Room Persistence Library](https://developer.android.com/training/data-storage/room)
4. [Retrofit & OkHttp Documentation](https://square.github.io/retrofit/)
5. [Robert C. Martin — The Clean Architecture](https://blog.cleancoder.com/uncle-bob/2012/08/13/the-clean-architecture.html)
