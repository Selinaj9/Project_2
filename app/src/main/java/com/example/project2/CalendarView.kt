package com.example.project2

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CalendarView(application: Application) : AndroidViewModel(application) {
    private val dataStore = application.calendarDataStore

    val reminder: StateFlow<Set<SimpleDate>> = dataStore.data
        .map { it.reminder }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptySet()
        )

    fun setReminder(date: SimpleDate) {
        viewModelScope.launch {
            dataStore.updateData { currentData ->
                val currentSet = currentData.reminder
                val updatedSet = if (currentSet.contains(date)) {
                    currentSet - date
                } else {
                    currentSet + date
                }
                currentData.copy(reminder = updatedSet)
            }
        }
    }
}