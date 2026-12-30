package com.macvan.hanzipad.ui.library

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.macvan.hanzipad.R
import com.macvan.hanzipad.model.CalligraphyFont
import com.macvan.hanzipad.model.GridStyle
import com.macvan.hanzipad.model.Notebook
import com.macvan.hanzipad.model.NotebookPalette
import com.macvan.hanzipad.model.PageDocument
import com.macvan.hanzipad.model.PaperTheme
import com.macvan.hanzipad.ui.components.BambooMoonArtwork
import com.macvan.hanzipad.ui.components.CornerOrnamentOverlay
import com.macvan.hanzipad.ui.components.ScholarSealBadge
import com.macvan.hanzipad.ui.theme.LocalCulturalPalette
import com.macvan.hanzipad.util.FontRegistry
import com.macvan.hanzipad.util.PageExporter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private data class DailyCalligraphyQuote(
    val chinese: String,
    val practiceLines: String,
    val source: String,
    val meaningVi: String,
    val font: CalligraphyFont
)

private val dailyQuotes = listOf(
    DailyCalligraphyQuote(
        chinese = "宁静致远，淡泊明志。",
        practiceLines = "宁静致远\n淡泊明志\n厚德载物\n上善若水",
        source = "Gia Cát Lượng · 《Giới Tử Thư》",
        meaningVi = "Tâm tĩnh lặng mới đi được xa, sống thanh đạm mới tỏ rõ chí hướng.",
        font = CalligraphyFont.WENKAI_KAITI
    ),
    DailyCalligraphyQuote(
        chinese = "行到水穷处，坐看云起时。",
        practiceLines = "行到水穷处\n坐看云起时\n终南别业\n王维诗选",
        source = "Vương Duy · 《Chung Nam Biệt Nghiệp》",
        meaningVi = "Đi đến nơi đầu nguồn nước cạn, ngồi ngắm lúc mây trắng bồng bềnh dâng lên.",
        font = CalligraphyFont.ZHIMANGXING_XINGSHU
    ),
    DailyCalligraphyQuote(
        chinese = "清风两袖朝天去，明月一轮照我心。",
        practiceLines = "清风明月\n高山流水\n兰亭雅集\n惠风和畅",
        source = "Thư Pháp Cổ Đề · 宋韵清风",
        meaningVi = "Gió mát trăng thanh, giữ trọn cốt cách thanh cao trong từng nét bút.",
        font = CalligraphyFont.MASHANZHENG_BRUSH
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotebookLibraryScreen(
    notebooks: List<Notebook>,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onOpenNotebook: (Notebook) -> Unit,
    onCreateNotebook: (Notebook) -> Unit,
    onUpdateNotebook: (Notebook) -> Unit,
    onDuplicateNotebook: (Notebook) -> Unit,
    onDeleteNotebook: (Notebook) -> Unit
) {
    val context = LocalContext.current
    val cultural = LocalCulturalPalette.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Tất cả") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingNotebook by remember { mutableStateOf<Notebook?>(null) }
    var deletingNotebook by remember { mutableStateOf<Notebook?>(null) }
    var quoteIndex by remember { mutableIntStateOf(0) }

    val currentQuote = dailyQuotes[quoteIndex % dailyQuotes.size]

    val filteredNotebooks = remember(notebooks, searchQuery, selectedFilter) {
        notebooks
            .filter { nb ->
                val matchesFilter = when (selectedFilter) {
                    "Tất cả" -> true
                    "Đã ghim" -> nb.isPinned
                    else -> nb.category == selectedFilter
                }
                val q = searchQuery.trim()
                val matchesQuery = q.isEmpty() ||
                    nb.title.contains(q, ignoreCase = true) ||
                    nb.category.contains(q, ignoreCase = true) ||
                    nb.pages.any { it.text.contains(q, ignoreCase = true) || it.title.contains(q, ignoreCase = true) }
                matchesFilter && matchesQuery
            }
            .sortedWith(
                compareByDescending<Notebook> { it.isPinned }
                    .thenByDescending { it.updatedAt }
            )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_macvan_logo),
                                contentDescription = "Mặc Vận Logo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .border(1.dp, cultural.goldAccent.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                            )
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Mặc Vận · 墨韵",
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    ScholarSealBadge(char = "韵", size = 20.dp)
                                }
                                Text(
                                    text = "Thư phòng luyện chữ Hán & Thư pháp trên ô 米字格",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    actions = {
                        // Cultural Theme Toggle: 玄墨 (Dark Inkstone) vs 宣纸 (Light Xuan Paper)
                        Surface(
                            onClick = onToggleTheme,
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, cultural.goldHairline),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "Đổi giao diện",
                                    tint = cultural.goldAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isDarkTheme) "宣纸 Sáng" else "玄墨 Tối",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                )
                HorizontalDivider(color = cultural.goldHairline)
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Tạo vở mới · 新建字帖", fontWeight = FontWeight.SemiBold) },
                containerColor = cultural.sealRed,
                contentColor = Color(0xFFFAF4E6)
            )
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 225.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = innerPadding.calculateTopPadding() + 16.dp,
                bottom = 96.dp
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Daily Calligraphy Hero Card (每日一帖 · Song-Dynasty Scholar Banner)
            item(span = { GridItemSpan(maxLineSpan) }) {
                DailyCalligraphyBanner(
                    quote = currentQuote,
                    onNextQuote = { quoteIndex = (quoteIndex + 1) % dailyQuotes.size },
                    onPracticeNow = {
                        val now = System.currentTimeMillis()
                        val quickBook = Notebook(
                            id = UUID.randomUUID().toString(),
                            title = "Luyện帖 · ${currentQuote.chinese.take(6)}",
                            category = "Luyện chữ",
                            coverColorArgb = 0xFF2F5D50,
                            defaultFontId = currentQuote.font.id,
                            defaultGridStyle = GridStyle.MI_ZI_GE,
                            defaultPaperTheme = PaperTheme.XUAN_WARM,
                            createdAt = now,
                            updatedAt = now,
                            pages = listOf(
                                PageDocument(
                                    title = currentQuote.source,
                                    text = currentQuote.practiceLines,
                                    fontId = currentQuote.font.id,
                                    textOpacity = 0.30f,
                                    columns = 8,
                                    rows = 10,
                                    gridStyle = GridStyle.MI_ZI_GE,
                                    paperTheme = PaperTheme.XUAN_WARM
                                )
                            )
                        )
                        onCreateNotebook(quickBook)
                    }
                )
            }

            // 2. Search & Classical Category Tabs
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Tìm kiếm vở luyện chữ hoặc chữ Hán bên trong...") },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = cultural.goldAccent)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = "Xóa tìm kiếm")
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    val filters = listOf(
                        "Tất cả" to "全部",
                        "Đã ghim" to "置顶",
                        "Luyện chữ" to "临帖",
                        "Từ vựng" to "词汇",
                        "Thơ văn" to "诗词",
                        "Ghi chép" to "笔记"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        filters.forEach { (viLabel, zhLabel) ->
                            val isSelected = selectedFilter == viLabel
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { selectedFilter = viLabel }
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = "$viLabel · $zhLabel",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) cultural.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .width(if (isSelected) 42.dp else 0.dp)
                                        .height(2.5.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(Color.Transparent, cultural.goldAccent, Color.Transparent)
                                            )
                                        )
                                )
                            }
                        }
                    }
                }
            }

            // 3. Notebook Shelf Cards
            if (filteredNotebooks.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, cultural.goldHairline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(36.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "Chưa có cuốn vở nào trong mục này",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(12.dp))
                            Button(
                                onClick = { showCreateDialog = true },
                                colors = ButtonDefaults.buttonColors(containerColor = cultural.sealRed)
                            ) {
                                Icon(Icons.Default.Add, null)
                                Spacer(Modifier.width(6.dp))
                                Text("Tạo vở luyện chữ mới", color = Color(0xFFFAF4E6))
                            }
                        }
                    }
                }
            } else {
                items(filteredNotebooks, key = { it.id }) { nb ->
                    NotebookCoverCard(
                        notebook = nb,
                        onOpen = { onOpenNotebook(nb) },
                        onEdit = { editingNotebook = nb },
                        onTogglePin = { onUpdateNotebook(nb.copy(isPinned = !nb.isPinned)) },
                        onDuplicate = { onDuplicateNotebook(nb) },
                        onExportPdf = {
                            runCatching {
                                val pdf = PageExporter.exportNotebookAsPdf(context, nb)
                                PageExporter.shareFile(context, pdf, "application/pdf")
                            }.onFailure {
                                Toast.makeText(context, "Lỗi xuất PDF: ${it.message}", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onDelete = { deletingNotebook = nb }
                    )
                }
            }
        }
    }

    if (showCreateDialog) {
        NotebookFormDialog(
            initial = null,
            onDismiss = { showCreateDialog = false },
            onConfirm = { created ->
                showCreateDialog = false
                onCreateNotebook(created)
            }
        )
    }

    editingNotebook?.let { target ->
        NotebookFormDialog(
            initial = target,
            onDismiss = { editingNotebook = null },
            onConfirm = { updated ->
                editingNotebook = null
                onUpdateNotebook(updated)
            }
        )
    }

    deletingNotebook?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingNotebook = null },
            title = { Text("Xóa vở \"${target.title}\"?") },
            text = { Text("Toàn bộ ${target.pages.size} trang viết và chữ trong vở này sẽ bị xóa vĩnh viễn.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        deletingNotebook = null
                        onDeleteNotebook(target)
                    }
                ) {
                    Text("Xóa vở", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingNotebook = null }) {
                    Text("Hủy")
                }
            }
        )
    }
}

