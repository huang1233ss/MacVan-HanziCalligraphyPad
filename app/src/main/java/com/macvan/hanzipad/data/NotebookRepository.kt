package com.macvan.hanzipad.data

import android.content.Context
import com.macvan.hanzipad.model.CalligraphyFont
import com.macvan.hanzipad.model.GridStyle
import com.macvan.hanzipad.model.Notebook
import com.macvan.hanzipad.model.PageDocument
import com.macvan.hanzipad.model.PaperTheme
import com.macvan.hanzipad.model.TextAlignMode
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.File

class NotebookRepository(context: Context) {

    private val storageDir = File(context.filesDir, "notebooks").apply { mkdirs() }
    private val dataFile = File(storageDir, "notebooks_v1.json")

    private val json = Json {
        prettyPrint = false
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun loadNotebooks(): List<Notebook> {
        if (!dataFile.exists()) {
            val defaults = createSampleNotebooks()
            saveNotebooks(defaults)
            return defaults
        }
        return runCatching {
            val raw = dataFile.readText(Charsets.UTF_8)
            json.decodeFromString<List<Notebook>>(raw)
        }.getOrElse {
            createSampleNotebooks()
        }
    }

    fun saveNotebooks(notebooks: List<Notebook>) {
        runCatching {
            val tmpFile = File(storageDir, "notebooks_v1.json.tmp")
            tmpFile.writeText(json.encodeToString(notebooks), Charsets.UTF_8)
            if (dataFile.exists()) {
                dataFile.delete()
            }
            tmpFile.renameTo(dataFile)
        }
    }

    private fun createSampleNotebooks(): List<Notebook> {
        val now = System.currentTimeMillis()
        return listOf(
            Notebook(
                title = "Luyện Chữ Khải Thư · 楷书字帖",
                category = "Luyện chữ",
                coverColorArgb = 0xFF9E2A2B,
                isPinned = true,
                defaultFontId = CalligraphyFont.WENKAI_KAITI.id,
                defaultGridStyle = GridStyle.MI_ZI_GE,
                defaultPaperTheme = PaperTheme.XUAN_WARM,
                createdAt = now - 3600_000L,
                updatedAt = now,
                pages = listOf(
                    PageDocument(
                        title = "Bài 1 · 永字八法 (Tô chữ mẫu 30%)",
                        text = "永永永永永永永永\n侧勒努趯策掠啄磔\n天地玄黄宇宙洪荒\n日月盈昃辰宿列张",
                        fontId = CalligraphyFont.WENKAI_KAITI.id,
                        textScale = 0.80f,
                        textColorArgb = 0xFF1C1917,
                        textOpacity = 0.30f,
                        columns = 8,
                        rows = 10,
                        gridStyle = GridStyle.MI_ZI_GE,
                        paperTheme = PaperTheme.XUAN_WARM
                    ),
                    PageDocument(
                        title = "Bài 2 · Trang luyện viết tự do",
                        text = "",
                        fontId = CalligraphyFont.MASHANZHENG_BRUSH.id,
                        textScale = 0.80f,
                        textColorArgb = 0xFF1C1917,
                        textOpacity = 1.0f,
                        columns = 8,
                        rows = 10,
                        gridStyle = GridStyle.MI_ZI_GE,
                        paperTheme = PaperTheme.XUAN_WARM
                    )
                )
            ),
            Notebook(
                title = "Thơ Đường Hành Thư · 唐诗行书",
                category = "Thơ văn",
                coverColorArgb = 0xFF2B4C7E,
                isPinned = false,
                defaultFontId = CalligraphyFont.ZHIMANGXING_XINGSHU.id,
                defaultGridStyle = GridStyle.MI_ZI_GE,
                defaultPaperTheme = PaperTheme.AGED_SCROLL,
                createdAt = now - 7200_000L,
                updatedAt = now - 1800_000L,
                pages = listOf(
                    PageDocument(
                        title = "静夜思 · 李白",
                        text = "静夜思\n床前明月光\n疑是地上霜\n举头望明月\n低头思故乡",
                        fontId = CalligraphyFont.ZHIMANGXING_XINGSHU.id,
                        textScale = 0.82f,
                        textColorArgb = 0xFF2A1C11,
                        textOpacity = 1.0f,
                        textAlign = TextAlignMode.CENTER,
                        columns = 7,
                        rows = 9,
                        gridStyle = GridStyle.MI_ZI_GE,
                        paperTheme = PaperTheme.AGED_SCROLL
                    )
                )
            )
        )
    }
}
