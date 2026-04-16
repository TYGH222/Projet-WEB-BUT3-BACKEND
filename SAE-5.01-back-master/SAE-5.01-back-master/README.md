## Configuration MySQL en local

### 1️. Créer la base de données

Dans MySQL (Workbench ou terminal), exécuter :

```sql
CREATE DATABASE IF NOT EXISTS test_db_sae5_01;
```

---

### 2️. Configurer l’application Spring Boot

Créer ou modifier le fichier :

```
src/main/resources/application.properties
```

Avec le contenu suivant :

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/test_db_sae5_01?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=VOTRE_MOT_DE_PASSE

spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
```

---

### 3️. Lancer l’application

```bash
./mvnw spring-boot:run
```

ou depuis votre IDE (IntelliJ / Eclipse).
