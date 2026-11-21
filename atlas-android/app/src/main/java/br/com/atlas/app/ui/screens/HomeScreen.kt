package br.com.atlas.app.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import br.com.atlas.app.data.model.PontoGeografico
import br.com.atlas.app.data.parser.ArquivoGeograficoParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen() {

    val context = LocalContext.current
    val escopo = rememberCoroutineScope()

    var pontos by remember {
        mutableStateOf<List<PontoGeografico>>(emptyList())
    }

    var mensagem by remember {
        mutableStateOf("Nenhum arquivo importado.")
    }

    var carregando by remember {
        mutableStateOf(false)
    }

    var pesquisa by remember {
        mutableStateOf("")
    }

    val parser = remember {
        ArquivoGeograficoParser()
    }

    val seletorArquivo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->

        if (uri != null) {

            escopo.launch {

                carregando = true
                mensagem = "Processando arquivo..."

                try {

                    val resultado = withContext(Dispatchers.IO) {

                        val nomeArquivo = obterNomeArquivo(context, uri)

                        parser.lerArquivo(
                            context = context,
                            uri = uri,
                            nomeArquivo = nomeArquivo
                        )
                    }

                    pontos = resultado

                    mensagem = "${resultado.size} ponto(s) encontrado(s)."

                } catch (erro: Exception) {

                    pontos = emptyList()

                    mensagem = "Erro ao importar: ${
                        erro.message ?: "Falha na leitura do arquivo."
                    }"

                } finally {

                    carregando = false
                }
            }
        }
    }

    val pontosFiltrados = pontos.filter { ponto ->

        val termo = pesquisa.trim()

        termo.isEmpty() ||
                ponto.nome.orEmpty().contains(termo, ignoreCase = true) ||
                ponto.descricao.orEmpty().contains(termo, ignoreCase = true)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Atlas")
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = "Sistema de Localização de Pontos",
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    seletorArquivo.launch(
                        arrayOf(
                            "application/vnd.google-earth.kml+xml",
                            "application/vnd.google-earth.kmz",
                            "application/xml",
                            "text/xml",
                            "application/zip"
                        )
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !carregando
            ) {
                Text("Importar arquivo KML/KMZ")
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (carregando) {
                CircularProgressIndicator()
            }

            Text(
                text = mensagem,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedButton(
                onClick = {
                    // Lista de arquivos será implementada posteriormente.
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Meus arquivos")
            }

            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = pesquisa,
                onValueChange = {
                    pesquisa = it
                },
                label = {
                    Text("Pesquisar ponto")
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = pontos.isNotEmpty()
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (pesquisa.isNotBlank()) {

                Text(
                    text = "${pontosFiltrados.size} resultado(s) encontrado(s).",
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 350.dp)
            ) {

                items(pontosFiltrados.take(50)) { ponto ->

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                    ) {

                        Text(
                            text = ponto.nome ?: "Ponto sem nome",
                            style = MaterialTheme.typography.titleSmall
                        )

                        if (!ponto.descricao.isNullOrBlank()) {
                            Text(
                                text = ponto.descricao,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }

                        Text(
                            text = "Latitude: ${ponto.latitude}\nLongitude: ${ponto.longitude}",
                            style = MaterialTheme.typography.bodySmall
                        )

                        HorizontalDivider()
                    }
                }
            }
        }
    }
}

private fun obterNomeArquivo(
    context: Context,
    uri: Uri
): String {

    var nome = uri.lastPathSegment ?: "arquivo"

    context.contentResolver.query(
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