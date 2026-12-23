# Distribution (maintainers)

Windows desktop output is a portable jpackage app-image: `.github/workflows/build-desktop-platforms.yml` runs `:composeApp:createDistributable` on every push to the `generate-installers` branch, zips the app-image and stages it with the release. Its `release` job reads `projectVersionName` and creates the draft release `v<version>` containing only the portable zip. There are no Exe/MSI installers anymore.

## Windows signing

The portable launcher ships unsigned; the old `sign-windows` SignPath job that signed the .exe/.msi installers was removed together with the installers. The `SIGNPATH_API_TOKEN`, `SIGNPATH_ORGANIZATION_ID` secrets and `SIGNPATH_SIGNING_POLICY_SLUG` variable remain defined but unused.

## WinGet

`.github/workflows/winget-publish.yml` fires on `release: [released]` and uses `vedantmgoyal9/winget-releaser` with `installers-regex: '\.msi$'`. Since the MSI packaging was dropped the release carries no .msi, so WinGet publishing finds nothing and needs to be reworked (or the workflow disabled) before the next release. The secret `WINGET_TOKEN` is a PAT with `Contents` and `Pull requests` write access on `komi-store/winget-pkgs` (a fork of `microsoft/winget-pkgs`). The workflow doesn't set `fork-user`; the action defaults it to the repository owner, `komi-store`.

## Scoop

`.github/workflows/scoop-publish.yml` fires on release (or by hand) and dispatches `komi-store-release` to `komi-store/komi-store-scoop-bucket` with the secret `SCOOP_BUCKET_TOKEN`.

## macOS (Homebrew)

The cask lives in the tap `komi-store/komi-store` (repository `homebrew-komi-store`): `brew install --cask komi-store`. The app is unsigned for now, so users run `xattr -dr com.apple.quarantine /Applications/Komi-Store.app` after installing. CI builds `.dmg` and `.pkg` on every push to `generate-installers`. On release, `.github/workflows/homebrew-tap-publish.yml` updates `Casks/komi-store.rb` in the tap with the secret `HOMEBREW_TAP_TOKEN`; it can also be run by hand for a given tag.
