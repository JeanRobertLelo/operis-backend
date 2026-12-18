# Docker et PostgreSQL dans Operis

## Obtenir l’image ou démarrer la pile

Depuis la racine du projet, dans Ubuntu WSL, utiliser `cd /mnt/c/jeanrobertworkspace/operis-backend`. Depuis PowerShell, si Docker est installé uniquement dans Ubuntu, préfixer les commandes Docker avec `wsl.exe -d Ubuntu-22.04 -- `.

| Commande | Effet |
|---|---|
| `docker build -t operis-hub .` | Construit l’image locale `operis-hub:latest` avec le Dockerfile. Aucun service ne démarre. |
| `docker compose build operis-app` | Construit la même image avec le contexte et le nom indiqués dans Compose. |
| `docker compose up --build` | Construit l’application, prépare le réseau et les volumes, crée ou recrée les conteneurs nécessaires et démarre PostgreSQL, l’API et pgAdmin. Les journaux restent attachés au terminal. Ctrl+C arrête les services. |
| `docker compose up -d --build` | Démarre la même pile en arrière-plan. Consulter ensuite `docker compose ps` et `docker compose logs -f operis-app`. |

**La commande `docker build -t operis-hub -d .` est invalide.** Le drapeau `-d` détache un processus avec `compose up` ou `docker run`. La construction se termine dès que l’image est prête. L’option `-t` attribue un nom et éventuellement une version, par exemple `operis-hub:1.0.0`. Le point désigne le répertoire envoyé au moteur de construction. Le fichier `.dockerignore` limite les fichiers du projet au POM et aux sources.

Vérifier l’image avec `docker image ls operis-hub`. Pour obtenir un fichier transportable, exécuter `docker image save -o operis-hub.tar operis-hub:latest`. Sur une autre machine, utiliser `docker image load -i operis-hub.tar`. L’archive exclut les données PostgreSQL et les autres services. Pour arrêter la pile en conservant les volumes nommés, utiliser `docker compose down`. L’option `-v` supprimerait ces volumes et leurs données.

## Pourquoi retirer Zonky et DatabaseConfiguration ?

La bibliothèque `io.zonky.test:embedded-postgres` lançait un processus PostgreSQL depuis Java. Les artefacts `io.zonky.test.postgres` contenaient les exécutables natifs. Le bloc dependencyManagement fixait leurs versions. DatabaseConfiguration démarrait ce serveur sur un port libre, choisissait un répertoire temporaire ou persistant et créait un DataSource HikariCP.

Désormais, Compose gère PostgreSQL. Spring Boot configure HikariCP depuis `spring.datasource`, le pilote JDBC établit la connexion et Flyway applique les migrations avant la validation Hibernate. Les anciennes données de `data/postgres` ne sont ni supprimées ni importées automatiquement. Utiliser une sauvegarde et une restauration PostgreSQL si elles sont nécessaires.

## Connexions locales et tests

- Pour lancer Java depuis IntelliJ, démarrer `docker compose up -d --wait postgres`. Le profil local utilise `localhost:5436/operisDb`. Swagger est sur http://localhost:8083/swagger-ui.html.
- Dans Compose, l’API utilise `postgres:5432/operisDb`. Swagger est sur http://localhost:8084/swagger-ui.html. Le nom de service est résolu sur le réseau par défaut créé par Compose. Dans un conteneur, localhost désigne ce même conteneur.
- Ouvrir http://localhost:5506 avec `admin@operis.fr` et `operis`. Enregistrer dans pgAdmin un serveur nommé Operis avec hôte `postgres`, port `5432`, base `operisDb`, utilisateur et mot de passe `operis`. Les identifiants et la clé JWT locale sont réservés au développement. Les variables POSTGRES_* initialisent uniquement un répertoire de données vide.
- Avant `mvn clean verify`, exécuter `docker compose up -d --wait postgres-test`. Cibler explicitement ce service active son profil. Les tests utilisent `localhost:5437/operis_test`. Le schéma http_tests isole les écritures des tests HTTP des exemples MockMvc dans public. Arrêter ensuite avec `docker compose stop postgres-test`. Les données temporaires disparaissent à l’arrêt. Le profil Compose test et le profil Spring test sont indépendants.
- Le build Docker seul ne valide pas les tests et ne génère pas le HTML. Voir [rest-doc.md](rest-doc.md).

