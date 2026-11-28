package com.bharat.browser.feature.student

import android.app.Activity
import android.content.Context
import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bharat.browser.core.common.showToast
import com.bharat.browser.core.database.entity.NoteEntity
import com.bharat.browser.core.design.DeepNavy
import com.bharat.browser.core.design.IndianGreen
import com.bharat.browser.core.design.PureWhite
import com.bharat.browser.core.design.Saffron

/**
 * Full-screen study note editor supporting creation, editing, subject tagging, sharing, deletion,
 * and discard confirmation.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    existingNote: NoteEntity? = null,
    initialSubject: String? = null,
    viewModel: StudentViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()

    val initialTitle = remember(existingNote) { existingNote?.title.orEmpty() }
    val initialContent = remember(existingNote) { existingNote?.content.orEmpty() }
    val startingSubject = remember(existingNote, initialSubject) {
        existingNote?.subject ?: initialSubject.orEmpty()
    }

    var title by rememberSaveable(existingNote?.id) { mutableStateOf(initialTitle) }
    var content by rememberSaveable(existingNote?.id) { mutableStateOf(initialContent) }
    var selectedSubject by rememberSaveable(existingNote?.id) { mutableStateOf(startingSubject) }
    var subjectExpanded by remember { mutableStateOf(false) }

    var showDiscardDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val hasUnsavedChanges = title != initialTitle ||
        content != initialContent ||
        selectedSubject != startingSubject

    val handleCancelOrBack: () -> Unit = {
        if (hasUnsavedChanges) {
            showDiscardDialog = true
        } else {
            onBack()
        }
    }

    val handleSave: () -> Unit = {
        val trimmedTitle = title.trim()
        val trimmedContent = content.trim()
        if (trimmedTitle.isEmpty() && trimmedContent.isEmpty()) {
            context.showToast("Please enter a title or note content")
        } else {
            val resolvedTitle = trimmedTitle.ifEmpty { "Untitled Note" }
            val resolvedSubject = selectedSubject.takeIf { it.isNotBlank() && it != SUBJECT_NONE }
            if (existingNote != null) {
                viewModel.updateNote(
                    existingNote.copy(
                        title = resolvedTitle,
                        content = trimmedContent,
                        subject = resolvedSubject,
                    ),
                )
            } else {
                viewModel.createNote(
                    title = resolvedTitle,
                    content = trimmedContent,
                    subject = resolvedSubject,
                )
            }
            context.showToast("Note saved")
            onBack()
        }
    }

    BackHandler(enabled = hasUnsavedChanges) {
        showDiscardDialog = true
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (existingNote == null) "New Study Note" else "Edit Note",
                        fontWeight = FontWeight.SemiBold,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = handleCancelOrBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            shareNoteText(
                                context = context,
                                title = title.ifBlank { "Study Note" },
                                subject = selectedSubject,
                                content = content,
                            )
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share note",
                        )
                    }

                    if (existingNote != null) {
                        IconButton(onClick = { showDeleteDialog = true }) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete note",
                            )
                        }
                    }

                    IconButton(onClick = handleSave) {
                        Icon(
                            imageVector = Icons.Default.Check,
                            contentDescription = "Save note",
                            tint = Saffron,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DeepNavy,
                    titleContentColor = PureWhite,
                    navigationIconContentColor = PureWhite,
                    actionIconContentColor = PureWhite,
                ),
            )
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Title") },
                placeholder = { Text("Enter note title...") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Saffron,
                    focusedLabelColor = Saffron,
                    cursorColor = Saffron,
                ),
                modifier = Modifier.fillMaxWidth(),
            )

            ExposedDropdownMenuBox(
                expanded = subjectExpanded,
                onExpandedChange = { subjectExpanded = !subjectExpanded },
                modifier = Modifier.fillMaxWidth(),
            ) {
                OutlinedTextField(
                    value = selectedSubject.ifBlank { SUBJECT_NONE },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Subject") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = subjectExpanded) },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = IndianGreen,
                        focusedLabelColor = IndianGreen,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                )

                ExposedDropdownMenu(
                    expanded = subjectExpanded,
                    onDismissRequest = { subjectExpanded = false },
                ) {
                    val subjectOptions = listOf(SUBJECT_NONE) + subjects
                    subjectOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option) },
                            onClick = {
                                selectedSubject = if (option == SUBJECT_NONE) "" else option
                                subjectExpanded = false
                            },
                        )
                    }
                }
            }

            if (!existingNote?.pageUrl.isNullOrBlank()) {
                Text(
                    text = "Linked Page: ${existingNote?.pageUrl}",
                    style = MaterialTheme.typography.labelSmall,
                    color = IndianGreen,
                )
            }

            OutlinedTextField(
                value = content,
                onValueChange = { content = it },
                label = { Text("Notes") },
                placeholder = { Text("Write your study notes, formulas, or key points...") },
                minLines = 10,
                maxLines = 24,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Saffron,
                    focusedLabelColor = Saffron,
                    cursorColor = Saffron,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
            )

            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showDiscardDialog) {
        AlertDialog(
            onDismissRequest = { showDiscardDialog = false },
            title = { Text("Discard changes?") },
            text = { Text("You have unsaved edits in this note. Are you sure you want to discard them?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDiscardDialog = false
                        onBack()
                    },
                ) {
                    Text("Discard", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDiscardDialog = false }) {
                    Text("Keep Editing", color = Saffron)
                }
            },
        )
    }

    if (showDeleteDialog && existingNote != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Delete note?") },
            text = { Text("This action cannot be undone. Delete \"${existingNote.title.ifBlank { "this note" }}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteNote(existingNote)
                        context.showToast("Note deleted")
                        onBack()
                    },
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

private fun shareNoteText(
    context: Context,
    title: String,
    subject: String,
    content: String,
) {
    if (title.isBlank() && content.isBlank()) {
        context.showToast("Nothing to share yet")
        return
    }
    val exportedText = buildString {
        appendLine(title.trim())
        if (subject.isNotBlank()) {
            appendLine("Subject: $subject")
        }
        appendLine()
        append(content.trim())
    }
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, title)
        putExtra(Intent.EXTRA_TEXT, exportedText)
    }
    val chooser = Intent.createChooser(sendIntent, "Export Note").apply {
        if (context !is Activity) {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }
    context.startActivity(chooser)
}

private const val SUBJECT_NONE = "General / None"
