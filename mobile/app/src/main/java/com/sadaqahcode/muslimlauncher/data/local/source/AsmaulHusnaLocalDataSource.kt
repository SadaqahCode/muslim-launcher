package com.sadaqahcode.muslimlauncher.data.local.source

import com.sadaqahcode.muslimlauncher.data.local.defaults.asmaulhusna.DefaultAsmaulHusna
import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusna
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AsmaulHusnaLocalDataSource @Inject constructor() {

    private val items: List<AsmaulHusna> =
        DefaultAsmaulHusna.ALL.sortedBy {
            it.position
        }

    private val itemsById =
        items.associateBy { it.id }

    fun getAll(): List<AsmaulHusna> =
        items

    fun getById(id: Int): AsmaulHusna? =
        itemsById[id]
}