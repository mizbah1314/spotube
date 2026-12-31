# Spotube Fork — Phase 2 + 3 Changes ("ekdom new modern")

Date: 2026-12-31. Builds on Phase 1 (CHANGES-PHASE1.md). UI/shell only —
no plugin, music-source, ViewModel logic, or playback code touched. Fork
tokens concentrated in `ForkStyle.kt`.

## Phase 2 — content surfaces (9 files)

1. `core/ui/theming/ForkStyle.kt` — Phase 2 tokens: card shape 20dp /
   artwork 16dp, track artwork 56dp + radius 12, collection artwork
   240/128dp, carousel 360/240dp + min tilt 26°, hover lift −6dp /
   scale 1.03 / ring 1.5dp, artwork scrim brush, playing-row wash brush.
2. `composeResources/values/strings.xml` — 5 new strings:
   `home_greeting_morning/afternoon/evening/night`,
   `home_greeting_subtitle` (XML validated).
3. `modules/home/HomeScreen.kt` — `HomeHero`: time-of-day greeting in
   ExtraBold with violet→cyan gradient text, subtitle, existing genre
   list reused as quick-pick chips (same state/callback; duplicate genre
   row removed, no ViewModel change). No personal name hardcoded.
4. `core/ui/component/FeaturedCarousel.kt` — coverflow bigger/more
   tilted via floors: height max(slot, 360dp) (compact 240dp), angle
   max(slot 12°, 26°).
5. `core/ui/component/cards/MediaCardSurface.kt` — 20dp shape; hover/
   focus lift + 1.03 scale; violet accent ring fading in; touch
   behavior unchanged.
6. `core/ui/component/cards/PlayableCard.kt` — artwork radius 16dp,
   bottom gradient scrim, play/add buttons slide up on hover.
7. `core/ui/component/cards/AvatarCard.kt` — larger circular artwork,
   violet ring on hover/focus.
8. `core/ui/component/TrackList.kt` — taller rows (artwork floor 56dp,
   radius 12), violet bold index numbers, current-track gradient wash,
   animated 3-bar equalizer (pure Compose) while playing.
9. `core/ui/component/CollectionDetails.kt` — huge artwork (240dp,
   compact 128dp), blurred artwork backdrop + violet gradient overlay,
   gradient ExtraBold title, glass pill around action icons.

### Phase 2 skipped
- Card title overlay on artwork: title stays below artwork (skeleton,
  truncation, accessibility assume that layout); scrim + slide-up
  actions give the artwork-first feel safely.
- Quick-pick chips from featured items: would duplicate nav/play logic;
  genre chips reuse existing data instead.

## Phase 3 — motion + extras (10 code files + 3 icon assets)

1. `core/ui/theming/ForkStyle.kt` — spring tokens, 36s background drift,
   progress-ring tokens; `Modifier.forkAnimatedBackground()` (slow
   violet→cyan hue drift read only in drawBehind — no shell
   recomposition per frame); `ForkGlassChip` (gradient selected / glass
   unselected, spring scale).
2. `modules/shell/AppShell.kt` — animated nebula background in both
   layouts.
3. `core/navigation/NavTransitions.kt` — upstream transitions already
   existed (fade-through tabs, slide/fade stack); stack slide tween →
   near-no-bounce spring. Directions/distances unchanged.
4. `core/ui/component/cards/MediaCardSurface.kt` — hover lift/scale
   tween → springs.
5. `core/ui/component/cards/PlayableCard.kt` — hover play-button
   slide-in bouncy spring.
6. `modules/shell/AppExpandedPlayer.kt` — full-screen blurred artwork
   backdrop + violet/black scrim; circular artwork with violet→cyan
   sweep-gradient progress ring driven by existing `seekProgress`
   (seek bar unchanged).
7. `modules/lyrics/LyricsView.kt` — synced line ExtraBold, larger base
   size/cap (user size % still applies).
8. `modules/lyrics/LyricsScreen.kt` — violet tint in blurred-cover
   scrim gradient.
