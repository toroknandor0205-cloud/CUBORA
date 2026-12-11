# CUBORA

**MASTER EVERY TURN.**

Premium all-in-one speedcubing and Rubik's Cube companion for Android.

## Phase 1 Status

- Project foundation complete
- Custom dark premium design system (exact palette)
- Five-tab bottom navigation (Timer is default)
- GitHub Actions remote build pipeline
- Installable debug APK via Actions artifacts

## Build the APK from your Android phone (no PC / no Android Studio)

1. Open this repository on GitHub (mobile browser or GitHub app).
2. Go to the **Actions** tab.
3. Select **CUBORA Android Build**.
4. Tap **Run workflow** → **Run workflow**.
5. Wait for the green checkmark (usually 4–10 minutes).
6. Open the successful run.
7. Under **Artifacts**, download **CUBORA-Android-APK**.
8. Unzip the file on your phone.
9. Install `app-debug.apk` (allow installs from unknown sources if prompted).

The workflow also runs automatically on every push to `main`.

## Repository

https://github.com/toroknandor0205-cloud/CUBORA

## Next phases

- **Phase 2** — Full timer engine, scramble generator, sessions, Room persistence
- **Phase 3** — Statistics engine + charts + records
- **Phase 4** — Academy + algorithm library
- **Phase 5** — Interactive 3D Cube Studio
- **Phase 6** — Challenges & competition features
- **Phase 7** — Collection, Bluetooth architecture, final polish

All development continues through this repository + GitHub Actions.
