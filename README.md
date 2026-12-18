# OreDot

Clientseitige Fabric-Mod für Minecraft. Neben dem Fadenkreuz erscheint ein kleiner Punkt:

- 🟢 **Grün** – der Block, den du anschaust, ist ein Erz (Kohle, Eisen, Kupfer, Gold, Redstone, Lapis, Diamant, Smaragd, Netherquarz, Nethergold, Antiker Schutt und Mod-Erze mit dem Tag `c:ores`)
- 🔴 **Rot** – kein Erz
- Schaust du auf Luft oder ein Entity, wird nichts angezeigt.

Geprüft wird der echte Blockzustand im Spiel, nicht die Textur. Ein per Texturpack als Erz getarnter Stein wird also rot.

Die Mod ist rein clientseitig und braucht den Fabric Loader sowie die Fabric API.

## Befehle

- `/Erzmod on` – Anzeige einschalten (Standard beim Start)
- `/Erzmod off` – Anzeige ausschalten

## Jar bauen

**Mit GitHub Actions (empfohlen):** Repo pushen, dann unter *Actions → build → Artifacts → oredot* die `.jar` herunterladen.

**Lokal:** JDK 25 und Gradle 9.6 installieren, dann `gradle build`. Die Jar liegt danach in `build/libs/`. Nimm die Datei ohne `-sources`.

## Installieren

Die Jar in den `mods`-Ordner legen, zusammen mit der Fabric API.

## Versionen anpassen

Alle Versionen stehen in `gradle.properties`. Für eine andere Minecraft-Version die passenden Werte von https://develop.fabricmc.net/ eintragen. Passe dann auch `minecraft` in `src/main/resources/fabric.mod.json` an.

## Lizenz

MIT
