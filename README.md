# Real Life

Real Life is an Android scientific sandbox for exploring physical experiments, hard-to-observe phenomena, and theoretical models.

## Current foundation

- Jetpack Compose / Material 3 dark interface.
- Gravity controls and educational visual models for atoms, double-slit interference, and branching-universe toy models.
- Theory library distinguishing established physics, interpretations, open research problems, and speculation.
- Research notebook prototype.
- Deterministic physics calculation module with validation and unit tests.

## Physics engine

`PhysicsEngine` currently provides:
- Weight and free-fall displacement.
- Small-angle simple-pendulum period.
- Idealized projectile motion.
- Newtonian escape velocity.
- Schwarzschild radius.
- A clearly labelled combinatorial branching-tree toy model.

The engine uses SI units. It rejects invalid physical inputs. It does not claim that a toy multiverse branching tree represents observed universes or that the simplified models are precision research instruments.

## Build

Requires JDK 17 and Gradle 8.9.

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
```

Every push to `main`, pull request, and manual workflow dispatch runs unit tests before assembling the debug APK. Download the APK from the workflow's Artifacts section.
