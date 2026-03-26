package com.example.schoolnote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Divider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.room.Room
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var schoolDb: SchoolDb

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Initialiser la base de données Room
        schoolDb = Room.databaseBuilder(
            applicationContext,
            SchoolDb::class.java,
            "school_database"
        ).build()

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SchoolScreen(schoolDb.dao())
                }
            }
        }
    }
}

@Composable
fun SchoolScreen(schoolDao: SchoolDao) {
    val scope = rememberCoroutineScope()
    val newStudentName = remember { mutableStateOf("") }
    val newGradeValue = remember { mutableStateOf("") }
    val selectedStudentId = remember { mutableStateOf<Int?>(null) }
    val students = schoolDao.getAllStudents().collectAsState(emptyList())

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text("🎓 Room School Manager", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        // Section pour ajouter un élève
        Text("Ajouter un élève", style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextField(
                value = newStudentName.value,
                onValueChange = { newStudentName.value = it },
                label = { Text("Nom de l'élève") },
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            )
            Button(
                onClick = {
                    if (newStudentName.value.isNotBlank()) {
                        scope.launch {
                            schoolDao.insertStudent(Student(name = newStudentName.value))
                            newStudentName.value = ""
                        }
                    }
                }
            ) {
                Text("Ajouter")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Divider()
        Spacer(modifier = Modifier.height(16.dp))

        // Liste des élèves avec leurs notes
        Text("${students.value.size} élève(s)", style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(8.dp))

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            items(students.value) { student ->
                StudentItem(student, schoolDao, scope) {
                    selectedStudentId.value = student.studentId
                }
                Spacer(modifier = Modifier.height(8.dp))
                
                // Afficher les notes de cet élève si sélectionné
                if (selectedStudentId.value == student.studentId) {
                    GradesList(student.studentId, schoolDao, scope)
                    
                    // Section pour ajouter une note
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextField(
                            value = newGradeValue.value,
                            onValueChange = { newGradeValue.value = it },
                            label = { Text("Note (0-20)") },
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        )
                        Button(
                            onClick = {
                                newGradeValue.value.toIntOrNull()?.let { gradeValue ->
                                    scope.launch {
                                        schoolDao.insertGrade(
                                            Grade(ownerId = student.studentId, value = gradeValue)
                                        )
                                        newGradeValue.value = ""
                                    }
                                }
                            }
                        ) {
                            Text("Ajouter")
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Divider()
                }
            }
        }
    }
}

@Composable
fun StudentItem(
    student: Student,
    schoolDao: SchoolDao,
    scope: kotlinx.coroutines.CoroutineScope,
    onSelect: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .clickable { onSelect() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text("👤 ${student.name} (ID: ${student.studentId})")
        }
        IconButton(
            onClick = {
                scope.launch {
                    schoolDao.deleteStudent(student)
                }
            }
        ) {
            Text("🗑️")
        }
    }
}

@Composable
fun GradesList(studentId: Int, schoolDao: SchoolDao, scope: kotlinx.coroutines.CoroutineScope) {
    val grades = schoolDao.getGradesForStudent(studentId).collectAsState(emptyList())

    Column(modifier = Modifier.padding(start = 32.dp, top = 8.dp, bottom = 8.dp)) {
        Text("Notes de l'élève:", style = MaterialTheme.typography.bodySmall)
        if (grades.value.isEmpty()) {
            Text("Aucune note", style = MaterialTheme.typography.bodySmall)
        } else {
            grades.value.forEach { grade ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("  ✓ Note: ${grade.value}/20")
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            scope.launch {
                                schoolDao.deleteGrade(grade)
                            }
                        }
                    ) {
                        Text("✕")
                    }
                }
            }
        }
    }
}
