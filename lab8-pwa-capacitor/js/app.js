/**
 * Логика PWA и гибридного приложения Capacitor «Список задач»
 * Включает:
 * - Архитектуру MVC (TaskModel, TaskView, TaskController)
 * - Хранение данных в localStorage + асинхронную синхронизацию с IndexedDB
 * - Синхронизацию с удалённым API JSONPlaceholder
 * - Уведомления Notification API / Service Worker Push
 * - Прикрепление фото через Web Camera / Capacitor
 * - Регистрацию и обновление Service Worker + установку PWA (beforeinstallprompt)
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-10-22
 */

// ============ СЛОЙ INDEXEDDB ============

const DB_NAME = 'pwa_todolist_db';
const DB_VERSION = 1;
const STORE_NAME = 'tasks';

class IndexedDBStorage {
    constructor() {
        this.dbPromise = this.openDB();
    }

    openDB() {
        return new Promise((resolve) => {
            if (!('indexedDB' in window)) {
                resolve(null);
                return;
            }
            const request = indexedDB.open(DB_NAME, DB_VERSION);
            request.onupgradeneeded = (event) => {
                const db = event.target.result;
                if (!db.objectStoreNames.contains(STORE_NAME)) {
                    db.createObjectStore(STORE_NAME, { keyPath: 'id' });
                }
            };
            request.onsuccess = () => resolve(request.result);
            request.onerror = () => resolve(null);
        });
    }

    async saveAll(tasks) {
        const db = await this.dbPromise;
        if (!db) return;
        return new Promise((resolve) => {
            const tx = db.transaction(STORE_NAME, 'readwrite');
            const store = tx.objectStore(STORE_NAME);
            store.clear();
            tasks.forEach((task) => store.put(task));
            tx.oncomplete = () => resolve(true);
            tx.onerror = () => resolve(false);
        });
    }

    async loadAll() {
        const db = await this.dbPromise;
        if (!db) return null;
        return new Promise((resolve) => {
            const tx = db.transaction(STORE_NAME, 'readonly');
            const store = tx.objectStore(STORE_NAME);
            const request = store.getAll();
            request.onsuccess = () => resolve(request.result || []);
            request.onerror = () => resolve(null);
        });
    }
}

// ============ МОДЕЛЬ (Model) ============

const STORAGE_KEY = 'tasks_pwa_v1';

class TaskModel {
    constructor() {
        this.idb = new IndexedDBStorage();
        this.tasks = this.loadFromLocalStorage();
        this.recalculateNextId();
    }

    recalculateNextId() {
        this.nextId = this.tasks.length > 0
            ? Math.max(...this.tasks.map((t) => Number(t.id) || 0)) + 1
            : 1;
    }

    loadFromLocalStorage() {
        try {
            const data = localStorage.getItem(STORAGE_KEY);
            return data ? JSON.parse(data) : [];
        } catch {
            return [];
        }
    }

    async hydrateFromIndexedDB() {
        const idbTasks = await this.idb.loadAll();
        if (idbTasks && idbTasks.length > 0 && this.tasks.length === 0) {
            this.tasks = idbTasks;
            this.recalculateNextId();
            localStorage.setItem(STORAGE_KEY, JSON.stringify(this.tasks));
            return true;
        }
        return false;
    }

    saveTasks() {
        try {
            localStorage.setItem(STORAGE_KEY, JSON.stringify(this.tasks));
        } catch (err) {
            console.warn('localStorage quota exceeded, falling back to IndexedDB:', err);
        }
        this.idb.saveAll(this.tasks);
    }

    add(title, photoDataUrl = null) {
        const task = {
            id: this.nextId++,
            title: title.trim(),
            completed: false,
            createdAt: Date.now(),
            photo: photoDataUrl,
            source: 'local'
        };
        this.tasks.unshift(task);
        this.saveTasks();
        return task;
    }

    mergeRemoteTasks(remoteTasks) {
        const existingTitles = new Set(this.tasks.map((t) => t.title.toLowerCase()));
        let added = 0;
        remoteTasks.forEach((rt) => {
            const cleanTitle = rt.title.charAt(0).toUpperCase() + rt.title.slice(1);
            if (!existingTitles.has(cleanTitle.toLowerCase())) {
                this.tasks.push({
                    id: this.nextId++,
                    title: cleanTitle,
                    completed: Boolean(rt.completed),
                    createdAt: Date.now(),
                    photo: null,
                    source: 'api'
                });
                added++;
            }
        });
        this.saveTasks();
        return added;
    }

