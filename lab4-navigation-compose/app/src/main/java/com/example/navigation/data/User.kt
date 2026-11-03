package com.example.navigation.data

/**
 * Модель данных, представляющая пользователя системы.
 *
 * @property id Уникальный числовой идентификатор пользователя.
 * @property name Полное имя и фамилия пользователя.
 * @property age Возраст пользователя (в годах).
 * @property city Город проживания.
 * @property email Контактный адрес электронной почты.
 * @property bio Краткая биография или описание интересов.
 *
 * @author Мухамеджанов Эльёр Тимурович (ПИН-б-о-24-1 (2))
 * @version 1.0
 * @since 2026-09-03
 */
data class User(
    val id: Int,
    val name: String,
    val age: Int,
    val city: String,
    val email: String,
    val bio: String = "Студент направления 09.03.03 Прикладная информатика. Увлекается мобильной разработкой и современными технологиями."
)

/**
 * Возвращает демонстрационный набор пользователей для тестирования приложения.
 *
 * @return Список объектов [User].
 */
fun getSampleUsers(): List<User> = listOf(
    User(
        id = 1,
        name = "Мухамеджанов Эльёр",
        age = 20,
        city = "Москва",
        email = "elyor@edu.ru",
        bio = "Разработчик Android-приложений на Jetpack Compose. Студент группы ПИН-б-о-24-1 (2)."
    ),
    User(
        id = 2,
        name = "Алексей Смирнов",
        age = 25,
        city = "Санкт-Петербург",
        email = "alex.smirnov@mail.ru",
        bio = "Инженер-программист, специализируется на микросервисной архитектуре и Kotlin Backend."
    ),
    User(
        id = 3,
        name = "Мария Иванова",
        age = 23,
        city = "Казань",
        email = "maria.ivanova@yandex.ru",
        bio = "UI/UX дизайнер мобильных интерфейсов и исследователь пользовательского опыта."
    ),
    User(
        id = 4,
        name = "Иван Петров",
        age = 28,
        city = "Новосибирск",
        email = "ivan.petrov@corp.ru",
        bio = "DevOps инженер, специалист по CI/CD пайплайнам и контейнеризации."
    ),
    User(
        id = 5,
        name = "Екатерина Сидорова",
        age = 22,
        city = "Екатеринбург",
        email = "katya.sidorova@gmail.com",
        bio = "Data Scientist, занимается алгоритмами машинного обучения и аналитикой данных."
    )
)
