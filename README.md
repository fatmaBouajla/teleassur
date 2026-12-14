# TeleAssur – Assurance auto connectée

Projet réalisé dans le cadre de la matière **Service Oriented Computing (SOC)** – 3e année ingénieur GINF – 2026/2027.

TeleAssur est une plateforme d'assurance automobile connectée qui automatise la prise en charge des accidents grâce à une architecture microservices et à l'intégration de quatre protocoles : **SOAP, REST, GraphQL et gRPC**.

## 1. Fonctionnement

Lorsqu'un boîtier télématique détecte un choc :

1. Vérification du contrat de l'assuré.
2. Déclaration automatique du sinistre si le contrat est actif.
3. Création du dossier de sinistre.
4. Envoi d'une dépanneuse si la garantie assistance est incluse.
5. Affichage des informations sur le tableau de bord du gestionnaire.

## 2. Architecture et services

| Service | Technologie / Protocole | Rôle |
|---|---|---|
| contrat-soap-service | SOAP | Gestion des contrats |
| sinistre-rest-service | REST | Gestion des sinistres et dépannages |
| dashboard-graphql-service | GraphQL | Tableau de bord des accidents |
| telematique-grpc-service | gRPC | Réception des mesures et détection des chocs |
| orchestrateur-service | SOAP, REST, GraphQL, gRPC | Coordination du workflow |
| auth-service | JWT | Authentification |
| api-gateway | Spring Cloud Gateway | Point d'entrée et sécurité |
| web-client | HTML, CSS, JavaScript | Interface utilisateur |
| postgres | PostgreSQL | Stockage des données |

## 3. Technologies utilisées

- **Backend :** Java 17, Spring Boot, Spring Cloud, JAX-WS.
- **Protocoles :** SOAP, REST, GraphQL, gRPC.
- **Base de données :** PostgreSQL 16.
- **Sécurité :** JWT.
- **Frontend :** HTML, CSS, JavaScript.
- **Conteneurisation :** Docker, Docker Compose.
- **Build :** Maven.

## 4. Lancement du projet

### Prérequis
- JDK 17
- Docker Desktop
- Git

### Installation

Cloner le dépôt :

```bash
git clone https://github.com/fatmaBouajla/teleassur.git
cd teleassur
```

Créer le fichier de configuration :

```powershell
copy .env.example .env
```

Compiler le projet :

```powershell
.\mvnw.cmd clean package -DskipTests
```

Démarrer les services :

```bash
docker compose up -d --build
```

## 5. Démonstration

Simuler un accident :

```bash
docker compose run --rm boitier-simulateur "123 TU 4567"
```

Accéder à l'application :

- **Interface web :** http://localhost:3000
- **API Gateway :** http://localhost:8888
- **Documentation SOAP (WSDL) :** http://localhost:8081/ws/contrats?wsdl
- **Documentation REST (Swagger) :** http://localhost:8082/swagger-ui.html
- **Interface GraphQL :** http://localhost:8083/graphiql

Compte de démonstration :

| Identifiant | Mot de passe | Rôle |
|---|---|---|
| gestionnaire | gestion2026 | GESTIONNAIRE |
| assure | assure2026 | ASSURE |

## 6. Structure du projet

```text
teleassur/
├── contrat-soap-service/
├── sinistre-rest-service/
├── dashboard-graphql-service/
├── telematique-proto/
├── telematique-grpc-service/
├── boitier-simulateur/
├── orchestrateur-service/
├── auth-service/
├── api-gateway/
├── web-client/
├── docker/
├── docs/
├── docker-compose.yml
└── pom.xml
```

## 7. Répartition du travail

| Étudiante | Contributions |
|---|---|
| Fatma Bouajla | Initialisation du projet, SOAP, gRPC, simulateur, orchestrateur, Docker et PostgreSQL |
| Mayssa Abdouli | REST, GraphQL, authentification JWT, API Gateway, client web et documentation |

---

**TeleAssur – Service Oriented Computing – 2026/2027**
