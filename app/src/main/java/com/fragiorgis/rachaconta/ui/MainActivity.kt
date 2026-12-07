package com.fragiorgis.rachaconta.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.fragiorgis.rachaconta.data.HistoricoLocal
import com.fragiorgis.rachaconta.model.ContaSalva
import java.util.UUID
import kotlinx.serialization.Serializable

@Serializable
private data object Historico : NavKey

@Serializable
private data class Formulario(val id: String, val editando: Boolean = false) : NavKey

@Serializable
private data class Detalhes(val id: String) : NavKey

class MainActivity : ComponentActivity() {
    private val viewModel: RachaContaViewModel by viewModels {
        viewModelFactory {
            initializer {
                RachaContaViewModel(createSavedStateHandle(), HistoricoLocal(application.noBackupFilesDir))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TemaRachaConta {
                RachaConta(viewModel)
            }
        }
    }
}

@Composable
private fun RachaConta(viewModel: RachaContaViewModel) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val pilha = rememberNavBackStack(Historico)
    val tela = pilha.last()
    val contas = (estado.historico as? EstadoHistorico.Disponivel)?.contas.orEmpty()
    val salvando = estado.gravacao == EstadoGravacao.Salvando

    fun voltar() {
        if (!salvando && pilha.size > 1) {
            viewModel.limparGravacao()
            pilha.removeAt(pilha.lastIndex)
        }
    }

    fun abrirFormulario(conta: ContaSalva? = null) {
        if (salvando) return
        viewModel.iniciarFormulario(conta)
        pilha.add(Formulario(id = conta?.id ?: UUID.randomUUID().toString(), editando = conta != null))
    }

    val idGravado = (estado.gravacao as? EstadoGravacao.ContaGravada)?.id
    val novaContaSalva = tela is Formulario && !tela.editando && contas.any { it.id == tela.id }
    LaunchedEffect(tela, idGravado, novaContaSalva) {
        if (tela is Formulario && (idGravado == tela.id || novaContaSalva)) {
            if (tela.editando) {
                pilha.removeAt(pilha.lastIndex)
            } else {
                pilha[pilha.lastIndex] = Detalhes(tela.id)
            }
            viewModel.limparGravacao()
        }
    }

    NavDisplay(
        backStack = pilha,
        onBack = ::voltar,
        entryProvider = entryProvider {
            entry<Historico> {
                TelaHistorico(
                    historico = estado.historico,
                    tentarNovamente = viewModel::tentarLerNovamente,
                    novaConta = { if (pilha.last() == Historico) abrirFormulario() },
                    abrirConta = { id -> if (pilha.last() == Historico) pilha.add(Detalhes(id)) },
                )
            }
            entry<Formulario> { rota ->
                val anterior = contas.firstOrNull { it.id == rota.id }
                if (estado.historico is EstadoHistorico.Disponivel && (!rota.editando || anterior != null)) {
                    TelaFormulario(
                        formulario = estado.formulario,
                        anterior = anterior,
                        gravacao = estado.gravacao,
                        voltar = ::voltar,
                        alterarValor = viewModel::alterarValor,
                        alterarPessoas = viewModel::alterarPessoas,
                        alterarNome = viewModel::alterarNome,
                        salvar = { viewModel.salvarConta(rota.id, rota.editando) },
                    )
                } else {
                    TelaContaIndisponivel(estado.historico, ::voltar, viewModel::tentarLerNovamente)
                }
            }
            entry<Detalhes> { rota ->
                val conta = contas.firstOrNull { it.id == rota.id }
                if (conta != null) {
                    TelaDetalhes(
                        salva = conta,
                        gravacao = estado.gravacao,
                        voltar = ::voltar,
                        editar = { if (pilha.last() == rota) abrirFormulario(conta) },
                        confirmar = { pessoaId, pago -> viewModel.confirmarPagamento(conta.id, pessoaId, pago) },
                    )
                } else {
                    TelaContaIndisponivel(estado.historico, ::voltar, viewModel::tentarLerNovamente)
                }
            }
        },
    )
}
