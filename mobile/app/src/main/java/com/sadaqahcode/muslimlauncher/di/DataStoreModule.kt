package com.sadaqahcode.muslimlauncher.di

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

private val Context.userSettingsDataStore: DataStore<Preferences> by
preferencesDataStore(name = "user_settings")

private val Context.dhikrDataStore: DataStore<Preferences> by
preferencesDataStore(name = "dhikr_cache")

private val Context.salawatDataStore: DataStore<Preferences> by
preferencesDataStore(name = "salawat_cache")

private val Context.tasbihDataStore: DataStore<Preferences> by
preferencesDataStore(name = "tasbih_prefs")

private val Context.adkharDataStore: DataStore<Preferences> by
preferencesDataStore(name = "adhkar_cache")

private val Context.duasDataStore: DataStore<Preferences> by
preferencesDataStore(name = "duas_cache")

private val Context.countdownDataStore: DataStore<Preferences> by
preferencesDataStore(name = "countdown_cache")

private val Context.asmaulHusnaDetailDataStore: DataStore<Preferences> by
preferencesDataStore(name = "asmaul_husna_detail_cache")

private val Context.toolsPreferencesDataStore: DataStore<Preferences> by
preferencesDataStore(name = "tools_prefs")

private val Context.locationPreferencesDataStore: DataStore<Preferences> by
preferencesDataStore(name = "location_prefs")

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides
    @Singleton
    @UserSettingsDataStore
    fun provideUserSettingsDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.userSettingsDataStore

    @Provides
    @Singleton
    @DhikrDataStore
    fun provideDhikrDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.dhikrDataStore

    @Provides
    @Singleton
    @SalawatDataStore
    fun provideSalawatDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.salawatDataStore

    @Provides
    @Singleton
    @AdhkarDataStore
    fun provideAdhkarDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.adkharDataStore

    @Provides
    @Singleton
    @DuaDataStore
    fun provideDuaDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.duasDataStore

    @Provides
    @Singleton
    @CountdownDataStore
    fun provideCountdownDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.countdownDataStore

    @Provides
    @Singleton
    @AsmaulHusnaDetailDataStore
    fun provideAsmaulHusnaDetailDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.asmaulHusnaDetailDataStore

    @Provides
    @Singleton
    @TasbihDataStore
    fun provideTasbihDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.tasbihDataStore

    @Provides
    @Singleton
    @LocationPreferencesDataStore
    fun provideLocationPreferencesDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.locationPreferencesDataStore

    @Provides
    @Singleton
    @ToolsPreferencesDataStore
    fun provideToolsPreferencesDataStore(
        @ApplicationContext context: Context,
    ): DataStore<Preferences> = context.toolsPreferencesDataStore
}