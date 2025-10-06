package com.example.combining_composables.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.combining_composables.R
import com.example.combining_composables.domain.NoteModel
import com.example.combining_composables.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrashScreen(
    viewModel: MainViewModel,
    onTopBarNavigationIconClicked: () -> Unit
) {
    val notesInTrash: List<NoteModel> by viewModel.notesInTrash.observeAsState(listOf())
    val selectedNotes: List<NoteModel> by viewModel.selectedNotes.observeAsState(listOf())

    val dialogState: MutableState<Int> = rememberSaveable { mutableIntStateOf(NO_DIALOG) }

    Column {
        val actionsVisible = selectedNotes.isNotEmpty()
        TrashTopAppBar(
            onNavigationIconClick = onTopBarNavigationIconClicked,
            onRestoreNotesClick = {dialogState.value = RESTORE_NOTES_DIALOG},
            onDeletesNotesClick = {dialogState.value = PERMANENTLY_DELETE_DIALOG},
            areActionsVisible = actionsVisible
        )
        Content(
            notes = notesInTrash,
            onNoteClick = {viewModel.onNoteSelected(it)},
            selectedNotes = selectedNotes
        )
        val dialog = dialogState.value
        if(dialog != NO_DIALOG) {
            val confirmAction: () -> Unit = when(dialog) {
                RESTORE_NOTES_DIALOG -> {
                    {
                        viewModel.restoreNotes(selectedNotes)
                        dialogState.value = NO_DIALOG
                    }
                }
                PERMANENTLY_DELETE_DIALOG -> {
                    {
                        viewModel.permanentlyDeletesNotes(selectedNotes)
                        dialogState.value = NO_DIALOG
                    }
                }
                else -> {
                    {
                        dialogState.value = NO_DIALOG
                    }
                }
            }
            BasicAlertDialog(
                onDismissRequest = {dialogState.value = NO_DIALOG},
                modifier = Modifier.padding(16.dp),
                content = {
                    Column {
                        Text(mapDialogTitle(dialog))
                        Text(mapDialogText(dialog))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(
                                onClick = confirmAction,
                            )  {
                                Text("Confirm")
                            }
                            TextButton(
                                onClick = {dialogState.value = NO_DIALOG}
                            ) {
                                Text("dismiss")
                            }
                        }
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TrashTopAppBar(
    onNavigationIconClick: () -> Unit,
    onRestoreNotesClick: () -> Unit,
    onDeletesNotesClick: ()-> Unit,
    areActionsVisible: Boolean
) {
    TopAppBar(
        title = { Text(text = "Trash", color = MaterialTheme.colorScheme.primary)},
        navigationIcon = {
            IconButton(onClick = onNavigationIconClick) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.List,
                    contentDescription = "Drawer Button"
                )
            }
        },
        actions = {
            if(areActionsVisible) {
                IconButton(onRestoreNotesClick) {
                    Icon(
                        painter = painterResource(
                            id = R.drawable.ic_baseline_restore_from_trash_24
                        ),
                        contentDescription = "Restore Notes Button",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onDeletesNotesClick) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_baseline_delete_forever_24),
                        contentDescription = "Delete Notes Button",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    )
}

@Composable
private fun Content(
    notes: List<NoteModel>,
    onNoteClick: (NoteModel) -> Unit,
    selectedNotes: List<NoteModel>
) {
    val tabs = listOf("REGULAR", "CHECKABLE")
    var selectedTab by remember { mutableIntStateOf(0) }

    Column {
        TabRow(selectedTabIndex = selectedTab) {
            tabs.forEachIndexed { index, title ->
                Tab(
                    content = { Text(title) },
                    selected = selectedTab == index,
                    onClick = { selectedTab = index }
                )
            }
        }
        val filterNotes = when(selectedTab) {
            0 -> notes.filter { it.isCheckedOff == null }
            1 -> notes.filter { it.isCheckedOff != null }
            else -> throw  IllegalStateException("Tab not supported - index: $selectedTab")
        }
        LazyColumn {
            items(count = filterNotes.size) { noteIndex ->
                val note = filterNotes[noteIndex]
                val isNoteSelected = selectedNotes.contains(note)
                Note(
                    note = note,
                    onNoteClick = onNoteClick,
                    isSelected = isNoteSelected
                )
            }
        }
    }
}

private fun mapDialogTitle(dialog: Int): String = when(dialog) {
    RESTORE_NOTES_DIALOG -> "Restore notes"
    PERMANENTLY_DELETE_DIALOG -> "Delete notes forever"
    else -> throw RuntimeException(dialogException(dialog))
}

private fun mapDialogText(dialog: Int): String = when(dialog) {
    RESTORE_NOTES_DIALOG -> "Are you sure you want to restore selected notes?"
    PERMANENTLY_DELETE_DIALOG -> "Are you sure you want to delete selected notes permanently?"
    else -> throw RuntimeException(dialogException(dialog))
}

private fun dialogException(dialog: Int): String = "Dialog not supported: $dialog"

private const val NO_DIALOG = 1
private const val RESTORE_NOTES_DIALOG = 2
private const val PERMANENTLY_DELETE_DIALOG = 3