    toggle(id) {
        const task = this.tasks.find((t) => t.id === id);
        if (task) {
            task.completed = !task.completed;
            this.saveTasks();
            return task;
        }
        return null;
    }

    delete(id) {
        this.tasks = this.tasks.filter((t) => t.id !== id);
        this.saveTasks();
    }

    getFiltered(filter) {
        switch (filter) {
            case 'active':
                return this.tasks.filter((t) => !t.completed);
            case 'completed':
                return this.tasks.filter((t) => t.completed);
            default:
                return [...this.tasks];
        }
    }

    getActiveCount() {
        return this.tasks.filter((t) => !t.completed).length;
    }
}

// ============ ПРЕДСТАВЛЕНИЕ (View) ============

class TaskView {
    constructor() {
        this.taskList = document.getElementById('taskList');
        this.taskInput = document.getElementById('taskInput');
        this.addButton = document.getElementById('addButton');
        this.taskCount = document.getElementById('taskCount');
        this.filterButtons = document.querySelectorAll('.filter-btn');
        this.onlineStatus = document.getElementById('onlineStatus');
        this.envStatus = document.getElementById('envStatus');
        this.toastContainer = document.getElementById('toastContainer');
        this.installBtn = document.getElementById('installBtn');
        this.notifyBtn = document.getElementById('notifyBtn');
        this.syncBtn = document.getElementById('syncBtn');
        this.cameraBtn = document.getElementById('cameraBtn');
        this.photoInput = document.getElementById('photoInput');
        this.photoPreviewBox = document.getElementById('photoPreviewBox');
        this.photoPreviewImg = document.getElementById('photoPreviewImg');
        this.removePhotoBtn = document.getElementById('removePhotoBtn');
        this.themeToggleBtn = document.getElementById('themeToggleBtn');

        this._onToggle = null;
        this._onDelete = null;
    }

    render(tasks, filter) {
        this.taskList.innerHTML = '';

        if (tasks.length === 0) {
            const hint = filter === 'all'
                ? 'Добавьте новую задачу или нажмите «Синхронизация»!'
                : filter === 'active'
                    ? 'Все задачи выполнены! 🎉'
                    : 'Нет выполненных задач';

            this.taskList.innerHTML = `
                <div class="empty-state">
                    <div class="empty-icon">📭</div>
                    <p><strong>Список задач пуст</strong></p>
                    <p style="font-size: 13px; margin-top: 6px;">${hint}</p>
                </div>
            `;
            return;
        }

        tasks.forEach((task) => {
            const li = document.createElement('li');
            li.className = `task-item${task.completed ? ' completed' : ''}`;
            li.dataset.id = task.id;

            const checkbox = document.createElement('div');
            checkbox.className = 'checkbox';
            checkbox.setAttribute('role', 'checkbox');
            checkbox.setAttribute('aria-checked', String(task.completed));
            checkbox.addEventListener('click', () => {
                if (this._onToggle) this._onToggle(task.id);
            });

            const content = document.createElement('div');
            content.className = 'task-content';

            const title = document.createElement('span');
            title.className = 'task-title';
            title.textContent = task.title;

            const meta = document.createElement('span');
            meta.className = 'task-meta';
            const dateStr = new Date(task.createdAt).toLocaleString('ru-RU', {
                day: '2-digit',
                month: '2-digit',
                hour: '2-digit',
                minute: '2-digit'
            });
            meta.textContent = `${dateStr} • ${task.source === 'api' ? '☁️ API' : '📱 Локально'}`;

            content.appendChild(title);
            content.appendChild(meta);

            li.appendChild(checkbox);
            li.appendChild(content);

            if (task.photo) {
                const img = document.createElement('img');
                img.src = task.photo;
                img.alt = 'Фото к задаче';
                img.className = 'task-thumb';
                li.appendChild(img);
            }

            const deleteBtn = document.createElement('button');
            deleteBtn.className = 'task-delete';
            deleteBtn.textContent = '×';
            deleteBtn.setAttribute('aria-label', 'Удалить задачу');
            deleteBtn.addEventListener('click', () => {
                if (this._onDelete) this._onDelete(task.id);
            });

            li.appendChild(deleteBtn);
            this.taskList.appendChild(li);
        });
    }

    updateCounter(count) {
        const mod10 = count % 10;
        const mod100 = count % 100;
        let label = `${count} задач`;
        if (count === 0) label = 'Нет задач';
        else if (mod10 === 1 && mod100 !== 11) label = `${count} задача`;
        else if (mod10 >= 2 && mod10 <= 4 && (mod100 < 10 || mod100 >= 20)) label = `${count} задачи`;

        this.taskCount.textContent = label;
    }

