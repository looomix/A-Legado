package com.alegado.reader.exception

import com.alegado.reader.R
import splitties.init.appCtx

class NoBooksDirException: NoStackTraceException(appCtx.getString(R.string.no_books_dir))