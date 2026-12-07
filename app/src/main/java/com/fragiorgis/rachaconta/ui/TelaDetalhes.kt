package com.fragiorgis.rachaconta.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.fragiorgis.rachaconta.R
import com.fragiorgis.rachaconta.domain.CalculadoraRateio
import com.fragiorgis.rachaconta.model.ContaSalva
import com.fragiorgis.rachaconta.model.ParcelaPessoa
import com.fragiorgis.rachaconta.model.ResultadoRateio
import com.fragiorgis.rachaconta.util.FormatoDinheiro

@Composable
internal fun TelaDetalhes(
    salva: ContaSalva,
    gravacao: EstadoGravacao,
    voltar: () -> Unit,
    editar: () -> Unit,
    confirmar: (Int, Boolean) -> Unit,
) {
    val habilitado = gravacao != EstadoGravacao.Salvando
    val resultado = remember(salva.conta) { CalculadoraRateio.dividir(salva.conta) }
    BoxWithConstraints {
        val ladoALado = maxWidth >= 700.dp
        EstruturaTela(larguraMaxima = if (ladoALado) 900.dp else 560.dp) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Voltar(voltar, habilitado)
                TextButton(onClick = editar, enabled = habilitado) {
                    val texto = MaterialTheme.colorScheme.onSurface
                    Text(
                        stringResource(R.string.edit_action),
                        color = if (habilitado) texto else texto.copy(alpha = 0.38f),
                    )
                }
            }
            if (ladoALado) {
                Row(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                    ResumoConta(
                        salva,
                        resultado.totalCentavos,
                        Modifier.weight(1f).verticalScroll(rememberScrollState()),
                    )
                    ListaParcelas(
                        resultado, salva.pessoasPagas, habilitado, confirmar, Modifier.weight(1.4f),
                    )
                }
            } else {
                ListaParcelas(
                    resultado, salva.pessoasPagas, habilitado, confirmar, Modifier.weight(1f),
                ) {
                    ResumoConta(salva, resultado.totalCentavos, Modifier.fillMaxWidth())
                }
            }
            RodapePagamento(salva, gravacao)
        }
    }
}

@Composable
private fun ResumoConta(salva: ContaSalva, totalCentavos: Long, modifier: Modifier) {
    Column(modifier.padding(top = 12.dp, bottom = 12.dp)) {
        Titulo(nomeConta(salva))
        Text(
            stringResource(R.string.total_label),
            modifier = Modifier.padding(top = 16.dp),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyLarge,
        )
        Text(FormatoDinheiro.formatar(totalCentavos), style = MaterialTheme.typography.displaySmall)
    }
}

@Composable
private fun ListaParcelas(
    resultado: ResultadoRateio,
    pessoasPagas: Set<Int>,
    habilitado: Boolean,
    confirmar: (Int, Boolean) -> Unit,
    modifier: Modifier,
    resumo: (@Composable () -> Unit)? = null,
) {
    LazyColumn(modifier.testTag("parcelas")) {
        if (resumo != null) item { resumo() }
        item {
            Text(
                stringResource(R.string.per_person),
                modifier = Modifier.padding(top = 12.dp, bottom = 8.dp).semantics { heading() },
                style = MaterialTheme.typography.titleLarge,
            )
            HorizontalDivider()
        }
        items(resultado.parcelas, key = { it.id }) { parcela ->
            LinhaParcela(
                parcela = parcela,
                pago = parcela.id in pessoasPagas,
                habilitado = habilitado,
                confirmar = { confirmar(parcela.id, it) },
            )
            HorizontalDivider()
        }
    }
}

@Composable
private fun RodapePagamento(salva: ContaSalva, gravacao: EstadoGravacao) {
    Column(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            progressoPagamento(salva),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.titleMedium,
        )
        when (gravacao) {
            EstadoGravacao.Salvando -> Carregando(stringResource(R.string.saving_payment))
            EstadoGravacao.Falhou -> MensagemErro(stringResource(R.string.payment_error))
            else -> Unit
        }
    }
}

@Composable
private fun LinhaParcela(parcela: ParcelaPessoa, pago: Boolean, habilitado: Boolean, confirmar: (Boolean) -> Unit) {
    val cores = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("pagamento-${parcela.id}")
            .toggleable(value = pago, enabled = habilitado, role = Role.Checkbox, onValueChange = confirmar)
            .heightIn(min = 60.dp)
            .padding(start = 4.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(stringResource(R.string.person_name, parcela.id), style = MaterialTheme.typography.titleMedium)
            Text(
                stringResource(if (pago) R.string.paid else R.string.pending),
                modifier = Modifier.clearAndSetSemantics {},
                color = cores.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
        Text(FormatoDinheiro.formatar(parcela.valorCentavos), style = MaterialTheme.typography.titleMedium)
        Checkbox(
            checked = pago,
            onCheckedChange = null,
            enabled = habilitado,
            colors = CheckboxDefaults.colors(checkedColor = cores.onSurface, checkmarkColor = cores.surface),
        )
    }
}
