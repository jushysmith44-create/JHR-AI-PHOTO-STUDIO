package com.jhrvisual.aiphotostudio

import android.app.Activity
import android.os.Bundle
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.content.Intent
import android.net.Uri
import android.provider.OpenableColumns
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*
import android.graphics.drawable.GradientDrawable
import kotlin.math.max
import kotlin.math.min

class MainActivity : Activity() {
    private var source: Bitmap? = null
    private var working: Bitmap? = null
    private lateinit var preview: ImageView
    private lateinit var status: TextView
    private val gold = Color.rgb(214, 173, 85)
    private val dark = Color.rgb(12, 12, 15)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(dark)
        }
        val title = TextView(this).apply {
            text = "JHR AI PHOTO STUDIO"
            textSize = 22f
            setTextColor(gold)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "PREMIUM  •  LOCAL PHOTO WORKFLOW"
            textSize = 11f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
        }
        preview = ImageView(this).apply {
            scaleType = ImageView.ScaleType.FIT_CENTER
            setBackgroundColor(Color.rgb(28, 28, 32))
        }
        status = TextView(this).apply {
            text = "Importez une photo pour commencer."
            setTextColor(Color.LTGRAY)
            textSize = 13f
            gravity = Gravity.CENTER
        }
        page.addView(title, lp(-1, 48))
        page.addView(subtitle, lp(-1, 28))
        val import = makeButton("IMPORTER UNE PHOTO") { choosePhoto() }
        page.addView(import, lp(-1, 54))
        page.addView(preview, LinearLayout.LayoutParams(-1, 0, 1f).apply { setMargins(0, 14, 0, 14) })
        page.addView(status, lp(-1, 42))
        val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        row.addView(makeButton("ORIGINAL") { showOriginal() }, LinearLayout.LayoutParams(0, 52, 1f).apply { setMargins(0,0,6,0) })
        row.addView(makeButton("NATUREL") { applyPreset(1.04f, 1.02f) }, LinearLayout.LayoutParams(0, 52, 1f).apply { setMargins(6,0,0,0) })
        page.addView(row, lp(-1, 58))
        page.addView(makeButton("RÉINITIALISER") { showWorking() }, lp(-1, 52))
        setContentView(page)
    }

    private fun lp(w: Int, h: Int) = LinearLayout.LayoutParams(w, h)
    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        setTextColor(Color.BLACK)
        textSize = 12f
        background = GradientDrawable().apply {
            setColor(gold); cornerRadius = 18f
        }
        setOnClickListener { action() }
    }

    private fun choosePhoto() {
        val i = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "image/*"
        }
        startActivityForResult(i, 100)
    }

    @Deprecated("Legacy callback retained for broad Android compatibility")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 100 && resultCode == RESULT_OK) {
            val uri: Uri = data?.data ?: return
            contentResolver.openInputStream(uri)?.use { input ->
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                // Decode a working preview capped at 2048 px; original file remains untouched.
                val bytes = contentResolver.openInputStream(uri)?.use { it.readBytes() } ?: return
                val opts = BitmapFactory.Options()
                opts.inSampleSize = 1
                val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) ?: return
                val scale = min(1f, 2048f / max(bmp.width, bmp.height))
                val scaled = if (scale < 1f) Bitmap.createScaledBitmap(bmp, (bmp.width*scale).toInt(), (bmp.height*scale).toInt(), true) else bmp
                source = scaled.copy(Bitmap.Config.ARGB_8888, true)
                working = source?.copy(Bitmap.Config.ARGB_8888, true)
                preview.setImageBitmap(working)
                status.text = "Photo chargée • aperçu de travail jusqu'à 2048 px"
            }
        }
    }

    private fun showOriginal() {
        source?.let { preview.setImageBitmap(it); status.text = "Aperçu original (copie de travail)" }
    }
    private fun showWorking() {
        working?.let { preview.setImageBitmap(it); status.text = "Aperçu de travail" }
    }
    private fun applyPreset(contrast: Float, saturation: Float) {
        val input = source ?: return
        val out = Bitmap.createBitmap(input.width, input.height, Bitmap.Config.ARGB_8888)
        val pixels = IntArray(input.width * input.height)
        input.getPixels(pixels, 0, input.width, 0, 0, input.width, input.height)
        for (i in pixels.indices) {
            val c = pixels[i]
            fun channel(v: Int): Int = ( ((v - 128) * contrast + 128).coerceIn(0f,255f) )
                .toInt()
            val r = Color.red(c); val g = Color.green(c); val b = Color.blue(c)
            val y = 0.2126f*r + 0.7152f*g + 0.0722f*b
            val nr = channel((y + (r-y)*saturation).toInt())
            val ng = channel((y + (g-y)*saturation).toInt())
            val nb = channel((y + (b-y)*saturation).toInt())
            pixels[i] = Color.argb(Color.alpha(c), nr, ng, nb)
        }
        out.setPixels(pixels, 0, input.width, 0, 0, input.width, input.height)
        working = out
        preview.setImageBitmap(out)
        status.text = "Préréglage appliqué • rendu de base, sans IA générative"
    }
}
