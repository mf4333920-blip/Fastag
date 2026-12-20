package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.local.UserProfileEntity
import com.example.ui.components.FamAppLogoMark
import com.example.ui.components.FamAppWordmark
import com.example.ui.components.TestModePill
import com.example.ui.components.famTextFieldColors
import com.example.ui.theme.CardBorder
import com.example.ui.theme.EmberOrange
import com.example.ui.theme.GraphiteCard
import com.example.ui.theme.ObsidianBg
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SilverSecondary
import com.example.ui.theme.StatusError

@Composable
fun WelcomeScreen(
    existingProfile: UserProfileEntity?,
    onContinueExisting: () -> Unit,
    onSignInNew: (name: String, email: String, onError: (String) -> Unit) -> Unit
) {
    var name by remember { mutableStateOf(existingProfile?.fullName ?: "") }
    var email by remember { mutableStateOf(existingProfile?.email ?: "") }
    var error by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBg)
    ) {
        Box(
            modifier = Modifier
                .size(280.dp)
                .align(Alignment.TopEnd)
                .background(
                    Brush.radialGradient(
                        colors = listOf(EmberOrange.copy(alpha = 0.22f), Color.Transparent)
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Spacer(Modifier.height(24.dp))
                FamAppLogoMark(size = 76.dp, cornerRadius = 22.dp)
                FamAppWordmark()
                TestModePill("LOCAL TEST WALLET")
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Sign in to your local wallet workspace. No real bank accounts or UPI services are connected.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SilverSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Spacer(Modifier.height(28.dp))

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = GraphiteCard,
                border = BorderStroke(1.dp, CardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = if (existingProfile != null) "Sign in with Profile" else "Create Wallet Profile",
                        style = MaterialTheme.typography.titleLarge,
                        color = PureWhite
                    )

                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it; error = null },
                        label = { Text("Full Name") },
                        singleLine = true,
                        colors = famTextFieldColors(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("welcome_name_input")
                    )

                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; error = null },
                        label = { Text("Email Address") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        colors = famTextFieldColors(),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().testTag("welcome_email_input")
                    )

                    if (error != null) {
                        Text(error!!, style = MaterialTheme.typography.bodySmall, color = StatusError)
                    }

                    Button(
                        onClick = {
                            onSignInNew(name, email) { msg -> error = msg }
                        },
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = EmberOrange),
                        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("welcome_signin_button")
                    ) {
                        Text("Open Wallet", style = MaterialTheme.typography.labelLarge, color = PureWhite)
                    }

                    if (existingProfile != null) {
                        OutlinedButton(
                            onClick = onContinueExisting,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, CardBorder),
                            modifier = Modifier.fillMaxWidth().height(50.dp).testTag("welcome_continue_button")
                        ) {
                            Text("Continue as ${existingProfile.fullName}", color = SilverSecondary)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
