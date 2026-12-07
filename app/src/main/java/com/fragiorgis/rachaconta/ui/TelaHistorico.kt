package com.fragiorgis.rachaconta.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.fragiorgis.rachaconta.R
import com.fragiorgis.rachaconta.model.ContaSalva
import com.fragiorgis.rachaconta.util.FormatoDinheiro
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun TelaHistorico(
    historico: EstadoHistorico,
    tentarNovamente: () -> Unit,
    novaConta: () -> Unit,
    abrirConta: (String) -> Unit,
) {
    EstruturaTela {
        LazyColumn {
            item {
                Column(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 24.dp)) {
                    Logo(Modifier.align(Alignment.CenterHorizontally))
                    Titulo(stringResource(R.string.history_title), Modifier.padding(top = 16.dp))
                }
            }
            if (historico is EstadoHistorico.Disponivel) {
                item {
                    AcaoPrincipal(stringResource(R.string.new_account), novaConta)
                }
                if (historico.contas.isEmpty()) {
                    item {
                        Text(
                            stringResource(R.string.history_empty),
                            modifier = Modifier.padding(top = 24.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                } else {
                    item { HorizontalDivider(Modifier.padding(top = 24.dp)) }
                    items(historico.contas, key = { it.id }) { conta ->
                        LinhaHistorico(conta) { abrirConta(conta.id) }
                        HorizontalDivider()
                    }
                }
            } else {
                item { EstadoDaLeitura(historico, tentarNovamente) }
            }
        }
    }
}

@Composable
private fun LinhaHistorico(conta: ContaSalva, abrir: () -> Unit) {
    val data = remember(conta.criadaEm) {
        SimpleDateFormat("dd/MM/yyyy, HH:mm", Locale.forLanguageTag("pt-BR")).format(Date(conta.criadaEm))
    }
    Column(
        Modifier.fillMaxWidth().clickable(onClick = abrir).padding(vertical = 14.dp, horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(nomeConta(conta), style = MaterialTheme.typography.titleMedium)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(data, Modifier.weight(1f).padding(end = 12.dp), style = MaterialTheme.typography.bodyMedium)
            Text(FormatoDinheiro.formatar(conta.conta.valorCentavos), style = MaterialTheme.typography.titleMedium)
        }
        Text(
            progressoPagamento(conta),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
        )
    }
}
