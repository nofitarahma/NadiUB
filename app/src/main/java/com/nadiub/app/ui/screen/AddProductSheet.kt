package com.nadiub.app.ui.screen

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.nadiub.app.data.local.ImagePickerHelper
import com.nadiub.app.data.local.SessionManager
import com.nadiub.app.data.model.Product
import com.nadiub.app.data.remote.StorageService
import com.nadiub.app.data.repository.Resource
import com.nadiub.app.ui.theme.DarkGray
import com.nadiub.app.ui.theme.OrangeAccent
import com.nadiub.app.ui.theme.SteelBlue
import com.nadiub.app.ui.theme.WarmGray
import com.nadiub.app.ui.theme.White
import com.nadiub.app.ui.viewmodel.ProductViewModel
import kotlinx.coroutines.launch

@Composable
fun AddProductSheet(
    umkmId: String,
    viewModel: ProductViewModel,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val scope = rememberCoroutineScope()

    var nama by remember { mutableStateOf("") }
    var harga by remember { mutableStateOf("") }
    var selectedImageUri by remember { mutableStateOf<Uri?>(null) }
    var isUploading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    val insertState by viewModel.insertState.collectAsState()

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        selectedImageUri = uri
    }

    LaunchedEffect(insertState) {
        when (insertState) {
            is Resource.Success -> {
                viewModel.resetInsertState()
                viewModel.getProductsByUmkmId(umkmId)
                onDismiss()
            }
            is Resource.Error -> {
                errorMessage = (insertState as Resource.Error).message
                isUploading = false
            }
            else -> {}
        }
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = OrangeAccent,
        unfocusedBorderColor = WarmGray,
        focusedLabelColor = OrangeAccent,
        unfocusedLabelColor = SteelBlue,
        cursorColor = OrangeAccent
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Handle indicator
        Box(
            modifier = Modifier
                .width(40.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(WarmGray)
                .align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Tambah Produk",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = DarkGray
        )
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = nama,
            onValueChange = { nama = it },
            label = { Text("Nama Produk") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = harga,
            onValueChange = { harga = it },
            label = { Text("Harga (Rp)") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Image Picker
        Text(
            text = "Foto Produk (opsional)",
            fontSize = 13.sp,
            color = SteelBlue
        )
        Spacer(modifier = Modifier.height(6.dp))

        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(WarmGray)
                .border(
                    width = 1.dp,
                    color = WarmGray,
                    shape = RoundedCornerShape(12.dp)
                )
                .clickable { imagePicker.launch("image/*") },
            contentAlignment = Alignment.Center
        ) {
            if (selectedImageUri != null) {
                AsyncImage(
                    model = selectedImageUri,
                    contentDescription = "Foto Produk",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        tint = SteelBlue,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Pilih Foto",
                        fontSize = 11.sp,
                        color = SteelBlue
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                color = androidx.compose.ui.graphics.Color.Red,
                fontSize = 12.sp
            )
            Spacer(modifier = Modifier.height(4.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = {
                errorMessage = ""
                val hargaInt = harga.toIntOrNull()
                when {
                    nama.isBlank() || harga.isBlank() -> {
                        errorMessage = "Nama dan harga harus diisi"
                    }
                    hargaInt == null -> {
                        errorMessage = "Harga harus berupa angka"
                    }
                    else -> {
                        scope.launch {
                            isUploading = true
                            var fotoUrl: String? = null

                            // Upload gambar jika ada
                            if (selectedImageUri != null) {
                                val token = sessionManager.getToken() ?: ""
                                val file = ImagePickerHelper.uriToFile(
                                    context,
                                    selectedImageUri!!
                                )
                                if (file != null) {
                                    val result = StorageService.uploadImage(
                                        file = file,
                                        token = token,
                                        folder = "products"
                                    )
                                    result.onSuccess { url -> fotoUrl = url }
                                    result.onFailure { e ->
                                        errorMessage = "Upload gambar gagal: ${e.message}"
                                        isUploading = false
                                        return@launch
                                    }
                                }
                            }

                            viewModel.insertProduct(
                                Product(
                                    umkmId = umkmId,
                                    nama = nama.trim(),
                                    harga = hargaInt,
                                    foto = fotoUrl
                                )
                            )
                        }
                    }
                }
            },
            enabled = insertState !is Resource.Loading && !isUploading,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = OrangeAccent,
                contentColor = White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (insertState is Resource.Loading || isUploading) {
                CircularProgressIndicator(
                    color = White,
                    strokeWidth = 2.dp,
                    modifier = Modifier.height(20.dp)
                )
            } else {
                Text(
                    text = "Simpan",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}