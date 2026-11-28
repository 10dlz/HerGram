# HerGram (`xyz.dlz10.hergram`)

> **ALL RIGHTS RESERVED — READ-ONLY & INSPECTION ONLY (ТОЛЬКО ПРОСМОТР И АНАЛИЗ)**
>
> Copyright (c) 2026 `@dlz10.xyz` (`dlz10` / HerGram). **All Rights Reserved.**
> Лицензия: `LicenseRef-HerGram-AllRightsReserved-ReadOnly` — см. [LICENSE](LICENSE) и [NOTICE](NOTICE).
>
> **Жёсткие ограничения:**
> - **Разрешено:** ТОЛЬКО чтение и аудит кода / безопасности (проверка перед установкой APK).
> - **Строго запрещено:** копирование, форки, перенос кода в другие проекты, компиляция сторонних сборок, любое AI-переписывание («вайбкодинг»), обучение нейросетей на исходниках или ассетах, удаление копирайтов `@dlz10` и использование иконок или котиков HerGram в сторонних проектах.
> - *База Telegram for Android (`DrKLO/Telegram`) не включена в проприетарную собственность автора и остаётся под своей исходной лицензией GPLv2 в upstream-репозитории.*

* **Официальный Telegram-канал:** [@HerDlz10](https://t.me/HerDlz10) (`https://t.me/HerDlz10`)
* **Разработчик:** `@dlz10` (`@dlz10.xyz`)
* **Релизная сборка:** `build/HerGram-2.0-arm64.apk` (`arm64-v8a`)

---

## Возможности HerGram (Написано с нуля)

- **HerMax Material You 3 Violet UI (`HerDesign`, `HerTheme`, `HerAvatarKit`)**: фирменная тёмно-фиолетовая палитра `#110E19` / `#1C172B` / `#D0BCFF` (семечко `#633FA8`), динамический цвет из обоев на Android 12+, 4 формы аватарок (Круг, Сквиркл, Волна 12, Карточка) и 6 вариантов иконок лаунчера со скруглённой `H` без привязки к подписке.
- **Облачные бейджи Firebase (`HerCloudBadges`)**: фоновая автосинхронизация у всех пользователей через Firebase RTDB (`hermax-app`), значки в чатах, сообщениях и профиле, пресеты и выдача владельцем через [tools/badge_admin.py](tools/badge_admin.py).
- **Облачный профиль (`HerProfileCloud`)**: облачный баннер шапки и градиент в Firebase RTDB без сторонних ботов, настройка прямо из [HerProfileCloudActivity](src/xyz/dlz10/hergram/ui/HerProfileCloudActivity.java).
- **Котики-пасхалки HerMax (`HerKittyVault`)**: 4 эксклюзивных маскота-котика HerMax (`assets/cats/`), интерактивная витрина при 7 быстрых тапах по вкладке «Чаты» или через HerGram Studio и процедурный синтез мягкого мурлыканья (`AudioTrack`) без сторонних аудиофайлов.
- **Инструменты чата и защита (`HerAntiDelete`, `HerEditHistory`, `HerCleanLinks`, `HerPrivacy`)**: локальное сохранение удалённых сообщений с меткой `[Удалено]`, просмотр истории правок («История изменений»), автоочистка трекинг-параметров (`utm_*`, `fbclid`, `yclid`) при открытии ссылок, настройка строк и шрифта поля ввода, а также режим стримера (маскировка номера/`@username` и `FLAG_SECURE`).
- **Стрики и музыка (`HerStreaks`, `HerLyrics`)**: счётчик дней активной переписки (`🔥`) с диалогом прогресса по долгому тапу на статус чата и поиск текста песен прямо из аудиоплеера.
- **Приветствие и канал (`HerChannelInvite`, `HerStudioActivity`)**: верхняя капсула «Добро пожаловать в HerGram» и приглашение вступить в [@HerDlz10](https://t.me/HerDlz10).

## Документация для публикации

- [docs/architecture.md](docs/architecture.md) — архитектура `xyz.dlz10.hergram` и карта интеграционных хуков (`patch/telegram_hooks.patch`).
- [docs/release.md](docs/release.md) — реквизиты релизного APK (`arm64-v8a`, SHA-256, подпись v1+v2) для выкладки на сайт и GitHub.
- [docs/badges.md](docs/badges.md) — инструкция по выдаче и отзыву облачных бейджей через `tools/badge_admin.py`.

---

## Выдача значков (для `dlz10`)

См. [docs/badges.md](docs/badges.md) и скрипт [tools/badge_admin.py](tools/badge_admin.py):

```bash
# Выдать бейдж пользователю по Telegram ID (синхронизируется у всех пользователей HerGram)
python tools/badge_admin.py grant 123456789 --preset dev --title "HerGram Creator" --title-ru "Создатель HerGram"
```
