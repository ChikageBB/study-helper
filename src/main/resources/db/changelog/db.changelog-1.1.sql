--liquibase formatted sql

--changeset bazarnoff:001-seed-data

-- Пользователи
INSERT INTO users(email, password_hash,
                  full_name, university, faculty, course, reputation_points, about, role)
VALUES ('admin@studyhelper.ru', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Админ Админович',
        'КФУ', 'ИТИС', 4, 100, 'Модератор платформы', 'MODERATOR'),
       ('ivanov@studyhelper.ru', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'Иванов Иван Иванович',
        'КФУ', 'ИТИС', 3, 45, 'Изучаю Java', 'USER'),
       ('petrova@studyhelper.ru', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
        'Петрова Анна Сергеевна', 'КФУ', 'ВМК', 2, 30, 'Помогаю с матаном', 'USER'),
       ('sidorov@studyhelper.ru', '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy',
        'Сидоров Пётр Алексеевич', 'КФУ', 'ИТИС', 4, 75, 'Senior-студент', 'USER');

-- Предметы
INSERT INTO subject(name, description, faculty, semester, created_by_user_id)
VALUES
    ('Программирование на Java', 'Объектно-ориентированное программирование, коллекции, многопоточность', 'ИТИС', 3, 1),
    ('Базы данных', 'Реляционные БД, SQL, нормализация, индексы', 'ИТИС', 4, 1),
    ('Математический анализ', 'Производные, интегралы, дифференциальные уравнения', 'ВМК', 1, 1),
    ('Алгоритмы и структуры данных', 'Сортировки, графы, динамическое программирование', 'ИТИС', 2, 1),
    ('Операционные системы', 'Процессы, потоки, синхронизация, файловые системы', 'ИТИС', 5, 1);

-- Запросы на помощь
INSERT INTO help_request (author_id, subject_id, title, description, status)
VALUES
    (2, 1, 'Не понимаю как работают дженерики в Java', 'Можете объяснить простыми словами, чем отличаются <T>, <? extends T> и <? super T>?', 'OPEN'),
    (2, 3, 'Как вычислить интеграл от sin(x)*cos(x)?', 'Пробовал по частям — получается странно. Может есть простой способ?', 'IN_PROGRESS'),
    (3, 2, 'Нужна помощь с нормализацией БД', 'Есть таблица users с полем "address". Нужно ли её выносить в отдельную сущность?', 'OPEN'),
    (3, 4, 'Объясните быструю сортировку', 'Не понимаю почему она O(n log n) в среднем, но O(n^2) в худшем случае', 'CLOSED');

-- Ответы на вопросы
INSERT INTO responses (help_request_id, responder_id, message, is_accepted)
VALUES
    (2, 4, 'Используй формулу sin(2x) = 2*sin(x)*cos(x). Тогда интеграл становится (1/2) * интеграл от sin(2x) dx = -cos(2x)/4 + C', false),
    (4, 4, 'В среднем разбиение делит массив пополам — O(log n) уровней рекурсии, на каждом O(n) работы. В худшем (отсортированный массив + pivot = первый элемент) разбиение получается 1 и n-1 — отсюда n^2', true);

-- Связи пользователь-предмет (M2M)
INSERT INTO users_subject (user_id, subject_id, proficiency_level, can_help)
VALUES
    (2, 1, 'LEARNING', false),
    (2, 3, 'LEARNING', false),
    (3, 3, 'EXPERT', true),
    (3, 4, 'KNOWS', true),
    (4, 1, 'EXPERT', true),
    (4, 2, 'EXPERT', true),
    (4, 4, 'EXPERT', true);

-- Материалы
INSERT INTO materials (author_id, subject_id, title, description, material_type, file_path, downloads_count)
VALUES
    (4, 1, 'Конспект по Java Collections', 'Подробный разбор List, Set, Map с примерами', 'NOTES', 'sample.pdf', 15),
    (4, 2, 'Презентация по нормализации БД', 'Слайды с примерами всех нормальных форм', 'PRESENTATION', 'normalization.pdf', 8),
    (3, 3, 'Видео-разбор сложных интегралов', 'Лекция о методах интегрирования', 'VIDEO_LINK', 'https://youtube.com/watch?v=example', 23),
    (4, 4, 'Краткий справочник по алгоритмам', 'Все основные сортировки на одной странице', 'SUMMARY', 'algorithms.pdf', 42);

-- Отзывы на материалы
INSERT INTO reviews (material_id, reviewer_id, rating, comment)
VALUES
    (1, 2, 5, 'Очень помог разобраться с HashMap! Спасибо'),
    (1, 3, 4, 'Хороший конспект, но не хватает примеров с ConcurrentHashMap'),
    (3, 2, 5, 'Лучшее объяснение интегралов что я видел'),
    (4, 2, 5, 'Идеально перед экзаменом');
--rollback DELETE FROM reviews; DELETE FROM materials; DELETE FROM users_subject; DELETE FROM responses; DELETE FROM help_request; DELETE FROM subject; DELETE FROM users;