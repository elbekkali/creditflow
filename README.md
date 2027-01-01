# CréditFlow

Plateforme de crédit à la consommation : le client dépose une demande, un service de scoring
rend un avis motivé, et un conseiller décide des dossiers qui le nécessitent.

Projet personnel d'apprentissage, en cours de développement, réalisé pas à pas avec l'aide
d'un assistant IA. Toutes les données sont fictives.

![Détail d'un dossier à étudier](docs/detail.png)

## Le parcours d'une demande

1. Le client dépose sa demande par l'API. Elle est enregistrée dans PostgreSQL.
2. `demande-service` publie l'événement `demande-soumise` dans Kafka.
3. `scoring-service` calcule le taux d'endettement, consulte un FICP simulé et rend un avis motivé.
   Le dossier est conservé dans MongoDB, avec les règles appliquées ce jour-là.
4. L'avis revient par l'événement `scoring-termine`. La demande est acceptée, refusée ou à étudier.
5. Pour un dossier à étudier, le conseiller décide dans l'application Angular.
   Un refus exige un motif.

## Architecture

```mermaid
flowchart LR
    conseiller([Conseiller]) --> front[Front Angular]
    client([Client]) --> demande
    front --> demande[demande-service]
    front --> scoring[scoring-service]
    demande --> pg[(PostgreSQL)]
    scoring --> mongo[(MongoDB)]
    demande -->|demande-soumise| kafka{{Kafka}}
    kafka -->|demande-soumise| scoring
    scoring -->|scoring-termine| kafka
    kafka -->|scoring-termine| demande
```

Chaque service suit une architecture hexagonale :

| Couche | Contenu | Dépend de |
|---|---|---|
| `domain` | Règles du crédit, en Java pur | Rien |
| `application` | Cas d'usage et ports (interfaces) | `domain` |
| `infrastructure` | REST, Kafka, PostgreSQL, MongoDB | `application`, `domain`, Spring |

Ces règles sont vérifiées à chaque build par ArchUnit.

## Choix techniques

| Choix | Raison |
|---|---|
| Kafka entre les services | Si le scoring est arrêté, les demandes sont acceptées puis traitées à son retour |
| PostgreSQL pour les demandes | Données structurées, modifiées à chaque étape |
| MongoDB pour les dossiers de scoring | Documents écrits une fois, dont la structure évolue avec les critères |
| Flyway | Le schéma de la base est versionné avec le code |
| Testcontainers | Les tests utilisent de vrais PostgreSQL, MongoDB et Kafka |

**Technologies :** Java 25, Spring Boot 4.1, Angular 22, Kafka, PostgreSQL 17, MongoDB 8, Docker Compose.

## Lancer le projet

Il faut Java 25, Maven, Node 24 et Docker. Chaque application se lance dans son propre terminal.

```bash
docker compose up -d --wait
mvn spring-boot:run -pl demande-service     # http://localhost:8080/swagger-ui.html
mvn spring-boot:run -pl scoring-service     # http://localhost:8081
cd front-conseiller && npm ci && npm start  # http://localhost:4200
```

## Lancer les tests

```bash
mvn test                                         # services Java
cd front-conseiller && npm test -- --watch=false # écrans Angular
npx playwright install --with-deps chromium      # une seule fois
npm run e2e                                      # parcours complet, services démarrés
```

## Limites connues

- Aucune authentification pour le moment : elle est prévue avec Keycloak.
- Si Kafka tombe juste après l'enregistrement d'une demande, l'événement est perdu.
  Le pattern outbox est prévu pour corriger ce point.
- Le FICP est simulé, et les seuils d'endettement sont ceux du projet, pas ceux d'une banque.

## La suite

Service de contrat avec échéancier, pattern outbox, front client en React, authentification,
intégration continue, puis un batch COBOL pour le traitement des échéances.

## Ce que j'ai appris

- **L'utilité des tests :** mon premier calcul de mensualité prenait un taux de 5 % pour
  500 %. Le code compilait sans erreur, et c'est un test qui me l'a montré.
- **L'intérêt de Kafka :** j'ai arrêté le service de scoring et continué à déposer des
  demandes. Elles ont toutes été traitées à son redémarrage.
- **Ce que je veux approfondir :** la fiabilité des échanges entre services, en particulier
  le pattern outbox, pour ne perdre aucun événement si Kafka tombe en panne.
