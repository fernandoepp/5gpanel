package com.som5g

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Des d'Android 15 les apps es dibuixen de vora a vora: sense això, els controls queden sota la
 * càmera frontal (forat de la pantalla) i sota la barra de navegació. Afegeix al padding original
 * de la vista el que ocupen les barres del sistema, el forat de la càmera i el teclat.
 */
fun View.padForSystemBars() {
  val l = paddingLeft
  val t = paddingTop
  val r = paddingRight
  val b = paddingBottom
  ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
    val i = insets.getInsets(
      WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout() or WindowInsetsCompat.Type.ime()
    )
    v.setPadding(l + i.left, t + i.top, r + i.right, b + i.bottom)
    insets
  }
  ViewCompat.requestApplyInsets(this)
}
