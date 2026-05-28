package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppDatabase
import com.example.data.Note
import com.example.data.NoteRepository
import com.example.ui.NotesViewModel
import com.example.ui.NotesViewModelFactory
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NoteColors
import java.text.SimpleDateFormat
import java.util.*

enum class Screen {
    NOTES, TRASH
}

enum class ThemeMode {
    SYSTEM, LIGHT, DARK
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = NoteRepository(database.noteDao())
        
        setContent {
            val viewModel: NotesViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                factory = NotesViewModelFactory(repository)
            )
            
            var themeMode by remember { mutableStateOf(ThemeMode.SYSTEM) }
            val systemInDark = isSystemInDarkTheme()
            val isDarkTheme = when (themeMode) {
                ThemeMode.SYSTEM -> systemInDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }
            
            MyApplicationTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    NotesAppContent(
                        viewModel = viewModel,
                        currentTheme = themeMode,
                        isDarkTheme = isDarkTheme,
                        onThemeToggle = {
                            themeMode = when (themeMode) {
                                ThemeMode.SYSTEM -> ThemeMode.LIGHT
                                ThemeMode.LIGHT -> ThemeMode.DARK
                                ThemeMode.DARK -> ThemeMode.SYSTEM
                            }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesAppContent(
    viewModel: NotesViewModel,
    currentTheme: ThemeMode,
    isDarkTheme: Boolean,
    onThemeToggle: () -> Unit
) {
    var currentScreen by remember { mutableStateOf(Screen.NOTES) }
    var searchQuery by remember { mutableStateOf("") }
    
    // Bottom Sheet note compose states
    var activeEditingNote by remember { mutableStateOf<Note?>(null) }
    var isCreatingNote by remember { mutableStateOf(false) }
    
    val activeNotes by viewModel.activeNotes.collectAsStateWithLifecycle()
    val recycledNotes by viewModel.recycledNotes.collectAsStateWithLifecycle()
    
    val filteredActiveNotes = remember(activeNotes, searchQuery) {
        if (searchQuery.isBlank()) {
            activeNotes
        } else {
            activeNotes.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                        it.content.contains(searchQuery, ignoreCase = true)
            }
        }
    }
    
    val filteredRecycledNotes = remember(recycledNotes, searchQuery) {
        if (searchQuery.isBlank()) {
            recycledNotes
        } else {
            recycledNotes.filter {
                it.title.contains(searchQuery, ignoreCase = true) ||
                        it.content.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    Scaffold(
        topBar = {
            Column {
                // Customized Header & Quick Theme Controls
                CenterAlignedTopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "N",
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 18.sp,
                                color = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier
                                    .background(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 2.dp)
                                    .testTag("app_logo_text")
                            )
                            Text(
                                text = if (currentScreen == Screen.NOTES) "Simple Notes" else "Recycle Bin",
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onThemeToggle,
                            modifier = Modifier.testTag("theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = when (currentTheme) {
                                    ThemeMode.SYSTEM -> Icons.Default.Contrast
                                    ThemeMode.LIGHT -> Icons.Default.LightMode
                                    ThemeMode.DARK -> Icons.Default.DarkMode
                                },
                                contentDescription = "Toggle Theme"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
                
                // Accessible Search Bar embedded below header
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_input"),
                        placeholder = { Text("Search title, content...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon") },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Clear, contentDescription = "Clear search")
                                }
                            }
                        },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                        ),
                        shape = RoundedCornerShape(24.dp)
                    )
                }
            }
        },
        floatingActionButton = {
            if (currentScreen == Screen.NOTES && activeEditingNote == null && !isCreatingNote) {
                ExtendedFloatingActionButton(
                    onClick = { isCreatingNote = true },
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .testTag("add_note_button"),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    icon = { Icon(Icons.Default.Add, contentDescription = "Add") },
                    text = { Text("New Note") }
                )
            }
        },
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp
            ) {
                NavigationBarItem(
                    selected = currentScreen == Screen.NOTES,
                    onClick = { currentScreen = Screen.NOTES },
                    modifier = Modifier.testTag("notes_tab"),
                    label = { Text("Notes") },
                    icon = {
                        Icon(
                            imageVector = if (currentScreen == Screen.NOTES) Icons.Filled.Description else Icons.Outlined.Description,
                            contentDescription = "My Notes"
                        )
                    }
                )
                NavigationBarItem(
                    selected = currentScreen == Screen.TRASH,
                    onClick = { currentScreen = Screen.TRASH },
                    modifier = Modifier.testTag("trash_tab"),
                    label = { Text("Recycle Bin") },
                    icon = {
                        Icon(
                            imageVector = if (currentScreen == Screen.TRASH) Icons.Filled.Delete else Icons.Outlined.Delete,
                            contentDescription = "Recycle Bin"
                        )
                    }
                )
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            when (currentScreen) {
                Screen.NOTES -> {
                    if (filteredActiveNotes.isEmpty()) {
                        EmptyStateIllustration(
                            icon = Icons.Outlined.EditNote,
                            title = if (searchQuery.isEmpty()) "No notes yet" else "No matching notes",
                            description = if (searchQuery.isEmpty()) "Tap the FAB to draft your first offline-accessible note." else "Refine your keyword search."
                        )
                    } else {
                        NotesGrid(
                            notes = filteredActiveNotes,
                            isDarkTheme = isDarkTheme,
                            onNoteClick = { activeEditingNote = it },
                            onPinToggle = { viewModel.togglePin(it) },
                            onDeleteClick = { viewModel.moveToRecycleBin(it) }
                        )
                    }
                }
                Screen.TRASH -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        if (filteredRecycledNotes.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Trash holds ${filteredRecycledNotes.size} notes",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Button(
                                    onClick = { viewModel.emptyRecycleBin() },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                                    ),
                                    modifier = Modifier.testTag("empty_trash_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteSweep,
                                        contentDescription = "Empty Trash",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Empty Bin", fontSize = 12.sp)
                                }
                            }
                        }
                        
                        if (filteredRecycledNotes.isEmpty()) {
                            EmptyStateIllustration(
                                icon = Icons.Outlined.DeleteSweep,
                                title = if (searchQuery.isEmpty()) "Recycle Bin is empty" else "No matching trashed notes",
                                description = "Notes moved here can be restored or deleted forever."
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(filteredRecycledNotes) { note ->
                                    RecycledNoteItem(
                                        note = note,
                                        isDarkTheme = isDarkTheme,
                                        onRestore = { viewModel.restoreNote(note) },
                                        onPermanentDelete = { viewModel.deletePermanently(note) }
                                    )
                                }
                                item { Spacer(modifier = Modifier.height(80.dp)) }
                            }
                        }
                    }
                }
            }
            
            // Edit Note Overlay Sheet/Modal Dialog
            AnimatedVisibility(
                visible = (activeEditingNote != null || isCreatingNote),
                enter = slideInVertically(
                    initialOffsetY = { it },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                ) + fadeIn(
                    animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
                ),
                exit = slideOutVertically(
                    targetOffsetY = { it },
                    animationSpec = tween(durationMillis = 150, easing = FastOutSlowInEasing)
                ) + fadeOut(
                    animationSpec = tween(durationMillis = 120)
                ),
                modifier = Modifier.fillMaxSize()
            ) {
                NoteComposerOverlay(
                    note = activeEditingNote,
                    isDarkTheme = isDarkTheme,
                    onDismiss = {
                        activeEditingNote = null
                        isCreatingNote = false
                    },
                    onSave = { title, content, colorIndex, isPinned ->
                        viewModel.saveNote(
                            id = activeEditingNote?.id ?: 0,
                            title = title,
                            content = content,
                            colorIndex = colorIndex,
                            isPinned = isPinned
                        )
                        activeEditingNote = null
                        isCreatingNote = false
                    }
                )
            }
        }
    }
}

