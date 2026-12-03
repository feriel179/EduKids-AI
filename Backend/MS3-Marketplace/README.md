# MS3 – Marketplace scolaire (Spring Boot 4 + Swagger + MySQL)

Achat / vente de livres scolaires d'occasion entre parents (niveau primaire).

## Lancer
1. Démarrer MySQL (XAMPP/WAMP) sur `localhost:3306`, utilisateur `root` sans mot de passe
   (sinon modifier `src/main/resources/application.properties`). La base `marketplace_db` est créée automatiquement.
2. `./gradlew bootRun` (Windows : `gradlew.bat bootRun`) ou lancer `Marketplace1Application` depuis IntelliJ.
3. Démarrer d'abord le **serveur Eureka** (`localhost:8761`), sinon le service tourne quand même mais
   affiche des erreurs d'enregistrement.
4. Swagger : **http://localhost:8083/swagger-ui.html**

Au premier démarrage, 6 catégories + 1 livre + 1 annonce de démo sont insérés
(désactiver avec `marketplace.seed-data=false`).

## Architecture
```
entity/      Categorie, Livre, Annonce, PhotoAnnonce, Reservation (+ enums)
repository/  Spring Data JPA (+ requêtes de recherche JPQL)
dto/         Request / Response (records) — les entités ne sont jamais exposées
service/     Interfaces I*Service + implémentations (règles métier)
controller/  REST /api/...
exception/   404 / 409 / 400 au format JSON
config/      Swagger, CORS, données de démo
```

## Endpoints
| Ressource | Méthode & URL |
|---|---|
| Catégories | `GET/POST /api/categories`, `GET/PUT/DELETE /api/categories/{id}` |
| Livres | `GET /api/livres?niveau=&categorieId=`, `POST`, `GET/PUT/DELETE /api/livres/{id}` |
| Annonces | `GET /api/annonces?niveau=&categorieId=&statut=&prixMax=&motCle=` |
| | `POST /api/annonces`, `GET/PUT/DELETE /api/annonces/{id}`, `PATCH /api/annonces/{id}/statut` |
| | `GET /api/annonces/vendeur/{vendeurId}` |
| Photos | `GET/POST /api/annonces/{id}/photos`, `DELETE /api/annonces/photos/{photoId}` |
| Réservations | `POST /api/reservations`, `GET /api/reservations/{id}` |
| | `GET /api/reservations/annonce/{annonceId}`, `GET /api/reservations/acheteur/{acheteurId}` |
| | `PATCH /api/reservations/{id}/confirmer` · `/refuser` · `/annuler` · `/finaliser` |

## Règles métier
- Une annonce est publiée en `DISPONIBLE`.
- On ne peut réserver qu'une annonce `DISPONIBLE`, pas la sienne, et une seule réservation active par parent.
- Vendeur confirme → réservation `CONFIRMEE`, annonce `RESERVEE`, les autres demandes passent `REFUSEE`.
- Annulation d'une réservation confirmée → l'annonce redevient `DISPONIBLE`.
- Finalisation → réservation `FINALISEE`, annonce `VENDUE` (plus modifiable).
- Max 5 photos par annonce. Suppression d'une catégorie/livre encore utilisé refusée (409).
- `vendeurId` / `acheteurId` = ID numérique de l'utilisateur (pas de table utilisateur dans MS3).

## Scénario de test (exemple « Amira, 5ème primaire »)
1. `GET /api/annonces?niveau=CINQUIEME_ANNEE` → l'annonce de démo a l'id `1` (vendeur `1`).
2. `POST /api/reservations`
   `{"annonceId": 1, "acheteurId": 2}`
3. `PATCH /api/reservations/1/confirmer` → l'annonce passe `RESERVEE`.
4. `PATCH /api/reservations/1/finaliser` → l'annonce passe `VENDUE`.

Niveaux : `PREMIERE_ANNEE` … `SIXIEME_ANNEE` · États : `NEUF, TRES_BON, BON, ACCEPTABLE`.

## Eureka & Actuator
- Le service s'enregistre sous le nom `MARKETPLACE1` dans Eureka (`http://localhost:8761`).
- Actuator : `http://localhost:8083/actuator/health` · `/actuator/info` · `/actuator/metrics`
