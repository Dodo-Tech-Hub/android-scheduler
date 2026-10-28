package io.github.dodotechhub.androidscheduler

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Bundle

/** The only place that may create a PendingIntent (enforced by PendingIntentScanTest): explicit target, immutable. */
private const val FLAGS = PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT

fun pendingBroadcast(context: Context, receiver: Class<*>, requestCode: Int, extras: Bundle? = null): PendingIntent =
    PendingIntent.getBroadcast(context, requestCode, Intent(context, receiver).apply { extras?.let(::putExtras) }, FLAGS)

fun pendingActivity(context: Context, activity: Class<*>, requestCode: Int = 0): PendingIntent =
    PendingIntent.getActivity(context, requestCode, Intent(context, activity), FLAGS)
