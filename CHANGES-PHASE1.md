# Spotube Fork — Phase 1 Changes ("ekdom new modern", shell-only)

Date: 2026-12-31. Base: shallow clone of team-spotube/spotube at
`~/workspace/spotube-fork/spotube`. No functionality, plugin, music-source,
ViewModel logic, or playback code touched. All fork visual constants are
concentrated in one new file (`ForkStyle.kt`) plus the baked-in default
theme values, to keep upstream merges survivable.

## Files changed (9)

### New
1. `composeApp/src/commonMain/kotlin/org/spotube/spotube/core/ui/theming/ForkStyle.kt`
   - All fork tokens: shell padding/panel gap (12dp), panel/player/pill/artwork
     shapes (24/28/999/16dp), violet→cyan accent gradient.
   - `forkBackgroundBrush()` — full-window violet-nebula radial gradient
     (light variant included).
   - `forkGlassBrush()` / `forkGlassBorderColor()` — translucent glass fill +
     hairline violet border, light/dark aware via `isLightAppearance()`.
   - `Modifier.forkGlassPanel(shape)` — clip + glass fill + border drawn
     *after* content (screens/player paint opaque backgrounds inside panels
     and would cover a plain modifier border).

### Modified
2. `composeApp/src/commonMain/kotlin/org/spotube/spotube/modules/shell/AppShell.kt`
   - Sidebar layout: nebula backdrop instead of flat `appBackground()`;
     12dp shell padding + 12dp gaps; sidebar and content are detached
     floating panels; content area is a rounded glass sheet (clipped);
     vertical separator removed. Compact (non-sidebar) layout gets the
     nebula backdrop too. Queue/alternative sheets, lyrics overlay,
     shortcuts, snackbar logic untouched.

