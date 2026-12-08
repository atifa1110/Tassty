package com.example.tassty.screen.login

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import com.example.tassty.dispatcher.MainDispatcherRule
import com.example.tassty.ui.theme.TasstyTheme
import com.example.tassty.util.InputValidator
import com.example.tassty.util.UiText
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.intArrayOf
import com.example.tassty.R
import com.example.tassty.component.CustomBottomSheet
import com.example.tassty.component.FailedIcon
import com.example.tassty.component.ModalStatusContent

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [34])
class LoginScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun loginContent_whenEmailIsEmpty_showsEmailError(){
        var emailInput by mutableStateOf("")
        var emailError by mutableStateOf<UiText?>(null)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = LoginUiState(
                    email = emailInput,
                    emailError = emailError
                )

                LoginContent(
                    uiState = uiState,
                    onEmailChanged = { input ->
                        emailInput = input
                        emailError = InputValidator.validateEmail(input)?.let { res ->
                            UiText.StringResource(res, 8)
                        }
                    },
                    onPasswordChanged = {},
                    onLoginClick = {},
                    onRegisterClick = {},
                    onForgotClick = {}
                )
            }
        }

        composeTestRule
            .onNodeWithTag("email_input", useUnmergedTree = true)
            .assertExists()
            .performClick()
            .performTextInput(" ")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(
            "error_text_email",
            useUnmergedTree = true
        ).assertTextEquals("Email cannot be empty")
    }

    @Test
    fun loginContent_whenPasswordIsEmpty_showsPasswordError(){
        var passwordInput by mutableStateOf("")
        var passwordError by mutableStateOf<UiText?>(null)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = LoginUiState(
                    password = passwordInput,
                    passwordError = passwordError
                )

                LoginContent(
                    uiState = uiState,
                    onEmailChanged = { },
                    onPasswordChanged = { input ->
                        passwordInput = input
                        passwordError = InputValidator
                            .validatePassword(input, 8)
                            ?.let { res ->
                                UiText.StringResource(res, 8)
                            }
                    },
                    onLoginClick = {},
                    onRegisterClick = {},
                    onForgotClick = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("password_input", useUnmergedTree = true)
            .assertExists()
            .performClick().performTextInput(" ")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(
            "error_text_password",
            useUnmergedTree = true
        ).assertTextEquals(
            "Password cannot be empty")
    }

    @Test
    fun loginContent_whenAnyFieldsEmpty_loginButtonIsDisabled() {
        var emailInput by mutableStateOf("")
        var passwordInput by mutableStateOf("")

        composeTestRule.setContent {
            TasstyTheme {
                val isButtonEnabled = emailInput.isNotBlank() &&
                        passwordInput.isNotBlank()

                LoginContent(
                    uiState = LoginUiState(
                        email = emailInput,
                        password = passwordInput,
                        isButtonEnabled = isButtonEnabled
                    ),
                    onEmailChanged = {},
                    onPasswordChanged = {},
                    onLoginClick = {},
                    onRegisterClick = {},
                    onForgotClick = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("login_button", useUnmergedTree = true)
            .assertExists()
            .assertIsNotEnabled()
    }

    @Test
    fun loginContent_whenTypingEmailAndPassword_loginButtonIsEnabled() {
        var emailInput by mutableStateOf("")
        var passwordInput by mutableStateOf("")

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = LoginUiState(
                    email = emailInput,
                    password = passwordInput,
                    isButtonEnabled = emailInput.isNotEmpty() && passwordInput.isNotEmpty()
                )

                LoginContent(
                    uiState = uiState,
                    onEmailChanged = { emailInput = it },
                    onPasswordChanged = { passwordInput = it },
                    onLoginClick = {},
                    onRegisterClick = {},
                    onForgotClick = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("login_button", useUnmergedTree = true)
            .assertExists()
            .assertIsNotEnabled()

        composeTestRule
            .onNodeWithTag("email_input", useUnmergedTree = true)
            .assertExists()
            .performClick()
            .performTextInput("atifa@gmail.com")

        composeTestRule
            .onNodeWithTag("password_input", useUnmergedTree = true)
            .assertExists()
            .performClick()
            .performTextInput("password123")

        composeTestRule.waitForIdle()

        assert(emailInput == "atifa@gmail.com") { "Expected email to be atifa@gmail.com, but was $emailInput" }
        assert(passwordInput == "password123") { "Expected password to be password123, but was $passwordInput" }

        composeTestRule
            .onNodeWithTag("login_button", useUnmergedTree = true)
            .assertExists()
            .assertIsEnabled()
    }

    @Test
    fun loginContent_whenLoginClickedWithInvalidEmail_showsEmailError(){
        var emailInput by mutableStateOf("atifa")
        var passwordInput by mutableStateOf("123456789")
        var emailError by mutableStateOf<UiText?>(null)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = LoginUiState(
                    email = emailInput,
                    emailError = emailError,
                    password = passwordInput,
                    isButtonEnabled = emailInput.isNotEmpty() && passwordInput.isNotEmpty()
                )

                LoginContent(
                    uiState = uiState,
                    onEmailChanged = { emailInput = it },
                    onPasswordChanged = { passwordInput = it },
                    onLoginClick = {
                        val emailErrorRes = InputValidator.validateEmail(emailInput)
                        emailError = emailErrorRes?.let { res -> UiText.StringResource(res) }
                    },
                    onRegisterClick = {},
                    onForgotClick = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("login_button", useUnmergedTree = true)
            .assertExists()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.onNodeWithTag(
            "error_text_email",
            useUnmergedTree = true
        ).assertTextEquals("Email is not valid")
    }

    @Test
    fun loginContent_whenLoginClickedWithInvalidPassword_showsPasswordError(){
        var emailInput by mutableStateOf("atifa@gmail.com")
        var passwordInput by mutableStateOf("1234")
        var passwordError by mutableStateOf<UiText?>(null)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = LoginUiState(
                    email = emailInput,
                    password = passwordInput,
                    passwordError = passwordError,
                    isButtonEnabled = emailInput.isNotEmpty() && passwordInput.isNotEmpty()
                )

                LoginContent(
                    uiState = uiState,
                    onEmailChanged = { emailInput = it },
                    onPasswordChanged = { passwordInput = it },
                    onLoginClick = {
                        val passwordErrorRes = InputValidator.validatePassword(passwordInput, 8)
                        passwordError = passwordErrorRes?.let { res -> UiText.StringResource(res,8) }
                    },
                    onRegisterClick = {},
                    onForgotClick = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("login_button", useUnmergedTree = true)
            .assertExists()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.onNodeWithTag(
            "error_text_password",
            useUnmergedTree = true
        ).assertTextEquals("Password must be at least 8 characters")
    }

    @Test
    fun loginContent_whenLoginClickedWithBothInvalid_showsBothErrors(){
        var emailInput by mutableStateOf("atifa")
        var passwordInput by mutableStateOf("1234")
        var emailError by mutableStateOf<UiText?>(null)
        var passwordError by mutableStateOf<UiText?>(null)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = LoginUiState(
                    email = emailInput,
                    emailError = emailError,
                    password = passwordInput,
                    passwordError = passwordError,
                    isButtonEnabled = emailInput.isNotEmpty() && passwordInput.isNotEmpty()
                )

                LoginContent(
                    uiState = uiState,
                    onEmailChanged = { emailInput = it },
                    onPasswordChanged = { passwordInput = it },
                    onLoginClick = {
                        val emailErrorRes = InputValidator.validateEmail(emailInput)
                        emailError = emailErrorRes?.let { res -> UiText.StringResource(res) }
                        val passwordErrorRes = InputValidator.validatePassword(passwordInput, 8)
                        passwordError = passwordErrorRes?.let { res -> UiText.StringResource(res,8) }
                    },
                    onRegisterClick = {},
                    onForgotClick = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("login_button", useUnmergedTree = true)
            .assertExists()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.onNodeWithTag(
            "error_text_email",
            useUnmergedTree = true
        ).assertTextEquals("Email is not valid")

        composeTestRule.onNodeWithTag(
            "error_text_password",
            useUnmergedTree = true
        ).assertTextEquals("Password must be at least 8 characters")
    }

    @Test
    fun loginContent_whenLoginLoading_showLoadingState() {
        var emailInput by mutableStateOf("")
        var passwordInput by mutableStateOf("")
        var isLoadingState by mutableStateOf(false)
        var isLoginClicked = false

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = LoginUiState(
                    email = emailInput,
                    password = passwordInput,
                    isLoading = isLoadingState,
                    isButtonEnabled = emailInput.isNotEmpty() && passwordInput.isNotEmpty()
                )

                LoginContent(
                    uiState = uiState,
                    onEmailChanged = { emailInput = it },
                    onPasswordChanged = { passwordInput = it },
                    onLoginClick = {
                        isLoginClicked = true
                        isLoadingState = true
                    },
                    onRegisterClick = {},
                    onForgotClick = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("email_input", useUnmergedTree = true)
            .assertExists()
            .performClick()
            .performTextInput("atifa@gmail.com")

        composeTestRule
            .onNodeWithTag("password_input", useUnmergedTree = true)
            .assertExists()
            .performClick()
            .performTextInput("password123")

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("login_button", useUnmergedTree = true)
            .assertExists()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(isLoginClicked) { "Expected onLoginClick to be triggered, but was false" }
        assert(isLoadingState) { "Expected isLoading to be true after clicking login button, but was false" }
    }

    @Test
    fun loginContent_whenLoginSuccess_showsNavigateToHome() {
        var emailInput by mutableStateOf("")
        var passwordInput by mutableStateOf("")
        var isLoadingState by mutableStateOf(false)
        var isNavigateToHomeCalled = false

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = LoginUiState(
                    email = emailInput,
                    password = passwordInput,
                    isLoading = isLoadingState,
                    isButtonEnabled = emailInput.isNotEmpty() && passwordInput.isNotEmpty()
                )

                LoginContent(
                    uiState = uiState,
                    onEmailChanged = { emailInput = it },
                    onPasswordChanged = { passwordInput = it },
                    onLoginClick = {
                        isLoadingState = true
                        isNavigateToHomeCalled = true
                    },
                    onRegisterClick = {},
                    onForgotClick = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("email_input", useUnmergedTree = true)
            .assertExists()
            .performClick()
            .performTextInput("atifa@gmail.com")

        composeTestRule
            .onNodeWithTag("password_input", useUnmergedTree = true)
            .assertExists()
            .performClick()
            .performTextInput("password123")

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("login_button", useUnmergedTree = true)
            .assertExists()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(isLoadingState) { "Expected isLoading to be true, but was false" }
        assert(isNavigateToHomeCalled) { "Expected onNavigateToHome to be triggered, but was false" }
    }

    @Test
    fun loginContent_whenLoginFailsFromServer_showsErrorMessage() {
        var emailInput by mutableStateOf("")
        var passwordInput by mutableStateOf("")
        var isLoadingState by mutableStateOf(false)
        var isBottomSheetVisible by mutableStateOf(false)
        var bottomSheetMessage by mutableStateOf<String?>(null)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = LoginUiState(
                    email = emailInput,
                    password = passwordInput,
                    isLoading = isLoadingState,
                    isButtonEnabled = emailInput.isNotEmpty() && passwordInput.isNotEmpty(),
                    isBottomSheetVisible = isBottomSheetVisible,
                    bottomSheetMessage = bottomSheetMessage
                )

                LoginContent(
                    uiState = uiState,
                    onEmailChanged = { emailInput = it },
                    onPasswordChanged = { passwordInput = it },
                    onLoginClick = {
                        isLoadingState = true
                        isBottomSheetVisible = true
                        bottomSheetMessage = "Network Error"
                    },
                    onRegisterClick = {},
                    onForgotClick = {}
                )

                CustomBottomSheet(
                    visible = uiState.isBottomSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    ModalStatusContent(
                        title = stringResource(R.string.login_failed),
                        subtitle = uiState.bottomSheetMessage ?: "",
                        buttonTitle = stringResource(R.string.ok),
                        onClick = {}
                    ) {
                        FailedIcon()
                    }
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("email_input", useUnmergedTree = true)
            .assertExists()
            .performClick()
            .performTextInput("atifa@gmail.com")

        composeTestRule
            .onNodeWithTag("password_input", useUnmergedTree = true)
            .assertExists()
            .performClick()
            .performTextInput("password123")

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("login_button", useUnmergedTree = true)
            .assertExists()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(isLoadingState) { "Expected isLoading to be true, but was false" }
        assert(isBottomSheetVisible) { "Expected isBottomSheetVisible to be true, but was false" }
        assert(bottomSheetMessage == "Network Error") { "Expected message to be 'Network Error', but was $bottomSheetMessage" }

        composeTestRule
            .onNodeWithTag("modal_status_content", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()

        composeTestRule.onNodeWithText("Login Failed!", useUnmergedTree = true)
            .assertExists().assertIsDisplayed()

        composeTestRule
            .onNodeWithText("Network Error", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()
    }

    @Test
    fun loginContent_whenBottomSheetDismissed_hidesBottomSheet() {
        var isBottomSheetVisible by mutableStateOf(true)

        composeTestRule.setContent {
            TasstyTheme {
                CustomBottomSheet(
                    visible = isBottomSheetVisible,
                    dismissOnClickOutside = false,
                    onDismiss = { isBottomSheetVisible = false }
                ) {
                    ModalStatusContent(
                        title = stringResource(R.string.login_failed),
                        subtitle = "Network Error",
                        buttonTitle = stringResource(R.string.ok),
                        onClick = { isBottomSheetVisible = false }
                    ) {
                        FailedIcon()
                    }
                }
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("modal_status_content", useUnmergedTree = true)
            .assertExists()
            .assertIsDisplayed()

        composeTestRule
            .onNodeWithTag("modal_button", useUnmergedTree = true)
            .assertExists()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(!isBottomSheetVisible) { "Expected isBottomSheetVisible to be false after dismissing, but was true" }

        composeTestRule
            .onNodeWithTag("modal_status_content", useUnmergedTree = true)
            .assertDoesNotExist()
    }

    @Test
    fun loginContent_whenRegisterButtonClicked_showNavigateToRegister() {
        var isRegisterClicked = false

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = LoginUiState(
                    isLoading = false,
                    isButtonEnabled = true
                )

                LoginContent(
                    uiState = uiState,
                    onEmailChanged = {},
                    onPasswordChanged = {},
                    onLoginClick = {},
                    onRegisterClick = {
                        isRegisterClicked = true
                    },
                    onForgotClick = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("register_button", useUnmergedTree = true)
            .assertExists()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(isRegisterClicked) { "Expected onRegisterClick to be triggered, but was false" }
    }

    @Test
    fun loginContent_whenForgotPasswordButtonClicked_showNavigateToForgotPassword() {
        var isForgotPasswordClicked = false

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = LoginUiState(
                    isLoading = false
                )

                LoginContent(
                    uiState = uiState,
                    onEmailChanged = {},
                    onPasswordChanged = {},
                    onLoginClick = {},
                    onRegisterClick = {},
                    onForgotClick = {
                        isForgotPasswordClicked = true
                    }
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("forgot_password_button", useUnmergedTree = true)
            .assertExists()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(isForgotPasswordClicked) { "Expected onRegisterClick to be triggered, but was false" }
    }

    @Test
    fun loginContent_whenLoadingIsTrue_allButtonsAreDisabled() {
        var emailInput by mutableStateOf("atifa@gmail.com")
        var passwordInput by mutableStateOf("password123")

        var isLoadingState by mutableStateOf(true)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = LoginUiState(
                    email = emailInput,
                    password = passwordInput,
                    isLoading = isLoadingState,
                    isButtonEnabled = true
                )

                LoginContent(
                    uiState = uiState,
                    onEmailChanged = {},
                    onPasswordChanged = {},
                    onLoginClick = {},
                    onRegisterClick = {},
                    onForgotClick = {}
                )
            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("email_input", useUnmergedTree = true)
            .assertExists()
            .assertIsNotEnabled()

        composeTestRule
            .onNodeWithTag("password_input", useUnmergedTree = true)
            .assertExists()
            .assertIsNotEnabled()

        composeTestRule
            .onNodeWithTag("register_button", useUnmergedTree = true)
            .assertExists()
            .assertIsNotEnabled()

        composeTestRule
            .onNodeWithTag("forgot_password_button", useUnmergedTree = true)
            .assertExists()
            .assertIsNotEnabled()
    }
}