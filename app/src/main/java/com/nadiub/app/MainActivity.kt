package com.nadiub.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.navigation.compose.rememberNavController
import com.nadiub.app.data.local.SessionManager
import com.nadiub.app.data.remote.RetrofitClient
import com.nadiub.app.navigation.NavGraph
import com.nadiub.app.navigation.Routes
import com.nadiub.app.ui.theme.NadiUBTheme
import com.nadiub.app.ui.theme.OrangeAccent
import com.nadiub.app.ui.theme.White

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sessionManager = SessionManager(this)

        // Restore token hanya jika sesi masih ada
        // tapi JANGAN trigger sessionExpired saat baru buka app
        RetrofitClient.resetSessionExpired()
        sessionManager.getToken()?.let { token ->
            RetrofitClient.userToken = token
        }

        setContent {
            NadiUBTheme {
                val navController = rememberNavController()
                val sessionExpired by RetrofitClient.sessionExpired.collectAsState()
                var showDialog by remember { mutableStateOf(false) }

                LaunchedEffect(sessionExpired) {
                    if (sessionExpired) {
                        showDialog = true
                    }
                }

                // Hanya tampilkan dialog jika user sedang di halaman
                // yang butuh autentikasi (bukan di login/register)
                val currentRoute = navController.currentBackStackEntry?.destination?.route
                val isOnAuthScreen = currentRoute == Routes.LOGIN || currentRoute == Routes.REGISTER

                if (showDialog && !isOnAuthScreen) {
                    AlertDialog(
                        onDismissRequest = {},
                        title = { Text("Sesi Berakhir") },
                        text = { Text("Sesi login kamu telah berakhir. Silakan login ulang.") },
                        confirmButton = {
                            Button(
                                onClick = {
                                    showDialog = false
                                    RetrofitClient.resetSessionExpired()
                                    sessionManager.clearSession()
                                    navController.navigate(Routes.LOGIN) {
                                        popUpTo(0) { inclusive = true }
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = OrangeAccent,
                                    contentColor = White
                                )
                            ) {
                                Text("Login Ulang")
                            }
                        }
                    )
                }

                NavGraph(navController = navController)
            }
        }
    }
}