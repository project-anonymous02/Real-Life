# Real Life

Real Life is an Android scientific sandbox for exploring physical experiments, hard-to-observe phenomena, and theoretical models.

## Current features

- Jetpack Compose / Material 3 dark interface.
- Interactive learning lab for gravity, atomic structure illustrations, double-slit interference, and branching-universe toy models.
- Physics playground: projectile trajectory, ideal simple pendulum, Newtonian gravitational field, and escape velocity with adjustable SI parameters.
- Newtonian orbit and visual expansion sandbox with adjustable parameters.
- Interactive 3D Lab powered by Google Filament through SceneView 4.18.0: a time-controlled eight-planet orbital scene, a radial Newtonian gravity-field visualization, a selectable H/He/C atomic shell diagram, and a NASA GLB model viewer. Scenes support orbit, pan, and pinch zoom.
- Experiment notebook with locally persisted drafts and experiment records (create, edit, delete).
- Deterministic physics calculation module with input validation and unit tests.

## 3D asset sources and credits

- Earth: NASA/JPL-Caltech, [NASA Earth 3D Model](https://science.nasa.gov/learn/heat/resource/earth-3d-model/) (GLB).
- Moon: NASA Goddard Space Flight Center / Lunar Reconnaissance Orbiter, [Moon 3D Models](https://svs.gsfc.nasa.gov/14959/) (`moon_small.glb`).
- Mars: NASA/JPL-Caltech, [Mars 3D Model](https://science.nasa.gov/resource/planet-mars-3d-model/) (GLB).

NASA model files are loaded from NASA-hosted HTTPS URLs when the NASA Models scene is opened, so an internet connection is required. They are not bundled in the APK. NASA media usage guidelines apply; the app is not endorsed by NASA.

- 3D renderer: [SceneView 4.18.0](https://github.com/sceneview/sceneview/tree/v4.18.0), an open-source Jetpack Compose / Filament SDK. Procedural spheres and paths are generated in-app; the core scenes do not require third-party meshes.
- Additional open model catalogue: [NASA 3D Resources](https://github.com/nasa/NASA-3D-Resources).

## Physics and scientific limits

The engine uses SI units and idealized equations. Projectile motion assumes no air resistance and equal launch/landing heights. Pendulum period uses the small-angle approximation. Gravitational-field and escape-velocity calculations assume spherical, non-rotating bodies and Newtonian gravity. Orbit mode assumes a Newtonian circular two-body system with a negligible-mass orbiting body. Expansion mode is a visual analogy only; it does not solve the Friedmann equations. The multiverse branching tree is not a physical prediction. The 3D solar-system view uses compressed, non-uniform display scales and circular Newtonian orbits. Gravity-field lines are qualitative direction markers, not calibrated field-line density. The atomic view is a Bohr-style teaching diagram, not a quantum orbital calculation. NASA 3D meshes are visualization assets, not live sensor data. Simulations are educational approximations, not evidence that a hypothesis is true or precision research instruments.

## Build

Requires JDK 17 and Gradle 8.9. The project uses Android Gradle Plugin 8.7.3 and SceneView 4.18.0 to remain compatible with the current Android toolchain.

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
```

Every push to `main`, pull request, and manual workflow dispatch runs unit tests before assembling the debug APK. Download the APK from the GitHub Actions workflow's Artifacts section.
