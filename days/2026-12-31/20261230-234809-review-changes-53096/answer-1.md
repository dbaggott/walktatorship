The change does what was asked, and I found no way it could cause harm. I changed and committed nothing.

- **Content:** `README.md` is the only file in the diff. The opening matches the requested text, and the sections come in the order asked for. The new "Finding your way around" section is word for word.
- **Behaviour descriptions:** all of them are gone. The branch sits directly on the current `origin/main`, so no later additions to those parts are left over.
- **Claims in the new text:** the two code folders exist, and so do `Report` and `REPORTS`. `PrivacyTest` does check the built debug and release manifests for the internet permission.
- **Picture:** `site/img/home-light.webp` exists and matches its alt text.
- **Dependencies:** my search of the other files found nothing that reads the removed parts of the root README. A README-only change needs no changelog fragment.

I didn't run the build or tests, since no code changed.

{"problems": []}