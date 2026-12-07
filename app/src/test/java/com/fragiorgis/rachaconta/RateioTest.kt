package com.fragiorgis.rachaconta

import com.fragiorgis.rachaconta.domain.CalculadoraRateio
import com.fragiorgis.rachaconta.domain.ValidadorConta
import com.fragiorgis.rachaconta.model.Conta
import com.fragiorgis.rachaconta.model.ContaSalva
import com.fragiorgis.rachaconta.util.FormatoDinheiro
import org.junit.Assert.*
import org.junit.Test

class RateioTest {
    @Test fun exemploDistribuiCentavosSemPerderDinheiro() {
        val r = CalculadoraRateio.dividir(Conta(10000, 3))
        assertEquals(listOf(3333L, 3333L, 3334L), r.parcelas.map { it.valorCentavos })
    }
    @Test fun somaEDiferencaPermanecemCorretasNosLimites() {
        for (pessoas in 1..50) for (total in listOf(1L, 2L, 5L, 99L, 10000L, 9999999L)) {
            val p = CalculadoraRateio.dividir(Conta(total, pessoas)).parcelas
            assertEquals(total, p.sumOf { it.valorCentavos })
            assertEquals(pessoas, p.size)
            assertEquals(pessoas, p.map { it.id }.distinct().size)
            assertTrue(p.maxOf { it.valorCentavos } - p.minOf { it.valorCentavos } <= 1)
        }
    }
    @Test fun confirmacaoEReversivelEImutavel() {
        val original = ContaSalva("conta", Conta(10000, 3), 0)
        val marcado = original.marcarPagamento(2, true)
        assertTrue(original.pessoasPagas.isEmpty())
        assertEquals(setOf(2), marcado.pessoasPagas)
        assertEquals(original, marcado.marcarPagamento(2, false))
        assertEquals(CalculadoraRateio.dividir(original.conta), CalculadoraRateio.dividir(marcado.conta))
    }
    @Test fun pessoaUnicaRecebeTotal() {
        assertEquals(9999999L, CalculadoraRateio.dividir(Conta(9999999, 1)).parcelas.single().valorCentavos)
    }
    @Test fun valorPequenoPodeGerarParcelaZero() {
        assertEquals(listOf(0L, 0L, 1L), CalculadoraRateio.dividir(Conta(1, 3)).parcelas.map { it.valorCentavos })
    }
    @Test fun interpretaMoedaSemPontoFlutuante() {
        mapOf("100,00" to 10000L, "100.00" to 10000L, "1.234,56" to 123456L,
            "1.000" to 100000L, "0,01" to 1L, "99.999,99" to 9999999L,
            "12,5" to 1250L, " 12 " to 1200L).forEach { (entrada, esperado) ->
            assertEquals(esperado, FormatoDinheiro.interpretar(entrada))
        }
    }
    @Test fun rejeitaValoresInvalidos() {
        listOf("", "0", "0,00", "-1", "1e3", "1,234", "100000,00", "100.000,00", "abc", "1.2.3", "1,", "1 000").forEach {
            assertNull(it, FormatoDinheiro.interpretar(it))
        }
    }
    @Test fun rejeitaValoresGrandesSemOverflow() {
        listOf("184.467.440.737.095.517,00", "9.223.372.036.854.775.807,99", "999.999.999.999.999.999.999,00").forEach {
            assertNull(it, FormatoDinheiro.interpretar(it))
        }
    }
    @Test fun formataEmReaisComCentavos() {
        assertEquals("R$ 33,33", FormatoDinheiro.formatar(3333))
        assertEquals("R$ 99.999,99", FormatoDinheiro.formatar(9999999))
    }
    @Test fun nomeAusenteENormalizado() {
        assertNull(ValidadorConta.validar("100", 3, "  ").conta?.nomeEncontro)
        assertEquals("Pizza", ValidadorConta.validar("100", 3, " Pizza ").conta?.nomeEncontro)
    }
    @Test fun validaLimitesDeNomeEPessoas() {
        assertTrue(ValidadorConta.validar("100", 3, "x".repeat(41)).erroNome)
        assertNotNull(ValidadorConta.validar("100", 3, "x".repeat(40)).conta)
        assertNull(ValidadorConta.validar("100", 0, "").conta)
        assertNull(ValidadorConta.validar("100", 51, "").conta)
    }
}
