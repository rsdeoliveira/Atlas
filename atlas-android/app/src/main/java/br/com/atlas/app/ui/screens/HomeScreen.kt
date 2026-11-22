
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults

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
        mutableStateOf("")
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


                    val mensagemSucesso =
                        "${resultado.first} arquivo(s) processado(s) com sucesso."

                    mensagem = buildString {
                        append(mensagemSucesso)

                        if (resultado.second.isNotEmpty()) {
                            append("\n${resultado.second.size} arquivo(s) com erro.")

                            resultado.second.forEach { erro ->
                                append("\n\n$erro")
                            }
                        }
                    }

// Remove a mensagem de sucesso após 3 segundo.
                    if (resultado.second.isEmpty()) {
                        delay(3000)

                        if (mensagem == mensagemSucesso) {
                            mensagem = ""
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
                pesquisa = ""
                resultados = emptyList()
                pontos = emptyList()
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
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                // Subtítulo
                Text(
                    text = "Sistema de Localização de Pontos",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Importação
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    enabled = !carregando
                ) {
                    Text("Importar arquivo KML/KMZ")
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Meus arquivos
                OutlinedButton(
                    onClick = {
                        mostrarMeusArquivos = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    enabled = !carregando
                ) {
                    Text("Meus arquivos")
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Mensagem de importação e carregamento
                if (carregando) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.height(12.dp))
                }

                if (mensagem.isNotBlank()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Text(
                            text = mensagem,
                            modifier = Modifier.padding(16.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Pesquisa
                Text(
                    text = "Localizar equipamento",
                    modifier = Modifier.fillMaxWidth(),
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = pesquisa,
                    onValueChange = { pesquisa = it },
                    label = { Text("Digite o número ou nome do ponto") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !carregando,
                    singleLine = true,
                    shape = RoundedCornerShape(50.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedBorderColor = MaterialTheme.colorScheme.primary
                    )
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (pesquisa.isNotBlank()) {
                    Text(
                        text = "${resultados.size} resultado(s) encontrado(s).",
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Resultados

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    items(resultados.take(50)) { resultado ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable {
                                    val coordenadas = Uri.parse(
                                        "geo:${resultado.latitude},${resultado.longitude}?q=${resultado.latitude},${resultado.longitude}"
                                    )

                                    val intent = Intent(
                                        Intent.ACTION_VIEW,
                                        coordenadas
                                    )

                                    context.startActivity(intent)
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = resultado.identificador
                                        ?: resultado.nome
                                        ?: "Ponto sem identificação",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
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
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = "Origem: ${resultado.nomeArquivo}",
                                    style = MaterialTheme.typography.labelMedium
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Text(
                                    text = "Latitude: ${resultado.latitude}\nLongitude: ${resultado.longitude}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

