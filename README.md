# 📚 Mini-Projet JavaFX + JDBC – Gestion Académique Avancée

## 🧾 Description du projet
Ce projet est une application **desktop JavaFX** permettant la **gestion académique avancée** d’un établissement.  
Il a été réalisé dans le cadre d’un **mini-projet d’examen**, avec une architecture claire et des règles métier strictes.

L’application permet de gérer :
- Les **filières**
- Les **étudiants (élèves)**
- Les **cours**
- Les **dossiers administratifs**
- Les relations complexes entre ces entités (1–1, 1–N, N–N)

---

## 🧱 Architecture du projet

```text
ma.examen
 ├── model        → Entités (Eleve, Filiere, Cours, DossierAdministratif)
 ├── dao          → Accès aux données (JDBC, CRUD, transactions)
 ├── util         → Connexion BD, helpers
 ├── controller   → Contrôleurs JavaFX
 ├── view         → Interfaces FXML
 └── MainApp.java → Classe principale JavaFX
 ```


---

## 🚀 Lancement du projet
1. Importer le projet dans **IntelliJ IDEA / Eclipse**
2. Exécuter le script SQL pour créer la base de données
3. Configurer les paramètres de connexion dans `DBConnection`
4. Lancer `MainApp.java`

---

## ⚠️ Difficultés rencontrées
- Gestion des relations **N–N** avec JDBC
- Mise en place des transactions
- Synchronisation entre la base de données et l’interface JavaFX
- Validation des règles métier côté DAO

---

## 👤 Auteur
**Israe Korchi**  
Mini-projet JavaFX & JDBC
