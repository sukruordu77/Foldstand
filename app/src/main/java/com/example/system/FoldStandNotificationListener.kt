package com.example.system

import android.app.Notification
import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class ActiveNotificationApp(
    val packageName: String,
    val count: Int,
    val iconBitmap: ImageBitmap?,
    val postTime: Long
)

data class NotificationFeedState(
    val isServiceConnected: Boolean = false,
    val apps: List<ActiveNotificationApp> = emptyList(),
    val overflowCount: Int = 0
)

object NotificationIconStore {
    private val _feedState = MutableStateFlow(NotificationFeedState())
    val feedState: StateFlow<NotificationFeedState> = _feedState.asStateFlow()

    internal fun update(state: NotificationFeedState) {
        _feedState.value = state
    }

    fun isNotificationAccessEnabled(context: Context): Boolean {
        val enabledListeners = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners"
        ) ?: return false
        val flatComponent = ComponentName(
            context,
            FoldStandNotificationListener::class.java
        ).flattenToString()
        return enabledListeners.split(':').any { entry ->
            entry.equals(flatComponent, ignoreCase = true) ||
                entry.contains(context.packageName, ignoreCase = true)
        }
    }
}

/**
 * Listens to active status bar notifications and extracts only the monochrome
 * small notification icons and per-app counts for the AMOLED AOD clock strip.
 */
class FoldStandNotificationListener : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        refreshActiveNotifications(connected = true)
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NotificationIconStore.update(NotificationFeedState(isServiceConnected = false))
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        refreshActiveNotifications(connected = true)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        refreshActiveNotifications(connected = true)
    }

    private fun refreshActiveNotifications(connected: Boolean) {
        val rawList = try {
            activeNotifications?.toList().orEmpty()
        } catch (_: SecurityException) {
            emptyList()
        } catch (_: Exception) {
            emptyList()
        }

        val filtered = rawList.filter { sbn ->
            val flags = sbn.notification.flags
            val isGroupSummary = (flags and Notification.FLAG_GROUP_SUMMARY) != 0
            val isOwnApp = sbn.packageName == packageName
            val isOngoingSystem = sbn.isOngoing &&
                sbn.notification.category != Notification.CATEGORY_CALL &&
                sbn.notification.category != Notification.CATEGORY_TRANSPORT
            !isGroupSummary && !isOwnApp && !isOngoingSystem
        }

        val grouped = filtered.groupBy { it.packageName }
        val sortedApps = grouped.entries
            .map { (pkg, sbns) ->
                val latest = sbns.maxByOrNull { it.postTime } ?: sbns.first()
                val bitmap = extractSmallIconBitmap(latest)
                ActiveNotificationApp(
                    packageName = pkg,
                    count = sbns.size,
                    iconBitmap = bitmap,
                    postTime = latest.postTime
                )
            }
            .sortedByDescending { it.postTime }

        val maxVisible = 5
        val visible = sortedApps.take(maxVisible)
        val overflow = (sortedApps.size - maxVisible).coerceAtLeast(0)

        NotificationIconStore.update(
            NotificationFeedState(
                isServiceConnected = connected,
                apps = visible,
                overflowCount = overflow
            )
        )
    }

    private fun extractSmallIconBitmap(sbn: StatusBarNotification): ImageBitmap? {
        val smallIcon = sbn.notification.smallIcon ?: return null
        return try {
            val drawable = smallIcon.loadDrawable(this) ?: return null
            drawableToImageBitmap(drawable, sizePx = 72)
        } catch (_: Exception) {
            null
        }
    }

    private fun drawableToImageBitmap(drawable: Drawable, sizePx: Int): ImageBitmap {
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, canvas.width, canvas.height)
        drawable.draw(canvas)
        return bitmap.asImageBitmap()
    }
}
