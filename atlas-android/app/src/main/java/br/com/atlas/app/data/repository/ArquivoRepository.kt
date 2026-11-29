package br.com.atlas.app.data.repository

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.room.withTransaction
import br.com.atlas.app.data.database.DatabaseProvider
import br.com.atlas.app.data.model.ArquivoGeografico
import br.com.atlas.app.data.model.Equipamento
import br.com.atlas.app.data.model.IdentificadorEquipamento
import br.com.atlas.app.data.parser.ArquivoGeograficoParser
import java.io.File
import java.io.FileOutputStream
import br.com.atlas.app.data.model.ResultadoPesquisa

class ArquivoRepository(context: Context) {

    private val appContext = context.applicationContext

    private val database = DatabaseProvider.getDatabase(appContext)

    private val arquivoDao = database.arquivoGeograficoDao()

    private val equipamentoDao = database.equipamentoDao()

    private val parser = ArquivoGeograficoParser()

    suspend fun importarArquivo(uri: Uri): ArquivoGeografico {

        val nomeRecebido = obterNomeArquivo(uri).trim().trimEnd('.')

        val tipoMime = appContext.contentResolver
            .getType(uri)
            ?.substringBefore(";")
            ?.trim()
            ?.lowercase()

        val nomeArquivo = when {
            nomeRecebido.endsWith(".kml", true) -> nomeRecebido

            nomeRecebido.endsWith(".kmz", true) -> nomeRecebido

            tipoMime == "application/vnd.google-earth.kml+xml" ->
                "$nomeRecebido.kml"

            tipoMime == "application/vnd.google-earth.kmz" ->
                "$nomeRecebido.kmz"

            else -> throw IllegalArgumentException(
                "Formato não suportado. Nome: $nomeRecebido | MIME: $tipoMime"
            )
        }

        val diretorio = File(appContext.filesDir, "arquivos_importados")

        if (!diretorio.exists()) {
            diretorio.mkdirs()
        }

        val arquivoDestino = File(
            diretorio,
            "${System.currentTimeMillis()}_$nomeArquivo"
        )

        try {

            val inputStream = appContext.contentResolver.openInputStream(uri)
                ?: throw IllegalArgumentException("Não foi possível abrir o arquivo.")

            inputStream.use { entrada ->
                FileOutputStream(arquivoDestino).use { saida ->
                    entrada.copyTo(saida)
                }
            }

            val uriLocal = Uri.fromFile(arquivoDestino)

            val pontos = try {
                parser.lerArquivo(
                    context = appContext,
                    uri = uriLocal,
                    nomeArquivo = nomeArquivo
                )
            } catch (erro: Exception) {
                throw IllegalArgumentException(
                    "O arquivo KML/KMZ está inválido ou corrompido. " +
                            "Verifique o arquivo original e tente importá-lo novamente.",
                    erro
                )
            }

            require(pontos.isNotEmpty()) {
                "Nenhum ponto geográfico encontrado no arquivo."
            }

            val resultado = database.withTransaction {

                val arquivoExistente = arquivoDao.buscarPorNome(nomeArquivo)

                val arquivo = ArquivoGeografico(
                    id = arquivoExistente?.id ?: 0,
                    nome = nomeArquivo,
                    caminhoLocal = arquivoDestino.absolutePath,
                    dataImportacao = System.currentTimeMillis(),
                    quantidadePontos = pontos.size
                )

                val arquivoId: Int

                if (arquivoExistente != null) {

                    arquivoDao.atualizar(arquivo)

                    equipamentoDao.excluirPorArquivo(arquivoExistente.id)

                    arquivoId = arquivoExistente.id

                } else {

                    arquivoId = arquivoDao.inserir(arquivo).toInt()
                }

                val equipamentos = pontos.map { ponto ->
                    Equipamento(
                        identificador = ponto.identificador,
                        nome = ponto.nome,
                        descricao = ponto.descricao,
                        latitude = ponto.latitude,
                        longitude = ponto.longitude,
                        arquivoOrigemId = arquivoId
                    )
                }

                if (equipamentos.isNotEmpty()) {
                    equipamentoDao.inserirTodos(equipamentos)
                }

                arquivo.copy(id = arquivoId) to arquivoExistente?.caminhoLocal
            }

            resultado.second?.let { caminhoAntigo ->
                if (caminhoAntigo != arquivoDestino.absolutePath) {
                    File(caminhoAntigo).delete()
                }
            }

            return resultado.first

        }
        catch (erro: Exception) {

            arquivoDestino.delete()

            throw erro
        }
    }

    suspend fun listarEquipamentosPorArquivo(
        arquivoId: Int
    ): List<Equipamento> {
        return equipamentoDao.listarPorArquivo(arquivoId)
    }
    suspend fun listarArquivos(): List<ArquivoGeografico> {
        return arquivoDao.listarTodos()
    }

    suspend fun pesquisarPontos(termo: String): List<ResultadoPesquisa> {
        val chaveExata = IdentificadorEquipamento.reconhecer(termo)
        return equipamentoDao.pesquisarComOrigem(termo, chaveExata)
    }

    suspend fun excluirArquivo(arquivoId: Int) {

        val caminhoArquivo = database.withTransaction {

            val arquivo = arquivoDao.buscarPorId(arquivoId)
                ?: return@withTransaction null

            equipamentoDao.excluirPorArquivo(arquivoId)

            arquivoDao.excluirPorId(arquivoId)

            arquivo.caminhoLocal
        }

        if (caminhoArquivo != null) {
            File(caminhoArquivo).delete()
        }
    }

    private fun obterNomeArquivo(uri: Uri): String {

        var nome = uri.lastPathSegment ?: "arquivo"

        appContext.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->

            if (cursor.moveToFirst()) {

                val indice = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)

                if (indice >= 0) {
                    nome = cursor.getString(indice) ?: nome
                }
            }
        }

        return nome
    }
}
