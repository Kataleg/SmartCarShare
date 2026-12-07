package kz.smartcarshare.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import kz.smartcarshare.app.data.Lang
import kz.smartcarshare.app.ui.components.IconBadge
import kz.smartcarshare.app.ui.components.PrimaryButton
import kz.smartcarshare.app.ui.theme.*
import kz.smartcarshare.app.ui.viewmodel.RegisterViewModel

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    viewModel: RegisterViewModel
) {
    val state by viewModel.uiState.collectAsState()
    val lang = state.lang

    LaunchedEffect(state.isRegistered) {
        if (state.isRegistered) {
            onRegisterSuccess()
        }
    }

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Surface1,
        unfocusedContainerColor = Surface1,
        disabledContainerColor = Surface1,
        focusedBorderColor = Ice,
        unfocusedBorderColor = BorderColor,
        focusedLabelColor = Ice,
        unfocusedLabelColor = TextMid,
        focusedTextColor = TextHi,
        unfocusedTextColor = TextHi
    )

    Box(modifier = Modifier.fillMaxSize().background(Navy800)) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            IconBadge(
                icon = Icons.Filled.DirectionsCar,
                bg = Ice,
                tint = Navy900,
                sizeDp = 68
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = Strings.get(lang, "app_title"),
                style = MaterialTheme.typography.headlineLarge,
                color = TextHi,
                fontWeight = FontWeight.Black
            )

            Text(
                text = if (state.isLoginMode) Strings.get(lang, "login_title") else Strings.get(lang, "register_title"),
                style = MaterialTheme.typography.bodyMedium,
                color = TextMid,
                modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
            )

            // Segmented Tab Control
            Surface(
                shape = RoundedCornerShape(100.dp),
                color = Surface1,
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 20.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (state.isLoginMode) Amber else Surface1)
                            .clickable { if (!state.isLoginMode) viewModel.toggleMode() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = Strings.get(lang, "login_btn"),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (state.isLoginMode) AmberOnDark else TextHi
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(100.dp))
                            .background(if (!state.isLoginMode) Amber else Surface1)
                            .clickable { if (state.isLoginMode) viewModel.toggleMode() }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = Strings.get(lang, "register_btn"),
                            style = MaterialTheme.typography.labelLarge,
                            color = if (!state.isLoginMode) AmberOnDark else TextHi
                        )
                    }
                }
            }

            if (!state.isLoginMode) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = state.firstName,
                        onValueChange = viewModel::onFirstNameChange,
                        label = { Text(Strings.get(lang, "first_name")) },
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = 12.dp),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = state.lastName,
                        onValueChange = viewModel::onLastNameChange,
                        label = { Text(Strings.get(lang, "last_name")) },
                        shape = RoundedCornerShape(14.dp),
                        colors = textFieldColors,
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = 12.dp),
                        singleLine = true
                    )
                }
            }

            OutlinedTextField(
                value = state.email,
                onValueChange = viewModel::onEmailChange,
                label = { Text(Strings.get(lang, "email")) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                shape = RoundedCornerShape(14.dp),
                colors = textFieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                singleLine = true
            )

            if (!state.isLoginMode) {
                OutlinedTextField(
                    value = state.phone,
                    onValueChange = viewModel::onPhoneChange,
                    label = { Text(Strings.get(lang, "phone")) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    shape = RoundedCornerShape(14.dp),
                    colors = textFieldColors,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    singleLine = true
                )
            }

            OutlinedTextField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                label = { Text(Strings.get(lang, "password")) },
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                shape = RoundedCornerShape(14.dp),
                colors = textFieldColors,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                singleLine = true
            )

            if (state.isLoginMode) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    Text(
                        text = Strings.get(lang, "forgot_password"),
                        style = MaterialTheme.typography.bodySmall,
                        color = Ice,
                        modifier = Modifier
                            .clickable { viewModel.showForgotPasswordDialog(true) }
                            .padding(vertical = 4.dp, horizontal = 2.dp)
                    )
                }
            }

            state.forgotPasswordSuccessMessage?.let { success ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .background(Success.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .border(1.dp, Success, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = success,
                        color = Success,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            state.errorMessage?.let { error ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 16.dp)
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .border(1.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Text(
                        text = error,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            PrimaryButton(
                text = if (state.isLoading) {
                    "..."
                } else {
                    if (state.isLoginMode) Strings.get(lang, "login_btn") else Strings.get(lang, "register_btn")
                },
                enabled = !state.isLoading,
                onClick = { viewModel.registerOrLogin() }
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier
                    .clickable { viewModel.toggleMode() }
                    .padding(8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (state.isLoginMode) Strings.get(lang, "no_account") else Strings.get(lang, "has_account"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMid
                )
                Text(
                    text = if (state.isLoginMode) Strings.get(lang, "register_btn") else Strings.get(lang, "login_btn"),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Ice,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Top-End Language Switcher (placed after Column in Box so it is rendered on top and receives touch events)
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 12.dp, end = 16.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Surface1)
                .border(1.dp, BorderColor, RoundedCornerShape(12.dp))
                .clickable { viewModel.toggleLanguage() }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Filled.Language, contentDescription = null, tint = Ice, modifier = Modifier.size(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "ҚАЗ",
                    color = if (lang == Lang.KZ) Amber else TextMid,
                    fontWeight = if (lang == Lang.KZ) FontWeight.Bold else FontWeight.Normal,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.clickable { viewModel.setLanguage(Lang.KZ) }
                )
                Text("/", color = TextLow, style = MaterialTheme.typography.bodySmall)
                Text(
                    text = "РУС",
                    color = if (lang == Lang.RU) Amber else TextMid,
                    fontWeight = if (lang == Lang.RU) FontWeight.Bold else FontWeight.Normal,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.clickable { viewModel.setLanguage(Lang.RU) }
                )
            }
        }
    }

    val dialogTextFieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Surface1,
        unfocusedContainerColor = Surface1,
        disabledContainerColor = Surface1,
        focusedBorderColor = Ice,
        unfocusedBorderColor = BorderColor,
        focusedLabelColor = Ice,
        unfocusedLabelColor = TextMid,
        focusedTextColor = TextHi,
        unfocusedTextColor = TextHi
    )

    if (state.isOtpDialogVisible) {
        AlertDialog(
            onDismissRequest = { viewModel.showOtpDialog(false) },
            containerColor = Surface1,
            shape = RoundedCornerShape(24.dp),
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Ice.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.DirectionsCar,
                            contentDescription = null,
                            tint = Ice,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = if (lang == Lang.KZ) "Тіркелуді растау" else "Подтверждение регистрации",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = TextHi
                    )
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text(
                        text = if (lang == Lang.KZ)
                            "Тіркелуді аяқтау үшін (${state.email}) поштасына жіберілген 4 таңбалы кодты енгізіңіз."
                        else
                            "Для завершения регистрации введите 4-значный код подтверждения, отправленный на почту (${state.email}).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextMid
                    )

                    if (state.isLoading) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Ice.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Ice,
                                strokeWidth = 2.dp
                            )
                            Text(
                                text = if (lang == Lang.KZ) "Код поштаға жіберілуде..." else "Код отправляется на почту...",
                                style = MaterialTheme.typography.bodySmall,
                                color = Ice
                            )
                        }
                    } else if (state.isVerificationEmailSent) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Success.copy(alpha = 0.12f), RoundedCornerShape(10.dp))
                                .border(1.dp, Success.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = if (lang == Lang.KZ) "✓ Код поштаңызға (${state.email}) сәтті жіберілді!" else "✓ Код успешно отправлен на вашу почту (${state.email})!",
                                style = MaterialTheme.typography.bodySmall,
                                color = Success,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    OutlinedTextField(
                        value = state.enteredOtp,
                        onValueChange = viewModel::onOtpChange,
                        label = { Text(if (lang == Lang.KZ) "Растау коды (4 сан)" else "Код подтверждения (4 цифры)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        colors = dialogTextFieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Text(
                            text = if (lang == Lang.KZ) "Кодты қайта жіберу" else "Отправить код повторно",
                            style = MaterialTheme.typography.bodySmall,
                            color = Ice,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clickable(enabled = !state.isLoading) { viewModel.resendOtpCode() }
                                .padding(vertical = 2.dp, horizontal = 2.dp)
                        )
                    }

                    state.errorMessage?.let { error ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .border(1.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = error,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.verifyAndCompleteRegistration() },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = AmberOnDark)
                ) {
                    Text(if (lang == Lang.KZ) "Растау және кіру" else "Подтвердить и войти", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showOtpDialog(false) }) {
                    Text(Strings.get(lang, "cancel"), color = TextMid)
                }
            }
        )
    }

    if (state.isForgotPasswordDialogVisible) {
        AlertDialog(
            onDismissRequest = { viewModel.showForgotPasswordDialog(false) },
            containerColor = Surface1,
            shape = RoundedCornerShape(24.dp),
            title = {
                Text(Strings.get(lang, "forgot_password"), color = TextHi, fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        if (lang == Lang.KZ) "Поштаңызға құпия сөзді жаңарту сілтемесі жіберіледі. Email мекенжайыңызды енгізіңіз:" else "Ссылка для сброса пароля будет отправлена на почту. Введите ваш Email:",
                        color = TextMid,
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = state.email,
                        onValueChange = viewModel::onEmailChange,
                        label = { Text("Email") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(14.dp),
                        colors = dialogTextFieldColors,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    state.errorMessage?.let { error ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .border(1.dp, MaterialTheme.colorScheme.error, RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Text(
                                text = error,
                                color = MaterialTheme.colorScheme.error,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.sendPasswordReset() },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Amber, contentColor = AmberOnDark)
                ) {
                    Text(Strings.get(lang, "send"), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.showForgotPasswordDialog(false) }) {
                    Text(Strings.get(lang, "cancel"), color = TextMid)
                }
            }
        )
    }
}
