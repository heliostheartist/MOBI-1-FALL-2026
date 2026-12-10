package com.example.blow_nexus.ui.welcome

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.navigation.fragment.findNavController
import com.example.blow_nexus.R
import com.example.blow_nexus.core.ui.ViewBindingFragment
import com.example.blow_nexus.databinding.FragmentWelcomeBinding

class WelcomeFragment : ViewBindingFragment<FragmentWelcomeBinding>(FragmentWelcomeBinding::inflate) {
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        binding.btnLogin.setOnClickListener {
            findNavController().navigate(R.id.loginFragment, bundleOf("isAdmin" to false))
        }
    }
}
