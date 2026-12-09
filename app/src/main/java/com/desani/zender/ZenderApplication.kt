package com.desani.zender

import android.app.Application
import com.desani.zender.database.dao.TransferFileDao
import com.desani.zender.database.dao.TransferHistoryDao
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class ZenderApplication : Application() {

    @Inject lateinit var transferHistoryDao: TransferHistoryDao
    @Inject lateinit var transferFileDao: TransferFileDao

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // Recover any incomplete transfer history records from prior process termination
        appScope.launch {
            runCatching {
                transferHistoryDao.markInterruptedTransfersAsFailed(
                    "Interrupted by prior application or OS restart"
                )
                transferFileDao.recoverIncompleteQueueOnStartup(
                    "Paused after app restart — reconnect to peer to resume at verified chunk offset"
                )
            }
        }
    }
}
