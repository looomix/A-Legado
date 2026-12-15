package com.alegado.reader.help.glide

import com.bumptech.glide.Priority
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.Options
import com.bumptech.glide.load.data.DataFetcher
import com.bumptech.glide.load.model.ModelLoader
import com.bumptech.glide.load.model.ModelLoaderFactory
import com.bumptech.glide.load.model.MultiModelLoaderFactory
import com.bumptech.glide.signature.ObjectKey
import com.alegado.reader.exception.NoStackTraceException
import com.alegado.reader.model.ReadManga
import com.alegado.reader.model.analyzeRule.AnalyzeUrl
import com.alegado.reader.utils.ImageUtils
import com.script.rhino.runScriptWithContext
import kotlinx.coroutines.Job
import java.io.InputStream

class AlegadoDataUrlLoader : ModelLoader<String, InputStream> {

    override fun buildLoadData(
        model: String,
        width: Int,
        height: Int,
        options: Options
    ): ModelLoader.LoadData<InputStream>? {
        if (options.get(OkHttpModelLoader.mangaOption) == false) {
            return null
        }
        return ModelLoader.LoadData(ObjectKey(model), AlegadoDataUrlFetcher(model))
    }

    override fun handles(model: String): Boolean {
        return model.startsWith("data:")
    }

    class AlegadoDataUrlFetcher(private val model: String) : DataFetcher<InputStream> {

        private val coroutineContext = Job()

        override fun loadData(
            priority: Priority,
            callback: DataFetcher.DataCallback<in InputStream>
        ) {
            try {
                val bytes = AnalyzeUrl(
                    model, source = ReadManga.bookSource,
                    coroutineContext = coroutineContext
                ).getByteArray()
                val decoded = runScriptWithContext(coroutineContext) {
                    ImageUtils.decode(
                        model, bytes, isCover = false, ReadManga.bookSource, ReadManga.book
                    )?.inputStream()
                }
                if (decoded == null) {
                    throw NoStackTraceException("漫画图片解密失败")
                }
                callback.onDataReady(decoded)
            } catch (e: Exception) {
                callback.onLoadFailed(e)
            }
        }

        override fun cleanup() {
            // do nothing
        }

        override fun cancel() {
            coroutineContext.cancel()
        }

        override fun getDataClass(): Class<InputStream> {
            return InputStream::class.java
        }

        override fun getDataSource(): DataSource {
            return DataSource.LOCAL
        }

    }

    class Factory : ModelLoaderFactory<String, InputStream> {
        override fun build(multiFactory: MultiModelLoaderFactory): ModelLoader<String, InputStream> {
            return AlegadoDataUrlLoader()
        }

        override fun teardown() {
            // do nothing
        }
    }

}
