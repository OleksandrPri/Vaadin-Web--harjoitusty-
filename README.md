# harjoitustyö

Vaadin + Spring Boot -sovellus harjoitustyötä varten. Sovellus sisältää neljä CRUD-entiteettiä, relaatiot, Spring Security -kirjautumisen, Criteria API -haun, auditoinnin, historiatiedot, tiedostotoiminnot, CSV-tuonnin/viennin ja Docker-käynnistyksen.

## Kaynnistys

```bash
mvn spring-boot:run
```

Kirjautumistunnukset:

- `admin` / `admin123`
- `user` / `user123`
- `super` / `super123`

Docker:

```bash
docker compose up --build
```

OAuth2-kirjautuminen toimii, kun asetat ymparistomuuttujiin `GOOGLE_CLIENT_ID`, `GOOGLE_CLIENT_SECRET`, `GITHUB_CLIENT_ID` ja `GITHUB_CLIENT_SECRET`.
