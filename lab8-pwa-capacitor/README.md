# PWA To-Do List — Прогрессивное веб-приложение и гибридная сборка Capacitor

## Описание проекта
Прогрессивное веб-приложение (**PWA**) для ведения списка задач с полной поддержкой офлайн-режима, установки на устройство, хранения данных в `IndexedDB` + `localStorage`, уведомлений, вложений с камеры и гибридной упаковки в Android APK с помощью **Capacitor 6**.

---

## Технологии
- **Frontend:** HTML5, CSS3 (адаптивный Material-стиль, светлая и тёмная темы), JavaScript (ES6, архитектура MVC)
- **Офлайн и PWA:** Service Worker (`sw.js`, стратегия Stale-While-Revalidate), Web App Manifest (`manifest.json`)
- **Хранение данных:** `IndexedDB` + `localStorage`
- **Веб-API:** Notification API, Fetch API (синхронизация с JSONPlaceholder), Web Camera / FileReader API
- **Гибридная оболочка:** Capacitor 6 (`@capacitor/core`, `@capacitor/cli`, `@capacitor/android`, `@capacitor/device`)

---

## Функциональность
- Добавление, отметка выполнения, фильтрация (все / активные / выполненные) и удаление задач.
- Автоматическое сохранение данных в **localStorage** и асинхронная репликация в **IndexedDB**.
- Кнопка **☁️ Синхронизация** для загрузки задач с удалённого API JSONPlaceholder.
- Кнопка **🔔 Уведомления** для активации Notification API / Service Worker уведомлений.
- Кнопка **📷 Фото к задаче** для прикрепления изображений с камеры или галереи.
- Кнопка **⬇️ Установить PWA** (перехват `beforeinstallprompt`) и переключение тёмной/светлой темы.
- Индикатор онлайн/офлайн статуса в реальном времени.
- Аналитическое сравнение подходов: [COMPARISON.md](COMPARISON.md).

---

## Установка и запуск

### 1. Запуск PWA в браузере
```bash
cd lab8-pwa-capacitor
npx http-server . -p 3000
```
Откройте `http://localhost:3000` в Chrome/Edge и проверьте вкладку **DevTools → Application → Service Workers / Manifest**.

### 2. Сборка гибридного Android APK через Capacitor
```bash
cd lab8-pwa-capacitor
npm install
npm run build
npx cap add android
npx cap sync android
cd android && ./gradlew assembleDebug
```

---

## Автор
- **Студент:** Мухамеджанов Эльёр Тимурович
- **Группа:** ПИН-б-о-24-1 (2)
- **Направление:** 09.03.03 Прикладная информатика

## Лицензия
MIT
