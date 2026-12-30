package com.macvan.hanzipad.util

import android.content.Context
import android.graphics.Typeface
import androidx.compose.ui.text.font.FontFamily
import com.macvan.hanzipad.model.CalligraphyFont
import java.util.concurrent.ConcurrentHashMap

object FontRegistry {
    private val typefaceCache = ConcurrentHashMap<String, Typeface>()
    private val composeFontCache = ConcurrentHashMap<String, FontFamily>()

    fun getTypeface(context: Context, fontId: String): Typeface {
        val font = CalligraphyFont.fromId(fontId)
        return typefaceCache.getOrPut(font.id) {
            runCatching {
                Typeface.createFromAsset(context.assets, "fonts/${font.assetFileName}")
            }.getOrElse {
                Typeface.SERIF
            }
        }
    }

    fun getComposeFontFamily(context: Context, fontId: String): FontFamily {
        val font = CalligraphyFont.fromId(fontId)
        return composeFontCache.getOrPut(font.id) {
            FontFamily(getTypeface(context, font.id))
        }
    }
}
