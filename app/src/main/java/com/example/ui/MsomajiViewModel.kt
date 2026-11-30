package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CategoryEntity
import com.example.data.DownloadLogEntity
import com.example.data.EducationLevel
import com.example.data.MsomajiRepository
import com.example.data.ResourceEntity
import com.example.data.ResourceSort
import com.example.data.ResourceType
import com.example.data.UserEntity
import com.example.data.UserRole
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FilterState(
    val query: String = "",
    val selectedLevel: EducationLevel? = null,
    val selectedType: ResourceType? = null,
    val selectedSubject: String? = null,
    val selectedClassGrade: String? = null,
    val sort: ResourceSort = ResourceSort.LATEST
)

data class MsomajiUiState(
    val isReady: Boolean = false,
    val currentUser: UserEntity? = null,
    val allResources: List<ResourceEntity> = emptyList(),
    val filteredResources: List<ResourceEntity> = emptyList(),
    val categories: List<CategoryEntity> = emptyList(),
    val users: List<UserEntity> = emptyList(),
    val downloadLogs: List<DownloadLogEntity> = emptyList(),
    val filters: FilterState = FilterState(),
    val availableSubjects: List<String> = emptyList(),
    val availableClasses: List<String> = emptyList(),
    val totalDownloads: Int = 0,
    val phpServerUrl: String = "",
    val phpSyncStatus: String? = null,
    val isBusy: Boolean = false,
    val bannerMessage: String? = null,
    val errorMessage: String? = null
)

class MsomajiViewModel(application: Application) : AndroidViewModel(application) {

    val repository = MsomajiRepository(application.applicationContext)

    private val filterFlow = MutableStateFlow(FilterState())
    private val statusFlow = MutableStateFlow(StatusFlags())

    private data class StatusFlags(
        val isReady: Boolean = false,
        val isBusy: Boolean = false,
        val phpSyncStatus: String? = null,
        val bannerMessage: String? = null,
        val errorMessage: String? = null
    )

    val uiState: StateFlow<MsomajiUiState> = combine(
        repository.allResources,
        repository.allCategories,
        repository.allUsers,
        repository.recentDownloadLogs,
        repository.currentUser,
        repository.phpServerUrl,
        filterFlow,
        statusFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val resources = values[0] as List<ResourceEntity>
        @Suppress("UNCHECKED_CAST")
        val categories = values[1] as List<CategoryEntity>
        @Suppress("UNCHECKED_CAST")
        val users = values[2] as List<UserEntity>
        @Suppress("UNCHECKED_CAST")
        val logs = values[3] as List<DownloadLogEntity>
        val user = values[4] as UserEntity?
        val serverUrl = values[5] as String
        val filters = values[6] as FilterState
        val status = values[7] as StatusFlags

        val subjects = (categories.map { it.subject } + resources.map { it.subject })
            .distinct()
            .sorted()

        val classes = (categories
            .filter { filters.selectedLevel == null || it.educationLevel == filters.selectedLevel.name }
            .map { it.classGrade } +
            resources
                .filter { filters.selectedLevel == null || it.educationLevel == filters.selectedLevel.name }
                .map { it.classGrade })
            .distinct()
            .sorted()

        val filtered = resources
            .filter { res ->
                val matchesQuery = filters.query.isBlank() ||
                    res.title.contains(filters.query, ignoreCase = true) ||
                    res.subject.contains(filters.query, ignoreCase = true) ||
                    res.classGrade.contains(filters.query, ignoreCase = true) ||
                    res.description.contains(filters.query, ignoreCase = true) ||
                    res.uploadedByName.contains(filters.query, ignoreCase = true)
                val matchesLevel = filters.selectedLevel == null || res.educationLevel == filters.selectedLevel.name
                val matchesType = filters.selectedType == null || res.resourceType == filters.selectedType.name
                val matchesSubject = filters.selectedSubject == null || res.subject.equals(filters.selectedSubject, ignoreCase = true)
                val matchesClass = filters.selectedClassGrade == null || res.classGrade.equals(filters.selectedClassGrade, ignoreCase = true)
                matchesQuery && matchesLevel && matchesType && matchesSubject && matchesClass
            }
            .let { list ->
                when (filters.sort) {
                    ResourceSort.LATEST -> list.sortedByDescending { it.createdAt }
                    ResourceSort.MOST_DOWNLOADED -> list.sortedByDescending { it.downloadCount }
                    ResourceSort.TITLE_ASC -> list.sortedBy { it.title.lowercase() }
                }
            }

        MsomajiUiState(
            isReady = status.isReady,
            currentUser = user,
            allResources = resources,
            filteredResources = filtered,
            categories = categories,
            users = users,
            downloadLogs = logs,
            filters = filters,
            availableSubjects = subjects,
            availableClasses = classes,
            totalDownloads = resources.sumOf { it.downloadCount },
            phpServerUrl = serverUrl,
            phpSyncStatus = status.phpSyncStatus,
            isBusy = status.isBusy,
            bannerMessage = status.bannerMessage,
            errorMessage = status.errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MsomajiUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            statusFlow.update { it.copy(isReady = true) }
        }
    }

