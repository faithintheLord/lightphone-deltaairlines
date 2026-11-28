# Trips for Light Phone III

SkyMiles trips, check-in, upgrades, seats, bags, payment, and boarding pass on a Light Phone III. Community project, not affiliated with Delta Air Lines or Light.

## Demo

Sign in with SkyMiles `1234567890` and password `demo`. Leave API base blank in Settings to use the in-process demo backend. A remote API base must be `https://…` (or `http://localhost` / `127.0.0.1` for emulator loopback).

## Production path

Point **Settings → API base** at a HTTPS proxy that implements the JSON contract under `/v1/*` (see `docs/deltaairlines-plan.md` in the Project store). The phone never stores card numbers; it confirms payment against a card on file returned by the gateway.

## Build

```bash
source scripts/android-env.sh
./gradlew :tool:check :tool:assembleDebug
./scripts/verify-submission.sh
```

Light SDK submodule: `vendor/light-sdk` at tag v0.2.12.