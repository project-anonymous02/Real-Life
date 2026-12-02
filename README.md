# Real Life

Real Life is an Android scientific sandbox for exploring physical experiments, hard-to-observe phenomena, and theoretical models.

## Current features

- Jetpack Compose / Material 3 dark interface.
- Interactive lab for gravity, atom illustrations, double-slit interference, and a clearly-labelled branching-universe toy model.
- Universe simulator with Newtonian circular-orbit controls and a separate visual expansion toy model.
- Live parameter controls and derived orbital speed/period metrics.
- Theory library distinguishing established physics, interpretations, open research problems, and speculation.
- Research notebook with automatic on-device draft persistence across app restarts.
- Deterministic physics calculation module with input validation and unit tests.

## Physics and scientific limits

The engine uses SI units and idealized equations. It includes weight, free-fall displacement, small-angle pendulum period, projectile motion, Newtonian gravitational acceleration, circular-orbit speed and period, escape velocity, Schwarzschild radius, and a combinatorial branching-tree toy model.

Orbit mode assumes a Newtonian circular two-body system with a negligible-mass orbiting body. Expansion mode is a visual analogy only; it does not solve the Friedmann equations. The multiverse branching tree is not a physical prediction. Simulations are educational approximations, not evidence that a hypothesis is true or precision research instruments.

## Build

Requires JDK 17 and Gradle 8.9.

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
```

Every push to `main`, pull request, and manual workflow dispatch runs unit tests before assembling the debug APK. Download the APK from the workflow's Artifacts section.


## Local data

Notebook question and observation drafts are stored in the app's private SharedPreferences area on the device. They are not uploaded to a server and are removed if the app's data is cleared or the app is uninstalled.
