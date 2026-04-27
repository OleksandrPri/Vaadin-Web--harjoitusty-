# Työraportti: harjoitustyö

GitHub-linkki: `https://github.com/OleksandrPri/Vaadin-Web--harjoitusty-.git`

Sovelluksen nimi: `harjoitustyö`  
Tekijä: `Pryadko Maksym`  
Tekniikat: Vaadin 24, Spring Boot 3, Spring Security, Spring Data JPA, H2/PostgreSQL, Docker

## Yhteenveto arviointia varten

Tässä raportissa on merkitty, missä harjoitustyön vaatimukset täyttyvät. Toteutettuja arvioitavia kohtia on vähintään 30, joten työ tähtää arvosanaan 5.

Tärkeimmät tiedostot:

- Pääluokka: `src/main/java/fi/harjoitustyo/studyhub/StudyHubApplication.java`
- Pääasettelu: `src/main/java/fi/harjoitustyo/studyhub/ui/MainLayout.java`
- Tietoturva: `src/main/java/fi/harjoitustyo/studyhub/security/SecurityConfig.java`
- Entiteetit: `src/main/java/fi/harjoitustyo/studyhub/domain`
- Repositoriot: `src/main/java/fi/harjoitustyo/studyhub/repository`
- Näkymät: `src/main/java/fi/harjoitustyo/studyhub/ui`
- Teema ja CSS: `frontend/themes/studyhub/styles.css`, `frontend/views/customer-view.css`
- Docker: `Dockerfile`, `docker-compose.yml`

## Käynnistys ja testitunnukset

Sovellus käynnistetään IDE:n Run-painikkeella tai komennolla:

```bash
mvn spring-boot:run
```

Testikäyttäjät luodaan automaattisesti luokassa `DataInitializer`:

- `admin` / `admin123`
- `user` / `user123`
- `super` / `super123`

Docker-käynnistys:

```bash
docker compose up --build
```

## 1. Data, entiteetit ja CRUD

### 1.1 Ensimmäinen entiteetti: Customer

Toteutettu entiteetti `Customer`.

Tiedostot:

- `domain/Customer.java`
- `repository/CustomerRepository.java`
- `ui/CustomerView.java`

Miten vaatimus täyttyy:

- Listaussivu on `CustomerView`, jossa on `Grid<Customer>`.
- Tallennuslomake on dialogissa, joka avataan painikkeesta `New customer`.
- Muokkauslomake avataan tuplaklikkaamalla gridin riviä.
- Poisto toimii painikkeella `Delete selected`.
- Repository on `CustomerRepository`.
- CRUD-operaatiot menevät käyttöliittymästä tietokantaan `CustomerRepository.save(...)` ja `CustomerRepository.delete(...)` -kutsuilla.

Validoitavia kenttiä:

- `firstName`: `@NotBlank`, `@Size`
- `lastName`: `@NotBlank`, `@Size`
- `email`: `@Email`, `@NotBlank`
- `phone`: `@Pattern`, `@NotBlank`
- `status`: `@NotBlank`, `@Size`
- `registeredAt`: `@NotNull`, `@PastOrPresent`

### 1.2 Toinen entiteetti ja 1:1-relaatio: CustomerProfile

Toteutettu entiteetti `CustomerProfile`.

Tiedostot:

- `domain/CustomerProfile.java`
- `repository/CustomerProfileRepository.java`
- `ui/ProfileView.java`
- `ui/CustomerView.java`

Miten vaatimus täyttyy:

- `CustomerProfile` liittyy asiakkaaseen 1:1-suhteella.
- Relaatio on toteutettu `Customer`-luokassa `@OneToOne(mappedBy = "customer")`.
- Relaatio on toteutettu `CustomerProfile`-luokassa `@OneToOne` ja `@JoinColumn(name = "customer_id", unique = true)`.
- Relaatio näkyy käyttöliittymässä `CustomerView`-gridissä sarakkeessa `1:1 Profile`.
- Profiileille on oma lista-, lisäys-, muokkaus- ja poistonäkymä `ProfileView`.

Validoitavia kenttiä:

