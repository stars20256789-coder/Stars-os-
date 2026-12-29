package com.example.services

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow

@Immutable
data class StarsNotificationItem(
    val key: String,
    val packageName: String,
    val appLabel: String,
    val title: String,
    val text: String,
    val postTime: Long
)

object NotificationCenterBus {
    private val _active = MutableStateFlow<List<StarsNotificationItem>>(emptyList())
    val active: StateFlow<List<StarsNotificationItem>> = _active.asStateFlow()

    private val _history = MutableStateFlow<List<StarsNotificationItem>>(emptyList())
    val history: StateFlow<List<StarsNotificationItem>> = _history.asStateFlow()

    private val _connected = MutableStateFlow(false)
    val connected: StateFlow<Boolean> = _connected.asStateFlow()

    private val _pulseEvent = MutableSharedFlow<StarsNotificationItem>(extraBufferCapacity = 8)
    val pulseEvent: SharedFlow<StarsNotificationItem> = _pulseEvent.asSharedFlow()

    internal fun setConnected(value: Boolean) {
        _connected.value = value
    }

    internal fun setActiveList(items: List<StarsNotificationItem>) {
        _active.value = items
    }

    internal fun onPosted(item: StarsNotificationItem) {
        _active.value = (listOf(item) + _active.value.filterNot { it.key == item.key }).take(40)
        _history.value = (listOf(item) + _history.value.filterNot { it.key == item.key && it.postTime == item.postTime }).take(80)
        _pulseEvent.tryEmit(item)
    }

    internal fun onRemoved(key: String) {
        _active.value = _active.value.filterNot { it.key == key }
    }

    fun clearHistory() {
        _history.value = emptyList()
    }
}

class StarsNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        NotificationCenterBus.setConnected(true)
        val list = runCatching {
            activeNotifications?.mapNotNull { mapNotification(it) } ?: emptyList()
        }.getOrDefault(emptyList())
        NotificationCenterBus.setActiveList(list.sortedByDescending { it.postTime })
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NotificationCenterBus.setConnected(false)
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        if (sbn.packageName == packageName) return
        mapNotification(sbn)?.let { NotificationCenterBus.onPosted(it) }
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        sbn ?: return
        NotificationCenterBus.onRemoved(sbn.key)
    }

    private fun mapNotification(sbn: StatusBarNotification): StarsNotificationItem? {
        val extras = sbn.notification?.extras ?: return null
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString()?.trim().orEmpty()
        if (title.isBlank() && text.isBlank()) return null
        val appLabel = runCatching {
            val ai = packageManager.getApplicationInfo(sbn.packageName, 0)
            packageManager.getApplicationLabel(ai).toString()
        }.getOrDefault(sbn.packageName)
        return StarsNotificationItem(
            key = sbn.key,
            packageName = sbn.packageName,
            appLabel = appLabel,
            title = title.ifBlank { appLabel },
            text = text,
            postTime = sbn.postTime
        )
    }
}
