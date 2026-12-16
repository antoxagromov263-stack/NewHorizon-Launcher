package com.newhorizonrp.launcher

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {
    private lateinit var address: EditText
    private lateinit var port: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(10, 15, 25)
        window.navigationBarColor = Color.rgb(10, 15, 25)

        val prefs = getSharedPreferences("launcher", Context.MODE_PRIVATE)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(24), dp(36), dp(24), dp(24))
            setBackgroundColor(Color.rgb(10, 15, 25))
        }

        val title = TextView(this).apply {
            text = "NEWHORIZON"
            textSize = 30f
            setTextColor(Color.WHITE)
            typeface = Typeface.create("sans-serif-black", Typeface.BOLD)
            gravity = Gravity.CENTER
        }
        root.addView(title, matchWrap())

        val subtitle = TextView(this).apply {
            text = "ROLEPLAY • ANDROID LAUNCHER"
            textSize = 12f
            setTextColor(Color.rgb(105, 190, 255))
            gravity = Gravity.CENTER
            setPadding(0, dp(8), 0, dp(32))
        }
        root.addView(subtitle, matchWrap())

        root.addView(label("АДРЕС СЕРВЕРА"))
        address = EditText(this).apply {
            hint = "Например, 123.45.67.89"
            setSingleLine(true)
            textSize = 16f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setPadding(dp(14), 0, dp(14), 0)
            setBackgroundColor(Color.rgb(27, 38, 55))
            setText(prefs.getString("address", "178.130.53.97") ?: "178.130.53.97")
        }
        root.addView(address, fieldParams())

        root.addView(label("ПОРТ"))
        port = EditText(this).apply {
            hint = "2917"
            setSingleLine(true)
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            textSize = 16f
            setTextColor(Color.WHITE)
            setHintTextColor(Color.GRAY)
            setPadding(dp(14), 0, dp(14), 0)
            setBackgroundColor(Color.rgb(27, 38, 55))
            setText(prefs.getString("port", "2917") ?: "2917")
        }
        root.addView(port, fieldParams())

        val play = Button(this).apply {
            text = "ИГРАТЬ"
            textSize = 16f
            isAllCaps = false
            setOnClickListener { launchGame() }
        }
        val playParams = matchWrap()
        playParams.topMargin = dp(26)
        root.addView(play, playParams)

        val copy = Button(this).apply {
            text = "СКОПИРОВАТЬ АДРЕС"
            isAllCaps = false
            setOnClickListener { copyAddress() }
        }
        root.addView(copy, matchWrap())

        val note = TextView(this).apply {
            text = "Укажи адрес своего сервера MazeHost. Для входа должна быть установлена совместимая GTA SA multiplayer-игра."
            textSize = 13f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(28), 0, 0)
        }
        root.addView(note, matchWrap())
        setContentView(root)
    }

    private fun launchGame() {
        val host = address.text.toString().trim()
        val serverPort = port.text.toString().trim().toIntOrNull()
        if (host.isBlank() || serverPort == null || serverPort !in 1..65535) {
            Toast.makeText(this, "Проверь адрес и порт сервера", Toast.LENGTH_LONG).show()
            return
        }
        getSharedPreferences("launcher", MODE_PRIVATE).edit()
            .putString("address", host).putString("port", serverPort.toString()).apply()

        val uri = Uri.parse("samp://$host:$serverPort")
        try {
            startActivity(Intent(Intent.ACTION_VIEW, uri))
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(
                this,
                "Не найден совместимый GTA multiplayer-клиент. Установи клиент, поддерживающий samp://",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    private fun copyAddress() {
        val host = address.text.toString().trim()
        val p = port.text.toString().trim()
        if (host.isBlank() || p.isBlank()) {
            Toast.makeText(this, "Сначала введи адрес и порт", Toast.LENGTH_SHORT).show()
            return
        }
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText("Server address", "$host:$p"))
        Toast.makeText(this, "Адрес скопирован", Toast.LENGTH_SHORT).show()
    }

    private fun label(value: String) = TextView(this).apply {
        text = value
        textSize = 12f
        setTextColor(Color.rgb(170, 190, 215))
        setPadding(0, dp(10), 0, dp(7))
    }

    private fun fieldParams() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, dp(52)
    ).apply { bottomMargin = dp(8) }

    private fun matchWrap() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    )

    private fun dp(value: Int) = (value * resources.displayMetrics.density).toInt()
}
