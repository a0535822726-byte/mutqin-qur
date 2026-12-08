package com.hamdan.education

import android.app.Activity
import android.app.DownloadManager
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.view.Gravity
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.widget.Button
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView

class PdfReaderActivity : Activity() {
    private var renderer: PdfRenderer? = null
    private var descriptor: ParcelFileDescriptor? = null
    private var pageIndex = 0
    private var pageBitmap: Bitmap? = null
    private var zoomScale = 1f
    private var currentDownloadId = -1L
    private lateinit var pageImage: ImageView
    private lateinit var pageLabel: TextView
    private lateinit var previousButton: Button
    private lateinit var nextButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(245, 247, 250))
        }
        val bookTitle = TextView(this).apply {
            text = intent.getStringExtra(EXTRA_TITLE) ?: "قارئ الكتب"
            textSize = 17f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(20, 45, 65))
            setPadding(12, 12, 12, 8)
        }
        val toolbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(8, 6, 8, 6)
            setBackgroundColor(Color.WHITE)
        }
        previousButton = Button(this).apply {
            text = "السابق"
            setOnClickListener { showPage(pageIndex - 1) }
        }
        nextButton = Button(this).apply {
            text = "التالي"
            setOnClickListener { showPage(pageIndex + 1) }
        }
        pageLabel = TextView(this).apply {
            text = "..."
            gravity = Gravity.CENTER
            textSize = 14f
            setTextColor(Color.DKGRAY)
        }
        toolbar.addView(previousButton, LinearLayout.LayoutParams(0, -2, 1f))
        toolbar.addView(pageLabel, LinearLayout.LayoutParams(0, -2, 1f))
        toolbar.addView(nextButton, LinearLayout.LayoutParams(0, -2, 1f))
        pageImage = ImageView(this).apply {
            adjustViewBounds = true
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(Color.rgb(225, 229, 235))
            setPadding(8, 8, 8, 8)
        }
        root.addView(bookTitle, LinearLayout.LayoutParams(-1, -2))
        root.addView(toolbar, LinearLayout.LayoutParams(-1, -2))
        root.addView(pageImage, LinearLayout.LayoutParams(-1, 0, 1f))
        setContentView(root)

        val pageGestures = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(event: MotionEvent): Boolean = true

            override fun onDoubleTap(event: MotionEvent): Boolean {
                zoomScale = 1f
                pageImage.scaleX = 1f
                pageImage.scaleY = 1f
                return true
            }

            override fun onFling(
                start: MotionEvent?,
                end: MotionEvent,
                velocityX: Float,
                velocityY: Float
            ): Boolean {
                if (start == null || zoomScale > 1.05f) return false
                val distanceX = end.x - start.x
                val distanceY = end.y - start.y
                if (kotlin.math.abs(distanceX) > 90 &&
                    kotlin.math.abs(distanceX) > kotlin.math.abs(distanceY) * 1.2f
                ) {
                    if (distanceX < 0) showPage(pageIndex + 1) else showPage(pageIndex - 1)
                    return true
                }
                return false
            }
        })
        val scaleGestures = ScaleGestureDetector(this, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScale(detector: ScaleGestureDetector): Boolean {
                zoomScale = (zoomScale * detector.scaleFactor).coerceIn(1f, 4f)
                pageImage.scaleX = zoomScale
                pageImage.scaleY = zoomScale
                return true
            }
        })
        pageImage.setOnTouchListener { _, event ->
            scaleGestures.onTouchEvent(event)
            pageGestures.onTouchEvent(event)
            true
        }

        try {
            val downloadId = intent.getLongExtra(EXTRA_DOWNLOAD_ID, -1L)
            currentDownloadId = downloadId
            require(downloadId > 0) { "معرّف الملف غير صالح" }
            val manager = getSystemService(DownloadManager::class.java)
            descriptor = manager.openDownloadedFile(downloadId)
            renderer = PdfRenderer(descriptor!!)
            require(renderer!!.pageCount > 0) { "ملف PDF لا يحتوي على صفحات" }
            val savedPage = getSharedPreferences("hamdan_reader", MODE_PRIVATE)
                .getInt("page_$downloadId", 0)
            showPage(savedPage.coerceIn(0, renderer!!.pageCount - 1))
        } catch (error: Exception) {
            pageImage.visibility = View.GONE
            pageLabel.text = "تعذر فتح الملف"
            val message = TextView(this).apply {
                text = "هذا الملف ليس PDF صالحاً أو لم يكتمل تنزيله.\n" + (error.localizedMessage ?: "")
                gravity = Gravity.CENTER
                setPadding(24, 24, 24, 24)
                setTextColor(Color.DKGRAY)
            }
            root.addView(message, LinearLayout.LayoutParams(-1, 0, 1f))
            previousButton.isEnabled = false
            nextButton.isEnabled = false
        }
    }

    private fun showPage(index: Int) {
        val pdf = renderer ?: return
        if (index !in 0 until pdf.pageCount) return
        try {
            val page = pdf.openPage(index)
            val width = 1500
            val ratio = width.toFloat() / page.width.coerceAtLeast(1)
            val bitmap = Bitmap.createBitmap(
                width,
                (page.height * ratio).toInt().coerceAtLeast(1),
                Bitmap.Config.ARGB_8888
            )
            bitmap.eraseColor(Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            page.close()
            val oldBitmap = pageBitmap
            pageBitmap = bitmap
            pageImage.setImageBitmap(bitmap)
            oldBitmap?.takeIf { it !== bitmap && !it.isRecycled }?.recycle()
            zoomScale = 1f
            pageImage.scaleX = 1f
            pageImage.scaleY = 1f
            pageIndex = index
            if (currentDownloadId > 0) {
                getSharedPreferences("hamdan_reader", MODE_PRIVATE).edit()
                    .putInt("page_$currentDownloadId", index).apply()
            }
            pageLabel.text = "صفحة " + (index + 1) + " من " + pdf.pageCount
            previousButton.isEnabled = index > 0
            nextButton.isEnabled = index < pdf.pageCount - 1
        } catch (error: Exception) {
            pageLabel.text = "تعذر عرض الصفحة"
        }
    }

    override fun onDestroy() {
        renderer?.close()
        descriptor?.close()
        pageBitmap?.takeIf { !it.isRecycled }?.recycle()
        pageBitmap = null
        super.onDestroy()
    }

    companion object {
        const val EXTRA_DOWNLOAD_ID = "hamdan_download_id"
        const val EXTRA_TITLE = "hamdan_book_title"
    }
}
