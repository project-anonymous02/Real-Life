# Real Life

An Android scientific sandbox for exploring physical experiments, hard-to-observe phenomena, and theoretical models.

## Current MVP
- Explore hub with curated experiments
- Interactive gravity sandbox (mass, gravitational acceleration, initial velocity)
- Educational visual models for atomic orbitals, double-slit interference, and branching-universe concepts
- Theory library covering multiverse ideas, many-worlds, inflation, quantum gravity, wormholes, and Standard Model limitations
- Research notebook screen
- Dark, responsive Material 3 interface

## Scientific scope
Simulations are explicitly educational approximations. Speculative ideas such as infinite multiverse and traversable wormholes are presented as hypotheses or mathematical/theoretical concepts, not established observations. The app distinguishes measured physics, interpretations, open research problems, and speculation.

## Build
Requires JDK 17 and Gradle 8.9:
```bash
gradle :app:assembleDebug
```
APK output: `app/build/outputs/apk/debug/app-debug.apk`.

Every push to `main` and manual workflow dispatch runs the Android build. Download the APK from the GitHub Actions run's Artifacts section.
