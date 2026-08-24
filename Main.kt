package com.example.cgpacalculator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.util.Locale

// ---------------------------------------------------------
// DATA CLASSES
// ---------------------------------------------------------

data class Subject(
    val id: Long,
    val name: String = "",
    val credits: String = "3",
    val grade: String = "A"
)

data class Semester(
    val id: Long,
    val name: String,
    val gpa: String = "",
    val credits: String = ""
)

// ---------------------------------------------------------
// MAIN ACTIVITY
// ---------------------------------------------------------

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                GPACalculatorApp()
            }
        }
    }
}

// ---------------------------------------------------------
// MAIN APP
// ---------------------------------------------------------

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GPACalculatorApp() {

    var selectedTab by remember { mutableStateOf(0) }

    // -------------------------
    // SUBJECTS
    // -------------------------

    var subjects by remember {
        mutableStateOf(
            listOf(
                Subject(
                    id = System.nanoTime(),
                    name = "",
                    credits = "3",
                    grade = "A"
                )
            )
        )
    }

    // -------------------------
    // SEMESTERS
    // -------------------------

    var semesters by remember {
        mutableStateOf<List<Semester>>(emptyList())
    }

    // -------------------------
    // GPA RESULT
    // -------------------------

    var semesterGPA by remember {
        mutableStateOf(0.0)
    }

    var semesterCredits by remember {
        mutableStateOf(0.0)
    }

    var gpaCalculated by remember {
        mutableStateOf(false)
    }

    // -------------------------
    // CGPA RESULT
    // -------------------------

    var overallCGPA by remember {
        mutableStateOf(0.0)
    }

    var overallCredits by remember {
        mutableStateOf(0.0)
    }

    var cgpaCalculated by remember {
        mutableStateOf(false)
    }

    // ---------------------------------------------------------
    // UET GRADE POINT SCALE
    // ---------------------------------------------------------

    val gradePoints = mapOf(
        "A+" to 4.0,
        "A" to 4.0,
        "A-" to 3.7,
        "B+" to 3.3,
        "B" to 3.0,
        "B-" to 2.7,
        "C+" to 2.3,
        "C" to 2.0,
        "C-" to 1.7,
        "D+" to 1.3,
        "D" to 1.0,
        "F" to 0.0
    )

    // ---------------------------------------------------------
    // GPA CALCULATION
    // ---------------------------------------------------------

    fun calculateSemesterGPA() {

        var totalQualityPoints = 0.0
        var totalCredits = 0.0

        subjects.forEach { subject ->

            val credits = subject.credits
                .trim()
                .toDoubleOrNull()

            val points = gradePoints[subject.grade]

            // Ignore invalid/empty entries
            if (credits != null &&
                credits > 0.0 &&
                points != null
            ) {

                totalQualityPoints += credits * points
                totalCredits += credits
            }
        }

        semesterCredits = totalCredits

        semesterGPA =
            if (totalCredits > 0.0) {
                (totalQualityPoints / totalCredits)
                    .coerceIn(0.0, 4.0)
            } else {
                0.0
            }

        gpaCalculated = true
    }

    // ---------------------------------------------------------
    // CGPA CALCULATION
    // ---------------------------------------------------------

    fun calculateOverallCGPA() {

        var totalQualityPoints = 0.0
        var totalCredits = 0.0

        semesters.forEach { semester ->

            val gpa = semester.gpa
                .trim()
                .toDoubleOrNull()

            val credits = semester.credits
                .trim()
                .toDoubleOrNull()

            if (
                gpa != null &&
                credits != null &&
                gpa in 0.0..4.0 &&
                credits > 0.0
            ) {

                totalQualityPoints += gpa * credits
                totalCredits += credits
            }
        }

        overallCredits = totalCredits

        overallCGPA =
            if (totalCredits > 0.0) {
                (totalQualityPoints / totalCredits)
                    .coerceIn(0.0, 4.0)
            } else {
                0.0
            }

        cgpaCalculated = true
    }

    // ---------------------------------------------------------
    // UI
    // ---------------------------------------------------------

    Scaffold(

        topBar = {

            TopAppBar(
                title = {
                    Text(
                        text = "GPA & CGPA Calculator",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }

    ) { paddingValues ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {

            // -------------------------------------------------
            // TABS
            // -------------------------------------------------

            TabRow(
                selectedTabIndex = selectedTab
            ) {

                Tab(
                    selected = selectedTab == 0,
                    onClick = {
                        selectedTab = 0
                    },
                    text = {
                        Text("Semester GPA")
                    }
                )

                Tab(
                    selected = selectedTab == 1,
                    onClick = {
                        selectedTab = 1
                    },
                    text = {
                        Text("Overall CGPA")
                    }
                )
            }

            // -------------------------------------------------
            // GPA SCREEN
            // -------------------------------------------------

            if (selectedTab == 0) {

                SemesterGPAScreen(

                    subjects = subjects,

                    semesterGPA = semesterGPA,

                    semesterCredits = semesterCredits,

                    gpaCalculated = gpaCalculated,

                    onAddSubject = {

                        subjects = subjects + Subject(
                            id = System.nanoTime(),
                            name = "",
                            credits = "3",
                            grade = "A"
                        )
                    },

                    onUpdateSubject = { updatedSubject ->

                        subjects = subjects.map {

                            if (it.id == updatedSubject.id) {
                                updatedSubject
                            } else {
                                it
                            }
                        }
                    },

                    onDeleteSubject = { subjectId ->

                        if (subjects.size > 1) {

                            subjects = subjects.filter {
                                it.id != subjectId
                            }
                        }
                    },

                    onCalculate = {
                        calculateSemesterGPA()
                    }
                )

            } else {

                // -------------------------------------------------
                // CGPA SCREEN
                // -------------------------------------------------

                OverallCGPAScreen(

                    semesters = semesters,

                    overallCGPA = overallCGPA,

                    overallCredits = overallCredits,

                    cgpaCalculated = cgpaCalculated,

                    onAddSemester = {

                        val newSemesterNumber =
                            semesters.size + 1

                        semesters = semesters + Semester(
                            id = System.nanoTime(),
                            name = "Semester $newSemesterNumber",
                            gpa = "",
                            credits = ""
                        )
                    },

                    onDeleteSemester = { semesterId ->

                        semesters = semesters.filter {
                            it.id != semesterId
                        }

                        // Recalculate automatically after deletion
                        calculateOverallCGPA()
                    },

                    onUpdateSemester = { updatedSemester ->

                        semesters = semesters.map {

                            if (it.id == updatedSemester.id) {
                                updatedSemester
                            } else {
                                it
                            }
                        }
                    },

                    onCalculate = {
                        calculateOverallCGPA()
                    }
                )
            }
        }
    }
}

// =========================================================
// GPA SCREEN
// =========================================================

@Composable
fun SemesterGPAScreen(

    subjects: List<Subject>,

    semesterGPA: Double,

    semesterCredits: Double,

    gpaCalculated: Boolean,

    onAddSubject: () -> Unit,

    onUpdateSubject: (Subject) -> Unit,

    onDeleteSubject: (Long) -> Unit,

    onCalculate: () -> Unit

) {

    LazyColumn(

        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)

    ) {

        // -----------------------------------------------------
        // HEADER
        // -----------------------------------------------------

        item {

            Text(
                text = "Semester GPA",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text = "Enter your subjects, credit hours and grades."
            )

            Spacer(
                modifier = Modifier.height(16.dp)
            )
        }

        // -----------------------------------------------------
        // SUBJECTS
        // -----------------------------------------------------

        items(
            items = subjects,
            key = { it.id }
        ) { subject ->

            SubjectCard(

                subject = subject,

                onUpdate = {
                    onUpdateSubject(it)
                },

                onDelete = {
                    onDeleteSubject(subject.id)
                }
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )
        }

        // -----------------------------------------------------
        // BUTTONS + RESULT
        // -----------------------------------------------------

        item {

            OutlinedButton(

                onClick = onAddSubject,

                modifier = Modifier
                    .fillMaxWidth()

            ) {

                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Subject"
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text("Add Subject")
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            Button(

                onClick = onCalculate,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)

            ) {

                Icon(
                    imageVector = Icons.Default.Calculate,
                    contentDescription = "Calculate GPA"
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(
                    text = "Calculate GPA",
                    fontSize = 17.sp
                )
            }

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            // -------------------------------------------------
            // RESULT CARD
            // -------------------------------------------------

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally

                ) {

                    Text(
                        text = "Semester GPA",
                        fontSize = 18.sp
                    )

                    Spacer(
                        modifier = Modifier.height(5.dp)
                    )

                    Text(

                        text =
                            if (gpaCalculated) {
                                formatNumber(semesterGPA)
                            } else {
                                "—"
                            },

                        fontSize = 42.sp,

                        fontWeight = FontWeight.Bold,

                        color =
                            MaterialTheme.colorScheme.primary
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text =
                            "Total Credits: ${
                                formatOneDecimal(semesterCredits)
                            }"
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(30.dp)
            )
        }
    }
}

// =========================================================
// SUBJECT CARD
// =========================================================

@Composable
fun SubjectCard(

    subject: Subject,

    onUpdate: (Subject) -> Unit,

    onDelete: () -> Unit

) {

    val grades = listOf(
        "A+",
        "A",
        "A-",
        "B+",
        "B",
        "B-",
        "C+",
        "C",
        "C-",
        "D+",
        "D",
        "F"
    )

    var gradeMenuExpanded by remember {
        mutableStateOf(false)
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            // -------------------------------------------------
            // TITLE + DELETE
            // -------------------------------------------------

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Text(

                    text = "Subject",

                    fontWeight = FontWeight.Bold,

                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = onDelete
                ) {

                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Subject"
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(8.dp)
            )

            // -------------------------------------------------
            // SUBJECT NAME
            // -------------------------------------------------

            OutlinedTextField(

                value = subject.name,

                onValueChange = {

                    onUpdate(
                        subject.copy(
                            name = it
                        )
                    )
                },

                label = {
                    Text("Subject Name")
                },

                placeholder = {
                    Text("e.g. Mathematics")
                },

                modifier = Modifier.fillMaxWidth(),

                singleLine = true
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            // -------------------------------------------------
            // CREDIT HOURS
            // -------------------------------------------------

            OutlinedTextField(

                value = subject.credits,

                onValueChange = { value ->

                    // Allow only numbers and one decimal point
                    if (
                        value.isEmpty() ||
                        value.matches(
                            Regex("^\\d{0,2}(\\.\\d{0,2})?$")
                        )
                    ) {

                        onUpdate(
                            subject.copy(
                                credits = value
                            )
                        )
                    }
                },

                label = {
                    Text("Credit Hours")
                },

                placeholder = {
                    Text("e.g. 3")
                },

                modifier = Modifier.fillMaxWidth(),

                singleLine = true
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            // -------------------------------------------------
            // GRADE DROPDOWN
            // -------------------------------------------------

            Box(
                modifier = Modifier.fillMaxWidth()
            ) {

                OutlinedButton(

                    onClick = {
                        gradeMenuExpanded = true
                    },

                    modifier = Modifier.fillMaxWidth()

                ) {

                    Text(
                        text = "Grade: ${subject.grade}",
                        fontSize = 16.sp
                    )
                }

                DropdownMenu(

                    expanded = gradeMenuExpanded,

                    onDismissRequest = {
                        gradeMenuExpanded = false
                    }

                ) {

                    grades.forEach { grade ->

                        DropdownMenuItem(

                            text = {
                                Text(grade)
                            },

                            onClick = {

                                onUpdate(
                                    subject.copy(
                                        grade = grade
                                    )
                                )

                                gradeMenuExpanded = false
                            }
                        )
                    }
                }
            }
        }
    }
}

// =========================================================
// CGPA SCREEN
// =========================================================

@Composable
fun OverallCGPAScreen(

    semesters: List<Semester>,

    overallCGPA: Double,

    overallCredits: Double,

    cgpaCalculated: Boolean,

    onAddSemester: () -> Unit,

    onDeleteSemester: (Long) -> Unit,

    onUpdateSemester: (Semester) -> Unit,

    onCalculate: () -> Unit

) {

    LazyColumn(

        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)

    ) {

        // -----------------------------------------------------
        // HEADER
        // -----------------------------------------------------

        item {

            Text(
                text = "Overall CGPA",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(
                modifier = Modifier.height(6.dp)
            )

            Text(
                text =
                    "Enter each semester's GPA and total credit hours."
            )

            Spacer(
                modifier = Modifier.height(18.dp)
            )

            // -------------------------------------------------
            // CGPA RESULT CARD
            // -------------------------------------------------

            Card(
                modifier = Modifier.fillMaxWidth()
            ) {

                Column(

                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),

                    horizontalAlignment =
                        Alignment.CenterHorizontally

                ) {

                    Text(
                        text = "Current CGPA",
                        fontSize = 18.sp
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(

                        text =
                            if (cgpaCalculated) {
                                formatNumber(overallCGPA)
                            } else {
                                "—"
                            },

                        fontSize = 44.sp,

                        fontWeight = FontWeight.Bold,

                        color =
                            MaterialTheme.colorScheme.primary
                    )

                    Spacer(
                        modifier = Modifier.height(6.dp)
                    )

                    Text(
                        text =
                            "Total Credits: ${
                                formatOneDecimal(overallCredits)
                            }"
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(18.dp)
            )
        }

        // -----------------------------------------------------
        // SEMESTERS
        // -----------------------------------------------------

        items(

            items = semesters,

            key = { it.id }

        ) { semester ->

            SemesterCard(

                semester = semester,

                onUpdate = {
                    onUpdateSemester(it)
                },

                onDelete = {
                    onDeleteSemester(semester.id)
                }
            )

            Spacer(
                modifier = Modifier.height(12.dp)
            )
        }

        // -----------------------------------------------------
        // BUTTONS
        // -----------------------------------------------------

        item {

            OutlinedButton(

                onClick = onAddSemester,

                modifier = Modifier.fillMaxWidth()

            ) {

                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Semester"
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text("Add Semester")
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            Button(

                onClick = onCalculate,

                modifier = Modifier
                    .fillMaxWidth()
                    .height(55.dp)

            ) {

                Icon(
                    imageVector = Icons.Default.Calculate,
                    contentDescription = "Calculate CGPA"
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(
                    text = "Calculate CGPA",
                    fontSize = 17.sp
                )
            }

            Spacer(
                modifier = Modifier.height(25.dp)
            )
        }
    }
}

// =========================================================
// SEMESTER CARD
// =========================================================

@Composable
fun SemesterCard(

    semester: Semester,

    onUpdate: (Semester) -> Unit,

    onDelete: () -> Unit

) {

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {

        Column(
            modifier = Modifier.padding(16.dp)
        ) {

            // -------------------------------------------------
            // TITLE + DELETE
            // -------------------------------------------------

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Text(

                    text = semester.name,

                    fontWeight = FontWeight.Bold,

                    fontSize = 18.sp,

                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = onDelete
                ) {

                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Semester"
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            // -------------------------------------------------
            // SEMESTER GPA
            // -------------------------------------------------

            OutlinedTextField(

                value = semester.gpa,

                onValueChange = { value ->

                    if (
                        value.isEmpty() ||
                        value.matches(
                            Regex("^\\d{0,1}(\\.\\d{0,3})?$")
                        )
                    ) {

                        onUpdate(
                            semester.copy(
                                gpa = value
                            )
                        )
                    }
                },

                label = {
                    Text("Semester GPA")
                },

                placeholder = {
                    Text("e.g. 3.94")
                },

                supportingText = {
                    Text("Allowed range: 0.00 – 4.00")
                },

                modifier = Modifier.fillMaxWidth(),

                singleLine = true
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            // -------------------------------------------------
            // SEMESTER CREDITS
            // -------------------------------------------------

            OutlinedTextField(

                value = semester.credits,

                onValueChange = { value ->

                    if (
                        value.isEmpty() ||
                        value.matches(
                            Regex("^\\d{0,2}(\\.\\d{0,2})?$")
                        )
                    ) {

                        onUpdate(
                            semester.copy(
                                credits = value
                            )
                        )
                    }
                },

                label = {
                    Text("Semester Credits")
                },

                placeholder = {
                    Text("e.g. 17")
                },

                modifier = Modifier.fillMaxWidth(),

                singleLine = true
            )

            Spacer(
                modifier = Modifier.height(10.dp)
            )

            // -------------------------------------------------
            // SUMMARY
            // -------------------------------------------------

            val gpa =
                semester.gpa.toDoubleOrNull()

            val credits =
                semester.credits.toDoubleOrNull()

            if (
                gpa != null &&
                credits != null &&
                gpa in 0.0..4.0 &&
                credits > 0
            ) {

                Text(

                    text =
                        "GPA: ${formatNumber(gpa)}  •  Credits: ${
                            formatOneDecimal(credits)
                        }",

                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// =========================================================
// FORMATTING FUNCTIONS
// =========================================================

fun formatNumber(value: Double): String {

    return String.format(
        Locale.US,
        "%.2f",
        value
    )
}

fun formatOneDecimal(value: Double): String {

    return String.format(
        Locale.US,
        "%.1f",
        value
    )
}
