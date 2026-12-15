/**
 * Service Worker для PWA «Список задач»
 * Реализует кеширование статики, стратегию Stale-While-Revalidate,
 * работу в офлайн-режиме, очистку устаревшего кеша и обработку Push-уведомлений.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-10-22
 */

const CACHE_NAME = 'pwa-todolist-v1';
const ASSETS = [
    './',
    './index.html',
    './css/style.css',
    './js/app.js',
    './manifest.json',
    './icons/icon-192.png',
    './icons/icon-512.png'
];

// ============ Установка (Pre-caching) ============

self.addEventListener('install', (event) => {
    event.waitUntil(
        caches.open(CACHE_NAME)
            .then((cache) => cache.addAll(ASSETS))
            .then(() => self.skipWaiting())
    );
});

// ============ Активация (Очистка старых версий кеша) ============

self.addEventListener('activate', (event) => {
    event.waitUntil(
        caches.keys()
            .then((keys) =>
                Promise.all(
                    keys
                        .filter((key) => key !== CACHE_NAME)
                        .map((key) => caches.delete(key))
                )
            )
            .then(() => self.clients.claim())
    );
});

// ============ Перехват сетевых запросов (Stale-While-Revalidate + Offline Fallback) ============

self.addEventListener('fetch', (event) => {
    if (event.request.method !== 'GET') return;

    event.respondWith(
        caches.match(event.request).then((cachedResponse) => {
            const networkFetch = fetch(event.request)
                .then((networkResponse) => {
                    if (networkResponse && networkResponse.ok && event.request.url.startsWith(self.location.origin)) {
                        const clone = networkResponse.clone();
                        caches.open(CACHE_NAME).then((cache) => cache.put(event.request, clone));
                    }
                    return networkResponse;
                })
                .catch(() => null);

            if (cachedResponse) {
                return cachedResponse;
            }

            return networkFetch.then((res) => {
                if (res) return res;
                if (event.request.mode === 'navigate') {
                    return caches.match('./index.html');
                }
                return new Response('Офлайн-режим: ресурс недоступен', {
                    status: 503,
                    statusText: 'Service Unavailable'
                });
            });
        })
    );
});

// ============ Push-уведомления ============

self.addEventListener('push', (event) => {
    let data = { title: 'Список задач PWA', body: 'Новое напоминание о задаче', icon: './icons/icon-192.png' };
    try {
        if (event.data) data = { ...data, ...event.data.json() };
    } catch {
        if (event.data) data.body = event.data.text();
    }

    event.waitUntil(
        self.registration.showNotification(data.title, {
            body: data.body,
            icon: data.icon,
            badge: './icons/icon-192.png',
            vibrate: [200, 100, 200],
            data: data.url || './'
        })
    );
});

self.addEventListener('notificationclick', (event) => {
    event.notification.close();
    event.waitUntil(
        clients.matchAll({ type: 'window', includeUncontrolled: true }).then((windowClients) => {
            for (const client of windowClients) {
                if ('focus' in client) return client.focus();
            }
            if (clients.openWindow) return clients.openWindow(event.notification.data || './');
        })
    );
});
