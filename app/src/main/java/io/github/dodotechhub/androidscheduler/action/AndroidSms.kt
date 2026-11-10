package io.github.dodotechhub.androidscheduler.action

import android.Manifest
import android.app.Activity
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.telephony.SmsManager
import androidx.core.os.bundleOf
import io.github.dodotechhub.androidscheduler.pendingBroadcast
import kotlinx.coroutines.CompletableDeferred
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

/** The first failing part decides; all parts OK means sent. */
internal fun combineSmsResults(codes: List<Int>): SendResult {
    val bad = codes.firstOrNull { it != Activity.RESULT_OK } ?: return SendResult.SENT
    return when (bad) {
        SmsManager.RESULT_ERROR_NO_SERVICE -> SendResult.NO_SERVICE
        SmsManager.RESULT_ERROR_RADIO_OFF -> SendResult.RADIO_OFF
        else -> SendResult.GENERIC
    }
}

/**
 * Sends with the default SIM. Each part gets its own explicit, immutable `PendingIntent` to [SmsSentReceiver]
 * (a manifest receiver, because `PendingIntents.kt` only builds explicit ones); results are matched to the send by id.
 */
class AndroidSms(context: Context) : SmsSender {
    private val context = context.applicationContext

    private class Pending(val parts: Int) {
        val codes = ArrayList<Int>()
        val done = CompletableDeferred<SendResult>()
    }

    override suspend fun send(number: String, text: String): SendResult {
        val sms = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) context.getSystemService(SmsManager::class.java) else @Suppress("DEPRECATION") SmsManager.getDefault()
        // divideMessage calls a phone-state API the system refuses without READ_PHONE_STATE; one short text avoids it.
        val allowed = context.checkSelfPermission(Manifest.permission.READ_PHONE_STATE) == PackageManager.PERMISSION_GRANTED
        val parts = sms.divideMessage(if (allowed) text else SmsAction.limitToOneText(text))
        val id = nextSend.incrementAndGet()
        val pending = Pending(parts.size)
        pendingSends[id] = pending
        try {
            val sent = ArrayList(parts.map { pendingBroadcast(context, SmsSentReceiver::class.java, nextCode.incrementAndGet(), bundleOf(EXTRA_SEND to id)) })
            // A refusal (permission revoked, a number the system rejects) propagates: the runner logs its class.
            sms.sendMultipartTextMessage(number, null, parts, sent, null)
            return pending.done.await()
        } finally {
            pendingSends.remove(id)
        }
    }

    companion object {
        const val EXTRA_SEND = "send"
        private val nextSend = AtomicInteger()
        private val nextCode = AtomicInteger(5000)
        private val pendingSends = ConcurrentHashMap<Int, Pending>()

        /** Called by [SmsSentReceiver] once per part. */
        fun onPartResult(sendId: Int, resultCode: Int) {
            val p = pendingSends[sendId] ?: return
            synchronized(p) {
                p.codes += resultCode
                if (p.codes.size >= p.parts) p.done.complete(combineSmsResults(p.codes))
            }
        }
    }
}

/** The system reports each part's result here. Not exported; reached only through the app's own `PendingIntent`s. */
class SmsSentReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        AndroidSms.onPartResult(intent.getIntExtra(AndroidSms.EXTRA_SEND, -1), resultCode)
    }
}
