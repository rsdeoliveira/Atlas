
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
import br.com.atlas.app.R
import br.com.atlas.app.data.model.PontoGeografico
import br.com.atlas.app.data.repository.ArquivoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import br.com.atlas.app.data.model.ResultadoPesquisa
import kotlinx.coroutines.delay
import android.content.Intent
import android.content.ActivityNotFoundException
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.clickable
import br.com.atlas.app.ImportRequest
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.TextButton

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(importRequest: ImportRequest? = null) {

    val context = LocalContext.current
    val escopo = rememberCoroutineScope()

    val estadoMenu = rememberDrawerState(
        initialValue = DrawerValue.Closed
    )

    val repository = remember {
        ArquivoRepository(context)
    }

    var resultados by remember {
        mutableStateOf<List<ResultadoPesquisa>>(emptyList())
    }

    var pontos by remember {
        mutableStateOf<List<PontoGeografico>>(emptyList())
    }

    var existemArquivosImportados by remember {
        mutableStateOf(false)
    }

    var mensagem by remember {
        mutableStateOf("")
    }

    var carregando by remember {
        mutableStateOf(false)
    }

    var detalhesErrosExpandidos by remember {
        mutableStateOf(false)
    }

    var pesquisa by remember {
        mutableStateOf("")
    }

    LaunchedEffect(Unit) {
        existemArquivosImportados = withContext(Dispatchers.IO) {
            repository.listarArquivos().isNotEmpty()
        }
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

                    existemArquivosImportados = withContext(Dispatchers.IO) {
                        repository.listarArquivos().isNotEmpty()
                    }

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

                    carregando = false

// Remove o feedback após 3 segundos
                    delay(3000)
                    mensagem = ""
                    detalhesErrosExpandidos = false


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

                escopo.launch {
                    existemArquivosImportados = withContext(Dispatchers.IO) {
                        repository.listarArquivos().isNotEmpty()
                    }
                }
            }
        )

    } else {

        ModalNavigationDrawer(
            drawerState = estadoMenu,
            drawerContent = {
                ModalDrawerSheet {

                    Spacer(modifier = Modifier.height(24.dp))

                    // Cabeçalho do menu
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp),
                        horizontalAlignment = Alignment.Start
                    ) {
                        Text(
                            text = "Atlas",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "Localização de Pontos",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    HorizontalDivider()

                    Spacer(modifier = Modifier.height(12.dp))

                    // Meus arquivos
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null
                            )
                        },
                        label = {
                            Text("Meus arquivos")
                        },
                        selected = false,
                        onClick = {
                            escopo.launch {
                                estadoMenu.close()
                                mostrarMeusArquivos = true
                            }
                        }
                    )

                    // Importar KML/KMZ
                    NavigationDrawerItem(
                        icon = {
                            Icon(
                                imageVector = Icons.Default.FileUpload,
                                contentDescription = null
                            )
                        },
                        label = {
                            Text("Importar KML/KMZ")
                        },
                        selected = false,
                        onClick = {
                            escopo.launch {
                                estadoMenu.close()

                                seletorArquivo.launch(
                                    arrayOf(
                                        "application/vnd.google-earth.kml+xml",
                                        "application/vnd.google-earth.kmz",
                                        "application/xml",
                                        "text/xml",
                                        "application/zip"
                                    )
                                )
                            }
                        }
                    )
                }
            }
        ) {

            Scaffold(
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Atlas",
                                    style = MaterialTheme.typography.titleLarge
                                )

                                Text(
                                    text = "Sistema de Localização de Pontos",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        },
                        navigationIcon = {
                            TextButton(
                                onClick = {
                                    escopo.launch {
                                        estadoMenu.open()
                                    }
                                }
                            ) {
                                Text("☰")
                            }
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

                    Spacer(modifier = Modifier.height(16.dp))


                    OutlinedTextField(
                        value = pesquisa,
                        onValueChange = { pesquisa = it },
                        label = { Text("Digite o número ou nome do ponto") },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !carregando && existemArquivosImportados,
                        singleLine = true,
                        shape = RoundedCornerShape(50.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedBorderColor = MaterialTheme.colorScheme.primary
                        )
                    )

                    if (!existemArquivosImportados && !carregando) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Folder,
                                contentDescription = null,
                                modifier = Modifier.size(40.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Nenhum arquivo importado",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Carregue seus arquivos para começar a localizar equipamentos.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Spacer(modifier = Modifier.height(16.dp))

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
                                    .height(50.dp),
                                enabled = !carregando
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FileUpload,
                                    contentDescription = null
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                Text("Carregar arquivos KML/KMZ")
                            }
                        }
                    }

                    if (carregando) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(24.dp),
                                strokeWidth = 2.dp
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = "Importando arquivos...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (mensagem.isNotBlank() && !carregando) {

                        val linhasMensagem = mensagem.lines().filter { it.isNotBlank() }
                        val resumo = linhasMensagem.take(2)
                        val detalhesErros = linhasMensagem.drop(2)

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {

                                // Resumo da importação
                                resumo.forEachIndexed { indice, texto ->

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = if (indice == 0) {
                                                Icons.Default.CheckCircle
                                            } else {
                                                Icons.Default.ErrorOutline
                                            },
                                            contentDescription = null,
                                            tint = if (indice == 0) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.error
                                            }
                                        )

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Text(
                                            text = texto,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }

                                    if (indice < resumo.lastIndex) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                }

                                // Detalhes dos erros
                                if (detalhesErros.isNotEmpty()) {

                                    Spacer(modifier = Modifier.height(12.dp))

                                    HorizontalDivider()

                                    TextButton(
                                        onClick = {
                                            detalhesErrosExpandidos =
                                                !detalhesErrosExpandidos
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = if (detalhesErrosExpandidos) {
                                                "Ocultar detalhes dos erros"
                                            } else {
                                                "Ver detalhes dos erros"
                                            }
                                        )

                                        Icon(
                                            imageVector = if (detalhesErrosExpandidos) {
                                                Icons.Default.ExpandLess
                                            } else {
                                                Icons.Default.ExpandMore
                                            },
                                            contentDescription = null
                                        )
                                    }

                                    if (detalhesErrosExpandidos) {
                                        detalhesErros.forEach { erro ->

                                            Text(
                                                text = erro,
                                                modifier = Modifier.padding(
                                                    vertical = 6.dp
                                                ),
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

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
                        items(resultados) { resultado ->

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

                                        try {
                                            context.startActivity(intent)
                                        } catch (_: ActivityNotFoundException) {
                                            Toast.makeText(
                                                context,
                                                context.getString(R.string.no_map_app_found),
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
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
}
