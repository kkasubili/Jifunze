package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CategoryEntity
import com.example.data.EducationLevel
import com.example.data.ResourceEntity
import com.example.data.ResourceType
import com.example.data.UserEntity
import com.example.data.UserRole
import com.example.ui.MsomajiUiState
import com.example.ui.theme.MsomajiBlue
import com.example.ui.theme.MsomajiBlueContainer
import com.example.ui.theme.MsomajiError
import com.example.ui.theme.MsomajiGreen
import com.example.ui.theme.MsomajiGreenContainer
import com.example.ui.theme.MsomajiOnBlueContainer
import com.example.ui.theme.MsomajiOnGreenContainer
import com.example.ui.theme.MsomajiTeal
import com.example.ui.theme.MsomajiTealContainer

@Composable
fun AdminDashboardScreen(
    state: MsomajiUiState,
    onOpenAccount: () -> Unit,
    onOpenUpload: () -> Unit,
    onPreviewResource: (ResourceEntity) -> Unit,
    onUpdateResource: (ResourceEntity) -> Unit,
    onDeleteResource: (ResourceEntity) -> Unit,
    onToggleUserActive: (UserEntity) -> Unit,
    onChangeUserRole: (UserEntity, UserRole) -> Unit,
    onDeleteUser: (UserEntity) -> Unit,
    onAddCategory: (EducationLevel, String, String, String) -> Unit,
    onUpdateCategory: (CategoryEntity) -> Unit,
    onDeleteCategory: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val currentUser = state.currentUser
    val isAdmin = currentUser?.role == UserRole.ADMIN.name

    if (!isAdmin) {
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
                        imageVector = if (currentUser == null) Icons.Default.Lock else Icons.Default.AdminPanelSettings,
                        contentDescription = "Administrator access required",
                        tint = MsomajiBlue,
                        modifier = Modifier.size(44.dp)
                    )
                    Text(
                        text = "Administrator Dashboard",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = if (currentUser == null) {
                            "Sign in with an Administrator account (or tap the Admin demo login on the Account tab) to manage resources, users, categories, and download statistics."
                        } else {
                            "Signed in as ${currentUser.fullName} (${currentUser.role}). Only Admin accounts can access user & category management."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenAccount,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_signin_button")
                    ) {
                        Text(if (currentUser == null) "Go to Sign In" else "Switch Account")
                    }
                }
            }
        }
        return
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var editingResource by remember { mutableStateOf<ResourceEntity?>(null) }
    var deletingResource by remember { mutableStateOf<ResourceEntity?>(null) }
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var roleEditingUser by remember { mutableStateOf<UserEntity?>(null) }

    val tabs = listOf("Statistics", "Resources", "Users", "Categories")

    Column(modifier = modifier.fillMaxSize()) {
        // Header strip
        Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 2.dp) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Admin Dashboard",
                            style = MaterialTheme.typography.headlineSmall
                        )
                        Text(
                            text = "Manage files, users, categories & analytics",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = onOpenUpload,
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("admin_upload_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = MsomajiGreen)
                    ) {
                        Icon(Icons.Default.CloudUpload, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Upload")
                    }
                }

                ScrollableTabRow(
                    selectedTabIndex = selectedTab,
                    edgePadding = 16.dp
                ) {
                    tabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedTab == index,
                            onClick = { selectedTab = index },
                            text = { Text(title) },
                            modifier = Modifier.testTag("admin_tab_$title")
                        )
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> AdminStatsTab(state = state, onPreviewResource = onPreviewResource)
            1 -> AdminResourcesTab(
                resources = state.allResources,
                onPreview = onPreviewResource,
                onEdit = { editingResource = it },
                onDelete = { deletingResource = it }
            )
            2 -> AdminUsersTab(
                users = state.users,
                currentUserId = currentUser.id,
                onToggleActive = onToggleUserActive,
                onChangeRole = { roleEditingUser = it },
                onDelete = onDeleteUser
            )
            3 -> AdminCategoriesTab(
                categories = state.categories,
                onAddClick = { showAddCategoryDialog = true },
                onEditClick = { editingCategory = it },
                onDeleteClick = onDeleteCategory
            )
        }
    }

    editingResource?.let { res ->
        EditResourceDialog(
            resource = res,
            onDismiss = { editingResource = null },
            onSave = { updated ->
                onUpdateResource(updated)
                editingResource = null
            }
        )
    }

    deletingResource?.let { res ->
        AlertDialog(
            onDismissRequest = { deletingResource = null },
            title = { Text("Delete Resource?") },
            text = { Text("Remove \"${res.title}\" permanently from the library?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteResource(res)
                        deletingResource = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MsomajiError)
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingResource = null }) { Text("Cancel") }
            }
        )
    }

    if (showAddCategoryDialog) {
        CategoryDialog(
            existing = null,
            onDismiss = { showAddCategoryDialog = false },
            onConfirm = { level, subject, cls, desc ->
                onAddCategory(level, subject, cls, desc)
                showAddCategoryDialog = false
            }
        )
    }

    editingCategory?.let { cat ->
        CategoryDialog(
            existing = cat,
            onDismiss = { editingCategory = null },
            onConfirm = { level, subject, cls, desc ->
                onUpdateCategory(
                    cat.copy(
                        educationLevel = level.name,
                        subject = subject,
                        classGrade = cls,
                        description = desc
                    )
                )
                editingCategory = null
            }
        )
    }

    roleEditingUser?.let { user ->
        RoleSelectionDialog(
            user = user,
            onDismiss = { roleEditingUser = null },
            onSelectRole = { role ->
                onChangeUserRole(user, role)
                roleEditingUser = null
            }
        )
    }
}

