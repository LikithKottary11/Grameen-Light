package com.grameenlight.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.grameenlight.domain.UserRole
import com.grameenlight.ui.AuthSession
import com.grameenlight.ui.common.AppGradient
import com.grameenlight.ui.common.GlassCard
import com.grameenlight.ui.common.LoadingOverlay

@Composable
fun AuthScreen(onAuthenticated: (Boolean) -> Unit, viewModel: AuthViewModel = hiltViewModel()) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var role by remember { mutableStateOf(UserRole.Villager) }
    var signup by remember { mutableStateOf(false) }
    val state by viewModel.state.collectAsState()

    LaunchedEffect(state.message) {
        if (state.message != null) {
            AuthSession.isAdmin = role == UserRole.PanchayatAdmin
            onAuthenticated(AuthSession.isAdmin)
        }
    }

    AppGradient { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding),
            verticalArrangement = Arrangement.Center
        ) {
            GlassCard(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Text("Grameen-Light", style = MaterialTheme.typography.headlineMedium)
                    Text("Villager and Panchayat access", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = role == UserRole.Villager,
                            onClick = { role = UserRole.Villager },
                            label = { Text("Villager") },
                            leadingIcon = { Icon(Icons.Default.Person, null) }
                        )
                        FilterChip(
                            selected = role == UserRole.PanchayatAdmin,
                            onClick = { role = UserRole.PanchayatAdmin },
                            label = { Text("Admin") },
                            leadingIcon = { Icon(Icons.Default.AdminPanelSettings, null) }
                        )
                    }
                    OutlinedTextField(email, { email = it }, label = { Text("Email") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(
                        password,
                        { password = it },
                        label = { Text("Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { if (signup) viewModel.signup(email, password, role) else viewModel.login(email, password) },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text(if (signup) "Create Account" else "Login") }
                    TextButton(onClick = { signup = !signup }, modifier = Modifier.fillMaxWidth()) {
                        Text(if (signup) "Already registered? Login" else "New user? Sign up")
                    }
                    TextButton(
                        onClick = { onAuthenticated(false) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Continue with offline demo data")
                    }
                    state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
                    Spacer(Modifier.height(2.dp))
                    LoadingOverlay(state.isLoading)
                }
            }
        }
    }
}
