# LEGO Collection API

Backend (Spring Boot 4, Java 25) voor een mobiele app waarmee je LEGO-collecties bijhoudt, sets op een
verlanglijst zet en reviews schrijft. Setgegevens (naam, jaar, aantal stukjes, afbeelding) komen van de
externe [Rebrickable API](https://rebrickable.com/api/). De oorspronkelijke opdracht staat in
[OPDRACHT.md](OPDRACHT.md).

## Publieke URL

| | URL |
|---|---|
| API | _in te vullen na deploy_ |
| Swagger UI | _in te vullen na deploy_`/swagger-ui.html` |

## Standaardgebruikers

Beide worden bij het opstarten aangemaakt als ze nog niet bestaan.

| Rol | Gebruikersnaam | Wachtwoord |
|---|---|---|
| ADMIN | `admin` | `Admin123!` |
| USER | `user` | `User123!` |

De wachtwoorden zijn te overschrijven met `ADMIN_PASSWORD` en `USER_PASSWORD`. Dat werkt alleen bij de
eerste aanmaak.

## Domeinmodel

```
User 1 ──< Collection 1 ──< CollectionItem >── 1 LegoSet
User 1 ──< Review >── 1 LegoSet
User 1 ──< WishlistItem >── 1 LegoSet
```

- Een `LegoSet` wordt bij het eerste gebruik uit Rebrickable geïmporteerd en daarna uit de eigen database gelezen.
- Een collectie verwijderen verwijdert ook haar items.
- Per gebruiker is er maximaal één review en één verlanglijstitem per set (anders `409`).

## Opstarten

### Lokaal (profiel `dev`)

Vereist JDK 25. `dev` is het standaardprofiel en gebruikt een H2-database in het geheugen.

```powershell
$env:REBRICKABLE_API_KEY = "jouw-key"
.\gradlew.bat bootRun
```

- Swagger UI: http://localhost:8080/swagger-ui.html
- H2-console: http://localhost:8080/h2-console (JDBC-URL `jdbc:h2:mem:legodev`, gebruiker `sa`, geen wachtwoord)

Zonder API-key start de applicatie ook, maar geeft alles wat Rebrickable nodig heeft `502`.

### Docker Compose (profiel `prod`)

Start de backend en een PostgreSQL-database op een gedeeld Docker-netwerk.

```powershell
Copy-Item .env.example .env   # vul daarna de waarden in
docker compose up --build
```

De gegevens blijven bewaard in het volume `db-data`. `docker compose down -v` wist ze.

## Profielen en configuratie

Kies een profiel met de variabele `SPRING_PROFILES_ACTIVE` (`dev` of `prod`).

| | `dev` | `prod` |
|---|---|---|
| Database | H2 in-memory, bij elke start opnieuw | PostgreSQL op schijf |
| H2-console | aan | uit |
| Geheimen | onveilig standaard JWT-secret | enkel via environment variables |

| Variabele | Nodig in | Betekenis |
|---|---|---|
| `REBRICKABLE_API_KEY` | prod (dev optioneel) | API-key van Rebrickable |
| `JWT_SECRET` | prod | Ondertekeningssleutel, minstens 32 tekens |
| `DB_URL` | prod | JDBC-URL, of gebruik `DB_HOST`, `DB_PORT` en `DB_NAME` |
| `DB_USERNAME`, `DB_PASSWORD` | prod | Databasegegevens |
| `JWT_EXPIRATION` | optioneel | Geldigheid van het token, standaard `PT2H` |
| `CORS_ALLOWED_ORIGINS` | optioneel | Adressen van de webapp die de API mogen aanroepen, standaard `http://localhost:8081` |

De basis-URL en de timeouts van Rebrickable (3 s connect, 5 s read) staan in
`src/main/resources/application.properties`.

## Authenticatie

1. `POST /api/auth/register` met `username`, `email` en `password` (minstens 8 tekens). Een nieuwe account is altijd `USER`.
2. `POST /api/auth/login` geeft een JWT terug.
3. Stuur bij elke request de header `Authorization: Bearer <token>` mee. In Swagger UI: knop **Authorize**.

## Endpoints

| Methode en pad | Rol | Doel |
|---|---|---|
| `POST /api/auth/register`, `POST /api/auth/login` | iedereen | Registreren en inloggen |
| `GET /api/users/me` | USER, ADMIN | Eigen account |
| `GET /api/users` | ADMIN | Alle gebruikers |
| `DELETE /api/users/{id}` | ADMIN | Gebruiker en al zijn gegevens verwijderen (niet jezelf) |
| `DELETE /api/admin/reviews/{id}` | ADMIN | Eender welke review verwijderen |
| `GET /api/collections?name=` | USER | Eigen collecties, filteren op (deel van) de naam |
| `POST /api/collections`, `GET/PUT/DELETE /api/collections/{id}` | USER | Collectie beheren |
| `GET/POST /api/collections/{id}/items`, `GET/PUT/DELETE .../items/{itemId}` | USER | Sets in een collectie |
| `GET/POST /api/reviews`, `GET/PUT/DELETE /api/reviews/{id}` | USER, ADMIN | Eigen reviews |
| `GET/POST /api/wishlist`, `GET/PUT/DELETE /api/wishlist/{id}` | USER, ADMIN | Eigen verlanglijst |
| `GET /api/sets?search=&page=&size=` (+ filters) | iedereen | Alle sets van Rebrickable, per pagina |
| `GET /api/themes` | iedereen | Alle thema's, om sets op te filteren |
| `GET /api/sets/{setNumber}` | iedereen | Details van een set, bv. `10295-1` |
| `GET /api/sets/{setNumber}/reviews` | iedereen | Alle reviews van een set |

Enkel de lijst van alle sets is gepagineerd. De collecties van een andere gebruiker geven `404`, zodat hun
bestaan niet uitlekt.

### Alle sets bekijken

`GET /api/sets?page=1&size=20` geeft alle sets van Rebrickable per pagina. `page` begint bij 1, `size` is
maximaal 100 en `search` (minstens 2 tekens) is optioneel. Een pagina voorbij de laatste geeft `404`.

Filteren en sorteren kan met deze optionele parameters:

| Parameter | Betekenis |
|---|---|
| `themeId` | Id uit `GET /api/themes`. Subthema's tellen niet mee, die hebben een eigen id |
| `minYear`, `maxYear` | Jaar van uitgave, tussen 1949 en 2100 |
| `minParts`, `maxParts` | Aantal stukjes |
| `sort` | `name`, `year` of `parts`, met `-` ervoor voor aflopend |

```json
{
  "sets": [ { "setNumber": "10295-1", "name": "Porsche 911", "year": 2021, "numParts": 1458, "imageUrl": "..." } ],
  "page": 1, "size": 20, "totalElements": 45, "totalPages": 3
}
```

Gebruik `setNumber` uit deze lijst om een set aan een collectie of de verlanglijst toe te voegen.

### Voorbeeld

```json
POST /api/collections/1/items
{ "setNumber": "10295-1", "purchasePrice": 149.99, "purchaseDate": "2025-05-01", "condition": "Nieuw" }
```

## Foutafhandeling

Alle fouten volgen `ProblemDetail`. Bij validatiefouten staan de velden in `errors`.

| Status | Wanneer |
|---|---|
| 400 | Ongeldige invoer |
| 401 | Geen, ongeldig of verlopen token, of mislukte login |
| 403 | Rol heeft geen toegang |
| 404 | Resource bestaat niet |
| 409 | Conflict (dubbele gebruikersnaam, e-mail, review of verlanglijstitem) |
| 422 | Rebrickable kent de set niet of geeft onvolledige gegevens |
| 502 | Rebrickable is niet bereikbaar of geeft een fout |

## Testen

```powershell
.\gradlew.bat test
```

De tests hebben geen netwerk, API-key of externe database nodig.

| Soort | Map |
|---|---|
| Controllers (`@WebMvcTest`) | `src/test/java/.../controller` |
| Repository-queries (`@DataJpaTest`) | `.../repository` |
| Rebrickable-client (`@RestClientTest` en timeout) | `.../client` |
| Security met echte tokens | `.../security` |
| Volledige flow door alle lagen | `.../integration` |

## Deploy op Render

1. Push de repository naar GitHub.
2. Kies in Render **New > Blueprint** en selecteer de repository. `render.yaml` maakt de webservice en de database aan.
3. Vul `REBRICKABLE_API_KEY` in wanneer Render erom vraagt. `JWT_SECRET` wordt automatisch gegenereerd.
4. Vul de publieke URL's bovenaan deze README in.

Let op bij het gratis plan: de service valt in slaap zonder verkeer (de eerste request duurt dan lang) en
de gratis database vervalt na een beperkte periode. Controleer dat ze nog bestaat op het moment van je
verdediging.
