package com.alegado.reader.lib.prefs

import android.app.Dialog
import android.widget.ListView
import android.os.Bundle
import android.view.Gravity
import android.view.WindowManager
import androidx.appcompat.app.AlertDialog
import androidx.core.view.forEach
import androidx.preference.ListPreference
import androidx.preference.ListPreferenceDialogFragmentCompat
import com.alegado.reader.R
import com.alegado.reader.help.config.AppConfig
import com.alegado.reader.lib.theme.accentColor
import com.alegado.reader.lib.theme.filletBackground
import com.alegado.reader.utils.applyTint
import com.alegado.reader.utils.dpToPx

class ListPreferenceDialog : ListPreferenceDialogFragmentCompat() {

    companion object {

        fun newInstance(key: String?): ListPreferenceDialog {
            val fragment = ListPreferenceDialog()
            val b = Bundle(1)
            b.putString(ARG_KEY, key)
            fragment.arguments = b
            return fragment
        }

    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        dialog.window?.setBackgroundDrawable(requireContext().filletBackground)
        dialog.window?.decorView?.post {
            (dialog as AlertDialog).run {
                getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(accentColor)
                getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(accentColor)
                getButton(AlertDialog.BUTTON_NEUTRAL)?.setTextColor(accentColor)
                val checkedIndex = (preference as? ListPreference)?.let { p ->
                    p.findIndexOfValue(p.value)
                } ?: -1
                listView?.let { lv ->
                    lv.choiceMode = ListView.CHOICE_MODE_SINGLE
                    val itemCount = lv.adapter?.count ?: 0
                    if (checkedIndex in 0 until itemCount) {
                        lv.setItemChecked(checkedIndex, true)
                        lv.post {
                            // 语言项较多时自动滚动到当前选中项附近，避免用户反复滑动查找
                            val offset = (lv.height / 3).coerceAtLeast(0)
                            if (checkedIndex < lv.count) {
                                lv.setSelectionFromTop(checkedIndex, offset)
                            }
                        }
                    }
                    lv.forEach {
                        it.applyTint(accentColor)
                    }
                }
            }
        }
        return dialog
    }

    override fun onStart() {
        super.onStart()
        if (AppConfig.isEInkMode) {
            dialog?.window?.let {
                it.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
                val attr = it.attributes
                attr.dimAmount = 0.0f
                attr.windowAnimations = 0
                it.attributes = attr
                it.setBackgroundDrawableResource(R.color.transparent)
                when (attr.gravity) {
                    Gravity.TOP -> it.decorView.setBackgroundResource(R.drawable.bg_eink_border_bottom)
                    Gravity.BOTTOM -> it.decorView.setBackgroundResource(R.drawable.bg_eink_border_top)
                    else -> {
                        val padding = 2.dpToPx();
                        it.decorView.setPadding(padding, padding, padding, padding)
                        it.decorView.setBackgroundResource(R.drawable.bg_eink_border_dialog)
                    }
                }
            }
        }
    }

}