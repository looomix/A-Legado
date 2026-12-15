package com.alegado.reader.ui.book.import.remote

import android.app.Application
import com.alegado.reader.base.BaseViewModel
import com.alegado.reader.data.appDb
import com.alegado.reader.data.entities.Server

class ServersViewModel(application: Application): BaseViewModel(application) {


    fun delete(server: Server) {
        execute {
            appDb.serverDao.delete(server)
        }
    }

}