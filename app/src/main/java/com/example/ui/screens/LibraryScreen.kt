package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.ResourceEntity
import com.example.data.ResourceSort
import com.example.data.ResourceType
import com.example.ui.MsomajiUiState
import com.example.ui.theme.MsomajiBlueContainer
import com.example.ui.theme.MsomajiGreenContainer
import com.example.ui.theme.MsomajiOnBlueContainer
import com.example.ui.theme.MsomajiOnGreenContainer

@Composable
fun LibraryScreen(
    state: MsomajiUiState,
    onQueryChange: (String) -> Unit,
    onSelectLevel: (EducationLevel?) -> Unit,
    onSelectType: (ResourceType?) -> Unit,
    onSelectSubject: (String?) -> Unit,
    onSelectClassGrade: (String?) -> Unit,
    onSelectSort: (ResourceSort) -> Unit,
    onClearFilters: () -> Unit,
    onPreviewResource: (ResourceEntity) -> Unit,
    onDownloadResource: (ResourceEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val filters = state.filters
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var subjectMenuExpanded by remember { mutableStateOf(false) }
    var classMenuExpanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = filters.query,
                onValueChange = onQueryChange,
                placeholder = { Text("Search title, subject, class, or author…") },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                },
                trailingIcon = {
                    if (filters.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("library_search_input")
            )

            // Education Level Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filters.selectedLevel == null,
                        onClick = { onSelectLevel(null) },
                        label = { Text("All Levels") },
                        modifier = Modifier.testTag("filter_level_ALL")
                    )
                }
                items(EducationLevel.entries) { level ->
                    FilterChip(
                        selected = filters.selectedLevel == level,
                        onClick = {
                            onSelectLevel(if (filters.selectedLevel == level) null else level)
                        },
                        label = { Text(level.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MsomajiBlueContainer,
                            selectedLabelColor = MsomajiOnBlueContainer
                        ),
                        modifier = Modifier.testTag("filter_level_${level.name}")
                    )
                }
            }

            // Resource Type Filter Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = filters.selectedType == null,
                        onClick = { onSelectType(null) },
                        label = { Text("All Formats") }
                    )
                }
                items(ResourceType.entries) { type ->
                    FilterChip(
                        selected = filters.selectedType == type,
                        onClick = {
                            onSelectType(if (filters.selectedType == type) null else type)
                        },
                        label = { Text(type.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MsomajiGreenContainer,
                            selectedLabelColor = MsomajiOnGreenContainer
                        ),
                        modifier = Modifier.testTag("filter_type_${type.name}")
                    )
                }
            }

            // Subject, Class, and Sort Dropdown Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { subjectMenuExpanded = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("subject_filter_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.FilterList, contentDescription = null)
                        Text(
                            text = filters.selectedSubject ?: "Subject",
                            maxLines = 1,
                            modifier = Modifier.padding(start = 6.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = subjectMenuExpanded,
                        onDismissRequest = { subjectMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All Subjects") },
                            onClick = {
                                onSelectSubject(null)
                                subjectMenuExpanded = false
                            }
                        )
                        state.availableSubjects.forEach { subj ->
                            DropdownMenuItem(
                                text = { Text(subj) },
                                onClick = {
                                    onSelectSubject(subj)
                                    subjectMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    OutlinedButton(
                        onClick = { classMenuExpanded = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("class_filter_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = filters.selectedClassGrade ?: "Class/Yr",
                            maxLines = 1
                        )
                    }
                    DropdownMenu(
                        expanded = classMenuExpanded,
                        onDismissRequest = { classMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All Classes") },
                            onClick = {
                                onSelectClassGrade(null)
                                classMenuExpanded = false
                            }
                        )
                        state.availableClasses.forEach { cls ->
                            DropdownMenuItem(
                                text = { Text(cls) },
                                onClick = {
                                    onSelectClassGrade(cls)
                                    classMenuExpanded = false
                                }
                            )
                        }
                    }
                }

                Box {
                    OutlinedButton(
                        onClick = { sortMenuExpanded = true },
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("sort_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Sort, contentDescription = "Sort")
                    }
                    DropdownMenu(
                        expanded = sortMenuExpanded,
                        onDismissRequest = { sortMenuExpanded = false }
                    ) {
                        ResourceSort.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label) },
                                onClick = {
                                    onSelectSort(option)
                                    sortMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Active Results Header
            val hasActiveFilters = filters.query.isNotBlank() ||
                filters.selectedLevel != null ||
                filters.selectedType != null ||
                filters.selectedSubject != null ||
                filters.selectedClassGrade != null

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${state.filteredResources.size} educational resources",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (hasActiveFilters) {
                    TextButton(onClick = onClearFilters) {
                        Text("Reset Filters")
                    }
                }
            }
        }

        if (state.filteredResources.isEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            EmptyLibraryView(
                title = "No matching resources",
                subtitle = "Try clearing a filter or searching with another subject or keyword.",
                actionLabel = "Reset Filters",
                onAction = onClearFilters
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(state.filteredResources, key = { it.id }) { resource ->
                    ResourceCard(
                        resource = resource,
                        onPreviewClick = { onPreviewResource(resource) },
                        onDownloadClick = { onDownloadResource(resource) }
                    )
                }
            }
        }
    }
}
