package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.Note
import com.example.data.NoteRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class NotesViewModel(private val repository: NoteRepository) : ViewModel() {

    val activeNotes: StateFlow<List<Note>> = repository.activeNotes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val recycledNotes: StateFlow<List<Note>> = repository.recycledNotes
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun saveNote(id: Int = 0, title: String, content: String, colorIndex: Int, isPinned: Boolean) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val note = if (id == 0) {
                Note(
                    title = title,
                    content = content,
                    colorIndex = colorIndex,
                    isPinned = isPinned,
                    createdAt = now,
                    updatedAt = now
                )
            } else {
                Note(
                    id = id,
                    title = title,
                    content = content,
                    colorIndex = colorIndex,
                    isPinned = isPinned,
                    updatedAt = now
                )
            }
            repository.insertNote(note)
        }
    }

    fun togglePin(note: Note) {
        viewModelScope.launch {
            repository.insertNote(note.copy(isPinned = !note.isPinned, updatedAt = System.currentTimeMillis()))
        }
    }

    fun moveToRecycleBin(note: Note) {
        viewModelScope.launch {
            repository.moveToRecycleBin(note)
        }
    }

    fun restoreNote(note: Note) {
        viewModelScope.launch {
            repository.restoreNote(note)
        }
    }

    fun deletePermanently(note: Note) {
        viewModelScope.launch {
            repository.deleteNotePermanently(note)
        }
    }

    fun emptyRecycleBin() {
        viewModelScope.launch {
            repository.emptyRecycleBin()
        }
    }
}

class NotesViewModelFactory(private val repository: NoteRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(NotesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return NotesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
