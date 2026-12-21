package com.alegado.reader.ui.about

import android.content.Context
import android.util.AttributeSet
import android.widget.TextView
import androidx.preference.Preference
import androidx.preference.PreferenceViewHolder
import com.alegado.reader.R
import com.alegado.reader.constant.AppConst

/**
 * 关于页顶部的应用信息卡片：
 * 作为列表的第一项随页面一起滚动，避免固定在标题栏下方遮挡/割裂列表内容。
 */
class AboutHeaderPreference(context: Context, attrs: AttributeSet) :
    Preference(context, attrs) {

    init {
        layoutResource = R.layout.view_about_header
        isSelectable = false
        isPersistent = false
    }

    override fun onBindViewHolder(holder: PreferenceViewHolder) {
        super.onBindViewHolder(holder)
        (holder.findViewById(R.id.tv_app_name) as? TextView)?.text =
            context.getString(R.string.app_name)
        (holder.findViewById(R.id.tv_app_version) as? TextView)?.text =
            "v${AppConst.appInfo.versionName}"
        (holder.findViewById(R.id.tv_app_summary) as? TextView)?.text =
            context.getString(R.string.about_description)
    }
}
