# Darts 501 Pontszámláló

Compose Desktop alkalmazás, amely az 501-es darts meccsek pontszámát vezeti.
A pontok kézi összeadása helyett oda kattintasz, ahová az egyes nyilak a táblán becsapódtak,
az alkalmazás pedig kiszámolja a szektort, a szorzót és a hátralévő pontszámot.

## Funkciók
- Játékbeállítás: játékosok hozzáadása név szerint vagy mentett profilok közül, a játékosok sorrendjének módosítása, a győzelemhez szükséges nyert legek számának beállítása
- Kattintható darts tábla, amely felismeri a sima, dupla, tripla, külső bull és bullseye mezőket
- 501-es szabályok: bust (túldobás) felismerése és duplával való kiszállás
- Az utolsó nyíl vagy az egész utolsó kör visszavonása
- Kiszálló ajánlások egy CSV táblázatból betöltve
- Élő háromnyilas átlag az aktuális leghez
- Mentett játékosprofilok és statisztikák (leg átlag, első 24 nyíl átlaga, lejátszott legek),
  egy meglévő, webes darts alkalmazással megosztva annak REST API-ján keresztül
- Statisztika képernyő rendezési lehetőséggel

## Követelmények
- JDK 21

## Beállítás (opcionális)
A játékosprofilok és a statisztikák egy webszerverről érkeznek. Add meg a szerver címét
a projekt gyökerében lévő `local.properties` fájlban:

```properties
darts.apiBaseUrl=https://a-szervered.pelda
```

E beállítás nélkül az alkalmazás továbbra is működik a név szerint hozzáadott játékosokkal;
a mentett profilok és a statisztikák ilyenkor nem érhetők el.

## Futtatás
```bash
./gradlew :desktopApp:run
```
Windowson: `gradlew.bat :desktopApp:run`

## Hogyan játssz
1. Vegyél fel legalább két játékost (név beírásával vagy mentett profil kiválasztásával), állítsd be a győzelemhez szükséges nyert legek számát a `-` és `+` gombokkal, majd indítsd el a játékot a „Játék Indítása” gombbal.
2. Kattints a táblára oda, ahová az egyes nyilak becsapódtak. Görgetéssel nagyíthatsz, húzással mozgathatod a nagyított táblát. Egy körben legfeljebb három nyilat dobhatsz.
3. Ha mellékattintottál, a lebegő (frissítés) gombbal vonhatod vissza az utolsó nyilat. A fenti nyíl gombbal az egész utolsó lezárt kört visszavonhatod.
4. Zárd le a kört a fenti pipa gombbal. A pontszám csak akkor érvényes kiszállás, ha pontosan 0-ra érkezel, és az utolsó nyíl dupla volt; egyébként a kör busttal zárul, és a pontszám nem változik.
5. Az a játékos nyeri a meccset, aki először éri el a beállított nyert legek számát. A meccs végén megjelenik a győztes neve, és a gombbal visszatérhetsz a beállító képernyőre.

## Projekt szerkezete
- `shared/` – az alkalmazás kódja és erőforrásai (modellek, REST kliens, ViewModelek, képernyők)
- `desktopApp/` – a desktop belépési pont (`main.kt`) és a csomagolási konfiguráció
