package com.example.automation

import android.accessibilityservice.AccessibilityService
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import com.example.BartaAutoApplication
import com.example.data.ForwardChannel
import com.example.data.LogStatus
import com.example.data.MessageLogEntity
import com.example.data.RepeatMode
import com.example.data.ScheduleStatus
import com.example.data.SmsSendStatus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

object WhatsAppUiAutomationHelper {
  private val sendLabels = setOf("send", "send message", "পাঠান")
  private val voiceMarkers = listOf("voice", "mic", "audio", "record", "ভয়েস", "ভয়েস")
  private val searchMarkers = listOf("search", "খুঁজুন", "সার্চ")

  fun isSearchField(viewId: String?, hintText: String?, contentDesc: String?): Boolean {
    val combined = listOfNotNull(viewId, hintText, contentDesc).joinToString(" ").lowercase()
    return searchMarkers.any { marker -> combined.contains(marker) }
  }

  fun isVoiceNoteButton(viewId: String?, contentDesc: String?): Boolean {
    val combined = listOfNotNull(viewId, contentDesc).joinToString(" ").lowercase()
    return voiceMarkers.any { marker -> combined.contains(marker) }
  }

  fun isSendActionLabel(contentDesc: String?, text: String?): Boolean {
    val desc = contentDesc?.trim()?.lowercase().orEmpty()
    val label = text?.trim()?.lowercase().orEmpty()
    return (desc.isNotEmpty() && desc in sendLabels) || (label.isNotEmpty() && label in sendLabels)
  }

  fun shouldInputText(
    currentText: String?,
    isShowingHint: Boolean,
    hintText: String?,
    desiredText: String,
  ): Boolean {
    if (desiredText.isBlank()) return false
    if (isShowingHint) return true
    val trimmedCurrent = currentText?.trim().orEmpty()
    if (trimmedCurrent.isEmpty()) return true
    if (!hintText.isNullOrBlank() && trimmedCurrent.equals(hintText.trim(), ignoreCase = true)) {
      return true
    }
    return trimmedCurrent != desiredText.trim()
  }
}

class WhatsAppAutoSendService : AccessibilityService() {
  private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
  private val mainHandler = Handler(Looper.getMainLooper())
  @Volatile private var lastInjectedTicketId: String? = null
  @Volatile private var pendingRecheckRunnable: Runnable? = null

  override fun onServiceConnected() {
    super.onServiceConnected()
    instance = this
  }

