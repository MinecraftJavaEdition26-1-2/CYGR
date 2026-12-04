# Glossaire français → anglais

Le code (classes, méthodes, variables, fichiers, templates, classes CSS, base de données) est en anglais.
Ce glossaire donne la correspondance avec les anciens noms français.

**Ce qui reste en français, volontairement :**

- tout ce que voit l'utilisateur : textes des pages, messages de succès/erreur, messages de validation ;
- les URLs et les paramètres visibles dans la barre d'adresse (`/acteurs`, `/seances/planning?periode=semaine`, `?recherche=`…). Côté Java, le nom français est donné explicitement : `@RequestParam(name = "recherche") String search` ;
- les clés JSON de l'API REST (`nom`, `dateHeureDebut`, `placesRestantes`…), conservées avec `@JsonProperty("…")` dans les DTO ;
- les commentaires ;
- les versions `VF` / `VO` (abréviations du métier, affichées « VF » / « VOST ») et les valeurs `jour` / `semaine` du paramètre `periode`.

## Vocabulaire du domaine

| Français | Anglais |
|---|---|
| acteur | actor |
| salle | room |
| séance | screening |
| carte de fidélité | loyalty card |
| place (d'une salle / d'une réservation) | seat |
| place offerte | free seat |
| places restantes | remaining seats |
| tarif | pricing / rate |
| règle métier | business rule |
| planning | schedule |
| affiche (image du film) | poster |
| à l'affiche | now showing |
| inscription | registration |
| statut | status |
| libellé | label |
| nom (personne) / prénom | lastName / firstName |
| nom (salle) / nom (film) | name / title |

## Fichiers Java renommés

Dans `CYGR/src/main/java/com/example/demo/`. Les fichiers absents de ce tableau gardent leur nom (`Client`, `Film`, `Reservation`, `Version`, `ClientService`, `FilmController`…).

| Avant | Après |
|---|---|
| `entity/Acteur.java` | `entity/Actor.java` |
| `entity/CarteFidelite.java` | `entity/LoyaltyCard.java` |
| `entity/Salle.java` | `entity/Room.java` |
| `entity/Seance.java` | `entity/Screening.java` |
| `entity/Statut.java` | `entity/Status.java` |
| `exception/RegleMetierException.java` | `exception/BusinessRuleException.java` |
| `exception/exception/RessourceIntrouvableException.java` | `exception/exception/ResourceNotFoundException.java` |
| `repository/ActeurRepository.java` | `repository/ActorRepository.java` |
| `repository/CarteFideliteRepository.java` | `repository/LoyaltyCardRepository.java` |
| `repository/SalleRepository.java` | `repository/RoomRepository.java` |
| `repository/SeanceRepository.java` | `repository/ScreeningRepository.java` |
| `dto/InscriptionRequest.java` | `dto/RegistrationRequest.java` |
| `dto/SeanceRequest.java` | `dto/ScreeningRequest.java` |
| `dto/SeanceResponse.java` | `dto/ScreeningResponse.java` |
| `service/ActeurService.java` | `service/ActorService.java` |
| `service/CarteFideliteService.java` | `service/LoyaltyCardService.java` |
| `service/SalleService.java` | `service/RoomService.java` |
| `service/SeanceService.java` | `service/ScreeningService.java` |
| `service/TarifService.java` | `service/PricingService.java` |
| `controller/ActeurController.java` | `controller/ActorController.java` |
| `controller/SalleController.java` | `controller/RoomController.java` |
| `controller/SeanceController.java` | `controller/ScreeningController.java` |
| `api/SeanceApiController.java` | `api/ScreeningApiController.java` |

## Templates renommés

Dans `CYGR/src/main/resources/templates/`. Inchangés : `index.html`, `films/detail.html`, `login/login.html`, `fragments/*`.

