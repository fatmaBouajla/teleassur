# TeleAssur – Assurance auto connectée et assistance automatique en cas d'accident

Projet de la matière **Service Oriented Computing (SOC)** – 3e année ingénieur GINF – 2026-2027.

Plateforme de services interopérables qui combine **4 protocoles (SOAP, REST, GraphQL, gRPC)**, un **orchestrateur** qui pilote un processus métier (Partie A) et une **architecture microservices** avec API Gateway, authentification JWT, base PostgreSQL, client web et Docker (Partie B).

---

## 1. Le domaine

Une compagnie d'assurance équipe les véhicules de ses assurés d'un **boîtier télématique** (GPS + accéléromètre). Quand le boîtier détecte un **choc violent**, la plateforme :

1. vérifie automatiquement le **contrat** de l'assuré dans le système de l'assureur ;
2. **déclare le sinistre** si le contrat est actif ;
3. enregistre le sinistre et **envoie une dépanneuse** si le contrat comprend la garantie assistance ;
4. affiche une **fiche d'accident consolidée** au gestionnaire de sinistres.

Ce fonctionnement existe réellement : boîtiers de conduite connectée proposés par des assureurs comme Macif ou AXA, et système **eCall**, obligatoire sur les voitures neuves vendues dans l'Union européenne depuis 2018, qui appelle automatiquement les secours en cas d'accident grave.

Le sujet d'exemple de l'enseignante (hôpital connecté) suit la même logique, que nous avons transposée :
capteur IoT (gRPC) → vérification auprès d'un système certifié (SOAP) → action (REST) → tableau de bord consolidé (GraphQL).

## 2. Services, protocoles et ports

