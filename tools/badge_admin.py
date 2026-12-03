# -*- coding: utf-8 -*-
"""HerGram Cloud Badges & Voucher Code Admin CLI (@dlz10).

Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly

Manages direct grants (/hergram/badges) and ECDSA-signed multi-use activation
codes & links (/hergram/codes, /hergram/vmeta, /hergram/vgates) directly over
HTTPS without invoking hanging firebase.cmd subprocesses.
"""
from __future__ import annotations

import argparse
import base64
import hashlib
import json
import os
import re
import secrets
import sys
import time
import urllib.error
import urllib.parse
import urllib.request

try:
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    if hasattr(sys.stderr, "reconfigure"):
        sys.stderr.reconfigure(encoding="utf-8", errors="replace")
except Exception:
    pass

SECRET_FILE = os.path.join(os.path.dirname(os.path.abspath(__file__)), "badge_admin_secret.json")
FB_CFG_FILE = os.path.expanduser(r"~\.config\configstore\firebase-tools.json")

CHANNEL_URL = "https://t.me/HerDlz10"
WEB_REDEEM_PREFIX = "https://herstore.pages.dev/#hergram-code="
CODE_ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"

# Synced 1-to-1 with xyz.dlz10.hergram.HerCloudBadges.CATALOG
# key -> (color1, color2, shape, title_en, title_ru, about_en, about_ru)
# shape: 0=Scallop, 1=Shield, 2=Hex, 3=Diamond
PRESETS = {
    "dev": ("633FA8", "A67DFF", 0, "HerGram Developer", "Разработчик HerGram", "Created & maintains HerGram.", "Создатель и разработчик HerGram."),
    "creator": ("F59E0B", "9333EA", 1, "Project Founder", "Основатель @dlz10", "Founder of HerGram & @HerDlz10.", "Основатель экосистемы HerMax / HerGram."),
    "supporter": ("EC4899", "8B5CF6", 0, "Supporter", "Саппортер HerGram", "Supported HerGram development with a donation.", "Поддержал развитие HerGram донатом."),
    "patron": ("F59E0B", "DB2777", 3, "Patron", "Меценат проекта", "Generous patron helping HerGram grow.", "Крупный спонсор развития HerGram."),
    "donor_cat": ("F472B6", "9333EA", 0, "Donor Kitty", "Донат-Котик", "Special cat lover & project supporter.", "Особый котик-покровитель проекта."),
    "verified": ("7B52CC", "A98BFF", 0, "Verified", "Подтверждённый", "Verified HerGram profile or community.", "Подтверждённый профиль или канал."),
    "official": ("5E4AE3", "9A7DFF", 1, "Official Community", "Официальный чат / канал", "Official partner community verified by @dlz10.", "Официальное сообщество, проверенное @dlz10."),
    "partner": ("6366F1", "EC4899", 2, "Partner", "Партнёр HerGram", "Official project partner.", "Официальный партнёр проекта."),
    "friend": ("C084FC", "818CF8", 0, "HerGram Friend", "Друг @dlz10", "Close friend of the developer.", "Близкий друг разработчика."),
    "vip": ("0EA5E9", "8B5CF6", 2, "VIP Status", "VIP статус", "Exclusive VIP member of HerGram.", "Эксклюзивный VIP-участник HerGram."),
    "mod": ("3B82F6", "6366F1", 1, "Moderator", "Модератор", "Trusted community moderator.", "Модератор сообщества @HerDlz10."),
    "og": ("10B981", "6366F1", 1, "OG Pioneer", "Первопроходец (OG)", "Joined HerGram from the very beginning.", "С HerGram с самых первых версий."),
    "beta": ("14B8A6", "6366F1", 2, "Beta Tester", "Бета-тестер", "Helps test new HerGram builds & report bugs.", "Помогает тестировать новые сборки HerGram."),
    "star": ("8E6FE6", "C4B5FD", 0, "Supporter Star", "Участник @HerDlz10", "Active community member of @HerDlz10.", "Активный участник канала @HerDlz10."),
    "kitty": ("9E7BFF", "F472B6", 0, "HerMax Kitty", "Котик HerMax", "Guardian of HerMax mascots.", "Хранитель талисманов HerMax."),
    "paw": ("F472B6", "A855F7", 0, "Soft Paws", "Лапка HerMax", "Purr-approved profile.", "Профиль с кошачьим одобрением."),
    "music": ("5C3D99", "8B5CF6", 0, "Music Lover", "Меломан", "Lives by playlists and tracks.", "Делится музыкой в HerGram."),
    "headphones": ("6D28D9", "EC4899", 2, "DJ / Vibe", "Диджей / Вайб", "Curates tracks & mood.", "Создаёт музыкальный вайб."),
    "flame": ("F97316", "EF4444", 0, "Streak Legend", "Легенда серий", "Long mutual streak holder.", "Обладатель длинной серии огоньков."),
    "lightning": ("FBBF24", "8B5CF6", 3, "Turbo Lightning", "Молния", "Fastest responder in chat.", "Молниеносный участник чатов."),
    "ghost": ("64748B", "8E6FE6", 0, "Stealth Ghost", "Призрак", "Master of privacy and stealth.", "Мастер приватности и антиудаления."),
    "moon": ("312E81", "7C3AED", 0, "Night Owl", "Ночной кодер", "Active when the city sleeps.", "Онлайн глубокой ночью."),
    "coffee": ("B45309", "7C3AED", 0, "Coffee Break", "Кофе-брейк", "Fueled by espresso and chats.", "Работает на кофеине и идеях."),
    "sparkles": ("A855F7", "38BDF8", 0, "Stardust", "Звёздная пыль", "Bright aesthetic energy.", "Несёт эстетику и настроение."),
    "rocket": ("EF4444", "8B5CF6", 2, "Launch Crew", "Ракета", "Early booster of new drops.", "Всегда на старте новых релизов."),
    "bot": ("0EA5E9", "633FA8", 2, "Verified Bot", "Проверенный бот", "Helpful automation bot in HerGram.", "Проверенный бот сообщества."),
    "channel": ("7C3AED", "F43F5E", 1, "Featured Channel", "Топ-канал", "Featured channel in HerGram ecosystem.", "Рекомендованный канал HerGram."),
    "h": ("633FA8", "8E6FE6", 0, "HerGram Badge", "Значок HerGram", "Issued by @dlz10.", "Выдан разработчиком @dlz10."),
}

