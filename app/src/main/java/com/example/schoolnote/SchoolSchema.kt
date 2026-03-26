package com.example.schoolnote

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Delete
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

// --- TABLE 1 : L'ÉLÈVE ---
@Entity
data class Student(
    @PrimaryKey(autoGenerate = true) val studentId: Int = 0,
    val name: String
)

// --- TABLE 2 : LA NOTE ---
@Entity(
    foreignKeys = [
        ForeignKey(
            entity = Student::class,          // Table parente
            parentColumns = ["studentId"],    // Clé dans la table Student
            childColumns = ["ownerId"],       // Clé ici dans la table Grade
            onDelete = ForeignKey.CASCADE     // Si l'élève est supprimé, ses notes aussi
        )
    ]
)
data class Grade(
    @PrimaryKey(autoGenerate = true) val gradeId: Int = 0,
    val ownerId: Int, // L'ID de l'élève à qui appartient la note
    val value: Int    // La note (ex: 15)
)

@Dao
interface SchoolDao {
    @Insert
    suspend fun insertStudent(student: Student)

    @Insert
    suspend fun insertGrade(grade: Grade)

    @Query("SELECT * FROM Student")
    fun getAllStudents(): Flow<List<Student>>

    // Récupérer les notes d'un élève spécifique
    @Query("SELECT * FROM Grade WHERE ownerId = :sId")
    fun getGradesForStudent(sId: Int): Flow<List<Grade>>

    @Delete
    suspend fun deleteStudent(student: Student)

    @Delete
    suspend fun deleteGrade(grade: Grade)
}

@Database(entities = [Student::class, Grade::class], version = 1)
abstract class SchoolDb : RoomDatabase() {
    abstract fun dao(): SchoolDao
}
