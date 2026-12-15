# 📱 Программирование мобильных устройств

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.0-7F52FF.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Platform-Android%20API%2024%2B-3DDC84.svg?logo=android&logoColor=white)](https://developer.android.com/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20BOM%202024.09-4285F4.svg?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Room & Retrofit](https://img.shields.io/badge/Data-Room%20%2B%20Retrofit-00897B.svg)](https://developer.android.com/training/data-storage/room)
[![PWA & Capacitor](https://img.shields.io/badge/Hybrid-PWA%20%2B%20Capacitor%206-119EFF.svg)](https://capacitorjs.com/)
[![CI/CD](https://img.shields.io/badge/CI%2FCD-GitHub%20Actions-2088FF.svg?logo=githubactions&logoColor=white)](https://github.com/TheLegendMaster2023/mobile-dev-labs/actions)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

Полный репозиторий лабораторных работ и итогового курсового проекта по дисциплине **«Программирование мобильных устройств»** (ЛР №1–№9).

---

## 👨‍🎓 Данные студента

- **ФИО:** Мухамеджанов Эльёр Тимурович
- **Группа:** ПИН-б-о-24-1 (2)
- **Направление подготовки:** `09.03.03 Прикладная информатика`
- **Профиль:** Разработка программно-информационных систем
- **Курс:** 3 курс, 5 семестр (осенний семестр 2026/2027 уч. год)

---

## 📑 Навигация по всем лабораторным работам (1–9)

| № | Название лабораторной работы | Стек технологий | Исходный код | Описание | Отчёт | APK / Статус |
|:---:|:---|:---|:---:|:---:|:---:|:---:|
| **1** | **Установка среды и первое приложение на Jetpack Compose** | Android, Compose, Material 3, Kotlin | [📂 Код](lab1-hello-compose/app/src/main/java/com/example/hello/MainActivity.kt) | [📖 README](lab1-hello-compose/README.md) | [📝 REPORT](lab1-hello-compose/REPORT.md) | [⬇️ APK](https://github.com/TheLegendMaster2023/mobile-dev-labs/releases/download/v3.0.0/Lab1-HelloCompose.apk) ✅ |
| **2** | **Основы языка Kotlin. Решение задач** | Kotlin JVM, Null Safety, Collections, Coroutines, JUnit 5 | [📂 Код](lab2-kotlin-tasks/src/main/kotlin/tasks/) | [📖 README](lab2-kotlin-tasks/README.md) | [📝 REPORT](lab2-kotlin-tasks/REPORT.md) | `JUnit 5 CI` ✅ |
| **3** | **UI в Jetpack Compose. Базовые компоненты** | Layouts, State, Animation, Dark/Light Theme | [📂 Код](lab3-profile-compose/app/src/main/java/com/example/profile/ui/) | [📖 README](lab3-profile-compose/README.md) | [📝 REPORT](lab3-profile-compose/REPORT.md) | [⬇️ APK](https://github.com/TheLegendMaster2023/mobile-dev-labs/releases/download/v3.0.0/Lab3-ProfileApp.apk) ✅ |
| **4** | **Жизненный цикл Activity. Навигация и маршрутизация** | Navigation Compose, NavHost, Lifecycle, LazyColumn | [📂 Код](lab4-navigation-compose/app/src/main/java/com/example/navigation/) | [📖 README](lab4-navigation-compose/README.md) | [📝 REPORT](lab4-navigation-compose/REPORT.md) | [⬇️ APK](https://github.com/TheLegendMaster2023/mobile-dev-labs/releases/download/v3.0.0/Lab4-NavigationApp.apk) ✅ |
| **5** | **Архитектура Android-приложений. MVVM и StateFlow** | MVVM, StateFlow, ViewModel, AnimatedContent | [📂 Код](lab5-mvvm-stateflow/app/src/main/java/com/example/counter/) | [📖 README](lab5-mvvm-stateflow/README.md) | [📝 REPORT](lab5-mvvm-stateflow/REPORT.md) | [⬇️ APK](https://github.com/TheLegendMaster2023/mobile-dev-labs/releases/download/v3.0.0/Lab5-CounterMvvmApp.apk) ✅ |
| **6** | **Локальное хранилище данных. Room Persistence Library** | Room (KSP), Entity/DAO/DB, Flow, SwipeToDismiss, Поиск | [📂 Код](lab6-room-todolist/app/src/main/java/com/example/todolist/) | [📖 README](lab6-room-todolist/README.md) | [📝 REPORT](lab6-room-todolist/REPORT.md) | [⬇️ APK](https://github.com/TheLegendMaster2023/mobile-dev-labs/releases/download/v3.0.0/Lab6-RoomToDoList.apk) ✅ |
| **7** | **Асинхронность и работа с сетью. Retrofit** | Retrofit, OkHttp, Room Cache, TTL, RetryPolicy, Пагинация | [📂 Код](lab7-retrofit-todolist/app/src/main/java/com/example/todolist/) | [📖 README](lab7-retrofit-todolist/README.md) | [📝 REPORT](lab7-retrofit-todolist/REPORT.md) | [⬇️ APK](https://github.com/TheLegendMaster2023/mobile-dev-labs/releases/download/v3.0.0/Lab7-RetrofitToDoList.apk) ✅ |
| **8** | **Гибридные технологии и Progressive Web Apps (PWA)** | HTML5/CSS3/JS, Service Worker, IndexedDB, Capacitor 6 | [📂 Код](lab8-pwa-capacitor/) | [📖 README](lab8-pwa-capacitor/README.md) · [⚖️ Сравнение](lab8-pwa-capacitor/COMPARISON.md) | [📝 REPORT](lab8-pwa-capacitor/REPORT.md) | [⬇️ APK](https://github.com/TheLegendMaster2023/mobile-dev-labs/releases/download/v3.0.0/Lab8-PwaToDoList.apk) ✅ |
| **9** | **Итоговое занятие. Защита курсового проекта** | Clean Architecture + MVVM + Room + Retrofit + Navigation | [📂 Код](lab9-final-project/app/src/main/java/com/example/finaltodo/) | [📖 README](lab9-final-project/README.md) · [🎯 Слайды](lab9-final-project/PRESENTATION.md) | [📝 REPORT](lab9-final-project/REPORT.md) | [⬇️ APK](https://github.com/TheLegendMaster2023/mobile-dev-labs/releases/download/v3.0.0/Lab9-FinalToDoPro.apk) ✅ |

---

## 🚀 Краткое содержание выполненных работ

### 🔹 [ЛР №1: Hello Compose](lab1-hello-compose/)
Карточка приветствия на Jetpack Compose с данными студента, Material 3, цепочками `Modifier`, интерактивным счётчиком кликов и `@Preview`.

### 🔹 [ЛР №2: Kotlin Tasks](lab2-kotlin-tasks/)
Все 4 блока практических задач (базовый синтаксис + `tailrec`, Null Safety, коллекции, корутины `async/await`), задание повышенной сложности `processUserInput` и юнит-тесты JUnit 5.

### 🔹 [ЛР №3: Экран профиля на Jetpack Compose](lab3-profile-compose/)
Декомпозированный экран профиля (`Avatar`, `ProfileInfo`, `ActionButtons`), `OutlinedTextField`, пружинные анимации кнопки подписки, счётчик подписчиков и переключатель тёмной/светлой темы.

### 🔹 [ЛР №4: Навигация и жизненный цикл Activity](lab4-navigation-compose/)
Многоэкранное приложение (`UserListScreen` → `UserDetailScreen` → `UserEditScreen`) на Navigation Compose с передачей `userId`, `LazyColumn`, анимациями, `Snackbar` и логированием всех 6 фаз `Lifecycle`.

### 🔹 [ЛР №5: Архитектура MVVM и StateFlow](lab5-mvvm-stateflow/)
Реактивный счётчик с `CounterViewModel`, `MutableStateFlow` / `StateFlow`, сохранением состояния при повороте экрана, выбором шага (`FilterChip`), `AnimatedContent`, прогресс-баром лимита и историей в `LazyRow`.

### 🔹 [ЛР №6: Локальное хранилище данных (Room)](lab6-room-todolist/)
Полноценный офлайн To-Do List на **Room 2.6.1 (KSP)** + **Flow**: CRUD-операции, свайп-удаление с отменой в `Snackbar`, редактирование по долгому нажатию, поиск по названию, категории и 3 режима сортировки.

### 🔹 [ЛР №7: Работа с сетью (Retrofit + Room Cache)](lab7-retrofit-todolist/)
Клиент-серверный To-Do List с загрузкой из **JSONPlaceholder API** (`Retrofit` + `OkHttp Logging`), стратегией Offline-First кеширования в Room, жестом `PullToRefreshBox`, пагинацией (`+20`), TTL кеша (5 минут), `RetryPolicy` и обработкой ошибок в `Snackbar`.

### 🔹 [ЛР №8: PWA и гибридная сборка (Capacitor 6)](lab8-pwa-capacitor/)
Прогрессивное веб-приложение (HTML/CSS/JS, `manifest.json`, `sw.js` со стратегией Stale-While-Revalidate, `IndexedDB` + `localStorage`, Notification API, вложения с камеры, PNG-иконки), сравнительный анализ [`COMPARISON.md`](lab8-pwa-capacitor/COMPARISON.md) и гибридная сборка в Android APK через Capacitor 6.

### 🔹 [ЛР №9: Итоговый курсовой проект «Final To-Do Pro» и защита](lab9-final-project/)
Многослойное приложение на **Clean Architecture (Presentation / Domain / Data) + MVVM + Room + Retrofit + Navigation (3 экрана) + JUnit тесты**, а также полный пакет материалов для защиты:
- [Итоговый отчёт и ответы на 17 вопросов к защите (`REPORT.md`)](lab9-final-project/REPORT.md)
- [Текстовая структура 7 слайдов презентации (`PRESENTATION.md`)](lab9-final-project/PRESENTATION.md)
- [Интерактивная браузерная презентация (`presentation.html`)](lab9-final-project/presentation.html)

---

## 📦 Готовые APK-файлы (GitHub Releases)
Все 8 Android-приложений (ЛР №1, №3, №4, №5, №6, №7, №8, №9) имеют уникальные `applicationId` (не конфликтуют при одновременной установке на один телефон) и автоматически собираются через **GitHub Actions CI/CD**:  
👉 **[Скачать все APK в Releases (v3.0.0)](https://github.com/TheLegendMaster2023/mobile-dev-labs/releases/tag/v3.0.0)**

---

## 📚 Методическое обеспечение
- [Тематический план дисциплины](Лабы/plan.md)
- Методички: [ЛР №1](Лабы/0102_lab.md) · [ЛР №2](Лабы/0202_lab.md) · [ЛР №3](Лабы/0302_lab.md) · [ЛР №4](Лабы/0402_lab.md) · [ЛР №5](Лабы/0502_lab.md) · [ЛР №6](Лабы/0602_lab.md) · [ЛР №7](Лабы/0702_lab.md) · [ЛР №8](Лабы/0802_lab.md) · [ЛР №9](Лабы/0902_lab.md)

---

## 📄 Лицензия
Проект распространяется под лицензией [MIT License](LICENSE).
