package com.som5g.streaming

import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.som5g.R
import com.som5g.padForSystemBars
import com.som5g.radio.CqiProfile
import com.som5g.radio.CqiProfiles

/**
 * Taula del mode automàtic: per a cada CQI (1 = senyal molt dolent, 15 = excel·lent) la
 * resolució, les imatges per segon i la taxa que s'envien. Es desa a l'app i el servei
 * d'emissió la llegeix cada segon (no cal aturar l'emissió).
 */
class CqiTableActivity : AppCompatActivity() {

  private lateinit var store: StreamConfigStore
  private val rows = mutableListOf<Triple<Spinner, EditText, EditText>>()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_cqi_table)
    findViewById<View>(R.id.root).padForSystemBars()
    store = StreamConfigStore(this)
    val box = findViewById<LinearLayout>(R.id.cqi_rows)
    val resLabels = StreamConfig.Resolution.entries.map { it.label }
    val dp = resources.displayMetrics.density

    for (i in 1..15) {
      val row = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
      }
      row.addView(TextView(this).apply {
        text = i.toString()
        textSize = 16f
        setTypeface(typeface, android.graphics.Typeface.BOLD)
        gravity = Gravity.CENTER
        setTextColor(cqiColor(i))
      }, LinearLayout.LayoutParams((40 * dp).toInt(), LinearLayout.LayoutParams.WRAP_CONTENT))
      val sp = Spinner(this).apply {
        adapter = ArrayAdapter(this@CqiTableActivity, android.R.layout.simple_spinner_item, resLabels).apply {
          setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
      }
      row.addView(sp, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.3f))
      val fps = numberField()
      row.addView(fps, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.8f))
      val kbps = numberField()
      row.addView(kbps, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.1f))
      box.addView(row)
      rows += Triple(sp, fps, kbps)
    }
    fill(store.loadCqiTable())

    findViewById<Button>(R.id.btn_cqi_defaults).setOnClickListener { fill(CqiProfiles.DEFAULTS) }
    findViewById<Button>(R.id.btn_cqi_save).setOnClickListener {
      val t = read()
      if (t == null) {
        Toast.makeText(this, R.string.cqi_invalid, Toast.LENGTH_LONG).show()
      } else {
        store.saveCqiTable(t)
        Toast.makeText(this, R.string.cqi_saved, Toast.LENGTH_SHORT).show()
        finish()
      }
    }
  }

  private fun numberField() = EditText(this).apply {
    inputType = InputType.TYPE_CLASS_NUMBER
    gravity = Gravity.CENTER
    importantForAutofill = View.IMPORTANT_FOR_AUTOFILL_NO
  }

  private fun fill(t: List<CqiProfile>) {
    t.forEachIndexed { i, p ->
      rows[i].first.setSelection(p.resolution.ordinal)
      rows[i].second.setText(p.fps.toString())
      rows[i].third.setText(p.kbps.toString())
    }
  }

  /** null si alguna fila no és vàlida (fps 1-60, taxa 100-50000). */
  private fun read(): List<CqiProfile>? = rows.map { (sp, f, k) ->
    val p = CqiProfile(
      StreamConfig.Resolution.entries[sp.selectedItemPosition.coerceAtLeast(0)],
      f.text.toString().toIntOrNull() ?: -1,
      k.text.toString().toIntOrNull() ?: -1,
    )
    if (!p.isValid()) return null
    p
  }

  private fun cqiColor(cqi: Int): Int = when {
    cqi <= 4 -> 0xFFD32F2F.toInt()
    cqi <= 9 -> 0xFFF9A825.toInt()
    else -> 0xFF2E7D32.toInt()
  }
}
