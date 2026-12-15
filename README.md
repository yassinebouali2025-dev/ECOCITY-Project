# KHOBZETNA — Zéro gaspillage de pain

Projet intégré COO – POO · ECOCITY · 2BI.
Application de bureau Java/JavaFX qui met en relation des **donateurs** (boulangeries, ménages) et des
**receveurs** (associations, éleveurs, composteurs) pour valoriser le pain non consommé.
Voir le cahier de conception dans `docs/`.

## Lancer l'application

Prérequis : **JDK 17 ou plus** et **Maven**.

```bash
mvn javafx:run      # lancer l'application
mvn test            # lancer les tests des règles de gestion (RG1 à RG10)
```

Dans un IDE (IntelliJ / Eclipse) sans Maven : ajouter le SDK JavaFX, classe principale `khobzetna.Main`,
options VM : `--module-path <chemin/javafx/lib> --add-modules javafx.controls,javafx.fxml`.

## Comptes de démonstration

| Profil | Email | Mot de passe |
|---|---|---|
| Boulangerie | baraka@demo.tn | 1234 |
| Ménage | menage@demo.tn | 1234 |
| Association | assoc@demo.tn | 1234 |
| Éleveur (Monastir) | eleveur@demo.tn | 1234 |
| Éleveur (Sousse) | eleveur2@demo.tn | 1234 |
| Composteur | compost@demo.tn | 1234 |
| Administrateur | admin@khobzetna.tn | admin |

Les données sont conservées en mémoire (réinitialisées à chaque lancement).

## Organisation

```
src/main/java/khobzetna/modele/      classes métier (Utilisateur, Donateur, Receveur, LotPain, Collecte, Gestionnaires...)
src/main/java/khobzetna/controleur/  contrôleurs JavaFX, AppContext, Navigation
src/main/java/khobzetna/Main.java    point d'entrée
src/main/resources/khobzetna/vue/  écrans FXML + style.css
src/test/java/   tests JUnit 5
docs/            cahier de conception, diagrammes PlantUML
```

## Écrans

1. Connexion / Inscription (`login.fxml`)
2. Déclarer un lot + historique + éco-points (`declaration.fxml`)
3. Lots disponibles / Réservation / Collectes (`lots.fxml`)
4. Tableau de bord d'impact (`dashboard.fxml`)
5. Gestion des utilisateurs (`utilisateurs.fxml`) et Mon profil (`profil.fxml`)

## Concepts POO

- **Encapsulation** : attributs privés, `setPoidsKg()` refuse un poids ≤ 0, `ajouterPoints()` refuse un nombre négatif,
  mot de passe stocké sous forme de hash SHA-256, changement de statut d'un lot réservé au package `modele`.
- **Héritage** : `Utilisateur → Donateur → Boulangerie / Menage`, `Utilisateur → Receveur → Association / Eleveur / Composteur`,
  `LotPain → LotPainFrais / LotPainSec / LotPainAbime`.
- **Polymorphisme** : `GestionnaireLots` appelle `determinerDestination()`, `calculerEcoPoints()`, `calculerImpactCO2()`,
  `estPerime()` sur des `LotPain` sans connaître leur type réel ; `getRole()`, `afficherProfil()`, `getFiliere()` redéfinies.
- **Interfaces** : `Notifiable` (notifications aux utilisateurs), `Valorisable` (impact des lots), `Planifiable` (collectes).
