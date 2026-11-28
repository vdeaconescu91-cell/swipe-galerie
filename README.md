# Genie (Swipe Galerie)

Aplicație Android personală pentru curățat galeria în stil Tinder.

- **Swipe stânga**: poza merge la coș (se poate recupera 30 de zile)
- **Swipe dreapta**: rămâne unde e și nu mai apare
- **Swipe sus**: alegi folderul (Familie, Muncă, PamPam, Optinor, Pofticios, Digital Crusade); poza e mutată în `Pictures/<folder>/` și apare ca album în Galeria Samsung

Nimic nu se execută până nu apeși **Aplică**. Până atunci poți da undo (↶).

## Instalare

1. Pe telefon, intră pe pagina **Releases** a acestui repo → `latest` → descarcă `SwipeGalerie.apk`.
2. Deschide fișierul. Prima dată Android îți cere să permiți instalarea din browser („surse necunoscute”).
3. La update-uri, faci la fel; se instalează peste versiunea veche.

Fiecare push pe `main` construiește automat un APK nou (GitHub Actions, gratuit).

## Opțional

În Setări → „Activează Gestionare media”: Android nu mai cere confirmare la fiecare „Aplică”.
