package com.alegado.reader

import android.app.Application
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.ActivityInfo
import android.content.pm.ApplicationInfo
import android.content.res.Configuration
import android.os.Build
import android.os.StrictMode
import com.github.liuyueyi.quick.transfer.constants.TransType
import com.jeremyliao.liveeventbus.LiveEventBus
import com.jeremyliao.liveeventbus.logger.DefaultLogger
import com.script.rhino.ReadOnlyJavaObject
import com.script.rhino.RhinoScriptEngine
import com.script.rhino.RhinoWrapFactory
import com.alegado.reader.base.AppContextWrapper
import com.alegado.reader.constant.AppConst.channelIdDownload
import com.alegado.reader.constant.AppConst.channelIdReadAloud
import com.alegado.reader.constant.AppConst.channelIdWeb
import com.alegado.reader.constant.AppConst.channelIdCheckSource
import com.alegado.reader.constant.PreferKey
import com.alegado.reader.data.appDb
import com.alegado.reader.data.entities.Book
import com.alegado.reader.data.entities.BookChapter
import com.alegado.reader.data.entities.BookSource
import com.alegado.reader.data.entities.HttpTTS
import com.alegado.reader.data.entities.RssSource
import com.alegado.reader.data.entities.rule.BookInfoRule
import com.alegado.reader.data.entities.rule.ContentRule
import com.alegado.reader.data.entities.rule.ExploreRule
import com.alegado.reader.data.entities.rule.SearchRule
import com.alegado.reader.help.AppFreezeMonitor
import com.alegado.reader.help.CacheManager
import com.alegado.reader.help.webView.WebViewPool
import android.content.ComponentCallbacks2
import com.alegado.reader.help.AppWebDav
import com.alegado.reader.help.CrashHandler
import com.alegado.reader.help.DefaultData
import com.alegado.reader.help.DispatchersMonitor
import com.alegado.reader.help.LifecycleHelp
import com.alegado.reader.help.RuleBigDataHelp
import com.alegado.reader.help.book.BookHelp
import com.alegado.reader.help.config.AppConfig
import com.alegado.reader.help.config.ReadBookConfig
import com.alegado.reader.help.config.ThemeConfig.applyDayNight
import com.alegado.reader.help.config.ThemeConfig.applyDayNightInit
import com.alegado.reader.help.coroutine.Coroutine
import com.alegado.reader.help.font.BundledFonts
import com.alegado.reader.help.http.Cronet
import com.alegado.reader.help.http.ObsoleteUrlFactory
import com.alegado.reader.help.http.okHttpClient
import com.alegado.reader.help.rhino.NativeBaseSource
import com.alegado.reader.help.source.SourceHelp
import com.alegado.reader.help.storage.Backup
import com.alegado.reader.model.BookCover
import com.alegado.reader.model.ImageProvider
import com.alegado.reader.model.ReadBook
import com.alegado.reader.utils.ChineseUtils
import com.alegado.reader.utils.LogUtils
import com.alegado.reader.utils.defaultSharedPreferences
import com.alegado.reader.utils.getPrefBoolean
import com.alegado.reader.utils.isDebuggable
import kotlinx.coroutines.launch
import org.chromium.base.ThreadUtils
import splitties.init.appCtx
import splitties.systemservices.notificationManager
import java.net.URL
import java.util.concurrent.TimeUnit
import java.util.logging.Level

class App : Application() {

    private lateinit var oldConfig: Configuration

