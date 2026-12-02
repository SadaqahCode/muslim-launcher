package com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna

data class AsmaulHusnaDetail(
    val asmaulHusnaId: Int,
    val language: String,
    val description: String,
    val references: List<String> = emptyList(),
)