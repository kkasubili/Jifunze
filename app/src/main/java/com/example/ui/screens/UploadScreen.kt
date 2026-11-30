package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.EducationLevel
import com.example.data.ResourceType
import com.example.ui.MsomajiUiState
import com.example.ui.theme.MsomajiBlue
import com.example.ui.theme.MsomajiBlueContainer
import com.example.ui.theme.MsomajiGreen
import com.example.ui.theme.MsomajiGreenContainer
import com.example.ui.theme.MsomajiOnBlueContainer
import com.example.ui.theme.MsomajiOnGreenContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UploadScreen(
    state: MsomajiUiState,
    onOpenAccount: () -> Unit,
    onSubmitUpload: (
        pdfUri: Uri,
        title: String,
        description: String,
        type: ResourceType,
        level: EducationLevel,
        subject: String,
        classGrade: String
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentUser = state.currentUser

    if (currentUser == null) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                modifier = Modifier.widthIn(max = 520.dp),
                shape = MaterialTheme.shapes.extraLarge,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = "Sign in required",
                        tint = MsomajiBlue
                    )
                    Text(
                        text = "Sign In to Upload Resources",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = "Teachers, lecturers, and administrators can publish PDF books, schemes of work, lesson plans, notes, and past papers.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenAccount,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("upload_signin_button")
                    ) {
                        Text("Sign In or Register")
                    }
                }
            }
        }
        return
    }

    var selectedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(ResourceType.NOTES) }
    var selectedLevel by remember { mutableStateOf(EducationLevel.SECONDARY) }
    var subject by remember { mutableStateOf("") }
    var classGrade by remember { mutableStateOf("") }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            selectedPdfUri = uri
            if (title.isBlank()) {
                val tail = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.')
                if (!tail.isNullOrBlank()) {
                    title = tail.replace('_', ' ').replace('-', ' ')
                }
            }
        }
    }

    val suggestedSubjects = state.categories
        .filter { it.educationLevel == selectedLevel.name }
        .map { it.subject }
        .distinct()

    val suggestedClasses = state.categories
        .filter { it.educationLevel == selectedLevel.name }
        .map { it.classGrade }
        .distinct()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Upload Educational Resource",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Publishing as ${currentUser.fullName} (${currentUser.role})",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // PDF Picker Card
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedPdfUri != null) MsomajiGreenContainer else MsomajiBlueContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (selectedPdfUri != null) Icons.Default.CheckCircle else Icons.Default.AttachFile,
                            contentDescription = null,
                            tint = if (selectedPdfUri != null) MsomajiGreen else MsomajiBlue
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (selectedPdfUri != null) "PDF File Selected" else "Select PDF Document",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selectedPdfUri != null) MsomajiOnGreenContainer else MsomajiOnBlueContainer
                            )
                            Text(
                                text = selectedPdfUri?.lastPathSegment ?: "Supports PDF books, schemes, lesson plans, notes & exams",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (selectedPdfUri != null) MsomajiOnGreenContainer else MsomajiOnBlueContainer
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { pdfPickerLauncher.launch(arrayOf("application/pdf")) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("pick_pdf_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (selectedPdfUri == null) "Choose PDF from Device" else "Change PDF File")
                    }
                }
            }

            // Resource Type Selector
            Text("Resource Type", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ResourceType.entries.forEach { type ->
                    FilterChip(
                        selected = selectedType == type,
                        onClick = { selectedType = type },
                        label = { Text(type.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MsomajiBlueContainer,
                            selectedLabelColor = MsomajiOnBlueContainer
                        ),
                        modifier = Modifier.testTag("upload_type_${type.name}")
                    )
                }
            }

            // Education Level Selector
            Text("Education Level", style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                EducationLevel.entries.forEach { level ->
                    FilterChip(
                        selected = selectedLevel == level,
                        onClick = { selectedLevel = level },
                        label = { Text(level.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MsomajiGreenContainer,
                            selectedLabelColor = MsomajiOnGreenContainer
                        ),
                        modifier = Modifier.testTag("upload_level_${level.name}")
                    )
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Resource Title *") },
                placeholder = { Text("e.g., Form 3 Chemistry Term 2 Notes") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("upload_title_input")
            )

            OutlinedTextField(
                value = subject,
                onValueChange = { subject = it },
                label = { Text("Subject *") },
                placeholder = { Text("e.g., Mathematics, Biology, Computer Science") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("upload_subject_input")
            )

            if (suggestedSubjects.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    suggestedSubjects.take(6).forEach { s ->
                        SuggestionChip(
                            onClick = { subject = s },
                            label = { Text(s) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = classGrade,
                onValueChange = { classGrade = it },
                label = { Text("Class / Grade / Year *") },
                placeholder = { Text("e.g., Grade 6, Form 4, Diploma Yr 1, Year 2") },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("upload_class_input")
            )

            if (suggestedClasses.isNotEmpty()) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    suggestedClasses.take(6).forEach { c ->
                        SuggestionChip(
                            onClick = { classGrade = c },
                            label = { Text(c) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description & Topics Covered") },
                placeholder = { Text("Summarize chapters, exam year, or teaching objectives…") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("upload_description_input")
            )

            Button(
                onClick = {
                    val uri = selectedPdfUri ?: return@Button
                    onSubmitUpload(uri, title, description, selectedType, selectedLevel, subject, classGrade)
                },
                enabled = !state.isBusy && selectedPdfUri != null && title.isNotBlank() && subject.isNotBlank() && classGrade.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("publish_resource_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MsomajiGreen),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (state.isBusy) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
                } else {
                    Icon(Icons.Default.CloudUpload, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Publish Resource to Library")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