9. `modules/search/SearchScreen.kt` — search-type tabs → ForkGlassChip
   (same state/callback).
10. `modules/library/LibraryScreen.kt` — library tabs → ForkGlassChip.
11. `composeApp/icons/stable/{icon.png,icon.ico,icon.icns}` — new
    violet-nebula icon (PIL-generated, visually verified): PNG 512,
    ICO 7 sizes 16–256, ICNS 1024. Filenames unchanged, nightly
    untouched. Pipeline: `icons/stable` unless `-Pnightly=true`
    (build.gradle.kts), so a nightly-channel build keeps upstream
    nightly icon — use stable channel or copy icons to nightly/ too.

### Phase 3 skipped
- Shared-element card→player: `LocalAnimatedVisibilityScope` is never
  provided anywhere in the app (grep-verified), so shared elements are
  no-ops upstream; wiring needs NavDisplay/player-sheet restructure —
  too risky blind without compile.
- Sidebar spring hover: MillenniumSidebarItem exposes no hover/animation
  API in app code; wrapping risks layout. Cards got springs instead.
- Genre/mood gradient tiles (search/library): no genre/mood data in
  search/library UI state; would need ViewModel/plugin data. Home
  already shows real genre chips (Phase 2).
- App name change: out of scope (icon only).

## Verification — compile UNVERIFIED

Same blocker as Phase 1: VM egress proxy blocks Java HTTPS, Gradle
cannot download foojay/deps (not retried). Verified instead: manual
syntax/import review + brace/paren balance on every changed file; every
new API grep-verified against existing repo usage (except standard
`Brush.sweepGradient`, no repo precedent, low risk); strings.xml XML
valid; icon files re-opened OK. Embedded theme JSON unchanged since
Phase 1 (already 0 schema errors).

Possible first-build friction: ktlint import ordering; gradient text
via unstyled Text (falls back to flat color if brush overridden —
visual only); card hover lift clipping in LazyRows without top
padding; `spring<Dp>`/`spring<IntOffset>` converters; glass chips lose
MillenniumButton focus ring (check keyboard focus); animated
background redraws one full-screen gradient per frame (draw-phase
only, fine on RTX 5070 Ti); expanded-player circular artwork ignores
theme `art.shape` slot (taste change).

## Next steps for Mizbah (all phases combined)

Zip: `spotube-all-phases-changed-files.zip` (Phase 1+2+3, paths
preserved, incl. icons + CHANGES docs).

### Route 1 — GitHub Actions exe (recommended)
1. GitHub account → fork `team-spotube/spotube` (public = AGPL-clean).
2. Apply changes: install Git to `D:\dev\git`, clone fork to
   `D:\spotube-fork\spotube`, unzip the all-phases zip over it, commit
   + push. (No-git alternative: github.com "Add file → Upload files"
   per folder — ~28 files, slower.)
3. Fork → Actions → enable workflows → run release workflow:
   release_type=stable (for the new icon; nightly keeps nightly icon),
   platform=windows — note single-platform may only be allowed for
   nightly per upstream workflow; if stable+windows is rejected, use
   nightly and copy `icons/stable/*` over `icons/nightly/` first.
   dry_run=true.
4. Download `windows-exe` artifact, install (SmartScreen: More info →
   Run anyway).
5. First launch: Settings → Look & feel → Themes → select **Modern**
   (existing installs keep old selection). Screenshot Home, playlist,
   expanded player, search, library for tuning.

### Route 2 — Local D: dev run
Same PowerShell env as CHANGES-PHASE1.md (JDK 21 zip → `D:\dev\jdk21`,
`GRADLE_USER_HOME=D:\dev\gradle`, rustup after env vars, source ZIP →
`D:\spotube-fork\spotube`, unzip all-phases zip over it), then:
```powershell
cd D:\spotube-fork\spotube
.\gradlew.bat :composeApp:run
```
First run downloads deps into D: (slow once). No VS Build Tools needed
for JVM run.
