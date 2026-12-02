# Backend EduKids AI

Les services backend sont gérés avec Maven. Le `pom.xml` de ce dossier est le projet agrégateur.

Depuis la racine du dépôt :

```powershell
mvn -f Backend/pom.xml -DskipTests package
```

Pour lancer un service individuellement, se placer dans son dossier puis utiliser :

```powershell
mvn spring-boot:run
```

Services : `ApiGateway`, `Eureka` et `Ms2Quiz`.
