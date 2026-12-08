package com.example.tassty.screen.register

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Devices.PIXEL_8
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tassty.R
import com.example.tassty.VerificationType
import com.example.tassty.component.AuthTopAppBar
import com.example.tassty.component.ButtonLogin
import com.example.tassty.component.CustomBottomSheet
import com.example.tassty.component.Divider32
import com.example.tassty.component.EmailSection
import com.example.tassty.component.FailedIcon
import com.example.tassty.component.HeaderTitleSubtitleScreen
import com.example.tassty.component.LoadingButtonComponent
import com.example.tassty.component.ModalStatusContent
import com.example.tassty.component.PasswordSection
import com.example.tassty.component.SuccessIcon
import com.example.tassty.component.TermsOfServiceCheckbox
import com.example.tassty.component.TextSection
import com.example.tassty.ui.theme.LocalCustomColors
import com.example.tassty.ui.theme.LocalCustomTypography
import com.example.tassty.ui.theme.Neutral60
import com.example.tassty.ui.theme.Orange500
import com.example.tassty.ui.theme.TasstyTheme
import com.example.tassty.util.UiText

@Composable
fun RegisterScreen(
    onNavigateToLogin:()  -> Unit,
    onNavigateToVerify: (VerificationType, Int, Int) -> Unit,
    viewModel: RegisterViewModel = hiltViewModel()
){
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is RegisterEvent.NavigateToVerify -> {
                    onNavigateToVerify(VerificationType.REGISTRATION,event.expireIn,event.resendAvailableIn)
                }
            }
        }
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RegisterContent(
        uiState = uiState,
        onTextChange = viewModel::onFullNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTermCheckChange = viewModel::onTermCheckChanged,
        onLoginClick = onNavigateToLogin,
        onRegisterClick = viewModel::onRegister
    )

    CustomBottomSheet(
        visible = uiState.isBottomSuccessVisible,
        dismissOnClickOutside = false,
        onDismiss = { }
    ) {
        ModalStatusContent(
            title = stringResource(R.string.register_success),
            subtitle = stringResource(R.string.congratulation_youre_now_registered),
            buttonTitle = stringResource(R.string.continue_setup_account),
            onClick = viewModel::onConfirmVerification
        ){
            SuccessIcon()
        }
    }

    CustomBottomSheet(
        visible = uiState.isBottomFailedVisible,
        dismissOnClickOutside = false,
        onDismiss = {}
    ) {
        ModalStatusContent(
            title = stringResource(R.string.register_failed),
            subtitle = uiState.bottomSheetMessage?:"",
            buttonTitle = stringResource(R.string.ok),
            onClick = viewModel::onDismissBottomSheet
        ) {
            FailedIcon()
        }
    }
}

@Composable
fun RegisterContent(
    uiState: RegisterUiState,
    onTextChange : (String) -> Unit,
    onEmailChange : (String) -> Unit,
    onPasswordChange : (String) -> Unit,
    onTermCheckChange:(Boolean) -> Unit,
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    Scaffold(
        containerColor = LocalCustomColors.current.background,
        topBar = { AuthTopAppBar() },
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()
            .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                HeaderTitleSubtitleScreen(
                    modifier = Modifier.padding(top = 24.dp, bottom = 8.dp),
                    title = R.string.create_your_new_account,
                    subtitle = R.string.create_an_account_to_start_looking_for_the
                )
                TextSection(
                    modifier = Modifier.testTag("full_name_input"),
                    label = stringResource(R.string.full_name),
                    text = uiState.fullName,
                    textError = uiState.fullNameError,
                    leadingIcon = R.drawable.person,
                    onTextChanged = onTextChange,
                    enabled = !uiState.isLoading
                )

                EmailSection (
                    modifier = Modifier.testTag("email_input"),
                    email = uiState.email,
                    emailError = uiState.emailError,
                    onEmailChanged = onEmailChange,
                    enabled = !uiState.isLoading
                )

                PasswordSection(
                    modifier = Modifier.testTag("password_input"),
                    password = uiState.password,
                    passwordError = uiState.passwordError,
                    onPasswordChanged = onPasswordChange,
                    enabled = !uiState.isLoading
                )

                TermsOfServiceCheckbox(
                    modifier = Modifier.testTag("term_checkbox"),
                    checked = uiState.isTermSelected,
                    onCheckedChange = onTermCheckChange,
                    onTermsClick = {}
                )

                LoadingButtonComponent (
                    modifier = Modifier.padding(top = 8.dp).testTag("register_button"),
                    enabled = uiState.isButtonEnabled,
                    labelResId = R.string.register,
                    onClick = onRegisterClick,
                    isLoading = uiState.isLoading
                )
            }

            Divider32()
            ButtonLogin()

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Text(
                    text = stringResource(R.string.already_have_an_account),
                    style = LocalCustomTypography.current.bodyMediumRegular,
                    color = Neutral60
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    modifier = Modifier.clickable(
                        onClick = onLoginClick,
                        enabled = !uiState.isLoading
                    ).testTag("login_button"),
                    text = stringResource(R.string.login),
                    color = Orange500,
                    style = LocalCustomTypography.current.bodyMediumMedium,
                )
            }
        }
    }
}

//@Preview(name = "Small Phone", device = "spec:width=320dp,height=480dp")
@Preview(name = "Normal Phone", device = PIXEL_8)
//@Preview(name = "Foldable/Tablet", device = Devices.FOLDABLE)
@Composable
fun RegisterLightPreview() {
    TasstyTheme(darkTheme = false) {
        RegisterContent(
            uiState = RegisterUiState(
                email = "",
                password = "123456",
                fullName = "",
                fullNameError = UiText.StringResource(R.string.error_field_empty,"Name"),
            ),
            onTermCheckChange = {},
            onRegisterClick = {},
            onLoginClick = {},
            onTextChange = {},
            onEmailChange = {},
            onPasswordChange = {}
        )
    }
}


//@Preview(name = "Small Phone", device = "spec:width=320dp,height=480dp")
//@Preview(name = "Normal Phone", device = PIXEL_8)
//@Preview(name = "Foldable/Tablet", device = Devices.FOLDABLE)
@Composable
fun RegisterDarkPreview() {
    TasstyTheme(darkTheme = true) {
        RegisterContent(
            uiState = RegisterUiState(
                email = "atifafiorenza24@gmail.com",
                password = "123456",
                fullName = "",
                isButtonEnabled = false,
            ),
            onTermCheckChange = {},
            onRegisterClick = {},
            onLoginClick = {},
            onTextChange = {},
            onEmailChange = {},
            onPasswordChange = {}
        )
    }
}