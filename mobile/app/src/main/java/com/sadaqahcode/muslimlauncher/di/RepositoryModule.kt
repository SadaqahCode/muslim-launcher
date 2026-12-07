package com.sadaqahcode.muslimlauncher.di

import com.sadaqahcode.muslimlauncher.data.repository.impl.AdhkarRepositoryImpl
import com.sadaqahcode.muslimlauncher.data.repository.impl.AsmaulHusnaDetailRepositoryImpl
import com.sadaqahcode.muslimlauncher.data.repository.impl.AsmaulHusnaRepositoryImpl
import com.sadaqahcode.muslimlauncher.data.repository.impl.ChallengeRepositoryImpl
import com.sadaqahcode.muslimlauncher.data.repository.impl.CountdownRepositoryImpl
import com.sadaqahcode.muslimlauncher.data.repository.impl.CountryRepositoryImpl
import com.sadaqahcode.muslimlauncher.data.repository.impl.DhikrRepositoryImpl
import com.sadaqahcode.muslimlauncher.data.repository.impl.DuaRepositoryImpl
import com.sadaqahcode.muslimlauncher.data.repository.impl.IslamicCalculatorPreferencesRepositoryImpl
import com.sadaqahcode.muslimlauncher.data.repository.impl.LocationDirectoryRepositoryImpl
import com.sadaqahcode.muslimlauncher.data.repository.impl.ReverseLocationRepositoryImpl
import com.sadaqahcode.muslimlauncher.data.repository.impl.SalawatRepositoryImpl
import com.sadaqahcode.muslimlauncher.domain.repository.AdhkarRepository
import com.sadaqahcode.muslimlauncher.domain.repository.AsmaulHusnaDetailRepository
import com.sadaqahcode.muslimlauncher.domain.repository.AsmaulHusnaRepository
import com.sadaqahcode.muslimlauncher.domain.repository.ChallengeRepository
import com.sadaqahcode.muslimlauncher.domain.repository.CountdownRepository
import com.sadaqahcode.muslimlauncher.domain.repository.CountryRepository
import com.sadaqahcode.muslimlauncher.domain.repository.DhikrRepository
import com.sadaqahcode.muslimlauncher.domain.repository.DuaRepository
import com.sadaqahcode.muslimlauncher.domain.repository.IslamicCalculatorPreferencesRepository
import com.sadaqahcode.muslimlauncher.domain.repository.LocationDirectoryRepository
import com.sadaqahcode.muslimlauncher.domain.repository.ReverseLocationRepository
import com.sadaqahcode.muslimlauncher.domain.repository.SalawatRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindChallengeRepository(
        impl: ChallengeRepositoryImpl,
    ): ChallengeRepository

    @Binds
    @Singleton
    abstract fun bindDhikrRepository(
        impl: DhikrRepositoryImpl,
    ): DhikrRepository

    @Binds
    @Singleton
    abstract fun bindSalawatRepository(
        impl: SalawatRepositoryImpl,
    ): SalawatRepository

    @Binds
    @Singleton
    abstract fun bindAdhkarRepository(
        impl: AdhkarRepositoryImpl,
    ): AdhkarRepository

    @Binds
    @Singleton
    abstract fun bindDuaRepository(
        implementation: DuaRepositoryImpl,
    ): DuaRepository

    @Binds
    @Singleton
    abstract fun bindAsmaulHusnaRepository(
        impl: AsmaulHusnaRepositoryImpl,
    ): AsmaulHusnaRepository

    @Binds
    @Singleton
    abstract fun bindCountdownRepository(
        impl: CountdownRepositoryImpl,
    ): CountdownRepository

    @Binds
    @Singleton
    abstract fun bindCountryRepository(
        impl: CountryRepositoryImpl,
    ): CountryRepository

    @Binds
    @Singleton
    abstract fun bindLocationDirectoryRepository(
        impl: LocationDirectoryRepositoryImpl,
    ): LocationDirectoryRepository

    @Binds
    @Singleton
    abstract fun bindReverseLocationRepository(
        impl: ReverseLocationRepositoryImpl,
    ): ReverseLocationRepository

    @Binds
    @Singleton
    abstract fun bindAsmaulHusnaDetailRepository(
        impl: AsmaulHusnaDetailRepositoryImpl,
    ): AsmaulHusnaDetailRepository

    @Binds
    @Singleton
    abstract fun bindIslamicCalculatorPreferencesRepository(
        impl: IslamicCalculatorPreferencesRepositoryImpl,
    ): IslamicCalculatorPreferencesRepository
}