- `street`: `@NotBlank`, `@Size`
- `city`: `@NotBlank`, `@Size`
- `postalCode`: `@Pattern`, `@NotBlank`
- `country`: `@NotBlank`, `@Size`
- `loyaltyLevel`: `@NotBlank`, `@Size`
- `satisfactionScore`: `@NotNull`, `@Min`, `@Max`

### 1.3 Kolmas entiteetti ja 1:N-relaatio: CustomerOrder

Toteutettu entiteetti `CustomerOrder`.

Tiedostot:

- `domain/CustomerOrder.java`
- `repository/CustomerOrderRepository.java`
- `ui/OrderView.java`
- `ui/CustomerView.java`

Miten vaatimus täyttyy:

- Asiakkaalla voi olla monta tilausta.
- Relaatio on `Customer`-luokassa `@OneToMany(mappedBy = "customer")`.
- Relaatio on `CustomerOrder`-luokassa `@ManyToOne(optional = false)`.
- Relaatio näkyy `CustomerView`-gridissä sarakkeessa `1:N Orders`.
- Tilauksille on oma CRUD-näkymä `OrderView`.

Validoitavia kenttiä:

- `orderNumber`: `@NotBlank`, `@Size`
- `title`: `@NotBlank`, `@Size`
- `totalAmount`: `@NotNull`, `@DecimalMin`
- `orderedAt`: `@NotNull`, `@PastOrPresent`
- `deliveryDate`: `@NotNull`, `@FutureOrPresent`
- `status`: `@NotBlank`, `@Size`

### 1.4 Neljäs entiteetti ja M:N-relaatio: Tag

Toteutettu entiteetti `Tag`.

Tiedostot:

- `domain/Tag.java`
- `repository/TagRepository.java`
- `ui/TagView.java`
- `ui/CustomerView.java`

Miten vaatimus täyttyy:

- Asiakkaalla voi olla monta tagia ja tagilla voi olla monta asiakasta.
- M:N-relaatio on `Customer`-luokassa `@ManyToMany(mappedBy = "customers")`.
- M:N-relaatio on `Tag`-luokassa `@ManyToMany` ja `@JoinTable(name = "customer_tag")`.
- Relaatio näkyy `CustomerView`-gridissä sarakkeessa `M:N Tags`.
- Relaatio näkyy myös `TagView`-gridissä sarakkeessa `M:N Customers`.
- Tageille on oma CRUD-näkymä `TagView`.

Validoitavia kenttiä:

- `name`: `@NotBlank`, `@Size`
- `color`: `@Pattern`, `@NotBlank`
- `description`: `@NotBlank`, `@Size`
- `priority`: `@NotNull`, `@Min`, `@Max`
- `createdOn`: `@NotNull`, `@PastOrPresent`
- `active`: `@NotNull`

## 2. Suodattaminen Criteria API:lla

Hakutoiminto on toteutettu näkymässä `SearchView` ja palvelussa `AdvancedSearchService`.

Tiedostot:

- `service/AdvancedSearchService.java`
- `service/SearchCriteria.java`
- `ui/SearchView.java`

### 2.1 Dynaaminen CriteriaQuery

`AdvancedSearchService.search(...)` muodostaa `CriteriaBuilder`- ja `CriteriaQuery<Customer>` -haun. Predikaatteja lisätään vain, jos käyttäjä on syöttänyt hakuehtoja.

Tämä näkyy koodissa useina ehtoina:

- `if (hasText(filter.getKeyword()))`
- `if (hasText(filter.getStatus()))`
- `if (filter.getRegisteredFrom() != null)`
- `if (filter.getRegisteredTo() != null)`
- `if (hasText(filter.getCity()))`
- `if (hasText(filter.getTagName()))`
- `if (filter.getMinOrderTotal() != null)`

### 2.2 Suodatus vähintään kolmen kentän perusteella

`SearchView` sisältää useita hakukenttiä:

- `Name or email`
- `Status`
- `Profile city`
- `Tag`
- `Registered from`
- `Registered to`
- `Min order total`

Vaatimus täyttyy, koska suodatus toimii useamman kuin kolmen kentän perusteella.

