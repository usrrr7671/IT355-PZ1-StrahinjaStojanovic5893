# Ritam Grada — informacioni sistem muzičkog festivala

Prvi projektni zadatak iz predmeta **IT355 — Veb sistemi 2**.

Aplikacija vodi evidenciju jednog muzičkog festivala: prijavljene bendove, bine na kojima
se svira, raspored nastupa, prodate karte i sponzorske ugovore. Napravljena je kao
Spring Boot MVC aplikacija sa Thymeleaf pogledima, bez baze podataka — podaci se čuvaju
u **application scope-u**, kako zadatak i traži.

---

## Pokretanje

Potreban je **JDK 21** i **Maven 3.9+**.

```bash
mvn spring-boot:run
```

Aplikacija se otvara na <http://localhost:8080>.

Alternativno, iz IntelliJ IDEA: pokrenuti klasu `FestivalApplication`.

Pri svakom pokretanju skladišta se pune početnim skupom podataka (6 bendova, 3 bine,
8 nastupa, 5 karata i 4 sponzora), pa aplikacija nikada nije prazna. Pošto se ne koristi
baza, **gašenjem aplikacije podaci nestaju** i sledeće pokretanje kreće od istog skupa.

---

## Tehnologije

| Tehnologija | Verzija | Uloga |
|---|---|---|
| Java | 21 | jezik |
| Spring Boot | 3.5.0 | okvir aplikacije |
| Spring Web MVC | — | kontroleri, rute, obrada zahteva |
| Thymeleaf | 3.1 | šabloni pogleda |
| Jakarta Bean Validation | — | provera unosa iz formi |
| Maven | 3.9+ | build |

Namerno **nisu** korišćeni Spring Data / JPA, Spring Security ni REST kontroleri — prvi
projektni zadatak ih ne traži, a application scope zamenjuje bazu.

---

## Model podataka

| Entitet | Opis | Veze |
|---|---|---|
| **Bend** | prijavljeni izvođač: naziv, žanr, zemlja porekla, broj članova, opis | nastupa na više nastupa |
| **Bina** | pozornica: naziv, lokacija, kapacitet, natkrivena | ugošćuje više nastupa |
| **Nastup** | termin: bend, bina, početak, trajanje, napomena | povezuje bend i binu |
| **Karta** | prodata ulaznica: serijski broj, tip, kupac, e-mail, datum prodaje, cena | — |
| **Sponzor** | ugovor: naziv, nivo, iznos podrške, kontakt, sajt | — |

Nabrojive vrednosti su izdvojene u `enum`-e: `Zanr`, `TipKarte` (nosi i preporučenu cenu)
i `NivoSponzorstva` (redosled konstanti određuje značaj paketa).

---

## Organizacija koda

```
com.it355.festival
├── config       FestivalPodesavanja (naziv i datumi festivala), PocetniPodaci (seed)
├── controller   pet CRUD kontrolera, početna, raspored, zajednički model, obrada grešaka
├── dto          zapisi pripremljeni za prikaz (NastupNaRasporedu, StatistikaFestivala, ...)
├── model        pet entiteta i tri enum-a, sa anotacijama za proveru unosa
├── repository   application scope skladišta nad ConcurrentHashMap
└── service      poslovna pravila i CRUD operacije
```

Slojevi su strogo razdvojeni:

- **model** proverava samo pojedinačna polja (`@NotBlank`, `@Min`, `@Email`, ...);
- **repository** čuva zapise i dodeljuje oznake, bez ijednog pravila;
- **service** proverava sve što zavisi od ostalih zapisa (jedinstven naziv, sudar termina,
  najniža dozvoljena cena) i javlja izuzetkom `PoslovnaGreska`;
- **controller** ne odlučuje ni o čemu — prosleđuje zahtev servisu i bira šablon;
- **Thymeleaf šabloni** samo ispisuju gotove podatke, bez računanja i pretraživanja.

### Application scope

Sva skladišta su označena sa `@Repository @ApplicationScope` i drže podatke u
`ConcurrentHashMap`, uz `AtomicLong` za dodelu oznaka. Jedna instanca skladišta deli se
na nivou cele aplikacije, pa svi korisnici vide iste podatke — isto ponašanje koje bi
imala zajednička baza.

---

## Poslovna pravila

**Bend**
- naziv mora biti jedinstven (ne razlikuju se velika i mala slova);
- bend koji ima zakazane nastupe ne može biti obrisan.

**Bina**
- naziv mora biti jedinstven;
- bina sa zakazanim nastupima ne može biti obrisana.

**Nastup**
- izabrani bend i bina moraju postojati;
- nastup mora početi u nekom od dana festivala (kraj se namerno ne proverava, pa nastup
  koji počne pred ponoć sme da se završi posle nje);
- na jednoj bini u istom trenutku svira samo jedan bend;
- isti bend ne može u istom terminu svirati na dve bine;
- termini koji se dodiruju nisu sudar.

**Karta**
- cena ne sme biti niža od polovine preporučene cene za izabrani tip;
- karta se ne može prodati posle poslednjeg dana festivala;
- serijski broj (`RG-2026-VIP-0006`) dodeljuje aplikacija i on se pri izmeni ne menja.

**Sponzor**
- naziv mora biti jedinstven;
- festival može imati najviše jednog generalnog pokrovitelja.

---

## Stranice

| Adresa | Sadržaj |
|---|---|
| `/` | pregled festivala: zbirni brojevi, redosled nastupa, prečice ka celinama |
| `/raspored` | ceo raspored po danima, sa izborom bine |
| `/bendovi` | spisak bendova, sa izborom žanra |
| `/bine` | spisak bina |
| `/nastupi` | spisak nastupa |
| `/karte` | prodate karte i zbir po tipovima, sa izborom tipa |
| `/sponzori` | sponzori poređani po značaju paketa, sa izborom nivoa |

Svaka celina ima i forme `/{celina}/novi` i `/{celina}/{id}/izmena`, kao i brisanje
POST zahtevom na `/{celina}/{id}/brisanje`.

Filteri su obične GET veze, pa izabrana vrednost ostaje u adresi i suženi spisak može
da se pošalje linkom.

---

## Obrada grešaka

- **greške u unosu** — ispisuju se ispod polja na koje se odnose, a uneti podaci ostaju
  u formi;
- **prekršena poslovna pravila** — servis javlja izuzetak, kontroler ga upisuje u
  `BindingResult` i poruka se pojavljuje uz polje koje je greškom obuhvaćeno;
- **nepostojeći zapis** (`/bendovi/999/izmena`) — stranica 404 sa objašnjenjem;
- **neispravna adresa** (`/bendovi/abc/izmena`, `/bendovi?zanr=XYZ`) — stranica 400;
- **ishod radnje** — poruka o uspehu ili neuspehu prenosi se kroz preusmerenje
  (POST-redirect-GET), pa osvežavanje stranice ne ponavlja radnju.

---

## Izgled

Vizuelni pravac je **štampani produkcijski list festivala**: dve boje mastila kao na
rizograf plakatima (indigo i fluorescentna ružičasta) plus boja papira, tanke linije,
pravi uglovi i monospace slog za vremena i brojeve. Stilovi su ručno pisani, u jednoj
datoteci `static/css/stil.css`, bez CSS okvira.

---

## Dokumentacija

Dokumentacija projekta nalazi se u folderu `docs/`.