  override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    if (event == null) return
    val pkg = event.packageName?.toString() ?: return
    processActiveWindow(pkg)
  }

  private fun processActiveWindow(pkg: String) {
    val ticket = AutoSendStateManager.getActiveTicket(this, pkg) ?: return
    val root = rootInActiveWindow ?: return
    try {
      val inputNode = findMessageInputNode(root, pkg)
      if (inputNode != null) {
        val currentText = inputNode.text?.toString()
        val isShowingHint =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) inputNode.isShowingHintText
          else false
        val hintText =
          if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) inputNode.hintText?.toString()
          else null

        val needsInput =
          WhatsAppUiAutomationHelper.shouldInputText(
            currentText = currentText,
            isShowingHint = isShowingHint,
            hintText = hintText,
            desiredText = ticket.messageText,
          )

        if (needsInput && lastInjectedTicketId != ticket.ticketId) {
          val injected = injectTextIntoNode(inputNode, ticket.messageText)
          if (injected) {
            lastInjectedTicketId = ticket.ticketId
            scheduleDelayedRecheck(pkg)
            return
          }
        }
      }

      // Confirm composer contains non-empty text before tapping Send so we never trigger voice recording.
      if (!hasNonEmptyComposerText(root, pkg, inputNode)) return

      val sendButton = findSendButton(root, pkg) ?: return
      if (!sendButton.isVisibleToUser || !sendButton.isEnabled) return

      val consumed = AutoSendStateManager.consumeTicket(this, ticket.ticketId)
      if (!consumed) return

      cancelPendingRecheck()
      lastInjectedTicketId = null

      val clicked = sendButton.performAction(AccessibilityNodeInfo.ACTION_CLICK)
      if (clicked) {
        onAutoSendSuccess(ticket)
      }
    } finally {
      @Suppress("DEPRECATION")
      root.recycle()
    }
  }

  private fun scheduleDelayedRecheck(pkg: String) {
    cancelPendingRecheck()
    val runnable = Runnable { processActiveWindow(pkg) }
    pendingRecheckRunnable = runnable
    mainHandler.postDelayed(runnable, 220L)
  }

  private fun cancelPendingRecheck() {
    pendingRecheckRunnable?.let { mainHandler.removeCallbacks(it) }
    pendingRecheckRunnable = null
  }

  private fun injectTextIntoNode(node: AccessibilityNodeInfo, messageText: String): Boolean {
    node.performAction(AccessibilityNodeInfo.ACTION_FOCUS)
    val args =
      Bundle().apply {
        putCharSequence(AccessibilityNodeInfo.ACTION_ARGUMENT_SET_TEXT_CHARSEQUENCE, messageText)
      }
    return node.performAction(AccessibilityNodeInfo.ACTION_SET_TEXT, args)
  }

  private fun findMessageInputNode(
    root: AccessibilityNodeInfo,
    pkg: String,
  ): AccessibilityNodeInfo? {
    val candidateIds =
      listOf(
        "$pkg:id/entry",
        "$pkg:id/chat_text_entry",
        "$pkg:id/input_text",
        "$pkg:id/message_input",
      )
    for (viewId in candidateIds) {
      val nodes = root.findAccessibilityNodeInfosByViewId(viewId)
      val match = nodes?.firstOrNull { it.isVisibleToUser && it.isEnabled }
      if (match != null) return match
    }
    return searchComposerEditText(root)
  }

  private fun searchComposerEditText(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
    val cls = node.className?.toString().orEmpty()
    val isEditText = node.isEditable || cls.contains("EditText", ignoreCase = true)
    if (isEditText && node.isVisibleToUser && node.isEnabled) {
      val hint =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) node.hintText?.toString() else null
      val isSearch =
        WhatsAppUiAutomationHelper.isSearchField(
          viewId = node.viewIdResourceName,
          hintText = hint,
          contentDesc = node.contentDescription?.toString(),
        )
      if (!isSearch) return node
    }
    for (i in 0 until node.childCount) {
      val child = node.getChild(i) ?: continue
      val found = searchComposerEditText(child)
      if (found != null) return found
    }
    return null
  }

  private fun hasNonEmptyComposerText(
    root: AccessibilityNodeInfo,
    pkg: String,
    cachedInputNode: AccessibilityNodeInfo? = null,
  ): Boolean {
    val targetNode = cachedInputNode ?: findMessageInputNode(root, pkg)
    if (targetNode != null) {
      val showingHint =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) targetNode.isShowingHintText
        else false
      if (!showingHint && !targetNode.text.isNullOrBlank()) {
        return true
      }
    }
    return searchEditTextWithContent(root)
  }

  private fun searchEditTextWithContent(node: AccessibilityNodeInfo): Boolean {
    val cls = node.className?.toString().orEmpty()
    if ((node.isEditable || cls.contains("EditText", ignoreCase = true)) && node.isVisibleToUser) {
      val showingHint =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) node.isShowingHintText else false
      val hint =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) node.hintText?.toString() else null
      val isSearch =
        WhatsAppUiAutomationHelper.isSearchField(
          viewId = node.viewIdResourceName,
          hintText = hint,
          contentDesc = node.contentDescription?.toString(),
        )
      if (!showingHint && !isSearch && !node.text.isNullOrBlank()) {
        return true
      }
    }
    for (i in 0 until node.childCount) {
      val child = node.getChild(i) ?: continue
      if (searchEditTextWithContent(child)) return true
    }
    return false
  }

  private fun findSendButton(root: AccessibilityNodeInfo, pkg: String): AccessibilityNodeInfo? {
    val candidateIds =
      listOf("$pkg:id/send", "$pkg:id/chat_send_button", "$pkg:id/send_button")
    for (viewId in candidateIds) {
      val byId = root.findAccessibilityNodeInfosByViewId(viewId)
      val directMatch =
        byId?.firstOrNull { node ->
          node.isClickable &&
            node.isVisibleToUser &&
            node.isEnabled &&
            !WhatsAppUiAutomationHelper.isVoiceNoteButton(
              node.viewIdResourceName,
              node.contentDescription?.toString(),
            )
        }
      if (directMatch != null) return directMatch
    }

    return findSendButtonByLabel(root)
  }

  private fun findSendButtonByLabel(node: AccessibilityNodeInfo): AccessibilityNodeInfo? {
    val isVoice =
      WhatsAppUiAutomationHelper.isVoiceNoteButton(
        node.viewIdResourceName,
        node.contentDescription?.toString(),
      )
    val isSend =
      WhatsAppUiAutomationHelper.isSendActionLabel(
        contentDesc = node.contentDescription?.toString(),
        text = node.text?.toString(),
      )
    if (!isVoice && isSend && node.isClickable && node.isVisibleToUser && node.isEnabled) {
      return node
    }
    for (i in 0 until node.childCount) {
      val child = node.getChild(i) ?: continue
      val found = findSendButtonByLabel(child)
      if (found != null) return found
    }
    return null
  }

  private fun onAutoSendSuccess(ticket: AutoSendTicket) {
    serviceScope.launch {
      val repo = BartaAutoApplication.repositoryFor(applicationContext)
      val now = System.currentTimeMillis()
      if (ticket.scheduleId > 0L) {
        val existing = repo.getScheduledMessageById(ticket.scheduleId)
        if (existing != null) {
          val updated =
            if (existing.repeatMode == RepeatMode.ONCE) {
              existing.copy(
                status = ScheduleStatus.SENT,
                isEnabled = false,
                lastRunAt = now,
              )
            } else {
              existing.copy(
                status = ScheduleStatus.PENDING,
                lastRunAt = now,
              )
            }
          repo.updateScheduledMessage(updated)
        }
      }
      val isWhatsApp =
        ticket.channel == ForwardChannel.WHATSAPP ||
          ticket.channel == ForwardChannel.WHATSAPP_BUSINESS
      if (ticket.incomingSmsId > 0L) {
        val finalStatus =
          when {
            isWhatsApp && ticket.alsoSentSms -> SmsSendStatus.SENT_BOTH
            isWhatsApp -> SmsSendStatus.SENT_WHATSAPP
            else -> SmsSendStatus.SENT_AUTO
          }
        repo.updateIncomingSmsStatus(
          id = ticket.incomingSmsId,
          status = finalStatus,
          detail = "Auto-sent via ${ticket.channel.name} Accessibility",
          targetName = ticket.recipientName,
          targetPhone = ticket.recipientPhone,
          updatedAt = now,
        )
      }
      repo.insertLog(
        MessageLogEntity(
          scheduledMessageId = ticket.scheduleId.takeIf { it > 0L },
          recipientName = ticket.recipientName,
          recipientPhone = ticket.recipientPhone,
          messageText = ticket.messageText,
          status = LogStatus.AUTO_SENT,
          detail = "Automatically sent via ${ticket.channel.name} Accessibility Service",
          timestamp = now,
        )
      )

      NotificationHelper.postSentConfirmation(
        context = applicationContext,
        notificationId = (ticket.scheduleId.takeIf { it > 0L } ?: now).toInt(),
        recipientName = ticket.recipientName,
        messagePreview = ticket.messageText,
      )

      if (ticket.autoReturnAfterSend) {
        delay(900L)
        performGlobalAction(GLOBAL_ACTION_BACK)
        delay(350L)
        performGlobalAction(GLOBAL_ACTION_BACK)
      }
    }
  }

  override fun onInterrupt() {
    cancelPendingRecheck()
    lastInjectedTicketId = null
    AutoSendStateManager.clear(this)
  }

  override fun onDestroy() {
    super.onDestroy()
    cancelPendingRecheck()
    lastInjectedTicketId = null
    if (instance === this) {
      instance = null
    }
    serviceScope.cancel()
  }

  companion object {
    @Volatile var instance: WhatsAppAutoSendService? = null
      private set
  }
}
