package com.nadiub.app.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadiub.app.R
import com.nadiub.app.data.repository.Resource
import com.nadiub.app.ui.theme.*
import com.nadiub.app.ui.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onNavigateToRegister: () -> Unit,
    onLoginSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val loginState by viewModel.loginState.collectAsState()

    LaunchedEffect(loginState) {
        when (loginState) {
            is Resource.Success -> { viewModel.resetLoginState(); onLoginSuccess() }
            is Resource.Error -> { errorMessage = (loginState as Resource.Error).message }
            else -> {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8F3))
    ) {
        // Dekorasi lingkaran oranye atas
        Box(
            modifier = Modifier
                .size(280.dp)
                .offset(x = (-60).dp, y = (-60).dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFF37A1F).copy(alpha = 0.08f))
        )
        Box(
            modifier = Modifier
                .size(160.dp)
                .offset(x = 260.dp, y = 40.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFF37A1F).copy(alpha = 0.05f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(72.dp))

            // Logo
            Image(
                painter = painterResource(id = R.drawable.ic_logo_nadi),
                contentDescription = "Logo NADI UB",
                modifier = Modifier.size(96.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "NADI UB",
                fontSize = 32.sp,
                fontWeight = FontWeight.ExtraBold,
                color = OrangeAccent,
                letterSpacing = 3.sp
            )
            Text(
                text = "Nadi UMKM & Layanan Warga",
                fontSize = 13.sp,
                color = SteelBlue,
                letterSpacing = 0.5.sp
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Card form
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = "Selamat Datang",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkGray
                    )
                    Text(
                        text = "Masuk untuk melanjutkan",
                        fontSize = 13.sp,
                        color = SteelBlue
                    )
                    Spacer(modifier = Modifier.height(24.dp))

                    // Email
                    Text("Email", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it; errorMessage = "" },
                        placeholder = { Text("contoh@email.com", color = SteelBlue, fontSize = 14.sp) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OrangeAccent,
                            unfocusedBorderColor = Color(0xFFE8E8E0),
                            focusedContainerColor = Color(0xFFFFF8F3),
                            unfocusedContainerColor = Color(0xFFF8F8F4),
                            cursorColor = OrangeAccent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Password
                    Text("Password", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMessage = "" },
                        placeholder = { Text("••••••••", color = SteelBlue, fontSize = 14.sp) },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            TextButton(onClick = { passwordVisible = !passwordVisible }) {
                                Text(
                                    text = if (passwordVisible) "Sembunyikan" else "Tampilkan",
                                    fontSize = 11.sp,
                                    color = OrangeAccent
                                )
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = OrangeAccent,
                            unfocusedBorderColor = Color(0xFFE8E8E0),
                            focusedContainerColor = Color(0xFFFFF8F3),
                            unfocusedContainerColor = Color(0xFFF8F8F4),
                            cursorColor = OrangeAccent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMessage.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorMessage,
                            color = Color(0xFFE53935),
                            fontSize = 12.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            errorMessage = ""
                            if (email.isBlank() || password.isBlank()) {
                                errorMessage = "Email dan password tidak boleh kosong"
                            } else {
                                viewModel.login(email.trim(), password)
                            }
                        },
                        enabled = loginState !is Resource.Loading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = OrangeAccent,
                            contentColor = White
                        ),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        if (loginState is Resource.Loading) {
                            CircularProgressIndicator(color = White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        } else {
                            Text("Masuk", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Belum punya akun?", fontSize = 13.sp, color = SteelBlue)
                TextButton(onClick = onNavigateToRegister) {
                    Text("Daftar Sekarang", fontSize = 13.sp, color = OrangeAccent, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}