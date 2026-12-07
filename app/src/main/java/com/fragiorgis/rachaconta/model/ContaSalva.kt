package com.fragiorgis.rachaconta.model

import kotlinx.serialization.Serializable

@Serializable
data class ContaSalva(
    val id: String,
    val conta: Conta,
    val criadaEm: Long,
    val pessoasPagas: Set<Int> = emptySet(),
) {
    init {
        require(id.isNotBlank())
        require(pessoasPagas.all { it in 1..conta.quantidadePessoas })
    }

    fun marcarPagamento(pessoaId: Int, pago: Boolean): ContaSalva =
        copy(pessoasPagas = if (pago) pessoasPagas + pessoaId else pessoasPagas - pessoaId)
}
