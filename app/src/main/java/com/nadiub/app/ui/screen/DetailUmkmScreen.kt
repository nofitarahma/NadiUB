package com.nadiub.app.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import com.nadiub.app.data.local.SessionManager
import com.nadiub.app.data.model.Product
import com.nadiub.app.data.model.Review
import com.nadiub.app.data.model.Service
import com.nadiub.app.data.repository.Resource
import com.nadiub.app.ui.theme.*
import com.nadiub.app.ui.viewmodel.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailUmkmScreen(
    umkmId: String,
    umkmViewModel: UmkmViewModel,
    productViewModel: ProductViewModel,
    serviceViewModel: ServiceViewModel,
    reviewViewModel: ReviewViewModel,
    sessionManager: SessionManager,
    onNavigateBack: () -> Unit
) {
    val umkmDetailState by umkmViewModel.umkmDetailState.collectAsState()
    val productListState by productViewModel.productListState.collectAsState()
    val serviceListState by serviceViewModel.serviceListState.collectAsState()
    val reviewListState by reviewViewModel.reviewListState.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Produk", "Layanan", "Ulasan")

    var showAddProductSheet by remember { mutableStateOf(false) }
    var showAddServiceSheet by remember { mutableStateOf(false) }
    var showAddReviewSheet by remember { mutableStateOf(false) }

    val productSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val serviceSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val reviewSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    LaunchedEffect(umkmId) {
        umkmViewModel.getUmkmById(umkmId)
        productViewModel.getProductsByUmkmId(umkmId)
        serviceViewModel.getServicesByUmkmId(umkmId)
        reviewViewModel.getReviewsByUmkmId(umkmId)
    }

    Scaffold(
        containerColor = Color(0xFFFFF8F3)
    ) { paddingValues ->

        when (val detailState = umkmDetailState) {
            is Resource.Loading, null -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = OrangeAccent)
                }
            }
            is Resource.Error -> {
                Box(Modifier.fillMaxSize().padding(paddingValues), contentAlignment = Alignment.Center) {
                    Text(detailState.message, color = SteelBlue)
                }
            }
            is Resource.Success -> {
                val umkm = detailState.data
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(paddingValues),
                    contentPadding = PaddingValues(bottom = 32.dp)
                ) {
                    // Hero image
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(220.dp)
                        ) {
                            if (!umkm.foto.isNullOrEmpty()) {
                                AsyncImage(
                                    model = umkm.foto,
                                    contentDescription = umkm.nama,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(
                                    modifier = Modifier.fillMaxSize().background(Color(0xFFFFF3E8)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.drawable.ic_store_default),
                                        contentDescription = null,
                                        modifier = Modifier.size(100.dp)
                                    )
                                }
                            }
                            // Back button overlay
                            Box(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(White.copy(alpha = 0.9f))
                                    .align(Alignment.TopStart),
                                contentAlignment = Alignment.Center
                            ) {
                                IconButton(onClick = onNavigateBack) {
                                    Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = DarkGray)
                                }
                            }
                        }
                    }

                    // Info card
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp)
                                .offset(y = (-16).dp),
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(20.dp)) {
                                Text(umkm.nama, fontWeight = FontWeight.ExtraBold, fontSize = 20.sp, color = DarkGray)
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(shape = RoundedCornerShape(8.dp), color = OrangeAccent.copy(alpha = 0.1f)) {
                                    Text(
                                        umkm.kategori,
                                        fontSize = 12.sp,
                                        color = OrangeAccent,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("📍", fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(umkm.alamat, fontSize = 13.sp, color = SteelBlue)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🕐", fontSize = 14.sp)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(umkm.jamBuka, fontSize = 13.sp, color = SteelBlue)
                                }
                            }
                        }
                    }

                    // Tab row
                    item {
                        TabRow(
                            selectedTabIndex = selectedTab,
                            containerColor = White,
                            contentColor = OrangeAccent,
                            indicator = { tabPositions ->
                                TabRowDefaults.Indicator(
                                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                                    color = OrangeAccent,
                                    height = 3.dp
                                )
                            },
                            modifier = Modifier.padding(horizontal = 16.dp).clip(RoundedCornerShape(12.dp))
                        ) {
                            tabs.forEachIndexed { index, title ->
                                Tab(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    text = {
                                        Text(
                                            title,
                                            fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Normal,
                                            color = if (selectedTab == index) OrangeAccent else SteelBlue,
                                            fontSize = 14.sp
                                        )
                                    }
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Add button
                    item {
                        val (label, onClick) = when (selectedTab) {
                            0 -> Pair("+ Tambah Produk") { showAddProductSheet = true }
                            1 -> Pair("+ Tambah Layanan") { showAddServiceSheet = true }
                            else -> Pair("+ Tambah Ulasan") { showAddReviewSheet = true }
                        }
                        Button(
                            onClick = onClick,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = OrangeAccent, contentColor = White),
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp).height(46.dp)
                        ) {
                            Text(label, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Tab content
                    when (selectedTab) {
                        0 -> when (val state = productListState) {
                            is Resource.Loading -> item { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = OrangeAccent) } }
                            is Resource.Error -> item { Text(state.message, color = SteelBlue, modifier = Modifier.padding(16.dp)) }
                            is Resource.Success -> if (state.data.isEmpty()) {
                                item { EmptyState("Belum ada produk") }
                            } else {
                                items(state.data) { ProductItem(it) }
                            }
                        }
                        1 -> when (val state = serviceListState) {
                            is Resource.Loading -> item { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = OrangeAccent) } }
                            is Resource.Error -> item { Text(state.message, color = SteelBlue, modifier = Modifier.padding(16.dp)) }
                            is Resource.Success -> if (state.data.isEmpty()) {
                                item { EmptyState("Belum ada layanan") }
                            } else {
                                items(state.data) { ServiceItem(it) }
                            }
                        }
                        2 -> when (val state = reviewListState) {
                            is Resource.Loading -> item { Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = OrangeAccent) } }
                            is Resource.Error -> item { Text(state.message, color = SteelBlue, modifier = Modifier.padding(16.dp)) }
                            is Resource.Success -> if (state.data.isEmpty()) {
                                item { EmptyState("Belum ada ulasan") }
                            } else {
                                items(state.data) { ReviewItem(it) }
                            }
                        }
                    }
                }
            }
        }

        // Bottom sheets
        if (showAddProductSheet) {
            ModalBottomSheet(onDismissRequest = { showAddProductSheet = false }, sheetState = productSheetState, containerColor = White, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)) {
                AddProductSheet(umkmId = umkmId, viewModel = productViewModel, onDismiss = { showAddProductSheet = false })
            }
        }
        if (showAddServiceSheet) {
            ModalBottomSheet(onDismissRequest = { showAddServiceSheet = false }, sheetState = serviceSheetState, containerColor = White, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)) {
                AddServiceSheet(umkmId = umkmId, viewModel = serviceViewModel, onDismiss = { showAddServiceSheet = false })
            }
        }
        if (showAddReviewSheet) {
            ModalBottomSheet(onDismissRequest = { showAddReviewSheet = false }, sheetState = reviewSheetState, containerColor = White, shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)) {
                AddReviewSheet(umkmId = umkmId, userId = sessionManager.getUserId() ?: "", viewModel = reviewViewModel, onDismiss = { showAddReviewSheet = false })
            }
        }
    }
}

