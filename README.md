# Réservation d'hôtel — Jakarta EE (Talbi / Rjab)

Application web MVC de gestion de réservation d'hôtel réalisée avec Jakarta EE (Servlets, JSP, JSTL/EL, JPA/Hibernate, MySQL).

## Prérequis
- JDK 17+
- Maven 3.9+
- Apache Tomcat 10.1
- MySQL 8.0 (sur `localhost:3306`, base `reservation_hotel`, utilisateur `root`, mot de passe `rootpassword`)

## Installation de la base de données
Exécuter le script SQL fourni :
```sql
mysql -u root -prootpassword < sql/hotel_db.sql
```
La configuration JPA se trouve dans `src/main/resources/META-INF/persistence.xml`.

## Compilation et tests
```bash
mvn clean test
mvn clean package
```
Déployer `target/hotel.war` dans le dossier `webapps/` d'Apache Tomcat 10.1, puis ouvrir `http://localhost:8080/hotel/`.

## Comptes de test
- `admin` / `admin123` (`ADMIN` : accès complet, utilisateurs, chambres, historique)
- `recep` / `recep123` (`RECEPTIONNISTE` : clients, réservations, consultation des chambres, export CSV)
