# -*- coding: utf-8 -*-
"""HerGram Telegram Channel Announcer (@HerDlz10).

Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram).
SPDX-License-Identifier: GPL-2.0-or-later

Reads TG_BOT_TOKEN from environment (GitHub Actions Secret) or optional
gitignored tools/tg_secret.json and posts formatted release / news updates
to the official Telegram channel via Bot API.
"""
from __future__ import annotations

import argparse
import html
import json
import os
import re
import sys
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

DEFAULT_CHAT_ID = "@HerDlz10"
DEFAULT_STORE_URL = "https://herstore.pages.dev"
DEFAULT_REPO = "10dlz/HerGram"


def _load_token() -> str:
    env_tok = os.environ.get("TG_BOT_TOKEN", "").strip()
    if env_tok:
        return env_tok
    secret_path = os.path.join(os.path.dirname(os.path.abspath(__file__)), "tg_secret.json")
    if os.path.isfile(secret_path):
        with open(secret_path, "r", encoding="utf-8") as f:
            data = json.load(f)
        tok = str(data.get("bot_token", "")).strip()
        if tok:
            return tok
    raise SystemExit("TG_BOT_TOKEN is not set in environment and tools/tg_secret.json was not found.")


def _tg_call(token: str, method: str, payload: dict) -> dict:
    url = f"https://api.telegram.org/bot{token}/{method}"
    raw = json.dumps(payload, ensure_ascii=False).encode("utf-8")
    req = urllib.request.Request(
        url,
        data=raw,
        method="POST",
        headers={"Content-Type": "application/json; charset=utf-8", "User-Agent": "HerGram-CI-Announcer/1.0"},
    )
    try:
        with urllib.request.urlopen(req, timeout=20) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        err_body = e.read().decode("utf-8", errors="replace")
        raise RuntimeError(f"Telegram API {method} HTTP {e.code}: {err_body}") from e


def _gh_release(repo: str, tag: str) -> dict | None:
    if tag and tag.lower() != "latest":
        url = f"https://api.github.com/repos/{repo}/releases/tags/{urllib.parse.quote(tag)}"
    else:
        url = f"https://api.github.com/repos/{repo}/releases/latest"
    headers = {"Accept": "application/vnd.github+json", "User-Agent": "HerGram-CI-Announcer/1.0"}
    gh_tok = os.environ.get("GITHUB_TOKEN", "").strip()
    if gh_tok:
        headers["Authorization"] = f"Bearer {gh_tok}"
    req = urllib.request.Request(url, headers=headers)
    try:
        with urllib.request.urlopen(req, timeout=20) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except Exception:
        return None


def _format_notes_html(raw: str, max_len: int = 2600) -> str:
    if not raw:
        return ""
    out_lines: list[str] = []
    for line in raw.replace("\r\n", "\n").splitlines():
        s = line.strip()
        if not s:
            out_lines.append("")
            continue
        if s.startswith("#"):
            heading = s.lstrip("#").strip()
            out_lines.append(f"<b>{html.escape(heading)}</b>")
            continue
        if s.startswith("- ") or s.startswith("* "):
            s = "• " + s[2:].strip()
        escaped = html.escape(s)
        escaped = re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", escaped)
        escaped = re.sub(r"`([^`]+)`", r"<code>\1</code>", escaped)
        out_lines.append(escaped)
    text = "\n".join(out_lines).strip()
    text = re.sub(r"\n{3,}", "\n\n", text)
    if len(text) > max_len:
        text = text[: max_len - 3].rstrip() + "..."
    return text


def build_release_post(repo: str, app_name: str, app_id: str, tag: str, title: str, body: str, apk_url: str, sha256: str) -> tuple[str, list[list[dict]]]:
    rel = _gh_release(repo, tag) if (not body or not apk_url or not tag or tag == "latest") else None
    if isinstance(rel, dict):
        tag = tag if (tag and tag != "latest") else str(rel.get("tag_name", "") or "latest")
        if not title:
            title = str(rel.get("name", "") or f"{app_name} {tag}")
        if not body:
            body = str(rel.get("body", "") or "")
        if not apk_url:
            for asset in rel.get("assets", []) or []:
                dl = str(asset.get("browser_download_url", ""))
                if dl.lower().endswith(".apk"):
                    apk_url = dl
                    digest = str(asset.get("digest", "") or "")
                    if not sha256 and digest.startswith("sha256:"):
                        sha256 = digest.split(":", 1)[1]
                    break
            if not apk_url:
                apk_url = str(rel.get("html_url", "") or f"https://github.com/{repo}/releases")

    clean_tag = tag or "update"
    header = title.strip() or f"{app_name} {clean_tag}"
    parts = [f"🚀 <b>Вышло обновление {html.escape(header)}</b>"]

    formatted_body = _format_notes_html(body)
    if formatted_body:
        parts.append(formatted_body)

    if sha256:
        parts.append(f"🔐 <b>SHA-256:</b> <code>{html.escape(sha256.strip())}</code>")

    store_app_url = f"{DEFAULT_STORE_URL}/#app={urllib.parse.quote(app_id)}"
    badges_url = f"{DEFAULT_STORE_URL}/#{urllib.parse.quote(app_id)}-badges"
    parts.append(f"🌐 <b>HerStore:</b> {DEFAULT_STORE_URL}  ·  📢 @HerDlz10")

    kb: list[list[dict]] = []
    if apk_url and apk_url.startswith(("http://", "https://")):
        kb.append([{"text": f"⬇️ Скачать {app_name} ({clean_tag})", "url": apk_url}])
    kb.append([
        {"text": "🏪 Открыть в HerStore", "url": store_app_url},
        {"text": "🏷 Значки и коды", "url": badges_url},
    ])
    return "\n\n".join(parts), kb


