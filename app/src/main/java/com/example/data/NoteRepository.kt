package com.example.data

import kotlinx.coroutines.flow.Flow

class NoteRepository(private val noteDao: NoteDao) {
    
    val activeNotes: Flow<List<Note>> = noteDao.getAllActiveNotes()
    
    val recycledNotes: Flow<List<Note>> = noteDao.getRecycleBinNotes()

    fun getNoteById(id: Int): Flow<Note?> {
        return noteDao.getNoteById(id)
    }

    suspend fun insertNote(note: Note) {
        noteDao.insertNote(note)
    }

    suspend fun deleteNotePermanently(note: Note) {
        noteDao.deleteNote(note)
    }

    suspend fun moveToRecycleBin(note: Note) {
        val updated = note.copy(
            inRecycleBin = true,
            deletedAt = System.currentTimeMillis(),
            isPinned = false // unpin automatically if soft deleted!
        )
        noteDao.insertNote(updated)
    }

    suspend fun restoreNote(note: Note) {
        val updated = note.copy(
            inRecycleBin = false,
            deletedAt = null,
            updatedAt = System.currentTimeMillis()
        )
        noteDao.insertNote(updated)
    }

    suspend fun emptyRecycleBin() {
        noteDao.emptyRecycleBin()
    }
}