### 2.3 Osittainen tekstihaku LIKE

Osittainen tekstihaku on toteutettu `LIKE`-ehdoilla:

- asiakkaan etunimi
- asiakkaan sukunimi
- asiakkaan sähköposti
- profiilin kaupunki
- tagin nimi

Esimerkki: käyttäjä voi hakea sanalla `ann`, jolloin haku löytää asiakkaan `Anna`.

### 2.4 Päivämäärävälihaku

Päivämäärävälihaku on toteutettu kentillä:

- `Registered from`
- `Registered to`

Criteria API käyttää ehtoja:

- `greaterThanOrEqualTo(customer.get("registeredAt"), ...)`
- `lessThanOrEqualTo(customer.get("registeredAt"), ...)`

### 2.5 JOIN relaatioon liittyvään entiteettiin

Haku tekee JOIN-operaatioita:

- `customer.join("profile", JoinType.LEFT)`
- `customer.join("orders", JoinType.LEFT)`
- `customer.join("tags", JoinType.LEFT)`

Näillä toteutetaan haku relaatiotietojen perusteella.

### 2.6 Relaatioentiteetin ominaisuuden perusteella suodatus

Toteutettu esimerkit:

- Haku profiilin kaupungin perusteella: `profile.get("city")`
- Haku tagin nimen perusteella: `tags.get("name")`
- Haku tilauksen summan perusteella: `orders.get("totalAmount")`

### 2.7 Monimutkainen haku: (X OR Y) AND Z

Monimutkainen haku on toteutettu rakenteella:

```text
(firstName LIKE keyword OR lastName LIKE keyword OR email LIKE keyword) AND status
```

Tämä täyttää vaatimuksen `(X OR Y) AND Z`. Käytännössä käyttäjä voi syöttää hakusanan ja statuksen samaan aikaan.

## 3. Tyylit ja ulkoasu

### 3.1 Globaalit tyylit

Globaalit tyylit on toteutettu tiedostossa:

- `frontend/themes/studyhub/styles.css`

Miten vaatimus täyttyy:

- Sovelluksen perusfontti vaihdetaan muuttujalla `--lumo-font-family`.
- Oma väripaletti on määritelty Lumo CSS -muuttujilla.
- Komponenttien pyöristystä muutetaan muuttujilla `--lumo-border-radius-*`.
- Painikkeiden syvyyttä muutetaan `box-shadow`-tyylillä.
- Tekstikenttien ulkoasua muutetaan `vaadin-text-field::part(input-field)` -määrityksillä.

### 3.2 addClassName

`addClassName` ja `addClassNames` ovat käytössä useissa näkymissä.

Esimerkkejä:

- `CustomerView`: `addClassName("customer-view")`
- `HomeView`: `card.addClassNames(...)`
- `MainLayout`: `bar.addClassName("app-header")`

### 3.3 getStyle().set()

`getStyle().set()` on käytössä esimerkiksi:

- `MainLayout`: otsikon fonttikoko ja margin
- `SearchView`: hakupainikkeen minimileveys
- `CustomerView`: painikkeen letter spacing

### 3.4 addThemeVariants / addThemeName

Vaadin-komponenttien theme variantteja käytetään esimerkiksi:

- `CustomerView`: `ButtonVariant.LUMO_PRIMARY`, `ButtonVariant.LUMO_ERROR`
- `ProfileView`: `ButtonVariant.LUMO_PRIMARY`, `ButtonVariant.LUMO_ERROR`
- `OrderView`: `ButtonVariant.LUMO_PRIMARY`, `ButtonVariant.LUMO_ERROR`
- `TagView`: `ButtonVariant.LUMO_PRIMARY`, `ButtonVariant.LUMO_ERROR`

### 3.5 Näkymäkohtainen CSS

Näkymäkohtainen CSS on tiedostossa:

- `frontend/views/customer-view.css`

Se tuodaan vain `CustomerView`-näkymään annotaatiolla:

- `@CssImport("./views/customer-view.css")`

CSS vaikuttaa useampaan Vaadin-komponenttiin samassa näkymässä:

