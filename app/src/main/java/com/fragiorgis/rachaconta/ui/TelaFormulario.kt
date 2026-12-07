package com.fragiorgis.rachaconta.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.fragiorgis.rachaconta.R
import com.fragiorgis.rachaconta.model.ContaSalva

@Composable
internal fun TelaFormulario(
    formulario: FormularioConta,
    anterior: ContaSalva?,
    gravacao: EstadoGravacao,
    voltar: () -> Unit,
    alterarValor: (String) -> Unit,
    alterarPessoas: (Int) -> Unit,
    alterarNome: (String) -> Unit,
    salvar: () -> Unit,
) {
    val habilitado = gravacao != EstadoGravacao.Salvando
    val foco = LocalFocusManager.current
    val enviar = {
        foco.clearFocus()
        salvar()
    }
    val estilo = MaterialTheme.typography
    val cores = MaterialTheme.colorScheme
    val campo = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = cores.onSurface,
        focusedLabelColor = cores.onSurface,
        cursorColor = cores.onSurface,
        focusedContainerColor = cores.surfaceContainerLow,
        unfocusedContainerColor = cores.surfaceContainerLow,
    )

    EstruturaTela {
        Voltar(voltar, habilitado)
        Column(
            modifier = Modifier.imePadding().verticalScroll(rememberScrollState()).padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            Titulo(stringResource(if (anterior == null) R.string.divide_title else R.string.edit_action))
            OutlinedTextField(
                value = formulario.valor,
                onValueChange = alterarValor,
                modifier = Modifier.fillMaxWidth().testTag("valor"),
                enabled = habilitado,
                label = { Text(stringResource(R.string.bill_label)) },
                prefix = { Text(stringResource(R.string.currency_prefix)) },
                placeholder = { Text(stringResource(R.string.amount_hint), color = cores.onSurfaceVariant) },
                isError = formulario.erroValor,
                supportingText = if (formulario.erroValor) {
                    { Text(stringResource(R.string.invalid_amount)) }
                } else null,
                textStyle = estilo.titleLarge,
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal, imeAction = ImeAction.Next),
                shape = RoundedCornerShape(14.dp),
                colors = campo,
            )
            SeletorPessoas(formulario.pessoas, habilitado, alterarPessoas)
            OutlinedTextField(
                value = formulario.nome,
                onValueChange = alterarNome,
                modifier = Modifier.fillMaxWidth().testTag("nome"),
                enabled = habilitado,
                label = { Text(stringResource(R.string.meeting_label)) },
                placeholder = { Text(stringResource(R.string.meeting_hint), color = cores.onSurfaceVariant) },
                isError = formulario.erroNome,
                supportingText = if (formulario.erroNome) {
                    { Text(stringResource(R.string.invalid_name)) }
                } else null,
                textStyle = estilo.bodyLarge,
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { enviar() }),
                shape = RoundedCornerShape(14.dp),
                colors = campo,
            )
            if (anterior != null && anterior.pessoasPagas.isNotEmpty()) {
                Text(
                    stringResource(R.string.edit_payment_notice),
                    color = cores.onSurfaceVariant,
                    style = estilo.bodyMedium,
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when (gravacao) {
                    EstadoGravacao.Salvando -> Carregando(stringResource(R.string.saving_account))
                    EstadoGravacao.Falhou -> MensagemErro(stringResource(R.string.save_error))
                    else -> Unit
                }
                AcaoPrincipal(
                    texto = stringResource(if (anterior == null) R.string.divide_action else R.string.save_changes),
                    acao = enviar,
                    habilitado = habilitado,
                )
            }
        }
    }
}

@Composable
private fun SeletorPessoas(pessoas: Int, habilitado: Boolean, alterar: (Int) -> Unit) {
    val descricao = pluralStringResource(R.plurals.people_count, pessoas, pessoas)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(stringResource(R.string.people_label), style = MaterialTheme.typography.bodyLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FilledIconButton(
                onClick = { alterar(-1) },
                modifier = Modifier.size(56.dp),
                enabled = habilitado && pessoas > 1,
            ) {
                Icone(R.drawable.ic_minus, stringResource(R.string.less_people))
            }
            Text(
                pessoas.toString(),
                modifier = Modifier.semantics {
                    contentDescription = descricao
                    liveRegion = LiveRegionMode.Polite
                },
                style = MaterialTheme.typography.headlineMedium,
            )
            FilledIconButton(
                onClick = { alterar(1) },
                modifier = Modifier.size(56.dp),
                enabled = habilitado && pessoas < 50,
            ) {
                Icone(R.drawable.ic_plus, stringResource(R.string.more_people))
            }
        }
    }
}
