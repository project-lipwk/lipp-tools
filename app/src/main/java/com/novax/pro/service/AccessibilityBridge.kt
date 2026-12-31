package com.novax.pro.service
import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
class AccessibilityBridge : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {}
    override fun onInterrupt() {}
}
