# API Gateway - EduKids AI

Point d'entree unique (port **8080**) : le front n'appelle plus chaque micro-service
directement, il appelle uniquement `http://localhost:8080/api/...`.
La gateway trouve les services via **Eureka** (`lb://nom-du-service`).

## Routage

| Chemin (via la gateway)                                        | Service       | Nom Eureka            |
|----------------------------------------------------------------|---------------|-----------------------|
| `/api/cours/**` `/api/matieres/**` `/api/niveaux/**` `/api/ressources/**` | MS1 | `ms1-cours-ressources` |
| `/api/quiz/**` `/api/questions/**` `/api/choix/**` `/api/tentatives/**`   | MS2 | `ms2-quiz` |
| `/api/eleves/{id}/tentatives`                                  | MS2 (prioritaire) | `ms2-quiz` |
| `/api/evenements/**` `/api/participations/**` `/api/eleves/**` | MS5           | `NERMINEPROJET`       |

> `/api/eleves/**` existe dans MS2 (historique) ET MS5 (CRUD eleves) : la route MS2,
> plus specifique, est evaluee en premier (`order: -1`).

## Ordre de demarrage
1. `Backend/Eureka` (8761)
2. MS1, MS2, MS5 (chacun sur un port DIFFERENT, voir ci-dessous)
3. `Backend/ApiGateway` (8080) : `mvn spring-boot:run`

## Attention : conflit de port
MS1 et MS5 utilisent tous les deux `server.port=8081`. Changer MS5 :
`server.port=8085` dans `MS5-Evenements-QR/src/main/resources/application.properties`.

## Tests
```
GET  http://localhost:8080/api/cours
GET  http://localhost:8080/api/quiz
GET  http://localhost:8080/api/evenements
GET  http://localhost:8080/api/eleves/1/tentatives      (-> MS2)
GET  http://localhost:8080/actuator/gateway/routes       (routes chargees)
```
Dashboard Eureka : http://localhost:8761 -> `API-GATEWAY` doit apparaitre.

## Ajouter un nouveau service (MS3, MS4, MS6...)
Ajouter un bloc dans `application.yml` :
```yaml
- id: ms3-marketplace
  uri: lb://nom-eureka-du-service
  predicates:
    - Path=/api/produits/**
```
