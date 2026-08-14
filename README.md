# Ritam Grada

Prvi projektni zadatak iz predmeta IT355 - Veb sistemi 2.

Aplikacija vodi evidenciju muzičkog festivala: bendove, bine, raspored nastupa, prodate karte
i sponzore. Radjena je kao Spring Boot MVC aplikacija sa Thymeleaf pogledima. Umesto baze
podataka koristi se application scope, kako zadatak i traži.

## Pokretanje

Potreban je JDK 21 i Maven.

    mvn spring-boot:run

Aplikacija radi na http://localhost:8080. Iz IntelliJ-a se može pokrenuti i klasa
`FestivalApplication`.

Pri svakom pokretanju upisuje se početni skup podataka (6 bendova, 3 bine, 8 nastupa,
5 karata i 4 sponzora). Pošto nema baze, gašenjem aplikacije podaci nestaju.

## Tehnologije

- Java 21
- Spring Boot 3.5.0 (Web MVC, Thymeleaf, Validation)
- Maven
- CSS (ručno pisan, bez okvira)

Nisu korišćeni JPA, Spring Security ni REST kontroleri, jer ih prvi projektni zadatak
ne traži.

## Modeli

| Klasa | Opis |
|---|---|
| Bend | naziv, žanr, zemlja porekla, broj članova, opis |
| Bina | naziv, lokacija, kapacitet, natkrivena |
| Nastup | bend, bina, početak, trajanje, napomena |
| Karta | serijski broj, tip, kupac, e-mail, datum prodaje, cena |
| Sponzor | naziv, nivo, iznos podrške, kontakt, sajt |

Žanr, tip karte i nivo sponzorstva su enum tipovi.

## Organizacija koda

    com.it355.festival
      config       podešavanja festivala i početni podaci
      controller   kontroleri i obrada grešaka
      dto          zapisi pripremljeni za prikaz
      model        entiteti i enumi
      repository   application scope skladišta
      service      poslovna pravila

Model proverava samo pojedinačna polja (anotacije za validaciju), servis proverava pravila
koja zavise od ostalih zapisa, a kontroler samo prosledjuje i bira šablon.

## Poslovna pravila

Bend i bina: naziv mora biti jedinstven, i ne mogu se obrisati ako imaju zakazane nastupe.

Nastup: mora početi u toku festivala, na jednoj bini u istom trenutku svira samo jedan bend,
i isti bend ne može istovremeno svirati na dve bine. Termini koji se dodiruju nisu sudar.

Karta: cena ne sme biti niža od polovine preporučene za taj tip, i karta se ne može prodati
posle završetka festivala. Serijski broj dodeljuje aplikacija i on se pri izmeni ne menja.

Sponzor: naziv mora biti jedinstven, a generalni pokrovitelj može biti samo jedan.

## Stranice

| Adresa | Sadržaj |
|---|---|
| `/` | zbirni pregled festivala |
| `/raspored` | raspored po danima, sa izborom bine |
| `/bendovi` | bendovi, sa izborom žanra |
| `/bine` | bine |
| `/nastupi` | nastupi |
| `/karte` | karte i zbir po tipovima, sa izborom tipa |
| `/sponzori` | sponzori, sa izborom nivoa |

Svaka celina ima forme za unos i izmenu, i brisanje preko POST zahteva.

## Greške

Greške u unosu ispisuju se ispod polja na koje se odnose, a uneti podaci ostaju u formi.
Za nepostojeći zapis prikazuje se stranica 404, a za neispravnu adresu stranica 400.
Poruka o ishodu radnje prenosi se kroz preusmerenje, pa osvežavanje ne ponavlja radnju.

## Dokumentacija

Dokumentacija projekta je u folderu `docs`.
