
package br.com.atlas.app.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import br.com.atlas.app.data.model.PontoGeografico
import br.com.atlas.app.data.repository.ArquivoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import br.com.atlas.app.data.model.ResultadoPesquisa
import kotlinx.coroutines.delay
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import br.com.atlas.app.ImportRequest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(importRequest: ImportRequest? = null) {

    val context = LocalContext.current
    val escopo = rememberCoroutineScope()

    val repository = remember {
        ArquivoRepository(context)
    }

    var resultados by remember {
        mutableStateOf<List<ResultadoPesquisa>>(emptyList())
    }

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

    LaunchedEffect(pesquisa) {
        val termo = pesquisa.trim()

        if (termo.isBlank()) {
            resultados = emptyList()
        } else {
            delay(300)

            try {
                resultados = withContext(Dispatchers.IO) {
                    repository.pesquisarPontos(termo)
                }
            } catch (erro: Exception) {
                mensagem = "Erro na pesquisa: ${
                    erro.message ?: "Falha na consulta."
                }"
            }
        }
    }

    var mostrarMeusArquivos by remember {
        mutableStateOf(false)
    }

    var handledImportRequestId by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    val processarImportacoes: (List<Uri>) -> Unit = { uris ->
        if (uris.isNotEmpty()) {
            escopo.launch {
                carregando = true
                mensagem = "Processando ${uris.size} arquivo(s)..."

                try {
                    val resultado = withContext(Dispatchers.IO) {
                        var sucessos = 0
                        val falhas = mutableListOf<String>()
                        uris.forEachIndexed { indice, uri ->
                            try {
                                repository.importarArquivo(uri)
                                sucessos++
                            } catch (erro: Exception) {
                                falhas.add(
                                    "Arquivo ${indice + 1}: ${erro.message ?: "Falha na importação."}"
                                )
                            }
                        }
                        sucessos to falhas
                    }

                    pontos = emptyList()
                    pesquisa = ""

                    mensagem = buildString {
                        append("${resultado.first} arquivo(s) processado(s) com sucesso.")

                        if (resultado.second.isNotEmpty()) {
                            append("\n${resultado.second.size} arquivo(s) com erro.")

                            resultado.second.forEach { erro ->
                                append("\n\n$erro")
                            }
                        }
                    }

                } finally {
                    carregando = false
                }
            }
        }
    }

    LaunchedEffect(importRequest?.id) {
        val request = importRequest
        if (request != null && request.id != handledImportRequestId) {
            // Record before launching so activity recreation cannot start this URI twice.
            handledImportRequestId = request.id
            processarImportacoes(request.uris)
        }
    }


    val seletorArquivo = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        processarImportacoes(uris)
    }


    if (mostrarMeusArquivos) {

        MeusArquivosScreen(

            aoSelecionarArquivo = { arquivo ->

                escopo.launch {

                    mostrarMeusArquivos = false
                    carregando = true
                    mensagem = "Carregando pontos do arquivo..."

                    try {

                        val resultado = withContext(Dispatchers.IO) {

                            val equipamentos =
                                repository.listarEquipamentosPorArquivo(arquivo.id)

                            equipamentos.map { equipamento ->

                                PontoGeografico(
                                    identificador = equipamento.identificador,
                                    nome = equipamento.nome,
                                    descricao = equipamento.descricao,
                                    latitude = equipamento.latitude,
                                    longitude = equipamento.longitude
                                )
                            }
                        }

                        pontos = resultado
                        pesquisa = ""

                        mensagem = "${resultado.size} ponto(s) encontrados em ${arquivo.nome}."

                    } catch (erro: Exception) {

                        mensagem = "Erro ao carregar arquivo: ${
                            erro.message ?: "Falha na consulta."
                        }"

                    } finally {

                        carregando = false
                    }
                }
            },

            aoVoltar = {
                mostrarMeusArquivos = false
            }
        )

    } else {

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
                        mostrarMeusArquivos = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !carregando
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
                    enabled = !carregando
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (pesquisa.isNotBlank()) {

                    Text(
                        text = "${resultados.size} resultado(s) encontrado(s).",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }


                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 350.dp)
                ) {
                    items(resultados.take(50)) { resultado ->

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val coordenadas = Uri.parse(
                                        "geo:${resultado.latitude},${resultado.longitude}?q=${resultado.latitude},${resultado.longitude}"
                                    )

                                    val intent = Intent(Intent.ACTION_VIEW, coordenadas)

                                    context.startActivity(intent)
                                }
                                .padding(vertical = 8.dp)
                        ) {

                            Text(
                                text = resultado.identificador
                                    ?: resultado.nome
                                    ?: "Ponto sem identificação",
                                style = MaterialTheme.typography.titleSmall
                            )

                            if (!resultado.nome.isNullOrBlank()) {
                                Text(
                                    text = resultado.nome,
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }

                            if (!resultado.descricao.isNullOrBlank()) {
                                Text(
                                    text = resultado.descricao,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            Text(
                                text = "Origem: ${resultado.nomeArquivo}",
                                style = MaterialTheme.typography.labelMedium
                            )

                            Text(
                                text = "Latitude: ${resultado.latitude}\nLongitude: ${resultado.longitude}",
                                style = MaterialTheme.typography.bodySmall
                            )

                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }
}
