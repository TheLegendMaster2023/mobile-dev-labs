# Final To-Do Pro — Итоговый курсовой проект (ЛР №9)

## Описание проекта
Итоговый проект по дисциплине **«Программирование мобильных устройств»** (Вариант 1: приложение «Список задач» с локальной БД, сетью, многоэкранной навигацией и чистой архитектурой).

Приложение объединяет все технологии, освоенные в курсе:
- **Архитектура:** MVVM + Clean Architecture (Presentation / Domain / Data + Use Cases).
- **UI:** Jetpack Compose (Material 3) с переключением светлой и тёмной темы.
- **Навигация:** Navigation Compose — 3 экрана (`TaskListScreen`, `TaskDetailScreen`, `StatsScreen`).
- **Локальное хранилище:** Room Persistence Library (KSP) — единый источник истины (Single Source of Truth).
- **Сеть:** Retrofit + OkHttp Logging Interceptor — синхронизация с JSONPlaceholder API (`GET`, `POST`, `DELETE`) и работа в офлайн-режиме.
- **Реактивность:** Kotlin Coroutines + Flow + StateFlow.
- **Тестирование:** Модульные тесты доменного слоя (`TaskUseCasesTest.kt`, JUnit 4).

---

## Материалы для защиты проекта
- 📝 **[REPORT.md](REPORT.md)** — Итоговый рефлексивный отчёт + развёрнутые ответы на все 17 вопросов к защите (технологии, архитектура, перспективы).
- 🎯 **[PRESENTATION.md](PRESENTATION.md)** — Текстовая структура 7 слайдов презентации с планом выступления на 5–7 минут.
- 🖥️ **[presentation.html](presentation.html)** — Интерактивная HTML-презентация (открывается в любом браузере на ПК или телефоне, управление стрелками / кнопками / свайпами).

---

## Структура Clean Architecture

```
lab9-final-project/
├── app/src/
│   ├── main/java/com/example/finaltodo/
│   │   ├── MainActivity.kt                         # Composition Root (DI) и переключение темы
│   │   ├── domain/                                 # Независимый доменный слой
│   │   │   ├── model/Task.kt                       # Чистая модель Task и TaskPriority
│   │   │   ├── repository/TaskRepository.kt        # Интерфейс репозитория + SyncResult
│   │   │   └── usecase/TaskUseCases.kt             # 6 сценариев использования (Use Cases)
│   │   ├── data/                                   # Слой данных
│   │   │   ├── local/                              # Room: TaskEntity, TaskDao, AppDatabase
│   │   │   ├── remote/NetworkApi.kt                # Retrofit: TaskDTO, ApiService, RetrofitClient
│   │   │   └── repository/TaskRepositoryImpl.kt    # Реализация контракта (Room + Retrofit)
│   │   └── presentation/                           # Слой представления (MVVM + Compose)
│   │       ├── viewmodel/TaskViewModel.kt          # ViewModel + StateFlow<TaskUiState>
│   │       ├── navigation/NavGraph.kt              # 3 маршрута Navigation Compose
│   │       ├── screens/
│   │       │   ├── TaskListScreen.kt               # Экран 1: Список, поиск, фильтры, Pull-to-Refresh
│   │       │   ├── TaskDetailScreen.kt             # Экран 2: Просмотр/создание/редактирование
│   │       │   └── StatsScreen.kt                  # Экран 3: Аналитика и карточка проекта
│   │       └── theme/Theme.kt                      # Светлая и тёмная темы Material 3
│   └── test/java/com/example/finaltodo/
│       └── TaskUseCasesTest.kt                     # Модульные тесты Use Cases
├── README.md
├── REPORT.md
├── PRESENTATION.md
└── presentation.html
```

---

## Автор
- **Студент:** Мухамеджанов Эльёр Тимурович
- **Группа:** ПИН-б-о-24-1 (2)
- **Направление:** 09.03.03 Прикладная информатика

## Лицензия
MIT
