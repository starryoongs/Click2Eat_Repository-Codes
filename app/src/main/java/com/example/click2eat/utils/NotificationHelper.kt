package com.example.click2eat.utils

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.click2eat.R
import com.example.click2eat.orders.OrderDetailsActivity

object NotificationHelper {

    private const val CHANNEL_ID = "order_updates"
    private const val CHANNEL_NAME = "Order Updates"

    // CREATE NOTIFICATION CHANNEL

    fun createNotificationChannel(context: Context) {

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {

            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {

                description = "Click2Eat order status notifications"

                enableVibration(true)
            }

            val manager = context.getSystemService(
                NotificationManager::class.java
            )

            manager.createNotificationChannel(channel)
        }
    }

    // DISPLAY ORDER NOTIFICATION

    fun showOrderNotification(
        context: Context,
        orderId: Long,
        restaurantName: String,
        status: String
    ) {

        createNotificationChannel(context)

        // CHECK NOTIFICATION PERMISSION

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

            if (ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                return
            }
        }

        // NOTIFICATION TITLE

        val title = when (status) {

            "Pending" ->
                "Order placed successfully!"

            "Preparing" ->
                "Your order is being prepared!"

            "Out for Delivery" ->
                "Your order is on its way!"

            "Completed" ->
                "Order completed!"

            "Cancelled" ->
                "Order cancelled"

            else ->
                "Order status updated"
        }

        // NOTIFICATION MESSAGE

        val message = when (status) {

            "Pending" ->
                "Your order #$orderId from $restaurantName has been placed."

            "Preparing" ->
                "$restaurantName is preparing your delicious meal!"

            "Out for Delivery" ->
                "Your order from $restaurantName is on its way."

            "Completed" ->
                "Your order #$orderId has been completed. Thank you for choosing Click2Eat!"

            "Cancelled" ->
                "Your order #$orderId from $restaurantName has been cancelled."

            else ->
                "Your order #$orderId is now $status."
        }

        // OPEN ORDER DETAILS WHEN NOTIFICATION IS TAPPED

        val intent = Intent(
            context,
            OrderDetailsActivity::class.java
        ).apply {

            putExtra(
                OrderDetailsActivity.EXTRA_ORDER_ID,
                orderId
            )

            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            orderId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        // BUILD NOTIFICATION

        val notification = NotificationCompat.Builder(
            context,
            CHANNEL_ID
        )
            .setSmallIcon(R.drawable.ic_order_notification)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(message)
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        // DISPLAY NOTIFICATION

        NotificationManagerCompat.from(context)
            .notify(orderId.toInt(), notification)
    }
}
