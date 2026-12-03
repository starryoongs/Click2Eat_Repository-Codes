package com.example.click2eat.orders

import android.content.Context
import android.util.Log
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.WorkManager
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.ExistingWorkPolicy
import androidx.work.workDataOf
import com.example.click2eat.utils.NotificationHelper
import java.util.concurrent.TimeUnit

class OrderStatusWorker(
    context: Context,
    workerParams: WorkerParameters
) : Worker(context, workerParams) {

    override fun doWork(): Result {

        val userId = inputData.getLong("user_id", -1L)

        val orderId = inputData.getLong("order_id", -1L)

        val expectedStatus =
            inputData.getString("expected_status")
                ?: return Result.failure()

        if (userId <= 0L || orderId <= 0L) {
            return Result.failure()
        }

        return try {

            val repository =
                OrderRepository(applicationContext)

            // UPDATE ORDER STATUS IN SQLITE

            repository.refreshStatuses(userId)

            // RETRIEVE UPDATED ORDER

            val order = repository.getOrder(
                userId,
                orderId
            ) ?: return Result.success()

            // DO NOT NOTIFY CANCELLED ORDERS

            if (order.status == "Cancelled") {
                return Result.success()
            }

            // SEND NOTIFICATION ONLY FOR THE CURRENT STATUS

            if (order.status == expectedStatus) {

                NotificationHelper.showOrderNotification(
                    context = applicationContext,
                    orderId = order.id,
                    restaurantName = order.restaurantName,
                    status = order.status
                )
            }

            Result.success()

        } catch (e: Exception) {

            Log.e(
                "OrderStatusWorker",
                "Unable to update order status",
                e
            )

            Result.retry()
        }
    }

    companion object {

        // SCHEDULE ORDER STATUS NOTIFICATIONS

        fun scheduleNotifications(
            context: Context,
            userId: Long,
            orderId: Long
        ) {

            scheduleStatus(
                context,
                userId,
                orderId,
                "Preparing",
                OrderRepository.PREPARING_AFTER_MS
            )

            scheduleStatus(
                context,
                userId,
                orderId,
                "Out for Delivery",
                OrderRepository.DELIVERY_AFTER_MS
            )

            scheduleStatus(
                context,
                userId,
                orderId,
                "Completed",
                OrderRepository.COMPLETED_AFTER_MS
            )
        }

        // SCHEDULE INDIVIDUAL STATUS

        private fun scheduleStatus(
            context: Context,
            userId: Long,
            orderId: Long,
            status: String,
            delayMillis: Long
        ) {

            val request =
                OneTimeWorkRequestBuilder<OrderStatusWorker>()

                    .setInitialDelay(
                        delayMillis,
                        TimeUnit.MILLISECONDS
                    )

                    .setInputData(
                        workDataOf(
                            "user_id" to userId,
                            "order_id" to orderId,
                            "expected_status" to status
                        )
                    )

                    .addTag("order_$orderId")

                    .build()

            WorkManager.getInstance(context)
                .enqueueUniqueWork(
                    "order_${orderId}_$status",
                    ExistingWorkPolicy.KEEP,
                    request
                )
        }

        // CANCEL SCHEDULED NOTIFICATIONS

        fun cancelNotifications(
            context: Context,
            orderId: Long
        ) {

            WorkManager.getInstance(context)
                .cancelAllWorkByTag("order_$orderId")
        }
    }
}
