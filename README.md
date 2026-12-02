# Real Life

Real Life is an Android scientific sandbox for exploring physical experiments, astronomical reference data, and theoretical models.

## Current features

- Jetpack Compose / Material 3 dark interface.
- Interactive learning lab for gravity, atomic structure illustrations, double-slit interference, and branching-universe toy models.
- Physics playground: projectile trajectory, ideal simple pendulum, Newtonian gravitational field, and escape velocity with adjustable SI parameters.
- Newtonian orbit and homogeneous-expansion analogy sandbox with adjustable parameters.
- Interactive 3D Lab powered by Google Filament through SceneView 4.18.0: a time-controlled eight-planet orbital scene, a Local Group reference map, a nearby-universe 3D reference map, an SDSS DR17 Cosmic Web isosurface explorer, a radial Newtonian gravity-field visualization, a selectable H/He/C atomic shell diagram, a double-slit wave-optics lab, and a NASA GLB model viewer.
- Local Group map uses approximate heliocentric distances and ICRS/J2000 sky coordinates for the Milky Way centre, Large and Small Magellanic Clouds, Andromeda (M31), and Triangulum (M33).
- Nearby Universe map plots the observed anchor galaxies M81, NGC 253, Centaurus A (NGC 5128), and M87 using their ICRS/J2000 sky directions and published heliocentric distance estimates. Group/cluster labels describe association only; the plotted galaxy is not falsely represented as a measured structure centroid.
- Experiment notebook with locally persisted drafts and experiment records (create, edit, delete).
- Deterministic physics calculation module with input validation and unit tests.

## Astronomy data and sources

Distances are rounded educational reference values, not precision measurements. Sky directions use catalogued ICRS/J2000 right ascension and declination. Cartesian positions are computed from those directions and heliocentric distances, with the Solar System as the origin.

