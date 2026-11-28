# HerGram Cloud Badges (`Firebase RTDB`)

> Copyright (c) 2026 `@dlz10.xyz` (`dlz10` / HerGram). All Rights Reserved.

Значки HerGram хранятся в Firebase Realtime Database (`hermax-app`) по пути `/hergram/badges` и **автоматически синхронизируются** у всех пользователей приложения при запуске и каждые 5 минут в фоне (без обновления APK).

## Управление значками (`tools/badge_admin.py`)

Для выдачи значков используются локальные права авторизованного Firebase CLI аккаунта:

```bash
# Посмотреть текущие значки в Firebase
python tools/badge_admin.py list

# Выдать значок пользователю по ID (пресеты: dev, verified, friend, music, flame, kitty, star, h)
python tools/badge_admin.py grant 123456789 --preset dev --title-ru "Разработчик HerGram"

# Выдать значок каналу или чату (ID с минусом)
python tools/badge_admin.py grant -1001234567890 --preset verified --title "HerDlz10"

# Снять значок
python tools/badge_admin.py revoke 123456789

# Очистить все значки
python tools/badge_admin.py clear
```
