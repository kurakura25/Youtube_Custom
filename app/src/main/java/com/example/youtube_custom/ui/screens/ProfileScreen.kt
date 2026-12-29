package com.example.youtube_custom.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.youtube_custom.ui.components.ChannelAvatar
import com.example.youtube_custom.ui.theme.BrandRed
import com.example.youtube_custom.viewmodel.MainUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    uiState: MainUiState,
    onBackClick: () -> Unit,
    onUpdateProfile: (String, String) -> Boolean,
    onToggleDarkMode: (Boolean) -> Unit,
    onToggleNotifications: (Boolean) -> Unit,
    onShowMessage: (String) -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }
    var showAboutDialog by remember { mutableStateOf(false) }
    var nameDraft by remember(uiState.user.name) { mutableStateOf(uiState.user.name) }
    var emailDraft by remember(uiState.user.email) { mutableStateOf(uiState.user.email) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text("Hồ sơ cá nhân") },
            navigationIcon = {
                IconButton(onClick = onBackClick) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                }
            }
        )

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ChannelAvatar(
                        name = uiState.user.name,
                        colorHex = 0xFFE52D27,
                        size = 82.dp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = uiState.user.name,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.user.email,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            nameDraft = uiState.user.name
                            emailDraft = uiState.user.email
                            showEditDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BrandRed),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = null, tint = Color.White)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Chỉnh sửa hồ sơ", color = Color.White)
                    }
                }
            }

            item {
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                SettingSwitchRow(
                    icon = Icons.Outlined.DarkMode,
                    title = "Giao diện tối (Dark Mode)",
                    subtitle = if (uiState.isDarkMode) "Đang bật nền tối" else "Đang bật nền sáng",
                    checked = uiState.isDarkMode,
                    onCheckedChange = onToggleDarkMode
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                SettingSwitchRow(
                    icon = Icons.Outlined.Notifications,
                    title = "Thông báo video mới",
                    subtitle = if (uiState.notificationsEnabled) "Nhận thông báo trong ứng dụng" else "Đã tắt thông báo",
                    checked = uiState.notificationsEnabled,
                    onCheckedChange = onToggleNotifications
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                SettingActionRow(
                    icon = Icons.Outlined.Info,
                    title = "Giới thiệu ứng dụng",
                    subtitle = "Thông tin học phần và mô tả dự án",
                    onClick = { showAboutDialog = true }
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                SettingActionRow(
                    icon = Icons.Outlined.Verified,
                    title = "Phiên bản ứng dụng",
                    subtitle = "1.0.0 (com.example.youtube_custom)",
                    onClick = { onShowMessage("YouTube Custom phiên bản 1.0.0") }
                )
            }
        }
    }

    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Chỉnh sửa hồ sơ") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = nameDraft,
                        onValueChange = { nameDraft = it },
                        label = { Text("Tên hiển thị") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = emailDraft,
                        onValueChange = { emailDraft = it },
                        label = { Text("Email mẫu") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (onUpdateProfile(nameDraft, emailDraft)) {
                        showEditDialog = false
                        onShowMessage("Đã cập nhật hồ sơ")
                    } else {
                        onShowMessage("Vui lòng nhập tên và email hợp lệ")
                    }
                }) {
                    Text("Lưu thay đổi", color = BrandRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Hủy")
                }
            }
        )
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("Giới thiệu YouTube Custom") },
            text = {
                Text(
                    "YouTube Custom là ứng dụng Android mô phỏng nền tảng chia sẻ video phục vụ học phần Phát triển ứng dụng trên thiết bị di động (TEE0419). Ứng dụng sử dụng Kotlin, Jetpack Compose, Material Design 3, kiến trúc MVVM và lưu trữ cục bộ bằng DataStore Preferences. Sản phẩm không kết nối tài khoản hay API chính thức của Google."
                )
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Đóng", color = BrandRed)
                }
            }
        )
    }
}

@Composable
private fun SettingSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedTrackColor = BrandRed)
        )
    }
}

@Composable
private fun SettingActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.width(16.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
