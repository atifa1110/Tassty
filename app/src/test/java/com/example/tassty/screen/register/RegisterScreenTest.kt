package com.example.tassty.screen.register

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import com.example.tassty.R
import com.example.tassty.component.CustomBottomSheet
import com.example.tassty.component.FailedIcon
import com.example.tassty.component.ModalStatusContent
import com.example.tassty.component.SuccessIcon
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

@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE, sdk = [34])
class RegisterScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    @Test
    fun registerContent_whenNameIsEmpty_showsNameError() {
        var fullNameInput by mutableStateOf("")
        var fullNameError by mutableStateOf<UiText?>(null)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = RegisterUiState(
                    fullName = fullNameInput,
                    fullNameError = fullNameError
                )

                RegisterContent(
                    uiState = uiState,
                    onTextChange = { input ->
                        fullNameInput = input
                        fullNameError = InputValidator.validateNotEmpty(input)?.let { res ->
                            UiText.StringResource(res, "Name")
                        }
                    },
                    onEmailChange = {},
                    onPasswordChange = {},
                    onTermCheckChange = {},
                    onLoginClick = {},
                    onRegisterClick = {}
                )
            }
        }

        composeTestRule
            .onNodeWithTag("full_name_input", useUnmergedTree = true)
            .assertExists()
            .performClick()
            .performTextInput(" ")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(
            "error_text",
            useUnmergedTree = true
        ).assertTextEquals("Name cannot be empty")
    }

    @Test
    fun registerContent_whenEmailIsEmpty_showsEmailError() {
        var emailInput by mutableStateOf("")
        var emailError by mutableStateOf<UiText?>(null)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = RegisterUiState(
                    email = emailInput,
                    emailError = emailError
                )

                RegisterContent(
                    uiState = uiState,
                    onTextChange = {},
                    onEmailChange = { input ->
                        emailInput = input
                        emailError = InputValidator.validateNotEmpty(input)?.let { res ->
                            UiText.StringResource(res, "Email")
                        }
                    },
                    onPasswordChange = {},
                    onTermCheckChange = {},
                    onLoginClick = {},
                    onRegisterClick = {}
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
    fun registerContent_whenPasswordIsEmpty_showsPasswordError() {
        var passwordInput by mutableStateOf("")
        var passwordError by mutableStateOf<UiText?>(null)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = RegisterUiState(
                    password = passwordInput,
                    passwordError = passwordError
                )

                RegisterContent(
                    uiState = uiState,
                    onTextChange = {},
                    onEmailChange = {},
                    onPasswordChange = { input ->
                        passwordInput = input
                        passwordError = InputValidator.validateNotEmpty(input)?.let { res ->
                            UiText.StringResource(res, "Password")
                        }
                    },
                    onTermCheckChange = {},
                    onLoginClick = {},
                    onRegisterClick = {}
                )
            }
        }

        composeTestRule
            .onNodeWithTag("password_input", useUnmergedTree = true)
            .assertExists()
            .performClick()
            .performTextInput(" ")

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(
            "error_text_password",
            useUnmergedTree = true
        ).assertTextEquals("Password cannot be empty")
    }

    @Test
    fun registerContent_whenCheckboxClicked_changesTermSelectedToTrue() {
        var isTermChecked by mutableStateOf(false)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = RegisterUiState(
                    isTermSelected = isTermChecked
                )

                RegisterContent(
                    uiState = uiState,
                    onTextChange = {},
                    onEmailChange = {},
                    onPasswordChange = {},
                    onTermCheckChange = { checked ->
                        isTermChecked = checked
                    },
                    onLoginClick = {},
                    onRegisterClick = {}
                )
            }
        }

        assert(!isTermChecked)

        composeTestRule
            .onNodeWithTag("term_checkbox", useUnmergedTree = true)
            .assertExists()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(isTermChecked) { "Expected term checkbox to be checked, but it was false" }
    }

    @Test
    fun registerContent_whenAnyFieldIsEmpty_registerButtonIsDisabled() {
        var fullNameInput by mutableStateOf("Atifa Fiorenza")
        var emailInput by mutableStateOf("")
        var passwordInput by mutableStateOf("password123")
        var isTermChecked by mutableStateOf(true)

        composeTestRule.setContent {
            TasstyTheme {
                val isButtonEnabled = fullNameInput.isNotBlank() &&
                        emailInput.isNotBlank() &&
                        passwordInput.isNotBlank() &&
                        isTermChecked

                val uiState = RegisterUiState(
                    fullName = fullNameInput,
                    email = emailInput,
                    password = passwordInput,
                    isTermSelected = isTermChecked,
                    isButtonEnabled = isButtonEnabled
                )

                RegisterContent(
                    uiState = uiState,
                    onTextChange = { fullNameInput = it },
                    onEmailChange = { emailInput = it },
                    onPasswordChange = { passwordInput = it },
                    onTermCheckChange = { isTermChecked = it },
                    onLoginClick = {},
                    onRegisterClick = {}
                )
            }
        }

        composeTestRule
            .onNodeWithTag("register_button", useUnmergedTree = true)
            .assertExists()
            .assertIsNotEnabled()
    }

    @Test
    fun registerContent_whenAllFieldsAreValidAndTermChecked_registerButtonIsEnabled() {
        var fullNameInput by mutableStateOf("Atifa Fiorenza")
        var emailInput by mutableStateOf("atifa@example.com")
        var passwordInput by mutableStateOf("password123")
        var isTermChecked by mutableStateOf(true)

        composeTestRule.setContent {
            TasstyTheme {
                val isButtonEnabled = fullNameInput.isNotBlank() &&
                        emailInput.isNotBlank() &&
                        passwordInput.isNotBlank() &&
                        isTermChecked

                val uiState = RegisterUiState(
                    fullName = fullNameInput,
                    email = emailInput,
                    password = passwordInput,
                    isTermSelected = isTermChecked,
                    isButtonEnabled = isButtonEnabled
                )

                RegisterContent(
                    uiState = uiState,
                    onTextChange = { fullNameInput = it },
                    onEmailChange = { emailInput = it },
                    onPasswordChange = { passwordInput = it },
                    onTermCheckChange = { isTermChecked = it },
                    onLoginClick = {},
                    onRegisterClick = {}
                )
            }
        }

        composeTestRule
            .onNodeWithTag("register_button", useUnmergedTree = true)
            .assertExists()
            .assertIsEnabled()
    }

    @Test
    fun registerContent_whenRegisterClickedWithInvalidEmail_showsEmailError() {
        var nameInput by mutableStateOf("atifa")
        var emailInput by mutableStateOf("atifa")
        var passwordInput by mutableStateOf("12345678")
        var isTermChecked by mutableStateOf(true)
        var emailError by mutableStateOf<UiText?>(null)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = RegisterUiState(
                    email = emailInput,
                    emailError = emailError,
                    password = passwordInput,
                    isTermSelected = isTermChecked,
                    isButtonEnabled = nameInput.isNotBlank() &&
                            emailInput.isNotBlank() &&
                            passwordInput.isNotBlank() && isTermChecked
                )

                RegisterContent(
                    uiState = uiState,
                    onTextChange = { nameInput = it },
                    onEmailChange = { emailInput = it },
                    onPasswordChange = { passwordInput = it },
                    onTermCheckChange = { isTermChecked = it },
                    onLoginClick = {},
                    onRegisterClick = {
                        val emailErrorRes = InputValidator.validateEmail(emailInput)
                        emailError = emailErrorRes?.let { res -> UiText.StringResource(res) }
                    },
                )
            }
        }

        composeTestRule
            .onNodeWithTag("register_button", useUnmergedTree = true)
            .assertExists()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(
            "error_text_email",
            useUnmergedTree = true
        ).assertExists()
            .assertTextEquals("Email is not valid")
    }

    @Test
    fun registerContent_whenRegisterClickedWithInvalidPassword_showsPasswordError() {
        var nameInput by mutableStateOf("atifa")
        var emailInput by mutableStateOf("atifa@gmail.com")
        var passwordInput by mutableStateOf("123")
        var isTermChecked by mutableStateOf(true)
        var passwordError by mutableStateOf<UiText?>(null)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = RegisterUiState(
                    fullName = nameInput,
                    email = emailInput,
                    password = passwordInput,
                    passwordError = passwordError,
                    isTermSelected = isTermChecked,
                    isButtonEnabled = nameInput.isNotBlank() &&
                            emailInput.isNotBlank() &&
                            passwordInput.isNotBlank() && isTermChecked
                )

                RegisterContent(
                    uiState = uiState,
                    onTextChange = { nameInput = it },
                    onEmailChange = { emailInput = it },
                    onPasswordChange = { passwordInput = it },
                    onTermCheckChange = { isTermChecked = it },
                    onLoginClick = {},
                    onRegisterClick = {
                        val res = InputValidator.validatePassword(passwordInput,8)
                        passwordError = res?.let { UiText.StringResource(it, 8) }
                    }
                )
            }
        }

        composeTestRule
            .onNodeWithTag("register_button", useUnmergedTree = true)
            .assertExists()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(
            "error_text_password",
            useUnmergedTree = true
        ).assertExists()
            .assertTextEquals("Password must be at least 8 characters")
    }

    @Test
    fun registerContent_whenRegisterClickedWithBothInvalid_showsBothErrors() {
        var nameInput by mutableStateOf("atifa")
        var emailInput by mutableStateOf("atifa")
        var passwordInput by mutableStateOf("123")
        var isTermChecked by mutableStateOf(true)

        var emailError by mutableStateOf<UiText?>(null)
        var passwordError by mutableStateOf<UiText?>(null)

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = RegisterUiState(
                    fullName = nameInput,
                    email = emailInput,
                    emailError = emailError,
                    password = passwordInput,
                    passwordError = passwordError,
                    isTermSelected = isTermChecked,
                    isButtonEnabled = nameInput.isNotBlank() &&
                            emailInput.isNotBlank() &&
                            passwordInput.isNotBlank() && isTermChecked
                )

                RegisterContent(
                    uiState = uiState,
                    onTextChange = { nameInput = it },
                    onEmailChange = { emailInput = it },
                    onPasswordChange = { passwordInput = it },
                    onTermCheckChange = { isTermChecked = it },
                    onLoginClick = {},
                    onRegisterClick = {
                        val emailErrorRes = InputValidator.validateEmail(emailInput)
                        emailError = emailErrorRes?.let { res -> UiText.StringResource(res) }
                        val res = InputValidator.validatePassword(passwordInput,8)
                        passwordError = res?.let { UiText.StringResource(it, 8) }
                    }
                )
            }
        }

        composeTestRule
            .onNodeWithTag("register_button", useUnmergedTree = true)
            .assertExists()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(
            "error_text_email",
            useUnmergedTree = true
        ).assertExists()
            .assertTextEquals("Email is not valid")

        composeTestRule.onNodeWithTag(
            "error_text_password",
            useUnmergedTree = true
        ).assertExists()
            .assertTextEquals("Password must be at least 8 characters")
    }

    @Test
    fun registerContent_whenRegisterLoading_showLoadingState() {
        var isLoadingState by mutableStateOf(false)
        var isRegisterClicked = false

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = RegisterUiState(
                    fullName = "Atifa Fiorenza",
                    email = "atifa@example.com",
                    password = "password123",
                    isButtonEnabled = true,
                    isTermSelected = true,
                    isLoading = isLoadingState
                )

                RegisterContent(
                    uiState = uiState,
                    onTextChange = {},
                    onEmailChange = {},
                    onPasswordChange = {},
                    onTermCheckChange = {},
                    onLoginClick = {},
                    onRegisterClick = {
                        isRegisterClicked = true
                        isLoadingState = true
                    }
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
        assert(isLoadingState) { "Expected isLoading to be true after clicking register button, but was false" }
    }

    @Test
    fun registerContent_whenRegisterFailsFromServer_showsErrorMessage() {
        var isFailedVisible by mutableStateOf(false)
        var errorMessage by mutableStateOf("")

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = RegisterUiState(
                    fullName = "Atifa Fiorenza",
                    email = "atifa@example.com",
                    password = "password123",
                    isTermSelected = true,
                    isButtonEnabled = true,
                    isBottomFailedVisible = isFailedVisible,
                    bottomSheetMessage = errorMessage
                )

                RegisterContent(
                    uiState = uiState,
                    onTextChange = {},
                    onEmailChange = {},
                    onPasswordChange = {},
                    onTermCheckChange = {},
                    onLoginClick = {},
                    onRegisterClick = {
                        errorMessage = "Email is already registered"
                        isFailedVisible = true
                    }
                )

                CustomBottomSheet(
                    visible = uiState.isBottomFailedVisible,
                    dismissOnClickOutside = false,
                    onDismiss = {}
                ) {
                    ModalStatusContent(
                        title = stringResource(R.string.register_failed),
                        subtitle = uiState.bottomSheetMessage?:"",
                        buttonTitle = stringResource(R.string.ok),
                        onClick = {
                            isFailedVisible = false
                        }
                    ) {
                        FailedIcon()
                    }
                }
            }
        }

        composeTestRule
            .onNodeWithTag("register_button", useUnmergedTree = true)
            .assertExists()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(
            "modal_status_content",
            useUnmergedTree = true
        ).assertExists()

        composeTestRule.onNodeWithTag(
            "subtitle_message",
            useUnmergedTree = true
        ).assertExists()
            .assertTextEquals("Email is already registered")
    }

    @Test
    fun registerContent_whenRegisterSuccess_showsSuccessMessage() {
        var isSuccessVisible by mutableStateOf(false)
        var errorMessage by mutableStateOf("")

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = RegisterUiState(
                    fullName = "Atifa Fiorenza",
                    email = "atifa@example.com",
                    password = "password123",
                    isTermSelected = true,
                    isButtonEnabled = true,
                    isBottomSuccessVisible = isSuccessVisible,
                    bottomSheetMessage = errorMessage
                )

                RegisterContent(
                    uiState = uiState,
                    onTextChange = {},
                    onEmailChange = {},
                    onPasswordChange = {},
                    onTermCheckChange = {},
                    onLoginClick = {},
                    onRegisterClick = {
                        errorMessage = "Email is already registered"
                        isSuccessVisible = true
                    }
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
                        onClick = {
                            isSuccessVisible = false
                        }
                    ){
                        SuccessIcon()
                    }
                }
            }
        }

        composeTestRule
            .onNodeWithTag("register_button", useUnmergedTree = true)
            .assertExists()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag(
            "modal_status_content",
            useUnmergedTree = true
        ).assertExists()

        composeTestRule.onNodeWithTag(
            "subtitle_message",
            useUnmergedTree = true
        ).assertExists()
            .assertTextEquals("Congratulation, you\'re now registered.\nNext, you need to setup your account first.")
    }

    @Test
    fun registerContent_whenLoginClicked_triggersNavigation(){
        var isLoginClicked = false

        composeTestRule.setContent {
            TasstyTheme {
                val uiState = RegisterUiState(
                    fullName = "Atifa Fiorenza",
                    email = "atifa@example.com",
                    password = "password123",
                    isTermSelected = true,
                    isButtonEnabled = true,
                    isLoading = false
                )

                RegisterContent(
                    uiState = uiState,
                    onTextChange = {},
                    onEmailChange = {},
                    onPasswordChange = {},
                    onTermCheckChange = {},
                    onLoginClick = {
                        isLoginClicked = true
                    },
                    onRegisterClick = {}
                )

            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("login_button", useUnmergedTree = true)
            .assertExists()
            .assertIsEnabled()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeTestRule.waitForIdle()

        assert(isLoginClicked) { "Expected onRegisterClick to be triggered, but was false" }
    }

    @Test
    fun registerContent_whenLoadingIsTrue_allButtonsAreDisabled(){
        composeTestRule.setContent {
            TasstyTheme {
                val uiState = RegisterUiState(
                    fullName = "Atifa Fiorenza",
                    email = "atifa@example.com",
                    password = "password123",
                    isTermSelected = true,
                    isButtonEnabled = true,
                    isLoading = true
                )

                RegisterContent(
                    uiState = uiState,
                    onTextChange = {},
                    onEmailChange = {},
                    onPasswordChange = {},
                    onTermCheckChange = {},
                    onLoginClick = {},
                    onRegisterClick = {}
                )

            }
        }

        composeTestRule.waitForIdle()

        composeTestRule
            .onNodeWithTag("full_name_input", useUnmergedTree = true)
            .assertExists()
            .assertIsNotEnabled()

        composeTestRule
            .onNodeWithTag("email_input", useUnmergedTree = true)
            .assertExists()
            .assertIsNotEnabled()

        composeTestRule
            .onNodeWithTag("password_input", useUnmergedTree = true)
            .assertExists()
            .assertIsNotEnabled()

        composeTestRule
            .onNodeWithTag("login_button", useUnmergedTree = true)
            .assertExists()
            .assertIsNotEnabled()
    }
}