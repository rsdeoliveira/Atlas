package br.com.atlas.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import br.com.atlas.app.data.model.ArquivoGeografico
import br.com.atlas.app.data.repository.ArquivoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.activity.compose.BackHandler

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeusArquivosScreen(
    aoSelecionarArquivo: (ArquivoGeografico) -> Unit,
    aoVoltar: () -> Unit
) {

    val context = LocalContext.current
    val escopo = rememberCoroutineScope()
    BackHandler {
        aoVoltar()
    }

    val repository = remember {
        ArquivoRepository(context)
    }

    var arquivos by remember {
        mutableStateOf<List<ArquivoGeografico>>(emptyList())
    }

    var arquivosSelecionados by remember {
        mutableStateOf<Set<Int>>(emptySet())
    }

    var carregando by remember {
        mutableStateOf(true)
    }

    var mensagem by remember {
        mutableStateOf("")
    }

    var mostrarConfirmacao by remember {
        mutableStateOf(false)
    }


    LaunchedEffect(Unit) {
        carregando = true

        try {
            arquivos = withContext(Dispatchers.IO) {
                repository.listarArquivos()
            }

        } catch (erro: Exception) {
            mensagem = "Erro ao carregar arquivos: ${
                erro.message ?: "Falha na consulta."
            }"

        } finally {
            carregando = false
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Meus arquivos")
                },
                navigationIcon = {
                    TextButton(onClick = aoVoltar) {
                        Text("Voltar")
                    }
                }
            )
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {

            if (carregando) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }

            } else if (arquivos.isEmpty()) {

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Nenhum arquivo importado.")
                }

            } else {



                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Gerenciar arquivos",
                            style = MaterialTheme.typography.titleMedium
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    arquivosSelecionados =
                                        if (arquivosSelecionados.size == arquivos.size) {
                                            emptySet()
                                        } else {
                                            arquivos.map { it.id }.toSet()
                                        }
                                },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IndicadorCircular(
                                selecionado = arquivosSelecionados.size == arquivos.size
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = "Selecionar tudo",
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${arquivosSelecionados.size} selecionado(s)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedButton(
                                onClick = {
                                    mostrarConfirmacao = true
                                },
                                enabled = arquivosSelecionados.isNotEmpty()
                            ) {
                                Text("Excluir selecionados")
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))


                LazyColumn {

                    items(
                        items = arquivos,
                        key = { arquivo -> arquivo.id }
                    ) { arquivo ->

                        val selecionado =
                            arquivo.id in arquivosSelecionados


                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp)
                                .clickable {
                                    aoSelecionarArquivo(arquivo)
                                },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {

                                Box(
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clickable {
                                            arquivosSelecionados =
                                                if (selecionado) {
                                                    arquivosSelecionados - arquivo.id
                                                } else {
                                                    arquivosSelecionados + arquivo.id
                                                }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    IndicadorCircular(
                                        selecionado = selecionado
                                    )
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Column(
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(
                                        text = arquivo.nome,
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = "${arquivo.quantidadePontos} ponto(s)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Text(
                                        text = SimpleDateFormat(
                                            "dd/MM/yyyy HH:mm",
                                            Locale.getDefault()
                                        ).format(Date(arquivo.dataImportacao)),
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

    if (mostrarConfirmacao) {

        AlertDialog(
            onDismissRequest = {
                mostrarConfirmacao = false
            },
            title = {
                Text("Confirmar exclusão")
            },
            text = {
                Text(
                    "Deseja realmente excluir " +
                            "${arquivosSelecionados.size} arquivo(s) selecionado(s)? " +
                            "Os pontos associados e os arquivos armazenados " +
                            "também serão removidos. Essa ação não poderá ser desfeita."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {

                        mostrarConfirmacao = false

                        val idsParaExcluir = arquivosSelecionados.toList()

                        escopo.launch {

                            carregando = true

                            try {

                                withContext(Dispatchers.IO) {
                                    idsParaExcluir.forEach { id ->
                                        repository.excluirArquivo(id)
                                    }
                                }

                                arquivos = withContext(Dispatchers.IO) {
                                    repository.listarArquivos()
                                }

                                arquivosSelecionados = emptySet()

                                mensagem = ""

                            } catch (erro: Exception) {

                                mensagem = "Erro ao excluir arquivos: ${
                                    erro.message ?: "Falha na exclusão."
                                }"

                                arquivos = withContext(Dispatchers.IO) {
                                    repository.listarArquivos()
                                }

                                arquivosSelecionados = emptySet()

                            } finally {
                                carregando = false
                            }
                        }
                    }
                ) {
                    Text("Excluir")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        mostrarConfirmacao = false
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}

@Composable
private fun IndicadorCircular(
    selecionado: Boolean
) {

    Box(
        modifier = Modifier
            .size(24.dp)
            .clip(CircleShape)
            .background(
                if (selecionado) {
                    MaterialTheme.colorScheme.primary
                } else {
                    Color.Transparent
                }
            )
            .border(
                width = 2.dp,
                color = if (selecionado) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.outline
                },
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {

        if (selecionado) {
            Text(
                text = "✓",
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}
