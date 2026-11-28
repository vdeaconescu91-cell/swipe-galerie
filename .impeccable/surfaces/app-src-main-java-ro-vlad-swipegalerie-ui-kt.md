---
version: 1
slug: "app-src-main-java-ro-vlad-swipegalerie-ui-kt"
primary_target: "app/src/main/java/ro/vlad/swipegalerie/Ui.kt"
related_targets: []
---

## Scope
Swipe screen, folder sheet, settings sheet, permission and empty states of the Android app. Mode: Operate.

## Audience and task
Vladut, in bed with the lights off, sorting hundreds of photos in one sitting on a Fold 7. Task: decide each photo in about a second (trash / keep / file into a folder), then Apply. Must not feel gamified, button-heavy, like a "cleaner" app, or like stock Android.

## Direction contract
THESIS: Sorting is editing a contact sheet in the darkroom. The photo owns the screen; the decision is a grease-pencil mark drawn on it. Refuses the Tinder stamp-and-card clone and the red-alert cleaner dashboard.
OWN-WORLD: Warm darkroom black ground (#0D0B0A), print-tray surface (#171412), one safelight amber (#E8A33D) for the primary action and filing, china-marker cream (#F1E6D2) for keep, grease red (#D2553A) only on the trash mark. Roboto with tabular numerals for counts. No textures, no sprockets, no film costume.
STORY: Open, see the next photo almost full-screen, drag: the mark draws itself as you pull, release to commit, undo is one tap away, Apply runs the batch.
FIRST VIEWPORT: Top row: remaining count (tabular) and undo on the left, amber "Aplică · N" pill and settings on the right. Photo fills the rest edge to edge with 20dp corners and a metadata scrim. Bottom: three 56dp buttons drawn as the marks themselves: X, arrow, circle.
FORM: Darkroom contact sheet, my top-ranked candidate (#1), chosen over assigned #7. seed:7787a4dff4a243e7
Signature interaction: the grease-pencil mark (X left, circle right, arrow up) traced progressively with drag distance, with a haptic tick at the commit threshold. Motion: exponential ease-out fly-off; instant cut when system animations are off.
FINISH: unreviewed and undocumented is unfinished; this build ends with the finish review, the verdict, DESIGN.md, and every shipping raster carrying its provenance

## Unresolved
Recycle-bin restore view. On-device visual verification (no emulator in the build environment).
