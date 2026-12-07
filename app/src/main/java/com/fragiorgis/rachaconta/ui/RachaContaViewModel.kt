package com.fragiorgis.rachaconta.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.fragiorgis.rachaconta.data.HistoricoLocal
import com.fragiorgis.rachaconta.domain.ValidadorConta
import com.fragiorgis.rachaconta.model.ContaSalva
import com.fragiorgis.rachaconta.util.FormatoDinheiro
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface EstadoHistorico {
    data object Carregando : EstadoHistorico
    data object Falhou : EstadoHistorico
    data class Disponivel(val contas: List<ContaSalva>) : EstadoHistorico
}

sealed interface EstadoGravacao {
    data object Ociosa : EstadoGravacao
    data object Salvando : EstadoGravacao
    data object Falhou : EstadoGravacao
    data class ContaGravada(val id: String) : EstadoGravacao
}

data class FormularioConta(
    val valor: String = "",
    val pessoas: Int = 2,
    val nome: String = "",
    val erroValor: Boolean = false,
    val erroNome: Boolean = false,
)

data class EstadoRachaConta(
    val formulario: FormularioConta,
    val historico: EstadoHistorico = EstadoHistorico.Carregando,
    val gravacao: EstadoGravacao = EstadoGravacao.Ociosa,
)

class RachaContaViewModel(
    private val rascunho: SavedStateHandle,
    private val armazenamento: HistoricoLocal,
) : ViewModel() {
    private val estadoInterno = MutableStateFlow(
        EstadoRachaConta(
            formulario = FormularioConta(
                valor = rascunho["valor"] ?: "",
                pessoas = rascunho["pessoas"] ?: 2,
                nome = rascunho["nome"] ?: "",
            ),
        ),
    )
    val estado = estadoInterno.asStateFlow()

    init {
        carregarHistorico()
    }

    fun tentarLerNovamente() {
        if (estadoInterno.value.historico == EstadoHistorico.Falhou) carregarHistorico()
    }

    private fun carregarHistorico() {
        estadoInterno.update { it.copy(historico = EstadoHistorico.Carregando) }
        viewModelScope.launch {
            val historico = try {
                EstadoHistorico.Disponivel(armazenamento.ler())
            } catch (_: IOException) {
                EstadoHistorico.Falhou
            } catch (_: IllegalArgumentException) {
                EstadoHistorico.Falhou
            }
            estadoInterno.update { it.copy(historico = historico) }
        }
    }

    fun iniciarFormulario(paraEditar: ContaSalva? = null) {
        val conta = paraEditar?.conta
        atualizarFormulario(
            FormularioConta(
                valor = conta?.let { FormatoDinheiro.formatar(it.valorCentavos).removePrefix("R$ ") }.orEmpty(),
                pessoas = conta?.quantidadePessoas ?: 2,
                nome = conta?.nomeEncontro.orEmpty(),
            ),
        )
        limparGravacao()
    }

    fun alterarValor(valor: String) = atualizarFormulario(
        estadoInterno.value.formulario.copy(valor = valor.take(12), erroValor = false),
    )

    fun alterarNome(nome: String) = atualizarFormulario(
        estadoInterno.value.formulario.copy(nome = nome.take(80), erroNome = false),
    )

    fun alterarPessoas(incremento: Int) {
        val atual = estadoInterno.value.formulario
        atualizarFormulario(atual.copy(pessoas = (atual.pessoas + incremento).coerceIn(1, 50)))
    }

    private fun atualizarFormulario(formulario: FormularioConta) {
        if (estadoInterno.value.gravacao == EstadoGravacao.Salvando) return
        rascunho["valor"] = formulario.valor
        rascunho["pessoas"] = formulario.pessoas
        rascunho["nome"] = formulario.nome
        estadoInterno.update { it.copy(formulario = formulario) }
    }

    fun salvarConta(id: String, editando: Boolean) {
        val atual = estadoInterno.value
        val disponivel = atual.historico as? EstadoHistorico.Disponivel ?: return
        if (atual.gravacao == EstadoGravacao.Salvando) return

        val formulario = atual.formulario
        val validacao = ValidadorConta.validar(formulario.valor, formulario.pessoas, formulario.nome)
        val conta = validacao.conta
        if (conta == null) {
            atualizarFormulario(formulario.copy(erroValor = validacao.erroValor, erroNome = validacao.erroNome))
            return
        }

        val anterior = disponivel.contas.firstOrNull { it.id == id }
        val contas = if (editando) {
            anterior ?: return
            val mesmoRateio = anterior.conta.valorCentavos == conta.valorCentavos &&
                anterior.conta.quantidadePessoas == conta.quantidadePessoas
            val editada = anterior.copy(
                conta = conta,
                pessoasPagas = if (mesmoRateio) anterior.pessoasPagas else emptySet(),
            )
            disponivel.contas.map { if (it.id == id) editada else it }
        } else {
            if (anterior != null) return
            listOf(ContaSalva(id, conta, System.currentTimeMillis())) + disponivel.contas
        }
        gravar(contas, EstadoGravacao.ContaGravada(id))
    }

    fun confirmarPagamento(contaId: String, pessoaId: Int, pago: Boolean) {
        val atual = estadoInterno.value
        val disponivel = atual.historico as? EstadoHistorico.Disponivel ?: return
        if (atual.gravacao == EstadoGravacao.Salvando) return
        val conta = disponivel.contas.firstOrNull { it.id == contaId } ?: return
        if (pessoaId !in 1..conta.conta.quantidadePessoas) return

        val alterada = conta.marcarPagamento(pessoaId, pago)
        gravar(disponivel.contas.map { if (it.id == contaId) alterada else it }, EstadoGravacao.Ociosa)
    }

    fun limparGravacao() {
        estadoInterno.update {
            if (it.gravacao == EstadoGravacao.Salvando) it else it.copy(gravacao = EstadoGravacao.Ociosa)
        }
    }

    private fun gravar(contas: List<ContaSalva>, sucesso: EstadoGravacao) {
        estadoInterno.update { it.copy(gravacao = EstadoGravacao.Salvando) }
        viewModelScope.launch {
            try {
                armazenamento.gravar(contas)
                estadoInterno.update { it.copy(historico = EstadoHistorico.Disponivel(contas), gravacao = sucesso) }
            } catch (_: IOException) {
                estadoInterno.update { it.copy(gravacao = EstadoGravacao.Falhou) }
            }
        }
    }
}
