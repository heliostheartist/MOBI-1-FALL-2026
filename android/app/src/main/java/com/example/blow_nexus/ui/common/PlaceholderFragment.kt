package com.example.blow_nexus.ui.common

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import com.example.blow_nexus.R
import com.example.blow_nexus.core.ui.ViewBindingFragment
import com.example.blow_nexus.core.ui.show
import com.example.blow_nexus.databinding.FragmentPlaceholderBinding

/**
 * Màn tạm cho phần của thành viên khác. Khi làm màn thật: tạo Fragment mới,
 * rồi đổi `android:name` của destination tương ứng trong res/navigation/nav_graph.xml.
 */
abstract class PlaceholderFragment :
    ViewBindingFragment<FragmentPlaceholderBinding>(FragmentPlaceholderBinding::inflate) {

    @get:StringRes protected abstract val titleRes: Int
    @get:StringRes protected open val primaryRes: Int? = null
    @get:StringRes protected open val secondaryRes: Int? = null
    @get:StringRes protected open val tertiaryRes: Int? = null
    protected open fun onPrimary() {}
    protected open fun onSecondary() {}
    protected open fun onTertiary() {}

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val b = binding
        b.tvTitle.setText(titleRes)
        b.tvNote.setText(R.string.placeholder_owner)
        primaryRes.let { r -> b.btnPrimary.show(r != null); r?.let(b.btnPrimary::setText) }
        secondaryRes.let { r -> b.btnSecondary.show(r != null); r?.let(b.btnSecondary::setText) }
        tertiaryRes.let { r -> b.btnTertiary.show(r != null); r?.let(b.btnTertiary::setText) }
        b.btnTertiary.setOnClickListener { onTertiary() }
        b.btnPrimary.setOnClickListener { onPrimary() }
        b.btnSecondary.setOnClickListener { onSecondary() }
    }
}
