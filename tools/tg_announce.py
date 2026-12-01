# -*- coding: utf-8 -*-
"""HerGram Telegram Channel Announcer (@HerDlz10).

Copyright (c) 2026 @dlz10.xyz (dlz10 / HerGram).
SPDX-License-Identifier: GPL-2.0-or-later

Reads TG_BOT_TOKEN from environment (GitHub Actions Secret) or optional
gitignored tools/tg_secret.json and posts formatted release / news updates
(optionally attaching the release APK document up to 50 MB) to @HerDlz10.
"""
from __future__ import annotations

import argparse
import html
import json
import os
import re
import sys
import tempfile
import urllib.error
import urllib.parse
import urllib.request
import uuid

try:
    if hasattr(sys.stdout, "reconfigure"):
        sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    if hasattr(sys.stderr, "reconfigure"):
        sys.stderr.reconfigure(encoding="utf-8", errors="replace")
except Exception:
    pass

DEFAULT_CHAT_ID = "@HerGramMod"
DEFAULT_STORE_URL = "https://herstore.pages.dev"
DEFAULT_REPO = "10dlz/HerGram"
MAX_BOT_FILE_BYTES = 49 * 1024 * 1024  # Telegram official Bot API 50 MB limit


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
        headers={"Content-Type": "application/json; charset=utf-8", "User-Agent": "HerGram-CI-Announcer/1.1"},
    )
    try:
        with urllib.request.urlopen(req, timeout=30) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        err_body = e.read().decode("utf-8", errors="replace")
        raise RuntimeError(f"Telegram API {method} HTTP {e.code}: {err_body}") from e


def _tg_call_multipart(token: str, method: str, fields: dict[str, str], file_field: str, file_path: str) -> dict:
    boundary = "----HerGramBoundary" + uuid.uuid4().hex
    chunks: list[bytes] = []
    for k, v in fields.items():
        chunks.append(
            f"--{boundary}\r\n"
            f'Content-Disposition: form-data; name="{k}"\r\n\r\n'
            f"{v}\r\n".encode("utf-8")
        )
    filename = os.path.basename(file_path).replace('"', "_")
    with open(file_path, "rb") as f:
        file_bytes = f.read()
    chunks.append(
        (
            f"--{boundary}\r\n"
            f'Content-Disposition: form-data; name="{file_field}"; filename="{filename}"\r\n'
            f"Content-Type: application/vnd.android.package-archive\r\n\r\n"
        ).encode("utf-8")
    )
    chunks.append(file_bytes)
    chunks.append(f"\r\n--{boundary}--\r\n".encode("utf-8"))
    body = b"".join(chunks)

    url = f"https://api.telegram.org/bot{token}/{method}"
    req = urllib.request.Request(
        url,
        data=body,
        method="POST",
        headers={
            "Content-Type": f"multipart/form-data; boundary={boundary}",
            "Content-Length": str(len(body)),
            "User-Agent": "HerGram-CI-Announcer/1.1",
        },
    )
    try:
        with urllib.request.urlopen(req, timeout=240) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except urllib.error.HTTPError as e:
        err_body = e.read().decode("utf-8", errors="replace")
        raise RuntimeError(f"Telegram API {method} HTTP {e.code}: {err_body}") from e


def _gh_release(repo: str, tag: str) -> dict | None:
    if tag and tag.lower() != "latest":
        url = f"https://api.github.com/repos/{repo}/releases/tags/{urllib.parse.quote(tag)}"
    else:
        url = f"https://api.github.com/repos/{repo}/releases/latest"
    headers = {"Accept": "application/vnd.github+json", "User-Agent": "HerGram-CI-Announcer/1.1"}
    gh_tok = os.environ.get("GITHUB_TOKEN", "").strip()
    if gh_tok:
        headers["Authorization"] = f"Bearer {gh_tok}"
    req = urllib.request.Request(url, headers=headers)
    try:
        with urllib.request.urlopen(req, timeout=20) as resp:
            return json.loads(resp.read().decode("utf-8"))
    except Exception:
        return None


def _download_apk_asset(url: str, tmp_dir: str, hint_name: str = "") -> str | None:
    if not url or not url.startswith(("http://", "https://")):
        return None
    headers = {"User-Agent": "HerGram-CI-Announcer/1.1"}
    req = urllib.request.Request(url, headers=headers)
    with urllib.request.urlopen(req, timeout=180) as resp:
        cl = resp.headers.get("Content-Length")
        if cl and int(cl) > MAX_BOT_FILE_BYTES:
            print(f"Skipping attachment: Content-Length {cl} > {MAX_BOT_FILE_BYTES}", file=sys.stderr)
            return None
        name = hint_name or os.path.basename(urllib.parse.urlparse(resp.geturl()).path) or "HerGram.apk"
        out_path = os.path.join(tmp_dir, name)
        total = 0
        with open(out_path, "wb") as f:
            while True:
                buf = resp.read(256 * 1024)
                if not buf:
                    break
                total += len(buf)
                if total > MAX_BOT_FILE_BYTES:
                    print(f"Skipping attachment: stream exceeded {MAX_BOT_FILE_BYTES} bytes", file=sys.stderr)
                    return None
                f.write(buf)
        return out_path if total > 0 else None


