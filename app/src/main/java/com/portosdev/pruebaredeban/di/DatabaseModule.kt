package com.portosdev.pruebaredeban.di

import android.content.Context
import androidx.room.Room
import com.portosdev.pruebaredeban.data.local.dao.TransactionDao
import com.portosdev.pruebaredeban.data.local.database.RedebanDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideRedebanDatabase(
        @ApplicationContext context: Context
    ): RedebanDatabase {
        return Room.databaseBuilder(
            context = context,
            klass = RedebanDatabase::class.java,
            name = "redeban_database"
        )
            .fallbackToDestructiveMigration(true)
            .build()
    }

    @Provides
    @Singleton
    fun provideTransactionDao(database: RedebanDatabase): TransactionDao {
        return database.transactionDao()
    }
}
