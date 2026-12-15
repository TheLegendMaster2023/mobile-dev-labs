# To-Do List с сетью — Retrofit + Room (Кеширование и синхронизация)

## Описание проекта
Расширенное приложение «Список задач» с загрузкой данных из удалённого REST API (**JSONPlaceholder**), локальным кешированием в базе данных **Room**, поддержкой офлайн-режима, пагинации, политики повторных попыток и обработкой ошибок сети.

---

## Технологии
- **Язык:** Kotlin 2.0 (JVM 17)
- **UI:** Jetpack Compose (BOM 2024.09.00) + Material 3 (`PullToRefreshBox`)
- **Архитектура:** MVVM + Repository (Single Source of Truth)
- **Локальная БД:** Room 2.6.1 (KSP)
- **Сетевой слой:** Retrofit 2.11.0 + Gson Converter + OkHttp Logging Interceptor 4.12.0
- **Асинхронность:** Coroutines + Flow / StateFlow

---

## Функциональность
- **Загрузка из JSONPlaceholder API** (`GET /todos?_start=0&_limit=20`).
- **Offline-first кеширование (Room):** UI мгновенно отображает локальный кеш, а сетевые данные обновляют базу в фоне.
- **Pull-to-Refresh и кнопка «Обновить»:** принудительная синхронизация с сервером.
- **Обработка ошибок сети:** перехват `IOException` и показ информативного `Snackbar` с кнопкой «Повторить».
- **Дополнительный функционал (на оценку «Отлично»):**
  - **Пагинация:** подгрузка следующих страниц задач (`_start`, `_limit`).
  - **Синхронизация создания и удаления:** запросы `POST /todos` и `DELETE /todos/{id}` с сохранением локальной офлайн-метки (`isSynced = false`), если нет интернета.
  - **TTL-кеширование:** автоматическое определение актуальности кеша (срок жизни 5 минут).
  - **RetryPolicy:** автоматические повторные попытки (до 3 раз с экспоненциальной задержкой) при временных сбоях сети.

---

## Структура проекта

```
lab7-retrofit-todolist/
├── app/src/main/java/com/example/todolist/
│   ├── MainActivity.kt
│   ├── data/
│   │   ├── local/
│   │   │   ├── Task.kt                  # Entity с флагом isSynced
│   │   │   ├── TaskDao.kt               # DAO с пакетной вставкой insertAll
│   │   │   └── AppDatabase.kt           # Singleton RoomDatabase
│   │   ├── remote/
│   │   │   ├── TaskDTO.kt               # DTO для JSONPlaceholder
│   │   │   ├── ApiService.kt            # Интерфейс Retrofit (GET, POST, DELETE)
│   │   │   └── RetrofitClient.kt        # OkHttp + HttpLoggingInterceptor + Retrofit
│   │   └── repository/
│   │       └── TaskRepository.kt        # Кеширование, TTL, RetryPolicy, пагинация
│   ├── viewmodel/
│   │   └── TaskViewModel.kt             # ViewModel + TaskViewModelFactory
│   └── ui/
│       ├── TaskListScreen.kt            # PullToRefreshBox, Snackbar, пагинация
│       ├── components/TaskItem.kt       # Индикатор синхронизации (CloudDone / CloudOff)
│       └── theme/
├── README.md
└── REPORT.md
```

---

## Автор
- **Студент:** Мухамеджанов Эльёр Тимурович
- **Группа:** ПИН-б-о-24-1 (2)
- **Направление:** 09.03.03 Прикладная информатика

## Лицензия
MIT
