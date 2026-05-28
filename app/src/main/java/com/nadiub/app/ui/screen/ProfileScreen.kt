package com.nadiub.app.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.nadiub.app.data.local.ImagePickerHelper
import com.nadiub.app.data.local.SessionManager
import com.nadiub.app.data.remote.StorageService
import com.nadiub.app.data.repository.Resource
import com.nadiub.app.ui.theme.*
import com.nadiub.app.ui.viewmodel.ProfileViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel,
    onLogout: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val scope = rememberCoroutineScope()

    val profileState by viewModel.profileState.collectAsState()
    val updateState by viewModel.updateState.collectAsState()

    var nama by rememberSaveable { mutableStateOf("") }
    var namaLastLoaded by rememberSaveable { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isEditing by rememberSaveable { mutableStateOf(false) }
    var isUploading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }
    var successMessage by remember { mutableStateOf("") }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        selectedImageUri = uri
    }

    LaunchedEffect(Unit) { viewModel.loadProfile() }

    LaunchedEffect(profileState) {
        if (profileState is Resource.Success) {
            val user = (profileState as Resource.Success).data
            if (user.nama != namaLastLoaded) { nama = user.nama; namaLastLoaded = user.nama }
        }
    }

    LaunchedEffect(updateState) {
        when (updateState) {
            is Resource.Success -> { successMessage = "Profil berhasil diperbarui"; isEditing = false; isUploading = false; selectedImageUri = null; viewModel.resetUpdateState() }
            is Resource.Error -> { errorMessage = (updateState as Resource.Error).message; isUploading = false }
            else -> {}
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color(0xFFFFF8F3))) {
        when (val state = profileState) {
            null, is Resource.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = OrangeAccent)
                }
            }
            is Resource.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
                        Text(state.message, color = SteelBlue, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = { viewModel.loadProfile() }, colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent, contentColor = White), shape = RoundedCornerShape(12.dp)) {
                            Text("Coba Lagi")
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(onClick = onLogout, shape = RoundedCornerShape(12.dp)) {
                            Text("Keluar", color = DarkGray)
                        }
                    }
                }
            }
            is Resource.Success -> {
                val user = state.data
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Header oranye
                    Box(
                        modifier = Modifier.fillMaxWidth().background(OrangeAccent).padding(top = 52.dp, bottom = 60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        // Tombol back
                        IconButton(
                            onClick = onNavigateBack,
                            modifier = Modifier.align(Alignment.TopStart).padding(start = 8.dp, top = 4.dp)
                        ) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = White)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Profil Saya", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = White)
                        }
                    }

                    // Avatar overlapping
                    Box(
                        modifier = Modifier
                            .offset(y = (-52).dp)
                            .size(104.dp)
                            .clip(CircleShape)
                            .background(White)
                            .border(
                                width = 3.dp,
                                color = if (isEditing) OrangeAccent else WarmGray,
                                shape = CircleShape
                            )
                            .then(if (isEditing) Modifier.clickable { imagePicker.launch("image/*") } else Modifier),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            selectedImageUri != null -> AsyncImage(model = selectedImageUri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                            !user.foto.isNullOrEmpty() -> AsyncImage(model = user.foto, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize().clip(CircleShape))
                            else -> Icon(Icons.Default.Person, contentDescription = null, tint = SteelBlue, modifier = Modifier.size(48.dp))
                        }
                    }

                    // Content
                    Column(
                        modifier = Modifier.fillMaxWidth().offset(y = (-36).dp).padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (isEditing) {
                            Text("Ketuk foto untuk mengganti", fontSize = 11.sp, color = OrangeAccent)
                            Spacer(modifier = Modifier.height(4.dp))
                        }
                        Text(user.email, fontSize = 13.sp, color = SteelBlue)
                        Spacer(modifier = Modifier.height(24.dp))

                        // Form card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text("Nama Lengkap", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkGray)
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedTextField(
                                    value = nama,
                                    onValueChange = { if (isEditing) nama = it },
                                    enabled = isEditing,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = OrangeAccent,
                                        unfocusedBorderColor = Color(0xFFE8E8E0),
                                        disabledBorderColor = Color(0xFFE8E8E0),
                                        focusedContainerColor = Color(0xFFFFF8F3),
                                        unfocusedContainerColor = Color(0xFFF8F8F4),
                                        disabledContainerColor = Color(0xFFF8F8F4),
                                        cursorColor = OrangeAccent,
                                        disabledTextColor = DarkGray
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (errorMessage.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(errorMessage, color = Color(0xFFE53935), fontSize = 12.sp)
                                }
                                if (successMessage.isNotEmpty()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(successMessage, color = Color(0xFF43A047), fontSize = 12.sp)
                                }

                                Spacer(modifier = Modifier.height(20.dp))

                                if (!isEditing) {
                                    Button(
                                        onClick = { isEditing = true; errorMessage = ""; successMessage = "" },
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent, contentColor = White),
                                        modifier = Modifier.fillMaxWidth().height(50.dp)
                                    ) {
                                        Text("Edit Profil", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            errorMessage = ""
                                            if (nama.isBlank()) { errorMessage = "Nama tidak boleh kosong"; return@Button }
                                            scope.launch {
                                                isUploading = true
                                                var fotoUrl = user.foto
                                                if (selectedImageUri != null) {
                                                    val token = sessionManager.getToken() ?: ""
                                                    val file = ImagePickerHelper.uriToFile(context, selectedImageUri!!)
                                                    if (file != null) {
                                                        val result = StorageService.uploadImage(file = file, token = token, folder = "profiles")
                                                        result.onSuccess { url -> fotoUrl = url }
                                                        result.onFailure { e -> errorMessage = "Upload foto gagal: ${e.message}"; isUploading = false; return@launch }
                                                    }
                                                }
                                                viewModel.updateProfile(nama = nama.trim(), foto = fotoUrl)
                                            }
                                        },
                                        enabled = updateState !is Resource.Loading && !isUploading,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent, contentColor = White),
                                        modifier = Modifier.fillMaxWidth().height(50.dp)
                                    ) {
                                        if (updateState is Resource.Loading || isUploading) {
                                            CircularProgressIndicator(color = White, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                                        } else {
                                            Text("Simpan", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedButton(
                            onClick = onLogout,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE53935)),
                            border = ButtonDefaults.outlinedButtonBorder.copy(width = 1.dp),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Text("Keluar", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color(0xFFE53935))
                        }

                        Spacer(modifier = Modifier.height(32.dp))
                    }
                }
            }
        }
    }
}