# DRAGON AI GAMING SUITE — COD Mobile Global companion

Version 3.0 Android companion app for device telemetry, game launching, and floating HUD.

## Implemented
- COD Mobile Global package launcher (`com.activision.callofduty.shooter`) when installed
- Overlay permission flow and draggable floating HUD
- Live phone refresh-rate, battery, RAM-load estimate, and Android thermal status
- Local PIN gate (PIN hash stored in app preferences)
- FPS target presets as reminders; the actual game FPS remains controlled by CODM/device settings
- Gold/black Dragon-themed dashboard and custom launcher icon

## Important limitations
Android third-party companion apps cannot directly read CODM's internal FPS, recoil, aim, bullet speed, game memory, or modify gameplay input without prohibited game modification/injection. The HUD therefore reports device refresh rate and explicitly shows game FPS as unavailable; it must not present refresh rate as measured game FPS.

No recoil/aimbot, speed hacks, anti-cheat bypass, or game-memory modification is included. For genuine AI coaching/chat, connect a secure server-side AI endpoint and store API credentials on the server—not inside the APK. This repository currently does not contain such a backend.

## Build
GitHub Actions workflow: `.github/workflows/android-build.yml`
Debug APK artifact: `DRAGON-AI-GAMING-SUITE-V3-APK`
