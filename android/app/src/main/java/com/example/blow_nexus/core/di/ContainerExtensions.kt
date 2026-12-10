package com.example.blow_nexus.core.di

import android.content.Context
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModel
import androidx.fragment.app.viewModels
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.blow_nexus.NexusApp

val Context.appContainer: AppContainer
    get() = (applicationContext as NexusApp).container

val Fragment.appContainer: AppContainer
    get() = requireContext().appContainer

/** Giống `by viewModels()` nhưng tự tạo ViewModel từ container: `by appViewModels { LoginViewModel(it.authRepository) }`. */
inline fun <reified VM : ViewModel> Fragment.appViewModels(
    crossinline create: (AppContainer) -> VM,
): Lazy<VM> = viewModels {
    viewModelFactory { initializer { create(requireContext().appContainer) } }
}