def _strip_tags(s: str) -> str:
    return html.unescape(re.sub(r"<[^>]+>", "", s or ""))


def _format_notes_html(raw: str, max_lines: int | None = None, max_plain_chars: int = 2600) -> str:
    if not raw:
        return ""
    lines_in = raw.replace("\r\n", "\n").splitlines()
    out_lines: list[str] = []
    plain_len = 0
    for line in lines_in:
        s = line.strip()
        if not s:
            if out_lines and out_lines[-1] != "":
                out_lines.append("")
            continue
        if max_lines is not None and len([x for x in out_lines if x]) >= max_lines:
            break
        if s.startswith("#"):
            heading = s.lstrip("#").strip()
            formatted = f"<b>{html.escape(heading)}</b>"
            plain_piece = heading
        else:
            if s.startswith("- ") or s.startswith("* "):
                s = "• " + s[2:].strip()
            plain_piece = re.sub(r"\*\*(.+?)\*\*|`([^`]+)`", lambda m: m.group(1) or m.group(2), s)
            escaped = html.escape(s)
            escaped = re.sub(r"`([^`]+)`", r"<code>\1</code>", escaped)
            escaped = re.sub(r"\*\*(.+?)\*\*", r"<b>\1</b>", escaped)
            formatted = escaped
        if plain_len + len(plain_piece) + 1 > max_plain_chars:
            break
        out_lines.append(formatted)
        plain_len += len(plain_piece) + 1
    return "\n".join(out_lines).strip()


def build_release_post(
    repo: str,
    app_name: str,
    app_id: str,
    tag: str,
    title: str,
    body: str,
    apk_url: str,
    sha256: str,
    max_plain: int = 3600,
) -> tuple[str, list[list[dict]], str, str]:
    asset_name = ""
    rel = _gh_release(repo, tag) if (not body or not apk_url or not tag or tag == "latest") else None
    if isinstance(rel, dict):
        tag = tag if (tag and tag != "latest") else str(rel.get("tag_name", "") or "latest")
        if not title:
            title = str(rel.get("name", "") or f"{app_name} {tag}")
        if not body:
            body = str(rel.get("body", "") or "")
        for asset in rel.get("assets", []) or []:
            dl = str(asset.get("browser_download_url", ""))
            if dl.lower().endswith(".apk"):
                if not apk_url:
                    apk_url = dl
                asset_name = str(asset.get("name", "") or os.path.basename(dl))
                digest = str(asset.get("digest", "") or "")
                if not sha256 and digest.startswith("sha256:"):
                    sha256 = digest.split(":", 1)[1]
                break
        if not apk_url:
            apk_url = str(rel.get("html_url", "") or f"https://github.com/{repo}/releases")

    clean_tag = tag or "update"
    header = title.strip() or f"{app_name} {clean_tag}"
    head_block = f"🚀 <b>Вышло обновление {html.escape(header)}</b>"

    store_app_url = f"{DEFAULT_STORE_URL}/#app={urllib.parse.quote(app_id)}"
    badges_url = f"{DEFAULT_STORE_URL}/#{urllib.parse.quote(app_id)}-badges"

    tail_parts: list[str] = []
    if sha256:
        tail_parts.append(f"🔐 <b>SHA-256:</b> <code>{html.escape(sha256.strip())}</code>")
    tail_parts.append(f"🌐 <b>HerStore:</b> {DEFAULT_STORE_URL}  ·  📢 @HerGramMod  ·  @HerDlz10")
    tail_block = "\n\n".join(tail_parts)

    overhead = len(_strip_tags(head_block)) + len(_strip_tags(tail_block)) + 8
    budget = max(120, max_plain - overhead)

    formatted_body = _format_notes_html(body, max_plain_chars=budget)
    parts = [head_block]
    if formatted_body:
        parts.append(formatted_body)
    parts.append(tail_block)
    text = "\n\n".join(parts)

    kb: list[list[dict]] = []
    if apk_url and apk_url.startswith(("http://", "https://")):
        kb.append([{"text": f"⬇️ GitHub Release ({clean_tag})", "url": apk_url}])
    kb.append([
        {"text": "🏪 Открыть в HerStore", "url": store_app_url},
        {"text": "🏷 Значки и коды", "url": badges_url},
    ])
    return text, kb, apk_url, asset_name


