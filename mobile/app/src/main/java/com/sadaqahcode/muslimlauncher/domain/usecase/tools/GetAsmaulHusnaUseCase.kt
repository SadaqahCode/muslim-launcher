package com.sadaqahcode.muslimlauncher.domain.usecase.tools

import com.sadaqahcode.muslimlauncher.domain.model.tools.asmaulhusna.AsmaulHusna
import com.sadaqahcode.muslimlauncher.domain.repository.AsmaulHusnaRepository
import javax.inject.Inject

class GetAsmaulHusnaUseCase @Inject constructor(
    private val repository: AsmaulHusnaRepository,
) {

    operator fun invoke(): List<AsmaulHusna> =
        repository.getAll()
}