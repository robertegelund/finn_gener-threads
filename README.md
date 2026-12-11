# Finn gener med tråder

Skoleoppgave (Oblig 5) i Java om parallell programmering. Programmet leser immunrepertoarer (T-celle-sekvenser) fra mange CSV-filer samtidig, teller alle subsekvenser på tre tegn og finner hvilke subsekvenser som forekommer oftere hos personer som har vært smittet enn hos dem som ikke har det.

## Slik virker det

1. `metadata.csv` lister filene og om personen var smittet (`True`/`False`).
2. Én `LeseTraad` per fil leser sekvensene og lager en `HashMap` med antall forekomster per subsekvens.
3. HashMapene legges i en monitor (`Monitor2`, med `ReentrantLock` og `Condition`), én gruppe for smittede og én for ikke-smittede.
4. Åtte `FletteTraad`-er per gruppe tar ut to og to HashMaps og fletter dem til det bare er én igjen.
5. `Hovedprogram` sammenligner de to gruppene og skriver ut subsekvensen(e) med størst overvekt hos de smittede.

## Klasser

| Klasse | Rolle |
|---|---|
| `Hovedprogram` | Leser `metadata.csv`, starter trådene og skriver ut resultatet |
| `LeseTraad` | Leser én datafil |
| `FletteTraad` | Fletter HashMaps fra monitoren |
| `Monitor2` | Trådsikker beholder for HashMapene |
| `SubsekvensRegister` | Lesing av fil og fletting av HashMaps |
| `Subsekvens` | En subsekvens med antall forekomster |

## Data

| Mappe | Innhold |
|---|---|
| `TestDataLiten/` | 3 filer, for rask testing |
| `TestData/` | 9 filer |
| `Data/` | 120 filer, ca. 350 MB |

Hver datafil har én sekvens per linje (for eksempel `CASS`). Tomme eller ugyldige linjer hoppes over.

## Kjøre programmet

Krever bare en JDK. Mappen med data sendes inn som argument:

```bash
javac -d out *.java
java -cp out Hovedprogram TestData
```

Eksempel på slutten av utskriften for `TestData`:

```
Subsekvens(er) som forekommer oftest blant de smittede, med 5 flere forekomster:
(GAE, 5)
```

For `Data/` kan det være nødvendig å gi Java mer minne, for eksempel `java -Xmx2g -cp out Hovedprogram Data`. **Usikkert:** hvor mye minne som faktisk trengs er ikke målt.
