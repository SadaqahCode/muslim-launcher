package com.sadaqahcode.muslimlauncher.data.repository.impl

import com.sadaqahcode.muslimlauncher.data.local.source.AsmaulHusnaLocalDataSource
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusna
import com.sadaqahcode.muslimlauncher.domain.repository.AsmaulHusnaRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AsmaulHusnaRepositoryImpl @Inject constructor(
    private val localDataSource: AsmaulHusnaLocalDataSource,
) : AsmaulHusnaRepository {

    override fun getAll(): List<AsmaulHusna> =
        localDataSource.getAll()

    override fun getById(
        id: Int,
    ): AsmaulHusna? =
        localDataSource.getById(id)
}