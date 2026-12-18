# OPERIS — API REST de gestion de projets

API Java Spring Boot avec PostgreSQL sous Docker Compose. Voir [le guide Docker](docker-notion.md).

## 1. Prérequis et versions

| Élément | Version / choix |
|---|---|
| Java | 21 LTS (JDK complet, pas seulement JRE) |
| Maven | 3.9.x (validé avec 3.9.16) |
| Spring Boot | 4.2.0 |
| Spring Framework / Spring Web MVC | 7.1.0 |
| Spring Security | 7.2.0, JWT HS256 + BCrypt |
| Hibernate ORM | 7.4.15.Final |
| Hibernate Validator | 9.1.6.Final |
| PostgreSQL | 18 Alpine via Docker Compose |
| PostgreSQL JDBC | 42.7.14 |
| Flyway | 12.11.0 |
| springdoc-openapi | 3.3.0 |
| JUnit Jupiter / Mockito | 6.1.3 / 5.24.0 |

Utiliser Java 21 et Docker Compose v2.

[Spring Boot](https://spring.io/projects/spring-boot) · [Guide Docker](docker-notion.md)

## 2. Importation dans IntelliJ IDEA sous Windows 11

1. Extraire le ZIP dans un répertoire local accessible en écriture, par exemple `D:\\dev\\operis`.
2. IntelliJ → **File > Open**, sélectionner le dossier `operis` ou son `pom.xml`, puis **Open as Project**.
3. Dans **File > Project Structure > Project**, choisir un SDK **JDK 21**. Dans **Settings > Build, Execution, Deployment > Build Tools > Maven**, utiliser Maven intégré ou Maven 3.9.x ; choisir Java 21 également pour importer/exécuter Maven.
4. Recharger Maven et lancer `docker compose up -d --wait postgres` à la racine du projet. Garder le terminal Ubuntu WSL ouvert.
5. Ouvrir `src/main/java/fr/jrlelo/operis/OperisApplication.java`, clic droit → **Run 'OperisApplication.main()'**.
6. Le profil local utilise localhost:5436/operisDb. Flyway crée le schéma, puis Hibernate le valide.
7. Ouvrir **http://localhost:8083/swagger-ui.html**.

Autres commandes depuis le dossier contenant le POM :

```powershell
java -version
mvn -version
docker compose up -d --wait postgres postgres-test
mvn clean verify
mvn spring-boot:run
```

Ou :

```powershell
mvn clean package
java -jar target/operis.jar
```

Le volume PostgreSQL reste disponible après arrêt. Les tests utilisent le service temporaire postgres-test.

En cas de blocage des exécutables natifs sous Windows, vérifier les règles de sécurité de l'entreprise, l'antivirus et les droits en écriture du répertoire temporaire ; ne pas désactiver les protections de la machine. Le serveur HTTP peut utiliser un autre port via `--server.port=8081`.

## 3. Comptes de démonstration

Le profil local initialise les comptes et projets ci-dessous au premier lancement ; les mots de passe sont BCrypt-hachés par l'application.

| Compte | Mot de passe local | Rôle plateforme | Offre |
|---|---|---|---|
| admin@operis.test | AdminDemo2026! | ADMIN | PREMIUM |
| user@operis.test | UserDemo2026! | USER | FREE |
| peter@operis.test | PeterDemo2026! | USER | FREE |

Alice et Thomas partagent le projet **Refonte portail client**. Peter possède un projet privé. Dans le projet partagé, trois tâches ont été créées en janvier 2024 : une terminée, une en cours, une à faire. Les comptes de démo ne sont jamais créés avec le profil prod.

## 4. User stories et ordre d'implémentation

| ID | User story | Critères d'acceptation / endpoints |
|---|---|---|
| US01 | En tant que visiteur, je crée mon compte gratuit. | Email valide et unique (insensible à la casse), mot de passe >=6 caractères, BCrypt, profil vide et offre FREE créés transactionnellement. POST /api/auth/signup. |
| US02 | En tant qu'utilisateur, je m'authentifie. | Login/password valides → JWT Bearer 1h ; identifiants invalides → 401. POST /api/auth/login. |
| US03 | En tant qu'utilisateur, je mets à jour mon profil. | Nom/prénom obligatoires, date de naissance non future, email immuable. GET/PUT /api/me/profile. |
| US04 | En tant qu'utilisateur, je crée un projet. | Nom obligatoire, propriétaire = connecté, ajouté automatiquement comme membre ADMIN. POST /api/projects. |
| US05 | En tant que membre, je consulte mes projets. | Liste filtrée par appartenance et état d'archivage ; détail avec membres, tâches et avancement. GET /api/projects et /{projectId}. |
| US06 | En tant que membre, je modifie le projet. | PATCH indépendant nom/description ; propriétaire non modifiable ; refus si archivé. |
| US07 | En tant que membre, je gère la composition de l'équipe. | Ajout d'un compte existant par email, doublon refusé, rôle ADMIN de projet, propriétaire non retirable ; suppression avec désassignation préalable. |
| US08 | En tant que membre, je crée et consulte des tâches. | Titre requis, owner connecté, statut TODO, première entrée historique ; destinataire facultatif mais membre du projet. |
| US09 | En tant que membre, je modifie, assigne et supprime des tâches. | PATCH titre/description ; PUT assignment ; DELETE ; vérification d'appartenance et état du projet. |
| US10 | En tant que membre, je suis les tâches. | TODO, IN_PROGRESS, DONE ; chaque changement réel consigne statut, horodatage et auteur ; historique exhaustif des statuts. |
| US11 | En tant que propriétaire, j'archive un projet. | Uniquement si toutes les tâches sont DONE (ou aucune tâche) ; 403 si autre membre, 404 si absent, 409 sinon ; archivage logique et lecture seule. |
| US12 | En tant qu'utilisateur, je change d'offre. | FREE → PREMIUM → FREE (simulation locale) ; accès aux fonctionnalités selon l'offre actuelle. |
| US13 | En tant que membre Premium, j'exporte les tâches. | Statut, date début et date fin obligatoires ; CSV UTF-8 ; filtrage historique, identité dernière action et statut actuel ; 403 pour FREE. |
| US14 | En tant qu'administrateur plateforme, je liste les comptes. | GET /api/admin/accounts réservé à ROLE_ADMIN. |
| US15 | En tant que développeur, je teste toutes les API. | Swagger avec Bearer JWT, tests JUnit/Mockito, migrations PostgreSQL, données réutilisables. |

## 5. Architecture

```text
src/main/java/fr/jrlelo/operis/
  OperisApplication.java
  config/       PostgreSQL, SecurityFilterChain, JWT, OpenAPI
  controller/   Routes REST, validation HTTP
  dto/          Records requêtes/réponses (aucune entité directement exposée)
  entity/       Modèle JPA et comportement métier
  exception/    Erreurs métier et RestControllerAdvice
  mapper/       Conversion entités vers DTO
  repository/  Spring Data JPA et requêtes JPQL
  service/      Transactions, contrôle des droits et règles métier
src/main/resources/
  application.yml
  application-local.yml
  application-prod.yml
  db/migration/ V1 schema, V2 catalogue d'abonnements
src/test/       Tests unitaires et intégration HTTP + PostgreSQL réel
requests/       Scénario IntelliJ HTTP Client
```

```mermaid
flowchart LR
  A[Swagger / Client HTTP] --> B[Spring Security JWT]
  B --> C[Controller + validation]
  C --> D[Service transactionnel]
  D --> E[Repository JPA]
  E --> F[(PostgreSQL)]
  D --> G[Mapper DTO]
  G --> C
  H[Flyway] --> F
```

### Diagramme de classes (cardinalités)

```mermaid
classDiagram
  UserAccount "1" -- "1" UserProfile : profil
  UserAccount "1" -- "1" UserSubscription : abonnement
  Subscription "1" -- "0..*" UserSubscription : offre
  UserAccount "1" -- "0..*" Project : propriétaire
  UserAccount "1..*" -- "0..*" Project : membres
  Project "1" -- "0..*" Task : contient
  UserAccount "1" -- "0..*" Task : propriétaire
  UserAccount "0..1" -- "0..*" Task : assigné à
  UserAccount "1" -- "0..*" Task : dernière action
  Task "1" -- "1..*" TaskStatusHistory : historique
  UserAccount "1" -- "0..*" TaskStatusHistory : auteur
  class UserAccount {
    Long id
    String email
    String password
    Role role
    Instant createdAt
    Instant updatedAt
  }
  class UserProfile {
    Long id
    String firstName
    String lastName
    LocalDate birthDate
  }
  class Project {
    Long id
    String name
    String description
    boolean archived
  }
  class Task {
    Long id
    String title
    String description
    TaskStatus status
    Instant createdAt
    Instant updatedAt
  }
  class TaskStatusHistory {
    Long id
    TaskStatus status
    Instant createdAt
  }
  class Subscription {
    Plan id
    String name
    String description
  }
  class UserSubscription {
    Long id
    Instant updatedAt
  }
```

L'email du profil est lu depuis le compte (source unique), donc aucune duplication ni modification possible. Les références owner, assignee, actor sont de véritables relations JPA. L'identifiant de chaque entité autre que le catalogue est un BIGINT auto-incrémenté.

### Sécurité et droits

Le login vérifie le hash BCrypt (coût 12), puis émet un JWT signé, de durée 3600 secondes. Les credentials ne sont pas inclus dans le JWT ni dans les réponses. Le serveur valide signature, expiration et émetteur ; le contexte d'authentification fournit le login via `Principal.getName()`. Aucun champ owner/role n'est accepté lors de l'inscription ou de la création.

Il y a deux niveaux distincts :
- Rôle plateforme ADMIN/USER : ADMIN peut voir la liste des comptes ; il n'a pas d'accès global aux projets des autres.
- Rôle ADMIN du projet : tout membre d'un projet peut gérer ses tâches, son nom/description et ses membres. Le propriétaire seul peut l'archiver ; on ne peut pas le retirer.
- Offre FREE/PREMIUM : indépendante des rôles. Vérifiée en base au moment de l'export, même avec un JWT déjà délivré.

Les écritures dans un projet verrouillent pessimiste la même ligne projet (`SELECT ... FOR UPDATE`), limitant les courses entre archivage, création de tâches et gestion de membres. Les règles métier sont transactionnelles. L'API est stateless ; pas de session, pas de refresh token demandé. En profil local, la clé de développement est stable et publique. Utilisez une clé privée distincte via OPERIS_JWT_SECRET hors développement.

### Décisions métier complémentaires

- Statuts JSON : `TODO` = à faire, `IN_PROGRESS` = en cours, `DONE` = terminé. Toutes transitions autorisées, y compris réouverture ; répéter un statut ne crée pas de doublon.
- Les tâches sont créées TODO. Une modification du titre, de la description, de l'assignation ou du statut actualise la dernière action et son auteur. L'historique concerne les statuts, pas tous les champs.
- Le retrait de membre nécessite de désassigner toutes ses tâches (même terminées), afin de conserver l'invariant assignataire = membre. Il peut rester propriétaire historique d'une tâche.
- Suppression de tâche = suppression physique de la tâche et de son historique ; archivage de projet = conservation et lecture seule.
- PATCH nom/titre/description : champ absent ou null = inchangé ; description vide = effacement. Pour désassigner : PUT assignment avec `{"assignedTo":null}`.
- Les projets archivés apparaissent avec `?archived=true` et restent consultables/exportables par leurs membres.
- Export : une tâche figure une seule fois si elle a **atteint** le statut demandé pendant la période (interrogation historique), même si elle a changé de statut depuis. La colonne statut actuel montre son dernier état. Pour une période incluant la date de fin, la requête SQL utilise le lendemain à 00:00 UTC comme borne exclusive.
- Abonnement payant : le projet simule le changement d'offre dans le profil local/test, faute de fournisseur de paiement défini. En prod, activation Premium directe interdite ; il faudra un flux de paiement authentifié et vérifié avant de l'activer. Aucun paiement réel n'est initié.

## 6. API REST

Toutes les URL commencent par `http://localhost:8083`. Header pour sécurisées : `Authorization: Bearer <JWT>`.

| Méthode | URL | Statut nominal |
|---|---|---|
| POST | /api/auth/signup | 201 |
| POST | /api/auth/login | 200 |
| GET | /api/me | 200 |
| GET / PUT | /api/me/profile | 200 |
| GET / PUT | /api/me/subscription | 200 |
| GET | /api/admin/accounts | 200 |
| POST / GET | /api/projects | 201 / 200 |
| GET / PATCH / DELETE | /api/projects/{projectId} | 200 / 200 / 204 |
| POST | /api/projects/{projectId}/members | 201 |
| DELETE | /api/projects/{projectId}/members/{memberId} | 204 |
| POST / GET | /api/projects/{projectId}/tasks | 201 / 200 |
| GET / PATCH / DELETE | /api/projects/{projectId}/tasks/{taskId} | 200 / 200 / 204 |
| PUT | /api/projects/{projectId}/tasks/{taskId}/assignment | 200 |
| PUT | /api/projects/{projectId}/tasks/{taskId}/status | 200 |
| GET | /api/projects/{projectId}/tasks/{taskId}/history | 200 |
| GET | /api/projects/{projectId}/export/csv?status=DONE&startDate=2024-01-01&endDate=2024-01-31 | 200 text/csv |

Erreurs : 400 validation/paramètres, 401 connexion ou JWT, 403 droits/offre, 404 ressource, 409 conflit métier.
Exemple :

```json
{
  "timestamp": "2026-12-16T10:00:00Z",
  "status": 409,
  "code": "UNFINISHED_TASKS",
  "message": "Toutes les tâches doivent être terminées pour archiver le projet.",
  "path": "/api/projects/1",
  "errors": {}
}
```

## 7. Cinématique Swagger — du compte jusqu'à l'export CSV

Ouvrir Swagger : [http://localhost:8083/swagger-ui.html](http://localhost:8083/swagger-ui.html). Dans chaque opération, cliquer **Try it out**, renseigner les arguments et **Execute**. Copier les valeurs réelles `id` renvoyées (ne pas supposer que les identifiants sont 1, 2, etc.).

1. POST `/api/auth/signup` — créer un nouvel utilisateur (éviter le renouvellement du même email) :

   ```json
   {"email":"jean@operis.test","password":"OperisDemo2026!"}
   ```

2. POST `/api/auth/login` — mêmes identifiants. Copier `accessToken` uniquement, cliquer **Authorize**, coller le jeton sans le préfixe Bearer, valider.
3. PUT `/api/me/profile` :

   ```json
   {"firstName":"Jean","lastName":"Lelo","birthDate":"1990-05-14"}
   ```

4. POST `/api/projects` :

   ```json
   {"name":"Modernisation RH","description":"Migration progressive de l'architecture."}
   ```

   Noter projectId. GET du projet : Jean est propriétaire et membre ADMIN.

5. POST `/api/projects/{projectId}/members`, ajouter Thomas :

   ```json
   {"email":"user@operis.test"}
   ```

   Noter memberId de Thomas retourné dans `members`.

6. POST `/api/projects/{projectId}/tasks` — remplacer 2 par le véritable memberId :

   ```json
   {"title":"Cartographier le monolithe","description":"Identifier les modules RH","assignedTo":2}
   ```

   Noter taskId ; statut TODO ; historique de taille 1.

7. DELETE du projet → 409, car la tâche est inachevée.
8. PUT `/api/projects/{projectId}/tasks/{taskId}/status`, d'abord `{"status":"IN_PROGRESS"}`, puis `{"status":"DONE"}`. GET history → trois événements, auteurs et dates. GET du projet → totalTasks=1 et completedTasks=1.
9. GET export avec `status=DONE`, dates de début et fin = jour courant UTC → 403 (FREE).
10. PUT `/api/me/subscription` avec `{"plan":"PREMIUM"}`. Relancer export : 200 et téléchargement CSV. Repasser FREE, refaire export : 403.
11. DELETE projet → 204, `archived=true` dans le détail ; PATCH → 409. GET `/api/projects?archived=true` pour retrouver le projet.
12. Se déconnecter dans Swagger (Authorize > Logout), se connecter avec le compte ADMIN fourni. GET `/api/admin/accounts` → 200 ; pour USER, 403.
13. Pour tester **janvier 2024**, avec admin@operis.test, GET projets, relever l'id de « Refonte portail client », appeler export avec `DONE`, `2024-01-01`, `2024-01-31`. Une tâche est exportée avec son statut DONE.

Note : le compte USER est administrateur des projets auxquels il appartient, mais pas de toute la plateforme. Peter ne peut pas consulter le projet partagé tant qu'il n'est pas ajouté.

## 8. Tests et qualité

```bash
mvn clean verify
```

Pour les tests HTTP et MockMvc, lancer `docker compose up -d --wait postgres-test` avant Maven.

Consulter les rapports Surefire dans `target/surefire-reports`. Le fichier `VERIFICATION.md` décrit les résultats obtenus lors de la livraison.

## 9. Profil production (optionnel)

En production, utiliser une base administrée, sauvegardée et sécurisée. Fournir les secrets hors du dépôt.

```powershell
$env:SPRING_PROFILES_ACTIVE="prod"
$env:DATABASE_URL="jdbc:postgresql://db.example.internal:5432/operis"
$env:DATABASE_USERNAME="operis"
$env:DATABASE_PASSWORD="<secret>"
$env:OPERIS_JWT_SECRET="<clé aléatoire d'au moins 32 octets encodée Base64>"
mvn spring-boot:run
```

Cette option requiert un serveur externe, contrairement au profil local. La version prod désactive les comptes démo et Swagger et interdit le passage Premium non vérifié. Avant une exploitation publique, compléter avec gestion du paiement, rate limiting, politique de rotation de secrets, HTTPS, sauvegardes, observabilité et revue de sécurité. Cette livraison constitue un backend pédagogique autonome, pas une plateforme de facturation prête pour production.
