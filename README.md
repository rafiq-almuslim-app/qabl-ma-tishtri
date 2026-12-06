# قبل ما تشتري — Qabl Ma Tishtri

Android app: type a budget, get the best phone for that money at Egyptian market prices.

## Files the app reads at runtime
- `prices.json` (repo root, main branch) — the price list. The app downloads it on open,
  validates it, caches it, and falls back to the copy bundled inside the APK.
- `version.json` (repo root, main branch) — the current build. When `versionCode` is higher
  than the installed build, the app shows a "new version" banner with a download button.

Both URLs are the two constants `PRICES_URL` and `VERSION_URL` in
`app/src/com/moazy/qablamma/MainActivity.java`, pointing at
`https://raw.githubusercontent.com/rafiq-almuslim-app/qabl-ma-tishtri/main/...`.

## Updating prices
Edit `prices.json` (`asof` = date, `phones[]` = brand, model, ram, storage, price, net, q, src),
commit to `main`. Every installed app picks it up on its next open. No new APK needed.

## Shipping a new build
1. Bump `VERSION_CODE` in `MainActivity.java` and `versionCode` in `version.json`.
2. `JAVA_HOME=... ANDROID_SDK=... ./build.sh`
3. Upload `dist/qabl-ma-tishtri.apk` to a GitHub release with the asset name
   `qabl-ma-tishtri.apk`, so `releases/latest/download/qabl-ma-tishtri.apk` always points at the newest build.

## Signing
The keystore is deliberately NOT in this public repo. It is kept in the private repo
`rafiq-almuslim-app/qabl-ma-tishtri-key` as `ks.jks` (alias `app`; alias and passwords are in
that repo's NOTES.md). Download it to `signing/ks.jks` before running build.sh.

Every future build MUST be signed with that key, otherwise it cannot install over an existing
copy and the user would have to uninstall, losing his favourites and saved budget.
