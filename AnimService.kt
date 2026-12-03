package bench.anim

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.AccessibilityServiceInfo
import android.os.Bundle
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import java.util.concurrent.atomic.AtomicInteger

data class Schedule(
    val animIndex: Int,
    val fireAtSecond: Int,
    val enabled: Boolean = true,
)

class AnimService : AccessibilityService() {

    companion object {
        @Volatile var pendingSchedule: List<Schedule> = emptyList()
    }

    private val lastSecond = AtomicInteger(-1)
    private var chatField: AccessibilityNodeInfo? = null

    override fun onServiceConnected() {
        val info = AccessibilityServiceInfo().apply {
            eventTypes = AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED or
                         AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED
            feedbackType = AccessibilityServiceInfo.FEEDBACK_GENERIC
            flags = AccessibilityServiceInfo.FLAG_REPORT_VIEW_IDS or
                    AccessibilityServiceInfo.FLAG_RETRIEVE_INTERACTIVE_WINDOWS
        }
        serviceInfo = info
    }

    fun onTimerTick(second: Int) {
        if (second == lastSecond.get()) return
        lastSecond.set(second)
        val due = pendingSchedule.filter { it.fireAtSecond == second }
        due.forEach { fire(it) }
    }

    private fun fire(s: Schedule) {
        val field = findChatField() ?: return
        val cmd = "/anim ${s.animIndex}"
        field.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
        val args = Bundle().apply {
            putCharSequence(
                AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, cmd
            )
        }
        field.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
        val send = rootInActiveWindow?.findAccessibilityNodeInfosByText("отправить")
        send?.firstOrNull()?.performAction(AccessibilityNodeInfo.ACTION_CLICK)
    }

    private fun findChatField(): AccessibilityNodeInfo? {
        chatField?.let { if (it.refresh()) return it }
        val root = rootInActiveWindow ?: return null
        val editables = mutableListOf<AccessibilityNodeInfo>()
        collectEditable(root, editables)
        chatField = editables.lastOrNull()
        return chatField
    }

    private fun collectEditable(n: AccessibilityNodeInfo, out: MutableList<AccessibilityNodeInfo>) {
        if (n.isEditable) out.add(n)
        for (i in 0 until n.childCount) n.getChild(i)?.let { collectEditable(it, out) }
    }

    override fun onAccessibilityEvent(e: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onDestroy() {
        chatField = null
        super.onDestroy()
    }
}
