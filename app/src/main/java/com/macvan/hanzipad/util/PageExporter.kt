package com.macvan.hanzipad.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.macvan.hanzipad.model.Notebook
import com.macvan.hanzipad.model.PageDocument
import java.io.File
import java.io.FileOutputStream

object PageExporter {

    fun exportPageAsPng(
        context: Context,
        notebookTitle: String,
        page: PageDocument,
        pageIndex: Int,
        totalPages: Int
    ): File {
        val width = 1654 // A4 @ 200dpi proportion
        val height = 2339
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        PageRenderer.renderPage(
            context = context,
            canvas = canvas,
            width = width.toFloat(),
            height = height.toFloat(),
            page = page,
            pageIndex = pageIndex,
            totalPages = totalPages
        )

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = sanitizeFilename(notebookTitle)
        val outFile = File(exportDir, "${safeName}_trang_${pageIndex + 1}.png")
        FileOutputStream(outFile).use { fos ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
        }
        bitmap.recycle()
        return outFile
    }

    fun exportNotebookAsPdf(context: Context, notebook: Notebook): File {
        val pdfDocument = PdfDocument()
        val pageWidth = 1190 // A4 high quality points
        val pageHeight = 1684

        notebook.pages.forEachIndexed { index, page ->
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
            val pdfPage = pdfDocument.startPage(pageInfo)
            PageRenderer.renderPage(
                context = context,
                canvas = pdfPage.canvas,
                width = pageWidth.toFloat(),
                height = pageHeight.toFloat(),
                page = page,
                pageIndex = index,
                totalPages = notebook.pages.size
            )
            pdfDocument.finishPage(pdfPage)
        }

        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = sanitizeFilename(notebook.title)
        val outFile = File(exportDir, "${safeName}.pdf")
        FileOutputStream(outFile).use { fos ->
            pdfDocument.writeTo(fos)
        }
        pdfDocument.close()
        return outFile
    }

    fun shareFile(context: Context, file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(shareIntent, "Chia sẻ / Lưu tệp"))
    }

    private fun sanitizeFilename(name: String): String {
        val cleaned = name.replace(Regex("[^\\p{L}\\p{N}_-]+"), "_").trim('_')
        return if (cleaned.isBlank()) "macvan_notebook" else cleaned.take(40)
    }
}
