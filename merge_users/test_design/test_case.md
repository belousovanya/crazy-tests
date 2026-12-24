# Шаги тест кейса

1) Подготовка данных в трех файлах
- добавление логина в users.txt (login)
- добавление имени в users.json (login, name)
- добавление email в users.csv (login, email)

2) Запуск скрипта с переданными путями к трем файлам
- успешный запуск скрипта (exit code 0)
- неуспешный запуск скрипта (exit code 1)
- установка параметров запуска (txtPath, jsonPath, csvPath)

3) Проверка результата в файле full_users.csv
- проверка, что в файле full_users.csv есть строка (login, name, email)
- проверка, что в файле full_users.csv нет пользователя (login)
- проверка предупреждений в консоли
- проверка сообщений ошибок


BDD - behaviour driven development
given (дано) - when (действие/шаги) - then (проверка результата)

### Тест кейс "2 юзера с полными данными"
given
- добавление логина в users.txt (alice)
- добавление имени в users.json (alice, Alice Smith)
- добавление email в users.csv (alice, alice@example.com)
- добавление логина в users.txt (bob)
- добавление имени в users.json (bob, Bob Johnson)
- добавление email в users.csv (bob, bob@example.com)

when
- успешный запуск скрипта (exit code 0)

then
- проверка, что в файле full_users.csv есть строка (alice, Alice Smith, alice@example.com)
- проверка, что в файле full_users.csv есть строка (bob, Bob Johnson, bob@example.com)

### Тест кейс "У юзера нет email"
given
- добавление логина в users.txt (bob)
- добавление имени в users.json (bob, Bob Johnson)

when
- успешный запуск скрипта (exit code 0)

then
- проверка, что в файле full_users.csv нет пользователя (bob)
- проверка предупреждений в консоли (Пропущен пользователь bob: нет имени или email)

### Тест кейс "Несуществующий файл"
given
- добавление логина в users.txt (alice)
- добавление имени в users.json (alice, Alice Smith)

when
- установка параметров запуска (csvPath - несуществующий путь)
- неуспешный запуск скрипта (exit code 1)

then
- проверка сообщений ошибок (Один из входных файлов не найден)
