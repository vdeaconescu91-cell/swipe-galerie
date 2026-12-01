# Design: Genie

World: **lab instrument**. Minimal, engineered, reductive: a grey device body, one signal orange, small numbered monospace labels, round keys with real travel. Light body by day, graphite by night (follows the system theme).

## Color

| Token | Light | Dark | Role |
|---|---|---|---|
| body | `#E6E5E1` | `#121212` | background |
| panel | `#F1F0EC` | `#1C1C1C` | sheets, photo letterbox |
| key | `#D6D5D0` | `#2A2A2A` | neutral key (Coș) |
| ink | `#141414` | `#ECEBE7` | text |
| sub | `#5C5B57` | `#9B9A95` | secondary text, labels |
| hair | `#C6C5C0` | `#303030` | 1dp rules, disabled |
| solid | `#141414` | `#ECEBE7` | solid key (Păstrez) |
| Signal | `#FF4F00` | `#FF4F00` | the only accent: Album key, APLICĂ, index numbers, LED |

Text on Signal is `#111111`. No red, no gradients, no shadows except the key's travel disc.

## Type

Martian Mono only (OFL, `res/font/mono_*.ttf`, latin + latin-ext): 400/500/700, tabular numerals everywhere. Labels are 10sp uppercase, +12% tracking. The remaining-count readout is 34sp, zero-padded to 4 digits; counts elsewhere pad to 3.

## Logo

Wordmark "genie" in Martian Mono Bold with the i's dot replaced by a Signal LED (dotless ı + circle). App icon: two overlapping black rounded cards, the front one offset right-down with a body-coloured gap, plus a Signal LED top-right, on the light body. Direction came from a ChatGPT exploration; the shipped assets are redrawn as vectors.

## Layout

- Top: wordmark, APLICĂ pill (only when decisions are queued), a three-dot menu key. Below: the 4-digit readout + RĂMASE, and an outlined UNDO pill.
- Photo: 14dp corners, Crop; hold 220ms for Fit. Corner chips (date `YYYY.MM.DD`, size, folder) in 10sp mono on 70% graphite.
- Console: three 68dp round keys with 4dp travel and haptics, each captioned `01 COȘ`, `02 ALBUM`, `03 PĂSTREZ`.
- Swipe indicator: a 132dp disc in the key's colour with the symbol drawn by drag progress, and a `NN LABEL` tag.
- Sheets: numbered index rows, hairlines, LED-dot toggles, outlined mono text fields.

## Motion

Fly-out 220ms cubic-bezier(0.16,1,0.3,1); spring return. Keys sink 3.5dp under the finger. No motion when system animations are off.
