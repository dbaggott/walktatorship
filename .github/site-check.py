#!/usr/bin/env python3
"""Checks the website in the folder given, printing each failure and exiting 1 if there are any.

- Every link, image, video, style sheet and font that is the site's own is a file in it.
- A page is linked to with the slash at its end, as the server redirects without it.
- Nothing is loaded from elsewhere, and there are no scripts or styles within a page:
  the server's Content-Security-Policy has the browser refuse them.

Usage: .github/site-check.py <folder>
"""
import re
import sys
from html.parser import HTMLParser
from pathlib import Path
from urllib.parse import urlsplit

site = Path(sys.argv[1])
failures = []


def check(page, url, loaded):
    parts = urlsplit(url)
    if parts.scheme or parts.netloc:
        if loaded:
            failures.append(f"{page}: loads {url} from elsewhere")
        return
    if not parts.path:
        return
    target = site / parts.path.lstrip("/") if parts.path.startswith("/") else page.parent / parts.path
    if parts.path.endswith("/"):
        target /= "index.html"
    if target.is_dir():
        failures.append(f"{page}: {url} needs a slash at its end")
    elif not target.is_file():
        failures.append(f"{page}: {url} is not in the site")


class Page(HTMLParser):
    def __init__(self, path):
        super().__init__()
        self.path = path
        self.feed(path.read_text())

    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)
        handles = any(name.startswith("on") for name in attrs)
        if tag == "style" or "style" in attrs or handles or (tag == "script" and "src" not in attrs):
            failures.append(f"{self.path}: <{tag}> has a script or style within the page")
        if "href" in attrs:
            navigates = tag == "a" or attrs.get("rel") == "canonical"
            check(self.path, attrs["href"], loaded=not navigates)
        # An <object> loads its data.
        for name in ("src", "poster", "data"):
            if name in attrs:
                check(self.path, attrs[name], loaded=True)
        for candidate in filter(None, attrs.get("srcset", "").split(",")):
            check(self.path, candidate.split()[0], loaded=True)


# The server shows 404.html for what isn't there, and the app links to the privacy policy.
for needed in ("index.html", "404.html", "privacy/index.html"):
    if not (site / needed).is_file():
        failures.append(f"{site}: there is no {needed}")
for path in sorted(site.rglob("*.html")):
    Page(path)
for path in sorted(site.rglob("*.css")):
    for url in re.findall(r"""url\(\s*["']?([^"')]+)""", path.read_text()):
        check(path, url, loaded=True)

print("\n".join(failures) or f"{site}: all is well")
sys.exit(bool(failures))