def build_news_post(app_id: str, title: str, message: str, badge_code: str, button_text: str, button_url: str) -> tuple[str, list[list[dict]]]:
    parts: list[str] = []
    if title.strip():
        parts.append(f"✨ <b>{html.escape(title.strip())}</b>")
    if message.strip():
        parts.append(_format_notes_html(message, max_len=3000))

    kb: list[list[dict]] = []
    clean_code = re.sub(r"[^A-Za-z0-9_-]", "", badge_code or "").upper()
    if clean_code:
        code_url = f"{DEFAULT_STORE_URL}/#{urllib.parse.quote(app_id)}-code={urllib.parse.quote(clean_code)}"
        parts.append(
            f"🎁 <b>Код значка:</b> <code>{html.escape(clean_code)}</code>\n"
            f"👉 Активировать: {code_url}"
        )
        kb.append([{"text": f"🏷 Активировать {clean_code}", "url": code_url}])

    if button_text.strip() and button_url.strip().startswith(("http://", "https://")):
        kb.append([{"text": button_text.strip(), "url": button_url.strip()}])
    elif not kb:
        kb.append([{"text": "🏪 Каталог HerStore", "url": f"{DEFAULT_STORE_URL}/#app={urllib.parse.quote(app_id)}"}])

    parts.append("📢 @HerDlz10  ·  👤 @dlz10")
    return "\n\n".join(parts), kb


def main() -> int:
    ap = argparse.ArgumentParser(description="Post HerGram / HerMax announcements to @HerDlz10")
    ap.add_argument("--mode", choices=["release", "news"], default=os.environ.get("ANNOUNCE_MODE", "release"))
    ap.add_argument("--chat-id", default=os.environ.get("TG_CHAT_ID", DEFAULT_CHAT_ID))
    ap.add_argument("--repo", default=os.environ.get("GITHUB_REPOSITORY", DEFAULT_REPO))
    ap.add_argument("--app-name", default=os.environ.get("APP_NAME", "HerGram"))
    ap.add_argument("--app-id", default=os.environ.get("APP_ID_SLUG", "hergram"))
    ap.add_argument("--tag", default=os.environ.get("RELEASE_TAG", ""))
    ap.add_argument("--title", default=os.environ.get("ANNOUNCE_TITLE", ""))
    ap.add_argument("--body", default=os.environ.get("RELEASE_BODY", ""))
    ap.add_argument("--message", default=os.environ.get("ANNOUNCE_MESSAGE", ""))
    ap.add_argument("--apk-url", default=os.environ.get("APK_URL", ""))
    ap.add_argument("--sha256", default=os.environ.get("APK_SHA256", ""))
    ap.add_argument("--badge-code", default=os.environ.get("BADGE_CODE", ""))
    ap.add_argument("--button-text", default=os.environ.get("BUTTON_TEXT", ""))
    ap.add_argument("--button-url", default=os.environ.get("BUTTON_URL", ""))
    ap.add_argument("--pin", action="store_true", default=os.environ.get("PIN_POST", "").lower() in ("1", "true", "yes"))
    ap.add_argument("--silent", action="store_true", default=os.environ.get("SILENT_POST", "").lower() in ("1", "true", "yes"))
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args()

    if args.mode == "news":
        msg = args.message or args.body
        if not args.title.strip() and not msg.strip() and not args.badge_code.strip():
            raise SystemExit("Для режима news укажите --title, --message или --badge-code.")
        text, kb = build_news_post(args.app_id, args.title, msg, args.badge_code, args.button_text, args.button_url)
    else:
        text, kb = build_release_post(args.repo, args.app_name, args.app_id, args.tag, args.title, args.body, args.apk_url, args.sha256)

    if len(text) > 4096:
        text = text[:4090] + "..."

    payload = {
        "chat_id": args.chat_id,
        "text": text,
        "parse_mode": "HTML",
        "disable_web_page_preview": True,
        "disable_notification": bool(args.silent),
        "reply_markup": {"inline_keyboard": kb},
    }

    if args.dry_run:
        print(json.dumps(payload, ensure_ascii=False, indent=2))
        return 0

    token = _load_token()
    res = _tg_call(token, "sendMessage", payload)
    msg_id = (res.get("result") or {}).get("message_id")
    print(f"Sent to {args.chat_id}: message_id={msg_id}")

    if args.pin and msg_id:
        try:
            _tg_call(token, "pinChatMessage", {"chat_id": args.chat_id, "message_id": msg_id, "disable_notification": True})
            print(f"Pinned message_id={msg_id}")
        except Exception as pin_err:
            print(f"Warning: could not pin message: {pin_err}", file=sys.stderr)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