- `vaadin-grid`
- `vaadin-text-field`
- `vaadin-email-field`
- `vaadin-combo-box`
- `.toolbar`

### 3.6 Lumo Utility -luokat

Lumo utility -luokkia käytetään `HomeView`-näkymässä.

Käytettyjä luokkia:

- `bg-contrast-5` eli background
- `text-primary` eli text color
- `p-l` eli padding
- `shadow-m` eli box shadow
- `rounded-m` eli border radius
- `w-full` eli width
- `m-m` eli margin
- `flex` eli display

Vaatimus pyysi viisi luokkaa, ja tässä käytetään enemmän kuin viisi.

### 3.7 Hover, focus ja transition

CSS-luokka `.interactive-card` on toteutettu tiedostossa:

- `frontend/themes/studyhub/styles.css`

Siinä on:

- `transition`
- `:hover`
- `:focus-within`

Kortti suurenee hover-tilassa ja saa focus-tilassa outline-korostuksen.

## 4. Ulkoasu ja rakenne SPA

### 4.1 SPA-rakenne ja MainLayout

Pääasettelu on toteutettu luokassa:

- `ui/MainLayout.java`

`MainLayout` perii Vaadinin `AppLayout`-luokan.

Sisältönäkymät käyttävät rakennetta:

```java
@Route(value = "...", layout = MainLayout.class)
```

Esimerkkejä:

- `HomeView`
- `CustomerView`
- `ProfileView`
- `OrderView`
- `TagView`
- `SearchView`
- `HistoryView`
- `AccountView`
- `AdminView`

### 4.2 Vähintään kolme erityyppistä näkymää

Sovelluksessa on useita erilaisia näkymiä:

- `HomeView`: etusivu, jossa on korttimainen sisältö, kielenvaihto ja Server Push -teksti.
- `CustomerView`: CRUD-näkymä gridillä ja dialogilomakkeella.
- `SearchView`: edistynyt hakunäkymä useilla hakukentillä.
- `DataToolsView`: tiedoston lataus, CSV-tuonti ja CSV-vienti.
- `HistoryView`: historiatietojen aikajanan/listanäkymä.
- `AdminView`: admin-sivu ja Quill-editori.

Vaatimus kolmesta eri näkymästä täyttyy.

### 4.3 Header

Header on toteutettu `MainLayout`-luokassa.

Header sisältää:

- sovelluksen nimen `harjoitustyö`
- kirjautuneen käyttäjän tunnistetiedon
- logout-painikkeen
- `DrawerToggle`-komponentin

### 4.4 Navigointipalkki

Navigointipalkki on toteutettu `MainLayout`-luokassa.

Navigaatiossa on linkit esimerkiksi:

- Home
- Customers
- Profiles
- Orders
- Tags
- Search
- Files & CSV
- History
- Account
- Admin

Jokaisella linkillä on oma Vaadin-ikoni, esimerkiksi `VaadinIcon.HOME`, `VaadinIcon.USERS`, `VaadinIcon.CART` ja `VaadinIcon.SEARCH`.

Aktiivinen sivu korostuu `RouterLink`-linkissä `setHighlightCondition(HighlightConditions.sameLocation())` ja CSS-säännöllä `.nav-link[highlight]`.

### 4.5 Footer

Footer on toteutettu `MainLayout`-luokassa.

Footer sisältää:

- tekijän nimen `Pryadko Maksym`
- copyright-tekstin `© 2026 harjoitustyö`
- linkin Vaadinin sivulle

Footer on drawerin alaosassa ja erotettu muusta sisällöstä CSS-tyyleillä.

## 5. Autentikointi ja tietoturva

### 5.1 Spring Security + Vaadin

Tietoturva on toteutettu luokassa:

- `security/SecurityConfig.java`

Luokka perii `VaadinWebSecurity`-luokan ja määrittää Vaadin-kirjautumisnäkymän:

- `setLoginView(http, LoginView.class)`

### 5.2 Käyttäjäentiteetti ja roolit

Oma käyttäjäentiteetti on:

- `domain/AppUser.java`

