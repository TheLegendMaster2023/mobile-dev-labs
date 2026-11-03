# 📱 Программирование мобильных устройств

[![Kotlin](https://img.shields.io/badge/Kotlin-2.0.0-7F52FF.svg?logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![Android](https://img.shields.io/badge/Platform-Android%20API%2024%2B-3DDC84.svg?logo=android&logoColor=white)](https://developer.android.com/)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20BOM%202024.06-4285F4.svg?logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![Material 3](https://img.shields.io/badge/Design-Material%203-757575.svg)](https://m3.material.io/)
[![Gradle](https://img.shields.io/badge/Build-Gradle%20Kotlin%20DSL-02303A.svg?logo=gradle&logoColor=white)](https://gradle.org/)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

Репозиторий практических и лабораторных работ по дисциплине **«Программирование мобильных устройств»** кафедры информационных систем и технологий.

---

## 👨‍🎓 Данные студента

- **ФИО:** Мухамеджанов Эльёр Тимурович
- **Группа:** ПИН-б-о-24-1 (2)
- **Направление подготовки:** `09.03.03 Прикладная информатика`
- **Профиль:** Разработка программно-информационных систем
- **Курс:** 3 курс, 5 семестр (осенний семестр 2026/2027 уч. год)

---

## 📑 Навигация по лабораторным работам

| № | Название лабораторной работы | Стек технологий | Исходный код | Описание | Отчёт | Статус |
|:---:|:---|:---|:---:|:---:|:---:|:---:|
| **1** | **Установка среды разработки и запуск первого приложения на Jetpack Compose** | Android, Jetpack Compose, Material3, Kotlin | [📂 Исходники](lab1-hello-compose/app/src/main/java/com/example/hello/MainActivity.kt) | [📖 README](lab1-hello-compose/README.md) | [📝 REPORT](lab1-hello-compose/REPORT.md) | `Выполнено (10/10)` ✅ |
| **2** | **Основы языка Kotlin. Решение задач** | Kotlin JVM, Null Safety, Collections, Coroutines, JUnit 5 | [📂 Исходники](lab2-kotlin-tasks/src/main/kotlin/tasks/) | [📖 README](lab2-kotlin-tasks/README.md) | [📝 REPORT](lab2-kotlin-tasks/REPORT.md) | `Выполнено (15/15)` ✅ |
| **3** | **Пользовательский интерфейс в Jetpack Compose. Базовые компоненты** | Compose Layouts, State Management, Animation, Theming | [📂 Исходники](lab3-profile-compose/app/src/main/java/com/example/profile/ui/) | [📖 README](lab3-profile-compose/README.md) | [📝 REPORT](lab3-profile-compose/REPORT.md) | `Выполнено (11.5/11.5)` ✅ |
| **4** | **Жизненный цикл Activity. Навигация и маршрутизация** | Navigation Compose, NavHost, Lifecycle, LazyColumn | [📂 Исходники](lab4-navigation-compose/app/src/main/java/com/example/navigation/) | [📖 README](lab4-navigation-compose/README.md) | [📝 REPORT](lab4-navigation-compose/REPORT.md) | `Выполнено (13/13)` ✅ |
| **5** | **Архитектура Android-приложений. MVVM и StateFlow** | MVVM, StateFlow, ViewModel, Configuration Change | [📂 Исходники](lab5-mvvm-stateflow/app/src/main/java/com/example/counter/) | [📖 README](lab5-mvvm-stateflow/README.md) | [📝 REPORT](lab5-mvvm-stateflow/REPORT.md) | `Выполнено (12/12)` ✅ |

---

## 🚀 Краткое содержание выполненных работ

### 🔹 [Лабораторная работа №1: Hello Compose](lab1-hello-compose/)
- **Цель:** развертывание окружения Android Studio, настройка Android SDK и запуск первого приложения на **Jetpack Compose**.
- **Ключевые элементы реализации:**
  - Карточка приветствия `GreetingCard` с персональными данными студента (*Мухамеджанов Эльёр Тимурович, группа ПИН-б-о-24-1 (2)*).
  - Стилизация через Material 3 и цепочки `Modifier` (тени, скругления, фоны, отступы).
  - Интерактивная кнопка со счётчиком нажатий (`remember { mutableIntStateOf(0) }`).
  - Полное KDoc-документирование и реализация `@Preview`.
- **Файлы:**
  - Код экрана: [`MainActivity.kt`](lab1-hello-compose/app/src/main/java/com/example/hello/MainActivity.kt)
  - Тема: [`Theme.kt`](lab1-hello-compose/app/src/main/java/com/example/hello/ui/theme/Theme.kt)
  - Документация: [`README.md`](lab1-hello-compose/README.md) | [`REPORT.md`](lab1-hello-compose/REPORT.md)

---

### 🔹 [Лабораторная работа №2: Kotlin Tasks](lab2-kotlin-tasks/)
- **Цель:** глубокое освоение синтаксиса языка Kotlin, механизмов Null-Safety, функциональных операций над коллекциями и корутин.
- **Ключевые элементы реализации:**
  - **Блок 1 (Базовый синтаксис):** приветствие пользователя (`greetUser`), ветвление `when` для времён года (`getSeason`), вычисление факториала с хвостовой рекурсией [`tailrec fun factorial`](lab2-kotlin-tasks/src/main/kotlin/tasks/BasicSyntax.kt).
  - **Блок 2 (Null-безопасность):** безопасный парсинг чисел [`parseIntSafe`](lab2-kotlin-tasks/src/main/kotlin/tasks/NullSafety.kt), фильтрация и удвоение `filterNonNullAndDouble`.
  - **Блок 3 (Коллекции):** средний возраст объектов `Person`, группировка слов по первой букве [`groupByFirstLetter`](lab2-kotlin-tasks/src/main/kotlin/tasks/Collections.kt), поиск самого длинного слова `findLongestWord`.
  - **Блок 4 (Корутины):** неблокирующая задержка `delayedPrint` и параллельный запуск 3 задач через `async/await` [`runParallelTasks`](lab2-kotlin-tasks/src/main/kotlin/tasks/Coroutines.kt).
  - **Задание на «Отлично»:** парсинг и агрегация пользовательского ввода [`processUserInput`](lab2-kotlin-tasks/src/main/kotlin/tasks/AdvancedTasks.kt).
  - **Тестирование:** автоматические юнит-тесты JUnit 5 в [`TasksTest.kt`](lab2-kotlin-tasks/src/test/kotlin/TasksTest.kt).
- **Файлы:**
  - Точка входа: [`Main.kt`](lab2-kotlin-tasks/src/main/kotlin/Main.kt)
  - Документация: [`README.md`](lab2-kotlin-tasks/README.md) | [`REPORT.md`](lab2-kotlin-tasks/REPORT.md)

---

### 🔹 [Лабораторная работа №3: Экран профиля на Jetpack Compose](lab3-profile-compose/)
- **Цель:** создание интерактивного экрана профиля пользователя с декомпозицией на компоненты и управлением состоянием.
- **Ключевые элементы реализации:**
  - Круглый аватар [`Avatar.kt`](lab3-profile-compose/app/src/main/java/com/example/profile/ui/components/Avatar.kt) с границей и тенью (`clip(CircleShape)`).
  - Блок информации [`ProfileInfo.kt`](lab3-profile-compose/app/src/main/java/com/example/profile/ui/components/ProfileInfo.kt) с именем, статусом и бейджем подписчиков.
  - Поле редактирования имени `OutlinedTextField` с мгновенной рекомпозицией.
  - Управляющие кнопки [`ActionButtons.kt`](lab3-profile-compose/app/src/main/java/com/example/profile/ui/components/ActionButtons.kt) с плавной анимацией смены цвета и масштаба (`animateColorAsState`, `animateFloatAsState`).
  - Реактивное изменение счётчика подписчиков (+1 / -1) и кнопка «Сброс».
  - Интерактивный счётчик кликов и переключатель светлой/тёмной темы (`Switch`).
- **Файлы:**
  - Экран: [`ProfileScreen.kt`](lab3-profile-compose/app/src/main/java/com/example/profile/ui/ProfileScreen.kt)
  - Activity: [`MainActivity.kt`](lab3-profile-compose/app/src/main/java/com/example/profile/MainActivity.kt)
  - Документация: [`README.md`](lab3-profile-compose/README.md) | [`REPORT.md`](lab3-profile-compose/REPORT.md)

---

### 🔹 [Лабораторная работа №4: Навигация и жизненный цикл Activity](lab4-navigation-compose/)
- **Цель:** построение многоэкранного приложения с маршрутизацией, типизированной передачей аргументов и изучением фаз жизненного цикла Activity.
- **Ключевые элементы реализации:**
  - Навигационный граф [`NavGraph.kt`](lab4-navigation-compose/app/src/main/java/com/example/navigation/navigation/NavGraph.kt) с маршрутами `"user_list"`, `"user_detail/{userId}"` и `"user_edit/{userId}"`.
  - Экран списка пользователей [`UserListScreen.kt`](lab4-navigation-compose/app/src/main/java/com/example/navigation/screens/UserListScreen.kt) на базе `LazyColumn`.
  - Детальный экран пользователя [`UserDetailScreen.kt`](lab4-navigation-compose/app/src/main/java/com/example/navigation/screens/UserDetailScreen.kt) с кнопкой «Назад» (`popBackStack`) и всплывающим `Snackbar`.
  - 3-й экран редактирования профиля [`UserEditScreen.kt`](lab4-navigation-compose/app/src/main/java/com/example/navigation/screens/UserEditScreen.kt) с валидацией ввода и обратным сохранением.
  - Логирование всех фаз жизненного цикла Activity (`onCreate` → `onDestroy`) в [`MainActivity.kt`](lab4-navigation-compose/app/src/main/java/com/example/navigation/MainActivity.kt).
  - Анимации перехода (`slideInHorizontally` + `fadeIn`).
- **Файлы:**
  - Документация: [`README.md`](lab4-navigation-compose/README.md) | [`REPORT.md`](lab4-navigation-compose/REPORT.md)

---

### 🔹 [Лабораторная работа №5: Архитектура MVVM и StateFlow](lab5-mvvm-stateflow/)
- **Цель:** проектирование приложения в соответствии с промышленным стандартом MVVM (Model-View-ViewModel) и реактивными потоками StateFlow.
- **Ключевые элементы реализации:**
  - Неизменяемое состояние [`CounterState.kt`](lab5-mvvm-stateflow/app/src/main/java/com/example/counter/data/CounterState.kt) (счётчик, шаг, лимиты, история, загрузка).
  - Уровень логики [`CounterViewModel.kt`](lab5-mvvm-stateflow/app/src/main/java/com/example/counter/viewmodel/CounterViewModel.kt) с инкапсулированным `MutableStateFlow` и методами `increment()`, `decrement()`, `reset()`, `setStep()`.
  - UI-слой [`CounterScreen.kt`](lab5-mvvm-stateflow/app/src/main/java/com/example/counter/ui/CounterScreen.kt) с подпиской через `collectAsState()`.
  - **Переживание поворота экрана:** данные счётчика и история не сбрасываются при изменении конфигурации устройства.
  - Выбор дискретного шага (+1, +5, +10, +25) через `FilterChip`.
  - Анимированная смена цифр через `AnimatedContent` и прогресс-бар достижения лимита.
  - Горизонтальная лента истории последних значений (`LazyRow`).
- **Файлы:**
  - Документация: [`README.md`](lab5-mvvm-stateflow/README.md) | [`REPORT.md`](lab5-mvvm-stateflow/REPORT.md)

---

## 📂 Структура репозитория

```
mobile-dev-labs/
├── README.md                              # Главный файл документации репозитория
├── LICENSE                                # Лицензия MIT
├── .gitignore                             # Исключения версионного контроля
├── Лабы/                                  # Исходные методические материалы курса
│
├── lab1-hello-compose/                    # ЛР №1 (Android Compose Hello World)
│   ├── app/src/main/java/com/example/hello/
│   ├── README.md
│   └── REPORT.md
│
├── lab2-kotlin-tasks/                     # ЛР №2 (Kotlin JVM задачи и Coroutines)
│   ├── src/main/kotlin/
│   ├── src/test/kotlin/
│   ├── README.md
│   └── REPORT.md
│
├── lab3-profile-compose/                  # ЛР №3 (Android Compose Profile Screen)
│   ├── app/src/main/java/com/example/profile/
│   ├── README.md
│   └── REPORT.md
│
├── lab4-navigation-compose/               # ЛР №4 (Navigation Compose & Lifecycle)
│   ├── app/src/main/java/com/example/navigation/
│   │   ├── navigation/NavGraph.kt
│   │   ├── screens/
│   │   │   ├── UserListScreen.kt
│   │   │   ├── UserDetailScreen.kt
│   │   │   └── UserEditScreen.kt
│   │   └── MainActivity.kt
│   ├── README.md
│   └── REPORT.md
│
└── lab5-mvvm-stateflow/                   # ЛР №5 (MVVM, StateFlow & ViewModel)
    ├── app/src/main/java/com/example/counter/
    │   ├── data/CounterState.kt
    │   ├── viewmodel/CounterViewModel.kt
    │   ├── ui/CounterScreen.kt
    │   └── MainActivity.kt
    ├── README.md
    └── REPORT.md
```

---

## 🛠 Инструкция по сборке и запуску

### 1. Клонирование репозитория
```bash
git clone https://github.com/TheLegendMaster2023/mobile-dev-labs.git
cd mobile-dev-labs
```

### 2. Запуск Android-проектов (ЛР №1, ЛР №3, ЛР №4, ЛР №5)
1. Запустите **Android Studio** (версия 2024.1+).
2. Выберите пункт **Open** и укажите папку нужной работы (например, `lab4-navigation-compose` или `lab5-mvvm-stateflow`).
3. Дождитесь синхронизации Gradle.
4. Выберите эмулятор (API 24–34) или подключенный Android-смартфон и нажмите **Run** (`Shift + F10`).

### 3. Запуск консольного проекта на Kotlin (ЛР №2)
```bash
cd lab2-kotlin-tasks

# Запуск демонстрации всех решений в консоли:
./gradlew run

# Запуск модульных тестов:
./gradlew test
```

---

## 📦 Готовые APK-файлы
Все Android-приложения автоматически собираются через **GitHub Actions CI/CD** и доступны для скачивания на странице [Releases](https://github.com/TheLegendMaster2023/mobile-dev-labs/releases).

---

## 📚 Методическое обеспечение
- [Тематический план курса](Лабы/plan.md)
- [Методические указания к лабораторной работе №1](Лабы/0102_lab.md)
- [Методические указания к лабораторной работе №2](Лабы/0202_lab.md)
- [Методические указания к лабораторной работе №3](Лабы/0302_lab.md)
- [Методические указания к лабораторной работе №4](Лабы/0402_lab.md)
- [Методические указания к лабораторной работе №5](Лабы/0502_lab.md)
- [Официальная документация Android Developers](https://developer.android.com/)
- [Официальный портал языка Kotlin](https://kotlinlang.org/)
- [Руководство по Jetpack Compose](https://developer.android.com/jetpack/compose)

---

## 📄 Лицензия
Проект распространяется под открытой лицензией [MIT License](LICENSE).
Работы выполнены в образовательных целях в рамках учебного процесса.
