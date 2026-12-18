# Rapport de vérification — 16 décembre 2026

Environnement : Linux x86_64, OpenJDK 21.0.13.1, Maven 3.9.16, Spring Boot 4.2.0, PostgreSQL 18.7 embarqué. Pas de Docker, pas de serveur de base de données externe.

## Compilation et tests automatisés

Commande exécutée : `mvn clean verify` (avec les paramètres réseau propres à l'environnement de vérification).

```text
OperisApiIntegrationTest: 3 tests, 0 échec, 0 erreur
ProjectServiceTest: 6 tests, 0 échec, 0 erreur
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Les 37 classes de production et les 2 classes de tests compilent. Les 3 tests d'intégration contiennent plusieurs dizaines de requêtes et assertions HTTP. Flyway exécute les deux migrations sur PostgreSQL 18.7 ; Hibernate valide le schéma. Maven génère le JAR Spring Boot exécutable. Les tests utilisent une base isolée et temporaire.

## Vérification du JAR en local

- Premier démarrage autonome du JAR : réussi.
- Login ADMIN et USER : réussi ; administration autorisée uniquement à ADMIN.
- Swagger UI et document OpenAPI : disponibles.
- Export Premium DONE du 01/01/2024 au 31/01/2024 : tâche « Analyser les besoins » présente, tâche en cours exclue.
- Création d'un projet, arrêt propre et redémarrage sur le même dossier de données : réussi.
- Le projet est encore présent après redémarrage, sans doublon de comptes de démonstration.

## Périmètre des vérifications

Le projet a été vérifié sur Linux x86_64, pas sur une installation IntelliJ/Windows physique. Les dépendances embarquées contiennent les binaires Windows amd64 ; le mode local doit fonctionner sous réserve des règles d'exécution natives de la machine. Le profil de production avec PostgreSQL externe et les éventuels prestataires de paiement n'ont pas fait l'objet de tests de déploiement. L'offre Premium est simulée en local : pas de paiement réel. Les tests utilisent un mock-maker Mockito par sous-classe ; le framework de test peut encore émettre un avertissement informatif relatif à l'attach dynamique, sans échec des tests.
