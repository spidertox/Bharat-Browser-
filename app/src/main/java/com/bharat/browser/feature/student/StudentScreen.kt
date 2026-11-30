package com.bharat.browser.feature.student

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.NoteAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bharat.browser.core.database.entity.NoteEntity
import com.bharat.browser.core.design.BharatBottomSheet
import com.bharat.browser.core.design.BharatCard
import com.bharat.browser.core.design.DeepNavy
import com.bharat.browser.core.design.GoldContainerLight
import com.bharat.browser.core.design.IndianGreen
import com.bharat.browser.core.design.IndianGreenContainerLight
import com.bharat.browser.core.design.PureWhite
import com.bharat.browser.core.design.Saffron
import com.bharat.browser.core.design.SaffronContainerLight
import com.bharat.browser.core.design.SectionHeader
import com.bharat.browser.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class ExamShortcut(
    val name: String,
    val subtitle: String,
    val url: String,
    val icon: String,
    val logoResId: Int? = null,
)

private val EXAM_SHORTCUTS = listOf(
    ExamShortcut("UPSC", "Civil Services", "https://www.upsc.gov.in", "📝", R.drawable.upsc_gov_in),
    ExamShortcut("SSC", "Staff Selection", "https://ssc.nic.in", "📋"),
    ExamShortcut("Railway", "RRB Recruitment", "https://www.rrbcdg.gov.in", "🚂"),
    ExamShortcut("Banking", "IBPS Exams", "https://www.ibps.in", "🏦"),
    ExamShortcut("NEET", "Medical Entrance", "https://neet.nta.nic.in", "🩺", R.drawable.shortcut_neet),
    ExamShortcut("JEE", "Engineering Entrance", "https://jeemain.nta.nic.in", "⚙️", R.drawable.shortcut_jee),
)

private fun subjectEmoji(subject: String): String = when (subject) {
    "Math" -> "📐"
    "Science" -> "🔬"
    "English" -> "📖"
    "Hindi" -> "🇮🇳"
    "Social Studies" -> "🌍"
    "Computer" -> "💻"
    "GK" -> "💡"
    else -> "📁"
}

