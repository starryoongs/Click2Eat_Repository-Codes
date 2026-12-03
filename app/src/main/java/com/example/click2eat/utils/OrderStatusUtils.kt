
package com.example.click2eat.utils

import android.widget.TextView
import androidx.core.content.ContextCompat
import com.example.click2eat.R

object OrderStatusUtils {

    fun applyStatus(textView: TextView, status: String) {

        val colorRes = when (status.trim().lowercase()) {

            "pending" -> R.color.status_pending

            "preparing" -> R.color.status_preparing

            "out for delivery" -> R.color.status_delivery

            "cancelled" -> R.color.status_cancelled

            "completed" -> R.color.status_completed

            else -> R.color.click_text
        }

        textView.text = "Status: $status"

        textView.setTextColor(
            ContextCompat.getColor(
                textView.context,
                colorRes
            )
        )
    }
}