    override fun onCreate() {
        super.onCreate()
        CrashHandler(this)
        if (isDebuggable) {
            ThreadUtils.setThreadAssertsDisabledForTesting(true)
        }
        if (BuildConfig.DEBUG) {
            enableStrictMode()
        }
        oldConfig = Configuration(resources.configuration)
        applyDayNightInit(this)
        registerActivityLifecycleCallbacks(LifecycleHelp)
        defaultSharedPreferences.registerOnSharedPreferenceChangeListener(AppConfig)
        Coroutine.async {
            LogUtils.init(this@App)
            LogUtils.d("App", "onCreate")
            LogUtils.logDeviceInfo()
            createNotificationChannels()
            LiveEventBus.config()
                .lifecycleObserverAlwaysActive(true)
                .autoClear(false)
                .enableLogger(BuildConfig.DEBUG || AppConfig.recordLog)
                .setLogger(EventLogger())
            DefaultData.upVersion()
            URL.setURLStreamHandlerFactory(ObsoleteUrlFactory(okHttpClient))
            launch { installGmsTlsProvider(appCtx) }
            initRhino()
            //初始化封面
            BookCover.toString()
            //清除过期数据
            appDb.cacheDao.clearDeadline(System.currentTimeMillis())
            if (getPrefBoolean(PreferKey.autoClearExpired, true)) {
                val clearTime = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(1)
                appDb.searchBookDao.clearExpired(clearTime)
            }
            //初始化简繁转换引擎
            when (AppConfig.chineseConverterType) {
                1 -> {
                    ChineseUtils.fixT2sDict()
                    ChineseUtils.preLoad(true, TransType.TRADITIONAL_TO_SIMPLE)
                }

                2 -> ChineseUtils.preLoad(true, TransType.SIMPLE_TO_TRADITIONAL)
            }
        }
    }

    /**
     * 首屏渲染之后再执行的非关键初始化/清理任务：
     * 字体解包、缓存清理、预下载、同步等均延后到主界面显示后执行，缩短冷启动时间。
     */
    fun runDeferredInit() {
        if (!deferredInitStarted.compareAndSet(false, true)) return
        Coroutine.async {
            kotlin.runCatching { Cronet.preDownload() }
            kotlin.runCatching { RuleBigDataHelp.clearInvalid() }
            kotlin.runCatching { BookHelp.clearInvalidCache() }
            kotlin.runCatching { Backup.clearCache() }
            kotlin.runCatching { ReadBookConfig.clearBgAndCache() }
            //解包内置开源字体到字体目录（仅首次或字体包升级时执行）
            kotlin.runCatching { BundledFonts.ensureInstalled(this@App) }
            //调整排序序号
            kotlin.runCatching { SourceHelp.adjustSortNumber() }
            kotlin.runCatching { AppFreezeMonitor.init(this@App) }
            kotlin.runCatching { DispatchersMonitor.init() }
            // 无条件预热 WebDAV 配置加载，避免未开启进度同步时首个调用方拿到未初始化的状态
            kotlin.runCatching { AppWebDav.isOk }
            //同步阅读记录
            if (AppConfig.syncBookProgress) {
                kotlin.runCatching { AppWebDav.downloadAllBookProgress() }
            }
        }.onError {
            LogUtils.e("App", "deferred init error: ${it.localizedMessage}")
        }
    }

    /**
     * 仅 Debug 生效：磁盘/网络与资源泄漏检测，只记录日志，不改变 Release 行为。
     */
    private fun enableStrictMode() {
        StrictMode.setThreadPolicy(
            StrictMode.ThreadPolicy.Builder()
                .detectDiskReads()
                .detectDiskWrites()
                .detectNetwork()
                .penaltyLog()
                .build()
        )
        StrictMode.setVmPolicy(
            StrictMode.VmPolicy.Builder()
                .detectLeakedClosableObjects()
                .penaltyLog()
                .build()
        )
    }

