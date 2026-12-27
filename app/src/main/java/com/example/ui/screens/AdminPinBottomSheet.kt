package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.StoreConfig
import com.example.ui.components.LiquidGlassBottomSheet
import com.example.ui.components.LiquidGlassPrimaryButton
import com.example.ui.theme.CoralDanger
import com.example.ui.theme.LocalLiquidGlassTokens

@Composable
fun AdminPinBottomSheet(
    visible: Boolean,
    failedAttempts: Int,
    lockoutRemainingSec: Int,
    onVerifyPin: (String) -> Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalLiquidGlassTokens.current
    var pinInput by remember(visible) { mutableStateOf("") }
    var showPin by remember(visible) { mutableStateOf(false) }
    var localError by remember(visible) { mutableStateOf<String?>(null) }

    val isLockedOut = lockoutRemainingSec > 0

    val submit: () -> Unit = {
        if (!isLockedOut && pinInput.isNotBlank()) {
            val ok = onVerifyPin(pinInput)
            if (ok) {
                pinInput = ""
                localError = null
                onDismiss()
            } else {
                pinInput = ""
                val left = (StoreConfig.ADMIN_MAX_FAILED_ATTEMPTS - (failedAttempts + 1)).coerceAtLeast(0)
                localError = if (left > 0) {
                    "Mã PIN không đúng. Còn $left lần thử trước khi tạm khóa."
                } else {
                    "Bạn đã nhập sai quá số lần cho phép."
                }
            }
        }
    }

    LiquidGlassBottomSheet(
        visible = visible,
        onDismiss = {
            pinInput = ""
            localError = null
            onDismiss()
        },
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("admin_pin_sheet"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
                    .background(
                        if (isLockedOut) CoralDanger.copy(alpha = 0.16f)
                        else tokens.accentTeal.copy(alpha = 0.18f)
                    )
                    .border(
                        1.dp,
                        if (isLockedOut) CoralDanger.copy(alpha = 0.5f)
                        else tokens.accentTeal.copy(alpha = 0.5f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isLockedOut) Icons.Rounded.Lock else Icons.Rounded.AdminPanelSettings,
                    contentDescription = null,
                    tint = if (isLockedOut) CoralDanger else tokens.accentTeal,
                    modifier = Modifier.size(28.dp)
                )
            }

            Text(
                text = "Xác thực Quản trị viên",
                style = MaterialTheme.typography.titleLarge,
                color = tokens.inkPrimary
            )
            Text(
                text = "Nhập mã PIN để mở quyền thêm, sửa, xóa ứng dụng và xuất dữ liệu JSON.",
                style = MaterialTheme.typography.bodySmall,
                color = tokens.inkSecondary,
                textAlign = TextAlign.Center
            )

            OutlinedTextField(
                value = pinInput,
                onValueChange = { raw ->
                    pinInput = raw.filter { it.isDigit() }.take(12)
                    localError = null
                },
                enabled = !isLockedOut,
                label = { Text("Mã PIN Admin") },
                singleLine = true,
                visualTransformation = if (showPin) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.NumberPassword,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = { submit() }),
                trailingIcon = {
                    IconButton(onClick = { showPin = !showPin }) {
                        Icon(
                            imageVector = if (showPin) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                            contentDescription = if (showPin) "Ẩn PIN" else "Hiện PIN",
                            tint = tokens.inkSecondary
                        )
                    }
                },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = tokens.accentTeal,
                    unfocusedBorderColor = tokens.glassBorderStart,
                    focusedTextColor = tokens.inkPrimary,
                    unfocusedTextColor = tokens.inkPrimary,
                    cursorColor = tokens.accentTeal
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("admin_pin_input")
            )

            if (isLockedOut) {
                Text(
                    text = "Tạm khóa nhập PIN. Vui lòng thử lại sau $lockoutRemainingSec giây.",
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                    color = CoralDanger,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("admin_pin_lockout_text")
                )
            } else if (!localError.isNullOrBlank()) {
                Text(
                    text = localError.orEmpty(),
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                    color = CoralDanger,
                    textAlign = TextAlign.Center
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.9f)
                        .height(50.dp)
                        .clip(CircleShape)
                        .background(tokens.glassFillTop)
                        .border(1.dp, tokens.glassBorderStart, CircleShape)
                        .clickable {
                            pinInput = ""
                            localError = null
                            onDismiss()
                        }
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Hủy",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = tokens.inkPrimary
                    )
                }
                Spacer(modifier = Modifier.width(2.dp))
                LiquidGlassPrimaryButton(
                    text = "Mở khóa",
                    icon = Icons.Rounded.Lock,
                    enabled = !isLockedOut && pinInput.isNotEmpty(),
                    onClick = submit,
                    modifier = Modifier.weight(1.2f),
                    testTag = "admin_pin_submit_button"
                )
            }
        }
    }
}
