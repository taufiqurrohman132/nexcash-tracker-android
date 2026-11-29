package com.monic.app.core.notification

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentResolver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.net.Uri
import android.os.Build
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.monic.app.MainActivity
import com.monic.app.R
import com.monic.app.core.i18n.withAppLocale
import com.monic.app.core.notification.NotificationHelper.Companion.EXTRA_DESTINATION
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

/**
 * Pembungkus sistem notifikasi: channel, cek izin, dan kirim notifikasi lokal.
 *
 * Sengaja **tidak** tahu apa pun tentang `BudgetAlert` — pemanggil mengirim teks jadi, sehingga
 * helper ini netral dipakai untuk alert budget maupun reminder harian. Helper juga yang menentukan
 * tujuan navigasi saat notifikasi di-tap (lihat [EXTRA_DESTINATION]).
 *
 * Panggil [ensureChannels] sekali saat aplikasi start (`MyApps.onCreate`) — tanpa channel,
 * `notify()` gagal diam-diam di API 26+.
 */
class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context,
) {

    fun ensureChannels() {
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        // Nama channel tampil ke user, jadi harus mengikuti bahasa aplikasi —
        // Application context tidak ikut berbahasa, jadi di-wrap dulu.
        val localizedContext = context.withAppLocale()

        // 1. Ambil URI dari file suara di folder raw menggunakan Resource ID yang valid
        val soundUri = getSoundUri()

        val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_NOTIFICATION)
                .build()

        // Hapus channel lama yang sempat mengunci konfigurasi suara tidak valid
        manager.deleteNotificationChannel(LEGACY_CHANNEL_BUDGET_ALERT)
        manager.deleteNotificationChannel(LEGACY_CHANNEL_REMINDER)

        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_BUDGET_ALERT,
                localizedContext.getString(R.string.core_channel_budget_alert_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                setSound(soundUri, audioAttributes)
                enableVibration(true)
            },
        )
        manager.createNotificationChannel(
            NotificationChannel(
                CHANNEL_REMINDER,
                localizedContext.getString(R.string.core_channel_reminder_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                setSound(soundUri, audioAttributes)
                enableVibration(true)
            },
        )
    }

    private fun getSoundUri(): Uri =
        Uri.parse("${ContentResolver.SCHEME_ANDROID_RESOURCE}://${context.packageName}/${R.raw.warm_success_notification}")

    /**
     * true kalau notifikasi benar-benar akan sampai. Di API 33+ izin POST_NOTIFICATIONS harus
     * diberikan, kalau tidak `notify()` gagal tanpa pesan — jadi dicek sebelum mencatat riwayat,
     * supaya alert tidak hilang percuma (akan dikirim lagi setelah izin diberikan).
     */
    fun canPost(): Boolean {
        if (!NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            return ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        }
        return true
    }

    /**
     * Kirim notifikasi. [id] menentukan notifikasi mana yang ditimpa — pakai kunci anti-spam
     * yang sudah di-hash agar alert yang sama menimpa dirinya sendiri, bukan menumpuk.
     */
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun post(
        id: Int,
        channelId: String,
        title: String,
        body: String,
        destination: String,
        categoryId: String? = null,
        budgetId: String? = null,
    ) {
        if (!canPost()) return

        val contentIntent = PendingIntent.getActivity(
            context,
            id,
            Intent(context, MainActivity::class.java).apply {
                putExtra(EXTRA_DESTINATION, destination)
                if (categoryId != null) putExtra(EXTRA_CATEGORY_ID, categoryId)
                if (budgetId != null) putExtra(EXTRA_BUDGET_ID, budgetId)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val soundUri = getSoundUri()
        val notification = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(R.drawable.ic_notification_monic)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setContentIntent(contentIntent)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSound(soundUri)
                .build()

        NotificationManagerCompat.from(context).notify(id, notification)
    }

    companion object {
        private const val LEGACY_CHANNEL_BUDGET_ALERT = "budget_alert"
        private const val LEGACY_CHANNEL_REMINDER = "daily_reminder"

        const val CHANNEL_BUDGET_ALERT = "budget_alert_v2"
        const val CHANNEL_REMINDER = "daily_reminder_v2"

        /** Extra intent yang menentukan layar tujuan setelah notifikasi di-tap. */
        const val EXTRA_DESTINATION =
            "com.monic.app.EXTRA_NOTIFICATION_DESTINATION"

        /** Extra intent opsional untuk ID kategori tujuan. */
        const val EXTRA_CATEGORY_ID =
            "com.monic.app.EXTRA_CATEGORY_ID"

        /** Extra intent opsional untuk ID anggaran tujuan. */
        const val EXTRA_BUDGET_ID =
            "com.monic.app.EXTRA_BUDGET_ID"

        /** Nilai [EXTRA_DESTINATION] untuk notifikasi apa pun — layar daftar notifikasi. */
        const val DEST_NOTIFICATIONS = "notifications"

        /** Nilai [EXTRA_DESTINATION] untuk pengingat mencatat transaksi baru. */
        const val DEST_ADD_TRANSACTION = "add_transaction"

        /** Nilai [EXTRA_DESTINATION] untuk peringatan anggaran -> detail kategori. */
        const val DEST_CATEGORY_DETAIL = "category_detail"

        /** Nilai [EXTRA_DESTINATION] untuk peringatan anggaran -> ubah anggaran. */
        const val DEST_BUDGET_DETAIL = "budget_detail"

        /** Nilai [EXTRA_DESTINATION] untuk riwayat transaksi (mis. pencatatan berulang). */
        const val DEST_TRANSACTIONS = "transactions"
    }
}