    override fun onTrimMemory(level: Int) {
        super.onTrimMemory(level)
        if (level >= ComponentCallbacks2.TRIM_MEMORY_RUNNING_LOW) {
            kotlin.runCatching { WebViewPool.trimMemory() }
            kotlin.runCatching { ReadBook.trimMemory() }
            kotlin.runCatching { CacheManager.clearMemoryCache() }
            kotlin.runCatching { ImageProvider.bitmapLruCache.trimToSize(ImageProvider.bitmapLruCache.maxSize() / 2) }
        }
    }

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(AppContextWrapper.wrap(base))
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        val diff = newConfig.diff(oldConfig)
        if ((diff and ActivityInfo.CONFIG_UI_MODE) != 0) {
            applyDayNight(this)
        }
        oldConfig = Configuration(newConfig)
    }

    /**
     * 尝试在安装了GMS的设备上(GMS或者MicroG)使用GMS内置的Conscrypt
     * 作为首选JCE提供程序，而使Okhttp在低版本Android上
     * 能够启用TLSv1.3
     * https://f-droid.org/zh_Hans/2020/05/29/android-updates-and-tls-connections.html
     * https://developer.android.google.cn/reference/javax/net/ssl/SSLSocket
     *
     * @param context
     * @return
     */
    private fun installGmsTlsProvider(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            return
        }
        try {
            val gmsPackageName = "com.google.android.gms"
            val appInfo = packageManager.getApplicationInfo(gmsPackageName, 0)
            if ((appInfo.flags and ApplicationInfo.FLAG_SYSTEM) == 0) {
                return
            }
            val gms = context.createPackageContext(
                gmsPackageName,
                CONTEXT_INCLUDE_CODE or CONTEXT_IGNORE_SECURITY
            )
            gms.classLoader
                .loadClass("com.google.android.gms.common.security.ProviderInstallerImpl")
                .getMethod("insertProvider", Context::class.java)
                .invoke(null, gms)
        } catch (e: java.lang.Exception) {
            e.printStackTrace()
        }
    }

    /**
     * 创建通知ID
     */
    private fun createNotificationChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val downloadChannel = NotificationChannel(
            channelIdDownload,
            getString(R.string.action_download),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            enableLights(false)
            enableVibration(false)
            setSound(null, null)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        val readAloudChannel = NotificationChannel(
            channelIdReadAloud,
            getString(R.string.read_aloud),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            enableLights(false)
            enableVibration(false)
            setSound(null, null)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        val webChannel = NotificationChannel(
            channelIdWeb,
            getString(R.string.web_service),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            enableLights(false)
            enableVibration(false)
            setSound(null, null)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        val checkSourceChannel = NotificationChannel(
            channelIdCheckSource,
            getString(R.string.check_book_source),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            enableLights(false)
            enableVibration(false)
            setSound(null, null)
            lockscreenVisibility = Notification.VISIBILITY_PUBLIC
        }

        //向notification manager 提交channel
        notificationManager.createNotificationChannels(
            listOf(
                downloadChannel,
                readAloudChannel,
                webChannel,
                checkSourceChannel
            )
        )
    }

    private fun initRhino() {
        RhinoScriptEngine
        RhinoWrapFactory.register(BookSource::class.java, NativeBaseSource.factory)
        RhinoWrapFactory.register(RssSource::class.java, NativeBaseSource.factory)
        RhinoWrapFactory.register(HttpTTS::class.java, NativeBaseSource.factory)
        RhinoWrapFactory.register(ExploreRule::class.java, ReadOnlyJavaObject.factory)
        RhinoWrapFactory.register(SearchRule::class.java, ReadOnlyJavaObject.factory)
        RhinoWrapFactory.register(BookInfoRule::class.java, ReadOnlyJavaObject.factory)
        RhinoWrapFactory.register(ContentRule::class.java, ReadOnlyJavaObject.factory)
        RhinoWrapFactory.register(BookChapter::class.java, ReadOnlyJavaObject.factory)
        RhinoWrapFactory.register(Book.ReadConfig::class.java, ReadOnlyJavaObject.factory)
    }

    class EventLogger : DefaultLogger() {

        override fun log(level: Level, msg: String) {
            super.log(level, msg)
            LogUtils.d(TAG, msg)
        }

        override fun log(level: Level, msg: String, th: Throwable?) {
            super.log(level, msg, th)
            LogUtils.d(TAG, "$msg\n${th?.stackTraceToString()}")
        }

        companion object {
            private const val TAG = "[LiveEventBus]"
        }
    }

    companion object {
        private val deferredInitStarted = java.util.concurrent.atomic.AtomicBoolean(false)

        init {
            if (BuildConfig.DEBUG) {
                System.setProperty("kotlinx.coroutines.debug", "on")
            }
        }
    }

}
