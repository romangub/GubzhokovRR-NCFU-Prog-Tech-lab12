package com.example.notesapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.notesapp.data.NoteRepository
import com.example.notesapp.ui.AddEditNoteScreen
import com.example.notesapp.ui.NotesScreen
import com.example.notesapp.ui.NotesViewModel
import com.example.notesapp.ui.NotesViewModelFactory
import com.example.notesapp.ui.theme.NotesAppTheme
import com.example.notesapp.data.NoteDatabase

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val database = NoteDatabase.getDatabase(this)
        val repository = NoteRepository(database.noteDao())

        setContent {
            NotesAppTheme {
                NotesApp(repository)
            }
        }
    }
}

@Composable
fun NotesApp(repository: NoteRepository) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "notes_list"
    ) {
        composable("notes_list") {
            val viewModel: NotesViewModel = viewModel(
                factory = NotesViewModelFactory(repository)
            )

            NotesScreen(
                viewModel = viewModel,
                onNoteClick = { noteId ->
                    navController.navigate("add_edit_note/$noteId")
                },
                onAddClick = {
                    navController.navigate("add_edit_note")
                }
            )
        }

        // Экран добавления новой заметки
        composable("add_edit_note") {
            val viewModel: NotesViewModel = viewModel(
                factory = NotesViewModelFactory(repository)
            )

            AddEditNoteScreen(
                initialTitle = "",
                initialContent = "",
                onSaveClick = { title, content ->
                    viewModel.addNote(title, content)
                    navController.popBackStack()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Экран редактирования существующей заметки
        composable(
            route = "add_edit_note/{noteId}",
            arguments = listOf(navArgument("noteId") { type = NavType.IntType })
        ) { backStackEntry ->
            val noteId = backStackEntry.arguments?.getInt("noteId") ?: 0
            val viewModel: NotesViewModel = viewModel(
                factory = NotesViewModelFactory(repository)
            )

            var initialTitle by remember { mutableStateOf("") }
            var initialContent by remember { mutableStateOf("") }
            var isLoading by remember { mutableStateOf(true) }
            var errorMessage by remember { mutableStateOf<String?>(null) }

            LaunchedEffect(noteId) {
                try {
                    val note = viewModel.getNoteById(noteId)   // теперь правильно (suspend внутри viewModelScope)
                    if (note != null) {
                        initialTitle = note.title
                        initialContent = note.content
                    } else {
                        errorMessage = "Заметка не найдена"
                    }
                } catch (e: Exception) {
                    errorMessage = "Ошибка загрузки заметки"
                } finally {
                    isLoading = false
                }
            }

            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                errorMessage != null -> {
                    // Здесь можно добавить экран ошибки или просто вернуться назад
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        // Text(errorMessage ?: "") — добавь Text если нужно
                    }
                }
                else -> {
                    AddEditNoteScreen(
                        initialTitle = initialTitle,
                        initialContent = initialContent,
                        onSaveClick = { title, content ->
                            viewModel.updateNote(noteId, title, content)
                            navController.popBackStack()
                        },
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}