| Avant | Après |
|---|---|
| `acteurs/liste.html` | `actors/list.html` |
| `acteurs/formulaireAjout.html` | `actors/addForm.html` |
| `acteurs/formulaireModifier.html` | `actors/editForm.html` |
| `acteurs/formulaireSupprimer.html` | `actors/deleteForm.html` |
| `acteurs/modifierActeur.html` | `actors/editActor.html` |
| `acteurs/listeFilms.html` | `actors/filmList.html` |
| `clients/liste.html` | `clients/list.html` |
| `clients/formulaire.html` | `clients/form.html` |
| `clients/fiche.html` | `clients/detail.html` |
| `compte/info.html` | `account/info.html` |
| `films/liste.html` | `films/list.html` |
| `films/formulaireAjout.html` | `films/addForm.html` |
| `films/formulaireModifier.html` | `films/editForm.html` |
| `films/formulaireSupprimer.html` | `films/deleteForm.html` |
| `films/modifierFilm.html` | `films/editFilm.html` |
| `login/inscription.html` | `login/register.html` |
| `reservations/nouvelle.html` | `reservations/new.html` |
| `salles/liste.html` | `rooms/list.html` |
| `salles/formulaire.html` | `rooms/form.html` |
| `salles/fiche.html` | `rooms/detail.html` |
| `seances/liste.html` | `screenings/list.html` |
| `seances/formulaire.html` | `screenings/form.html` |
| `seances/planning.html` | `screenings/schedule.html` |

Le lien actif du menu (`fragments/header.html`) dépend du dossier du template : un nouveau template doit être rangé dans le bon dossier anglais (`actors/`, `rooms/`, `screenings/`, `account/`…).

## Entités, champs et colonnes

Colonne en base entre parenthèses quand elle change. Les getters/setters Lombok suivent (`getLastName()`, `setLastName()`…).

| Entité (table) | Avant | Après (colonne) |
|---|---|---|
| `Actor` (`ACTEUR` → `ACTOR`) | `nom`, `prenom`, `nationalite` | `lastName` (`LAST_NAME`), `firstName` (`FIRST_NAME`), `nationality` (`NATIONALITY`) |
| `LoyaltyCard` (`CARTE_FIDELITE` → `LOYALTY_CARD`) | `numero`, `dateCreation` | `number` (`NUMBER`), `creationDate` (`CREATION_DATE`) |
| `Client` | `nom`, `prenom`, `motDePasse`, `dateNaissance` | `lastName`, `firstName`, `password` (`PASSWORD`), `birthDate` (`BIRTH_DATE`) |
| `Client` | `isEtudiant` (propriété `etudiant`) | `isStudent` (propriété `student`, colonne `IS_STUDENT`) |
| `Client` | `carte` (`CARTE_ID`) | `card` (`CARD_ID`) |
| `Film` | `nom`, `anneeSortie`, `duree`, `affiche` | `title` (`TITLE`), `releaseYear` (`RELEASE_YEAR`), `duration` (`DURATION`), `poster` (`POSTER`) |
| `Film` | `acteurs` (table `FILM_ACTEUR`, colonne `ACTEUR_ID`) | `actors` (table `FILM_ACTOR`, colonne `ACTOR_ID`) |
| `Reservation` | `nombrePlaces`, `prixTotal`, `dateReservation` | `seatCount` (`SEAT_COUNT`), `totalPrice` (`TOTAL_PRICE`), `reservationDate` (`RESERVATION_DATE`) |
| `Reservation` | `statut`, `placeOfferte`, `seance` (`SEANCE_ID`) | `status` (`STATUS`), `freeSeat` (`FREE_SEAT`), `screening` (`SCREENING_ID`) |
| `Room` (`SALLE` → `ROOM`) | `nom`, `capacite`, `seances` | `name` (`NAME`), `capacity` (`CAPACITY`), `screenings` |
| `Screening` (`SEANCE` → `SCREENING`) | `dateHeureDebut`, `prix`, `salle` (`SALLE_ID`) | `startDateTime` (`START_DATE_TIME`), `price` (`PRICE`), `room` (`ROOM_ID`) |
| `Status` (enum) | `CONFIRMEE`, `ANNULEE` | `CONFIRMED`, `CANCELLED` |
| `Version` (enum) | `libelle`, `getLibelle()` | `label`, `getLabel()` (`VF` / `VO` inchangés) |