    fun clearMessages() {
        statusFlow.update { it.copy(bannerMessage = null, errorMessage = null) }
    }

    fun setSearchQuery(query: String) {
        filterFlow.update { it.copy(query = query) }
    }

    fun selectLevel(level: EducationLevel?) {
        filterFlow.update { it.copy(selectedLevel = level, selectedClassGrade = null) }
    }

    fun selectType(type: ResourceType?) {
        filterFlow.update { it.copy(selectedType = type) }
    }

    fun selectSubject(subject: String?) {
        filterFlow.update { it.copy(selectedSubject = subject) }
    }

    fun selectClassGrade(classGrade: String?) {
        filterFlow.update { it.copy(selectedClassGrade = classGrade) }
    }

    fun selectSort(sort: ResourceSort) {
        filterFlow.update { it.copy(sort = sort) }
    }

    fun clearFilters() {
        filterFlow.value = FilterState()
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            statusFlow.update { it.copy(isBusy = true, errorMessage = null) }
            repository.login(email, password)
                .onSuccess { user ->
                    statusFlow.update {
                        it.copy(
                            isBusy = false,
                            bannerMessage = "Welcome back, ${user.fullName}!"
                        )
                    }
                }
                .onFailure { err ->
                    statusFlow.update {
                        it.copy(isBusy = false, errorMessage = err.message ?: "Login failed")
                    }
                }
        }
    }

    fun register(
        fullName: String,
        email: String,
        password: String,
        role: UserRole,
        institution: String
    ) {
        viewModelScope.launch {
            statusFlow.update { it.copy(isBusy = true, errorMessage = null) }
            repository.register(fullName, email, password, role, institution)
                .onSuccess { user ->
                    statusFlow.update {
                        it.copy(
                            isBusy = false,
                            bannerMessage = "Account created for ${user.fullName}!"
                        )
                    }
                }
                .onFailure { err ->
                    statusFlow.update {
                        it.copy(isBusy = false, errorMessage = err.message ?: "Registration failed")
                    }
                }
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.logout()
            statusFlow.update { it.copy(bannerMessage = "Signed out of MSOMAJI.") }
        }
    }

    fun uploadResource(
        pdfUri: Uri,
        title: String,
        description: String,
        type: ResourceType,
        level: EducationLevel,
        subject: String,
        classGrade: String,
        onSuccess: (Long) -> Unit = {}
    ) {
        val user = uiState.value.currentUser
        if (user == null) {
            statusFlow.update { it.copy(errorMessage = "Please sign in before uploading resources.") }
            return
        }
        viewModelScope.launch {
            statusFlow.update { it.copy(isBusy = true, errorMessage = null) }
            repository.importAndSaveResource(
                pdfUri = pdfUri,
                title = title,
                description = description,
                resourceType = type,
                educationLevel = level,
                subject = subject,
                classGrade = classGrade,
                uploader = user
            ).onSuccess { saved ->
                statusFlow.update {
                    it.copy(
                        isBusy = false,
                        bannerMessage = "\"${saved.title}\" published (${saved.pageCount} pages)."
                    )
                }
                onSuccess(saved.id)
            }.onFailure { err ->
                statusFlow.update {
                    it.copy(isBusy = false, errorMessage = err.message ?: "Upload failed.")
                }
            }
        }
    }

    fun updateResource(resource: ResourceEntity) {
        viewModelScope.launch {
            repository.updateResource(resource)
            statusFlow.update { it.copy(bannerMessage = "Updated \"${resource.title}\".") }
        }
    }

    fun deleteResource(resource: ResourceEntity) {
        viewModelScope.launch {
            repository.deleteResource(resource)
            statusFlow.update { it.copy(bannerMessage = "Deleted \"${resource.title}\".") }
        }
    }

    fun recordDownloadAndExport(resource: ResourceEntity, destUri: Uri?) {
        viewModelScope.launch {
            repository.recordDownload(resource, uiState.value.currentUser)
            if (destUri != null) {
                repository.pdfManager.exportPdfToUri(resource.filePath, destUri)
                    .onSuccess {
                        statusFlow.update {
                            it.copy(bannerMessage = "Saved \"${resource.fileName}\" to your device.")
                        }
                    }
                    .onFailure { err ->
                        statusFlow.update {
                            it.copy(errorMessage = err.message ?: "Could not save file.")
                        }
                    }
            } else {
                statusFlow.update {
                    it.copy(bannerMessage = "Download recorded for \"${resource.title}\".")
                }
            }
        }
    }

    suspend fun renderPdfPage(filePath: String, pageIndex: Int, widthPx: Int = 1080): Bitmap? {
        return repository.pdfManager.renderPdfPage(filePath, pageIndex, widthPx)
    }

    fun addCategory(level: EducationLevel, subject: String, classGrade: String, description: String) {
        viewModelScope.launch {
            repository.addCategory(level, subject, classGrade, description)
                .onSuccess {
                    statusFlow.update { it.copy(bannerMessage = "Category \"$subject ($classGrade)\" added.") }
                }
                .onFailure { err ->
                    statusFlow.update { it.copy(errorMessage = err.message ?: "Could not add category.") }
                }
        }
    }

    fun updateCategory(category: CategoryEntity) {
        viewModelScope.launch {
            repository.updateCategory(category)
            statusFlow.update { it.copy(bannerMessage = "Category updated.") }
        }
    }

    fun deleteCategory(categoryId: Long) {
        viewModelScope.launch {
            repository.deleteCategory(categoryId)
            statusFlow.update { it.copy(bannerMessage = "Category deleted.") }
        }
    }

    fun toggleUserActive(user: UserEntity) {
        viewModelScope.launch {
            if (user.id == uiState.value.currentUser?.id) {
                statusFlow.update { it.copy(errorMessage = "You cannot suspend your own active session.") }
                return@launch
            }
            val updated = user.copy(isActive = !user.isActive)
            repository.updateUser(updated)
            statusFlow.update {
                it.copy(bannerMessage = "${user.fullName} is now ${if (updated.isActive) "Active" else "Suspended"}.")
            }
        }
    }

    fun changeUserRole(user: UserEntity, newRole: UserRole) {
        viewModelScope.launch {
            repository.updateUser(user.copy(role = newRole.name))
            statusFlow.update {
                it.copy(bannerMessage = "Updated ${user.fullName}'s role to ${newRole.label}.")
            }
        }
    }

    fun deleteUser(user: UserEntity) {
        viewModelScope.launch {
            if (user.id == uiState.value.currentUser?.id) {
                statusFlow.update { it.copy(errorMessage = "You cannot delete the currently signed-in admin.") }
                return@launch
            }
            repository.deleteUser(user.id)
            statusFlow.update { it.copy(bannerMessage = "Removed user ${user.fullName}.") }
        }
    }

    fun saveAndTestPhpServer(url: String) {
        viewModelScope.launch {
            statusFlow.update { it.copy(isBusy = true, phpSyncStatus = null) }
            repository.savePhpServerUrl(url)
            if (url.isBlank()) {
                statusFlow.update { it.copy(isBusy = false, phpSyncStatus = "Cleared server URL. Running in local library mode.") }
                return@launch
            }
            repository.testPhpServerConnection(url)
                .onSuccess { summary ->
                    statusFlow.update { it.copy(isBusy = false, phpSyncStatus = summary.message) }
                }
                .onFailure { err ->
                    statusFlow.update {
                        it.copy(isBusy = false, phpSyncStatus = "Connection check: ${err.message}")
                    }
                }
        }
    }
}
