package com.macvan.hanzipad.ui.library

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.macvan.hanzipad.model.CalligraphyFont
import com.macvan.hanzipad.model.GridStyle
import com.macvan.hanzipad.model.Notebook
import com.macvan.hanzipad.model.NotebookPalette
import com.macvan.hanzipad.model.PageDocument
import com.macvan.hanzipad.model.PaperTheme
import com.macvan.hanzipad.util.FontRegistry
import com.macvan.hanzipad.util.PageExporter
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotebookLibraryScreen(
    notebooks: List<Notebook>,
    onOpenNotebook: (Notebook) -> Unit,
    onCreateNotebook: (Notebook) -> Unit,
    onUpdateNotebook: (Notebook) -> Unit,
    onDuplicateNotebook: (Notebook) -> Unit,
    onDeleteNotebook: (Notebook) -> Unit
) {
    val context = LocalContext.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Tất cả") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingNotebook by remember { mutableStateOf<Notebook?>(null) }
    var deletingNotebook by remember { mutableStateOf<Notebook?>(null) }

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
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "墨",
                                    color = Color.White,
                                    fontFamily = FontRegistry.getComposeFontFamily(
                                        context,
                                        CalligraphyFont.MASHANZHENG_BRUSH.id
                                    ),
                                    fontSize = 22.sp
                                )
                            }
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Mặc Vận · 墨韵",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Vở luyện viết chữ Hán & Thư pháp trên ô 米字格",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                icon = { Icon(Icons.Default.Add, contentDescription = null) },
                text = { Text("Tạo vở mới") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            // Search & Filter Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Tìm tên vở hoặc chữ Hán bên trong...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Xóa tìm kiếm")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(10.dp))

            // Category Filter Chips
            val filters = listOf("Tất cả", "Đã ghim") + NotebookPalette.categories
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                filters.forEach { cat ->
                    FilterChip(
                        selected = selectedFilter == cat,
                        onClick = { selectedFilter = cat },
                        label = { Text(cat) }
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            if (filteredNotebooks.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Chưa có vở nào phù hợp",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Button(onClick = { showCreateDialog = true }) {
                            Icon(Icons.Default.Add, null)
                            Spacer(Modifier.width(6.dp))
                            Text("Tạo vở luyện chữ đầu tiên")
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 215.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    contentPadding = PaddingValues(bottom = 84.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(filteredNotebooks, key = { it.id }) { nb ->
                        NotebookCoverCard(
                            notebook = nb,
                            onOpen = { onOpenNotebook(nb) },
                            onEdit = { editingNotebook = nb },
                            onTogglePin = {
                                onUpdateNotebook(nb.copy(isPinned = !nb.isPinned))
                            },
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
    var menuExpanded by remember { mutableStateOf(false) }
    val dateFmt = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }
    val coverColor = Color(notebook.coverColorArgb)
    val font = CalligraphyFont.fromId(notebook.defaultFontId)

    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(14.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column {
            // Traditional Chinese thread-bound book cover
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(175.dp)
                    .background(coverColor)
            ) {
                // Left stitched spine
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(22.dp)
                        .background(Color.Black.copy(alpha = 0.22f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxHeight()
                            .padding(vertical = 18.dp),
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        repeat(4) {
                            Box(
                                modifier = Modifier
                                    .width(12.dp)
                                    .height(2.dp)
                                    .background(Color(0xFFEBDDC5).copy(alpha = 0.75f))
                            )
                        }
                    }
                }

                // Traditional Cream Paper Title Label Cartouche
                Surface(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(start = 28.dp, end = 16.dp)
                        .fillMaxWidth()
                        .height(106.dp),
                    shape = RoundedCornerShape(4.dp),
                    color = Color(0xFFFAF4E6),
                    border = BorderStroke(1.5.dp, Color(0xFF8C2D2D).copy(alpha = 0.55f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(10.dp),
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
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${notebook.defaultGridStyle.chineseLabel} · ${font.chineseName}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF8C2D2D)
                        )
                    }
                }

                // Pin badge top-left
                if (notebook.isPinned) {
                    Surface(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 28.dp, top = 8.dp),
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.35f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Default.PushPin,
                                contentDescription = "Đã ghim",
                                tint = Color.White,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.width(3.dp))
                            Text("Ghim", color = Color.White, fontSize = 10.sp)
                        }
                    }
                }

                // Context Menu top-right
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                ) {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Tùy chọn", tint = Color.White)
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

            // Metadata footer
            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = notebook.category,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "${notebook.pages.size} trang",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Medium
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
