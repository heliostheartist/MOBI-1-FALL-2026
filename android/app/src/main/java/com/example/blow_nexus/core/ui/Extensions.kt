package com.example.blow_nexus.core.ui

import android.content.Context
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

fun View.hideKeyboard() {
    val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
    imm.hideSoftInputFromWindow(windowToken, 0)
}

/** Chạy block khi view ở trạng thái STARTED, tự hủy khi STOPPED. */
fun LifecycleOwner.launchWhenStarted(block: suspend CoroutineScope.() -> Unit) {
    lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED, block) }
}

fun Fragment.viewLaunch(block: suspend CoroutineScope.() -> Unit) = viewLifecycleOwner.launchWhenStarted(block)

fun View.show(visible: Boolean) { visibility = if (visible) View.VISIBLE else View.GONE }