    setActiveFilter(filter) {
        this.filterButtons.forEach((btn) => {
            btn.classList.toggle('active', btn.dataset.filter === filter);
        });
    }

    setOnlineStatus(isOnline) {
        this.onlineStatus.textContent = isOnline ? '🟢 Онлайн' : '🔴 Офлайн (режим кеша)';
        this.onlineStatus.style.color = isOnline ? 'var(--success)' : 'var(--danger)';
    }

    setEnvironmentInfo(text) {
        this.envStatus.textContent = text;
    }

    onAdd(callback) {
        this.addButton.addEventListener('click', callback);
        this.taskInput.addEventListener('keydown', (e) => {
            if (e.key === 'Enter') callback();
        });
    }

    onToggle(callback) {
        this._onToggle = callback;
    }

    onDelete(callback) {
        this._onDelete = callback;
    }

    onFilter(callback) {
        this.filterButtons.forEach((btn) => {
            btn.addEventListener('click', () => callback(btn.dataset.filter));
        });
    }

    getTaskInput() {
        const value = this.taskInput.value.trim();
        this.taskInput.value = '';
        this.taskInput.focus();
        return value;
    }

    showPhotoPreview(dataUrl) {
        if (dataUrl) {
            this.photoPreviewImg.src = dataUrl;
            this.photoPreviewBox.classList.remove('hidden');
        } else {
            this.photoPreviewImg.removeAttribute('src');
            this.photoPreviewBox.classList.add('hidden');
        }
    }

    showToast(message) {
        const toast = document.createElement('div');
        toast.className = 'toast';
        toast.textContent = message;
        this.toastContainer.appendChild(toast);
        setTimeout(() => toast.remove(), 2800);
    }
}

// ============ КОНТРОЛЛЕР (Controller) ============

class TaskController {
    constructor() {
        this.model = new TaskModel();
        this.view = new TaskView();
        this.currentFilter = 'all';
        this.pendingPhoto = null;
        this.deferredPrompt = null;
        this.swRegistration = null;

        this.init();
    }

    async init() {
        // Обработчики основных действий
        this.view.onAdd(() => this.addTask());
        this.view.onToggle((id) => this.toggleTask(id));
        this.view.onDelete((id) => this.deleteTask(id));
        this.view.onFilter((filter) => this.changeFilter(filter));

        // Тёмная тема
        const savedTheme = localStorage.getItem('pwa_theme');
        if (savedTheme === 'dark') {
            document.body.classList.add('dark');
            this.view.themeToggleBtn.textContent = '☀️';
        }
        this.view.themeToggleBtn.addEventListener('click', () => this.toggleTheme());

        // PWA-установка, уведомления, синхронизация, камера
        this.setupInstallPrompt();
        this.view.notifyBtn.addEventListener('click', () => this.requestNotifications());
        this.view.syncBtn.addEventListener('click', () => this.syncFromServer());
        this.view.cameraBtn.addEventListener('click', () => this.view.photoInput.click());
        this.view.photoInput.addEventListener('change', (e) => this.handlePhotoSelected(e));
        this.view.removePhotoBtn.addEventListener('click', () => {
            this.pendingPhoto = null;
            this.view.showPhotoPreview(null);
        });

        // Статус сети
        this.view.setOnlineStatus(navigator.onLine);
        window.addEventListener('online', () => {
            this.view.setOnlineStatus(true);
            this.view.showToast('Подключение к интернету восстановлено');
        });
        window.addEventListener('offline', () => {
            this.view.setOnlineStatus(false);
            this.view.showToast('Офлайн-режим: данные сохраняются локально');
        });

        // Определение среды (Capacitor vs Web)
        this.detectEnvironment();

        // Регистрация Service Worker
        this.registerServiceWorker();

        // Подгрузка из IndexedDB, если localStorage пуст
        await this.model.hydrateFromIndexedDB();
        this.render();
    }

    detectEnvironment() {
        const isCapacitor = typeof window.Capacitor !== 'undefined' && window.Capacitor.isNativePlatform?.();
        const isStandalone = window.matchMedia('(display-mode: standalone)').matches;
        if (isCapacitor) {
            this.view.setEnvironmentInfo('Среда: Гибридное Android-приложение (Capacitor)');
        } else if (isStandalone) {
            this.view.setEnvironmentInfo('Среда: Установленное PWA (Standalone)');
        } else {
            this.view.setEnvironmentInfo('Среда: Веб-браузер (PWA)');
        }
    }

