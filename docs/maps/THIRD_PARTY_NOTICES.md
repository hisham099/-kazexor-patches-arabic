# Clean-Room Provenance & License Notice — Google Maps X0R Suite

The **Google Maps X0R** suite in **KazeXor Patches** (`extensions/maps/` and `patches/src/main/kotlin/app/zaxor/patches/maps/`) is an independently architected **KazeXor Clean-Room Suite** distributed under the **GNU General Public License v3.0 (GPL-3.0-or-later)** with Section 7(b) & 7(c) notices (see root [`NOTICE`](../../NOTICE) and [`LICENSE`](../../LICENSE)).

---

## Morphe Compatibility Notice (Section 7c)

"KazeXor Patches" / "Maps X0R" is an independent open-source project and is **not** authored, endorsed, or affiliated with the Morphe project. References to "Morphe" appear strictly for factual compatibility descriptions (*"compatible with Morphe"*).

---

## Clean-Room Architecture & Transparent Attribution

- **Removed All Legacy Third-Party Packages:** All legacy third-party derived packages (`org.ungoogled.ui`, `nl.johninnl.navigation`, `patches.maps.gearslip` / `extensions/maps-car`, `app.danielthemaniel.patches`, `app.waze.elevenlabs`, third-party Cronet stubs, and third-party PNG branding assets) have been permanently removed.
- **Zero Hardcoded Obfuscated Symbols:** `MapsPatchKernel` hooks exclusively public Android SDK boundaries (`Application.onCreate`, `ActivityLifecycleCallbacks`, `LocationManager`, `PackageManager`, `View`, `Activity`, `Intent`, and `AndroidManifest.xml`), preserving forward compatibility across Google Maps updates and Android 10–18 Beta.
- **Zero Third-Party Artwork:** All 6 adaptive launcher icons in `Maps X0R Custom App Name & Vector Adaptive Icon Studio` are original KazeXor geometric Android `<vector>` XML drawables.
- **Transparent GPL-3.0 Attribution (`2` Companion Files):**
  - `extensions/maps/src/main/java/app/zaxor/extension/maps/MapsVietmapWidget.java` & `MapsVietmapWidgetReader.java` preserve explicit `Modified by https://github.com/k4z3x0r/kazexor-patches` headers crediting the non-root `AppWidgetHost` VIETMAP LIVE alert reader concept from **ShindouAris (`ShindouAris/morphe-patches`, GPL-3.0, commit `c1c222e`)**.
