# Générer la documentation HTTP d’Operis

Depuis la racine du projet, avec Java 21 et Maven, exécuter dans PowerShell

```powershell
docker compose up -d --wait postgres-test
mvn clean verify
if ($LASTEXITCODE -eq 0) { Invoke-Item .\target\generated-docs\index.html }
```

Le fichier à récupérer est [index.html](target/generated-docs/index.html). Il est recréé à chaque compilation complète. Si Maven signale une erreur PKIX sous Windows et que Windows reconnaît le certificat du dépôt, utiliser

```powershell
mvn '-Djavax.net.ssl.trustStoreType=Windows-ROOT' '-Djavax.net.ssl.trustStore=NONE' clean verify
```

## Origine des exemples

Les tests Mockito isolent les règles métier. Les exemples HTTP viennent de `OperisRestDocsTest`, qui charge le contexte Spring, la chaîne de sécurité et PostgreSQL dans le service Compose postgres-test avec les données de démonstration. Les requêtes utilisent de vrais JWT. Le préprocesseur remplace leur valeur par `Bearer <JWT>` dans les extraits.

- `mvn test` écrit les extraits AsciiDoc dans `target/generated-snippets/<opération>/`.
- À la phase `prepare-package`, Asciidoctor assemble les requêtes et réponses depuis `src/docs/asciidoc/index.adoc`. Éviter `-DskipTests`, qui peut laisser des exemples absents ou périmés.
- Pour documenter une autre route, vérifier le statut et le contenu avec MockMvc, ajouter `.andDo(document("identifiant"))` puis inclure ses deux extraits dans l’index.
- Les rapports de tests se trouvent dans `target/surefire-reports`. La suite `OperisApiIntegrationTest` vérifie également des parcours complets sur un port HTTP aléatoire.

## Cas vérifiés par classe

| Classe | Test unitaire JUnit et Mockito | Exemple MockMvc |
| --- | --- | --- |
| AccountService | Une adresse déjà inscrite, malgré les espaces et les majuscules, déclenche EMAIL_ALREADY_EXISTS avant sauvegarde. | GET /api/me renvoie le rôle ADMIN. |
| DemoData | Si le compte administrateur existe, aucune donnée supplémentaire ne doit être créée. | Au démarrage, le projet de démonstration et ses trois tâches sont visibles via les routes projets et tâches. |
| ProjectAccess | Une écriture sur un projet archivé échoue après verrouillage avec PROJECT_ARCHIVED. | Un utilisateur extérieur reçoit 403 et NOT_PROJECT_MEMBER. |
| ProjectService | Les tests existants vérifient les droits du propriétaire, le blocage en présence de tâches inachevées, l’archivage et la protection du propriétaire. | GET /api/projects ne renvoie que le projet accessible à l’administrateur. |
| TaskService | Le service contrôle l’accès avant de chercher la tâche dans le projet demandé. Une absence produit TASK_NOT_FOUND. | La liste contient trois tâches dont la première est terminée. |
| SubscriptionService | Lorsque le libre-service est désactivé, le passage à Premium échoue avec PAYMENT_REQUIRED sans modifier l’abonnement. | GET /api/me/subscription confirme que Premium autorise le CSV. |
| CsvExportService | Une période inversée produit INVALID_PERIOD sans requête sur les tâches. | L’export DONE de janvier 2024 contient la tâche « Analyser les besoins ». |

Les tests existants de ProjectServiceTest couvrent aussi l’historique des statuts et l’échappement CSV.

## Tests d’intégration MockMvc par service

Les classes se trouvent dans [le package service des tests](src/test/java/fr/jrlelo/operis/service/). Maven Surefire inclut les fichiers `*IT.java` dès la phase `test`. Pour exécuter uniquement ces tests ou une seule classe, utiliser

```powershell
mvn test '-Dtest=*IT'
mvn test '-Dtest=TaskServiceIT'
```

Chaque classe utilise `@AutoConfigureMockMvc` de Spring Boot 4.2. La classe commune `MockMvcIntegrationSupport` injecte MockMvc, charge le profil test et obtient les JWT par le service de connexion. Spring annule les modifications après chaque test. Les six exemples HTML restent générés par `OperisRestDocsTest`.

| Classe | Premier scénario | Deuxième scénario |
| --- | --- | --- |
| AccountServiceIT | Modifier le prénom du profil | Refuser une consultation anonyme (401) |
| CsvExportServiceIT | Refuser l’export au membre Free (403) | Rejeter une période inversée (400) |
| DemoDataIT | Relancer le chargement et retrouver exactement trois comptes via l’API | Vérifier le prénom du membre de démonstration |
| ProjectAccessIT | Autoriser un membre à consulter le projet | Refuser un non-membre (403) |
| ProjectServiceIT | Créer un projet (201) | Demander un projet absent (404) |
| SubscriptionServiceIT | Activer Premium et vérifier le droit d’export | Vérifier que Free exclut le CSV |
| TaskServiceIT | Créer une tâche au statut TODO (201) | Demander une tâche absente (404) |

## Clé JWT locale

La [ligne 31 d’application.yml](src/main/resources/application.yml#L31) contient `${OPERIS_JWT_SECRET:${operis.security.local-key:}}`. Spring cherche d’abord la variable d’environnement `OPERIS_JWT_SECRET`. Si elle est absente, le profil local fournit la valeur de secours à la [ligne 10 d’application-local.yml](src/main/resources/application-local.yml#L10), sous `operis.security.local-key`.

Pour vérifier si la variable existe dans le terminal PowerShell sans afficher sa valeur, utiliser `Test-Path Env:OPERIS_JWT_SECRET`. Un résultat `False` est normal en local. IntelliJ peut également définir cette variable dans **Run → Edit Configurations → Environment variables** pour le processus lancé par l’IDE.

La clé de développement dans `application-local.yml` est publique et stable entre les redémarrages. La variable `OPERIS_JWT_SECRET` est prioritaire. Hors profils local et test, fournir une clé indépendante et confidentielle d’au moins 32 octets encodés en Base64.