Käyttäjän roolit tallennetaan `roles`-kenttään.

Käytössä olevat roolit:

- `ADMIN`
- `SUPER`
- `USER`

### 5.3 Hashattu salasana

Salasanaa ei tallenneta selväkielisenä.

Toteutus:

- `AppUser` sisältää kentän `passwordHash`.
- `SecurityConfig` määrittää `BCryptPasswordEncoder`.
- `UserService.register(...)` tallentaa salasanan komennolla `passwordEncoder.encode(password)`.
- `DataInitializer` luo testikäyttäjät BCrypt-hashatuilla salasanoilla.

### 5.4 Manuaaliset testikäyttäjät

Luokka `DataInitializer` luo käyttäjät:

- Admin: `admin` / `admin123`
- User: `user` / `user123`
- Super: `super` / `super123`

### 5.5 Sivujen näkyvyys roolien mukaan

Kaikki näkevät päänäkymän:

- `HomeView` käyttää `@AnonymousAllowed`.

Kirjautuneet käyttäjät näkevät useita sivuja:

- `CustomerView` käyttää `@PermitAll`.
- `SearchView` käyttää `@PermitAll`.
- `DataToolsView` käyttää `@PermitAll`.
- `HistoryView` käyttää `@PermitAll`.
- `AccountView` käyttää `@PermitAll`.

Roolirajatut sivut:

- `ProfileView`: `@RolesAllowed({"SUPER", "ADMIN"})`
- `OrderView`: `@RolesAllowed({"USER", "SUPER"})`
- `AdminView`: `@RolesAllowed("ADMIN")`

### 5.6 Rekisteröitymissivu

Rekisteröityminen on toteutettu:

- `ui/RegisterView.java`
- `service/UserService.java`

Uusi käyttäjä saa oletuksena roolin `USER`.

### 5.7 Kustomoitu virheviesti käyttöoikeuden puuttuessa

Kustomoitu virhesivu on toteutettu:

- `ui/AccessDeniedExceptionHandler.java`

Jos käyttäjällä ei ole oikeuksia sivulle, näytetään oma viesti:

```text
Sinulla ei ole oikeuksia tälle sivulle...
```

### 5.8 Oman kuvan lisäämismahdollisuus

Oman kuvan lataus on toteutettu:

- `ui/AccountView.java`
- `service/UserService.java`
- `config/WebConfig.java`

Käyttäjä voi ladata profiilikuvan, joka tallennetaan `uploads`-hakemistoon ja näytetään `/uploads/...`-polun kautta.

### 5.9 Gmail/Google- ja GitHub-autentikointi

OAuth2-tuki on lisätty:

- `pom.xml`: dependency `spring-boot-starter-oauth2-client`
- `application.yml`: Google- ja GitHub-client-asetukset
- `LoginView`: painikkeet `Login with Gmail / Google` ja `Login with GitHub`
- `SecurityConfig`: `oauth2Login(oauth -> oauth.loginPage("/login"))`

OAuth toimii, kun oikeat client id ja secret -arvot annetaan ympäristömuuttujina.

## 6. Muut toiminnallisuudet

### 6.1 GitHub-julkaisu

Työ voidaan julkaista GitHubiin komennoilla:

```bash
git init
git add .
git commit -m "Complete Vaadin harjoitustyo"
git branch -M main
git remote add origin <github-repository-url>
git push -u origin main
```

Palautukseen lisätään tämän raportin alkuun GitHub-linkki.

### 6.2 Vaadin Server Push

Server Push on toteutettu:

- `StudyHubApplication.java`: annotaatio `@Push`
- `HomeView.java`: taustasäie päivittää tekstin `ui.access(...)`-kutsulla

Käyttäjä näkee etusivulla tekstin, joka muuttuu noin 1,5 sekunnin jälkeen ilman sivun uudelleenlatausta.

### 6.3 Lokalisointi vähintään yhdellä sivulla

Lokalisointi on toteutettu etusivulla:

- `ui/HomeView.java`
- `src/main/resources/messages_fi.properties`
- `src/main/resources/messages_en.properties`

