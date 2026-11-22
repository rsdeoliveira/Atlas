
package br.com.atlas.app.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MeusArquivosScreen(
    aoSelecionarArquivo: (ArquivoGeografico) -> Unit,
    aoVoltar: () -> Unit
) {

    val context = LocalContext.current
    val escopo = rememberCoroutineScope()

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

            mensagem = if (arquivos.isEmpty()) {
                "Nenhum arquivo importado."
            } else {
                ""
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
                    Text(mensagem)
                }

            } else {

                Text(
                    text = "${arquivos.size} arquivo(s) importado(s).",
                    style = MaterialTheme.typography.titleMedium
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "${arquivosSelecionados.size} arquivo(s) selecionado(s).",
                    style = MaterialTheme.typography.bodySmall
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedButton(
                    onClick = {
                        mostrarConfirmacao = true
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = arquivosSelecionados.isNotEmpty()
                ) {
                    Text("Excluir selecionados")
                }

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn {

                    items(
                        items = arquivos,
                        key = { arquivo -> arquivo.id }
                    ) { arquivo ->

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {

                            Checkbox(
                                checked = arquivo.id in arquivosSelecionados,
                                onCheckedChange = { selecionado ->

                                    arquivosSelecionados =
                                        if (selecionado) {
                                            arquivosSelecionados + arquivo.id
                                        } else {
                                            arquivosSelecionados - arquivo.id
                                        }
                                }
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        aoSelecionarArquivo(arquivo)
                                    }
                                    .padding(vertical = 8.dp)
                            ) {

                                Text(
                                    text = arquivo.nome,
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    text = "${arquivo.quantidadePontos} ponto(s)",
                                    style = MaterialTheme.typography.bodyMedium
                                )

                                Text(
                                    text = SimpleDateFormat(
                                        "dd/MM/yyyy HH:mm",
                                        Locale.getDefault()
                                    ).format(Date(arquivo.dataImportacao)),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        HorizontalDivider()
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

                                mensagem = if (arquivos.isEmpty()) {
                                    "Nenhum arquivo importado."
                                } else {
                                    "${idsParaExcluir.size} arquivo(s) excluído(s)."
                                }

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