@Composable
private fun AdminStatsTab(
    state: MsomajiUiState,
    onPreviewResource: (ResourceEntity) -> Unit
) {
    val downloadsByLevel = EducationLevel.entries.map { level ->
        level to state.allResources
            .filter { it.educationLevel == level.name }
            .sumOf { it.downloadCount }
    }
    val topResources = state.allResources.sortedByDescending { it.downloadCount }.take(5)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(
                    label = "Total Files",
                    value = "${state.allResources.size}",
                    icon = Icons.Default.LibraryBooks,
                    containerColor = MsomajiBlueContainer,
                    accentColor = MsomajiBlue,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Downloads",
                    value = "${state.totalDownloads}",
                    icon = Icons.Default.Download,
                    containerColor = MsomajiGreenContainer,
                    accentColor = MsomajiGreen,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StatTile(
                    label = "Users",
                    value = "${state.users.size}",
                    icon = Icons.Default.Group,
                    containerColor = MsomajiTealContainer,
                    accentColor = MsomajiTeal,
                    modifier = Modifier.weight(1f)
                )
                StatTile(
                    label = "Categories",
                    value = "${state.categories.size}",
                    icon = Icons.Default.Category,
                    containerColor = MsomajiBlueContainer,
                    accentColor = MsomajiBlue,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Downloads by Education Level Chart
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.BarChart, contentDescription = null, tint = MsomajiBlue)
                        Text(
                            text = "Downloads by Education Level",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    val maxDownloads = (downloadsByLevel.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
                    val barColors = listOf(MsomajiBlue, MsomajiGreen, MsomajiTeal, MsomajiBlue)

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        val slotWidth = size.width / downloadsByLevel.size.coerceAtLeast(1)
                        val barWidth = slotWidth * 0.5f
                        downloadsByLevel.forEachIndexed { idx, (_, count) ->
                            val ratio = count.toFloat() / maxDownloads.toFloat()
                            val barHeight = (size.height - 16f) * ratio.coerceAtLeast(0.05f)
                            val left = idx * slotWidth + (slotWidth - barWidth) / 2f
                            drawRoundRect(
                                color = barColors[idx % barColors.size],
                                topLeft = Offset(left, size.height - barHeight),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(14f, 14f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth()) {
                        downloadsByLevel.forEach { (level, count) ->
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "$count",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = level.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Top Downloaded Resources",
                style = MaterialTheme.typography.titleMedium
            )
        }
        items(topResources, key = { "top_${it.id}" }) { res ->
            Card(
                onClick = { onPreviewResource(res) },
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = res.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${EducationLevel.fromString(res.educationLevel).label} • ${res.subject}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    PillTag(
                        text = "${res.downloadCount} dl",
                        containerColor = MsomajiGreenContainer,
                        contentColor = MsomajiOnGreenContainer,
                        icon = Icons.Default.Download
                    )
                }
            }
        }

        item {
            Text(
                text = "Recent Download Activity",
                style = MaterialTheme.typography.titleMedium
            )
        }
        items(state.downloadLogs.take(10), key = { "log_${it.id}" }) { log ->
            Surface(
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = log.resourceTitle,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "By ${log.userName} • ${formatDateShort(log.downloadedAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = EducationLevel.fromString(log.educationLevel).shortLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MsomajiBlue
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminResourcesTab(
    resources: List<ResourceEntity>,
    onPreview: (ResourceEntity) -> Unit,
    onEdit: (ResourceEntity) -> Unit,
    onDelete: (ResourceEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(resources, key = { "adm_res_${it.id}" }) { res ->
            Card(
                onClick = { onPreview(res) },
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = res.title,
                            style = MaterialTheme.typography.titleSmall,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${ResourceType.fromString(res.resourceType).shortLabel} • ${res.subject} (${res.classGrade})",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${res.downloadCount} downloads • ${res.pageCount} pages",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = { onEdit(res) },
                        modifier = Modifier.testTag("admin_edit_resource_${res.id}")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit resource", tint = MsomajiBlue)
                    }
                    IconButton(
                        onClick = { onDelete(res) },
                        modifier = Modifier.testTag("admin_delete_resource_${res.id}")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete resource", tint = MsomajiError)
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminUsersTab(
    users: List<UserEntity>,
    currentUserId: Long,
    onToggleActive: (UserEntity) -> Unit,
    onChangeRole: (UserEntity) -> Unit,
    onDelete: (UserEntity) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(users, key = { "adm_usr_${it.id}" }) { user ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(user.fullName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = user.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (user.institution.isNotBlank()) {
                                Text(
                                    text = user.institution,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        PillTag(
                            text = user.role,
                            containerColor = if (user.role == UserRole.ADMIN.name) MsomajiBlueContainer else MsomajiGreenContainer,
                            contentColor = if (user.role == UserRole.ADMIN.name) MsomajiOnBlueContainer else MsomajiOnGreenContainer
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = if (user.isActive) "Active" else "Suspended",
                                style = MaterialTheme.typography.labelMedium
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = user.isActive,
                                onCheckedChange = { onToggleActive(user) },
                                enabled = user.id != currentUserId
                            )
                        }

                        Row {
                            OutlinedButton(
                                onClick = { onChangeRole(user) },
                                modifier = Modifier.height(40.dp)
                            ) {
                                Text("Role")
                            }
                            if (user.id != currentUserId) {
                                IconButton(onClick = { onDelete(user) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete user", tint = MsomajiError)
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
private fun AdminCategoriesTab(
    categories: List<CategoryEntity>,
    onAddClick: () -> Unit,
    onEditClick: (CategoryEntity) -> Unit,
    onDeleteClick: (Long) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = onAddClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("admin_add_category_button"),
                colors = ButtonDefaults.buttonColors(containerColor = MsomajiBlue)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add Subject / Class Category")
            }
        }
        items(categories, key = { "adm_cat_${it.id}" }) { cat ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${cat.subject} — ${cat.classGrade}",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = EducationLevel.fromString(cat.educationLevel).label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MsomajiGreen
                        )
                        if (cat.description.isNotBlank()) {
                            Text(
                                text = cat.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    IconButton(onClick = { onEditClick(cat) }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit category", tint = MsomajiBlue)
                    }
                    IconButton(onClick = { onDeleteClick(cat.id) }) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete category", tint = MsomajiError)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditResourceDialog(
    resource: ResourceEntity,
    onDismiss: () -> Unit,
    onSave: (ResourceEntity) -> Unit
) {
    var title by remember { mutableStateOf(resource.title) }
    var subject by remember { mutableStateOf(resource.subject) }
    var classGrade by remember { mutableStateOf(resource.classGrade) }
    var description by remember { mutableStateOf(resource.description) }
    var level by remember { mutableStateOf(EducationLevel.fromString(resource.educationLevel)) }
    var type by remember { mutableStateOf(ResourceType.fromString(resource.resourceType)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Resource") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title") })
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject") })
                OutlinedTextField(value = classGrade, onValueChange = { classGrade = it }, label = { Text("Class/Grade") })
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, maxLines = 3)
                Text("Level", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EducationLevel.entries.forEach { lvl ->
                        FilterChip(
                            selected = level == lvl,
                            onClick = { level = lvl },
                            label = { Text(lvl.shortLabel) }
                        )
                    }
                }
                Text("Type", style = MaterialTheme.typography.labelMedium)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ResourceType.entries.forEach { rt ->
                        FilterChip(
                            selected = type == rt,
                            onClick = { type = rt },
                            label = { Text(rt.shortLabel) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        resource.copy(
                            title = title.trim().ifBlank { resource.title },
                            subject = subject.trim().ifBlank { resource.subject },
                            classGrade = classGrade.trim().ifBlank { resource.classGrade },
                            description = description.trim(),
                            educationLevel = level.name,
                            resourceType = type.name
                        )
                    )
                }
            ) { Text("Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryDialog(
    existing: CategoryEntity?,
    onDismiss: () -> Unit,
    onConfirm: (EducationLevel, String, String, String) -> Unit
) {
    var level by remember {
        mutableStateOf(
            existing?.let { EducationLevel.fromString(it.educationLevel) } ?: EducationLevel.SECONDARY
        )
    }
    var subject by remember { mutableStateOf(existing?.subject ?: "") }
    var classGrade by remember { mutableStateOf(existing?.classGrade ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add Category" else "Edit Category") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EducationLevel.entries.forEach { lvl ->
                        FilterChip(
                            selected = level == lvl,
                            onClick = { level = lvl },
                            label = { Text(lvl.shortLabel) }
                        )
                    }
                }
                OutlinedTextField(value = subject, onValueChange = { subject = it }, label = { Text("Subject *") })
                OutlinedTextField(value = classGrade, onValueChange = { classGrade = it }, label = { Text("Class / Grade *") })
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(level, subject, classGrade, description) },
                enabled = subject.isNotBlank() && classGrade.isNotBlank()
            ) { Text(if (existing == null) "Add" else "Save") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun RoleSelectionDialog(
    user: UserEntity,
    onDismiss: () -> Unit,
    onSelectRole: (UserRole) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Change Role: ${user.fullName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                UserRole.entries.forEach { role ->
                    OutlinedButton(
                        onClick = { onSelectRole(role) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(role.label)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