@Composable
private fun DailyCalligraphyBanner(
    quote: DailyCalligraphyQuote,
    onNextQuote: () -> Unit,
    onPracticeNow: () -> Unit
) {
    val context = LocalContext.current
    val cultural = LocalCulturalPalette.current

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, cultural.goldHairline),
        shadowElevation = 4.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            CornerOrnamentOverlay(modifier = Modifier.matchParentSize())

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Original Song-Dynasty Moon Window & Bamboo vector artwork
                BambooMoonArtwork(
                    modifier = Modifier.size(116.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "NHẬT KÝ THƯ PHÁP · 每日一帖",
                            style = MaterialTheme.typography.labelSmall,
                            color = cultural.goldAccent,
                            letterSpacing = 1.2.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        IconButton(
                            onClick = onNextQuote,
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                Icons.Default.Refresh,
                                contentDescription = "Đổi câu khác",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Text(
                        text = quote.chinese,
                        fontFamily = FontRegistry.getComposeFontFamily(context, quote.font.id),
                        fontSize = 26.sp,
                        lineHeight = 34.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "${quote.source} — ${quote.meaningVi}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(4.dp))

                    OutlinedButton(
                        onClick = onPracticeNow,
                        border = BorderStroke(1.dp, cultural.goldAccent.copy(alpha = 0.7f)),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            Icons.Default.Draw,
                            contentDescription = null,
                            tint = cultural.goldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "Luyện tô câu này trên 米字格",
                            color = cultural.goldAccent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NotebookCoverCard(
    notebook: Notebook,
    onOpen: () -> Unit,
    onEdit: () -> Unit,
    onTogglePin: () -> Unit,
    onDuplicate: () -> Unit,
    onExportPdf: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val cultural = LocalCulturalPalette.current
    var menuExpanded by remember { mutableStateOf(false) }
    val dateFmt = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val coverColor = Color(notebook.coverColorArgb)
    val font = CalligraphyFont.fromId(notebook.defaultFontId)

    val sealChar = when (font) {
        CalligraphyFont.WENKAI_KAITI, CalligraphyFont.MASHANZHENG_BRUSH -> "楷"
        CalligraphyFont.ZHIMANGXING_XINGSHU, CalligraphyFont.LONGCANG_XINGKAI -> "行"
        CalligraphyFont.LIUJIAN_CAOSHU -> "草"
        CalligraphyFont.XIAOWEI_SONGTI -> "宋"
    }

    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, cultural.goldHairline),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            // Traditional Thread-Bound Book Cover (线装书)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(182.dp)
                    .background(
                        Brush.linearGradient(
                            colors = listOf(coverColor, coverColor.copy(alpha = 0.82f))
                        )
                    )
            ) {
                // Stitched book spine on the left
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(24.dp)
                        .background(Color.Black.copy(alpha = 0.28f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(vertical = 20.dp),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        repeat(4) {
                            Box(
                                modifier = Modifier
                                    .width(13.dp)
                                    .height(2.dp)
                                    .background(Color(0xFFEBDDC5).copy(alpha = 0.85f))
                            )
                        }
                    }
                }

                // Antique gold inner frame on cover
                CornerOrnamentOverlay(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(start = 24.dp),
                    color = Color(0xFFEBDDC5).copy(alpha = 0.45f)
                )

                // Traditional Xuan-paper Title Cartouche (书签)
                Surface(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(start = 32.dp, end = 18.dp)
                        .fillMaxWidth()
                        .height(108.dp),
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xFFFAF4E6),
                    border = BorderStroke(1.2.dp, Color(0xFF9E7B3E).copy(alpha = 0.7f))
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = notebook.title,
                                fontFamily = FontRegistry.getComposeFontFamily(context, font.id),
                                fontSize = 18.sp,
                                color = Color(0xFF1E1A16),
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(5.dp))
                            Text(
                                text = "${notebook.defaultGridStyle.chineseLabel} · ${font.chineseName}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFF8C2D2D)
                            )
                        }

                        // Miniature cinnabar seal stamp in lower-right of cartouche
                        ScholarSealBadge(
                            char = sealChar,
                            size = 20.dp,
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                        )
                    }
                }

                // Pin badge
                if (notebook.isPinned) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 30.dp, top = 8.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.PushPin,
                                contentDescription = "Đã ghim",
                                tint = Color(0xFFE8C882),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text("Ghim", color = Color(0xFFF5E6C8), fontSize = 10.sp)
                        }
                    }
                }

                // Context Menu
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                ) {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Tùy chọn", tint = Color(0xFFF5E6C8))
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Sửa tên & bìa") },
                            leadingIcon = { Icon(Icons.Default.Edit, null) },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(if (notebook.isPinned) "Bỏ ghim" else "Ghim lên đầu") },
                            leadingIcon = { Icon(Icons.Default.PushPin, null) },
                            onClick = {
                                menuExpanded = false
                                onTogglePin()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Nhân bản vở") },
                            leadingIcon = { Icon(Icons.Default.ContentCopy, null) },
                            onClick = {
                                menuExpanded = false
                                onDuplicate()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Xuất toàn bộ PDF") },
                            leadingIcon = { Icon(Icons.Default.PictureAsPdf, null) },
                            onClick = {
                                menuExpanded = false
                                onExportPdf()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Xóa vở", color = MaterialTheme.colorScheme.error) },
                            leadingIcon = {
                                Icon(Icons.Default.DeleteOutline, null, tint = MaterialTheme.colorScheme.error)
                            },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }

            // Metadata Footer
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(0.8.dp, cultural.goldHairline),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = notebook.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = cultural.goldAccent,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "${notebook.pages.size} trang",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Cập nhật: ${dateFmt.format(Date(notebook.updatedAt))}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun NotebookFormDialog(
    initial: Notebook?,
    onDismiss: () -> Unit,
    onConfirm: (Notebook) -> Unit
) {
    val context = LocalContext.current
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: NotebookPalette.categories.first()) }
    var coverColorArgb by remember { mutableLongStateOf(initial?.coverColorArgb ?: NotebookPalette.coverColors.first().second) }
    var fontId by remember { mutableStateOf(initial?.defaultFontId ?: CalligraphyFont.WENKAI_KAITI.id) }
    var gridStyle by remember { mutableStateOf(initial?.defaultGridStyle ?: GridStyle.MI_ZI_GE) }
    var paperTheme by remember { mutableStateOf(initial?.defaultPaperTheme ?: PaperTheme.XUAN_WARM) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initial == null) "Tạo vở luyện chữ mới" else "Chỉnh sửa thông tin vở")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Tên vở notebook") },
                    placeholder = { Text("VD: Luyện Khải Thư HSK 3") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Phân loại", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    NotebookPalette.categories.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text(cat) }
                        )
                    }
                }

                Text("Màu bìa cổ điển", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    NotebookPalette.coverColors.forEach { (_, argb) ->
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (coverColorArgb == argb) 3.dp else 1.dp,
                                    color = if (coverColorArgb == argb) MaterialTheme.colorScheme.primary else Color.Gray,
                                    shape = CircleShape
                                )
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(Color(argb))
                                .clickable { coverColorArgb = argb }
                        )
                    }
                }

                Text("Font thư pháp mặc định", style = MaterialTheme.typography.labelMedium)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    CalligraphyFont.entries.forEach { font ->
                        Surface(
                            onClick = { fontId = font.id },
                            shape = RoundedCornerShape(8.dp),
                            color = if (fontId == font.id) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            border = if (fontId == font.id) BorderStroke(1.dp, MaterialTheme.colorScheme.primary) else null
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = font.displayName,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = font.samplePreview,
                                    fontFamily = FontRegistry.getComposeFontFamily(context, font.id),
                                    fontSize = 18.sp
                                )
                            }
                        }
                    }
                }

                Text("Kiểu ô lưới", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GridStyle.entries.forEach { g ->
                        FilterChip(
                            selected = gridStyle == g,
                            onClick = { gridStyle = g },
                            label = { Text("${g.chineseLabel} (${g.label})") }
                        )
                    }
                }

                Text("Màu giấy", style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PaperTheme.entries.forEach { p ->
                        FilterChip(
                            selected = paperTheme == p,
                            onClick = { paperTheme = p },
                            label = { Text(p.label) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val finalTitle = title.trim().ifEmpty { "Vở luyện viết mới" }
                    val now = System.currentTimeMillis()
                    val result = if (initial == null) {
                        Notebook(
                            id = UUID.randomUUID().toString(),
                            title = finalTitle,
                            category = category,
                            coverColorArgb = coverColorArgb,
                            defaultFontId = fontId,
                            defaultGridStyle = gridStyle,
                            defaultPaperTheme = paperTheme,
                            createdAt = now,
                            updatedAt = now,
                            pages = listOf(
                                PageDocument(
                                    title = "Trang 1",
                                    fontId = fontId,
                                    gridStyle = gridStyle,
                                    paperTheme = paperTheme,
                                    textColorArgb = paperTheme.defaultInkArgb
                                )
                            )
                        )
                    } else {
                        initial.copy(
                            title = finalTitle,
                            category = category,
                            coverColorArgb = coverColorArgb,
                            defaultFontId = fontId,
                            defaultGridStyle = gridStyle,
                            defaultPaperTheme = paperTheme,
                            updatedAt = now
                        )
                    }
                    onConfirm(result)
                }
            ) {
                Text(if (initial == null) "Tạo vở" else "Lưu thay đổi")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Hủy")
            }
        }
    )
}
