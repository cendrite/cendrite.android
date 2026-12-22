package com.cendrite.infrastructure.di

import android.content.Context
import com.cendrite.infrastructure.persistence.CendriteDatabase
import com.cendrite.infrastructure.persistence.DatabaseDriverFactory
import com.cendrite.infrastructure.persistence.DatabaseKeyStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import java.io.File
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PersistenceModule {
    private const val DATABASE_NAME = "cendrite.db"
    private const val DATABASE_KEY_FILE = "database.key"
    private const val DATABASE_KEY_ALIAS = "cendrite-database-key"

    @Provides
    @Singleton
    fun provideDatabaseKeyStore(@ApplicationContext context: Context): DatabaseKeyStore =
        DatabaseKeyStore(File(context.noBackupFilesDir, DATABASE_KEY_FILE), DATABASE_KEY_ALIAS)

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
        databaseKeyStore: DatabaseKeyStore,
    ): CendriteDatabase = CendriteDatabase(DatabaseDriverFactory(context, databaseKeyStore).create(DATABASE_NAME))
}
