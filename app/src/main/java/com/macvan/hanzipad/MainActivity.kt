package com.macvan.hanzipad

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.macvan.hanzipad.data.NotebookRepository
import com.macvan.hanzipad.model.Notebook
import com.macvan.hanzipad.ui.editor.NotebookEditorScreen
import com.macvan.hanzipad.ui.i18n.AppLang
import com.macvan.hanzipad.ui.i18n.LocalUiStrings
import com.macvan.hanzipad.ui.i18n.ViStrings
import com.macvan.hanzipad.ui.i18n.ZhStrings
import com.macvan.hanzipad.ui.library.NotebookLibraryScreen
import com.macvan.hanzipad.ui.theme.MacVanTheme
import java.util.UUID

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var isDarkTheme by remember { mutableStateOf(true) }
            var appLang by remember { mutableStateOf(AppLang.ZH) }
            val strings = if (appLang == AppLang.ZH) ZhStrings else ViStrings

            CompositionLocalProvider(LocalUiStrings provides strings) {
                MacVanTheme(
                    darkTheme = isDarkTheme,
                    isChineseUi = appLang == AppLang.ZH
                ) {
                    MacVanApp(
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = { isDarkTheme = !isDarkTheme },
                        onToggleLang = {
                            appLang = if (appLang == AppLang.ZH) AppLang.VI else AppLang.ZH
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun MacVanApp(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onToggleLang: () -> Unit
) {
    val context = LocalContext.current
    val repository = remember { NotebookRepository(context) }

    var notebooks by remember { mutableStateOf(repository.loadNotebooks()) }
    var activeNotebookId by remember { mutableStateOf<String?>(null) }

    fun persist(updated: List<Notebook>) {
        notebooks = updated
        repository.saveNotebooks(updated)
    }

    val activeNotebook = notebooks.firstOrNull { it.id == activeNotebookId }

    if (activeNotebook != null) {
        BackHandler {
            activeNotebookId = null
        }
        NotebookEditorScreen(
            notebook = activeNotebook,
            onNotebookChanged = { changed ->
                persist(notebooks.map { if (it.id == changed.id) changed else it })
            },
            onBack = { activeNotebookId = null }
        )
    } else {
        NotebookLibraryScreen(
            notebooks = notebooks,
            isDarkTheme = isDarkTheme,
            onToggleTheme = onToggleTheme,
            onToggleLang = onToggleLang,
            onOpenNotebook = { nb -> activeNotebookId = nb.id },
            onCreateNotebook = { created ->
                persist(listOf(created) + notebooks)
                activeNotebookId = created.id
            },
            onUpdateNotebook = { updated ->
                persist(notebooks.map { if (it.id == updated.id) updated else it })
            },
            onDuplicateNotebook = { src ->
                val now = System.currentTimeMillis()
                val copy = src.copy(
                    id = UUID.randomUUID().toString(),
                    title = "${src.title} (2)",
                    isPinned = false,
                    createdAt = now,
                    updatedAt = now,
                    pages = src.pages.map { it.copy(id = UUID.randomUUID().toString()) }
                )
                persist(listOf(copy) + notebooks)
            },
            onDeleteNotebook = { target ->
                persist(notebooks.filterNot { it.id == target.id })
            }
        )
    }
}