## Méthodes

### Repositories

| Avant | Après |
|---|---|
| `ClientRepository.findByNomContainingIgnoreCaseOrEmailContainingIgnoreCaseOrPrenomContainingIgnoreCase` | `findByLastNameContainingIgnoreCaseOrEmailContainingIgnoreCaseOrFirstNameContainingIgnoreCase` |
| `ClientRepository.findByCarteIsNull` | `findByCardIsNull` |
| `FilmRepository.findByNom` / `findByNomContainingIgnoreCase` | `findByTitle` / `findByTitleContainingIgnoreCase` |
| `ReservationRepository.totalPlaces(seanceId)` | `totalSeats(screeningId)` |
| `SeanceRepository.findAllByOrderByDateHeureDebutAsc` | `ScreeningRepository.findAllByOrderByStartDateTimeAsc` |
| `findBySalleIdOrderByDateHeureDebutAsc` | `findByRoomIdOrderByStartDateTimeAsc` |
| `findByFilmIdOrderByDateHeureDebutAsc` | `findByFilmIdOrderByStartDateTimeAsc` |
| `findBySalleIdAndFilmIdOrderByDateHeureDebutAsc` | `findByRoomIdAndFilmIdOrderByStartDateTimeAsc` |
| `findByDateHeureDebutBetween(debut, fin)` | `findByStartDateTimeBetween(start, end)` |

### Services

| Classe | Avant | Après |
|---|---|---|
| `ActorService` | `enregistrer` | `save` |
| `LoyaltyCardService` | `creerCartesManquantes`, `creerCarte` | `createMissingCards`, `createCard` |
| `LoyaltyCardService` | `pointsDejaGagnes` | `pointsAlreadyEarned` |
| `LoyaltyCardService` | `appliquerFidelite`, `annulerFidelite` | `applyLoyalty`, `cancelLoyalty` |
| `ClientService` | `creer`, `inscrire`, `connecter` | `create`, `register`, `authenticate` |
| `ClientService` | `enregistrer`, `supprimer`, `rechercher` | `save`, `delete`, `search` |
| `FilmService` | `modifier` (les deux versions) | `update` |
| `FilmService` | `enregistrer`, `supprimer` | `save`, `delete` |
| `FilmService` | `rechercherParNom`, `findFilmsALAffiche` | `searchByTitle`, `findNowShowingFilms` |
| `ReservationService` | `placesRestantes`, `reserver`, `annuler` | `remainingSeats`, `reserve`, `cancel` |
| `ReservationService` | `seancesAVenir` | `upcomingScreenings` |
| `RoomService` | `enregistrer`, `supprimer` | `save`, `delete` |
| `ScreeningService` | `findBySalle`, `rechercher`, `planning` | `findByRoom`, `search`, `getSchedule` |
| `ScreeningService` | `placesRestantes`, `placesRestantesParSeance` | `remainingSeats`, `remainingSeatsByScreening` |
| `ScreeningService` | `enregistrer(seance, filmId, salleId)` | `save(screening, filmId, roomId)` |
| `ScreeningService` | `calculerFin`, `supprimer` | `computeEnd`, `delete` |
| `PricingService` | `aDroitAuTarifReduit`, `prixPlace` | `isEligibleForReducedRate`, `seatPrice` |

### Contrôleurs

Mêmes correspondances dans tous les contrôleurs de pages :