@Composable
fun EmptyState(message: String) {
    Box(modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("🏪", fontSize = 40.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(message, color = SteelBlue, fontSize = 14.sp)
        }
    }
}

@Composable
fun ProductItem(product: Product) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(60.dp).clip(RoundedCornerShape(12.dp)).background(Color(0xFFFFF3E8)),
                contentAlignment = Alignment.Center
            ) {
                if (!product.foto.isNullOrEmpty()) {
                    AsyncImage(model = product.foto, contentDescription = product.nama, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                } else {
                    Text(product.nama.take(1).uppercase(), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = OrangeAccent)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(product.nama, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = DarkGray)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Rp ${"%,d".format(product.harga)}", fontSize = 13.sp, color = OrangeAccent, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun ServiceItem(service: Service) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Box(
                modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(OrangeAccent.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text("⚙️", fontSize = 18.sp)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(service.nama, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = DarkGray)
                Spacer(modifier = Modifier.height(3.dp))
                Text(service.deskripsi, fontSize = 12.sp, color = SteelBlue)
            }
        }
    }
}

@Composable
fun ReviewItem(review: Review) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(OrangeAccent.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("👤", fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row {
                        repeat(5) { index ->
                            Icon(
                                Icons.Default.Star,
                                contentDescription = null,
                                tint = if (index < review.rating) OrangeAccent else WarmGray,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(review.komentar, fontSize = 13.sp, color = DarkGray)
        }
    }
}