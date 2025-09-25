package com.bkplus.android.ui.main.home.readpdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import com.shockwave.pdfium.PdfiumCore
import kotlin.ranges.coerceAtLeast
import kotlin.text.isNullOrEmpty

interface RenderEngine {
    val pageCount: Int
    fun render(index: Int, targetWidth: Int): Bitmap
    fun close()
}

class SystemPdfRendererEngine(
    private val pfd: ParcelFileDescriptor
) : RenderEngine {
    private val renderer = PdfRenderer(pfd)
    override val pageCount: Int get() = renderer.pageCount
    override fun render(index: Int, targetWidth: Int): Bitmap {
        val page = renderer.openPage(index)
        val scale = targetWidth.toFloat() / page.width
        val h = (page.height * scale).toInt().coerceAtLeast(1)
        val bmp = Bitmap.createBitmap(targetWidth, h, Bitmap.Config.ARGB_8888)
        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
        page.close()
        return bmp
    }
    override fun close() { try { renderer.close() } catch (_: Throwable) {}; try { pfd.close() } catch (_: Throwable) {} }
}

class PdfiumEngine(
    private val context: Context,
    private val pfd: ParcelFileDescriptor,
    private val password: String?
) : RenderEngine {
    private val pdfium = PdfiumCore(context)
    private val doc = if (password.isNullOrEmpty()) {
        pdfium.newDocument(pfd)
    } else {
        pdfium.newDocument(pfd, password)
    }
    override val pageCount: Int get() = pdfium.getPageCount(doc)
    override fun render(index: Int, targetWidth: Int): Bitmap {
        pdfium.openPage(doc, index)
        val pw = pdfium.getPageWidthPoint(doc, index).coerceAtLeast(1)
        val ph = pdfium.getPageHeightPoint(doc, index).coerceAtLeast(1)
        val scale = targetWidth.toFloat() / pw
        val h = (ph * scale).toInt().coerceAtLeast(1)
        val bmp = Bitmap.createBitmap(targetWidth, h, Bitmap.Config.ARGB_8888)
        pdfium.renderPageBitmap(doc, bmp, index, 0, 0, targetWidth, h, true)
        return bmp
    }
    override fun close() { try { pdfium.closeDocument(doc) } catch (_: Throwable) {}; try { pfd.close() } catch (_: Throwable) {} }
}
