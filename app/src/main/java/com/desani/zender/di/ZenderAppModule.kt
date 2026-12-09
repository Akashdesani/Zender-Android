package com.desani.zender.di

import android.content.Context
import androidx.room.Room
import com.desani.zender.database.ZenderDatabase
import com.desani.zender.database.dao.AppSettingsDao
import com.desani.zender.database.dao.PairedDeviceDao
import com.desani.zender.database.dao.TransferFileDao
import com.desani.zender.database.dao.TransferHistoryDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ZenderAppModule {

    @Provides
    @Singleton
    fun provideZenderDatabase(
        @ApplicationContext context: Context
    ): ZenderDatabase {
        return Room.databaseBuilder(
            context,
            ZenderDatabase::class.java,
            "zender_offline_transfers.db"
        )
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideTransferHistoryDao(db: ZenderDatabase): TransferHistoryDao = db.transferHistoryDao()

    @Provides
    fun provideTransferFileDao(db: ZenderDatabase): TransferFileDao = db.transferFileDao()

    @Provides
    fun providePairedDeviceDao(db: ZenderDatabase): PairedDeviceDao = db.pairedDeviceDao()

    @Provides
    fun provideAppSettingsDao(db: ZenderDatabase): AppSettingsDao = db.appSettingsDao()
}