def build_news_post(app_id: str, title: str, message: str, badge_code: str, button_text: str, button_url: str, max_plain: int = 3600) -> tuple[str, list[list[dict]]]:
    parts: list[str] = []
    if title.strip():
        parts.append(f"✨ <b>{html.escape(title.strip())}</b>")
    if message.strip():
        parts.append(_format_notes_html(message, max_plain_chars=max(120, max_plain - 250)))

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

    parts.append("📢 @HerGramMod  ·  👤 @dlz10")
    return "\n\n".join(parts), kb


def main() -> int:
    ap = argparse.ArgumentParser(description="Post HerGram / HerMax announcements (and APK document) to @HerDlz10")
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
    ap.add_argument("--file-path", default=os.environ.get("ATTACH_FILE_PATH", ""))
    ap.add_argument("--attach-apk", action="store_true", default=os.environ.get("ATTACH_APK", "false").lower() in ("1", "true", "yes"))
    ap.add_argument("--pin", action="store_true", default=os.environ.get("PIN_POST", "").lower() in ("1", "true", "yes"))
    ap.add_argument("--silent", action="store_true", default=os.environ.get("SILENT_POST", "").lower() in ("1", "true", "yes"))
    ap.add_argument("--dry-run", action="store_true")
    args = ap.parse_args()

    attach_file: str | None = args.file_path.strip() or None
    if attach_file and not os.path.isfile(attach_file):
        raise SystemExit(f"Файл не найден: {attach_file}")

    want_doc = bool(attach_file) or (args.mode == "release" and args.attach_apk)
    caption_budget = 980 if want_doc else 3800

    apk_url = args.apk_url
    asset_name = ""
    if args.mode == "news":
        msg = args.message or args.body
        if not args.title.strip() and not msg.strip() and not args.badge_code.strip():
            raise SystemExit("Для режима news укажите --title, --message или --badge-code.")
        text, kb = build_news_post(args.app_id, args.title, msg, args.badge_code, args.button_text, args.button_url, max_plain=caption_budget)
    else:
        text, kb, apk_url, asset_name = build_release_post(
            args.repo, args.app_name, args.app_id, args.tag, args.title, args.body, args.apk_url, args.sha256, max_plain=caption_budget
        )

    if args.dry_run:
        preview = {
            "method": "sendDocument" if want_doc else "sendMessage",
            "chat_id": args.chat_id,
            "plain_length": len(_strip_tags(text)),
            "html": text,
            "attach_source": attach_file or (apk_url if want_doc else None),
            "reply_markup": {"inline_keyboard": kb},
        }
        print(json.dumps(preview, ensure_ascii=False, indent=2))
        return 0

    token = _load_token()
    msg_id = None

    with tempfile.TemporaryDirectory() as tmp_dir:
        doc_path = attach_file
        if not doc_path and want_doc and apk_url.lower().endswith(".apk"):
            doc_path = _download_apk_asset(apk_url, tmp_dir, asset_name)

        if doc_path and os.path.getsize(doc_path) <= MAX_BOT_FILE_BYTES:
            fields = {
                "chat_id": str(args.chat_id),
                "caption": text,
                "parse_mode": "HTML",
                "disable_notification": "true" if args.silent else "false",
                "reply_markup": json.dumps({"inline_keyboard": kb}, ensure_ascii=False),
            }
            res = _tg_call_multipart(token, "sendDocument", fields, "document", doc_path)
            msg_id = (res.get("result") or {}).get("message_id")
            print(f"Sent document ({os.path.basename(doc_path)}) to {args.chat_id}: message_id={msg_id}")
        else:
            if args.mode == "release" and len(_strip_tags(text)) <= 980:
                text, kb, _, _ = build_release_post(
                    args.repo, args.app_name, args.app_id, args.tag, args.title, args.body, apk_url, args.sha256, max_plain=3800
                )
            payload = {
                "chat_id": args.chat_id,
                "text": text,
                "parse_mode": "HTML",
                "disable_web_page_preview": True,
                "disable_notification": bool(args.silent),
                "reply_markup": {"inline_keyboard": kb},
            }
            res = _tg_call(token, "sendMessage", payload)
            msg_id = (res.get("result") or {}).get("message_id")
            print(f"Sent message to {args.chat_id}: message_id={msg_id}")

    if args.pin and msg_id:
        try:
            _tg_call(token, "pinChatMessage", {"chat_id": args.chat_id, "message_id": msg_id, "disable_notification": True})
            print(f"Pinned message_id={msg_id}")
        except Exception as pin_err:
            print(f"Warning: could not pin message: {pin_err}", file=sys.stderr)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