- NASA, [Universe glossary](https://science.nasa.gov/universe/glossary/): Large Magellanic Cloud about 163,000 light-years away; Small Magellanic Cloud about 206,000 light-years away.
- NASA, [Deepest View of Space Yields Young Stars in Andromeda's Halo](https://science.nasa.gov/missions/hubble/deepest-view-of-space-yields-young-stars-in-andromeda-halo/): Andromeda about 2.5 million light-years away.
- NASA, [Messier 33 (Triangulum Galaxy)](https://science.nasa.gov/mission/hubble/science/explore-the-night-sky/hubble-messier-catalog/messier-33/): Triangulum about 3 million light-years away.
- NASA, [The Milky Way Galaxy](https://imagine.gsfc.nasa.gov/science/objects/milkyway1.html): Milky Way disk diameter about 100,000 light-years and Solar System about 25,000 light-years from its centre (the app rounds the latter to 26,000 light-years).
- Centre de Données astronomiques de Strasbourg, [SIMBAD](https://simbad.cfa.harvard.edu/simbad/): catalogued J2000 sky coordinates for M31, M33, LMC, and SMC.
- NASA, [Large Scale Structures](https://science.nasa.gov/universe/galaxies/large-scale-structures/): galaxy groups, clusters, superclusters, walls, and the cosmic web.

The Nearby Universe view is a separate, larger distance scale. It uses named observed galaxies as anchors for the M81 Group, Sculptor Group, Centaurus A Group, and Virgo Cluster. The anchor galaxy coordinates are catalogue positions, while distances are literature estimates with uncertainty displayed when available. These points are not group or cluster barycentres, and no group radius or cluster boundary is invented. The map is a static line-of-sight spatial reconstruction from distance plus sky direction; it does not reconstruct peculiar velocities. Sources: [SIMBAD NGC 3031](https://simbad.cfa.harvard.edu/simbad/sim-id?Ident=NGC%203031), [NED NGC 3031](https://ned.ipac.caltech.edu/uri/NED::ByName/NGC%203031), [SIMBAD NGC 253](https://simbad.cfa.harvard.edu/simbad/sim-id?Ident=NGC%20253), [Mutlu-Pakdil et al. (2024), NGC 253 TRGB distance](https://doi.org/10.3847/1538-4357/ad36c4), [SIMBAD NGC 5128](https://simbad.cfa.harvard.edu/simbad/sim-id?Ident=NGC%205128), [SIMBAD NGC 4486 / M87](https://simbad.cfa.harvard.edu/simbad/sim-id?Ident=NGC%204486), [The Distance to NGC 5128](https://arxiv.org/html/0911.3180v2), and [Virgo Cluster distance adopted in an HST study](https://doi.org/10.1088/0004-637X/703/1/42). M81's listed distance is 11.99 ± 0.16 million light-years from NED-linked measurements; NGC 253 uses the more recent TRGB estimate 3.50 ± 0.10 Mpc; Centaurus A uses 3.8 ± 0.1 Mpc; Virgo's adopted distance is 16.5 Mpc.

Laniakea is not plotted as a sphere or point because its boundary is defined through reconstructed peculiar-velocity flow basins, not a directly observed hard edge ([Tully et al. 2014](https://doi.org/10.1038/nature13674)). The [SDSS DR17 Cosmic Slime value-added catalogue](https://www.sdss4.org/dr17/data_access/value-added-catalogs/?vac_id=cosmic-web-environmental-densities-from-mcpm-slimemold) provides survey-based density estimates and 3D density cubes. Those survey data are not yet embedded in the app; no synthetic filament network is presented as an observed map.

### SDSS DR17 Cosmic Web reconstruction

The 3D Lab's **Cosmic Web** tab uses the official SDSS DR17 Cosmic Slime / MCPM trace cube `SDSS_z_44-476mpc` from release `v1_0_1`, not a procedurally invented filament pattern. Sources: [SDSS DR17 Cosmic Slime VAC](https://www.sdss4.org/dr17/data_access/value-added-catalogs/?vac_id=cosmic-web-environmental-densities-from-mcpm-slimemold), [official data model](https://data.sdss.org/datamodel/files/EBOSS_LSS/mcpm/MCPM_VER/slimeMold_galaxy_catalog.html), [cube metadata](https://data.sdss.org/sas/dr17/env/EBOSS_LSS/mcpm/v1_0_1/datacube/SDSS_z_44-476mpc/export_metadata.txt), [source trace cube](https://data.sdss.org/sas/dr17/env/EBOSS_LSS/mcpm/v1_0_1/datacube/SDSS_z_44-476mpc/trace.bin.bz2), and the [official `pyslime` reader](https://github.com/jnburchett/pyslime). Methodology: [Wilde et al. (2023), *SDSS DR17: The Cosmic Slime Value Added Catalog*](https://arxiv.org/abs/2301.02719).

The source metadata specifies a `712 × 1200 × 728` float16 grid, physical dimensions `556.288 × 937.564 × 568.789 Mpc`, and Cartesian grid centre `(-239.469, -16.5618, 201.275) Mpc`. The official `pyslime` loader confirms the source array's `[z,y,x]` storage order and Cartesian axis convention. The source uses Planck15 cosmology for sky-position-to-Cartesian transformations. The app keeps the source grid's aspect ratio and centre metadata; it does not merge this survey frame with the Solar-System-centred galaxy maps.

For mobile rendering, the app averages finite source values in non-overlapping `8 × 8 × 8` blocks, producing an `89 × 150 × 91` grid with approximately `6.25043 Mpc` cells. Non-finite source values are excluded from each block mean. The three bundled GLB surfaces are marching-cubes isosurfaces at the 80th, 85th, and 90th percentiles of the finite block-averaged **MCPM trace intensity**; their meshes are simplified for mobile rendering. The source cube is approximately 345 MB compressed; only the derived isosurface meshes and provenance manifest are bundled, not the original cube.

Scientific distinction: the raw MCPM trace field is the spatial density of algorithmic agents. Wilde et al. explain that converting MCPM trace density into cosmic matter overdensity requires statistical standardization and a separate calibration/mapping against the Bolshoi–Planck simulation. Therefore, the app labels the displayed values as trace percentiles, **not** as measured `ρ/⟨ρ⟩`, and does not claim to directly observe dark matter. The Cosmic Web view is a survey-limited reconstruction, not an all-sky map, a direct dark-matter image, or a boundary map of Laniakea. See `app/src/main/assets/models/cosmic_web_manifest.json` for processing metadata and mesh checksums.


The Local Group view is a curated nearby-galaxy reference map, not a complete census and not a gravitational N-body simulation. The marker radii are enlarged for visibility; only galaxy centre directions and approximate distances encode the catalogue data. The Local Group is not a flat 2D diagram: the app converts RA/Dec and distance into 3D Cartesian coordinates.

## 3D asset sources and credits

- Earth: NASA/JPL-Caltech, [NASA Earth 3D Model](https://science.nasa.gov/learn/heat/resource/earth-3d-model/) (GLB).
- Moon: NASA Goddard Space Flight Center / Lunar Reconnaissance Orbiter, [Moon 3D Models](https://svs.gsfc.nasa.gov/14959/) (`moon_small.glb`).
- Mars: NASA/JPL-Caltech, [Mars 3D Model](https://science.nasa.gov/resource/planet-mars-3d-model/) (GLB).

NASA model files are loaded from NASA-hosted HTTPS URLs when the NASA Models scene is opened, so an internet connection is required. They are not bundled in the APK. NASA media usage guidelines apply; the app is not endorsed by NASA.

- 3D renderer: [SceneView 4.18.0](https://github.com/sceneview/sceneview/tree/v4.18.0), an open-source Jetpack Compose / Filament SDK. Procedural spheres and paths are generated in-app; the core scenes do not require third-party meshes.
- Additional open model catalogue: [NASA 3D Resources](https://github.com/nasa/NASA-3D-Resources).

## Physics and scientific limits

The engine uses SI units and idealized equations. Projectile motion assumes no air resistance and equal launch/landing heights. Pendulum period uses the small-angle approximation. Gravitational-field and escape-velocity calculations assume spherical, non-rotating bodies and Newtonian gravity. Orbit mode assumes a Newtonian circular two-body system with a negligible-mass orbiting body. Expansion mode is a homogeneous comoving-grid analogy only; it does not solve the Friedmann equations or represent measured cosmological parameters. Multiverse concepts are kept in a separate theory section: eternal inflation, many-worlds, and brane-world scenarios are distinct hypotheses/frameworks, not observed objects with known locations. The 3D solar-system view uses monthly NASA/JPL Horizons DE441 osculating elements with interpolated Keplerian positions; its display scales are compressed and are not distance-accurate. Gravity-field lines are qualitative direction markers, not calibrated field-line density. The atomic view is a Bohr-style teaching diagram, not a quantum orbital calculation. Double-slit mode uses a Fraunhofer wave-optics approximation with a finite-width slit envelope. NASA 3D meshes are visualization assets, not live sensor data. Simulations are educational approximations, not evidence that a hypothesis is true or precision research instruments.

## Build

Requires JDK 17, Gradle 8.13, Android Gradle Plugin 8.13.0, and Kotlin 2.3.0.

```bash
gradle :app:testDebugUnitTest
gradle :app:assembleDebug
```

Every push to `main`, pull request, and manual workflow dispatch runs unit tests before assembling the debug APK. Download the APK from the GitHub Actions workflow's Artifacts section.

## Solar System ephemeris and rendering

The Solar System 3D scene uses actual NASA/JPL Horizons DE441 osculating elements for the eight planets, referenced to the J2000 ecliptic plane and centred on the Sun (Horizons centre 10). Targets are Mercury 199, Venus 299, Earth 399, Mars 499, Jupiter 599, Saturn 699, Uranus 799 and Neptune 899.

- Source: NASA/JPL Horizons (https://ssd.jpl.nasa.gov/horizons/), ephemeris type ELEMENTS, AU/day units.
- Offline dataset: 277 monthly samples per planet (2,216 rows total), from 2026-12-02 through 2049-12-02 TDB.
- Stored fields: Julian date (TDB), semi-major axis, eccentricity, inclination, ascending node, argument of periapsis, mean anomaly and mean motion.
- The element-to-position conversion was cross-checked against JPL Horizons state vectors for all eight planets at the initial sample epoch (maximum discrepancy approximately 3.1e-14 AU). Between monthly epochs, the app interpolates the elements and solves Kepler's equation. Intermediate positions are an interpolation model, not a direct DE441 integration or a full N-body simulation.
- Planet markers update from interpolated elements each render frame. Orbit-line geometry is refreshed once per simulated year to avoid repeated mesh rebuilds.
- The display applies a uniform logarithmic scale to each orbit. It preserves each orbit's eccentricity and orientation, but does not preserve the real distance ratios between different planets. Planet radii are enlarged.
- Data asset: app/src/main/assets/ephemeris/solar_system_de441.csv.gz (136,510 bytes; SHA-256 b35e5098898289dfd4e5ad6ecb88e0d24d3afed6d086d1f10daff93da13d9e37).

Solar System and Bohr-style electron motion update Filament node transforms from SceneView 4.18.0 per-node frame callbacks. The frame clock no longer writes Compose state every rendered frame; UI readouts update at a lower cadence while 3D transforms remain frame-driven. Orbit paths and materials are remembered rather than rebuilt for every animation tick.


### Rendering-performance scope

Solar System and Bohr-style electron animation no longer write Compose state every rendered frame. Filament node transforms are updated through SceneView node frame callbacks; the selected-planet readout updates at 2 Hz and the elapsed-time readout at 4 Hz. Solar System orbit-line geometry is rebuilt once per simulated year, not every frame. The ephemeris asset is parsed on Dispatchers.IO.

SceneView 4.18.0 still runs its internal frame loop continuously while the scene is visible. The pause guard skips planet ephemeris calculations and transform writes, but does not claim to suspend Filament rendering. The balanced default rendering quality is retained; the Performance preset was not applied because it disables shadows, ambient occlusion and bloom. On-demand frame scheduling would require a separately tested SceneView upgrade.
