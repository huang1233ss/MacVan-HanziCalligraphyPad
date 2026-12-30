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
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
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
import com.macvan.hanzipad.ui.i18n.LocalUiStrings
import com.macvan.hanzipad.ui.theme.LocalCulturalPalette
import com.macvan.hanzipad.util.FontRegistry
import com.macvan.hanzipad.util.PageExporter
import java.util.UUID

private data class DailyQuote(
    val chinese: String,
    val sourceZh: String,
    val practiceLines: String,
    val font: CalligraphyFont
)

private val dailyQuotes = listOf(
    DailyQuote(
        chinese = "宁静致远，淡泊明志。",
        sourceZh = "诸葛亮《诫子书》",
        practiceLines = "宁静致远\n淡泊明志\n厚德载物\n上善若水",
        font = CalligraphyFont.WENKAI_KAITI
    ),
    DailyQuote(
        chinese = "行到水穷处，坐看云起时。",
        sourceZh = "王维《终南别业》",
        practiceLines = "行到水穷处\n坐看云起时\n终南别业\n清风明月",
        font = CalligraphyFont.ZHIMANGXING_XINGSHU
    ),
    DailyQuote(
        chinese = "春眠不觉晓，处处闻啼鸟。",
        sourceZh = "孟浩然《春晓》",
        practiceLines = "春晓\n春眠不觉晓\n处处闻啼鸟\n夜来风雨声",
        font = CalligraphyFont.MASHANZHENG_BRUSH
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotebookLibraryScreen(
    notebooks: List<Notebook>,
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onToggleLang: () -> Unit,
    onOpenNotebook: (Notebook) -> Unit,
    onCreateNotebook: (Notebook) -> Unit,
    onUpdateNotebook: (Notebook) -> Unit,
    onDuplicateNotebook: (Notebook) -> Unit,
    onDeleteNotebook: (Notebook) -> Unit
) {
    val context = LocalContext.current
    val cultural = LocalCulturalPalette.current
    val str = LocalUiStrings.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedFilterKey by remember { mutableStateOf("all") }
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingNotebook by remember { mutableStateOf<Notebook?>(null) }
    var deletingNotebook by remember { mutableStateOf<Notebook?>(null) }
    var quoteIndex by remember { mutableIntStateOf(0) }

    val currentQuote = dailyQuotes[quoteIndex % dailyQuotes.size]

    val filteredNotebooks = remember(notebooks, searchQuery, selectedFilterKey) {
        notebooks
            .filter { nb ->
                val matchesFilter = when (selectedFilterKey) {
                    "all" -> true
                    "pinned" -> nb.isPinned
                    "practice" -> nb.category == "Luyện chữ" || nb.category == "临帖"
                    "poem" -> nb.category == "Thơ văn" || nb.category == "诗词"
                    "vocab" -> nb.category == "Từ vựng" || nb.category == "词汇"
                    "note" -> nb.category == "Ghi chép" || nb.category == "笔记"
                    else -> true
                }
                val q = searchQuery.trim()
                val matchesQuery = q.isEmpty() ||
                    nb.title.contains(q, ignoreCase = true) ||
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
                                contentDescription = str.brand,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(9.dp))
                                    .border(1.dp, cultural.goldAccent.copy(alpha = 0.45f), RoundedCornerShape(9.dp))
                            )
                            Spacer(Modifier.width(10.dp))
                            Text(
                                text = str.brand,
                                style = MaterialTheme.typography.titleLarge,
                                letterSpacing = 2.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    },
                    actions = {
                        // 1-tap Language Switcher (越 / 中)
                        Surface(
                            onClick = onToggleLang,
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, cultural.goldHairline)
                        ) {
                            Text(
                                text = str.langToggle,
                                style = MaterialTheme.typography.labelLarge,
                                color = cultural.goldAccent,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        // 1-tap Light/Dark Switcher (昼 / 夜)
                        Surface(
                            onClick = onToggleTheme,
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            border = BorderStroke(1.dp, cultural.goldHairline),
                            modifier = Modifier.padding(end = 12.dp)
                        ) {
                            Text(
                                text = if (isDarkTheme) str.themeToLight else str.themeToDark,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 6.dp)
                            )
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
                text = { Text(str.createNewBook) },
                containerColor = cultural.sealRed,
                contentColor = Color(0xFFFAF4E6)
            )
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 280.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = innerPadding.calculateTopPadding() + 16.dp,
                bottom = 96.dp
            ),
            modifier = Modifier.fillMaxSize()
        ) {
            // 1. Minimal Search Pill & Category Tabs
            item(span = { GridItemSpan(maxLineSpan) }) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(str.searchPlaceholder) },
                        leadingIcon = {
                            Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Default.Close, contentDescription = null)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    val tabs = listOf(
                        "all" to str.tabAll,
                        "pinned" to str.tabPinned,
                        "practice" to str.tabPractice,
                        "poem" to str.tabPoem,
                        "vocab" to str.tabVocab,
                        "note" to str.tabNote
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        tabs.forEach { (key, label) ->
                            val isSelected = selectedFilterKey == key
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .clickable { selectedFilterKey = key }
                                    .padding(vertical = 4.dp)
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                    color = if (isSelected) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.height(5.dp))
                                Box(
                                    modifier = Modifier
                                        .width(if (isSelected) 22.dp else 0.dp)
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(99.dp))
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

            // 2. Serene Centered Daily Calligraphy Card (每日一帖)
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, cultural.goldHairline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 26.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        BambooMoonArtwork(modifier = Modifier.size(110.dp))
                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = str.heroCaption,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            letterSpacing = 1.6.sp
                        )
                        Spacer(Modifier.height(10.dp))
                        Text(
                            text = currentQuote.chinese,
                            fontFamily = FontRegistry.getComposeFontFamily(context, currentQuote.font.id),
                            fontSize = 28.sp,
                            lineHeight = 38.sp,
                            textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = currentQuote.sourceZh,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(18.dp))
                        HorizontalDivider(color = cultural.goldHairline)
                        Spacer(Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { quoteIndex = (quoteIndex + 1) % dailyQuotes.size }) {
                                Icon(
                                    Icons.Default.Refresh,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            OutlinedButton(
                                onClick = {
                                    val now = System.currentTimeMillis()
                                    val quickBook = Notebook(
                                        id = UUID.randomUUID().toString(),
                                        title = currentQuote.chinese.take(6),
                                        category = "Luyện chữ",
                                        coverColorArgb = 0xFF2F5D50,
                                        defaultFontId = currentQuote.font.id,
                                        defaultGridStyle = GridStyle.MI_ZI_GE,
                                        defaultPaperTheme = PaperTheme.XUAN_WARM,
                                        createdAt = now,
                                        updatedAt = now,
                                        pages = listOf(
                                            PageDocument(
                                                title = currentQuote.sourceZh,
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
                                },
                                border = BorderStroke(1.dp, cultural.goldAccent.copy(alpha = 0.55f)),
                                shape = RoundedCornerShape(24.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = str.heroPracticeBtn,
                                    color = cultural.goldAccent,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }

            // 3. Shelf Heading
            item(span = { GridItemSpan(maxLineSpan) }) {
                Text(
                    text = str.shelfHeading,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(top = 4.dp, start = 4.dp)
                )
            }

            // 4. Clean Editorial Notebook Cards
            if (filteredNotebooks.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = str.emptyShelf,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredNotebooks, key = { it.id }) { nb ->
                    EditorialNotebookCard(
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
                                Toast.makeText(context, it.message, Toast.LENGTH_SHORT).show()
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
            title = { Text(str.deleteConfirmTitle) },
            text = { Text(str.deleteConfirmBody) },
            confirmButton = {
                TextButton(
                    onClick = {
                        deletingNotebook = null
                        onDeleteNotebook(target)
                    }
                ) {
                    Text(str.deleteBook, color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingNotebook = null }) {
                    Text(str.cancel)
                }
            }
        )
    }
}

@Composable
private fun EditorialNotebookCard(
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
    val str = LocalUiStrings.current
    var menuExpanded by remember { mutableStateOf(false) }

    val font = CalligraphyFont.fromId(notebook.defaultFontId)
    val sealChar = when (font) {
        CalligraphyFont.WENKAI_KAITI, CalligraphyFont.MASHANZHENG_BRUSH -> "楷"
        CalligraphyFont.ZHIMANGXING_XINGSHU, CalligraphyFont.LONGCANG_XINGKAI -> "行"
        CalligraphyFont.LIUJIAN_CAOSHU -> "草"
        CalligraphyFont.XIAOWEI_SONGTI -> "宋"
    }
    val categoryDisplay = when (notebook.category) {
        "Luyện chữ", "临帖" -> str.tabPractice
        "Thơ văn", "诗词" -> str.tabPoem
        "Từ vựng", "词汇" -> str.tabVocab
        else -> str.tabNote
    }
    val excerpt = remember(notebook.pages) {
        notebook.pages.firstOrNull()?.text?.replace("\n", "　")?.trim().orEmpty()
    }

    Card(
        onClick = onOpen,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, cultural.goldHairline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top row: Category pill + Grid label + Circular badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = categoryDisplay,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = notebook.defaultGridStyle.chineseLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Subtle circular style seal
                    Surface(
                        modifier = Modifier.size(24.dp),
                        shape = CircleShape,
                        color = cultural.sealRed.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, cultural.sealRed.copy(alpha = 0.45f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = sealChar,
                                fontSize = 12.sp,
                                color = if (cultural.isDark) Color(0xFFE07A72) else cultural.sealRed
                            )
                        }
                    }

                    Box {
                        IconButton(
                            onClick = { menuExpanded = true },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                Icons.Default.MoreVert,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(str.editBook) },
                                leadingIcon = { Icon(Icons.Default.Edit, null) },
                                onClick = { menuExpanded = false; onEdit() }
                            )
                            DropdownMenuItem(
                                text = { Text(if (notebook.isPinned) str.unpinBook else str.pinBook) },
                                leadingIcon = { Icon(Icons.Default.PushPin, null) },
                                onClick = { menuExpanded = false; onTogglePin() }
                            )
                            DropdownMenuItem(
                                text = { Text(str.duplicateBook) },
                                leadingIcon = { Icon(Icons.Default.ContentCopy, null) },
                                onClick = { menuExpanded = false; onDuplicate() }
                            )
                            DropdownMenuItem(
                                text = { Text(str.exportPdf) },
                                leadingIcon = { Icon(Icons.Default.PictureAsPdf, null) },
                                onClick = { menuExpanded = false; onExportPdf() }
                            )
                            DropdownMenuItem(
                                text = { Text(str.deleteBook, color = MaterialTheme.colorScheme.error) },
                                leadingIcon = { Icon(Icons.Default.DeleteOutline, null, tint = MaterialTheme.colorScheme.error) },
                                onClick = { menuExpanded = false; onDelete() }
                            )
                        }
                    }
                }
            }

            // Notebook Title in its calligraphy font
            Text(
                text = notebook.title,
                fontFamily = FontRegistry.getComposeFontFamily(context, font.id),
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // 2-line preview excerpt
            Text(
                text = excerpt.ifEmpty { str.emptyExcerpt },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                minLines = 2
            )

            HorizontalDivider(color = cultural.goldHairline)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${notebook.pages.size} ${str.pagesUnit} · ${font.chineseName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (notebook.isPinned) {
                    Icon(
                        Icons.Default.PushPin,
                        contentDescription = null,
                        tint = cultural.goldAccent,
                        modifier = Modifier.size(14.dp)
                    )
                }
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
    val str = LocalUiStrings.current
    var title by remember { mutableStateOf(initial?.title ?: "") }
    var category by remember { mutableStateOf(initial?.category ?: NotebookPalette.categories.first()) }
    var coverColorArgb by remember { mutableLongStateOf(initial?.coverColorArgb ?: NotebookPalette.coverColors.first().second) }
    var fontId by remember { mutableStateOf(initial?.defaultFontId ?: CalligraphyFont.WENKAI_KAITI.id) }
    var gridStyle by remember { mutableStateOf(initial?.defaultGridStyle ?: GridStyle.MI_ZI_GE) }
    var paperTheme by remember { mutableStateOf(initial?.defaultPaperTheme ?: PaperTheme.XUAN_WARM) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) str.dialogCreateTitle else str.dialogEditTitle) },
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
                    label = { Text(str.fieldName) },
                    placeholder = { Text(str.fieldNameHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(str.fieldCategory, style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val catPairs = listOf(
                        "Luyện chữ" to str.tabPractice,
                        "Thơ văn" to str.tabPoem,
                        "Từ vựng" to str.tabVocab,
                        "Ghi chép" to str.tabNote
                    )
                    catPairs.forEach { (stored, label) ->
                        FilterChip(
                            selected = category == stored,
                            onClick = { category = stored },
                            label = { Text(label) }
                        )
                    }
                }

                Text(str.fieldDefaultFont, style = MaterialTheme.typography.labelMedium)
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
                                    text = font.chineseName,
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

                Text(str.fieldGridStyle, style = MaterialTheme.typography.labelMedium)
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    GridStyle.entries.forEach { g ->
                        FilterChip(
                            selected = gridStyle == g,
                            onClick = { gridStyle = g },
                            label = { Text(g.chineseLabel) }
                        )
                    }
                }

                Text(str.fieldPaperTheme, style = MaterialTheme.typography.labelMedium)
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
                    val finalTitle = title.trim().ifEmpty { str.defaultNewBookTitle }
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
                                    title = "",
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
                Text(if (initial == null) str.create else str.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(str.cancel)
            }
        }
    )
}
