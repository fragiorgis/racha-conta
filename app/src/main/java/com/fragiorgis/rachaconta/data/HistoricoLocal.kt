package com.fragiorgis.rachaconta.data

import com.fragiorgis.rachaconta.model.ContaSalva
import java.io.File
import java.nio.file.Files
import java.nio.file.NoSuchFileException
import java.nio.file.StandardCopyOption.ATOMIC_MOVE
import java.nio.file.StandardCopyOption.REPLACE_EXISTING
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

class HistoricoLocal(pasta: File) {
    private val arquivo = pasta.toPath().resolve(NOME_ARQUIVO)
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun ler(): List<ContaSalva> = withContext(Dispatchers.IO) {
        val texto = try {
            Files.newBufferedReader(arquivo).use { it.readText() }
        } catch (_: NoSuchFileException) {
            return@withContext emptyList()
        }
        json.decodeFromString<List<ContaSalva>>(texto).also { contas ->
            require(contas.map { it.id }.toSet().size == contas.size)
        }
    }

    suspend fun gravar(contas: List<ContaSalva>): Unit = withContext(Dispatchers.IO) {
        val temporario = Files.createTempFile(arquivo.parent, "historico-", ".tmp").toFile()
        try {
            temporario.outputStream().use { saida ->
                saida.write(json.encodeToString(contas).encodeToByteArray())
                saida.fd.sync()
            }
            Files.move(temporario.toPath(), arquivo, ATOMIC_MOVE, REPLACE_EXISTING)
        } finally {
            temporario.delete()
        }
    }

    companion object {
        const val NOME_ARQUIVO = "historico.json"
    }
}
