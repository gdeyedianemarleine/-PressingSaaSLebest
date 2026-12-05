package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.core.database.LaundryOrdersRepository
import com.example.core.database.LocalAppPreferences
import com.example.core.database.PressingLocalDatabase
import com.example.core.network.AiAssistantRepository
import com.example.core.network.ExtendedOperationsRepository
import com.example.core.network.FirestoreLaundryOrderCloudGateway
import com.example.core.network.OperationsRepository
import com.example.core.network.PressingRepository
import com.example.core.network.SaasAdminRepository
import com.example.core.security.attemptAutoSignIn
import com.example.core.security.authStateFlow
import com.example.core.security.configureAppCheck
import com.example.core.security.onGoogleSignInClicked
import com.example.core.security.signOut
import com.example.feature.auth.AuthScreen
import com.example.feature.auth.PressingLaunchSplashScreen
import com.example.feature.auth.PressingYangoLoadingScreen
import com.example.feature.auth.RegistrationDraft
import com.example.feature.services.OrdersViewModel
import com.example.ui.PressingAppRoot
import com.example.ui.PressingViewModel
import com.example.ui.theme.PressingProTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // MUST initialize App Check before any Firebase Firestore / AI Logic usage
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        val dbId = getString(R.string.firestore_database_id)
        val firestore = Firebase.firestore(dbId)
        val localDb = PressingLocalDatabase.getInstance(applicationContext)
        val laundryCloudGateway = FirestoreLaundryOrderCloudGateway(firestore)
        val laundryOrdersRepo = LaundryOrdersRepository(localDb.laundryOrderDao(), laundryCloudGateway)
        val localPrefs = LocalAppPreferences(applicationContext)
        val pressingRepo = PressingRepository(firestore, localDb)
        val opsRepo = OperationsRepository(firestore)
        val extRepo = ExtendedOperationsRepository(firestore, localDb)
        val saasRepo = SaasAdminRepository(firestore)
        val aiRepo = AiAssistantRepository()

        setContent {
            val authUser by Firebase.auth.authStateFlow().collectAsStateWithLifecycle(
                initialValue = Firebase.auth.currentUser
            )
            val localSettings by localPrefs.state.collectAsStateWithLifecycle()
            val credentialManager = remember { CredentialManager.create(this) }
            val scope = rememberCoroutineScope()
            var showLaunchSplash by rememberSaveable { mutableStateOf(true) }
            var authBusy by remember { mutableStateOf(false) }
            var authError by remember { mutableStateOf<String?>(null) }
            var pendingRegistration by remember { mutableStateOf<RegistrationDraft?>(null) }

            LaunchedEffect(Unit) {
                attemptAutoSignIn(
                    context = this@MainActivity,
                    credentialManager = credentialManager,
                    onAuthSuccess = { authError = null },
                    onUnauthenticated = { },
                    scope = scope
                )
            }

            fun launchGoogleAuth(registrationDraft: RegistrationDraft?) {
                pendingRegistration = registrationDraft
                authBusy = true
                authError = null
                onGoogleSignInClicked(
                    context = this@MainActivity,
                    credentialManager = credentialManager,
                    onAuthSuccess = {
                        authBusy = false
                        authError = null
                    },
                    onAuthError = { msg ->
                        authBusy = false
                        authError = msg
                    },
                    scope = scope,
                    onAuthCancelled = {
                        authBusy = false
                    }
                )
            }

            val rootStage = when {
                showLaunchSplash -> "SPLASH"
                authUser == null -> "AUTH"
                else -> "APP_${authUser!!.uid}"
            }

            AnimatedContent(
                targetState = rootStage,
                transitionSpec = {
                    (fadeIn(tween(340, easing = FastOutSlowInEasing)) +
                        scaleIn(tween(360, easing = FastOutSlowInEasing), initialScale = 0.97f)) togetherWith
                        fadeOut(tween(240, easing = FastOutSlowInEasing))
                },
                label = "root_app_stage"
            ) { stage ->
                when {
                    stage == "SPLASH" -> {
                        PressingProTheme(reducedMotionOverride = localSettings.reducedMotionOverride) {
                            PressingLaunchSplashScreen(
                                onFinished = { showLaunchSplash = false }
                            )
                        }
                    }

                    stage == "AUTH" -> {
                        PressingProTheme(reducedMotionOverride = localSettings.reducedMotionOverride) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                AuthScreen(
                                    isLoading = authBusy,
                                    errorMessage = authError,
                                    onGoogleSignIn = { launchGoogleAuth(null) },
                                    onGoogleRegister = { draft -> launchGoogleAuth(draft) },
                                    onResetPassword = { identifier, onResult ->
                                        if (identifier.contains("@")) {
                                            Firebase.auth.sendPasswordResetEmail(identifier)
                                                .addOnSuccessListener {
                                                    onResult("Un lien de réinitialisation a été envoyé à $identifier.")
                                                }
                                                .addOnFailureListener {
                                                    onResult("Pour ce compte, utilisez la connexion sécurisée avec Google.")
                                                }
                                        } else {
                                            onResult("Utilisez votre adresse e-mail ou connectez-vous directement avec Google.")
                                        }
                                    }
                                )
                                AnimatedVisibility(
                                    visible = authBusy,
                                    enter = fadeIn(tween(220)),
                                    exit = fadeOut(tween(220))
                                ) {
                                    PressingYangoLoadingScreen(
                                        title = "Connexion sécurisée",
                                        statusSteps = listOf(
                                            "Authentification avec Google…",
                                            "Vérification de votre compte Pressing Pro…",
                                            "Ouverture de votre espace sécurisé…"
                                        ),
                                        showSkeletonCard = false
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        val signedUser = authUser ?: return@AnimatedContent
                        val resolvedDisplayName = pendingRegistration?.fullName?.takeIf { it.isNotBlank() }
                            ?: signedUser.displayName?.takeIf { it.isNotBlank() }
                            ?: "Propriétaire"
                        key(signedUser.uid) {
                            val vm: PressingViewModel = viewModel(
                                key = signedUser.uid,
                                factory = viewModelFactory {
                                    initializer {
                                        PressingViewModel(
                                            uid = signedUser.uid,
                                            userDisplayName = resolvedDisplayName,
                                            userEmail = signedUser.email ?: "",
                                            pressingRepo = pressingRepo,
                                            opsRepo = opsRepo,
                                            extRepo = extRepo,
                                            saasRepo = saasRepo,
                                            localPrefs = localPrefs,
                                            aiRepo = aiRepo
                                        )
                                    }
                                }
                            )
                            val ordersVm: OrdersViewModel = viewModel(
                                key = "orders_${signedUser.uid}",
                                factory = viewModelFactory {
                                    initializer {
                                        OrdersViewModel(
                                            repository = laundryOrdersRepo,
                                            currentUserId = signedUser.uid,
                                            userDisplayName = resolvedDisplayName,
                                            userEmail = signedUser.email.orEmpty()
                                        )
                                    }
                                }
                            )
                            PressingAppRoot(
                                viewModel = vm,
                                ordersViewModel = ordersVm,
                                userDisplayName = resolvedDisplayName,
                                initialRegistrationDraft = pendingRegistration,
                                onSignOut = {
                                    pendingRegistration = null
                                    signOut(credentialManager = credentialManager, scope = scope)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
