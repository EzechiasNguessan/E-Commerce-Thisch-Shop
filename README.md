# Thisch-Shop

Boutique de démonstration servie par Spring Boot. Le catalogue et les commandes utilisent une base H2 locale.

## Prérequis

- Java 25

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
- `POST /api/orders` : enregistre une demande de commande en attente de confirmation

Le serveur recalcule le sous-total des articles à partir du catalogue et vérifie que l'article est publié et que les tailles demandées sont disponibles. Les frais de livraison ne sont pas inclus dans ce sous-total et doivent être confirmés avec la boutique après la demande.

La livraison est annoncée dans un délai estimatif de 2 à 7 jours en Côte d'Ivoire, à Abidjan et à l'intérieur du pays. Le paiement à la livraison est accepté ; Mobile Money doit être confirmé manuellement. Aucun paiement n'est débité par le site.

Les 15 produits initiaux sont en brouillon avec un prix à zéro et ne peuvent pas être commandés.

Les données locales sont stockées dans `data/thisch-shop`. Les photos du catalogue sont dans `src/main/resources/static/products`. Les noms sont provisoires ; il faut renseigner le prix et les tailles avant de publier les articles.

## Nouveautés de l'administration

- Commandes : liste, confirmation, annulation, livraison, lien WhatsApp vers le client. La liste se rafraîchit toutes les 30 s.
- Stock par taille (facultatif), décrémenté à la confirmation.
- Envoi de photos (stockées dans `uploads/`, à sauvegarder avec la base).

## Mise en production

Profil `prod` (PostgreSQL), avec les variables `DATABASE_URL` (format `jdbc:postgresql://hote:5432/base`), `DATABASE_USER`, `DATABASE_PASSWORD` et `THISCH_ADMIN_PASSWORD`. Placer le site derrière HTTPS. Un `Dockerfile` est fourni.

## Test de bout en bout

Application démarrée avec le mot de passe `Test123!` sur une base jetable : `python tests/smoke.py`

## Administration

Ouvrir `http://localhost:8080/admin.html` avec les identifiants configurés dans `src/main/resources/application-local.properties`.

Ce fichier local contient le mot de passe administrateur et est exclu de Git. Ne partagez pas ce mot de passe et changez-le après la mise en production.
