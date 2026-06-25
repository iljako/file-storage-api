## Запуск приложения
### mvn clean package
### mvn tomcat7:run

## Эндпоинты

| Метод | Эндпоинт | Описание | Тело запроса |
|-------|----------|----------|--------------|
| GET | `/api/users` | Получить всех пользователей | – |
| GET | `/api/users/{id}` | Получить пользователя по ID | – |
| POST | `/api/users` | Создать нового пользователя | `{"name": "Имя"}` |
| PUT | `/api/users/{id}` | Обновить данные пользователя | `{"name": "Новое имя"}` |
| DELETE | `/api/users/{id}` | Удалить пользователя | – |
| GET | `/api/files` | Получить все файлы | – |
| GET | `/api/files/{id}` | Получить файл по ID | – |
| POST | `/api/files` | Создать файл | `{"name": "filename.txt", "filePath": "/path/to/file"}` |
| PUT | `/api/files/{id}` | Обновить информацию о файле | `{"name": "newname.txt", "filePath": "/new/path"}` |
| DELETE | `/api/files/{id}` | Удалить файл | – |
| GET | `/api/events` | Получить все события (связи пользователь–файл) | – |
| GET | `/api/events/{id}` | Получить событие по ID | – |
| POST | `/api/events` | Создать событие (связать пользователя и файл) | `{"userId": 1, "fileId": 2}` |
| PUT | `/api/events/{id}` | Обновить событие (изменить пользователя и/или файл) | `{"userId": 2}` или `{"fileId": 3}` или оба |
| DELETE | `/api/events/{id}` | Удалить событие | – |