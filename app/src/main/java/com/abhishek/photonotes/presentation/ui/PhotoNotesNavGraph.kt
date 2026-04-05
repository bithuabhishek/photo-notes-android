package com.abhishek.photonotes.presentation.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

object Routes {
    const val NOTE_LIST = "note_list"
    const val ADD_EDIT = "add_edit/{noteId}"

    fun addEdit(noteId: Long = 0L) = "add_edit/$noteId"
}

@Composable
fun PhotoNotesNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.NOTE_LIST
    ) {
        composable(route = Routes.NOTE_LIST) {
            NoteListScreen(
                onAddNote = { navController.navigate(Routes.addEdit()) },
                onNoteClick = { noteId -> navController.navigate(Routes.addEdit(noteId)) }
            )
        }

        composable(
            route = Routes.ADD_EDIT,
            arguments = listOf(
                navArgument("noteId") {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) {
            AddEditScreen(
                onNavigateUp = { navController.navigateUp() }
            )
        }
    }
}
