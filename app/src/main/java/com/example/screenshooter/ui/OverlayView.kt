package com.example.screenshooter.ui

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import com.example.screenshooter.R

class OverlayView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    private val tvText: TextView
    private val scrollView: ScrollView
    private val btnCollapse: ImageButton

    private var isCollapsed = false

    init {
        LayoutInflater.from(context).inflate(R.layout.view_overlay, this, true)
        tvText = findViewById(R.id.tvOverlayText)
        scrollView = findViewById(R.id.overlayScrollView)
        btnCollapse = findViewById(R.id.btnCollapseOverlay)

        btnCollapse.setOnClickListener { toggleCollapse() }
    }

    fun showResult(text: String) {
        tvText.text = text
        visibility = View.VISIBLE
        if (isCollapsed) {
            // 有新内容时自动展开
            setCollapsed(false)
        }
    }

    fun setCollapsed(collapsed: Boolean) {
        isCollapsed = collapsed
        scrollView.visibility = if (collapsed) View.GONE else View.VISIBLE
        btnCollapse.setImageResource(
            if (collapsed) android.R.drawable.arrow_down_float
            else android.R.drawable.arrow_up_float
        )
    }

    private fun toggleCollapse() {
        setCollapsed(!isCollapsed)
    }
}