## Lecture ligne par ligne

Les lignes vides séparent les blocs. L’indentation YAML rattache chaque propriété à son parent. Un tiret introduit un élément de liste.


### Dockerfile

| Ligne | Instruction | Explication |
|---|---|---|
| 1 | `FROM maven:3.9-eclipse-temurin-21 AS build` | Ouvre une étape appelée build avec Maven 3.9 et le JDK Temurin 21. |
| 2 | `WORKDIR /app` | Crée et sélectionne /app comme répertoire courant. |
| 3 | `COPY pom.xml .` | Copie le descripteur Maven dans /app. |
| 4 | `COPY src ./src` | Copie les sources et ressources sous /app/src. |
| 5 | `RUN mvn -B -Dmaven.test.skip=true -Dasciidoctor.skip=true package` | Exécute Maven en mode non interactif. Les tests et Asciidoctor sont désactivés pour produire target/operis.jar sans base pendant la construction. |
| 7 | `FROM eclipse-temurin:21-jre` | Démarre une image finale avec le runtime Java 21, sans Maven. |
| 8 | `WORKDIR /app` | Sélectionne /app dans cette nouvelle étape. |
| 9 | `COPY --from=build /app/target/operis.jar app.jar` | Récupère uniquement le JAR de l’étape build et le renomme app.jar. finalName dans le POM fixe son nom initial. |
| 10 | `USER 10001` | Exécute Java avec un identifiant utilisateur non privilégié. |
| 11 | `EXPOSE 8083` | Indique le port HTTP interne. Sa publication dépend de Compose. |
| 12 | `ENTRYPOINT ["java", "-jar", "app.jar"]` | Démarre directement Java avec le JAR et permet au processus de recevoir les signaux Docker. |

### docker-compose.yml

