package com.alegado.reader.model

import android.content.Context
import com.alegado.reader.constant.IntentAction
import com.alegado.reader.service.DownloadService
import com.alegado.reader.utils.startService

object Download {


    fun start(context: Context, url: String, fileName: String) {
        context.startService<DownloadService> {
            action = IntentAction.start
            putExtra("url", url)
            putExtra("fileName", fileName)
        }
    }

}