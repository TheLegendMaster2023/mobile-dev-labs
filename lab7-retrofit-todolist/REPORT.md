# Отчёт по лабораторной работе №7

## «Асинхронность и работа с сетью. Retrofit»

### Информация о студенте
- **ФИО:** Мухамеджанов Эльёр Тимурович
- **Группа:** ПИН-б-о-24-1 (2)
- **Направление подготовки:** 09.03.03 Прикладная информатика
- **Дисциплина:** Программирование мобильных устройств
- **Дата выполнения:** 15.10.2026

---

## 1. Цель работы
1. Освоить библиотеку **Retrofit** и HTTP-клиент **OkHttp** для взаимодействия с удалёнными REST API.
2. Научиться преобразовывать JSON-ответы сервера в модели данных (**DTO**) и маппить их в сущности базы данных (**Entity**).
3. Организовать асинхронное выполнение сетевых запросов на корутинах с корректной обработкой сетевых ошибок.
4. Реализовать стратегию офлайн-кеширования (**Room + Retrofit**) с единым источником истины (Single Source of Truth).
5. Реализовать дополнительный функционал: пагинацию, синхронизацию `POST`/`DELETE`, политику повторов (`RetryPolicy`) и TTL-кеширование (5 минут).

---

## 2. Что было сделано
1. **Сетевая инфраструктура (`data/remote/`):**
   - Подключены зависимости `retrofit:2.11.0`, `converter-gson:2.11.0`, `logging-interceptor:4.12.0`.
   - В `AndroidManifest.xml` добавлены разрешения `INTERNET` и `ACCESS_NETWORK_STATE`.
   - Создан `TaskDTO`, интерфейс `ApiService` (`GET /todos` с параметрами пагинации `_start` и `_limit`, `POST /todos`, `DELETE /todos/{id}`) и клиент `RetrofitClient` с логированием запросов (`HttpLoggingInterceptor.Level.BODY`) и таймаутами 20 секунд.
2. **Локальный кеш (`data/local/`):**
   - Сущность `Task` дополнена полями `userId` и `isSynced`.
   - В `TaskDao` добавлена пакетная вставка `@Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAll(tasks: List<Task>)` и `deleteAll()`.
3. **Репозиторий с кешированием (`data/repository/TaskRepository.kt`):**
   - Реализован `sealed class NetworkResult` для явной передачи успеха/ошибки во ViewModel.
   - Добавлен механизм **TTL (5 минут)**, чтобы не дублировать лишние сетевые запросы при свежем кеше.
   - Реализована политика повторных попыток **RetryPolicy** (`executeWithRetry`) — до 3 попыток с экспоненциальным увеличением задержки (500 мс → 1000 мс).
   - Добавлен метод `addTaskWithSync()`, который при наличии сети отправляет `POST`, а в офлайне сохраняет задачу локально с флагом `isSynced = false`.
4. **ViewModel и UI (`viewmodel/`, `ui/`):**
   - В `TaskViewModel` реализованы состояния `tasks`, `isLoading`, `isRefreshing`, `isLoadingMore`, `canLoadMore`, `errorMessage`, `infoMessage`.
   - В `TaskListScreen` подключён Material 3 компонент `PullToRefreshBox`, кнопка ручного обновления в `TopAppBar`, `CircularProgressIndicator`, кнопка пагинации «Загрузить ещё (+20)» и обработка ошибок через `Snackbar` с кнопкой «Повторить».
   - В `TaskItem` выводится иконка статуса синхронизации (`CloudDone` / `CloudOff`).

---

## 3. С какими сложностями столкнулись
1. **Сложность:** Предотвращение конфликтов первичных ключей при повторной синхронизации одних и тех же задач с JSONPlaceholder.
   - **Решение:** В `@Insert` указана стратегия `OnConflictStrategy.REPLACE`, а для задач, созданных пользователем в офлайне, генерируются отрицательные временные ID.
2. **Сложность:** Корректная реализация жеста Pull-to-Refresh в Material 3 без устаревших библиотек Accompanist.
   - **Решение:** Использован нативный компонент `PullToRefreshBox` из Compose BOM `2024.09.00` (Material 3 1.3.0).

---

## 4. Что нового узнали
- Принцип работы Retrofit через динамические прокси и аннотации HTTP (`@GET`, `@POST`, `@DELETE`, `@Query`, `@Path`, `@Body`).
- Архитектурный паттерн **Offline-First / Single Source of Truth**: UI подписывается исключительно на локальную базу Room, а сеть лишь обновляет БД.
- Настройка перехватчиков OkHttp (`HttpLoggingInterceptor`) для отладки трафика.
- Проектирование отказоустойчивых сетевых вызовов (RetryPolicy с экспоненциальной задержкой и кеш с TTL).