Etusivulla on FI/EN-painikkeet, joilla tekstit vaihtuvat suomen ja englannin välillä.

### 6.4 Docker-image

Docker-image on määritelty tiedostossa:

- `Dockerfile`

Dockerfile rakentaa sovelluksen Maven-kuvalla ja ajaa sen Java 21 -runtime-kuvalla.

### 6.5 docker-compose

Docker Compose on määritelty tiedostossa:

- `docker-compose.yml`

Compose käynnistää:

- PostgreSQL-tietokannan
- MailHog-sähköpostipalvelimen
- Vaadin/Spring Boot -sovelluksen

### 6.6 Sähköpostin lähetys ylläpitokäyttäjälle uudesta käyttäjästä

Sähköpostilähetys on toteutettu:

- `service/MailService.java`
- `service/UserService.java`

Kun uusi käyttäjä rekisteröityy `RegisterView`-näkymässä, `UserService.register(...)` kutsuu `mailService.notifyAdminAboutNewUser(...)`.

### 6.7 Salasanan vaihto sähköpostin avulla

Salasanan palautus on toteutettu:

- `ui/PasswordResetView.java`
- `service/UserService.java`
- `service/MailService.java`

Käyttäjä syöttää sähköpostinsa, saa reset-tokenin sähköpostilla ja voi vaihtaa salasanan tokenin avulla.

### 6.8 Tiedoston lataus ja tallennus

Tiedoston lataus on toteutettu:

- `ui/DataToolsView.java`

Tiedostot tallennetaan `uploads`-hakemistoon.

Lisäksi profiilikuvan lataus on toteutettu:

- `ui/AccountView.java`

### 6.9 CSV-datan tuonti ja vienti

CSV-tuonti ja -vienti on toteutettu:

- `ui/DataToolsView.java`

CSV-vienti:

- `Export customers CSV` luo asiakkaista CSV-tiedoston.

CSV-tuonti:

- CSV-tiedosto voidaan ladata sisään.
- Sarakkeet: `firstName,lastName,email,phone,status`.
- Tuonnissa luodaan uusia `Customer`-entiteettejä.

### 6.10 Spring Auditing

Spring Auditing on toteutettu:

- `StudyHubApplication.java`: `@EnableJpaAuditing`
- `StudyHubApplication.java`: `AuditorAware<String>`
- `domain/AuditableEntity.java`

Auditoitavat kentät:

- `createdAt`
- `updatedAt`
- `createdBy`
- `updatedBy`
- `version`

### 6.11 Historiatiedot entiteettien muutoksista

Historiatiedot on toteutettu:

- `domain/HistoryEvent.java`
- `repository/HistoryEventRepository.java`
- `service/HistoryService.java`

CRUD-näkymät kutsuvat `HistoryService`-palvelua luonti-, muokkaus- ja poistotapahtumissa.

Esimerkkejä:

- `history.created(...)`
- `history.updated(...)`
- `history.deleted(...)`

### 6.12 Historiatietojen näyttäminen käyttöliittymässä

Historiatiedot näytetään näkymässä:

- `ui/HistoryView.java`

Näkymässä on grid/lista, jossa näkyy:

- aika
- entiteetin nimi
- entiteetin id
- toiminto
- yhteenveto

### 6.13 Ulkoinen JavaScript-komponentti

Ulkoinen JavaScript-pohjainen komponentti on toteutettu:

- `ui/QuillEditor.java`
- `ui/AdminView.java`

`QuillEditor` lataa Quill.js-editorin CDN:stä:

- `@JavaScript("https://cdn.quilljs.com/1.3.7/quill.min.js")`
- `@StyleSheet("https://cdn.quilljs.com/1.3.7/quill.snow.css")`

Editor näkyy admin-sivulla.

## 7. Vaatimusten lukumääräinen tarkistus

Alla on laskettu selvästi toteutetut vaatimukset.

### Data, entiteetit ja CRUD