| Module | Protocole | Port | Rôle | Justification du protocole |
|---|---|---|---|---|
| `contrat-soap-service` | **SOAP** (JAX-WS) | 8081 | Contrats et déclarations officielles de l'assureur | Système institutionnel/legacy, échange entre organismes, contrat strict (WSDL/XSD), données typées et certifiées. REST n'impose pas de contrat formel. |
| `sinistre-rest-service` | **REST** (Spring Boot) | 8082 | Sinistres et dépannages (CRUD) | Ressources simples manipulées en CRUD par le client web. SOAP serait trop lourd ; GraphQL inutile puisque la forme des données ne varie pas. |
| `dashboard-graphql-service` | **GraphQL** | 8083 | Tableau de bord du gestionnaire | Une seule requête, uniquement les champs voulus, filtres dynamiques (pas d'over/under-fetching). En REST il faudrait plusieurs appels ou on recevrait trop de données. |
| `telematique-grpc-service` | **gRPC** | 9090 | Réception des mesures du boîtier, détection des chocs | Flux continu de mesures (streaming), faible latence (HTTP/2), format binaire compact (Protobuf), contrat `.proto`. En REST, il faudrait une requête HTTP par mesure, sans vrai streaming. |
| `telematique-proto` | – | – | Contrat `.proto` partagé (jar) | Évite de copier le `.proto` dans 3 modules. |
| `boitier-simulateur` | client gRPC | – | Simule un boîtier (10 mesures puis un choc) | – |
| `orchestrateur-service` | REST + clients SOAP/REST/GraphQL/gRPC | 8084 | **Partie A** : workflow de prise en charge | Centralise l'enchaînement des appels. |
| `auth-service` | REST | 8085 | Connexion, délivrance des jetons JWT | – |
| `api-gateway` | Spring Cloud Gateway | 8888 | Point d'entrée unique du client web, vérification JWT, CORS | – |
| `web-client` | HTML/CSS/JS + Nginx | 3000 | Interface du gestionnaire et de l'assuré | – |
| `postgres` | PostgreSQL 16 | 5432 | Bases `sinistres_db` (REST) et `dashboard_db` (GraphQL) | – |

### Pourquoi gRPC et SOAP ne sont pas appelés par le navigateur

- **gRPC** est un flux **machine-à-machine** (boîtier → serveur) en HTTP/2 binaire. Un navigateur ne sait pas faire de gRPC natif (il faudrait gRPC-Web et un proxy). Il ne passe donc **pas par la Gateway**, qui centralise les accès du **client web**.
- **SOAP** est un système **B2B** de l'assureur : c'est l'orchestrateur qui l'intègre. Pour l'onglet « Vérifier un contrat », le navigateur appelle `GET /api/orchestrateur/contrats/{immatriculation}` (JSON) et l'orchestrateur appelle SOAP.
- La route `/ws/**` de la Gateway sert uniquement à consulter le WSDL via le point d'entrée unique.

## 3. Architecture

```mermaid
flowchart LR
    B["boitier-simulateur"] -- "gRPC stream" --> T["telematique-grpc-service :9090"]
    T -- "gRPC stream d'alertes" --> O["orchestrateur-service :8084"]
    O -- "SOAP + jeton en en-tête" --> S["contrat-soap-service :8081"]
    O -- "REST (OpenFeign)" --> R["sinistre-rest-service :8082"]
    O -- GraphQL --> G["dashboard-graphql-service :8083"]
    N(("Navigateur")) --> W["web-client :3000"]
    N -- "fetch JSON + Bearer JWT" --> GW["api-gateway :8888"]
    GW -- "/auth/login" --> A["auth-service :8085"]
    GW --> R
    GW --> G
    GW --> O
    GW -. WSDL .-> S
    R --> P[("postgres :5432")]
    G --> P
```

Principes :

- **une base par service** : `sinistres_db` pour le REST, `dashboard_db` pour le GraphQL, dans le même serveur PostgreSQL (aucun service ne lit la base d'un autre) ;
- **configuration externalisée** : adresses `localhost` par défaut, remplacées par les noms des conteneurs dans Docker ; secrets et identifiants dans le fichier `.env` ;
- **un seul point d'entrée** pour le navigateur : la Gateway, qui vérifie le jeton JWT avant de transmettre la requête.

## 4. Le workflow (Partie A)

Pour chaque alerte d'accident reçue en streaming gRPC, l'orchestrateur exécute :

| Étape | Appel | Condition |
|---|---|---|
| 1 | SOAP `verifierContrat(immatriculation)` | toujours |
| 2 | SOAP `declarerSinistre(...)` | contrat `ACTIF` |
| 3 | REST `POST /api/sinistres` (couvert = true/false) | toujours |
| 4 | REST `POST /api/depannages` | contrat `ACTIF` **et** garantie assistance |
| 5 | GraphQL mutation `enregistrerFiche` | toujours |
| 6 | Ajout au journal en mémoire (`GET /api/orchestrateur/executions`) | toujours |

```mermaid
sequenceDiagram
    autonumber
    participant B as Boîtier
    participant T as Télématique (gRPC)
    participant O as Orchestrateur
    participant S as Contrats (SOAP)
    participant R as Sinistres (REST)
    participant G as Dashboard (GraphQL)
    O->>T: suivreAlertes (abonnement au démarrage)
    B->>T: envoyerMesures (stream de mesures)
    T-->>O: AlerteAccident (choc détecté)
    O->>S: verifierContrat
    alt contrat ACTIF
        O->>S: declarerSinistre
    end
    O->>R: POST /api/sinistres
    alt ACTIF et garantie assistance
        O->>R: POST /api/depannages
    end
    O->>G: mutation enregistrerFiche
    Note over O: exécution ajoutée au journal
```

| Immatriculation de test | Contrat | Résultat du workflow |
|---|---|---|
| `123 TU 4567` | TOUS_RISQUES, assistance, ACTIF | couvert, déclaration (100 %), dépanneuse envoyée |
| `200 TU 1234` | TIERS, assistance, ACTIF | couvert, déclaration (0 %), dépanneuse envoyée |
| `150 TU 9876` | TOUS_RISQUES, sans assistance, ACTIF | couvert, déclaration, pas de dépanneuse |
| `99 TU 5555` | TIERS, assistance, SUSPENDU | non couvert, ni déclaration ni dépanneuse |

Chaque étape est journalisée avec son résultat (`OK`, `IGNOREE`, `ERREUR` + message). Une erreur dans une étape n'arrête pas l'orchestrateur. Si le service gRPC n'est pas encore démarré ou si le flux se coupe, l'orchestrateur se réabonne toutes les 5 secondes.

## 5. Sécurité

| Où | Mécanisme |
|---|---|
| Client web → Gateway | `POST /auth/login` renvoie un **jeton JWT** signé HS256 (valable 2 h, claims `sub`, `role`, `iat`, `exp`). Le client l'envoie ensuite dans l'en-tête `Authorization: Bearer <jeton>`. |
| Gateway | Un filtre global (`JwtAuthFilter`) vérifie la signature et l'expiration du jeton puis le rôle : **401** sans jeton ou jeton invalide, **403** si le rôle n'a pas le droit. Restent libres : `/auth/**`, `/ws/**` (WSDL), `/actuator/**` et les requêtes `OPTIONS` (CORS). |
| Orchestrateur → SOAP | Le service SOAP exige un **jeton dans l'en-tête SOAP** (`<sec:jeton xmlns:sec="http://teleassur.tn/securite">`), sinon il répond par une **SOAP Fault**. L'orchestrateur l'ajoute automatiquement avec un handler JAX-WS. Le WSDL reste consultable sans jeton. |

Rôles :

| Rôle | Droits |
|---|---|
| `GESTIONNAIRE` | tout (tableau de bord, sinistres, dépannages, changement de statut, vérification de contrat) |
| `ASSURE` | lecture seule : `GET /api/sinistres/**` et `GET /api/orchestrateur/contrats/**` |

Comptes de démonstration (définis dans `.env`) :

| Utilisateur | Mot de passe | Rôle |
|---|---|---|
| `gestionnaire` | `gestion2026` | GESTIONNAIRE |
| `assure` | `assure2026` | ASSURE |

Les appels internes de l'orchestrateur vers les services REST et GraphQL passent par le réseau Docker, sans la Gateway et donc sans JWT : ces services ne sont pas destinés au navigateur. En production, seule la Gateway serait publiée ; ici les ports des services restent ouverts pour faciliter les tests.

## 6. Technologies et versions

| Élément | Version |
|---|---|
| Java | 17 |
| Spring Boot | 3.5.16 (Actuator pour `/actuator/health`) |
| Spring Cloud | 2025.0.3 (Gateway 4.3.5, OpenFeign 4.3.3) |
| JAX-WS RI (`jaxws-ri`, `jaxws-rt`, `jaxws-maven-plugin`) | 4.0.3 |
| gRPC / Protobuf | 1.53.0 / 3.22.0 (plugin `protoc-jar-maven-plugin` 3.11.4, `protoc-gen-grpc-java` 1.15.0) |
| jjwt (JWT) | 0.12.7 |
| PostgreSQL | 16 (image `postgres:16-alpine`) |
| springdoc-openapi | 2.8.17 |
| Maven (via Maven Wrapper) | 3.9.16 |
| Images Docker | `amazoncorretto:17`, `nginx:alpine`, `postgres:16-alpine` |

## 7. Prérequis

- Windows 10/11, **JDK 17** (`java -version`)
- **Docker Desktop** démarré (moteur WSL2)
- Ports libres : 3000, 5432, 8081, 8082, 8083, 8084, 8085, 8888, 9090 (**le port 8080 n'est pas utilisé**, il est réservé à Oracle sur nos machines)
- Maven n'est **pas** nécessaire : le Maven Wrapper (`mvnw.cmd`) le télécharge automatiquement.

## 8. Lancement (PowerShell, depuis la racine du projet)

Créer d'abord le fichier `.env` (secrets, identifiants ; il n'est pas versionné) :

```powershell
copy .env.example .env
```

Puis :

```powershell
.\mvnw.cmd clean package -DskipTests
docker compose up -d --build
```

Docker démarre les services dans l'ordre grâce aux contrôles de santé (`healthcheck`) : PostgreSQL, SOAP et authentification, puis REST et GraphQL, puis l'orchestrateur, puis la Gateway, enfin le client web. `docker compose ps` doit afficher `(healthy)` pour tous les services sauf `telematique-grpc-service` et `web-client`, qui n'ont pas de contrôle de santé.

Simuler un accident :

```powershell
docker compose run --rm boitier-simulateur "123 TU 4567"
```

Puis ouvrir http://localhost:3000, se connecter avec `gestionnaire` / `gestion2026` : la fiche d'accident et le journal du workflow apparaissent.

Arrêt : `docker compose down` (les données PostgreSQL survivent à un redémarrage des services mais sont effacées par `down`, aucun volume n'étant déclaré).

### Lancement sans Docker (NetBeans ou terminal)

Les services REST et GraphQL ont besoin de PostgreSQL. Démarrer uniquement la base dans Docker :

```powershell
docker compose up -d postgres
```

Puis ouvrir le projet parent dans NetBeans (File > Open Project > dossier `teleassur`) et lancer dans cet ordre les classes `main` : `SoapServer`, `SinistreRestApplication`, `DashboardGraphqlApplication`, `GrpcServer`, `AuthServiceApplication`, `OrchestrateurApplication`, `ApiGatewayApplication`, et enfin `BoitierSimulateur`. Les valeurs par défaut des fichiers de configuration pointent sur `localhost` et reprennent celles de `.env.example`.

Le client web doit être servi sur **http://localhost:3000** (seule origine autorisée par le CORS de la Gateway ; ouvrir `index.html` en double-cliquant ne marche pas). Le plus simple est de lancer uniquement son conteneur : `docker compose up -d --build --no-deps web-client`.

### Tester l'API avec un jeton

```powershell
$TOKEN = ('{"username":"gestionnaire","password":"gestion2026"}' | curl.exe -s -X POST http://localhost:8888/auth/login -H "Content-Type: application/json" --data-binary '@-' | ConvertFrom-Json).token
curl.exe http://localhost:8888/api/sinistres -H "Authorization: Bearer $TOKEN"
```

(Le corps JSON est envoyé par l'entrée standard, `--data-binary '@-'`, car PowerShell 5.1 retire les guillemets des arguments passés à `curl.exe`.)

## 9. URLs utiles

| Quoi | URL |
|---|---|
| Client web | http://localhost:3000 |
| API Gateway | http://localhost:8888 |
| Connexion (via Gateway) | `POST` http://localhost:8888/auth/login |
| WSDL (direct) | http://localhost:8081/ws/contrats?wsdl |
| WSDL (via Gateway) | http://localhost:8888/ws/contrats?wsdl |
| Swagger UI (REST) | http://localhost:8082/swagger-ui.html |
| OpenAPI JSON | http://localhost:8082/v3/api-docs |
| GraphiQL | http://localhost:8083/graphiql |
| Journal du workflow (jeton requis) | http://localhost:8888/api/orchestrateur/executions |
| Santé des services | http://localhost:8082/actuator/health (de même sur 8083, 8084, 8085, 8888) |

## 10. Documentation technique

| Protocole | Document |
|---|---|
| REST | [docs/api/openapi-sinistres.json](docs/api/openapi-sinistres.json) (export de `/v3/api-docs`) |
| SOAP | [docs/api/contrats.wsdl](docs/api/contrats.wsdl) + [docs/api/contrats.xsd](docs/api/contrats.xsd) |
| GraphQL | [docs/api/schema.graphqls](docs/api/schema.graphqls) (SDL) |
| gRPC | [docs/api/telematique.proto](docs/api/telematique.proto) |

## 11. Structure du dépôt

```
teleassur/
├── pom.xml                      # projet parent (liste des modules, versions)
├── mvnw, mvnw.cmd, .mvn/        # Maven Wrapper
├── docker-compose.yml
├── .env.example                 # modèle du fichier .env (secrets et comptes, non versionné)
├── docker/postgres/init.sql     # création des bases sinistres_db et dashboard_db
├── contrat-soap-service/        # SOAP  - JAX-WS, Endpoint.publish, handler de jeton
├── sinistre-rest-service/       # REST  - Spring Boot, JPA, PostgreSQL, Swagger
├── dashboard-graphql-service/   # GraphQL - Spring for GraphQL, JPA, PostgreSQL
├── telematique-proto/           # contrat .proto partagé
├── telematique-grpc-service/    # gRPC  - serveur
├── boitier-simulateur/          # gRPC  - client (simulateur de boîtier)
├── orchestrateur-service/       # Partie A - workflow
├── auth-service/                # connexion, jetons JWT
├── api-gateway/                 # Spring Cloud Gateway, filtre JWT
├── web-client/                  # HTML/CSS/JS + Nginx
└── docs/api/                    # contrats d'API : OpenAPI, WSDL/XSD, SDL, .proto
```

## 12. Répartition du binôme

| Étudiant | Parties |
|---|---|
| Fatma Bouajla | Initialisation du projet, service SOAP, service gRPC + contrat `.proto` + simulateur, orchestrateur (workflow), conteneurisation Docker et PostgreSQL |
| Mayssa Abdouli | Service REST, service GraphQL, service d'authentification JWT, API Gateway + client web, documentation |
