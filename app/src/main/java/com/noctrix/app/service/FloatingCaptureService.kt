package com.noctrix.app.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.noctrix.app.MainActivity
import com.noctrix.app.data.IdeaEntity
import com.noctrix.app.data.SectionEntity
import com.noctrix.app.data.VaultDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

class FloatingCaptureService : Service() {

    companion object {
        const val ACTION_SHOW_POPUP = "com.noctrix.app.ACTION_SHOW_POPUP"
        const val ACTION_STOP = "com.noctrix.app.ACTION_STOP"
        private const val CHANNEL_ID = "noctrix_overlay_channel"
        private const val NOTIF_ID = 1001

        @Volatile
        var isRunning: Boolean = false
            private set

        fun startOrShowPopup(context: Context) {
            if (!Settings.canDrawOverlays(context)) return
            val intent = Intent(context, FloatingCaptureService::class.java).apply {
                action = ACTION_SHOW_POPUP
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
        }
    }

    private lateinit var windowManager: WindowManager
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private var floatingTabView: View? = null
    private var popupView: View? = null

    override fun onCreate() {
        super.onCreate()
        isRunning = true
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
        startForeground(NOTIF_ID, buildNotification())
        if (Settings.canDrawOverlays(this)) {
            showFloatingTab()
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_SHOW_POPUP -> {
                if (Settings.canDrawOverlays(this)) {
                    showQuickCapturePopup()
                }
            }
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        removeFloatingTab()
        removePopup()
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun showFloatingTab() {
        if (floatingTabView != null) return
        val dp = resources.displayMetrics.density

        val tab = TextView(this).apply {
            text = "+"
            textSize = 20f
            setTextColor(Color.parseColor("#FDF2F4"))
            gravity = Gravity.CENTER
            setPadding((10 * dp).toInt(), (14 * dp).toInt(), (10 * dp).toInt(), (14 * dp).toInt())
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#B91C1C"))
                cornerRadii = floatArrayOf(18 * dp, 18 * dp, 0f, 0f, 0f, 0f, 18 * dp, 18 * dp)
                setStroke((1 * dp).toInt(), Color.parseColor("#F87171"))
            }
            elevation = 8 * dp
        }

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.END or Gravity.CENTER_VERTICAL
            x = 0
            y = 0
        }

        var initialY = 0
        var initialTouchY = 0f
        var moved = false

        tab.setOnTouchListener { _, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    initialY = params.y
                    initialTouchY = event.rawY
                    moved = false
                    true
                }
                MotionEvent.ACTION_MOVE -> {
                    val dy = (event.rawY - initialTouchY).toInt()
                    if (abs(dy) > 10) moved = true
                    params.y = initialY + dy
                    windowManager.updateViewLayout(tab, params)
                    true
                }
                MotionEvent.ACTION_UP -> {
                    if (!moved) {
                        showQuickCapturePopup()
                    }
                    true
                }
                else -> false
            }
        }

