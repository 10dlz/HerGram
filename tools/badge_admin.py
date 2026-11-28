# -*- coding: utf-8 -*-
"""HerGram Cloud Badges Admin CLI (@dlz10).

Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram). All Rights Reserved.
SPDX-License-Identifier: LicenseRef-HerGram-AllRightsReserved-ReadOnly

Manages /hergram/badges in Firebase RTDB (hermax-app) using local Firebase CLI
credentials (never stores credentials inside the app or repository).
"""
import argparse
import json
import os
import subprocess
import sys
import tempfile
import urllib.request

RTDB_URL = "https://hermax-app-default-rtdb.europe-west1.firebasedatabase.app/hergram/badges.json"
PROJECT_ID = "hermax-app"
INSTANCE_ID = "hermax-app-default-rtdb"
CHANNEL_URL = "https://t.me/HerDlz10"

PRESETS = {
    "dev": ("633FA8", "HerGram Developer", "Разработчик HerGram", "Created & maintains HerGram.", "Создатель и разработчик HerGram."),
    "verified": ("7B52CC", "Verified", "Подтверждённый", "Verified community profile.", "Подтверждённый профиль."),
    "friend": ("D0BCFF", "HerGram Friend", "Друг @dlz10", "Close friend of the developer.", "Близкий друг разработчика."),
    "music": ("5C3D99", "Music Lover", "Меломан", "Shares tracks in HerGram.", "Делится музыкой в HerGram."),
    "flame": ("E06C4A", "Streak Legend", "Легенда серий", "Long mutual streak holder.", "Обладатель длинной серии."),
    "kitty": ("9E7BFF", "HerMax Kitty", "Котик HerMax", "Guardian of HerMax mascots.", "Хранитель талисманов HerMax."),
    "star": ("8E6FE6", "Supporter", "Участник @HerDlz10", "Active member of @HerDlz10.", "Активный участник @HerDlz10."),
    "h": ("633FA8", "HerGram Badge", "Значок HerGram", "Issued by @dlz10.", "Выдан разработчиком @dlz10."),
}


def find_firebase_cmd():
    local = r"D:\HerGramBuild\.tools\node_modules\.bin\firebase.cmd"
    if os.path.isfile(local):
        return local
    return "firebase"


def fetch_badges():
    req = urllib.request.Request(RTDB_URL, headers={"Accept": "application/json"})
    with urllib.request.urlopen(req, timeout=15) as resp:
        raw = resp.read().decode("utf-8").strip()
    if not raw or raw == "null":
        return []
    data = json.loads(raw)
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


def push_badges(badges):
    fd, tmp_path = tempfile.mkstemp(prefix="hergram_badges_", suffix=".json")
    try:
        with os.fdopen(fd, "w", encoding="utf-8", newline="\n") as f:
            json.dump(badges, f, ensure_ascii=False, indent=2)
        cmd = [
            find_firebase_cmd(),
            "database:set",
            "/hergram/badges",
            tmp_path,
            "--project", PROJECT_ID,
            "--instance", INSTANCE_ID,
            "--force",
            "--non-interactive",
        ]
        res = subprocess.run(cmd, check=False)
        if res.returncode != 0:
            raise SystemExit(res.returncode)
    finally:
        if os.path.exists(tmp_path):
            os.remove(tmp_path)


def main():
    p = argparse.ArgumentParser(description="HerGram Firebase Cloud Badges Manager (@dlz10)")
    sub = p.add_subparsers(dest="cmd", required=True)

    sub.add_parser("list", help="List all active badges from Firebase")
    sub.add_parser("clear", help="Remove all badges")

    g = sub.add_parser("grant", help="Grant or update a badge for a Telegram user/channel ID")
    g.add_argument("peer", type=int, help="Telegram user ID (positive) or channel/group ID (negative)")
    g.add_argument("--preset", choices=sorted(PRESETS.keys()), default="h")
    g.add_argument("--title", default="")
    g.add_argument("--title-ru", default="")
    g.add_argument("--about", default="")
    g.add_argument("--about-ru", default="")
    g.add_argument("--color", default="")
    g.add_argument("--url", default=CHANNEL_URL)

    r = sub.add_parser("revoke", help="Revoke badge(s) for a Telegram peer ID")
    r.add_argument("peer", type=int)
    r.add_argument("--preset", default=None, help="Optional: revoke only this preset")

    args = p.parse_args()
    if args.cmd == "list":
        badges = fetch_badges()
        print(json.dumps(badges, ensure_ascii=False, indent=2))
        print(f"Total: {len(badges)} badge(s)")
        return

    if args.cmd == "clear":
        push_badges([])
        print("Cleared all badges in Firebase.")
        return

    badges = fetch_badges()
    if args.cmd == "revoke":
        kept = [
            b for b in badges
            if not (int(b.get("peer", 0)) == args.peer and (args.preset is None or b.get("preset") == args.preset))
        ]
        push_badges(kept)
        print(f"Revoked badges for {args.peer}. Remaining: {len(kept)}")
        return

    if args.cmd == "grant":
        color_def, t_en, t_ru, a_en, a_ru = PRESETS[args.preset]
        entry = {
            "peer": args.peer,
            "preset": args.preset,
            "title": args.title or t_en,
            "title_ru": args.title_ru or t_ru,
            "about": args.about or a_en,
            "about_ru": args.about_ru or a_ru,
            "color": (args.color or color_def).lstrip("#"),
            "url": args.url or CHANNEL_URL,
        }
        badges = [
            b for b in badges
            if not (int(b.get("peer", 0)) == args.peer and b.get("preset") == args.preset)
        ]
        badges.append(entry)
        push_badges(badges)
        print("Granted badge:", json.dumps(entry, ensure_ascii=False))


if __name__ == "__main__":
    main()
