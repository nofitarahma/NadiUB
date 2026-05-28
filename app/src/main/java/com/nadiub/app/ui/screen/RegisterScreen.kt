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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadiub.app.R
import com.nadiub.app.data.repository.Resource
import com.nadiub.app.ui.theme.*
import com.nadiub.app.ui.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onNavigateToLogin: () -> Unit,
    onRegisterSuccess: () -> Unit
) {
    var nama by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    val registerState by viewModel.registerState.collectAsState()

    LaunchedEffect(registerState) {
        when (registerState) {
            is Resource.Success -> { viewModel.resetRegisterState(); onRegisterSuccess() }
            is Resource.Error -> { errorMessage = (registerState as Resource.Error).message }
            else -> {}
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8F3))
    ) {
        Box(
            modifier = Modifier
                .size(200.dp)
                .offset(x = 220.dp, y = (-40).dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFF37A1F).copy(alpha = 0.07f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(52.dp))

            Image(
                painter = painterResource(id = R.drawable.ic_logo_nadi),
                contentDescription = "Logo NADI UB",
                modifier = Modifier.size(72.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text("Buat Akun Baru", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = DarkGray)
            Text("Bergabung dengan komunitas NADI UB", fontSize = 12.sp, color = SteelBlue)

            Spacer(modifier = Modifier.height(28.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    val fieldColors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = OrangeAccent,
                        unfocusedBorderColor = Color(0xFFE8E8E0),
                        focusedContainerColor = Color(0xFFFFF8F3),
                        unfocusedContainerColor = Color(0xFFF8F8F4),
                        cursorColor = OrangeAccent
                    )

                    listOf(
                        Triple("Nama Lengkap", nama, "Masukkan nama lengkap"),
                        Triple("Email", email, "contoh@email.com")
                    ).forEachIndexed { index, (label, _, hint) ->
                        Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkGray)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = if (index == 0) nama else email,
                            onValueChange = { v -> if (index == 0) nama = v else email = v; errorMessage = "" },
                            placeholder = { Text(hint, color = SteelBlue, fontSize = 14.sp) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = if (index == 1) KeyboardType.Email else KeyboardType.Text),
                            shape = RoundedCornerShape(14.dp),
                            colors = fieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    Text("Password", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMessage = "" },
                        placeholder = { Text("Min. 6 karakter", color = SteelBlue, fontSize = 14.sp) },
                        singleLine = true,
                        visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            TextButton(onClick = { passwordVisible = !passwordVisible }) {
                                Text(if (passwordVisible) "Sembunyikan" else "Tampilkan", fontSize = 11.sp, color = OrangeAccent)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Konfirmasi Password", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkGray)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = confirmPassword,
                        onValueChange = { confirmPassword = it; errorMessage = "" },
                        placeholder = { Text("Ulangi password", color = SteelBlue, fontSize = 14.sp) },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (errorMessage.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(errorMessage, color = Color(0xFFE53935), fontSize = 12.sp)
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    Button(
                        onClick = {
                            errorMessage = ""
                            when {
                                nama.isBlank() || email.isBlank() || password.isBlank() || confirmPassword.isBlank() -> errorMessage = "Semua field harus diisi"
                                password != confirmPassword -> errorMessage = "Password tidak cocok"
                                password.length < 6 -> errorMessage = "Password minimal 6 karakter"
                                else -> viewModel.register(email.trim(), password, nama.trim())
                            }
                        },
                        enabled = registerState !is Resource.Loading,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent, contentColor = White),
                        modifier = Modifier.fillMaxWidth().height(52.dp)
                    ) {
                        if (registerState is Resource.Loading) {
                            CircularProgressIndicator(color = White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                        } else {
                            Text("Daftar", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Sudah punya akun?", fontSize = 13.sp, color = SteelBlue)
                TextButton(onClick = onNavigateToLogin) {
                    Text("Masuk", fontSize = 13.sp, color = OrangeAccent, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}