---

## 5. Ответы на контрольные вопросы для защиты

### 1. Что такое Retrofit и для чего он используется?
**Ответ:** Retrofit — это типобезопасный HTTP-клиент для Android/JVM от компании Square. Он превращает REST API в декларативный Kotlin-интерфейс, автоматически формирует HTTP-запросы, выполняет их через OkHttp и десериализует JSON-ответы в объекты Kotlin.

### 2. Как создать интерфейс API в Retrofit?
**Ответ:** Объявляется обычный интерфейс с `suspend`-методами, помеченными HTTP-аннотациями (`@GET`, `@POST`, `@PUT`, `@DELETE`) и аннотациями параметров (`@Query`, `@Path`, `@Body`):
```kotlin
interface ApiService {
    @GET("todos")
    suspend fun getTasks(@Query("_limit") limit: Int = 20): List<TaskDTO>
}
```

### 3. Что такое DTO и зачем он нужен?
**Ответ:** DTO (Data Transfer Object) — это класс данных, структура которого точно соответствует JSON-формату удалённого API. Разделение на DTO (сеть) и Entity (БД) защищает локальную схему и UI от изменений контракта бэкенда: при переименовании поля на сервере достаточно поправить маппер, не переписывая весь проект.

### 4. Как выполнить асинхронный сетевой запрос с корутинами?
**Ответ:** Методы интерфейса `ApiService` объявляются с модификатором `suspend`. Retrofit сам переключает выполнение запроса на фоновый пул потоков OkHttp. Вызов производится внутри корутины, например, `viewModelScope.launch { val result = apiService.getTasks() }`.

### 5. Как обработать ошибки сети в Retrofit?
**Ответ:** Сетевой вызов оборачивается в `try-catch` (или `runCatching`). `IOException` обрабатывается как отсутствие сети/таймаут, `HttpException` — как HTTP-коды ошибок сервера (404, 500 и т.д.). Результат возвращается через `sealed class NetworkResult`, а ViewModel обновляет `errorMessage` для показа `Snackbar`.

### 6. Что такое кеширование данных и как его реализовать?
**Ответ:** Кеширование — это локальное сохранение загруженных из сети данных для мгновенного отображения и работы без интернета. Реализуется через связку Repository + Room: при запуске UI сразу читает `Flow` из Room, параллельно репозиторий делает запрос через Retrofit и записывает свежий ответ в Room (`insertAll`), после чего `Flow` автоматически обновляет экран.

### 7. В чём преимущество комбинации Room + Retrofit?
**Ответ:** Приложение становится быстрым (нет пустого экрана при старте), экономит мобильный трафик (благодаря TTL кеша) и остаётся полностью работоспособным в офлайн-режиме (например, в метро или в самолёте).

### 8. Как настроить OkHttp Interceptor для логирования?
**Ответ:** Подключается `com.squareup.okhttp3:logging-interceptor`, создаётся `HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY }` и добавляется через `.addInterceptor(...)` в `OkHttpClient.Builder()`, который затем передаётся в `Retrofit.Builder().client(...)`.

### 9. Как реализовать принудительное обновление данных (pull-to-refresh)?
**Ответ:** В Material 3 (Compose BOM `2024.09.00+`) список `LazyColumn` оборачивается в `PullToRefreshBox(isRefreshing = isRefreshing, onRefresh = { viewModel.refresh() })`. При свайпе вниз вызывается метод ViewModel, принудительно запрашивающий свежие данные с сервера.

### 10. Как отобразить индикатор загрузки при выполнении сетевого запроса?
**Ответ:** Во ViewModel заводится поток `val isLoading: StateFlow<Boolean>`. Перед сетевым вызовом он устанавливается в `true`, а в блоке `finally` — в `false`. В Compose при `isLoading == true` отображается `CircularProgressIndicator()`.

---

## 6. Выводы
В ходе лабораторной работы №7 локальное приложение «Список задач» было переведено на клиент-серверную архитектуру с кешированием (**Retrofit + OkHttp + Room + Coroutines**). Реализованы пагинация, офлайн-сохранение, RetryPolicy и обработка сетевых ошибок.

---

## 7. Использованные источники
1. [Retrofit — официальная документация](https://square.github.io/retrofit/)
2. [OkHttp Interceptors](https://square.github.io/okhttp/features/interceptors/)
3. [JSONPlaceholder — тестовый REST API](https://jsonplaceholder.typicode.com/)
4. [Offline-first architecture (Android Developers)](https://developer.android.com/topic/architecture/data-layer/offline-first)
