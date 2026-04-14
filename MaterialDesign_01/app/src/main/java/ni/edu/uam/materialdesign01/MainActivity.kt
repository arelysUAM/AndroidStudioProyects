package ni.edu.uam.materialdesign01

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            TaskUSTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MainScreen()
                }
            }
        }
    }
}

//////////////////////////////////////////////////////
//THEME (Material Design 3)
//////////////////////////////////////////////////////

private val PinkPrimary = Color(0xFFD81B60)
private val PinkSecondary = Color(0xFFF48FB1)
private val PinkBackground = Color(0xFFFFF1F5)
private val PinkSurface = Color(0xFFFFE4EC)

private val PinkColorScheme = lightColorScheme(
    primary = PinkPrimary,
    onPrimary = Color.White,
    secondary = PinkSecondary,
    onSecondary = Color.Black,
    background = PinkBackground,
    onBackground = Color(0xFF3A0D1E),
    surface = PinkSurface,
    onSurface = Color(0xFF3A0D1E),
    primaryContainer = Color(0xFFF8BBD0)
)

@Composable
fun TaskUSTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PinkColorScheme,
        typography = Typography(
            headlineSmall = TextStyle(fontWeight = FontWeight.Bold),
            titleMedium = TextStyle(fontWeight = FontWeight.SemiBold)
        ),
        shapes = Shapes(
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(24.dp)
        ),
        content = content
    )
}

//////////////////////////////////////////////////////
// MODELO
//////////////////////////////////////////////////////

data class Task(
    val title: String,
    val description: String,
    val status: String
)

//////////////////////////////////////////////////////
// UI PRINCIPAL
//////////////////////////////////////////////////////

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {

    var titleInput by remember { mutableStateOf("") }
    var descInput by remember { mutableStateOf("") }
    var dateInput by remember { mutableStateOf("Seleccionar fecha") }
    var timeInput by remember { mutableStateOf("Seleccionar hora") }

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }

    var taskList by remember { mutableStateOf(listOf<Task>()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("TaskUS") }
            )
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            // FORMULARIO
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    elevation = CardDefaults.cardElevation(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {

                    Column(modifier = Modifier.padding(16.dp)) {

                        Text("Nueva tarea")

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            label = { Text("Título") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = descInput,
                            onValueChange = { descInput = it },
                            label = { Text("Descripción") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        //BOTÓN FECHA
                        Button(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(dateInput)
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        //BOTÓN HORA
                        Button(
                            onClick = { showTimePicker = true },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(timeInput)
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                if (titleInput.isNotBlank()) {
                                    taskList = taskList + Task(
                                        title = titleInput,
                                        description = "$descInput\n📅 $dateInput ⏰ $timeInput",
                                        status = "Espera"
                                    )
                                    titleInput = ""
                                    descInput = ""
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Agregar tarea")
                        }
                    }
                }
            }

            // LISTA DE TAREAS
            items(taskList) { task ->
                TaskItem(task = task) {
                    taskList = taskList.map {
                        if (it == task) {
                            it.copy(status = nextStatus(it.status))
                        } else it
                    }
                }
            }
        }
    }

    //////////////////////////////////////////////
    // DATE PICKER
    //////////////////////////////////////////////

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState()

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                Button(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        dateInput = java.text.SimpleDateFormat("dd/MM/yyyy")
                            .format(java.util.Date(it))
                    }
                    showDatePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                Button(onClick = { showDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    //////////////////////////////////////////////
    // TIME PICKER
    //////////////////////////////////////////////

    if (showTimePicker) {
        val timeState = rememberTimePickerState()

        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            confirmButton = {
                Button(onClick = {
                    timeInput = "${timeState.hour}:${timeState.minute}"
                    showTimePicker = false
                }) { Text("OK") }
            },
            dismissButton = {
                Button(onClick = { showTimePicker = false }) {
                    Text("Cancelar")
                }
            },
            text = {
                TimePicker(state = timeState)
            }
        )
    }
}

@Composable
fun TaskItem(task: Task, onStatusChange: () -> Unit) {

    val statusColor = when (task.status) {
        "Espera" -> MaterialTheme.colorScheme.secondary
        "En proceso" -> MaterialTheme.colorScheme.primary
        else -> Color(0xFF4CAF50)
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(6.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(text = task.description)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Estado: ${task.status}",
                color = statusColor
            )

            Spacer(modifier = Modifier.height(10.dp))

            Button(onClick = onStatusChange) {
                Text("Cambiar estado")
            }
        }
    }
}
fun nextStatus(current: String): String {
    return when (current) {
        "Espera" -> "En proceso"
        "En proceso" -> "Finalizado"
        else -> "Espera"
    }
}