BombaMod (parodia) - Fabric 1.21.4

BUDOWANIE:
1. Zainstaluj JDK 21 i otworz folder w IntelliJ IDEA (Gradle sam sie zaimportuje)
   albo w terminalu: gradle build   (potrzebny Gradle 8.10+)
2. Gotowy plik: build/libs/bombamod-1.0.0.jar
3. Wrzuc do folderu mods razem z Fabric API (1.21.4).

Uzycie w grze: /bomba <nick>
Wszystko dziala tylko lokalnie, IP sa losowe (zakresy dokumentacyjne).

BUDOWANIE W CHMURZE (GitHub Actions, bez instalowania niczego):
1. Zaloz konto na github.com, kliknij New repository, nazwij np. bombamod.
2. Kliknij "uploading an existing file" i przeciagnij WSZYSTKO z folderu bombamod
   (razem z ukrytym folderem .github - jesli nie widzisz, wlacz pokazywanie ukrytych plikow).
3. Zakladka Actions -> poczekaj ok. 3-5 min na zielony ptaszek.
4. Kliknij ostatni przebieg -> na dole Artifacts -> bombamod-jar (to zip z .jar w srodku).
5. Rozpakuj, wez bombamod-1.0.0.jar (nie -sources) i wrzuc do .minecraft/mods + Fabric API.
