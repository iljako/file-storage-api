INSERT INTO users (name) VALUES
    ('Алексей Иванов'),
    ('Мария Петрова'),
    ('Дмитрий Сидоров'),
    ('Елена Козлова'),
    ('Сергей Смирнов');

INSERT INTO files (name, file_path) VALUES
    ('отчет_2024.pdf', '/uploads/reports/report_2024.pdf'),
    ('фото_профиля.jpg', '/uploads/images/profile.jpg'),
    ('презентация.pptx', '/uploads/presentations/presentation.pptx'),
    ('документация.docx', '/uploads/docs/documentation.docx'),
    ('архив_проекта.zip', '/uploads/archives/project_archive.zip'),
    ('скриншот.png', '/uploads/screenshots/screenshot.png'),
    ('резюме.pdf', '/uploads/resumes/resume.pdf'),
    ('список_задач.txt', '/uploads/tasks/tasklist.txt');

INSERT INTO events (user_id, file_id) VALUES
    (1, 1),
    (1, 3),
    (2, 2),
    (2, 5),
    (3, 4),
    (4, 7),
    (4, 8),
    (5, 6),
    (5, 1),
    (3, 2);