package com.desani.zender.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.desani.zender.database.dao.AppSettingsDao
import com.desani.zender.database.dao.PairedDeviceDao
import com.desani.zender.database.dao.TransferFileDao
import com.desani.zender.database.dao.TransferHistoryDao
import com.desani.zender.database.entity.AppSettingsEntity
import com.desani.zender.database.entity.PairedDeviceEntity
import com.desani.zender.database.entity.TransferFileEntity
import com.desani.zender.database.entity.TransferHistoryEntity

@Database(
    entities = [
        TransferHistoryEntity::class,
        TransferFileEntity::class,
        PairedDeviceEntity::class,
        AppSettingsEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class ZenderDatabase : RoomDatabase() {
    abstract fun transferHistoryDao(): TransferHistoryDao
    abstract fun transferFileDao(): TransferFileDao
    abstract fun pairedDeviceDao(): PairedDeviceDao
    abstract fun appSettingsDao(): AppSettingsDao
}