/**
 * Student Mode dashboard featuring subject folders, quick study tools, exam portals, and recent notes.
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun StudentScreen(
    onOpenUrl: (String) -> Unit,
    onCreateNote: (defaultSubject: String?) -> Unit,
    onEditNote: (NoteEntity) -> Unit,
    modifier: Modifier = Modifier,
    onReadingModeClick: () -> Unit = {},
    onBackClick: (() -> Unit)? = null,
    viewModel: StudentViewModel = hiltViewModel(),
) {
    val notes by viewModel.notes.collectAsStateWithLifecycle()
    val subjects by viewModel.subjects.collectAsStateWithLifecycle()
    val savedPages by viewModel.savedPages.collectAsStateWithLifecycle()
    val selectedSubject by viewModel.selectedSubject.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()

    var showSavedPagesSheet by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            StudentHeader(
                onBackClick = onBackClick,
                onCreateNoteClick = { onCreateNote(selectedSubject) },
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item(key = "quick_actions") {
                    SectionHeader(title = "Quick Actions • त्वरित कार्य")
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        QuickActionCard(
                            title = "Create Note",
                            icon = Icons.Default.NoteAdd,
                            accentColor = Saffron,
                            containerColor = SaffronContainerLight,
                            onClick = { onCreateNote(selectedSubject) },
                            modifier = Modifier.weight(1f),
                        )
                        QuickActionCard(
                            title = "Saved Pages (${savedPages.size})",
                            icon = Icons.Default.Bookmark,
                            accentColor = IndianGreen,
                            containerColor = IndianGreenContainerLight,
                            onClick = { showSavedPagesSheet = true },
                            modifier = Modifier.weight(1f),
                        )
                        QuickActionCard(
                            title = "Reading Mode",
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            accentColor = DeepNavy,
                            containerColor = GoldContainerLight,
                            onClick = onReadingModeClick,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                item(key = "subject_folders") {
                    SectionHeader(
                        title = "Subject Folders • विषय",
                        actionLabel = if (selectedSubject != null) "Show All" else null,
                        onActionClick = if (selectedSubject != null) {
                            { viewModel.selectSubject(null) }
                        } else {
                            null
                        },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        maxItemsInEachRow = 3,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        subjects.forEach { subject ->
                            val isSelected = selectedSubject == subject
                            SubjectFolderCard(
                                subject = subject,
                                emoji = subjectEmoji(subject),
                                isSelected = isSelected,
                                onClick = { viewModel.selectSubject(subject) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                item(key = "exam_shortcuts") {
                    SectionHeader(
                        title = "Exam Shortcuts • परीक्षा पोर्टल",
                        iconTint = IndianGreen,
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        maxItemsInEachRow = 2,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        EXAM_SHORTCUTS.forEach { exam ->
                            ExamShortcutCard(
                                exam = exam,
                                onClick = { onOpenUrl(exam.url) },
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                item(key = "recent_notes_header") {
                    SectionHeader(
                        title = if (selectedSubject != null) {
                            "$selectedSubject Notes"
                        } else {
                            "Recent Notes • हाल के नोट्स"
                        },
                        actionLabel = "+ New",
                        onActionClick = { onCreateNote(selectedSubject) },
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = viewModel::searchNotes,
                        modifier = Modifier.fillMaxWidth(),
                        placeholder = {
                            Text(
                                text = "Search notes by title, content, or subject...",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search notes",
                                tint = Saffron,
                            )
                        },
                        trailingIcon = {
                            AnimatedVisibility(visible = searchQuery.isNotEmpty()) {
                                IconButton(onClick = { viewModel.searchNotes("") }) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Clear search",
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(24.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Saffron,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            cursorColor = Saffron,
                        ),
                    )
                }

                if (notes.isEmpty()) {
                    item(key = "empty_notes") {
                        BharatCard(
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(20.dp),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(text = "📝", fontSize = 32.sp)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "No study notes yet",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tap \"Create Note\" to jot down formulas, summaries, or exam prep points.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                } else {
                    items(items = notes, key = { it.id }) { note ->
                        RecentNoteCard(
                            note = note,
                            onClick = { onEditNote(note) },
                            onDeleteClick = { viewModel.deleteNote(note) },
                        )
                    }
                }
            }
        }
    }

    if (showSavedPagesSheet) {
        BharatBottomSheet(
            onDismissRequest = { showSavedPagesSheet = false },
            title = "Saved Study Pages (${savedPages.size})",
        ) {
            if (savedPages.isEmpty()) {
                Text(
                    text = "No saved study pages yet. Notes linked with a page URL will appear here.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    items(items = savedPages, key = { it.id }) { page ->
                        BharatCard(
                            onClick = {
                                showSavedPagesSheet = false
                                page.pageUrl?.let(onOpenUrl)
                            },
                            modifier = Modifier.fillMaxWidth(),
                            contentPadding = PaddingValues(12.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = page.title.ifBlank { "Untitled Page" },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    Text(
                                        text = page.pageUrl.orEmpty(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = IndianGreen,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                TextButton(onClick = {
                                    showSavedPagesSheet = false
                                    onEditNote(page)
                                }) {
                                    Text("Edit", color = Saffron)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StudentHeader(
    onBackClick: (() -> Unit)?,
    onCreateNoteClick: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = DeepNavy,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(DeepNavy, DeepNavy.copy(alpha = 0.9f), Saffron.copy(alpha = 0.25f)),
                    ),
                )
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = PureWhite,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "📚 Student Mode / विद्यार्थी मोड",
                    style = MaterialTheme.typography.titleLarge,
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "Notes, Subjects & Competitive Exam Portals",
                    style = MaterialTheme.typography.bodySmall,
                    color = PureWhite.copy(alpha = 0.85f),
                )
            }
            IconButton(onClick = onCreateNoteClick) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Create Note",
                    tint = Saffron,
                )
            }
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BharatCard(
        onClick = onClick,
        modifier = modifier,
        containerColor = containerColor.copy(alpha = 0.65f),
        borderColor = accentColor.copy(alpha = 0.28f),
        contentPadding = PaddingValues(12.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = accentColor,
                modifier = Modifier.size(24.dp),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun SubjectFolderCard(
    subject: String,
    emoji: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BharatCard(
        onClick = onClick,
        modifier = modifier,
        containerColor = if (isSelected) SaffronContainerLight else MaterialTheme.colorScheme.surface,
        borderColor = if (isSelected) Saffron else MaterialTheme.colorScheme.outlineVariant,
        contentPadding = PaddingValues(vertical = 12.dp, horizontal = 8.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text = emoji, fontSize = 24.sp)
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subject,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Saffron else MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ExamShortcutCard(
    exam: ExamShortcut,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BharatCard(
        onClick = onClick,
        modifier = modifier,
        contentPadding = PaddingValues(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(IndianGreenContainerLight),
                contentAlignment = Alignment.Center,
            ) {
                if (exam.logoResId != null) {
                    Image(
                        painter = painterResource(id = exam.logoResId),
                        contentDescription = exam.name,
                        modifier = Modifier.size(24.dp),
                        contentScale = ContentScale.Fit,
                    )
                } else {
                    Text(text = exam.icon, fontSize = 20.sp)
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exam.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = exam.subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open ${exam.name}",
                tint = Saffron,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun RecentNoteCard(
    note: NoteEntity,
    onClick: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    val formattedDate = remember(note.updatedAt) {
        SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(note.updatedAt))
    }

    BharatCard(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(14.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (!note.subject.isNullOrBlank()) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = SaffronContainerLight,
                            border = BorderStroke(1.dp, Saffron.copy(alpha = 0.3f)),
                        ) {
                            Text(
                                text = note.subject,
                                style = MaterialTheme.typography.labelSmall,
                                color = Saffron,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = note.title.ifBlank { "Untitled Note" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )

                if (note.content.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = note.content,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            IconButton(onClick = onDeleteClick) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Delete note",
                    tint = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}
