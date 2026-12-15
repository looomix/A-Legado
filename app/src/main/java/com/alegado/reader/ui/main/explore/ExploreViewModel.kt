package com.alegado.reader.ui.main.explore

import android.app.Application
import com.alegado.reader.base.BaseViewModel
import com.alegado.reader.data.appDb
import com.alegado.reader.data.entities.BookSourcePart
import com.alegado.reader.help.config.SourceConfig
import com.alegado.reader.help.source.SourceHelp

class ExploreViewModel(application: Application) : BaseViewModel(application) {

    fun topSource(bookSource: BookSourcePart) {
        execute {
            val minXh = appDb.bookSourceDao.minOrder
            bookSource.customOrder = minXh - 1
            appDb.bookSourceDao.upOrder(bookSource)
        }
    }

    fun deleteSource(source: BookSourcePart) {
        execute {
            SourceHelp.deleteBookSource(source.bookSourceUrl)
        }
    }

}