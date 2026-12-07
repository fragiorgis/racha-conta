package com.fragiorgis.rachaconta

import android.content.Context
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.espresso.Espresso.pressBack
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.fragiorgis.rachaconta.data.HistoricoLocal
import com.fragiorgis.rachaconta.ui.MainActivity
import java.io.File
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
@OptIn(ExperimentalTestApi::class)
class FluxoTest {
    @get:Rule val compose = createEmptyComposeRule()
    private val arquivo get() =
        File(ApplicationProvider.getApplicationContext<Context>().noBackupFilesDir, HistoricoLocal.NOME_ARQUIVO)

    @Before
    @After
    fun limparDadosDeTeste() {
        check(ApplicationProvider.getApplicationContext<Context>() is AppDeTeste)
        arquivo.deleteRecursively()
    }

    @Test
    fun criaConfirmaRecriaEReabreContaDoHistorico() {
        abrirApp().use { scenario ->
            aguardar("Nenhuma conta salva por aqui.")
            criarConta("100,00", "Pizza de sexta", pessoasExtras = 1)
            aguardar("0 de 3 pagos")
            compose.onNodeWithText("R$ 100,00").assertIsDisplayed()
            compose.onAllNodesWithText("R$ 33,33").assertCountEquals(2)
            compose.onNodeWithText("R$ 33,34").assertIsDisplayed()
            clicarPagamento(2)
            aguardar("1 de 3 pagos")
            scenario.recreate()
            aguardar("1 de 3 pagos")
            compose.onNodeWithTag("pagamento-2").assertIsOn()
            compose.onNodeWithTag("pagamento-1").assertIsOff()
            pressBack()
            aguardar("Histórico")
            compose.onNodeWithText("Pizza de sexta").assertIsDisplayed()
        }
        abrirApp().use {
            aguardar("Pizza de sexta")
            clicarTexto("Pizza de sexta")
            aguardar("1 de 3 pagos")
            compose.onNodeWithTag("pagamento-2").assertIsOn()
            clicarPagamento(2)
            aguardar("0 de 3 pagos")
            compose.onNodeWithTag("pagamento-2").assertIsOff()
        }
    }

    @Test
    fun formularioValidaERecriaComOsCamposPreenchidos() {
        abrirApp().use { scenario ->
            abrirFormulario()
            clicarTexto("Dividir e salvar")
            aguardar("Informe um valor entre R$ 0,01 e R$ 99.999,99.")
            compose.onNodeWithTag("valor").performScrollTo().performTextInput("100,00")
            compose.onNodeWithContentDescription("Aumentar pessoas").performScrollTo().performClick()
            compose.onNodeWithTag("nome").performScrollTo().performTextInput("Pizza de sexta")
            scenario.recreate()
            aguardar("Dividir conta")
            compose.onNodeWithTag("valor").assertTextContains("100,00")
            compose.onNodeWithTag("nome").assertTextContains("Pizza de sexta")
            compose.onNodeWithContentDescription("3 pessoas").assertExists()
            compose.onNodeWithContentDescription("Diminuir pessoas").performScrollTo().performClick().performClick()
            compose.onNodeWithContentDescription("1 pessoa").assertExists()
            compose.onNodeWithContentDescription("Diminuir pessoas").assertIsNotEnabled()
        }
    }

    @Test
    fun nomeOpcionalEConfirmacaoDaUltimaPessoa() {
        abrirApp().use {
            criarConta("0,01", pessoasExtras = 48)
            aguardar("0 de 50 pagos")
            compose.onNodeWithText("Conta da turma").assertIsDisplayed()
            clicarPagamento(1)
            aguardar("1 de 50 pagos")
            compose.onNodeWithTag("parcelas").performScrollToKey(50)
            compose.onNodeWithTag("pagamento-50").assertIsOff()
            clicarPagamento(50)
            aguardar("2 de 50 pagos")
            compose.onNodeWithTag("parcelas").performScrollToKey(1)
            compose.onNodeWithTag("pagamento-1").assertIsOn()
            compose.onNodeWithTag("pagamento-2").assertIsOff()
        }
    }

    @Test
    fun edicaoPreservaPagamentosDoMesmoRateio() {
        abrirApp().use {
            criarConta("100")
            aguardar("0 de 2 pagos")
            clicarPagamento(1)
            aguardar("1 de 2 pagos")
            clicarTexto("Editar conta")
            compose.onNodeWithTag("nome").performTextInput("Pizza")
            clicarTexto("Salvar alterações")
            aguardar("Pizza")
            compose.onNodeWithTag("pagamento-1").assertIsOn()
            clicarTexto("Editar conta")
            compose.onNodeWithTag("valor").performTextReplacement("120")
            clicarTexto("Salvar alterações")
            aguardar("0 de 2 pagos")
            compose.onNodeWithTag("pagamento-1").assertIsOff()
        }
    }

    @Test
    fun leituraInvalidaPermiteTentarNovamente() {
        arquivo.writeText("{")
        abrirApp().use {
            aguardar("Não foi possível carregar as contas salvas.")
            assertTrue(arquivo.readText() == "{")
            arquivo.writeText("[]")
            clicarTexto("Tentar novamente")
            aguardar("Nenhuma conta salva por aqui.")
        }
    }

    @Test
    fun gravacaoFalhaPreservaDadosAteNovaTentativa() {
        abrirApp().use {
            abrirFormulario()
            compose.onNodeWithTag("valor").performTextInput("70")
            assertTrue(arquivo.mkdir())
            clicarTexto("Dividir e salvar")
            aguardar("Não foi possível salvar a conta. Tente novamente.")
            compose.onNodeWithTag("valor").assertTextContains("70")
            assertTrue(arquivo.delete())
            clicarTexto("Dividir e salvar")
            aguardar("0 de 2 pagos")

            val salvo = arquivo.readText()
            assertTrue(arquivo.delete())
            assertTrue(arquivo.mkdir())
            clicarPagamento(1)
            aguardar("Não foi possível salvar o pagamento. Toque na pessoa para tentar novamente.")
            compose.onNodeWithTag("pagamento-1").assertIsOff()
            assertTrue(arquivo.delete())
            arquivo.writeText(salvo)
            clicarPagamento(1)
            aguardar("1 de 2 pagos")
            compose.onNodeWithTag("pagamento-1").assertIsOn()
        }
    }

    private fun abrirApp() = ActivityScenario.launch(MainActivity::class.java)

    private fun abrirFormulario() {
        aguardar("Nova conta")
        clicarTexto("Nova conta")
        aguardar("Dividir conta")
    }

    private fun criarConta(valor: String, nome: String = "", pessoasExtras: Int = 0) {
        abrirFormulario()
        repeat(pessoasExtras) {
            compose.onNodeWithContentDescription("Aumentar pessoas").performClick()
        }
        compose.onNodeWithTag("valor").performTextInput(valor)
        if (nome.isNotEmpty()) compose.onNodeWithTag("nome").performScrollTo().performTextInput(nome)
        clicarTexto("Dividir e salvar")
    }

    private fun clicarPagamento(id: Int) = compose.onNodeWithTag("pagamento-$id").performClick()

    private fun clicarTexto(texto: String) {
        val no = compose.onNodeWithText(texto)
        if (!no.isDisplayed()) no.performScrollTo()
        no.performClick()
    }

    private fun aguardar(texto: String) {
        compose.waitUntilAtLeastOneExists(hasText(texto), timeoutMillis = 8_000)
        compose.waitForIdle()
    }
}
