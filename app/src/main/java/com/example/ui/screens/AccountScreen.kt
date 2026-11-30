package com.example.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.UserRole
import com.example.ui.MsomajiUiState
import com.example.ui.theme.MsomajiBlue
import com.example.ui.theme.MsomajiBlueContainer
import com.example.ui.theme.MsomajiGreen
import com.example.ui.theme.MsomajiGreenContainer
import com.example.ui.theme.MsomajiOnBlueContainer
import com.example.ui.theme.MsomajiOnGreenContainer

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AccountScreen(
    state: MsomajiUiState,
    onLogin: (String, String) -> Unit,
    onRegister: (String, String, String, UserRole, String) -> Unit,
    onLogout: () -> Unit,
    onOpenAdminDashboard: () -> Unit,
    onTestPhpServer: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val user = state.currentUser
    var serverUrlInput by remember(state.phpServerUrl) { mutableStateOf(state.phpServerUrl) }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (user == null) {
                var isRegisterMode by remember { mutableStateOf(false) }
                var fullName by remember { mutableStateOf("") }
                var email by remember { mutableStateOf("") }
                var password by remember { mutableStateOf("") }
                var institution by remember { mutableStateOf("") }
                var registerRole by remember { mutableStateOf(UserRole.STUDENT) }

                Text(
                    text = "MSOMAJI Account",
                    style = MaterialTheme.typography.headlineSmall
                )

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = !isRegisterMode,
                        onClick = { isRegisterMode = false },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        modifier = Modifier.testTag("auth_tab_login")
                    ) { Text("Sign In") }
                    SegmentedButton(
                        selected = isRegisterMode,
                        onClick = { isRegisterMode = true },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        modifier = Modifier.testTag("auth_tab_register")
                    ) { Text("Create Account") }
                }

                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (isRegisterMode) {
                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it },
                                label = { Text("Full Name *") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("register_name_input")
                            )
                            OutlinedTextField(
                                value = institution,
                                onValueChange = { institution = it },
                                label = { Text("School / College / University") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Text("Account Type", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(UserRole.STUDENT, UserRole.TEACHER).forEach { r ->
                                    FilterChip(
                                        selected = registerRole == r,
                                        onClick = { registerRole = r },
                                        label = { Text(r.label) }
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email Address *") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_email_input")
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Password *") },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_password_input")
                        )

                        Button(
                            onClick = {
                                if (isRegisterMode) {
                                    onRegister(fullName, email, password, registerRole, institution)
                                } else {
                                    onLogin(email, password)
                                }
                            },
                            enabled = !state.isBusy,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("auth_submit_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = MsomajiBlue)
                        ) {
                            Text(if (isRegisterMode) "Register & Sign In" else "Sign In")
                        }
                    }
                }

                // Quick Evaluation Sign-In Chips
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MsomajiBlueContainer)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Quick Role Sign-In",
                            style = MaterialTheme.typography.titleSmall,
                            color = MsomajiOnBlueContainer
                        )
                        Text(
                            text = "Test Student, Teacher, or Admin capabilities immediately:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MsomajiOnBlueContainer.copy(alpha = 0.85f)
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = { onLogin("admin@msomaji.edu", "Admin@123") },
                                modifier = Modifier.testTag("quick_login_admin")
                            ) { Text("Admin") }
                            OutlinedButton(
                                onClick = { onLogin("teacher@msomaji.edu", "Teacher@123") },
                                modifier = Modifier.testTag("quick_login_teacher")
                            ) { Text("Teacher") }
                            OutlinedButton(
                                onClick = { onLogin("student@msomaji.edu", "Student@123") },
                                modifier = Modifier.testTag("quick_login_student")
                            ) { Text("Student") }
                        }
                    }
                }
            } else {
                // Signed-In Profile Card
                Card(
                    shape = MaterialTheme.shapes.extraLarge,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(CircleShape)
                                    .background(MsomajiBlue),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = user.fullName,
                                    tint = Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = user.fullName,
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = user.email,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (user.institution.isNotBlank()) {
                                    Text(
                                        text = user.institution,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MsomajiGreen
                                    )
                                }
                            }
                            PillTag(
                                text = user.role,
                                containerColor = MsomajiGreenContainer,
                                contentColor = MsomajiOnGreenContainer,
                                icon = Icons.Default.School
                            )
                        }

                        val myUploads = state.allResources.count { it.uploadedByUserId == user.id }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("My Uploaded Resources", style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    text = "$myUploads files",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        if (user.role == UserRole.ADMIN.name) {
                            Button(
                                onClick = onOpenAdminDashboard,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("profile_open_admin"),
                                colors = ButtonDefaults.buttonColors(containerColor = MsomajiBlue)
                            ) {
                                Text("Open Admin Dashboard")
                            }
                        }

                        OutlinedButton(
                            onClick = onLogout,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("logout_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sign Out")
                        }
                    }
                }
            }

            // Self-Hosted PHP 8+ / MySQL Server Sync Card
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.CloudDone, contentDescription = null, tint = MsomajiGreen)
                        Text(
                            text = "PHP 8+ & MySQL Server Connection",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Text(
                        text = "Optional: Connect this app to your hosted MSOMAJI PHP/MySQL web platform (source included in msomaji-web/ with database.sql & PWA support).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = serverUrlInput,
                        onValueChange = { serverUrlInput = it },
                        label = { Text("Hosted PHP Server URL") },
                        placeholder = { Text("https://msomaji.yourdomain.com") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { onTestPhpServer(serverUrlInput) },
                        enabled = !state.isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MsomajiGreen)
                    ) {
                        Text("Save & Test PHP API")
                    }
                    state.phpSyncStatus?.let { statusMsg ->
                        Text(
                            text = statusMsg,
                            style = MaterialTheme.typography.bodySmall,
                            color = MsomajiBlue
                        )
                    }
                }
            }
        }
    }
}