# --- Pure-Python stdlib NIST P-256 ECDSA (Zero external packages required) ---
_P = 0xFFFFFFFF00000001000000000000000000000000FFFFFFFFFFFFFFFFFFFFFFFF
_A = _P - 3
_N = 0xFFFFFFFF00000000FFFFFFFFFFFFFFFFBCE6FAADA7179E84F3B9CAC2FC632551
_GX = 0x6B17D1F2E12C4247F8BCE6E563A440F277037D812DEB33A0F4A13945D898C296
_GY = 0x4FE342E2FE1A7F9B8EE7EB4A7C0F9E162BCE33576B315ECECBB6406837BF51F5


def _pt_add(p1, p2):
    if p1 is None:
        return p2
    if p2 is None:
        return p1
    x1, y1 = p1
    x2, y2 = p2
    if x1 == x2:
        if (y1 + y2) % _P == 0:
            return None
        lam = (3 * x1 * x1 + _A) * pow(2 * y1, -1, _P) % _P
    else:
        lam = (y2 - y1) * pow(x2 - x1, -1, _P) % _P
    x3 = (lam * lam - x1 - x2) % _P
    y3 = (lam * (x1 - x3) - y1) % _P
    return (x3, y3)


def _pt_mul(k, pt=(_GX, _GY)):
    res = None
    add = pt
    while k > 0:
        if k & 1:
            res = _pt_add(res, add)
        add = _pt_add(add, add)
        k >>= 1
    return res