        floatingTabView = tab
        windowManager.addView(tab, params)
    }

    private fun removeFloatingTab() {
        floatingTabView?.let {
            runCatching { windowManager.removeView(it) }
            floatingTabView = null
        }
    }

    private fun showQuickCapturePopup() {
        if (popupView != null) return
        val dp = resources.displayMetrics.density

        serviceScope.launch {
            val dao = VaultDatabase.getInstance(applicationContext).vaultDao()
            val sections = withContext(Dispatchers.IO) { dao.getAllSectionsOnce() }
            if (sections.isEmpty()) {
                Toast.makeText(applicationContext, "Open Noctrix to add a section first.", Toast.LENGTH_SHORT).show()
                return@launch
            }

            var selectedSection: SectionEntity = sections.first()

            val card = LinearLayout(this@FloatingCaptureService).apply {
                orientation = LinearLayout.VERTICAL
                setPadding((16 * dp).toInt(), (16 * dp).toInt(), (16 * dp).toInt(), (16 * dp).toInt())
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#16090B"))
                    cornerRadius = 20 * dp
                    setStroke((1.5f * dp).toInt(), Color.parseColor("#DC2626"))
                }
                elevation = 16 * dp
            }

            val header = TextView(this@FloatingCaptureService).apply {
                text = "🌙 Noctrix • Quick Capture"
                textSize = 15f
                setTextColor(Color.parseColor("#FDF2F4"))
                setPadding(0, 0, 0, (10 * dp).toInt())
            }
            card.addView(header)

            val inputBg = GradientDrawable().apply {
                setColor(Color.parseColor("#0B0506"))
                cornerRadius = 12 * dp
                setStroke((1 * dp).toInt(), Color.parseColor("#3D151B"))
            }

            val titleInput = EditText(this@FloatingCaptureService).apply {
                hint = "Idea / Project title..."
                setHintTextColor(Color.parseColor("#A88B90"))
                setTextColor(Color.parseColor("#FDF2F4"))
                textSize = 14f
                background = inputBg
                setPadding((12 * dp).toInt(), (10 * dp).toInt(), (12 * dp).toInt(), (10 * dp).toInt())
            }
            card.addView(titleInput)

            val detailsInput = EditText(this@FloatingCaptureService).apply {
                hint = "Notes (optional)..."
                setHintTextColor(Color.parseColor("#A88B90"))
                setTextColor(Color.parseColor("#FDF2F4"))
                textSize = 13f
                minLines = 2
                background = inputBg.constantState?.newDrawable()?.mutate()
                setPadding((12 * dp).toInt(), (10 * dp).toInt(), (12 * dp).toInt(), (10 * dp).toInt())
            }
            val detailsLp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (8 * dp).toInt() }
            card.addView(detailsInput, detailsLp)

            val chipScroll = HorizontalScrollView(this@FloatingCaptureService).apply {
                isHorizontalScrollBarEnabled = false
            }
            val chipRow = LinearLayout(this@FloatingCaptureService).apply {
                orientation = LinearLayout.HORIZONTAL
            }
            val chipViews = mutableListOf<Pair<SectionEntity, TextView>>()

            fun refreshChips() {
                chipViews.forEach { (sec, tv) ->
                    val active = sec.id == selectedSection.id
                    tv.background = GradientDrawable().apply {
                        setColor(Color.parseColor(if (active) "#B91C1C" else "#1F0D10"))
                        cornerRadius = 10 * dp
                        setStroke((1 * dp).toInt(), Color.parseColor(if (active) "#F87171" else "#3D151B"))
                    }
                    tv.setTextColor(Color.parseColor(if (active) "#FDF2F4" else "#A88B90"))
                }
            }

            sections.forEach { sec ->
                val chip = TextView(this@FloatingCaptureService).apply {
                    text = "${sec.icon} ${sec.name}"
                    textSize = 12f
                    setPadding((10 * dp).toInt(), (6 * dp).toInt(), (10 * dp).toInt(), (6 * dp).toInt())
                    setOnClickListener {
                        selectedSection = sec
                        refreshChips()
                    }
                }
                val lp = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply { rightMargin = (8 * dp).toInt() }
                chipRow.addView(chip, lp)
                chipViews.add(sec to chip)
            }
            refreshChips()
            chipScroll.addView(chipRow)
            val scrollLp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (10 * dp).toInt() }
            card.addView(chipScroll, scrollLp)

            val btnRow = LinearLayout(this@FloatingCaptureService).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.END
            }
            val cancelBtn = Button(this@FloatingCaptureService).apply {
                text = "Cancel"
                setTextColor(Color.parseColor("#A88B90"))
                setBackgroundColor(Color.TRANSPARENT)
                setOnClickListener { removePopup() }
            }
            val saveBtn = Button(this@FloatingCaptureService).apply {
                text = "Save"
                setTextColor(Color.parseColor("#FDF2F4"))
                background = GradientDrawable().apply {
                    setColor(Color.parseColor("#B91C1C"))
                    cornerRadius = 10 * dp
                }
                setOnClickListener {
                    val title = titleInput.text.toString().trim()
                    val details = detailsInput.text.toString().trim()
                    if (title.isEmpty()) {
                        Toast.makeText(applicationContext, "Please enter an idea", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }
                    serviceScope.launch(Dispatchers.IO) {
                        dao.insertIdea(
                            IdeaEntity(
                                sectionId = selectedSection.id,
                                title = title,
                                details = details
                            )
                        )
                        withContext(Dispatchers.Main) {
                            Toast.makeText(
                                applicationContext,
                                "Saved to ${selectedSection.name}!",
                                Toast.LENGTH_SHORT
                            ).show()
                            removePopup()
                        }
                    }
                }
            }
            btnRow.addView(cancelBtn)
            btnRow.addView(saveBtn)
            val btnLp = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = (12 * dp).toInt() }
            card.addView(btnRow, btnLp)

            val widthPx = (resources.displayMetrics.widthPixels * 0.90f).toInt()
            val popupParams = WindowManager.LayoutParams(
                widthPx,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_DIM_BEHIND,
                PixelFormat.TRANSLUCENT
            ).apply {
                gravity = Gravity.CENTER
                dimAmount = 0.65f
                softInputMode = WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE
            }

            popupView = card
            windowManager.addView(card, popupParams)
            titleInput.requestFocus()
        }
    }

    private fun removePopup() {
        popupView?.let {
            runCatching { windowManager.removeView(it) }
            popupView = null
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Noctrix Floating Capture",
                NotificationManager.IMPORTANCE_LOW
            )
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val openIntent = Intent(this, MainActivity::class.java)
        val pending = PendingIntent.getActivity(
            this, 0, openIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, CHANNEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("Noctrix Active")
            .setContentText("Tap floating + bar or press Vol+ & Vol- to capture ideas")
            .setSmallIcon(android.R.drawable.ic_menu_edit)
            .setContentIntent(pending)
            .build()
    }
}