| Avant | Après |
|---|---|
| `liste` | `list` |
| `nouveau` / `nouvelle` | `addForm` |
| `enregistrer` | `save` |
| `modifier` (affiche le formulaire) | `editForm` |
| `formulaireModifier` / `formulaireSupprimer` | `editForm` / `deleteForm` |
| `supprimer` | `delete` |
| `fiche` | `detail` |
| `rechercher` | `search` |
| `reserver` / `annuler` | `reserve` / `cancel` |
| `ActorController.modifierActeur` / `voirFilms` | `editActor` / `viewFilms` |
| `FilmController.modifierFilm` | `editFilm` |
| `AuthController.inscription` (GET / POST) | `registerForm` / `register` |
| `ReservationController.nouvelle` | `reservationForm` |
| `ScreeningController.planning` / `ajouterListes` | `schedule` / `addFormLists` |

Contrôleurs de l'API : `lister` → `list`, `lire` → `get`, `creer` → `create`, `modifier` → `update`, `supprimer` → `delete`, `trouver` → `find`, `versResponse` → `toResponse`.

## Constantes

| Avant | Après |
|---|---|
| `CarteFideliteService.POINTS_PAR_PLACE` | `LoyaltyCardService.POINTS_PER_SEAT` |
| `CarteFideliteService.SEUIL_PLACE_OFFERTE` | `LoyaltyCardService.FREE_SEAT_THRESHOLD` |
| `ReservationService.DELAI_ANNULATION_HEURES` | `ReservationService.CANCELLATION_DEADLINE_HOURS` |
| `SeanceService.NETTOYAGE_MINUTES` | `ScreeningService.CLEANING_MINUTES` |
| `TarifService.REDUCTION` | `PricingService.DISCOUNT` |
| `TarifService.AGE_MAXIMUM_TARIF_REDUIT` | `PricingService.REDUCED_RATE_MAX_AGE` |

## DTO

Le nom Java change, la clé JSON de l'API reste la même (`@JsonProperty`).

| DTO | Champ Java (clé JSON inchangée) |
|---|---|
| `ClientRequest` / `ClientResponse` | `lastName` (`nom`), `firstName` (`prenom`), `birthDate` (`dateNaissance`), `student` (`etudiant`), `cardNumber` (`numeroCarte`), `loyaltyPoints` (`pointsFidelite`), `reservationCount` (`nombreReservations`) |
| `FilmRequest` / `FilmResponse` | `title` (`nom`), `releaseYear` (`anneeSortie`), `poster` (`affiche`), `duration` (`duree`) |
| `ScreeningRequest` / `ScreeningResponse` | `startDateTime` (`dateHeureDebut`), `price` (`prix`), `roomId` (`salleId`), `versionLabel` (`versionLibelle`), `filmTitle` (`filmNom`), `roomName` (`salleNom`), `remainingSeats` (`placesRestantes`) |
| `RegistrationRequest` (formulaire, pas de JSON) | `lastName`, `firstName`, `birthDate`, `student`, `password` |

## Attributs de modèle, de session et champs de formulaire

