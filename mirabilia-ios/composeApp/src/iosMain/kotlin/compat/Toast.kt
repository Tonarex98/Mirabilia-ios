package android.widget

import android.content.Context

class Toast private constructor(private val message: String) {
    fun show() = compat.showToast(message)

    companion object {
        const val LENGTH_SHORT = 0
        const val LENGTH_LONG = 1
        fun makeText(context: Context, message: String, length: Int) = Toast(message)
    }
}