1. Ensimmäinen entiteetti `Customer`.
2. Toinen entiteetti `CustomerProfile`.
3. 1:1-relaatio `Customer` - `CustomerProfile`.
4. 1:1-relaatio näkyy UI:ssa.
5. Kolmas entiteetti `CustomerOrder`.
6. 1:N-relaatio `Customer` - `CustomerOrder`.
7. 1:N-relaatio näkyy UI:ssa.
8. Neljäs entiteetti `Tag`.
9. M:N-relaatio `Customer` - `Tag`.
10. M:N-relaatio näkyy UI:ssa.
11. Kaikilla neljällä entiteetillä on vähintään viisi validoitavaa kenttää.
12. Kaikilla entiteeteillä on repository.
13. Kaikilla entiteeteillä on listaussivu.
14. Kaikilla entiteeteillä on lisäyslomake.
15. Kaikilla entiteeteillä on muokkauslomake.
16. Kaikilla entiteeteillä on poisto.

### Criteria API -haku

17. Dynaaminen CriteriaQuery.
18. Predikaatit lisätään vain syötettyjen ehtojen mukaan.
19. Osittainen tekstihaku `LIKE`.
20. Päivämäärävälihaku.
21. Haku vähintään kolmen kentän perusteella.
22. JOIN relaatioentiteettiin.
23. Haku relaatioentiteetin ominaisuuden perusteella.
24. Monimutkainen `(X OR Y) AND Z` -haku.

### Tyylit

25. Globaalit tyylit.
26. Oma väripaletti.
27. Fontin muutos.
28. Komponenttien pyöristys/painikkeiden syvyys/tekstikenttien ulkoasu.
29. `addClassName` käytössä.
30. `getStyle().set()` käytössä.
31. `addThemeVariants` tai `addThemeName` käytössä.
32. Näkymäkohtainen CSS.
33. Lumo utility -luokkia vähintään viisi.
34. Hover-, focus- ja transition-tyylit.

### SPA ja layout

35. `MainLayout` perii `AppLayout`.
36. Header toteutettu.
37. Navigaatio toteutettu.
38. Footer toteutettu.
39. Route-rakenne käyttää `layout = MainLayout.class`.
40. Vähintään kolme erityyppistä näkymää.
41. Navigaatiossa on ikonit.
42. Aktiivinen navigointilinkki korostuu.

### Autentikointi ja tietoturva

43. Spring Security + Vaadin käytössä.
44. Oma käyttäjäentiteetti.
45. Roolit `ADMIN`, `SUPER`, `USER`.
46. Salasanat tallennetaan hashattuina.
47. Admin/user/super-testikäyttäjät luodaan.
48. Sivujen näkyvyys rajattu roolien mukaan.
49. Rekisteröitymissivu.
50. Kustomoitu käyttöoikeusvirhe.
51. Profiilikuvan lataus.
52. Google/Gmail OAuth2 -kirjautuminen konfiguroitu.
53. GitHub OAuth2 -kirjautuminen konfiguroitu.

### Muut toiminnallisuudet

54. Dockerfile.
55. docker-compose tietokannalla ja sovelluksella.
56. Vaadin Server Push.
57. Lokalisointi FI/EN.
58. Uuden käyttäjän sähköposti-ilmoitus ylläpitäjälle.
59. Salasanan vaihto sähköpostin avulla.
60. Tiedoston lataus ja tallennus.
61. CSV-tuonti.
62. CSV-vienti.
63. Spring Auditing.
64. Historiatiedot muutoksista.
65. Historiatietojen näyttäminen käyttöliittymässä.
66. Ulkoinen JavaScript-komponentti Quill.js.
67. GitHub Actions CI -tiedosto `.github/workflows/ci.yml`.

## 8. Arvosanatavoite

Tehtävänannon mukaan:

- Arvosana 1: vähintään 10 kohtaa
- Arvosana 2: vähintään 15 kohtaa
- Arvosana 3: vähintään 20 kohtaa
- Arvosana 4: vähintään 25 kohtaa
- Arvosana 5: vähintään 30 kohtaa

Tässä työssä raportin mukaan täyttyy vähintään 67 kohtaa. Lisäksi jokaisesta pääosiosta on toteutettu vähintään yksi kohta. Tämän perusteella työ täyttää arvosanan 5 vaatimustason.
