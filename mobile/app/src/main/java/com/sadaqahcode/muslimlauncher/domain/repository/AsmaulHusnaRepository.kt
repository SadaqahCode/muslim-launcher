package com.sadaqahcode.muslimlauncher.domain.repository

import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusna

interface AsmaulHusnaRepository {

    fun getAll(): List<AsmaulHusna>

    fun getById(id: Int): AsmaulHusna?
}