@Composable
fun NotesGrid(
    notes: List<Note>,
    isDarkTheme: Boolean,
    onNoteClick: (Note) -> Unit,
    onPinToggle: (Note) -> Unit,
    onDeleteClick: (Note) -> Unit
) {
    // Implement an adaptive grid: 2 columns on standard devices, scalable
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(notes, key = { it.id }) { note ->
            ActiveNoteItem(
                note = note,
                isDarkTheme = isDarkTheme,
                onClick = { onNoteClick(note) },
                onPinToggle = { onPinToggle(note) },
                onDelete = { onDeleteClick(note) }
            )
        }
        item { Spacer(modifier = Modifier.height(80.dp)) }
    }
}

@Composable
fun ActiveNoteItem(
    note: Note,
    isDarkTheme: Boolean,
    onClick: () -> Unit,
    onPinToggle: () -> Unit,
    onDelete: () -> Unit
) {
    val noteColors = NoteColors.getColorsForIndex(note.colorIndex, isDarkTheme)
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("note_card_${note.id}"),
        colors = CardDefaults.cardColors(
            containerColor = noteColors.bg,
            contentColor = noteColors.text
        ),
        border = if (isDarkTheme) BorderStroke(0.5.dp, Color.White.copy(alpha = 0.12f)) else null,
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = note.title.ifBlank { "Untitled" },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                
                IconButton(
                    onClick = onPinToggle,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("pin_button_${note.id}")
                ) {
                    Icon(
                        imageVector = if (note.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                        contentDescription = "Pin notes",
                        tint = if (note.isPinned) MaterialTheme.colorScheme.primary else noteColors.text.copy(alpha = 0.5f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = note.content.ifBlank { "Empty body" },
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
                color = noteColors.text.copy(alpha = 0.85f),
                modifier = Modifier.heightIn(min = 40.dp)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(note.updatedAt)),
                    style = MaterialTheme.typography.labelSmall,
                    color = noteColors.text.copy(alpha = 0.62f)
                )
                
                IconButton(
                    onClick = onDelete,
                    modifier = Modifier
                        .size(32.dp)
                        .testTag("trash_note_${note.id}")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Delete,
                        contentDescription = "Move to trash",
                        tint = noteColors.text.copy(alpha = 0.62f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RecycledNoteItem(
    note: Note,
    isDarkTheme: Boolean,
    onRestore: () -> Unit,
    onPermanentDelete: () -> Unit
) {
    val noteColors = NoteColors.getColorsForIndex(note.colorIndex, isDarkTheme)
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("recycled_card_${note.id}"),
        colors = CardDefaults.cardColors(
            containerColor = noteColors.bg.copy(alpha = 0.68f),
            contentColor = noteColors.text
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth()
        ) {
            Text(
                text = note.title.ifBlank { "Untitled" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = noteColors.text.copy(alpha = 0.75f)
            )
            
            // Meta statistics displaying soft-deletion age
            val deletedDurationStr = note.deletedAt?.let {
                val diffMs = System.currentTimeMillis() - it
                val mins = (diffMs / 60000).toInt()
                if (mins < 1) "Just deleted"
                else if (mins < 60) "$mins m ago"
                else "${mins/60} hrs ago"
            } ?: "Deleted"

            Spacer(modifier = Modifier.height(8.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = deletedDurationStr,
                    style = MaterialTheme.typography.labelSmall,
                    color = noteColors.text.copy(alpha = 0.5f)
                )
                
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onRestore,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("restore_note_${note.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Restore,
                            contentDescription = "Restore",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onPermanentDelete,
                        modifier = Modifier
                            .size(36.dp)
                            .testTag("permanently_delete_note_${note.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteForever,
                            contentDescription = "Delete permanently",
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun NoteComposerOverlay(
    note: Note?,
    isDarkTheme: Boolean,
    onDismiss: () -> Unit,
    onSave: (title: String, content: String, colorIndex: Int, isPinned: Boolean) -> Unit
) {
    var title by remember { mutableStateOf(note?.title ?: "") }
    var content by remember { mutableStateOf(note?.content ?: "") }
    var selectedColorIndex by remember { mutableStateOf(note?.colorIndex ?: 0) }
    var isPinned by remember { mutableStateOf(note?.isPinned ?: false) }
    
    val selectedColors = NoteColors.getColorsForIndex(selectedColorIndex, isDarkTheme)
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(onClick = onDismiss, enabled = true)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.88f)
                .align(Alignment.BottomCenter)
                // Stop click propagation inside the overlay card
                .clickable(enabled = false, onClick = {})
                .testTag("note_composer"),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            colors = CardDefaults.cardColors(
                containerColor = selectedColors.bg,
                contentColor = selectedColors.text
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Toolbar section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("composer_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close composer")
                    }
                    
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { isPinned = !isPinned },
                            modifier = Modifier.testTag("composer_pin")
                        ) {
                            Icon(
                                imageVector = if (isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                                contentDescription = "Toggle Pin",
                                tint = if (isPinned) MaterialTheme.colorScheme.primary else selectedColors.text.copy(alpha = 0.5f)
                            )
                        }
                        
                        Button(
                            onClick = { onSave(title, content, selectedColorIndex, isPinned) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("composer_save_button")
                        ) {
                            Icon(Icons.Default.Check, contentDescription = "Save", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Save")
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(12.dp))
                
                var currentTab by remember { mutableStateOf(0) }
                
                AnimatedContent(
                    targetState = currentTab,
                    transitionSpec = {
                        val enterAnim = if (targetState > initialState) {
                            slideInHorizontally(animationSpec = spring(stiffness = Spring.StiffnessMedium)) { it } + fadeIn(animationSpec = tween(120))
                        } else {
                            slideInHorizontally(animationSpec = spring(stiffness = Spring.StiffnessMedium)) { -it } + fadeIn(animationSpec = tween(120))
                        }
                        val exitAnim = if (targetState > initialState) {
                            slideOutHorizontally(animationSpec = spring(stiffness = Spring.StiffnessMedium)) { -it } + fadeOut(animationSpec = tween(120))
                        } else {
                            slideOutHorizontally(animationSpec = spring(stiffness = Spring.StiffnessMedium)) { it } + fadeOut(animationSpec = tween(120))
                        }
                        enterAnim.togetherWith(exitAnim)
                    },
                    modifier = Modifier.weight(1f),
                    label = "composer_tabs"
                ) { tabIndex ->
                    if (tabIndex == 0) {
                        Column(modifier = Modifier.fillMaxSize()) {
                            // Form field inputs
                            OutlinedTextField(
                                value = title,
                                onValueChange = { title = it },
                                placeholder = { Text("Title", fontSize = 20.sp, fontWeight = FontWeight.SemiBold) },
                                textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("composer_title_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedTextColor = selectedColors.text,
                                    unfocusedTextColor = selectedColors.text
                                )
                            )
                            
                            HorizontalDivider(
                                color = selectedColors.text.copy(alpha = 0.12f),
                                thickness = 1.dp,
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                            
                            OutlinedTextField(
                                value = content,
                                onValueChange = { content = it },
                                placeholder = { Text("Write something beautiful...") },
                                textStyle = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .testTag("composer_content_input"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = Color.Transparent,
                                    unfocusedBorderColor = Color.Transparent,
                                    focusedTextColor = selectedColors.text,
                                    unfocusedTextColor = selectedColors.text
                                )
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Select Background Color",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = selectedColors.text,
                                modifier = Modifier.padding(bottom = 24.dp)
                            )
                            
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 16.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NoteColors.availableIndices.forEach { index ->
                                    val targetPal = NoteColors.getColorsForIndex(index, isDarkTheme)
                                    Box(
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clickable { selectedColorIndex = index }
                                            .testTag("color_option_$index"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(34.dp)
                                                .clip(CircleShape)
                                                .background(targetPal.bg)
                                                .border(
                                                    BorderStroke(
                                                        width = if (selectedColorIndex == index) 2.dp else 1.dp,
                                                        color = if (selectedColorIndex == index) MaterialTheme.colorScheme.primary else targetPal.text.copy(
                                                            alpha = 0.3f
                                                        )
                                                    ),
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (selectedColorIndex == index) {
                                                Icon(
                                                    imageVector = Icons.Default.Check,
                                                    contentDescription = "Checked",
                                                    tint = if (index != 0 || isDarkTheme) targetPal.text else MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                
                HorizontalDivider(
                    color = selectedColors.text.copy(alpha = 0.12f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                TabRow(
                    selectedTabIndex = currentTab,
                    containerColor = Color.Transparent,
                    contentColor = selectedColors.text,
                    divider = {}
                ) {
                    Tab(
                        selected = currentTab == 0,
                        onClick = { currentTab = 0 },
                        text = { Text("Note", fontWeight = FontWeight.SemiBold) },
                        icon = { Icon(Icons.Default.EditNote, contentDescription = "Edit Note") }
                    )
                    Tab(
                        selected = currentTab == 1,
                        onClick = { currentTab = 1 },
                        text = { Text("Colours", fontWeight = FontWeight.SemiBold) },
                        icon = { Icon(Icons.Default.Palette, contentDescription = "Select Color") }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyStateIllustration(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = "Empty illustration icon",
            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
            modifier = Modifier.size(96.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.widthIn(max = 280.dp)
        )
    }
}
