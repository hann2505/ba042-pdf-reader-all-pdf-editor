package com.bkplus.android.ui.main.home.readpdf

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.Handler
import android.os.Looper
import android.os.ParcelFileDescriptor
import android.util.LruCache
import android.view.ViewGroup
import androidx.core.net.toUri
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bkplus.base.R
import com.bkplus.base.databinding.ItemPdfBinding
import com.bkplus.base.databinding.ItemViewPdfBinding
import com.shockwave.pdfium.PdfPasswordException
import java.io.File
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors
import java.util.concurrent.Future
import kotlin.math.abs
import kotlin.math.max

class ViewPdfAdapter(
    private val context: Context,
    private val uri: String,
    private val recyclerView: RecyclerView,
    private val password: String? = null,
    private val onPasswordInvalid: (() -> Unit)? = null
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val renderExecutor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val tasks = ConcurrentHashMap<Int, Future<*>>()
    private val inFlight = Collections.newSetFromMap(ConcurrentHashMap<Int, Boolean>())
    private var isFling = false
    private var lastFirstVisible = 0

    private var lastScrollTs = 0L
    private val previewList: MutableList<Int> = mutableListOf()

    private val cache = object : LruCache<Int, Bitmap>(
        (Runtime.getRuntime().maxMemory() / 1024 / 8).toInt()
    ) {
        override fun sizeOf(key: Int, value: Bitmap): Int = value.byteCount / 1024
    }
    private var engine: RenderEngine ?= null
    private var clickItemReaderView: EventClickItemReaderView? = null
    fun setOnClickItemReaderView(clickItemReaderView: EventClickItemReaderView) {
        this.clickItemReaderView = clickItemReaderView
    }

    private var positionSelected = 0

    init {
        engine = createEngine(context, uri, password)
        engine?.let { engine ->
            previewList.addAll(0 until engine.pageCount)

        }

        recyclerView.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(rv: RecyclerView, newState: Int) {
                super.onScrollStateChanged(rv, newState)
                isFling = newState == RecyclerView.SCROLL_STATE_SETTLING

                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    renderCurrentWindowAndPrefetch(priority = false, prefetch = true)
                }
            }

            override fun onScrolled(rv: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(rv, dx, dy)
                val lm = rv.layoutManager as? LinearLayoutManager ?: return
                val first = max(lm.findFirstVisibleItemPosition(), 0)
                val last = max(lm.findLastVisibleItemPosition(), first)

                val now = System.currentTimeMillis()
                val dt = (now - lastScrollTs).coerceAtLeast(1)
                lastScrollTs = now

                val deltaItems = abs(first - lastFirstVisible)
                lastFirstVisible = first

                val span = if (lm is GridLayoutManager) lm.spanCount else 1
                val jumpedFast =
                    deltaItems >= (2 * span) || isFling || (deltaItems > 0 && dx == 0 && dy == 0)

                if (jumpedFast) {
                    cancelAllPending()

                    renderWindow(first, last, priority = true)

                    if (dy >= 0 || first > last) {
                        prefetchRange(start = last + 1, count = 2 * span)
                    } else {
                        prefetchRange(start = first - 2 * span, count = 2 * span)
                    }
                } else {
                    renderWindow(first, last, priority = false)
                }
            }
        })

    }

    private fun renderCurrentWindowAndPrefetch(priority: Boolean, prefetch: Boolean) {
        val lm = recyclerView.layoutManager as? LinearLayoutManager ?: return
        val first = lm.findFirstVisibleItemPosition()
        val last = lm.findLastVisibleItemPosition()
        renderWindow(first, last, priority)

        if (prefetch) {
            prefetchRange(last + 1, lm.findLastVisibleItemPosition() * 2)
        }
    }

    private fun renderWindow(first: Int, last: Int, priority: Boolean) {
        for (pos in first..last) {
            if (pos in 0 until previewList.size) {
                val pageIndex = previewList[pos]
                if (cache.get(pageIndex) == null && !inFlight.contains(pageIndex)) {
                    submitRender(pageIndex, priority)
                }
            }
        }
    }

    private fun prefetchRange(start: Int, count: Int) {
        if (count <= 0) return
        val first = max(start, 0)
        val last = (start + count - 1).coerceAtMost(previewList.size - 1)
        for (pos in first..last) {
            if (pos in 0 until previewList.size) {
                val pageIndex = previewList[pos]
                if (cache.get(pageIndex) == null && !inFlight.contains(pageIndex)) {
                    submitRender(pageIndex, priority = false)
                }
            }
        }
    }

    private fun submitRender(index: Int, priority: Boolean) {
        inFlight.add(index)
        tasks.remove(index)?.cancel(true)

        val future = renderExecutor.submit {
            try {
                val lm = recyclerView.layoutManager as? LinearLayoutManager
                val spanCount = if (lm is GridLayoutManager) lm.spanCount else 1
                val displayMetrics = context.resources.displayMetrics

                val scaleFactor = 0.8f
                val columnWidth = (displayMetrics.widthPixels / spanCount * scaleFactor)
                    .toInt().coerceAtLeast(1)

                val bitmap = engine?.render(index, columnWidth)

                mainHandler.post {
                    inFlight.remove(index)
                    tasks.remove(index)

                    val nowLm = recyclerView.layoutManager as? LinearLayoutManager
                    val nowFirst = nowLm?.findFirstVisibleItemPosition() ?: 0
                    val nowLast = nowLm?.findLastVisibleItemPosition() ?: 0


                    val adapterPos = adapterPositionOf(index)
                    val nearWindow = adapterPos in (nowFirst - 4)..(nowLast + 4)

                    if (adapterPos in nowFirst..nowLast || nearWindow) {
                        cache.put(index, bitmap)
                        if (adapterPos in 0 until previewList.size) {
                            notifyItemChanged(adapterPos)
                        }
                    } else {
                        bitmap?.isRecycled?.let { if (!it) bitmap.recycle() }
                    }
                }
            } catch (_: InterruptedException) {
                inFlight.remove(index)
                tasks.remove(index)
            } catch (_: Throwable) {
                inFlight.remove(index)
                tasks.remove(index)
            }
        }
        tasks[index] = future
    }

    inner class PdfViewHolder(val binding: ItemViewPdfBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun bind(bitmap: Bitmap, adapterPos: Int, pageIndex: Int) {
            binding.imgPdf.setImageBitmap(bitmap)
            binding.tvCount.text = (adapterPos + 1).toString()
            updateSelectionState(adapterPos, positionSelected)

            binding.root.setOnClickListener {
                val oldPos = positionSelected
                positionSelected = adapterPos
                clickItemReaderView?.onClickItem(bitmap, adapterPos)
                notifyItemChanged(oldPos, "payload_select")
                notifyItemChanged(positionSelected, "payload_select")
            }
        }

        fun updateSelectionState(adapterPos: Int, selectedPos: Int) {
            binding.apply {
                ctlContainer.setBackgroundResource(
                    if (adapterPos == selectedPos)
                        R.drawable.bg_radius_2_stroke_secondary_info_c
                    else
                        R.drawable.bg_radius_2_stroke_neutral_30
                )
                tvCount.backgroundTintList =
                    if (adapterPos == selectedPos)
                        ColorStateList.valueOf(root.context.getColor(R.color.secondaryInforC))
                    else
                        ColorStateList.valueOf(root.context.getColor(R.color.neutral50))
            }
        }
    }
    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int,
        payloads: MutableList<Any>
    ) {
        if (payloads.contains("payload_select")) {
            (holder as PdfViewHolder).updateSelectionState(position, positionSelected)
        } else {
            super.onBindViewHolder(holder, position, payloads)
        }
    }



    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val pageIndex = previewList[position]
        val bmp = cache.get(pageIndex)
        val pdfHolder = holder as PdfViewHolder

        if (bmp != null) {
            pdfHolder.bind(bmp, position, pageIndex)
        } else {
            pdfHolder.binding.imgPdf.setImageBitmap(null)
            pdfHolder.binding.tvCount.text = (position + 1).toString()
            pdfHolder.updateSelectionState(position, positionSelected)
        }
    }


    override fun getItemCount(): Int {
        return previewList.size
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = ItemViewPdfBinding.inflate(
            android.view.LayoutInflater.from(parent.context), parent, false
        )
        return PdfViewHolder(binding)
    }

    private fun cancelAllPending() {
        tasks.values.forEach { it.cancel(true) }
        tasks.clear()
        inFlight.clear()
    }

    private fun adapterPositionOf(pageIndex: Int): Int =
        previewList.indexOf(pageIndex)

    private fun openPdfFileDescriptor(
        context: Context,
        input: String,
        mode: String = "r"
    ): ParcelFileDescriptor? {
        return try {
            val file = File(input)
            ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun createEngine(context: Context, input: String, password: String?): RenderEngine? {
        val pfd = openPdfFileDescriptor(context, input) ?: error("Cannot open file: $input")
        runCatching { PdfRenderer(pfd).apply { close() } }.onSuccess {
            return SystemPdfRendererEngine(openPdfFileDescriptor(context, input)!!)
        }
        return try {
            PdfiumEngine(context, openPdfFileDescriptor(context, input)!!, password)
        } catch (e: com.shockwave.pdfium.PdfPasswordException) {
            onPasswordInvalid?.invoke()
//            throw PdfPasswordException("Invalid PDF password")
            null
        } catch (t: Throwable) {
            throw t
        }
    }
    fun updatePositionSelect(position: Int) {
        val oldPos = positionSelected
        positionSelected = position
        notifyItemChanged(oldPos, "payload_select")
        notifyItemChanged(positionSelected, "payload_select")
    }

    interface EventClickItemReaderView {
        fun onClickItem(item: Bitmap, position: Int)
    }

}
