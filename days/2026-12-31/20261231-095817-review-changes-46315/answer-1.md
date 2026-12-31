I found nothing wrong. The change does what was asked, and I see no way it could lose data, let anyone in or break something people rely on.

- **Tags:** the home and privacy pages both have the requested Open Graph tags and `twitter:card`. Each title and description matches the page's own, each address matches its canonical link, and all addresses are written out in full.
- **Picture:** `site/img/preview.png` is byte-for-byte the attached file, a 1200×630 PNG. The alt text describes it accurately.
- **Publishing:** the workflow copies all of `site/`, so the picture is included. The repository's site check (`.github/site-check.py site`) passes.
- **Visible pages:** only tags in each page's `<head>` were added.

I didn't try the preview on LinkedIn or X, and the site has to be deployed before shared links show it. I changed and committed nothing.

{"problems": []}