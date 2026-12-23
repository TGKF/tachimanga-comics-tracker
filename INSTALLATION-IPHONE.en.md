# Install Comics Tracker on iPhone

[Français](INSTALLATION-IPHONE.md) · [Home](README.md#english)

## Recommended method · JAR

1. On your iPhone, [download the JAR](<https://github.com/TGKF/tachimanga-comics-tracker/releases/download/v1.6.1/ComicsTracker-fr-1.6.1.jar>) and save it to **Files**.
2. In Tachimanga, open **Browse → Extensions → +**. Choose **Install Extension** and select the `.jar` file.
3. Go to **Browse → Sources**, enable **French** in the language filter and open **Comics Tracker**. Try searching for **Bone**.

If you downloaded the file in Safari, look in **Files → Downloads**. If Tachimanga asks you to trust the extension, check that you downloaded it from this project. You can compare the certificate fingerprint below if the app displays one.

If the JAR fails to import, try the [APK](https://github.com/TGKF/tachimanga-comics-tracker/releases/download/v1.6.1/ComicsTracker-fr-1.6.1.apk) through the same menu in Tachimanga. Both files provide the same source. Only install one. The JAR has been tested on iPhone. The APK and the repository method below still need testing on iPhone.

## Install from the extension repository

Skip this section if you already imported the JAR.

1. Open **Browse → Extensions → + → Extension Repositories → +**.
2. Paste the following URL and confirm.
3. Return to **Extensions**, find **Comics Tracker** and tap **Install**. Open it under **Browse → Sources**.

```text
https://raw.githubusercontent.com/TGKF/tachimanga-comics-tracker/main/index.pb
```

## Start reading

Search for **Bone**. Open **Bone (1991)** to select an issue. If the newest issue appears first, scroll down to **#1**. Choose left-to-right reading in the reader settings if needed.

For the full volume, select **Bone Tome 1: La Forêt sans retour** and open **Album complet**. This includes the cover and extra pages. If the website has no reliable table of contents, the source may offer only the full volume.

## Troubleshooting

- **File greyed out** — Download the file to your device and check that its name ends in `.jar` or `.apk`. Select the extension file itself, not the source code ZIP.
- **Missing source** — Check the installed extensions, trust status, French language filter and mixed content filter. Reopen Tachimanga.
- **HTTP 401 or 403** — The site denied access. Check whether the title is publicly available in Safari. The extension does not import your Safari session.
- **HTTP 429** — Wait before trying again.
- **Pages fail to load** — Refresh the title and reopen the issue. If the table of contents has changed, open the full volume.

When [reporting a problem](https://github.com/TGKF/tachimanga-comics-tracker/issues), include your iOS and Tachimanga versions, the file type, the title and the exact error. Remove account details, cookies and temporary image links from screenshots.

## Verify the download

[File checksums](livraison/SHA256SUMS.txt) · [Tachimanga’s official installation guide](https://tachimanga.app/help/guides/extensions.html)

Both packages use the same signing certificate. Its SHA-256 fingerprint is

```text
c3cf957ca3ec562f1428fcf419383ae9d2503893228b1230b12965b4b3a65212
```
