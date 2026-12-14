
package com.example.myapplication.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import com.example.myapplication.data.Habit
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.horizontalScroll
import android.app.TimePickerDialog
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalContext
import com.example.myapplication.notifications.HabitReminderScheduler
private val Purple = Color(0xFF7865D7)
private val LightPurple = Color(0xFFEDE9FF)
private val Green = Color(0xFF4CAF80)

private fun dateToString(calendar: Calendar): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US)
        .format(calendar.time)
}

private fun formatDate(date: String): String {
    return try {
        val parsed = SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)
        SimpleDateFormat("d MMMM yyyy", Locale("ru")).format(parsed!!)
    } catch (e: Exception) {
        date
    }
}

private fun monthName(calendar: Calendar): String {
    return SimpleDateFormat("LLLL yyyy", Locale("ru"))
        .format(calendar.time)
        .replaceFirstChar { it.uppercase() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitListScreen(
    navController: NavHostController,
    viewModel: MainViewModel
) {
    val habits by viewModel.habits.observeAsState(emptyList())
    val context = LocalContext.current

    val today = remember { Calendar.getInstance() }

    var selectedDate by remember {
        mutableStateOf(dateToString(today))
    }

    var displayedMonth by remember {
        mutableStateOf(
            Calendar.getInstance().apply {
                set(Calendar.DAY_OF_MONTH, 1)
            }
        )
    }

    var showDialog by remember { mutableStateOf(false) }
    var editingHabit by remember { mutableStateOf<Habit?>(null) }
    var selectedCategory by remember {
        mutableStateOf("Все")
    }

    val categories = listOf(
        "Все",
        "Учёба",
        "Спорт",
        "Здоровье",
        "Уход за собой",
        "Личное"
    )

    val selectedHabits = habits.filter {
        it.date == selectedDate &&
                (selectedCategory == "Все" || it.category == selectedCategory)
    }

    val completed = selectedHabits.count { it.isCompleted }
    val total = selectedHabits.size

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Мои привычки",
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = Purple,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Добавить")
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {

            // Заголовок календаря

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    monthName(displayedMonth),
                    fontSize = 21.sp,
                    fontWeight = FontWeight.Bold
                )

                Row {
                    IconButton(onClick = {
                        displayedMonth = (displayedMonth.clone() as Calendar).apply {
                            add(Calendar.MONTH, -1)
                        }
                    }) {
                        Icon(
                            Icons.Default.KeyboardArrowLeft,
                            contentDescription = "Предыдущий месяц"
                        )
                    }

                    IconButton(onClick = {
                        displayedMonth = (displayedMonth.clone() as Calendar).apply {
                            add(Calendar.MONTH, 1)
                        }
                    }) {
                        Icon(
                            Icons.Default.KeyboardArrowRight,
                            contentDescription = "Следующий месяц"
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // Дни недели

            val weekdays = listOf("Пн", "Вт", "Ср", "Чт", "Пт", "Сб", "Вс")

            Row(modifier = Modifier.fillMaxWidth()) {
                weekdays.forEach { day ->
                    Box(
                        modifier = Modifier.weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            day,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Сетка календаря

            val firstDay = (displayedMonth.get(Calendar.DAY_OF_WEEK) + 5) % 7
            val daysInMonth = displayedMonth.getActualMaximum(Calendar.DAY_OF_MONTH)

            for (week in 0 until 6) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    for (dayIndex in 0 until 7) {

                        val dayNumber = week * 7 + dayIndex - firstDay + 1

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.85f),
                            contentAlignment = Alignment.Center
                        ) {
                            if (dayNumber in 1..daysInMonth) {

                                val dayCalendar =
                                    displayedMonth.clone() as Calendar

                                dayCalendar.set(Calendar.DAY_OF_MONTH, dayNumber)

                                val dateString = dateToString(dayCalendar)

                                val isSelected = selectedDate == dateString
                                val isToday = dateString == dateToString(today)

                                val hasHabits = habits.any {
                                    it.date == dateString
                                }

                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(
                                            if (isSelected) LightPurple
                                            else Color.Transparent
                                        )
                                        .clickable {
                                            selectedDate = dateString
                                        }
                                ) {

                                    Text(
                                        dayNumber.toString(),
                                        fontWeight = if (isSelected || isToday)
                                            FontWeight.Bold
                                        else FontWeight.Normal,
                                        color = if (isSelected) Purple
                                        else MaterialTheme.colorScheme.onSurface
                                    )

                                    if (hasHabits) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 3.dp)
                                                .size(5.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (isSelected) Purple else Green
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // Выбранная дата

            Text(
                formatDate(selectedDate),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))

            Text(
                "Категории",
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categories.forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = {
                            selectedCategory = category
                        },
                        label = {
                            Text(category)
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = LightPurple,
                            selectedLabelColor = Purple
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Spacer(Modifier.height(6.dp))

            Text(
                if (total == 0) "Планов пока нет"
                else "Выполнено $completed из $total",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(16.dp))

            // Прогресс выбранного дня

            if (total > 0) {
                LinearProgressIndicator(
                    progress = { completed.toFloat() / total },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = Green,
                    trackColor = LightPurple
                )

                Spacer(Modifier.height(16.dp))
            }

            // Список привычек

            if (selectedHabits.isEmpty()) {

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("✨", fontSize = 32.sp)

                        Spacer(Modifier.height(8.dp))

                        Text(
                            "На этот день пока нет привычек",
                            fontWeight = FontWeight.Medium
                        )

                        Text(
                            "Нажми +, чтобы добавить первую",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 13.sp
                        )
                    }
                }

            } else {

                selectedHabits.forEach { habit ->
                    HabitCard(
                        habit = habit,
                        onToggle = { viewModel.toggleHabit(habit) },
                        onDelete = { viewModel.deleteHabit(habit) },
                        onEdit = { editingHabit = habit }
                    )

                    Spacer(Modifier.height(10.dp))
                }
            }

            Spacer(Modifier.height(80.dp))
        }
    }

    if (showDialog) {
        AddHabitDialog(
            initialDate = selectedDate,
            onDismiss = { showDialog = false },
            onAdd = { title, desc, date, category, reminderEnabled, reminderTime ->

                val success = viewModel.addHabit(title, desc, date, category)

                if (success) {
                    if (reminderEnabled) {
                        val newHabit = viewModel.habits.value
                            ?.lastOrNull { it.title == title.trim() && it.date == date }

                        if (newHabit != null) {
                            val parts = reminderTime.split(":")
                            val now = Calendar.getInstance()

                            val target = Calendar.getInstance().apply {
                                set(Calendar.HOUR_OF_DAY, parts[0].toInt())
                                set(Calendar.MINUTE, parts[1].toInt())
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)

                                if (timeInMillis <= now.timeInMillis) {
                                    add(Calendar.DAY_OF_YEAR, 1)
                                }
                            }

                            val delayMinutes = (
                                    (target.timeInMillis - now.timeInMillis) / 60000L
                                    ).coerceAtLeast(1L)

                            HabitReminderScheduler.schedule(
                                context,
                                newHabit.id,
                                newHabit.title,
                                delayMinutes
                            )
                        }
                    }

                    showDialog = false
                }
            }
        )
    }
    editingHabit?.let { habit ->
        EditHabitDialog(
            habit = habit,
            onDismiss = {
                editingHabit = null
            },
            onSave = { title, description, category ->
                viewModel.updateHabit(
                    habit.id,
                    title,
                    description,
                    category
                )
                editingHabit = null
            }
        )
    }
}

@Composable
fun HabitCard(
    habit: Habit,
    onToggle: () -> Unit,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (habit.isCompleted)
                MaterialTheme.colorScheme.surfaceVariant
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(

            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(
                checked = habit.isCompleted,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = Green
                )
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp)
            ) {
                Text(
                    habit.title,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp,
                    color = if (habit.isCompleted)
                        MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface
                )

                if (habit.description.isNotBlank()) {
                    Text(
                        habit.description,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(6.dp))

                val categoryIcon = when (habit.category) {
                    "Учёба" -> "📚"
                    "Спорт" -> "🏃"
                    "Здоровье" -> "🧘"
                    "Уход за собой" -> "✨"
                    "Личное" -> "🎯"
                    else -> "📌"
                }

                Text(
                    text = "$categoryIcon ${habit.category}",
                    fontSize = 12.sp,
                    color = Purple,
                    fontWeight = FontWeight.Medium
                )
            }
            IconButton(onClick = onEdit) {
                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Редактировать",
                    tint = Purple
                )
            }

            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Удалить",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}


@Composable
fun AddHabitDialog(
    initialDate: String,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, Boolean, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Личное") }

    var reminderEnabled by remember { mutableStateOf(false) }
    var reminderTime by remember { mutableStateOf("09:00") }

    val context = LocalContext.current

    val categories = listOf(
        "Учёба",
        "Спорт",
        "Здоровье",
        "Уход за собой",
        "Личное"
    )

    var expanded by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Новая привычка")
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название привычки") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание (необязательно)") },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(Modifier.height(12.dp))

                Text(
                    "Дата: ${formatDate(initialDate)}",
                    color = Purple,
                    fontWeight = FontWeight.Medium
                )

                Spacer(Modifier.height(12.dp))

                Text("Категория")

                Box {
                    OutlinedButton(
                        onClick = { expanded = true }
                    ) {
                        Text(category)
                        Icon(
                            Icons.Default.ArrowDropDown,
                            contentDescription = null
                        )
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        categories.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = {
                                    category = item
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Напоминать о привычке",
                        modifier = Modifier.weight(1f)
                    )

                    Switch(
                        checked = reminderEnabled,
                        onCheckedChange = {
                            reminderEnabled = it
                        }
                    )
                }

                if (reminderEnabled) {
                    Spacer(Modifier.height(8.dp))

                    OutlinedButton(
                        onClick = {
                            val parts = reminderTime.split(":")

                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    reminderTime = String.format(
                                        Locale.getDefault(),
                                        "%02d:%02d",
                                        hour,
                                        minute
                                    )
                                },
                                parts[0].toInt(),
                                parts[1].toInt(),
                                true
                            ).show()
                        }
                    ) {
                        Text("Время: $reminderTime")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    onAdd(
                        title,
                        description,
                        initialDate,
                        category,
                        reminderEnabled,
                        reminderTime
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Purple
                )
            ) {
                Text("Добавить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}

@Composable
fun EditHabitDialog(
    habit: Habit,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var title by remember(habit.id) {
        mutableStateOf(habit.title)
    }

    var description by remember(habit.id) {
        mutableStateOf(habit.description)
    }

    var category by remember(habit.id) {
        mutableStateOf(habit.category)
    }

    var expanded by remember {
        mutableStateOf(false)
    }

    val categories = listOf(
        "Учёба",
        "Спорт",
        "Здоровье",
        "Уход за собой",
        "Личное"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Редактировать привычку")
        },
        text = {
            Column {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Название") }
                )

                Spacer(Modifier.height(10.dp))

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Описание") }
                )

                Spacer(Modifier.height(12.dp))

                Text("Категория")

                Box {
                    OutlinedButton(
                        onClick = { expanded = true }
                    ) {
                        Text(category)
                        Icon(
                            Icons.Default.ArrowDropDown,
                            contentDescription = null
                        )
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = {
                            expanded = false
                        }
                    ) {
                        categories.forEach { item ->
                            DropdownMenuItem(
                                text = { Text(item) },
                                onClick = {
                                    category = item
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = title.isNotBlank(),
                onClick = {
                    onSave(
                        title.trim(),
                        description.trim(),
                        category
                    )
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Purple
                )
            ) {
                Text("Сохранить")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена")
            }
        }
    )
}