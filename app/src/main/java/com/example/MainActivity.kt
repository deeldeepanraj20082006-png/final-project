package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.firebase.attemptAutoSignIn
import com.example.core.firebase.configureAppCheck
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LanguagePreferences
import com.example.data.remote.LoRaGatewayClient
import com.example.data.remote.OpenMeteoApi
import com.example.data.repository.AgroAiRepository
import com.example.data.repository.AgroFirestoreRepository
import com.example.data.repository.CropDatasetRepository
import com.example.ui.navigation.AgroMainShell
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.LanguageSelectionScreen
import com.example.ui.theme.AgroChittiesTheme
import com.example.ui.viewmodel.CropAiViewModel
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.VoiceAssistantViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            AgroChittiesTheme {
                AgroChittiesRoot()
            }
        }
    }
}

@Composable
fun AgroChittiesRoot() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val languagePrefs = remember(context) { LanguagePreferences(context) }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val languageSelected by languagePrefs.languageSelectedFlow.collectAsStateWithLifecycle(initialValue = false)
    val selectedLanguage by languagePrefs.selectedLanguageFlow.collectAsStateWithLifecycle(initialValue = AppLanguage.ENGLISH)
    var forceShowLanguagePicker by remember { mutableStateOf(false) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    LaunchedEffect(Unit) {
        attemptAutoSignIn(
            context = context,
            credentialManager = credentialManager,
            onAuthSuccess = { currentUser = Firebase.auth.currentUser },
            onUnauthenticated = {},
            scope = scope
        )
    }

    if (!languageSelected || forceShowLanguagePicker) {
        if (forceShowLanguagePicker) {
            BackHandler { forceShowLanguagePicker = false }
        }
        LanguageSelectionScreen(
            initialLanguage = selectedLanguage,
            onLanguageConfirmed = { chosen ->
                scope.launch {
                    languagePrefs.setLanguage(chosen)
                    forceShowLanguagePicker = false
                }
            }
        )
    } else if (currentUser == null) {
        AuthScreen(
            language = selectedLanguage,
            onChangeLanguageClick = { forceShowLanguagePicker = true },
            onAuthSuccess = { currentUser = Firebase.auth.currentUser }
        )
    } else {
        val user = currentUser!!
        val uid = user.uid
        key(uid) {
            AuthenticatedAgroApp(
                uid = uid,
                displayName = user.displayName,
                email = user.email,
                selectedLanguage = selectedLanguage,
                languagePrefs = languagePrefs
            )
        }
    }
}

@Composable
private fun AuthenticatedAgroApp(
    uid: String,
    displayName: String?,
    email: String?,
    selectedLanguage: AppLanguage,
    languagePrefs: LanguagePreferences
) {
    val cropDataset = remember { CropDatasetRepository() }

    val mainVm: MainViewModel = viewModel(
        key = "main_$uid",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                MainViewModel(
                    firestoreRepo = AgroFirestoreRepository(db),
                    languagePrefs = languagePrefs,
                    cropDataset = cropDataset,
                    weatherApi = OpenMeteoApi.create(),
                    gatewayClient = LoRaGatewayClient(),
                    currentUserId = uid,
                    initialLanguage = selectedLanguage,
                    userDisplayName = displayName,
                    userEmail = email
                )
            }
        }
    )

    val cropVm: CropAiViewModel = viewModel(
        key = "crop_$uid",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                CropAiViewModel(
                    cropDataset = cropDataset,
                    aiRepo = AgroAiRepository(),
                    firestoreRepo = AgroFirestoreRepository(db)
                )
            }
        }
    )

    val voiceVm: VoiceAssistantViewModel = viewModel(
        key = "voice_$uid",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) { "APPLICATION_KEY missing" }
                VoiceAssistantViewModel(
                    appContext = app,
                    aiRepo = AgroAiRepository()
                )
            }
        }
    )

    AgroMainShell(
        language = selectedLanguage,
        mainVm = mainVm,
        cropVm = cropVm,
        voiceVm = voiceVm,
        cropDataset = cropDataset
    )
}
