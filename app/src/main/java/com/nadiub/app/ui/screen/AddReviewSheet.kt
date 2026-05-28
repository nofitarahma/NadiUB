package com.nadiub.app.ui.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nadiub.app.data.model.Review
import com.nadiub.app.data.repository.Resource
import com.nadiub.app.ui.theme.DarkGray
import com.nadiub.app.ui.theme.OrangeAccent
import com.nadiub.app.ui.theme.SteelBlue
import com.nadiub.app.ui.theme.WarmGray
import com.nadiub.app.ui.theme.White
import com.nadiub.app.ui.viewmodel.ReviewViewModel

@Composable
fun AddReviewSheet(
    umkmId: String,
    userId: String,
    viewModel: ReviewViewModel,
    onDismiss: () -> Unit
) {
    var komentar by remember { mutableStateOf("") }
    var rating by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf("") }

    val insertState by viewModel.insertState.collectAsState()

    LaunchedEffect(insertState) {
        when (insertState) {
            is Resource.Success -> {
                viewModel.resetInsertState()
                viewModel.getReviewsByUmkmId(umkmId)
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
            text = "Tambah Ulasan",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 18.sp,
            color = DarkGray
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Rating",
            fontSize = 14.sp,
            color = SteelBlue
        )
        Spacer(modifier = Modifier.height(4.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            repeat(5) { index ->
                IconButton(
                    onClick = { rating = index + 1 },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Bintang ${index + 1}",
                        tint = if (index < rating) OrangeAccent else WarmGray,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = komentar,
            onValueChange = { komentar = it },
            label = { Text("Komentar") },
            minLines = 3,
            maxLines = 5,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = OrangeAccent,
                unfocusedBorderColor = WarmGray,
                focusedLabelColor = OrangeAccent,
                unfocusedLabelColor = SteelBlue,
                cursorColor = OrangeAccent
            ),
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
                when {
                    rating == 0 -> errorMessage = "Pilih rating terlebih dahulu"
                    komentar.isBlank() -> errorMessage = "Komentar tidak boleh kosong"
                    userId.isBlank() -> errorMessage = "Sesi tidak valid, silakan login ulang"
                    else -> {
                        viewModel.insertReview(
                            Review(
                                umkmId = umkmId,
                                userId = userId,
                                rating = rating,
                                komentar = komentar.trim()
                            )
                        )
                    }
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
                    text = "Kirim Ulasan",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}