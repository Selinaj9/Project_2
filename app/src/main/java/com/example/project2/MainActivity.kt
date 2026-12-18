package com.example.project2

import android.icu.text.SimpleDateFormat
import android.icu.util.Calendar
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MainLayout()
        }
    }
}

@Composable
fun MainLayout() {
    val navigationController = rememberNavController()
    NavHost(navController = navigationController, startDestination = "calender_screen") {
        composable(route = "calender_screen") {
            CalenderScreen(navigationController)
        }
    }
}

@Composable
fun CalenderScreen(navController: NavController) {
    val viewModel: CalendarView = viewModel(factory = CalendarView.factory)
    val calendar = remember { Calendar.getInstance() }
    var month by remember { mutableStateOf((calendar.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) })}
    var date by remember { mutableStateOf(SimpleDate.fromCalendar(calendar)) }
    val reminders by viewModel.reminder.collectAsState()
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            val todayDate = SimpleDate.fromCalendar(Calendar.getInstance())
            val upcomingReminders = reminders.filter { it.approxDays >= todayDate.approxDays }
            val showClosest = (date == todayDate) && upcomingReminders.isNotEmpty()
            ExtendedFloatingActionButton(
                onClick = {
                    if (showClosest) {
                        val closestReminder = upcomingReminders
                            .minByOrNull { kotlin.math.abs(it.approxDays - date.approxDays) }
                        if (closestReminder != null) {
                            date = closestReminder
                            month = Calendar.getInstance().apply { set(closestReminder.year, closestReminder.month, 1) }
                        }
                    } else {
                        val today = Calendar.getInstance()
                        date = SimpleDate.fromCalendar(today)
                        month = (today.clone() as Calendar).apply { set(Calendar.DAY_OF_MONTH, 1) }
                    }
                },
                icon = {
                    Icon(
                        painter = painterResource(if (showClosest) R.drawable.baseline_star_24 else R.drawable.baseline_today_24),
                        contentDescription = if (showClosest) "Closest Star" else "Today"
                    )
                },
                text = { Text(if (showClosest) "Closest Star" else "Today") }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 8.dp)
        ) {
            CalendarHeader(
                displayedMonth = month,
                onPreviousMonth = { month = (month.clone() as Calendar).apply { add(Calendar.MONTH, -1) } },
                onNextMonth = { month = (month.clone() as Calendar).apply { add(Calendar.MONTH, 1) } }
            )
            Spacer(modifier = Modifier.height(16.dp))
            DaysOfWeekHeader()
            Spacer(modifier = Modifier.height(8.dp))
            CalendarGrid(
                displayedMonth = month,
                selectedDate = date,
                reminders = reminders,
                onDateSelected = {
                    date = it
                    viewModel.setReminder(it)
                    //navController goes here
                },
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun CalendarHeader(displayedMonth: Calendar, onPreviousMonth: () -> Unit, onNextMonth: () -> Unit) {
    val monthYearFormat = remember { SimpleDateFormat("MMMM yyyy", Locale.getDefault()) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onPreviousMonth) {
            Icon(
                painter = painterResource(R.drawable.baseline_arrow_circle_left_24),
                contentDescription = "Previous Month"
            )
        }
        Text(
            text = monthYearFormat.format(displayedMonth.time),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        IconButton(onClick = onNextMonth) {
            Icon(
                painter = painterResource(R.drawable.baseline_arrow_circle_right_24),
                contentDescription = "Previous Month"
            )
        }
    }
}

@Composable
fun DaysOfWeekHeader() {
    val daysOfWeek = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    Row(modifier = Modifier.fillMaxWidth()) {
        daysOfWeek.forEach { day ->
            Text(
                text = day,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
        }
    }
}

@Composable
fun CalendarGrid(displayedMonth: Calendar, selectedDate: SimpleDate, reminders: Set<SimpleDate>, onDateSelected: (SimpleDate) -> Unit, modifier: Modifier = Modifier) {
    val year = displayedMonth.get(Calendar.YEAR)
    val month = displayedMonth.get(Calendar.MONTH)
    val firstDayOffset = displayedMonth.get(Calendar.DAY_OF_WEEK) - 1
    val daysInMonth = displayedMonth.getActualMaximum(Calendar.DAY_OF_MONTH)
    val totalCells = ((firstDayOffset + daysInMonth + 6) / 7) * 7
    val weeks = totalCells / 7

    Column(modifier = modifier.fillMaxSize()) {
        for (week in 0 until weeks) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                for (dayOfWeek in 0 until 7) {
                    val cellIndex = week * 7 + dayOfWeek
                    val dayNumber = cellIndex - firstDayOffset + 1
                    if (dayNumber in 1..daysInMonth) {
                        val date = SimpleDate(year, month, dayNumber)
                        val isSelected = date == selectedDate
                        val hasReminder = reminders.contains(date)
                        DayCell(
                            date = dayNumber,
                            isSelected = isSelected,
                            hasReminder = hasReminder,
                            onClick = { onDateSelected(date) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                        )
                    } else {
                        Box(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
fun DayCell(date: Int, isSelected: Boolean, hasReminder: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Top
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = date.toString(),
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                color = if (isSelected) Color.White else Color.Black
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        if (hasReminder) {
            Icon(
                painter = painterResource(R.drawable.baseline_star_24),
                contentDescription = "Event Marker",
                modifier = Modifier.size(25.dp)
            )
        }
    }
}