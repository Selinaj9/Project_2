package com.example.project2

import android.app.Application
import androidx.datastore.core.DataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class CalendarView(private val dataStore: DataStore<CalendarData>) : ViewModel() {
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

    companion object {
        val factory = viewModelFactory {
            initializer {
                val application = (this[APPLICATION_KEY] as Application)
                CalendarView(application.calendarDataStore)
            }
        }
    }
}