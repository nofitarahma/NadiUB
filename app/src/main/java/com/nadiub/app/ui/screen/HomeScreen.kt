package com.nadiub.app.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.nadiub.app.R
import com.nadiub.app.data.model.Umkm
import com.nadiub.app.data.repository.Resource
import com.nadiub.app.ui.theme.*
import com.nadiub.app.ui.viewmodel.UmkmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    umkmViewModel: UmkmViewModel,
    onNavigateToDetail: (String) -> Unit,
    onNavigateToProfile: () -> Unit
) {
    val umkmListState by umkmViewModel.umkmListState.collectAsState()
    var showAddUmkmSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showAddUmkmSheet = true },
                containerColor = OrangeAccent,
                contentColor = White,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(8.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah UMKM")
            }
        },
        containerColor = Color(0xFFFFF8F3)
    ) { paddingValues ->

        when (val state = umkmListState) {
            is Resource.Loading -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = OrangeAccent)
                }
            }
            is Resource.Error -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    Text(state.message, color = SteelBlue, fontSize = 14.sp)
                }
            }
            is Resource.Success -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentPadding = PaddingValues(bottom = 88.dp)
                ) {
                    // Header Banner
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(OrangeAccent)
                                .padding(horizontal = 20.dp, vertical = 24.dp)
                        ) {
                            // Dekorasi lingkaran
                            Box(
                                modifier = Modifier
                                    .size(120.dp)
                                    .offset(x = 240.dp, y = (-20).dp)
                                    .clip(CircleShape)
                                    .background(White.copy(alpha = 0.08f))
                            )
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .offset(x = 280.dp, y = 30.dp)
                                    .clip(CircleShape)
                                    .background(White.copy(alpha = 0.06f))
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "NADI UB",
                                        fontSize = 26.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = White,
                                        letterSpacing = 2.sp
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "Direktori UMKM Sekitar Kampus",
                                        fontSize = 12.sp,
                                        color = White.copy(alpha = 0.85f)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    val count = state.data.size
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = White.copy(alpha = 0.2f)
                                    ) {
                                        Text(
                                            text = "$count UMKM terdaftar",
                                            fontSize = 12.sp,
                                            color = White,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = onNavigateToProfile,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(White.copy(alpha = 0.2f))
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = "Profil", tint = White)
                                }
                            }
                        }
                    }

                    // Section title
                    item {
                        Spacer(modifier = Modifier.height(20.dp))
                        Text(
                            text = "Semua UMKM",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkGray,
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (state.data.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(48.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Belum ada UMKM terdaftar", color = SteelBlue, fontSize = 14.sp)
                            }
                        }
                    } else {
                        items(state.data) { umkm ->
                            UmkmCard(umkm = umkm, onClick = { onNavigateToDetail(umkm.id ?: "") })
                            Spacer(modifier = Modifier.height(10.dp))
                        }
                    }
                }
            }
        }

        if (showAddUmkmSheet) {
            ModalBottomSheet(
                onDismissRequest = { showAddUmkmSheet = false },
                sheetState = sheetState,
                containerColor = White,
                shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
            ) {
                AddUmkmSheet(viewModel = umkmViewModel, onDismiss = { showAddUmkmSheet = false })
            }
        }
    }
}

@Composable
fun UmkmCard(umkm: Umkm, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFFF3E8)),
                contentAlignment = Alignment.Center
            ) {
                if (!umkm.foto.isNullOrEmpty()) {
                    AsyncImage(
                        model = umkm.foto,
                        contentDescription = umkm.nama,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                    )
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.ic_store_default),
                        contentDescription = "Foto UMKM",
                        modifier = Modifier.size(52.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = umkm.nama,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = DarkGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = OrangeAccent.copy(alpha = 0.1f)
                ) {
                    Text(
                        text = umkm.kategori,
                        fontSize = 11.sp,
                        color = OrangeAccent,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "📍 ${umkm.alamat}",
                    fontSize = 12.sp,
                    color = SteelBlue,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "🕐 ${umkm.jamBuka}",
                    fontSize = 11.sp,
                    color = SteelBlue.copy(alpha = 0.8f)
                )
            }

            // Chevron
            Text("›", fontSize = 24.sp, color = WarmGray, modifier = Modifier.padding(start = 4.dp))
        }
    }
}