3. `composeApp/src/commonMain/kotlin/org/spotube/spotube/modules/shell/AppSidebar.kt`
   - `MillenniumSidebar` shape `RectangleShape` → 24dp rounded, wrapped in
     `forkGlassPanel()`. Nav items/groups/footer logic untouched
     (pill items + gradient selected state come from the baked theme, #6).

4. `composeApp/src/commonMain/kotlin/org/spotube/spotube/modules/shell/AppLargePlayer.kt`
   - Player bar is now a floating glass bar (28dp radius, violet border);
     top separator removed. Haze blur, transport, queue/download/lyrics/
     menu/volume logic untouched. (Artwork size/shape come from theme
     slots, restyled in #6: larger radius, bold 16sp title.)

5. `composeApp/src/jvmMain/kotlin/org/spotube/spotube/core/ui/component/ApplicationMainBar.jvm.kt`
   - Desktop top bar: floating pill (12dp side / 8dp vertical margin,
     glass fill, transparent Millennium bar + no separator). Window drag
     area and Nucleus window controls untouched; the `transparent`
     parameter is now effectively always-on (kept for API compatibility).
   - Note: mobile `ApplicationMainBar.mobile.kt` intentionally unchanged
     (Phase 1 targets his Windows desktop).

6. `composeApp/src/commonMain/kotlin/org/spotube/spotube/core/ui/theming/engine/BuiltInThemes.kt`
   - Built-in "Modern" theme re-baked as violet-nebula glass: schema
     1.3.0 → 1.4.0, defaults accent=violet / radius=16 / density=spacious,
     violet palette vars (+ surface/raised/inset/glass/glassStrong/
     accentWash/secondary), `tokens.app.background` radial gradient,
     `tokens.app.panel`/`bevel` glass fills, sidebar root glass gradient +
     rounded shape, sidebar items pill-shaped with violet→cyan gradient
     selected background and 18dp icons, transparent topAppBar,
     largePlayer root tint + 44dp blur, bolder player title.
   - Same parameters (accent/radius/density) as upstream Modern, so the
     Customize UI keeps working. Embedded JSON validated: valid JSON and
     **0 errors** against `themes/schema/theme.schema.json`.

7. `composeApp/src/commonMain/kotlin/org/spotube/spotube/modules/settings/SettingsModels.kt`
   - Fresh installs default `selectedThemeId = "builtin:modern"` (the
     baked violet-glass look). Existing installs keep their selected
     theme — Mizbah must select Modern (or keep his Mizbah Neon package)
     in Settings → Look & feel → Themes on first fork launch.

8. `composeApp/src/commonMain/kotlin/org/spotube/spotube/modules/shell/AppShellViewModel.kt`
   - `largePlayerInset` 100dp → 124dp (shell padding + panel gap around
     the floating player) so snackbar/banner offsets stay correct.

9. `composeApp/src/jvmTest/kotlin/org/spotube/spotube/core/ui/theming/engine/BuiltInThemesTest.kt`
   - Updated assertions for new defaults (accent violet #7C3AED/#8B5CF6,
     radius 16). No test logic changed.

## Verification status — compile UNVERIFIED

- JDK 21 (Temurin 21.0.13.1) + Gradle 9.9.3 were installed in the VM and
  `:composeApp:compileKotlinDesktop` was attempted, but the VM's egress
  proxy blocks Java HTTPS (Gradle cannot resolve the foojay plugin /
  dependencies from Maven/Google/plugin portal; curl works, Java does
  not). The build never reached Kotlin compilation.
- What WAS verified: embedded theme JSON parses + 0 schema errors;
  careful manual syntax/import review of every changed file (unused
  imports removed); diff reviewed file by file.
- First real compile = GitHub Actions build or his local D: dev run.
  Possible first-build issues to expect: ktlint import ordering
  (spotless), MillenniumSidebar shape/modifier interaction, top-bar pill
  vs window-controls overlap. None are known compile errors.

## Next steps for Mizbah

### Route 1 — GitHub Actions exe (recommended, no PC toolchain)
1. GitHub account → fork `team-spotube/spotube` (public fork = AGPL-clean).
2. Apply these changes to the fork. He has no git on PC, so either:
   a. Install Git for Windows to D: (installer → choose `D:\dev\git`),
      clone his fork to `D:\spotube-fork\spotube`, unzip
      `spotube-phase1-changed-files.zip` over it (paths preserved),
      commit + push; or
   b. No-git: on github.com, use "Add file → Upload files" per folder
      (9 files, drag from the unzipped changed-files zip) and commit
      via the web UI. Slower but works.
3. Fork → Actions tab → enable workflows → run the release workflow
   (`spotube-release-binary.yml`) with release_type=nightly,
   platform=windows, dry_run=true.
4. Download the `windows-exe` artifact
   (`Spotube-windows-x86_64-setup.exe`), install (SmartScreen:
   More info → Run anyway; unsigned fork build).
5. First launch: Settings → Look & feel → Themes → select **Modern**
   (existing settings keep the old theme selection), screenshot
   Home + playlist + player for Phase 2 tuning.

### Route 2 — Local D: dev run (fast UI iteration, JVM)
PowerShell (everything on D:, per FORK-PLAN.md):
```powershell
New-Item -ItemType Directory -Force D:\spotube-fork, D:\dev\jdk21, D:\dev\gradle, D:\dev\rust, D:\dev\cargo | Out-Null
[Environment]::SetEnvironmentVariable("JAVA_HOME", "D:\dev\jdk21", "User")
[Environment]::SetEnvironmentVariable("GRADLE_USER_HOME", "D:\dev\gradle", "User")
[Environment]::SetEnvironmentVariable("RUSTUP_HOME", "D:\dev\rust", "User")
[Environment]::SetEnvironmentVariable("CARGO_HOME", "D:\dev\cargo", "User")
$env:JAVA_HOME="D:\dev\jdk21"; $env:GRADLE_USER_HOME="D:\dev\gradle"
$env:RUSTUP_HOME="D:\dev\rust"; $env:CARGO_HOME="D:\dev\cargo"
$env:Path = "D:\dev\jdk21\bin;D:\dev\cargo\bin;$env:Path"
```
1. Unzip Temurin JDK 21 zip into `D:\dev\jdk21` (no installer, nothing on C:).
2. Run `rustup-init.exe` after env vars are set (toolchain → D:;
   project pins Rust 1.99.1 via `rust-toolchain.toml`).
3. Spotube source ZIP (fork → Code → Download ZIP, no git needed) →
   `D:\spotube-fork\spotube`, then unzip
   `spotube-phase1-changed-files.zip` over it.
4. Run:
```powershell
cd D:\spotube-fork\spotube
.\gradlew.bat :composeApp:run
```
   First run downloads Gradle/deps into `D:\dev\gradle` (slow once).
   No VS Build Tools needed for the JVM dev run; only the native exe
   needs them, and Route 1 avoids that entirely.
