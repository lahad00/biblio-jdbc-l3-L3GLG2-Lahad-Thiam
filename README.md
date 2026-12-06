# BiblioJDBCL3 - Gestion de bibliothèque

Projet Maven Java 17 d'application console JDBC, préparé à partir du sujet de projet. Cette version cible PostgreSQL. L'accès à la base passe par `dao`, les règles d'emprunt par `service`, et le menu par `Main`.

## Prérequis

- JDK Java 17 ou supérieur
- Maven installé et accessible avec la commande `mvn`
- Docker Desktop démarré

## Démarrer PostgreSQL sous Windows (CMD)

Depuis le dossier du projet :

```cmd
docker compose up -d
type sql\schema-postgres.sql | docker compose exec -T postgres psql -U biblio -d biblio_l3
type sql\data.sql | docker compose exec -T postgres psql -U biblio -d biblio_l3
```

Le script de schéma supprime puis recrée les tables. N'exécutez-le que sur la base de travail du projet. Le port côté ordinateur est `5433` afin d'éviter un conflit courant avec une autre installation PostgreSQL ; PostgreSQL dans le conteneur écoute sur `5432`.

## Configurer puis lancer

Créez le fichier local de connexion :

```cmd
copy src\main\resources\db.properties.example src\main\resources\db.properties
```

Les valeurs par défaut correspondent au `docker-compose.yml` de ce projet. Le vrai fichier `db.properties` est ignoré par Git.

Lancer l'application :

```cmd
mvn compile exec:java
```

Le menu console donne accès aux catégories, auteurs, livres, étudiants, emprunts et statistiques. Pour emprunter, notez les identifiants d'un étudiant et d'un livre dans leurs listes. Pour enregistrer un retour, indiquez l'identifiant de l'emprunt et celui du livre.

## Fonctionnalités incluses

- Création, modification et suppression de catégories et d'auteurs ; recherche partielle d'auteur et liste de ses livres.
- Ajout, recherche, modification de quelques champs et suppression de livres ; refus de suppression si un prêt est encore en cours.
- Ajout, recherche, modification et suppression d'étudiants ; consultation de leur historique.
- Emprunt et retour dans des transactions, contrôles de disponibilité, limite de trois emprunts ouverts et retards.
- Les quatre requêtes SQL de statistiques du sujet, dont les catégories à zéro emprunt et la protection contre une division par zéro.
- SQL paramétré avec `PreparedStatement` et ressources JDBC fermées avec try-with-resources.

## Publication sur GitHub

Créez sur GitHub un dépôt vide `biblio-jdbc-l3-votre-nom`, puis dans CMD, à la racine de ce dossier, publiez le commit initial sur `main` :

```cmd
git init
git add .
git commit -m "Create BiblioJDBCL3 library project"
git branch -M main
git remote add origin https://github.com/VOTRE-PSEUDO/biblio-jdbc-l3-votre-nom.git
git push -u origin main
```

Remplacez `VOTRE-PSEUDO` par votre identifiant GitHub. Ce premier envoi initialise le dépôt. Pour les changements suivants, travaillez sur une branche puis demandez une pull request vers `main` :

```cmd
git switch -c feature/nom-du-changement
git add .
git commit -m "Describe the change"
git push -u origin feature/nom-du-changement
```

Sur GitHub, ouvrez une pull request de `feature/nom-du-changement` vers `main`, relisez le diff et fusionnez-la après vérification. Ensuite, synchronisez votre copie locale :

```cmd
git switch main
git pull
```

Pour un projet individuel, l'enseignant peut accepter des commits directs sur `main` ; suivez sa consigne si elle diffère. Ne publiez pas `db.properties` ni de mot de passe personnel.

## À compléter pour un rendu conforme à toutes les exigences du sujet

- Le sujet demande des DAO séparés par entité ; cette première version regroupe les opérations JDBC dans `LibraryDao` / `LibraryDaoImpl` pour garder le projet de départ compact.
- Ajouter des tests JUnit 5, en particulier un test de rollback d'emprunt refusé.
- Compléter les détails de livre (auteur, catégorie, stock), la liste dédiée des retards avec jours de retard et les modifications complètes des livres.
- Ajouter les commits réguliers et le dépôt GitHub personnel demandé dans le sujet.