def _asn1_len(n: int) -> bytes:
    if n < 0x80:
        return bytes([n])
    b = n.to_bytes((n.bit_length() + 7) // 8, "big")
    return bytes([0x80 | len(b)]) + b


def _tlv(tag: int, val: bytes) -> bytes:
    return bytes([tag]) + _asn1_len(len(val)) + val


def _int_der(val: int) -> bytes:
    b = val.to_bytes(max(1, (val.bit_length() + 7) // 8), "big")
    if b[0] & 0x80:
        b = b"\x00" + b
    return _tlv(0x02, b)


def _priv_d_from_pkcs8(pkcs8_b64: str) -> int:
    der = base64.b64decode(pkcs8_b64)
    idx = der.find(b"\x02\x01\x01\x04\x20")
    if idx < 0:
        raise ValueError("Invalid PKCS#8 P-256 private key in badge_admin_secret.json")
    return int.from_bytes(der[idx + 5 : idx + 37], "big")


def sign_ecdsa_b64u(priv_b64: str, payload: str) -> str:
    d = _priv_d_from_pkcs8(priv_b64)
    z = int.from_bytes(hashlib.sha256(payload.encode("utf-8")).digest(), "big")
    while True:
        k = 1 + secrets.randbelow(_N - 1)
        x1, _ = _pt_mul(k)
        r = x1 % _N
        if r == 0:
            continue
        s = (pow(k, -1, _N) * (z + r * d)) % _N
        if s == 0:
            continue
        if s > _N // 2:
            s = _N - s
        der = _tlv(0x30, _int_der(r) + _int_der(s))
        return base64.urlsafe_b64encode(der).decode("ascii").rstrip("=")


def load_secret() -> dict:
    if not os.path.isfile(SECRET_FILE):
        raise SystemExit(
            f"[ОШИБКА] Не найден файл секретов: {SECRET_FILE}\n"
            "Этот файл хранит приватный ключ подписи кодов и не кладётся на GitHub."
        )
    with open(SECRET_FILE, "r", encoding="utf-8") as f:
        return json.load(f)


def _oauth_client_pair() -> tuple[str, str]:
    cid = os.environ.get("FIREBASE_OAUTH_CLIENT_ID", "").strip()
    csec = os.environ.get("FIREBASE_OAUTH_CLIENT_SECRET", "").strip()
    if cid and csec:
        return cid, csec
    if os.path.isfile(SECRET_FILE):
        with open(SECRET_FILE, "r", encoding="utf-8") as f:
            sec = json.load(f)
        cid = str(sec.get("oauth_client_id", "")).strip()
        csec = str(sec.get("oauth_client_secret", "")).strip()
        if cid and csec:
            return cid, csec
    raise RuntimeError(
        f"Укажите oauth_client_id и oauth_client_secret в {SECRET_FILE} "
        "или в переменных окружения FIREBASE_OAUTH_CLIENT_ID / FIREBASE_OAUTH_CLIENT_SECRET."
    )


def get_oauth_token() -> str:
    if not os.path.isfile(FB_CFG_FILE):
        raise RuntimeError(f"Нет локального токена Firebase CLI: {FB_CFG_FILE} (выполни firebase login)")
    with open(FB_CFG_FILE, "r", encoding="utf-8") as f:
        cfg = json.load(f)
    tok = cfg.get("tokens", {})
    exp = int(tok.get("expires_at", 0) or 0)
    if tok.get("access_token") and int(time.time() * 1000) < exp - 60_000:
        return tok["access_token"]
    refresh = tok.get("refresh_token")
    if not refresh:
        raise RuntimeError("В конфиге Firebase нет refresh_token. Выполни firebase login.")
    client_id, client_secret = _oauth_client_pair()
    data = urllib.parse.urlencode(
        {
            "grant_type": "refresh_token",
            "refresh_token": refresh,
            "client_id": client_id,
            "client_secret": client_secret,
        }
    ).encode("utf-8")
    req = urllib.request.Request("https://oauth2.googleapis.com/token", data=data, method="POST")
    with urllib.request.urlopen(req, timeout=12) as resp:
        res = json.loads(resp.read().decode("utf-8"))
    tok["access_token"] = res["access_token"]
    tok["expires_in"] = res.get("expires_in", 3600)
    tok["expires_at"] = int((time.time() + int(tok["expires_in"])) * 1000)
    cfg["tokens"] = tok
    with open(FB_CFG_FILE, "w", encoding="utf-8") as f:
        json.dump(cfg, f)
    return tok["access_token"]


def http_json(url: str, method: str = "GET", body=None, use_oauth: bool = False):
    if use_oauth:
        sep = "&" if "?" in url else "?"
        url = f"{url}{sep}access_token={urllib.parse.quote(get_oauth_token())}"
    raw_data = None if body is None else json.dumps(body, ensure_ascii=False).encode("utf-8")
    req = urllib.request.Request(
        url,
        data=raw_data,
        method=method,
        headers={
            "Accept": "application/json",
            "Content-Type": "application/json; charset=utf-8",
            "User-Agent": "HerGramBadgeAdmin/3.0",
        },
    )
    with urllib.request.urlopen(req, timeout=15) as resp:
        txt = resp.read().decode("utf-8", errors="replace").strip()
        if not txt or txt == "null":
            return None
        return json.loads(txt)


def normalize_peer_id(raw: int) -> int:
    if raw == 0:
        return 0
    if raw < -1_000_000_000_000:
        s = str(-raw)
        if s.startswith("100") and len(s) > 3:
            return -int(s[3:])
    return raw


def parse_presets_csv(spec: str) -> list[str]:
    parts = [p.strip().lower() for p in re.split(r"[,+|\s]+", spec or "") if p.strip()]
    if not parts:
        return ["h"]
    for p in parts:
        if p not in PRESETS:
            raise ValueError(f"Неизвестный пресет: '{p}'. Доступные: {', '.join(sorted(PRESETS.keys()))}")
    return list(dict.fromkeys(parts))


def sanitize_sig_field(s: str) -> str:
    return (s or "").strip().replace("|", " ")


def fetch_direct_badges(secret: dict) -> list[dict]:
    base = secret["firebase_rtdb"].rstrip("/")
    data = http_json(f"{base}/badges.json")
    if isinstance(data, list):
        return [x for x in data if isinstance(x, dict)]
    if isinstance(data, dict):
        out = []
        for v in data.values():
            if isinstance(v, dict):
                out.append(v)
            elif isinstance(v, list):
                out.extend(x for x in v if isinstance(x, dict))
        return out
    return []


def push_direct_badges(secret: dict, badges: list[dict]) -> None:
    base = secret["firebase_rtdb"].rstrip("/")
    http_json(f"{base}/badges.json", method="PUT", body=badges, use_oauth=True)


def generate_complex_code(prefix: str = "HG", rand_len: int = 9) -> str:
    clean = re.sub(r"[^A-Z0-9]", "", (prefix or "HG").upper())[:12] or "HG"
    body = "".join(secrets.choice(CODE_ALPHABET) for _ in range(rand_len))
    return f"{clean}_{body}"


def build_voucher_sig(
    secret: dict,
    cid: str,
    presets_csv: str,
    max_uses: int,
    ts: int,
    allow_chats: int,
    shape: int,
    c1: str,
    c2: str,
    t_en: str,
    t_ru: str,
) -> str:
    canonical = (
        f"HGV1|{cid}|{presets_csv}|{max_uses}|{ts}|{allow_chats}|{shape}|"
        f"{sanitize_sig_field(c1)}|{sanitize_sig_field(c2)}|"
        f"{sanitize_sig_field(t_en)}|{sanitize_sig_field(t_ru)}"
    )
    return sign_ecdsa_b64u(secret["private_key_pkcs8_b64"], canonical)


def create_code(
    secret: dict,
    presets: list[str],
    uses: int = 1,
    prefix: str = "ABCD",
    custom_code: str = "",
    allow_chats: bool = True,
    title: str = "",
    title_ru: str = "",
    about: str = "",
    about_ru: str = "",
    color: str = "",
    color2: str = "",
    shape: int = -1,
    url: str = CHANNEL_URL,
) -> dict:
    if uses < 1 or uses > 5000:
        raise ValueError("Количество активаций должно быть от 1 до 5000")
    code = custom_code.strip().upper() if custom_code.strip() else generate_complex_code(prefix)
    if not re.fullmatch(r"[A-Z0-9_-]{4,64}", code):
        raise ValueError("Код должен содержать 4..64 символа A-Z, 0-9, _ или -")

    presets_csv = ",".join(presets)
    cid = "v_" + "".join(secrets.choice(CODE_ALPHABET.lower()) for _ in range(14))
    ts = int(time.time())
    allow_i = 1 if allow_chats else 0
    c1 = color.lstrip("#").strip()
    c2 = color2.lstrip("#").strip()
    sig = build_voucher_sig(secret, cid, presets_csv, uses, ts, allow_i, shape, c1, c2, title, title_ru)

    slots = {str(i): "".join(secrets.choice(CODE_ALPHABET) for _ in range(12)) for i in range(uses)}
    rtdb = secret["firebase_rtdb"].rstrip("/")
    ak = secret["ak"]

    vmeta = {
        "presets": presets_csv,
        "max": uses,
        "t": ts,
        "allow_chats": allow_i,
        "shape": shape,
        "sig": sig,
        "ak": ak,
        "code_tag": code[:6] + "***",
        "url": url or CHANNEL_URL,
    }
    if title:
        vmeta["title"] = title
    if title_ru:
        vmeta["title_ru"] = title_ru
    if about:
        vmeta["about"] = about
    if about_ru:
        vmeta["about_ru"] = about_ru
    if c1:
        vmeta["color"] = c1
    if c2:
        vmeta["color2"] = c2

    http_json(f"{rtdb}/vmeta/{urllib.parse.quote(cid)}.json", method="PUT", body=vmeta)
    http_json(f"{rtdb}/vgates/{urllib.parse.quote(cid)}.json", method="PUT", body={"s": slots, "ak": ak})

    code_doc = dict(vmeta)
    code_doc["cid"] = cid
    code_doc["s"] = slots
    http_json(f"{rtdb}/codes/{urllib.parse.quote(code)}.json", method="PUT", body=code_doc)

    return {
        "code": code,
        "cid": cid,
        "presets": presets_csv,
        "uses": uses,
        "allow_chats": allow_chats,
        "tg_link": f"tg://hergram?badge={code}",
        "web_link": f"{WEB_REDEEM_PREFIX}{code}",
    }


def print_presets() -> None:
    print("Доступные пресеты значков (28 стилей):")
    cols = []
    for k, (_c1, _c2, _sh, _ten, tru, _aen, _aru) in PRESETS.items():
        cols.append(f"  {k:11s} -> {tru}")
    for i in range(0, len(cols), 2):
        left = cols[i].ljust(40)
        right = cols[i + 1] if i + 1 < len(cols) else ""
        print(left + right)


def cmd_list(secret: dict) -> None:
    rtdb = secret["firebase_rtdb"].rstrip("/")
    direct = fetch_direct_badges(secret)
    print(f"=== Прямые значки (/hergram/badges): {len(direct)} ===")
    for b in direct:
        p = b.get("peer")
        print(f"  peer={p} | [{b.get('preset')}] {b.get('title_ru') or b.get('title')}")

    vmeta = http_json(f"{rtdb}/vmeta.json") or {}
    vclaims = http_json(f"{rtdb}/vclaims.json") or {}
    claim_count = 0
    lines = []
    if isinstance(vmeta, dict):
        for cid, meta in sorted(vmeta.items()):
            if not isinstance(meta, dict):
                continue
            slots = (vclaims.get(cid, {}) or {}).get("s")
            peers = []
            if isinstance(slots, dict):
                for _k, val in slots.items():
                    if isinstance(val, dict) and val.get("p"):
                        peers.append(val["p"])
            elif isinstance(slots, list):
                for val in slots:
                    if isinstance(val, dict) and val.get("p"):
                        peers.append(val["p"])
            claim_count += len(peers)
            if peers:
                lines.append(f"  cid={cid} [{meta.get('presets')}] -> {peers}")
    print(f"=== Активированные по кодам (/hergram/vclaims): {claim_count} ===")
    for line in lines:
        print(line)


def cmd_codes(secret: dict) -> None:
    rtdb = secret["firebase_rtdb"].rstrip("/")
    vmeta = http_json(f"{rtdb}/vmeta.json") or {}
    vclaims = http_json(f"{rtdb}/vclaims.json") or {}
    if not isinstance(vmeta, dict) or not vmeta:
        print("Созданных кодов / ссылок пока нет.")
        return
    print(f"Всего ваучеров: {len(vmeta)}")
    for cid, meta in sorted(vmeta.items()):
        if not isinstance(meta, dict):
            continue
        slots = (vclaims.get(cid, {}) or {}).get("s")
        peers = []
        if isinstance(slots, dict):
            peers = [v.get("p") for v in slots.values() if isinstance(v, dict) and v.get("p")]
        elif isinstance(slots, list):
            peers = [v.get("p") for v in slots if isinstance(v, dict) and v.get("p")]
        mx = int(meta.get("max", 1))
        print(
            f"  [{cid}] tag={meta.get('code_tag', ''):10s} | {len(peers)}/{mx} | "
            f"presets={meta.get('presets', meta.get('preset', '?'))} | peers={peers}"
        )


def cmd_revoke_code(secret: dict, code_or_cid: str) -> None:
    rtdb = secret["firebase_rtdb"].rstrip("/")
    val = code_or_cid.strip()
    cid = val
    code_key = val.upper()
    if not val.startswith("v_"):
        doc = http_json(f"{rtdb}/codes/{urllib.parse.quote(code_key)}.json")
        if isinstance(doc, dict) and doc.get("cid"):
            cid = doc["cid"]
        http_json(f"{rtdb}/codes/{urllib.parse.quote(code_key)}.json", method="DELETE", use_oauth=True)
    http_json(f"{rtdb}/vmeta/{urllib.parse.quote(cid)}.json", method="DELETE", use_oauth=True)
    http_json(f"{rtdb}/vgates/{urllib.parse.quote(cid)}.json", method="DELETE", use_oauth=True)
    http_json(f"{rtdb}/vclaims/{urllib.parse.quote(cid)}.json", method="DELETE", use_oauth=True)
    http_json(f"{rtdb}/vproofs/{urllib.parse.quote(cid)}.json", method="DELETE", use_oauth=True)
    print(f"Ваучер удалён/отозван: {code_or_cid} (cid={cid})")


def post_code_drop(res: dict, chat_id: str = "@HerGramMod", title: str = "", message: str = "") -> None:
    try:
        import tg_announce  # local sibling in tools/
    except ImportError:
        tools_dir = os.path.dirname(os.path.abspath(__file__))
        if tools_dir not in sys.path:
            sys.path.insert(0, tools_dir)
        import tg_announce

    token = tg_announce._load_token()
    presets = res.get("presets") or "supporter"
    uses = int(res.get("uses") or 1)
    code = str(res.get("code") or "").strip()
    post_title = (title or "").strip() or (f"Раздача значка {presets}!" if code else "Новости HerGram")
    default_msg = (
        f"Новый код на облачный значок **HerGram** (осталось активаций: `{uses}`).\n\n"
        "- Открой **HerGram -> Настройки -> Активировать код значка**\n"
        "- Или нажми кнопку ниже для активации через **HerStore**"
        if code else "Свежие новости и обновления экосистемы HerGram."
    )
    post_msg = (message or "").strip() or default_msg
    text, kb = tg_announce.build_news_post("hergram", post_title, post_msg, code, "", "")
    out = tg_announce._tg_call(
        token,
        "sendMessage",
        {
            "chat_id": chat_id or "@HerGramMod",
            "text": text,
            "parse_mode": "HTML",
            "disable_web_page_preview": True,
            "reply_markup": {"inline_keyboard": kb},
        },
    )
    msg_id = (out.get("result") or {}).get("message_id")
    print(f"[TG] Опубликовано в {chat_id or '@HerGramMod'}: message_id={msg_id}")


def interactive_loop(secret: dict) -> None:
    print("=== HerGram Cloud Badges Admin (PC) ===")
    print("База:", secret["firebase_rtdb"])
    while True:
        print("\n[1] Сгенерировать сложный код и ссылку (Саппортер / любой значок, на N активаций)")
        print("[2] Выдать значок напрямую по ID (пользователь / группа / канал)")
        print("[3] Снять прямые значки по ID")
        print("[4] Статус кодов и сколько осталось активаций")
        print("[5] Отозвать (удалить) код или cid")
        print("[6] Список всех выданных значков")
        print("[7] Каталог всех 28 пресетов значков")
        print("[8] Выложить существующий код / пост-анонс в @HerGramMod")
        print("[0] Выход")
        ch = input("Выбор> ").strip()
        if ch == "0":
            break
        try:
            if ch == "1":
                print_presets()
                spec = input("\nКакие значки (Enter = supporter, или напр. supporter,star): ").strip() or "supporter"
                presets = parse_presets_csv(spec)
                uses = int(input("На сколько активаций? (1..5000, Enter = 1): ").strip() or "1")
                count = int(input("Сколько разных кодов сгенерировать? (Enter = 1): ").strip() or "1")
                prefix = input("Префикс (Enter = SUPP или ABCD): ").strip() or ("SUPP" if presets == ["supporter"] else "ABCD")
                custom = ""
                if count == 1:
                    custom = input("Свой точный код (или Enter чтобы сгенерировать случайный сложный): ").strip()
                allow_c = (input("Разрешить активацию на канал/группу? [Y/n]: ").strip().lower() != "n")
                t_ru = input("Своё название значка (Enter = по умолчанию): ").strip()
                c1 = input("Свой цвет HEX (Enter = по умолчанию): ").strip()
                print("")
                generated = []
                for idx in range(count):
                    res = create_code(secret, presets, uses, prefix, custom, allow_c, title_ru=t_ru, color=c1)
                    generated.append(res)
                    print(f"--- Код #{idx + 1} ---")
                    print(f"  КОД          : {res['code']}")
                    print(f"  TG ссылка    : {res['tg_link']}")
                    print(f"  Web ссылка   : {res['web_link']}")
                    print(f"  Активации    : 0/{res['uses']} | Значки: {res['presets']}")
                if len(generated) == 1 and input("\nОпубликовать этот код постом в @HerGramMod? [y/N]: ").strip().lower() == "y":
                    chat_id = input("Канал (Enter = @HerGramMod): ").strip() or "@HerGramMod"
                    post_code_drop(generated[0], chat_id=chat_id)
            elif ch == "2":
                raw_peer = int(input("Telegram ID (человек >0, группа/канал с -100 или -): ").strip())
                peer = normalize_peer_id(raw_peer)
                print_presets()
                spec = input("Пресет (Enter = dev): ").strip() or "dev"
                presets = parse_presets_csv(spec)
                t_ru = input("Название (Enter = стандарт): ").strip()
                c1 = input("Цвет HEX (Enter = стандарт): ").strip()
                badges = fetch_direct_badges(secret)
                for pr in presets:
                    col_def, col2_def, shp_def, t_en, t_ru_def, a_en, a_ru_def = PRESETS[pr]
                    entry = {
                        "peer": peer,
                        "preset": pr,
                        "title": t_en,
                        "title_ru": t_ru or t_ru_def,
                        "about": a_en,
                        "about_ru": a_ru_def,
                        "color": (c1 or col_def).lstrip("#"),
                        "color2": col2_def,
                        "shape": shp_def,
                        "url": CHANNEL_URL,
                    }
                    badges = [b for b in badges if not (normalize_peer_id(int(b.get("peer", 0))) == peer and b.get("preset") == pr)]
                    badges.append(entry)
                push_direct_badges(secret, badges)
                print(f"[ГОТОВО] Выдано для peer={peer}: {', '.join(presets)}")
            elif ch == "3":
                raw_peer = int(input("ID для снятия прямых значков: ").strip())
                peer = normalize_peer_id(raw_peer)
                badges = fetch_direct_badges(secret)
                kept = [b for b in badges if normalize_peer_id(int(b.get("peer", 0))) != peer]
                push_direct_badges(secret, kept)
                print(f"[ГОТОВО] Сняты значки для {peer}. Осталось записей: {len(kept)}")
            elif ch == "4":
                cmd_codes(secret)
            elif ch == "5":
                target = input("Введи КОД или cid (v_...): ").strip()
                cmd_revoke_code(secret, target)
            elif ch == "6":
                cmd_list(secret)
            elif ch == "7":
                print_presets()
            elif ch == "8":
                chat_id = input("Канал (Enter = @HerGramMod): ").strip() or "@HerGramMod"
                code = input("Код значка (Enter = только текстовый пост): ").strip().upper()
                title = input("Заголовок (Enter = стандарт): ").strip()
                msg = input("Текст поста (Enter = стандарт): ").strip()
                post_code_drop({"code": code, "presets": "supporter", "uses": 1}, chat_id=chat_id, title=title, message=msg)
        except Exception as exc:
            print(f"[ОШИБКА] {exc}")


def main() -> int:
    p = argparse.ArgumentParser(description="HerGram Cloud Badges & Voucher Code Manager (@dlz10)")
    sub = p.add_subparsers(dest="cmd")

    sub.add_parser("list", help="List all direct & redeemed badges")
    sub.add_parser("codes", help="List voucher codes & remaining uses")
    sub.add_parser("presets", help="Show all 28 badge presets")
    sub.add_parser("clear", help="Clear direct /hergram/badges list")
    sub.add_parser("clean-badges", help="Deduplicate & normalize -100 IDs in /hergram/badges")

    g = sub.add_parser("grant", help="Directly grant badge(s) to user, group or channel ID")
    g.add_argument("peer", type=int, help="User ID (>0) or Group/Channel ID (-100... or -...)")
    g.add_argument("--preset", default="h", help="Preset(s), e.g. dev or supporter,star")
    g.add_argument("--title", default="")
    g.add_argument("--title-ru", default="")
    g.add_argument("--about", default="")
    g.add_argument("--about-ru", default="")
    g.add_argument("--color", default="")
    g.add_argument("--color2", default="")
    g.add_argument("--shape", type=int, default=-1, help="0=Scallop, 1=Shield, 2=Hex, 3=Diamond")
    g.add_argument("--url", default=CHANNEL_URL)

    r = sub.add_parser("revoke", help="Revoke direct badge(s) for peer ID")
    r.add_argument("peer", type=int)
    r.add_argument("--preset", default=None)

    gc = sub.add_parser("gen-code", help="Generate complex redeemable badge code(s) & links")
    gc.add_argument("--preset", default="supporter", help="Preset(s), e.g. supporter or official,verified")
    gc.add_argument("--uses", type=int, default=1, help="Max activations 1..5000 (default: 1)")
    gc.add_argument("--count", type=int, default=1, help="Generate K unique codes at once (default: 1)")
    gc.add_argument("--prefix", default="ABCD", help="Code prefix before underscore (e.g. ABCD -> ABCD_9K2M4X7P1)")
    gc.add_argument("--code", default="", help="Exact custom code (e.g. ABCD_123FHG456)")
    gc.add_argument("--no-chats", action="store_true", help="Disallow redeeming on channels/groups")
    gc.add_argument("--title", default="")
    gc.add_argument("--title-ru", default="")
    gc.add_argument("--about", default="")
    gc.add_argument("--about-ru", default="")
    gc.add_argument("--color", default="")
    gc.add_argument("--color2", default="")
    gc.add_argument("--shape", type=int, default=-1)
    gc.add_argument("--url", default=CHANNEL_URL)
    gc.add_argument("--post", action="store_true", help="Automatically post generated code to @HerGramMod")
    gc.add_argument("--post-chat", default="@HerGramMod", help="Target Telegram channel for --post")
    gc.add_argument("--post-title", default="", help="Custom Telegram post heading for --post")
    gc.add_argument("--post-msg", default="", help="Custom Telegram post text for --post")

    rc = sub.add_parser("revoke-code", help="Delete/revoke voucher code or cid")
    rc.add_argument("target", help="Exact code or cid (v_...)")

    args = p.parse_args()
    if args.cmd == "presets":
        print_presets()
        return 0

    secret = load_secret()
    if not args.cmd:
        interactive_loop(secret)
        return 0

    if args.cmd == "list":
        cmd_list(secret)
        return 0
    if args.cmd == "codes":
        cmd_codes(secret)
        return 0
    if args.cmd == "clear":
        push_direct_badges(secret, [])
        print("Cleared /hergram/badges.")
        return 0
    if args.cmd == "clean-badges":
        badges = fetch_direct_badges(secret)
        cleaned = []
        seen = set()
        for b in badges:
            p = normalize_peer_id(int(b.get("peer", 0)))
            if p == 0:
                continue
            pr = b.get("preset", "h")
            if (p, pr) in seen:
                continue
            seen.add((p, pr))
            nb = dict(b)
            nb["peer"] = p
            cleaned.append(nb)
        push_direct_badges(secret, cleaned)
        print(f"Normalized {len(badges)} -> {len(cleaned)} direct badges.")
        return 0
    if args.cmd == "revoke-code":
        cmd_revoke_code(secret, args.target)
        return 0
    if args.cmd == "gen-code":
        presets = parse_presets_csv(args.preset)
        if args.code and args.count > 1:
            raise SystemExit("Нельзя указать одновременно --code и --count > 1.")
        for idx in range(max(1, args.count)):
            res = create_code(
                secret,
                presets,
                uses=args.uses,
                prefix=args.prefix,
                custom_code=args.code,
                allow_chats=not args.no_chats,
                title=args.title,
                title_ru=args.title_ru,
                about=args.about,
                about_ru=args.about_ru,
                color=args.color,
                color2=args.color2,
                shape=args.shape,
                url=args.url,
            )
            print(f"CODE={res['code']}")
            print(f"TG_LINK={res['tg_link']}")
            print(f"WEB_LINK={res['web_link']}")
            print(f"USES=0/{res['uses']} PRESETS={res['presets']} ALLOW_CHATS={res['allow_chats']}")
            if args.post and idx == 0:
                post_code_drop(res, chat_id=args.post_chat, title=args.post_title, message=args.post_msg)
            if args.count > 1 and idx + 1 < args.count:
                print("-" * 48)
        return 0

    peer = normalize_peer_id(args.peer)
    badges = fetch_direct_badges(secret)
    if args.cmd == "revoke":
        kept = [
            b for b in badges
            if not (normalize_peer_id(int(b.get("peer", 0))) == peer and (args.preset is None or b.get("preset") == args.preset))
        ]
        push_direct_badges(secret, kept)
        print(f"Revoked for {peer}. Remaining direct badges: {len(kept)}")
        return 0

    if args.cmd == "grant":
        presets = parse_presets_csv(args.preset)
        for pr in presets:
            col_def, col2_def, shp_def, t_en, t_ru, a_en, a_ru = PRESETS[pr]
            entry = {
                "peer": peer,
                "preset": pr,
                "title": args.title or t_en,
                "title_ru": args.title_ru or t_ru,
                "about": args.about or a_en,
                "about_ru": args.about_ru or a_ru,
                "color": (args.color or col_def).lstrip("#"),
                "color2": (args.color2 or col2_def).lstrip("#"),
                "shape": args.shape if args.shape >= 0 else shp_def,
                "url": args.url or CHANNEL_URL,
            }
            badges = [
                b for b in badges
                if not (normalize_peer_id(int(b.get("peer", 0))) == peer and b.get("preset") == pr)
            ]
            badges.append(entry)
        push_direct_badges(secret, badges)
        print(f"Granted peer={peer}: {', '.join(presets)}")
        return 0

    return 1


if __name__ == "__main__":
    raise SystemExit(main())
