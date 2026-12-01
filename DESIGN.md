# Design: Genie

World: **darkroom contact sheet**. The photo is the interface; a decision is a grease-pencil mark drawn on it. Dark only, built for evenings in bed with the lights off.

## Color (Material 3 roles, dark scheme only)

| Token | Hex | Role |
|---|---|---|
| Ground | `#0D0B0A` | background, behind photos |
| Tray | `#171412` | surface, sheets, photo letterbox |
| Tray2 | `#221E1B` | tonal buttons, containers high |
| Line | `#332D28` | outline, dividers, disabled marks |
| Amber | `#E8A33D` | primary: Apply, filing arrow, section titles, focus |
| OnAmber | `#1A1206` | text on amber |
| Cream | `#F1E6D2` | onSurface text, keep ring |
| Grease | `#D2553A` | trash cross only; never as a background or alert |
| Muted | `#A39A8F` | secondary text |
| Faint | `#8A8178` | tertiary text (≥4.5:1 on Ground) |

One accent. Red appears only as the X mark: no storage-panic colour.

## Type

- Display: Bricolage Grotesque (OFL, `res/font/genie_*.ttf`, latin + latin-ext for Romanian), SemiBold/ExtraBold. Used for the wordmark, the remaining count, sheet titles, the drag label.
- Everything else: Roboto via the Material type scale, in sp.
- Counts and sizes use tabular numerals (`tnum`).

## Signature: the grease-pencil marks

Three hand-drawn strokes in `Ui.kt` (`Mark`): **Cross** (trash, Grease), **Ring** (keep, Cream), **Arrow** (album, Amber). While dragging, the mark is traced over the photo in proportion to the distance to the threshold; a haptic tick fires when crossing it. The same marks lead the bottom pills and the list icons, so the iconography is one system. Logo: the Ring in Amber with a Cream spark at the end of the stroke.

## Layout

- Top bar (64dp): undo, remaining count, an Amber "Aplică · N" pill that appears only when decisions are queued, settings.
- Photo: full width minus 10dp gutters, 28dp corners, `ContentScale.Crop` to fill the card; press and hold (220ms) switches to `Fit` to see the whole frame. Metadata on a bottom scrim.
- Bottom: three equal 58dp pills with mark + label: Coș (Grease text on 16% Grease), Album (Amber fill), Păstrez (Cream fill). Max row width 560dp.
- After Apply: a summary sheet with freed space in the display face, trash count, and per-album counts. No points, streaks or medals, by decision.
- Album picker and settings are Material modal bottom sheets. "Album nou" is the first row of the picker and files the photo into the new album immediately.

## Motion

Develop: each photo that comes on top starts as a dark amber print (sepia matrix at ~40–50% brightness) and resolves to true colour in 300ms, ease-out, once the image is loaded. The card underneath is never developed. Pills sink to 0.94 under the finger with a light haptic.


Fly-out 240ms, cubic-bezier(0.16, 1, 0.3, 1). Return-to-centre is a spring (damping 0.7). The buttons replay the drag (mark drawn, then fly-out). When system animations are off, decisions cut instantly.
