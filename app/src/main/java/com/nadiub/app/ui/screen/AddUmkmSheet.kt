package com.nadiub.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadiub.app.data.model.Umkm
import com.nadiub.app.data.repository.Resource
import com.nadiub.app.ui.theme.DarkGray
import com.nadiub.app.ui.theme.OrangeAccent
import com.nadiub.app.ui.theme.SteelBlue
import com.nadiub.app.ui.theme.WarmGray
import com.nadiub.app.ui.theme.White
import com.nadiub.app.ui.viewmodel.UmkmViewModel

@Composable
fun AddUmkmSheet(
    viewModel: UmkmViewModel,
    onDismiss: () -> Unit
) {
    var nama by remember { mutableStateOf("") }
    var kategori by remember { mutableStateOf("") }
    var alamat by remember { mutableStateOf("") }
    var jamBuka by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }

    val insertState by viewModel.insertState.collectAsState()

    LaunchedEffect(insertState) {
        when (insertState) {
            is Resource.Success -> {
                viewModel.resetInsertState()
                viewModel.getAllUmkm()
                onDismiss()
            }
            is Resource.Error -> {
                errorMessage = (insertState as Resource.Error).message
            }
            else -> {}
        }
    }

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
            text = "Tambah UMKM",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = DarkGray
        )
        Spacer(modifier = Modifier.height(16.dp))

        val fieldColors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = OrangeAccent,
            unfocusedBorderColor = WarmGray,
            focusedLabelColor = OrangeAccent,
            unfocusedLabelColor = SteelBlue,
            cursorColor = OrangeAccent
        )

        OutlinedTextField(
            value = nama,
            onValueChange = { nama = it },
            label = { Text("Nama Usaha") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = kategori,
            onValueChange = { kategori = it },
            label = { Text("Kategori") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = alamat,
            onValueChange = { alamat = it },
            label = { Text("Alamat") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(10.dp))

        OutlinedTextField(
            value = jamBuka,
            onValueChange = { jamBuka = it },
            label = { Text("Jam Buka (contoh: 08.00 - 21.00)") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = fieldColors,
            modifier = Modifier.fillMaxWidth()
        )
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
                if (nama.isBlank() || kategori.isBlank() ||
                    alamat.isBlank() || jamBuka.isBlank()
                ) {
                    errorMessage = "Semua field harus diisi"
                } else {
                    viewModel.insertUmkm(
                        Umkm(
                            nama = nama.trim(),
                            kategori = kategori.trim(),
                            alamat = alamat.trim(),
                            jamBuka = jamBuka.trim(),
                            foto = null
                        )
                    )
                }
            },
            enabled = insertState !is Resource.Loading,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = OrangeAccent,
                contentColor = White
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        ) {
            if (insertState is Resource.Loading) {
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