| Type | Avant | Après |
|---|---|---|
| messages flash | `succes`, `erreur` | `success`, `error` |
| session | `clientNom` | `clientName` (`clientId` et `admin` inchangés) |
| modèle | `acteurs`, `acteur` | `actors`, `actor` |
| modèle | `salles`, `salle` | `rooms`, `room` |
| modèle | `seances`, `seance`, `seanceId`, `salleId` | `screenings`, `screening`, `screeningId`, `roomId` |
| modèle | `places`, `placesRestantes` | `remainingSeats` |
| modèle | `idsActeursFilm` | `filmActorIds` |
| modèle | `recherche`, `inscription`, `seuilPlaceOfferte` | `search`, `registration`, `freeSeatThreshold` |
| modèle (planning) | `planning`, `periode`, `debut`, `fin`, `precedent`, `suivant` | `schedule`, `period`, `start`, `end`, `previous`, `next` |
| champs POST | `motDePasse` | `password` (connexion et inscription) |
| champs POST | `seanceId`, `nombrePlaces` | `screeningId`, `seatCount` (réservation) |
| champs POST | `idActeurs` | `actorIds` (modification d'un film) |
| champs POST | `salleId` | `roomId` (formulaire de séance) |

Paramètres d'URL gardés en français : `recherche` (`/clients`, `/api/v1/films`, `/api/v1/clients`), `nom` (`/films/rechercher`), `periode` (`/seances/planning`), `salleId` (`/seances/nouvelle`, `/api/v1/seances`), `seanceId` (`/reservations/nouvelle`).

## Classes CSS et identifiants HTML

| Avant | Après |
|---|---|
| `actif` | `current` (`active` est déjà utilisé par Bootstrap) |
| `retour` | `back-link` |
| `formulaire`, `champ`, `champs-trio` | `form`, `field`, `field-trio` |
| `champ-erreur`, `champ-case` | `field-error`, `checkbox-field` |
| `vide` | `empty` |
| `lignes`, `ligne` | `line-list`, `line` (`row` est déjà utilisé par Bootstrap) |
| `ligne-texte`, `ligne-titre`, `ligne-meta` | `line-text`, `line-title`, `line-meta` |
| `grille-films`, `fiche` | `film-grid`, `film-card` (`card` est déjà utilisé par Bootstrap) |
| `fiche-corps`, `fiche-titre`, `fiche-meta` | `film-card-body`, `film-card-title`, `film-card-meta` |
| `affiche` | `poster` |
| `film-infos`, `film-vignette` | `film-info`, `film-thumb` |
| `bloc`, `bloc-tete`, `lien` | `block`, `block-header`, `link` |
| `liste-acteurs`, `nationalite` | `actor-list`, `nationality` |
| `acteur-entete`, `photo-grande` | `actor-header`, `photo-large` |
| `modif-film`, `panneau-acteurs`, `panneau-tete` | `film-edit`, `actors-panel`, `panel-header` |
| `compteur`, `filtre-acteurs` | `counter`, `actor-filter` |
| `choix-acteurs`, `choix-acteur`, `aucun-resultat` | `actor-choices`, `actor-choice`, `no-result` |
| `message succes`, `message erreur` | `message success`, `message error` |
| `recherche` | `search-bar` |
| `fiche-client`, `infos` | `client-details`, `info-list` |
| `tableau`, `col-reserver` | `data-table`, `reserve-col` (`table` est déjà utilisé par Bootstrap) |
| `accueil`, `nav-compte`, `bienvenue` | `home`, `nav-account`, `welcome` |
| variable `--rouge-logo` | `--logo-red` |
| id `modaleConfirmation`, `modaleTitre`, `modaleMessage`, `modaleConfirmer` | `confirmationModal`, `modalTitle`, `modalMessage`, `modalConfirm` |
| id `compteur-acteurs`, `filtre-acteurs`, `choix-acteurs`, `aucun-resultat` | `actor-counter`, `actor-filter`, `actor-choices`, `no-result` |
| attribut `data-nom` | `data-name` |

## Base de données

Les tables et colonnes ont été renommées (voir « Entités, champs et colonnes »). La base du dépôt `data/appdb.mv.db` est déjà migrée.

Si vous avez gardé votre propre copie de la base, lancez une fois le script `scripts/migration-fr-to-en.sql`, application arrêtée, depuis la racine du dépôt :

```bash
java -cp ~/.m2/repository/com/h2database/h2/2.4.240/h2-2.4.240.jar org.h2.tools.RunScript \
     -url jdbc:h2:file:./data/appdb -user sa -script scripts/migration-fr-to-en.sql
```

Ne démarrez pas la nouvelle version sur une ancienne base avant d'avoir lancé le script : Hibernate (`ddl-auto=update`) créerait des tables anglaises vides à côté des tables françaises, et le script échouerait.
