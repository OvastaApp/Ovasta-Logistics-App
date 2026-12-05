package com.ovasta.logisticsapp.presentation.auth.login.presentation

import com.ovasta.logisticsapp.shared.resources.Res
import com.ovasta.logisticsapp.shared.resources.admin
import com.ovasta.logisticsapp.shared.resources.agent_type
import com.ovasta.logisticsapp.shared.resources.courier
import com.ovasta.logisticsapp.shared.resources.enter_password
import com.ovasta.logisticsapp.shared.resources.enter_your_phone_number
import com.ovasta.logisticsapp.shared.resources.ic_admin
import com.ovasta.logisticsapp.shared.resources.ic_delivery_agent
import com.ovasta.logisticsapp.shared.resources.ic_picker
import com.ovasta.logisticsapp.shared.resources.ic_visibility_off
import com.ovasta.logisticsapp.shared.resources.ic_visibility_on
import com.ovasta.logisticsapp.shared.resources.invalid_password
import com.ovasta.logisticsapp.shared.resources.invalid_phone_number
import com.ovasta.logisticsapp.shared.resources.login
import com.ovasta.logisticsapp.shared.resources.password
import com.ovasta.logisticsapp.shared.resources.picker

import com.ovasta.logisticsapp.base.UserType
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import com.ovasta.logisticsapp.base.Base_white
import com.ovasta.logisticsapp.base.CenteredTextAppBar
import com.ovasta.logisticsapp.base.Gray100
import com.ovasta.logisticsapp.base.Gray200
import com.ovasta.logisticsapp.base.Gray800
import com.ovasta.logisticsapp.base.Primary
import com.ovasta.logisticsapp.base.components.sharedComposable.BaseScreen
import com.ovasta.logisticsapp.base.mdMedium
import com.ovasta.logisticsapp.base.mdRegular
import com.ovasta.logisticsapp.base.smMedium
import com.ovasta.logisticsapp.presentation.auth.login.presentation.components.UserTypeOption
import com.ovasta.logisticsapp.base.ext.sdp

object LoginContentTestTag {

    private const val PREFIX = "LoginContentTestTag"
    const val ROOT = "$PREFIX.ROOT"
    const val BTN_LOGIN = "$PREFIX.BTN_LOHIN"
    const val TXT_INVALID_PHONE = "$PREFIX.TXT_INVALID_PHONE"
    const val TXT_INVALID_PASSWORD = "$PREFIX.TXT_INVALID_PASSWORD"
    const val TF_PHONE = "$PREFIX.TF_PHONE"
    const val TF_PASSWORD = "$PREFIX.TF_PASSWORD"
    const val IMG_MAXAB_LOGO = "$PREFIX.IMG_MAXAB_LOGO"
    const val IC_PASSWORD_VISIBILITY = "$PREFIX.IC_PASSWORD_VISIBILITY"
    const val BTN_DELIVERY_AGENT = "$PREFIX.BTN_DELIVERY_AGENT"
    const val BTN_PICKER = "$PREFIX.BTN_PICKER"
}

@Composable
fun LoginScreen(
    viewModel: LoginViewModel
) {
    // Cleared before the first frame rather than after it: the fields keep their own text,
    // starting from this state, and the ViewModel outlives the screen (e.g. after logging out)
    remember(viewModel) { viewModel.onAction(LoginAction.ResetState) }
    val viewState by viewModel.viewState.collectAsState()

    BaseScreen(viewModel = viewModel) {
        LoginContent(
            viewState = viewState,
            onAction = viewModel::onAction
        )
    }
}

