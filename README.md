# 🎓 Room School App

Une application Android avancée de gestion scolaire utilisant **Room Database**, **Foreign Keys** et **Jetpack Compose**.

## 📋 Fonctionnalités

- 👤 Ajouter et gérer des élèves
- 📊 Attribuer des notes aux élèves
- 🔗 Relation Foreign Key (Notes → Élèves)
- 📈 Suppression en cascade automatique
- ⚡ Observations réactives avec Flow

## 🛠️ Technologies

- **Room**: ORM avec Foreign Keys et CASCADE
- **Jetpack Compose**: UI moderne
- **Kotlin Coroutines**: Programmation asynchrone
- **Flow**: Observation réactive des données

## 🚀 Mise en route

```bash
chmod +x gradlew
./gradlew build
./gradlew installDebug
```

## 📁 Structure du projet

```
app/src/main/
├── java/com/example/schoolnote/
│   ├── SchoolSchema.kt  # Entities (Student, Grade), DAO, Database
│   └── MainActivity.kt   # UI Compose avancée
└── AndroidManifest.xml
```

## 🔑 Concepts avancés

### Entités

- **Student**: Élève avec `studentId` (clé primaire)
- **Grade**: Note avec:
  - `gradeId` (clé primaire)
  - `ownerId` (clé étrangère → Student.studentId)
  - Suppression CASCADE: si l'élève est supprimé, ses notes aussi

### Requêtes DAO

```kotlin
@Query("SELECT * FROM Grade WHERE ownerId = :sId")
fun getGradesForStudent(sId: Int): Flow<List<Grade>>
```

## 📚 Apprentissage

Ce projet implémente l'exemple du PDF "Room Kotlin Partie 2" avec:
- Deux entités liées par Foreign Key
- Relation parent-enfant avec CASCADE
- UI montrant l'impact des relations
- Gestion complète du cycle de vie

## 🔗 Ressources

- [Room Foreign Keys](https://developer.android.com/training/data-storage/room/relationships)
- [Jetpack Compose](https://developer.android.com/compose)
- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
