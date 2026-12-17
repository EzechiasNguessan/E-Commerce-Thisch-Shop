# Thisch-Shop

Boutique de démonstration servie par Spring Boot. Le catalogue et les commandes utilisent une base H2 locale.

## Prérequis

- Java 21

## Démarrer

Depuis la racine du projet :

```powershell
.\mvnw.cmd spring-boot:run
```

Le wrapper télécharge Maven lors de sa première utilisation. Ouvrir ensuite `http://localhost:8080`. Les 15 fiches et photos fournies sont chargées depuis le catalogue de démonstration au démarrage.

Lancer les tests :

```powershell
.\mvnw.cmd test
```

## API

- `GET /api/products` : liste des articles
- `GET /api/products/{id}` : détail d'un article
- `POST /api/orders` : enregistre une commande en attente de paiement

Le serveur recalcule le total à partir du catalogue et vérifie que l'article est publié et que les tailles demandées sont disponibles. Les 15 produits initiaux sont en brouillon avec un prix à zéro et ne peuvent pas être commandés. Le paiement Mobile Money n'est pas encore connecté à un opérateur : la commande reste en attente de confirmation.

Les données locales sont stockées dans `data/thisch-shop`. Les photos du catalogue sont dans `src/main/resources/static/products`. Les noms sont provisoires ; il faut renseigner le prix et les tailles avant de publier les articles.

## Administration

Ouvrir `http://localhost:8080/admin.html` avec les identifiants configurés dans `src/main/resources/application-local.properties`.

Ce fichier local contient le mot de passe administrateur et est exclu de Git. Ne partagez pas ce mot de passe et changez-le après la mise en production.
