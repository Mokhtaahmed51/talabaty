package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.firebase.SofraRepository
import com.example.data.firebase.authStateFlow
import com.example.ui.navigation.SofraMainShell
import com.example.ui.screens.OnboardingAuthFlow
import com.example.ui.theme.SofraTheme
import com.example.viewmodel.OnboardingDraft
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SofraTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent() {
    val authUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    var onboardingDraft by remember { mutableStateOf(OnboardingDraft()) }

    val user = authUser
    if (user == null) {
        OnboardingAuthFlow(
            draft = onboardingDraft,
            onDraftChange = { onboardingDraft = it },
            onAuthenticated = {}
        )
    } else {
        val uid = user.uid
        key(uid) {
            val context = LocalContext.current
            val vm: com.example.viewmodel.SofraViewModel = viewModel(
                key = uid,
                factory = viewModelFactory {
                    initializer {
                        com.example.viewmodel.SofraViewModel(
                            repository = SofraRepository(context.applicationContext),
                            currentUserId = uid,
                            authDisplayName = user.displayName.orEmpty(),
                            authEmail = user.email.orEmpty(),
                            initialDraft = onboardingDraft
                        )
                    }
                }
            )
            SofraMainShell(vm = vm)
        }
    }
}
