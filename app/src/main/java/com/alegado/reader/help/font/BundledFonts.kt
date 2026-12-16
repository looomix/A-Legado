package com.alegado.reader.help.font

import android.content.Context
import com.alegado.reader.constant.AppLog
import com.alegado.reader.utils.FileUtils
import com.alegado.reader.utils.externalFiles
import com.alegado.reader.utils.getPrefInt
import com.alegado.reader.utils.putPrefInt
import java.io.File

/**
 * 内置开源字体引导。
 *
 * 应用内置的开源字体放在 assets/font 下，首次启动（或字体包升级）时解包到
 * 外部字体目录，从而直接出现在「阅读界面 - 字体」列表中，无需用户手动导入。
 * 全部字体均为 SIL Open Font License 1.1 / 见 assets/字体说明.md
 */
object BundledFonts {

    private const val ASSET_DIR = "font"
    private const val TARGET_DIR = "font"
    private const val PREF_KEY = "bundledFontsVersion"
    private const val CURRENT_VERSION = 1

    fun ensureInstalled(context: Context) {
        try {
            if (context.getPrefInt(PREF_KEY, 0) >= CURRENT_VERSION) {
                return
            }
            val targetDir = File(FileUtils.getPath(context.externalFiles, TARGET_DIR))
            if (!targetDir.exists() && !targetDir.mkdirs()) {
                return
            }
            val names = context.assets.list(ASSET_DIR).orEmpty()
            names.forEach { name ->
                if (!name.endsWith(".ttf", true) && !name.endsWith(".otf", true)) {
                    return@forEach
                }
                val target = File(targetDir, name)
                if (target.exists() && target.length() > 0L) {
                    return@forEach
                }
                context.assets.open("$ASSET_DIR/$name").use { input ->
                    target.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
            }
            context.putPrefInt(PREF_KEY, CURRENT_VERSION)
        } catch (e: Exception) {
            AppLog.put("内置字体解包失败\n${e.localizedMessage}", e)
        }
    }
}
