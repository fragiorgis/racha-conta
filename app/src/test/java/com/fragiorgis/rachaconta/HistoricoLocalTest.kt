package com.fragiorgis.rachaconta

import com.fragiorgis.rachaconta.data.HistoricoLocal
import com.fragiorgis.rachaconta.model.Conta
import com.fragiorgis.rachaconta.model.ContaSalva
import java.io.File
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class HistoricoLocalTest {
    @get:Rule val pasta = TemporaryFolder()

    @Test
    fun arquivoAusenteProduzListaVazia() = runBlocking {
        assertTrue(HistoricoLocal(pasta.root).ler().isEmpty())
    }

    @Test
    fun restauraContasComNomeOpcionalEPagamentos() = runBlocking {
        val contas = listOf(
            ContaSalva("conta-1", Conta(10_000, 3, "Pizza"), 100, setOf(2, 3)),
            ContaSalva("conta-2", Conta(500, 1), 120),
        )
        HistoricoLocal(pasta.root).gravar(contas)
        assertEquals(contas, HistoricoLocal(pasta.root).ler())
    }

    @Test
    fun jsonCorrompidoNaoViraHistoricoVazio() {
        val arquivo = File(pasta.root, HistoricoLocal.NOME_ARQUIVO)
        arquivo.writeText("{")
        assertThrows(IllegalArgumentException::class.java) {
            runBlocking { HistoricoLocal(pasta.root).ler() }
        }
        assertEquals("{", arquivo.readText())
    }

    @Test
    fun falhaNaSubstituicaoLimpaTemporarioEPreservaDestino() {
        val bloqueio = File(pasta.root, HistoricoLocal.NOME_ARQUIVO)
        assertTrue(bloqueio.mkdir())
        val arquivoIntacto = File(bloqueio, "intacto").apply { writeText("dados") }
        assertThrows(IOException::class.java) {
            runBlocking { HistoricoLocal(pasta.root).gravar(emptyList()) }
        }
        assertEquals("dados", arquivoIntacto.readText())
        assertEquals(listOf(bloqueio.name), pasta.root.list()?.toList())
    }
}
