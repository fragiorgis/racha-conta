package com.fragiorgis.rachaconta.ui

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.fragiorgis.rachaconta.R
import com.fragiorgis.rachaconta.model.ContaSalva

@Composable
internal fun EstruturaTela(larguraMaxima: Dp = 560.dp, conteudo: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().safeDrawingPadding(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier.widthIn(max = larguraMaxima).fillMaxSize().padding(horizontal = 24.dp),
            content = conteudo,
        )
    }
}

@Composable
internal fun Logo(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.rachaconta_logo),
        contentDescription = stringResource(R.string.app_name),
        modifier = modifier
            .widthIn(max = 280.dp)
            .fillMaxWidth()
            .aspectRatio(3f)
            .background(CremeLogo, RoundedCornerShape(20.dp)),
    )
}

@Composable
internal fun Titulo(texto: String, modifier: Modifier = Modifier) {
    Text(texto, modifier.semantics { heading() }, style = MaterialTheme.typography.headlineMedium)
}

@Composable
internal fun AcaoPrincipal(texto: String, acao: () -> Unit, habilitado: Boolean = true) {
    Button(
        onClick = acao,
        enabled = habilitado,
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
    ) {
        Text(texto, style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
internal fun Voltar(acao: () -> Unit, habilitado: Boolean = true) {
    IconButton(onClick = acao, enabled = habilitado, modifier = Modifier.size(48.dp)) {
        Icone(R.drawable.ic_back, stringResource(R.string.back))
    }
}

@Composable
internal fun Icone(@DrawableRes id: Int, descricao: String? = null) {
    Icon(painterResource(id), contentDescription = descricao, modifier = Modifier.size(24.dp))
}

@Composable
internal fun nomeConta(conta: ContaSalva): String =
    conta.conta.nomeEncontro ?: stringResource(R.string.default_meeting)

@Composable
internal fun progressoPagamento(conta: ContaSalva): String = pluralStringResource(
    R.plurals.paid_progress,
    conta.conta.quantidadePessoas,
    conta.pessoasPagas.size,
    conta.conta.quantidadePessoas,
)

@Composable
internal fun Carregando(texto: String) {
    Row(
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(18.dp),
            color = MaterialTheme.colorScheme.onSurface,
            strokeWidth = 2.dp,
        )
        Text(texto, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
internal fun MensagemErro(texto: String) {
    Text(
        texto,
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.error,
    )
}

@Composable
internal fun EstadoDaLeitura(historico: EstadoHistorico, tentarNovamente: () -> Unit) {
    when (historico) {
        EstadoHistorico.Carregando -> Carregando(stringResource(R.string.loading_history))
        EstadoHistorico.Falhou -> {
            MensagemErro(stringResource(R.string.read_error))
            TextButton(onClick = tentarNovamente) {
                Text(stringResource(R.string.retry), color = MaterialTheme.colorScheme.onSurface)
            }
        }
        is EstadoHistorico.Disponivel -> Text(stringResource(R.string.account_missing))
    }
}

@Composable
internal fun TelaContaIndisponivel(
    historico: EstadoHistorico,
    voltar: () -> Unit,
    tentarNovamente: () -> Unit,
) {
    EstruturaTela {
        Voltar(voltar)
        Column(Modifier.padding(vertical = 24.dp)) {
            EstadoDaLeitura(historico, tentarNovamente)
        }
    }
}