| Ligne | Instruction | Explication |
|---|---|---|
| 1 | `services:` | Déclare les services de la pile. |
| 2 | `operis-app:` | Nomme le service Spring Boot. |
| 3 | `build: .` | Utilise le répertoire du projet comme contexte de construction. |
| 4 | `image: operis-hub:latest` | Attribue ce nom et ce tag à l’image produite. |
| 5 | `ports:` | Liste les ports publiés par l’API. |
| 6 | `- "127.0.0.1:8084:8083"` | Relie le port local 8084 au port 8083 du conteneur. |
| 7 | `environment:` | Déclare les variables du processus Java. |
| 8 | `SERVER_ADDRESS: 0.0.0.0` | Écoute sur les interfaces du conteneur pour accepter le trafic transféré par Docker. |
| 9 | `SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/operisDb` | Remplace l’URL locale de Spring par celle du serveur sur le réseau Compose. |
| 10 | `depends_on:` | Déclare une dépendance de démarrage. |
| 11 | `postgres:` | Sélectionne la base applicative. |
| 12 | `condition: service_healthy` | Attend un contrôle de disponibilité réussi avant de lancer Java. |
| 14 | `postgres:` | Nomme le serveur applicatif et fournit son nom DNS interne. |
| 15 | `image: postgres:18-alpine` | Utilise PostgreSQL 18 sur Alpine. |
| 16 | `ports:` | Liste les ports publiés par PostgreSQL. |
| 17 | `- "127.0.0.1:5436:5432"` | Relie le port local 5436 au port interne 5432. |
| 18 | `environment:` | Paramètre l’initialisation de PostgreSQL. |
| 19 | `POSTGRES_USER: operis` | Crée le rôle administrateur local operis. |
| 20 | `POSTGRES_PASSWORD: operis` | Définit son mot de passe de démonstration. |
| 21 | `POSTGRES_DB: operisDb` | Crée la base operisDb au premier démarrage. |
| 22 | `volumes:` | Liste les montages persistants. |
| 23 | `- operis_postgresql_data:/var/lib/postgresql` | Monte le volume au répertoire parent utilisé par PostgreSQL 18 pour son stockage versionné. |
| 24 | `healthcheck:` | Définit le contrôle de disponibilité. |
| 25 | `test: ["CMD", "pg_isready", "-h", "127.0.0.1", "-U", "operis", "-d", "operisDb"]` | Exécute pg_isready en TCP dans le conteneur avec le rôle et la base indiqués. Ce contrôle vérifie que le serveur accepte des connexions. |
| 26 | `interval: 5s` | Espace les vérifications de cinq secondes. |
| 27 | `timeout: 3s` | Limite chaque tentative à trois secondes. |
| 28 | `retries: 20` | Déclare le service en échec après vingt échecs consécutifs. |
| 30 | `postgres-test:` | Isole les données des tests dans un autre serveur. |
| 31 | `image: postgres:18-alpine` | Utilise la même version majeure que la base locale. |
| 32 | `profiles: ["test"]` | Exclut ce service du démarrage normal, sauf ciblage explicite ou activation du profil test. |
| 33 | `ports:` | Liste les ports de test. |
| 34 | `- "127.0.0.1:5437:5432"` | Expose la base de test uniquement sur le port local 5437. |
| 35 | `environment:` | Définit les paramètres de la base temporaire. |
| 36 | `POSTGRES_PASSWORD: operis_test` | Définit le mot de passe du rôle par défaut postgres. |
| 37 | `POSTGRES_DB: operis_test` | Crée la base operis_test. |
| 38 | `tmpfs:` | Demande un stockage temporaire en mémoire. |
| 39 | `- /var/lib/postgresql` | Monte le stockage sur le répertoire PostgreSQL. Son contenu disparaît à l’arrêt. |
| 40 | `healthcheck:` | Configure la vérification du serveur de test. |
| 41 | `test: ["CMD", "pg_isready", "-h", "127.0.0.1", "-U", "postgres", "-d", "operis_test"]` | Interroge le serveur de test en TCP avec pg_isready. |
| 42 | `interval: 5s` | Attend cinq secondes entre les contrôles. |
| 43 | `timeout: 3s` | Limite une tentative à trois secondes. |
| 44 | `retries: 20` | Tolère vingt échecs consécutifs avant de signaler un état dégradé. |
| 46 | `pgadmin:` | Nomme le service d’administration graphique. |
| 47 | `image: dpage/pgadmin4:9` | Sélectionne l’image de pgAdmin. |
| 48 | `ports:` | Déclare son accès HTTP. |
| 49 | `- "127.0.0.1:5506:80"` | Relie le port local 5506 au port HTTP 80 du conteneur. |
| 50 | `environment:` | Définit les paramètres du compte web initial. |
| 51 | `PGADMIN_DEFAULT_EMAIL: admin@operis.fr` | Fournit l’adresse de connexion à pgAdmin. |
| 52 | `PGADMIN_DEFAULT_PASSWORD: operis` | Définit le mot de passe du compte web, indépendant du rôle PostgreSQL. |
| 53 | `depends_on:` | Liste les dépendances de pgAdmin. |
| 54 | `postgres:` | Référence le serveur applicatif PostgreSQL. |
| 55 | `condition: service_healthy` | Attend que PostgreSQL accepte les connexions. |
| 56 | `volumes:` | Liste les montages de pgAdmin. |
| 57 | `- operis_pgadmin_data:/var/lib/pgadmin` | Conserve les paramètres et serveurs enregistrés dans le volume dédié. |
| 59 | `volumes:` | Déclare les volumes nommés du projet. |
| 60 | `operis_postgresql_data:` | Réserve le volume persistant de PostgreSQL. |
| 61 | `operis_pgadmin_data:` | Réserve le volume persistant de pgAdmin. |
