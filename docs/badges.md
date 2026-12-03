# HerGram Cloud Badges v3 (`Firebase RTDB` + `ECDSA P-256`)

> Copyright (c) 2026 `@dlz10.xyz` (`dlz10` / HerGram). All Rights Reserved.

Облачные значки HerGram хранятся в Firebase Realtime Database (`hermax-app`) по пути `/hergram`:
- `/hergram/badges` — прямые выдачи разработчика (пользователи, боты, группы, супергруппы и каналы).
- `/hergram/codes/{CODE}` + `/hergram/vmeta/{cid}` + `/hergram/vclaims/{cid}` — активируемые коды и ссылки с ECDSA P-256 подписью и строгим лимитом активаций (`1..5000`).

**Где отображаются:** список чатов, шапка диалога/группы/канала, профиль человека/бота/группы/канала, авторы сообщений и список участников. Автоформат понимает ID с `-100...` и без.

## Управление значками и кодами (`tools/badge_admin.py`)

Скрипт работает напрямую по HTTPS через OAuth токен локального Firebase CLI и локальный ключ подписи в `tools/badge_admin_secret.json` *(игнорируется в `.gitignore`, никогда не попадает в APK или GitHub)*.

Для интерактивного меню просто запустите `tools/badges_pc.bat` или:

```powershell
# Интерактивное меню на русском
python tools/badge_admin.py

# Посмотреть все 28 пресетов значков
python tools/badge_admin.py presets

# Сгенерировать сложный код и ссылки на Саппортера (1 активация, за донат)
python tools/badge_admin.py gen-code --preset supporter --uses 1 --prefix SUPP

# Сгенерировать код с заданным значением (например ABCD_123FHG456) на 25 активаций для канала/чатов
python tools/badge_admin.py gen-code --preset supporter,star --uses 25 --code ABCD_123FHG456

# Сгенерировать сразу пачку из 5 одноразовых кодов
python tools/badge_admin.py gen-code --preset supporter --uses 1 --count 5

# Сгенерировать сложный код и сразу выложить постом в @HerGramMod (нужен TG_BOT_TOKEN или tools/tg_secret.json)
python tools/badge_admin.py gen-code --preset supporter --uses 10 --prefix DROP --post

# Проверить статистику активаций кодов
python tools/badge_admin.py codes

# Отозвать код
python tools/badge_admin.py revoke-code ABCD_123FHG456

# Выдать значок напрямую пользователю или каналу/группе
python tools/badge_admin.py grant 8192628940 --preset dev --title-ru "Разработчик HerGram"
python tools/badge_admin.py grant -1005987060139 --preset official,verified --title-ru "HerDlz10"

# Посмотреть все активные значки или снять по ID
python tools/badge_admin.py list
python tools/badge_admin.py revoke 8192628940
```

## Форматы ссылок активации

`gen-code` выдаёт две ссылки:
1. `tg://hergram?badge=<CODE>` — открывает диалог активации сразу внутри HerGram.
2. `https://herstore.pages.dev/#hergram-code=<CODE>` — веб-страница HerStore с предпросмотром значка, остатком активаций и кнопкой перехода в приложение (внутри чатов HerGram перехватывается автоматически).