@Composable
private fun LoginContent(
    viewState: LoginViewState,
    onAction: (LoginAction) -> Unit,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    var passwordVisible by remember { mutableStateOf(false) }
    // Held here, not read back from the ViewModel: on iOS a keystroke that lands before the
    // StateFlow round-trip leaves the keyboard's own copy of the text out of step with the field.
    // Once that copy was at the length limit, every new digit was refused while 9 showed
    var phone by remember { mutableStateOf(TextFieldValue(viewState.phoneNumber)) }
    var password by remember { mutableStateOf(TextFieldValue(viewState.password)) }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        modifier = Modifier
            .fillMaxSize(),
        topBar = {
            CenteredTextAppBar(
                title = stringResource(Res.string.login),
                showBackButton = false
            ) {}
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .imePadding() // This makes the column adjust when keyboard appears
        ) {

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Gray100)
                    .verticalScroll(rememberScrollState()) // Make content scrollable
                    .padding(horizontal = 16.sdp)
            ) {
                // Phone Number Field
                Text(
                    modifier = Modifier.padding(top = 24.sdp),
                    text = stringResource(Res.string.enter_your_phone_number),
                    style = smMedium
                )

                TextField(
                    modifier = Modifier
                        .testTag(LoginContentTestTag.TF_PHONE)
                        .fillMaxWidth()
                        .padding(top = 6.sdp)
                        .clip(RoundedCornerShape(8.sdp))
                        .border(
                            width = 1.sdp,
                            if (viewState.isPhoneValid) Gray200 else Primary,
                            shape = RoundedCornerShape(8.sdp)
                        ),
                    value = phone,
                    onValueChange = { input ->
                        // Trimmed to its digits rather than refused, so the field and the
                        // keyboard always agree
                        val digits = loginPhoneDigits(input.text)
                        phone = if (digits == input.text) input else TextFieldValue(digits, TextRange(digits.length))
                        onAction(LoginAction.PhoneNumberChanged(digits))
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next
                    ),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Base_white,
                        unfocusedContainerColor = Base_white,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        cursorColor = Color.Black
                    ),
                    placeholder = {
                        Text(
                            text = "01xxxxxxxxx",
                            style = mdRegular
                        )
                    },
                    maxLines = 1
                )

                if (!viewState.isPhoneValid) {
                    Text(
                        text = stringResource(Res.string.invalid_phone_number),
                        color = Primary,
                        modifier = Modifier
                            .testTag(LoginContentTestTag.TXT_INVALID_PHONE)
                            .padding(top = 4.sdp)
                    )
                }

                // Password Field
                Text(
                    modifier = Modifier.padding(top = 16.sdp),
                    text = stringResource(Res.string.password),
                    style = smMedium
                )

                TextField(
                    modifier = Modifier
                        .testTag(LoginContentTestTag.TF_PASSWORD)
                        .fillMaxWidth()
                        .padding(top = 6.sdp)
                        .clip(RoundedCornerShape(8.sdp))
                        .border(
                            width = 1.sdp,
                            if (viewState.isPasswordValid) Gray200 else Primary,
                            shape = RoundedCornerShape(8.sdp)
                        ),
                    value = password,
                    onValueChange = { input ->
                        val text = input.text.take(MAX_PASSWORD_LENGTH)
                        password = if (text == input.text) input else TextFieldValue(text, TextRange(text.length))
                        onAction(LoginAction.PasswordChanged(text))
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password,
                        imeAction = ImeAction.Done
                    ),
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Base_white,
                        unfocusedContainerColor = Base_white,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color.Black,
                        unfocusedTextColor = Color.Black,
                        cursorColor = Color.Black
                    ),
                    placeholder = {
                        Text(
                            text = stringResource(Res.string.enter_password),
                            style = mdRegular
                        )
                    },
                    trailingIcon = {
                        IconButton(
                            modifier = Modifier.testTag(LoginContentTestTag.IC_PASSWORD_VISIBILITY),
                            onClick = { passwordVisible = !passwordVisible }
                        ) {
                            Icon(
                                modifier = Modifier.padding(end = 4.sdp),
                                painter = painterResource(
                                    if (passwordVisible)
                                        Res.drawable.ic_visibility_on
                                    else
                                        Res.drawable.ic_visibility_off
                                ),
                                contentDescription = if (passwordVisible) "Hide password" else "Show password",
                                tint = Gray800
                            )
                        }
                    },
                    keyboardActions = KeyboardActions(
                        onDone = {
                            keyboard?.hide()
                            if (viewState.isLoginButtonEnabled) {
                                onAction(LoginAction.Login)
                            }
                        }
                    ),
                    maxLines = 1
                )

                if (!viewState.isPasswordValid) {
                    Text(
                        text = stringResource(Res.string.invalid_password),
                        color = Primary,
                        modifier = Modifier
                            .testTag(LoginContentTestTag.TXT_INVALID_PASSWORD)
                            .padding(top = 4.sdp)
                    )
                }

                // User Type Selection
                Text(
                    modifier = Modifier.padding(top = 16.sdp),
                    text = stringResource(Res.string.agent_type),
                    style = smMedium
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = 8.sdp,
                            bottom = 16.sdp
                        ),
                    horizontalArrangement = Arrangement.spacedBy(12.sdp)
                ) {

                    // Delivery Agent Option
                    UserTypeOption(
                        modifier = Modifier
                            .weight(1f)
                            .testTag(LoginContentTestTag.BTN_DELIVERY_AGENT),
                        icon = Res.drawable.ic_delivery_agent,
                        label = stringResource(Res.string.courier),
                        isSelected = viewState.selectedUserType == UserType.COURIER,
                        onClick = { onAction(LoginAction.UserTypeChanged(UserType.COURIER)) }
                    )

                    // Picker Option
                    UserTypeOption(
                        modifier = Modifier
                            .weight(1f)
                            .testTag(LoginContentTestTag.BTN_PICKER),
                        icon = Res.drawable.ic_picker,
                        label = stringResource(Res.string.picker),
                        isSelected = viewState.selectedUserType == UserType.WORKER,
                        onClick = { onAction(LoginAction.UserTypeChanged(UserType.WORKER)) }
                    )
                    // Admin Agent Option
                    UserTypeOption(
                        modifier = Modifier
                            .weight(1f)
                            .testTag(LoginContentTestTag.BTN_DELIVERY_AGENT),
                        icon = Res.drawable.ic_admin,
                        label = stringResource(Res.string.admin),
                        isSelected = viewState.selectedUserType == UserType.ADMIN,
                        onClick = { onAction(LoginAction.UserTypeChanged(UserType.ADMIN)) }
                    )
                }
            }

            // Login Button - stays at bottom, above keyboard
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .background(Base_white)
                    .border(
                        width = 1.sdp,
                        color = Gray200
                    )
                    .padding(
                        end = 16.sdp,
                        start = 16.sdp,
                        top = 8.sdp,
                        bottom = 8.sdp
                    ),
                contentAlignment = Alignment.Center,
            ) {

                Button(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(LoginContentTestTag.BTN_LOGIN),
                    onClick = { onAction(LoginAction.Login) },
                    shape = RoundedCornerShape(8.sdp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Primary
                    ),
                    enabled = viewState.isLoginButtonEnabled
                ) {
                    Text(
                        text = stringResource(Res.string.login),
                        style = mdMedium.copy(color = Base_white)
                    )
                }
            }

        }
    }
}

@Composable
@Preview(showBackground = true)
private fun LoginContentPreview() {
    LoginContent(
        LoginViewState(
            phoneNumber = "123456789",
            password = "password123",
            isPhoneValid = true,
            isPasswordValid = true,
            selectedUserType = UserType.COURIER
        ),
        {}
    )
}