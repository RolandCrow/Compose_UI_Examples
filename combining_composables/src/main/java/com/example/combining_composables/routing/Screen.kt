package com.example.combining_composables.routing

sealed class Screen(val route: String) {
    companion object {
        fun fromRoute(route: String?): Screen {
            return when(route) {
                Notes.route -> Notes
                SaveNote.route -> SaveNote
                Trash.route -> Trash
                else-> Notes
            }
        }
    }

    data object Notes: Screen("Notes")
    data object SaveNote: Screen("SaveNote")
    data object Trash: Screen("Trash")
}