    toggleTheme() {
        const isDark = document.body.classList.toggle('dark');
        this.view.themeToggleBtn.textContent = isDark ? '☀️' : '🌙';
        localStorage.setItem('pwa_theme', isDark ? 'dark' : 'light');
    }

    setupInstallPrompt() {
        window.addEventListener('beforeinstallprompt', (e) => {
            e.preventDefault();
            this.deferredPrompt = e;
            this.view.installBtn.classList.remove('hidden');
        });

        this.view.installBtn.addEventListener('click', async () => {
            if (!this.deferredPrompt) return;
            this.deferredPrompt.prompt();
            const choice = await this.deferredPrompt.userChoice;
            if (choice.outcome === 'accepted') {
                this.view.showToast('PWA-приложение установлено!');
            }
            this.deferredPrompt = null;
            this.view.installBtn.classList.add('hidden');
        });
    }

    async requestNotifications() {
        if (!('Notification' in window)) {
            this.view.showToast('Браузер не поддерживает Notification API');
            return;
        }
        const permission = await Notification.requestPermission();
        if (permission === 'granted') {
            this.view.showToast('Уведомления включены!');
            this.sendLocalNotification('Список задач PWA', 'Уведомления успешно активированы 🎉');
        } else {
            this.view.showToast('Разрешение на уведомления отклонено');
        }
    }

    sendLocalNotification(title, body) {
        if (!('Notification' in window) || Notification.permission !== 'granted') return;
        if (this.swRegistration?.showNotification) {
            this.swRegistration.showNotification(title, {
                body,
                icon: 'icons/icon-192.png',
                badge: 'icons/icon-192.png'
            });
        } else {
            new Notification(title, { body, icon: 'icons/icon-192.png' });
        }
    }

    handlePhotoSelected(event) {
        const file = event.target.files?.[0];
        if (!file) return;
        const reader = new FileReader();
        reader.onload = () => {
            this.pendingPhoto = reader.result;
            this.view.showPhotoPreview(this.pendingPhoto);
            this.view.showToast('Фото прикреплено к новой задаче');
        };
        reader.readAsDataURL(file);
        event.target.value = '';
    }

    async syncFromServer() {
        if (!navigator.onLine) {
            this.view.showToast('Нет подключения к сети для синхронизации');
            return;
        }
        try {
            this.view.showToast('Загрузка задач из JSONPlaceholder...');
            const resp = await fetch('https://jsonplaceholder.typicode.com/todos?_limit=5');
            if (!resp.ok) throw new Error(`HTTP ${resp.status}`);
            const data = await resp.json();
            const added = this.model.mergeRemoteTasks(data);
            this.render();
            this.view.showToast(added > 0 ? `Синхронизировано новых задач: ${added}` : 'Все задачи уже синхронизированы');
        } catch (err) {
            this.view.showToast('Ошибка синхронизации с сервером');
            console.error(err);
        }
    }

    addTask() {
        const title = this.view.getTaskInput();
        if (!title) {
            this.view.showToast('Введите название задачи');
            return;
        }
        this.model.add(title, this.pendingPhoto);
        this.pendingPhoto = null;
        this.view.showPhotoPreview(null);
        this.render();
        this.view.showToast('Задача добавлена');
        this.sendLocalNotification('Новая задача добавлена', title);
    }

    toggleTask(id) {
        const task = this.model.toggle(id);
        this.render();
        if (task?.completed) {
            this.view.showToast(`Выполнено: ${task.title}`);
        }
    }

    deleteTask(id) {
        this.model.delete(id);
        this.render();
        this.view.showToast('Задача удалена');
    }

    changeFilter(filter) {
        this.currentFilter = filter;
        this.view.setActiveFilter(filter);
        this.render();
    }

    render() {
        const filtered = this.model.getFiltered(this.currentFilter);
        const activeCount = this.model.getActiveCount();
        this.view.render(filtered, this.currentFilter);
        this.view.updateCounter(activeCount);
    }

    registerServiceWorker() {
        if ('serviceWorker' in navigator && window.location.protocol.startsWith('http')) {
            navigator.serviceWorker
                .register('./sw.js')
                .then((registration) => {
                    this.swRegistration = registration;
                    console.log('[PWA] Service Worker зарегистрирован:', registration.scope);
                })
                .catch((error) => {
                    console.warn('[PWA] Ошибка регистрации Service Worker:', error);
                });
        }
    }
}

document.addEventListener('DOMContentLoaded', () => {
    window.app = new TaskController();
});
