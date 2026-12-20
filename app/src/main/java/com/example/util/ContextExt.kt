package com.example.util

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper

/**
 * Safely traverses the context hierarchy to find the enclosing Activity instance.
 */
tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
