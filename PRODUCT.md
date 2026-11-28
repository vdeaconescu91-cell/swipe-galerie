# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

One person: Vladut, on his Samsung Galaxy Z Fold 7 (used folded and unfolded). Typical session: in the evening, in bed, lights off, sorting hundreds of photos in one sitting.

## Product Purpose

A personal, free Android app that walks through the phone gallery one photo or video at a time. Swipe left sends it to the Android trash, swipe right keeps it where it is, swipe up moves it into a named album. Success: a large gallery gets sorted in one sitting without regret, and the albums show up in Samsung Gallery.

## Positioning

Not a "cleaner". It sorts as much as it deletes, into the owner's own life categories (family, work, each client project), and nothing is executed until he presses Apply.

## Operating Context

Long sessions in a dark room, one hand, phone held close. Folders live as real albums in `Pictures/<name>/`. Deletions go to the Android trash (30 days). Built by GitHub Actions and sideloaded as an APK.

## Capabilities and Constraints

- Jetpack Compose, minSdk 30, target 35. No emulator or device is reachable from the build environment; visual verification happens on the owner's phone.
- Queue of decisions with undo; batch Apply through MediaStore write/trash requests; optional MANAGE_MEDIA to skip confirmations.
- Default folders: Familie, Muncă, PamPam, Optinor, Pofticios, Digital Crusade. The user can create folders himself.
- Undecided: a recycle-bin view to restore trashed items from inside the app.

## Brand Commitments

Name: Swipe Galerie. UI copy in Romanian.

## Evidence on Hand

None beyond the user's own photos. No store listing, no users, no claims.

## Product Principles

1. The photo is the interface; everything else gets out of its way.
2. Nothing irreversible without a deliberate step (Apply, then trash with 30-day recovery).
3. Calm, not gamified: no streaks, points or celebration.
4. Never look like a "phone cleaner" app: no alarm colours, no storage-panic language.
5. Sorting is as important as deleting.
