package com.macvan.hanzipad.ui.editor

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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.automirrored.filled.ViewSidebar
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.FormatBold
import androidx.compose.material.icons.filled.FormatItalic
import androidx.compose.material.icons.filled.FormatUnderlined
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.macvan.hanzipad.model.BrushType
import com.macvan.hanzipad.model.CalligraphyFont
import com.macvan.hanzipad.model.EditorMode
import com.macvan.hanzipad.model.GridStyle
import com.macvan.hanzipad.model.Notebook
import com.macvan.hanzipad.model.NotebookPalette
import com.macvan.hanzipad.model.PageDocument
import com.macvan.hanzipad.model.PaperTheme
import com.macvan.hanzipad.model.TextAlignMode
import com.macvan.hanzipad.ui.canvas.CalligraphyPageView
import com.macvan.hanzipad.ui.theme.LocalCulturalPalette
import com.macvan.hanzipad.util.FontRegistry
import com.macvan.hanzipad.util.PageExporter
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotebookEditorScreen(
    notebook: Notebook,
    onNotebookChanged: (Notebook) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val config = LocalConfiguration.current
    val isWideScreen = config.screenWidthDp >= 720

    var currentPageIndex by remember(notebook.id) { mutableIntStateOf(0) }
    val safePageIndex = currentPageIndex.coerceIn(0, (notebook.pages.size - 1).coerceAtLeast(0))
    val currentPage = notebook.pages[safePageIndex]

    var editorMode by remember { mutableStateOf(EditorMode.HANDWRITE) }
    var brushType by remember { mutableStateOf(BrushType.CALLIGRAPHY_BRUSH) }
    var brushColorArgb by remember { mutableStateOf(currentPage.paperTheme.defaultInkArgb) }
    var brushWidthRatio by remember { mutableFloatStateOf(0.015f) }
    var stylusOnlyMode by remember { mutableStateOf(false) }

    var showPageSidebar by remember { mutableStateOf(isWideScreen) }
    var zoomFactor by remember { mutableFloatStateOf(1.0f) }

    // Undo / Redo stacks scoped per current page
    val undoStack = remember(notebook.id, safePageIndex) { mutableStateListOf<PageDocument>() }
    val redoStack = remember(notebook.id, safePageIndex) { mutableStateListOf<PageDocument>() }

    fun updateCurrentPage(recordUndo: Boolean = true, transform: (PageDocument) -> PageDocument) {
        val oldPage = notebook.pages[safePageIndex]
        val newPage = transform(oldPage)
        if (newPage == oldPage) return
        if (recordUndo) {
            undoStack.add(oldPage)
            if (undoStack.size > 40) undoStack.removeAt(0)
            redoStack.clear()
        }
        val updatedPages = notebook.pages.toMutableList().apply {
            this[safePageIndex] = newPage
        }
        onNotebookChanged(
            notebook.copy(
                pages = updatedPages,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    fun performUndo() {
        if (undoStack.isEmpty()) return
        val previous = undoStack.removeAt(undoStack.lastIndex)
        redoStack.add(currentPage)
        val updatedPages = notebook.pages.toMutableList().apply {
            this[safePageIndex] = previous
        }
        onNotebookChanged(notebook.copy(pages = updatedPages, updatedAt = System.currentTimeMillis()))
    }

    fun performRedo() {
        if (redoStack.isEmpty()) return
        val next = redoStack.removeAt(redoStack.lastIndex)
        undoStack.add(currentPage)
        val updatedPages = notebook.pages.toMutableList().apply {
            this[safePageIndex] = next
        }
        onNotebookChanged(notebook.copy(pages = updatedPages, updatedAt = System.currentTimeMillis()))
    }

    fun addNewPage() {
        val newPage = PageDocument(
            title = "Trang ${notebook.pages.size + 1}",
            fontId = currentPage.fontId,
            gridStyle = currentPage.gridStyle,
            paperTheme = currentPage.paperTheme,
            columns = currentPage.columns,
            rows = currentPage.rows,
            textColorArgb = currentPage.paperTheme.defaultInkArgb
        )
        val updatedPages = notebook.pages + newPage
        onNotebookChanged(notebook.copy(pages = updatedPages, updatedAt = System.currentTimeMillis()))
        currentPageIndex = updatedPages.lastIndex
    }

    fun duplicatePage(index: Int) {
        val src = notebook.pages[index]
        val copy = src.copy(
            id = UUID.randomUUID().toString(),
            title = if (src.title.isBlank()) "Bản sao" else "${src.title} (bản sao)"
        )
        val updatedPages = notebook.pages.toMutableList().apply {
            add(index + 1, copy)
        }
        onNotebookChanged(notebook.copy(pages = updatedPages, updatedAt = System.currentTimeMillis()))
        currentPageIndex = index + 1
    }

    fun deletePage(index: Int) {
        if (notebook.pages.size <= 1) {
            Toast.makeText(context, "Vở cần có ít nhất 1 trang", Toast.LENGTH_SHORT).show()
            return
        }
        val updatedPages = notebook.pages.toMutableList().apply { removeAt(index) }
        onNotebookChanged(notebook.copy(pages = updatedPages, updatedAt = System.currentTimeMillis()))
        currentPageIndex = index.coerceAtMost(updatedPages.lastIndex)
    }

    var showExportMenu by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Quay lại")
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f, fill = false)) {
                                Text(
                                    text = notebook.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Trang ${safePageIndex + 1} / ${notebook.pages.size} · ${currentPage.gridStyle.chineseLabel} · ${CalligraphyFont.fromId(currentPage.fontId).chineseName}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    },
                    actions = {
                        // Mode Switcher Pills
                        ModePill(
                            selected = editorMode == EditorMode.HANDWRITE,
                            icon = Icons.Default.Draw,
                            label = "Viết",
                            onClick = { editorMode = EditorMode.HANDWRITE }
                        )
                        Spacer(Modifier.width(4.dp))
                        ModePill(
                            selected = editorMode == EditorMode.TYPE,
                            icon = Icons.Default.Keyboard,
                            label = "Gõ chữ",
                            onClick = { editorMode = EditorMode.TYPE }
                        )
                        Spacer(Modifier.width(4.dp))
                        ModePill(
                            selected = editorMode == EditorMode.ERASE,
                            icon = Icons.Default.AutoFixHigh,
                            label = "Tẩy",
                            onClick = { editorMode = EditorMode.ERASE }
                        )

                        Spacer(Modifier.width(8.dp))
                        IconButton(onClick = { performUndo() }, enabled = undoStack.isNotEmpty()) {
                            Icon(Icons.AutoMirrored.Filled.Undo, contentDescription = "Hoàn tác")
                        }
                        IconButton(onClick = { performRedo() }, enabled = redoStack.isNotEmpty()) {
                            Icon(Icons.AutoMirrored.Filled.Redo, contentDescription = "Làm lại")
                        }
                        IconButton(onClick = { showPageSidebar = !showPageSidebar }) {
                            Icon(
                                Icons.AutoMirrored.Filled.ViewSidebar,
                                contentDescription = "Danh sách trang",
                                tint = if (showPageSidebar) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box {
                            IconButton(onClick = { showExportMenu = true }) {
                                Icon(Icons.Default.Share, contentDescription = "Xuất tệp")
                            }
                            DropdownMenu(
                                expanded = showExportMenu,
                                onDismissRequest = { showExportMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Xuất trang hiện tại (PNG)") },
                                    leadingIcon = { Icon(Icons.Default.Share, null) },
                                    onClick = {
                                        showExportMenu = false
                                        runCatching {
                                            val file = PageExporter.exportPageAsPng(
                                                context,
                                                notebook.title,
                                                currentPage,
                                                safePageIndex,
                                                notebook.pages.size
                                            )
                                            PageExporter.shareFile(context, file, "image/png")
                                        }.onFailure {
                                            Toast.makeText(context, "Lỗi xuất PNG: ${it.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Xuất toàn bộ vở (PDF)") },
                                    leadingIcon = { Icon(Icons.Default.PictureAsPdf, null) },
                                    onClick = {
                                        showExportMenu = false
                                        runCatching {
                                            val file = PageExporter.exportNotebookAsPdf(context, notebook)
                                            PageExporter.shareFile(context, file, "application/pdf")
                                        }.onFailure {
                                            Toast.makeText(context, "Lỗi xuất PDF: ${it.message}", Toast.LENGTH_SHORT).show()
                                        }
                                    }
                                )
                            }
                        }
                    }
                )

                // Word + Calligraphy Ribbon Bar
                WordAndCalligraphyRibbon(
                    editorMode = editorMode,
                    page = currentPage,
                    brushType = brushType,
                    brushColorArgb = brushColorArgb,
                    brushWidthRatio = brushWidthRatio,
                    stylusOnlyMode = stylusOnlyMode,
                    onBrushTypeChange = { brushType = it },
                    onBrushColorChange = { brushColorArgb = it },
                    onBrushWidthChange = { brushWidthRatio = it },
                    onStylusOnlyToggle = { stylusOnlyMode = !stylusOnlyMode },
                    onClearStrokes = {
                        updateCurrentPage { it.copy(strokes = emptyList()) }
                    },
                    onUpdatePage = { transform -> updateCurrentPage(transform = transform) }
                )
                HorizontalDivider(color = LocalCulturalPalette.current.goldHairline)
            }
        }
    ) { innerPadding ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(LocalCulturalPalette.current.deskBackground)
        ) {
            // Left Page Navigation Sidebar (like Word Navigation Pane / GoodNotes)
            if (showPageSidebar) {
                PageSidebar(
                    pages = notebook.pages,
                    selectedIndex = safePageIndex,
                    onSelectPage = { currentPageIndex = it },
                    onAddPage = { addNewPage() },
                    onDuplicatePage = { duplicatePage(it) },
                    onDeletePage = { deletePage(it) }
                )
                VerticalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
            }

            // Main Editor Canvas + Optional Word Typing Dock
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    val vScroll = rememberScrollState()
                    val hScroll = rememberScrollState()
                    val baseWidthDp = (if (isWideScreen) 640f else 390f) * zoomFactor

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(vScroll)
                            .horizontalScroll(hScroll)
                            .padding(20.dp),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Surface(
                            modifier = Modifier
                                .width(baseWidthDp.dp)
                                .aspectRatio(0.707f) // A4 sheet aspect ratio
                                .shadow(8.dp, RoundedCornerShape(4.dp)),
                            shape = RoundedCornerShape(4.dp),
                            color = Color(currentPage.paperTheme.backgroundArgb)
                        ) {
                            AndroidView(
                                modifier = Modifier.fillMaxSize(),
                                factory = { ctx ->
                                    CalligraphyPageView(ctx)
                                },
                                update = { view ->
                                    view.page = currentPage
                                    view.pageIndex = safePageIndex
                                    view.totalPages = notebook.pages.size
                                    view.editorMode = editorMode
                                    view.brushType = brushType
                                    view.brushColorArgb = brushColorArgb
                                    view.brushWidthRatio = brushWidthRatio
                                    view.stylusOnlyMode = stylusOnlyMode
                                    view.onStrokeFinished = { stroke ->
                                        updateCurrentPage { it.copy(strokes = it.strokes + stroke) }
                                    }
                                    view.onStrokeErased = { strokeId ->
                                        updateCurrentPage { p ->
                                            p.copy(strokes = p.strokes.filterNot { it.id == strokeId })
                                        }
                                    }
                                    view.onCanvasTapInTypeMode = {
                                        // Already in TYPE mode; input dock is visible below
                                    }
                                }
                            )
                        }
                    }

                    // Floating Zoom Controls (bottom-right)
                    Surface(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(14.dp),
                        shape = RoundedCornerShape(24.dp),
                        tonalElevation = 4.dp,
                        shadowElevation = 4.dp,
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            IconButton(
                                onClick = { zoomFactor = (zoomFactor - 0.15f).coerceAtLeast(0.7f) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Default.ZoomOut, contentDescription = "Thu nhỏ", modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = "${(zoomFactor * 100).toInt()}%",
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = { zoomFactor = (zoomFactor + 0.15f).coerceAtMost(1.9f) },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(Icons.Default.ZoomIn, contentDescription = "Phóng to", modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Word-like Chinese Text Input Dock (active when in TYPE mode)
                if (editorMode == EditorMode.TYPE) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                    WordTypingDock(
                        page = currentPage,
                        onTitleChange = { newTitle ->
                            updateCurrentPage(recordUndo = false) { it.copy(title = newTitle) }
                        },
                        onTextChange = { newText ->
                            updateCurrentPage(recordUndo = false) { it.copy(text = newText) }
                        },
                        onClearText = {
                            updateCurrentPage(recordUndo = true) { it.copy(text = "") }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ModePill(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Icon(icon, contentDescription = label, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(5.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun WordAndCalligraphyRibbon(
    editorMode: EditorMode,
    page: PageDocument,
    brushType: BrushType,
    brushColorArgb: Long,
    brushWidthRatio: Float,
    stylusOnlyMode: Boolean,
    onBrushTypeChange: (BrushType) -> Unit,
    onBrushColorChange: (Long) -> Unit,
    onBrushWidthChange: (Float) -> Unit,
    onStylusOnlyToggle: () -> Unit,
    onClearStrokes: () -> Unit,
    onUpdatePage: ((PageDocument) -> PageDocument) -> Unit
) {
    val context = LocalContext.current
    var showFontMenu by remember { mutableStateOf(false) }
    var showGridMenu by remember { mutableStateOf(false) }
    var showPaperMenu by remember { mutableStateOf(false) }
    var showTemplateMenu by remember { mutableStateOf(false) }
    var showSizeMenu by remember { mutableStateOf(false) }

    val selectedFont = CalligraphyFont.fromId(page.fontId)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface)
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // 1. Traditional Chinese Calligraphy Font Picker (always visible!)
        Box {
            OutlinedButton(
                onClick = { showFontMenu = true },
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "${selectedFont.chineseName} · ${selectedFont.displayName.substringBefore(" (")}",
                    fontFamily = FontRegistry.getComposeFontFamily(context, selectedFont.id),
                    fontSize = 14.sp
                )
            }
            DropdownMenu(
                expanded = showFontMenu,
                onDismissRequest = { showFontMenu = false }
            ) {
                CalligraphyFont.entries.forEach { font ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    text = "${font.samplePreview}  (${font.chineseName})",
                                    fontFamily = FontRegistry.getComposeFontFamily(context, font.id),
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = font.displayName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        onClick = {
                            showFontMenu = false
                            onUpdatePage { it.copy(fontId = font.id) }
                        }
                    )
                }
            }
        }

        if (editorMode == EditorMode.TYPE) {
            // Word-style Formatting Controls: B, I, U
            FormatToggleIcon(
                selected = page.isBold,
                icon = Icons.Default.FormatBold,
                desc = "In đậm",
                onClick = { onUpdatePage { it.copy(isBold = !it.isBold) } }
            )
            FormatToggleIcon(
                selected = page.isItalic,
                icon = Icons.Default.FormatItalic,
                desc = "In nghiêng",
                onClick = { onUpdatePage { it.copy(isItalic = !it.isItalic) } }
            )
            FormatToggleIcon(
                selected = page.isUnderline,
                icon = Icons.Default.FormatUnderlined,
                desc = "Gạch chân",
                onClick = { onUpdatePage { it.copy(isUnderline = !it.isUnderline) } }
            )

            // Alignment Controls
            FormatToggleIcon(
                selected = page.textAlign == TextAlignMode.LEFT,
                icon = Icons.AutoMirrored.Filled.FormatAlignLeft,
                desc = "Căn trái",
                onClick = { onUpdatePage { it.copy(textAlign = TextAlignMode.LEFT) } }
            )
            FormatToggleIcon(
                selected = page.textAlign == TextAlignMode.CENTER,
                icon = Icons.Default.FormatAlignCenter,
                desc = "Căn giữa",
                onClick = { onUpdatePage { it.copy(textAlign = TextAlignMode.CENTER) } }
            )
            FormatToggleIcon(
                selected = page.textAlign == TextAlignMode.RIGHT,
                icon = Icons.AutoMirrored.Filled.FormatAlignRight,
                desc = "Căn phải",
                onClick = { onUpdatePage { it.copy(textAlign = TextAlignMode.RIGHT) } }
            )

            // Text Opacity Presets (for tracing calligraphy / tô chữ mẫu!)
            RibbonDivider()
            Text("Chữ mẫu:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            listOf("Đậm" to 1.0f, "Tô 30%" to 0.30f, "Mờ 15%" to 0.15f).forEach { (lbl, alphaVal) ->
                FilterChip(
                    selected = kotlin.math.abs(page.textOpacity - alphaVal) < 0.06f,
                    onClick = { onUpdatePage { it.copy(textOpacity = alphaVal) } },
                    label = { Text(lbl, fontSize = 12.sp) }
                )
            }

            // Text Color Swatches
            RibbonDivider()
            NotebookPalette.inkColors.forEach { (_, argb) ->
                ColorDot(
                    colorArgb = argb,
                    selected = page.textColorArgb == argb,
                    onClick = { onUpdatePage { it.copy(textColorArgb = argb) } }
                )
            }

            // Practice Templates Button
            RibbonDivider()
            Box {
                OutlinedButton(
                    onClick = { showTemplateMenu = true },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Bài mẫu", fontSize = 12.sp)
                }
                DropdownMenu(
                    expanded = showTemplateMenu,
                    onDismissRequest = { showTemplateMenu = false }
                ) {
                    NotebookPalette.practiceTemplates.forEach { (name, content) ->
                        DropdownMenuItem(
                            text = { Text(name) },
                            onClick = {
                                showTemplateMenu = false
                                onUpdatePage { it.copy(text = content) }
                            }
                        )
                    }
                }
            }
        } else {
            // Handwriting / Brush Controls
            BrushType.entries.forEach { type ->
                FilterChip(
                    selected = brushType == type,
                    onClick = { onBrushTypeChange(type) },
                    label = { Text("${type.label}", fontSize = 12.sp) },
                    leadingIcon = if (type == BrushType.CALLIGRAPHY_BRUSH) {
                        { Icon(Icons.Default.Brush, null, modifier = Modifier.size(14.dp)) }
                    } else null
                )
            }

            RibbonDivider()
            Text("Nét:", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Slider(
                value = brushWidthRatio,
                onValueChange = onBrushWidthChange,
                valueRange = 0.005f..0.032f,
                modifier = Modifier.width(100.dp)
            )

            // Ink Color Swatches
            NotebookPalette.inkColors.forEach { (_, argb) ->
                ColorDot(
                    colorArgb = argb,
                    selected = brushColorArgb == argb,
                    onClick = { onBrushColorChange(argb) }
                )
            }

            RibbonDivider()
            FilterChip(
                selected = stylusOnlyMode,
                onClick = onStylusOnlyToggle,
                label = { Text("Chỉ bút Stylus", fontSize = 12.sp) }
            )

            IconButton(onClick = onClearStrokes) {
                Icon(
                    Icons.Default.DeleteSweep,
                    contentDescription = "Xóa toàn bộ nét viết",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }

        // Shared Grid, Cell Size, and Paper Theme Controls
        RibbonDivider()

        Box {
            OutlinedButton(
                onClick = { showGridMenu = true },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.GridOn, null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(page.gridStyle.chineseLabel, fontSize = 12.sp)
            }
            DropdownMenu(expanded = showGridMenu, onDismissRequest = { showGridMenu = false }) {
                GridStyle.entries.forEach { style ->
                    DropdownMenuItem(
                        text = { Text("${style.chineseLabel} · ${style.label}") },
                        onClick = {
                            showGridMenu = false
                            onUpdatePage { it.copy(gridStyle = style) }
                        }
                    )
                }
            }
        }

        Box {
            OutlinedButton(
                onClick = { showSizeMenu = true },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("${page.columns}×${page.rows} ô", fontSize = 12.sp)
            }
            DropdownMenu(expanded = showSizeMenu, onDismissRequest = { showSizeMenu = false }) {
                listOf(
                    "Ô lớn (6×8)" to (6 to 8),
                    "Tiêu chuẩn (8×10)" to (8 to 10),
                    "Trung bình (10×12)" to (10 to 12),
                    "Ô nhỏ (12×15)" to (12 to 15)
                ).forEach { (label, pair) ->
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            showSizeMenu = false
                            onUpdatePage { it.copy(columns = pair.first, rows = pair.second) }
                        }
                    )
                }
            }
        }

        Box {
            OutlinedButton(
                onClick = { showPaperMenu = true },
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Palette, null, modifier = Modifier.size(15.dp))
                Spacer(Modifier.width(4.dp))
                Text(page.paperTheme.label, fontSize = 12.sp)
            }
            DropdownMenu(expanded = showPaperMenu, onDismissRequest = { showPaperMenu = false }) {
                PaperTheme.entries.forEach { theme ->
                    DropdownMenuItem(
                        text = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(Color(theme.backgroundArgb))
                                        .border(1.dp, Color.Gray, CircleShape)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(theme.label)
                            }
                        },
                        onClick = {
                            showPaperMenu = false
                            onUpdatePage {
                                it.copy(
                                    paperTheme = theme,
                                    textColorArgb = theme.defaultInkArgb
                                )
                            }
                            onBrushColorChange(theme.defaultInkArgb)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun RibbonDivider() {
    Box(
        modifier = Modifier
            .height(24.dp)
            .width(1.dp)
            .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
    )
}

@Composable
private fun FormatToggleIcon(
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    desc: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(6.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        modifier = Modifier.size(34.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = desc,
                modifier = Modifier.size(18.dp),
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun ColorDot(
    colorArgb: Long,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(26.dp)
            .clip(CircleShape)
            .border(
                width = if (selected) 2.5.dp else 1.dp,
                color = if (selected) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.5f),
                shape = CircleShape
            )
            .padding(3.dp)
            .clip(CircleShape)
            .background(Color(colorArgb))
            .clickable(onClick = onClick)
    )
}

@Composable
private fun PageSidebar(
    pages: List<PageDocument>,
    selectedIndex: Int,
    onSelectPage: (Int) -> Unit,
    onAddPage: () -> Unit,
    onDuplicatePage: (Int) -> Unit,
    onDeletePage: (Int) -> Unit
) {
    Column(
        modifier = Modifier
            .width(180.dp)
            .fillMaxHeight()
            .background(MaterialTheme.colorScheme.surface)
            .padding(10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Trang (${pages.size})",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold
            )
            IconButton(onClick = onAddPage, modifier = Modifier.size(32.dp)) {
                Icon(Icons.Default.Add, contentDescription = "Thêm trang")
            }
        }
        Spacer(Modifier.height(6.dp))
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            itemsIndexed(pages, key = { _, p -> p.id }) { index, page ->
                val isSelected = index == selectedIndex
                Surface(
                    onClick = { onSelectPage(index) },
                    shape = RoundedCornerShape(10.dp),
                    color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                    )
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Trang ${index + 1}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = page.gridStyle.chineseLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (page.title.isNotBlank()) {
                            Text(
                                text = page.title,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        val charCount = page.text.count { !it.isWhitespace() }
                        Text(
                            text = "$charCount chữ · ${page.strokes.size} nét",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(
                                onClick = { onDuplicatePage(index) },
                                modifier = Modifier.size(26.dp)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Nhân bản", modifier = Modifier.size(15.dp))
                            }
                            if (pages.size > 1) {
                                IconButton(
                                    onClick = { onDeletePage(index) },
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Icon(
                                        Icons.Default.DeleteOutline,
                                        contentDescription = "Xóa trang",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WordTypingDock(
    page: PageDocument,
    onTitleChange: (String) -> Unit,
    onTextChange: (String) -> Unit,
    onClearText: () -> Unit
) {
    val capacity = page.columns * page.rows
    val charCount = page.text.count { it != '\n' && it != '\r' }

    Surface(
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 3.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = page.title,
                    onValueChange = onTitleChange,
                    label = { Text("Tiêu đề trang (Header)") },
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "$charCount / $capacity ô",
                    style = MaterialTheme.typography.labelMedium,
                    color = if (charCount > capacity) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedButton(
                    onClick = onClearText,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text("Xóa chữ", fontSize = 12.sp)
                }
            }
            OutlinedTextField(
                value = page.text,
                onValueChange = onTextChange,
                label = { Text("Gõ tiếng Trung (mỗi ký tự tự động căn vào ô ${page.gridStyle.chineseLabel}, nhấn Enter để xuống dòng)") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
