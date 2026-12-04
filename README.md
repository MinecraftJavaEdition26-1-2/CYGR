# CYGR - Gestion de cinéma

> **Modifications depuis la soutenance**
>
> - **Code passé en anglais** : classes, méthodes, variables, fichiers, templates, classes CSS et tables
>   ont été renommés en anglais. Le site reste en français (textes affichés, messages, URLs et clés JSON
>   de l'API). La correspondance avec les anciens noms français est donnée dans [GLOSSARY.md](GLOSSARY.md).
> - **Correction du bug à la création d'un compte** : après une inscription (ou une connexion) depuis un
>   navigateur sans cookie de session, la redirection vers l'accueil provoquait une erreur 500. Tomcat
>   ajoutait `;jsessionid=...` à l'URL, qui ne correspondait plus à la route `/`. La session passe
>   désormais uniquement par cookie (`server.servlet.session.tracking-modes=cookie` dans
>   `application.properties`).

Application web de gestion d'un cinéma réalisée en Spring Boot.
Elle permet de gérer les films, les acteurs, les salles, les séances, les clients et leurs réservations,
avec une partie publique pour les visiteurs et une partie d'administration pour les admins.

## Technologies

- Java 21
- Spring Boot 4 (Web MVC, Data JPA, Validation)
- Thymeleaf pour les vues
- H2 en mode fichier pour la base de données
- BCrypt (spring-security-crypto) pour le hachage des mots de passe
- Lombok
- Maven

## Lancement

Prérequis : un JDK 21. Maven n'est pas nécessaire, le wrapper `mvnw` est fourni.

La base de données est stockée dans `data/appdb.mv.db` à la racine du dépôt. L'application doit donc
être lancée avec la racine du dépôt comme répertoire de travail :

```bash
cd CYGR
./mvnw spring-boot:run -Dspring-boot.run.workingDirectory=..
```

Depuis un IDE, lancer la classe `com.example.demo.DemoApplication` en gardant la racine du dépôt
comme répertoire de travail.

L'application est ensuite disponible sur http://localhost:8080.

## Comptes de test

| Rôle           | Email         | Mot de passe | Nom              |
|----------------|---------------|--------------|------------------|
| Administrateur | `admin@admin` | `admin`      | Admin Admin      |
| Client         | `test@test`   | `test`       | Camille Lefebvre |

Un nouveau compte client peut aussi être créé depuis la page `/inscription`.

## Fonctionnalités

### Visiteur (sans connexion)

- Consultation de la liste des films, de leur fiche détaillée et recherche par nom
- Consultation des acteurs et de leurs films
- Consultation des salles et du planning des séances

### Client connecté

- Réservation de places pour une séance
- Page Info (`/info`) : compte, carte de fidélité, consultation et annulation de ses réservations

### Administrateur

- Ajout, modification et suppression des films, acteurs, salles et séances
- Gestion des clients : création, modification, suppression, réservations pour un client

Les pages d'administration sont protégées par un intercepteur (`AdminInterceptor`) : un visiteur non
connecté est redirigé vers la page de connexion, un client non administrateur vers l'accueil.

## Règles métier

- Tarif réduit de 30 % pour les étudiants et les moins de 14 ans
- Carte de fidélité : créée automatiquement avec le compte, 10 points par place payée, une place offerte à 100 points
- Une réservation ne peut plus être annulée moins de 2 heures avant le début de la séance
- Le nombre de places réservées ne peut pas dépasser la capacité restante de la salle
- Un film avec un âge minimum ne peut pas être réservé par un client trop jeune
- Une séance ne peut pas être programmée dans le passé ni chevaucher une autre séance dans la même salle
- Un client ou une séance ayant des réservations ne peut pas être supprimé

## API REST

Une API JSON est exposée sous `/api/v1` :

| Ressource | Endpoints                                                                                  |
|-----------|--------------------------------------------------------------------------------------------|
| Films     | `GET /api/v1/films?recherche=`, `GET/PUT/DELETE /api/v1/films/{id}`                        |
| Séances   | `GET /api/v1/seances?salleId=&filmId=`, `POST /api/v1/seances`, `GET/PUT/DELETE /api/v1/seances/{id}` |
| Clients   | `GET /api/v1/clients?recherche=`, `POST /api/v1/clients`, `GET/PUT/DELETE /api/v1/clients/{id}` |

## Conventions de nommage

Le code (classes, méthodes, variables, fichiers, templates, classes CSS, tables) est en anglais.
Le site reste en français : textes affichés, messages, URLs et clés JSON de l'API.
La correspondance avec les anciens noms français est dans [GLOSSARY.md](GLOSSARY.md).

## Base de données

La console H2 est accessible sur http://localhost:8080/h2-console avec les paramètres suivants :

- JDBC URL : `jdbc:h2:file:./data/appdb`
- Utilisateur : `sa`
- Mot de passe : vide

Le schéma est mis à jour automatiquement au démarrage (`spring.jpa.hibernate.ddl-auto=update`).

## Structure du projet

```
CYGR/src/main/java/com/example/demo
├── api           contrôleurs REST
├── config        configuration (intercepteur, encodeur de mot de passe)
├── controller    contrôleurs des pages Thymeleaf
├── dto           objets de requête et de réponse
├── entity        entités JPA
├── exception     exceptions métier
├── repository    repositories Spring Data
└── service       logique métier
CYGR/src/main/resources
├── templates     vues Thymeleaf
└── static/css    feuilles de style
```
