package com.flowos17.launcher

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

/**
 * Pure Android View (zero Compose) crash screen so any unexpected OEM exception
 * is displayed clearly with a Copy button instead of closing silently.
 */
class CrashActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val report = intent.getStringExtra(EXTRA_REPORT) ?: "Unknown startup error"

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#0B101B"))
            setPadding(48, 96, 48, 64)
        }

        val title = TextView(this).apply {
            text = "FlowOS 17 Crash Report"
            setTextColor(Color.parseColor("#4CFFD0"))
            textSize = 20f
            setTypeface(null, Typeface.BOLD)
        }

        val subtitle = TextView(this).apply {
            text = "Please copy and share this error so it can be fixed immediately."
            setTextColor(Color.parseColor("#B8C7DC"))
            textSize = 13f
            setPadding(0, 12, 0, 28)
        }

        val btnCopy = Button(this).apply {
            text = "Copy Error Log"
            setOnClickListener {
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("FlowOS17 Crash", report))
                Toast.makeText(this@CrashActivity, "Copied crash log!", Toast.LENGTH_SHORT).show()
            }
        }

        val btnRetry = Button(this).apply {
            text = "Retry Launch"
            setOnClickListener {
                startActivity(Intent(this@CrashActivity, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                finish()
            }
        }

        val traceView = TextView(this).apply {
            text = report
            setTextColor(Color.parseColor("#FFD2CC"))
            textSize = 11.5f
            typeface = Typeface.MONOSPACE
            setTextIsSelectable(true)
            setPadding(0, 28, 0, 32)
        }

        val scroll = ScrollView(this).apply {
            addView(traceView)
        }

        root.addView(title)
        root.addView(subtitle)
        root.addView(btnCopy)
        root.addView(btnRetry)
        root.addView(scroll, LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            0,
            1f
        ))

        setContentView(root)
    }

    companion object {
        const val EXTRA_REPORT = "crash_report"
    }
}
