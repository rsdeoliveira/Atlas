# Plano e Casos de Teste — Atlas

## 1. Objetivo

Definir cenários reproduzíveis para validar as funcionalidades principais do Atlas: importação de arquivos KML/KMZ, extração e validação de pontos, pesquisa, persistência local, gerenciamento de arquivos e abertura de coordenadas em aplicativo de mapas.

Este documento é um plano. Os resultados devem ser preenchidos somente após executar cada caso em um dispositivo ou emulador Android compatível. Não considerar os resultados esperados como evidência de execução.

## 2. Escopo

Inclui os fluxos implementados no aplicativo Android e a persistência local Room. Não inclui sincronização em nuvem ou navegação própria, que não fazem parte do escopo descrito no README.

## 3. Ambiente e dados de teste

Registrar antes da execução:

- Data e hora:
- Responsável:
- Commit/versão testada:
- Sistema operacional do computador:
- Versão do Android Studio:
- Versão do Android SDK:
- Dispositivo ou emulador e versão do Android:
- Resultado da sincronização/build:

### Build de referência registrado

- Data: 28/11/2026
- Comando: `gradlew.bat --no-configuration-cache :app:assembleDebug`
- Resultado informado: `BUILD SUCCESSFUL`; 37 tarefas acionáveis, todas `UP-TO-DATE`.
- Observação: o build confirmou a configuração Gradle existente; como as tarefas estavam atualizadas, não houve recompilação de fontes nesta execução. Nenhum teste funcional foi executado.
- Evidência: saída do Gradle compartilhada nesta conversa; recomenda-se salvar também a saída completa ou uma captura na pasta de evidências da entrega.

### Reexecução solicitada em 28/11/2026

- Comando: `.\gradlew.bat --no-configuration-cache :app:assembleDebug`
- Resultado nesta sessão: bloqueado antes da compilação. O wrapper não conseguiu abrir o lock em `C:\Users\roniv\.gradle`; após conceder acesso, o Gradle ainda reportou a raiz `atlas-android` como diretório inválido/não gravável.
- Distinção: a saída de sucesso informada anteriormente pelo usuário permanece como evidência do build no ambiente local dele; esta tentativa do agente não validou a revisão atual do código.

Preparar arquivos KML/KMZ de teste com conteúdo conhecido:

1. KML válido com pontos identificados por nome, descrição e coordenadas válidas.
2. KMZ válido contendo um KML com pontos conhecidos.
3. KML sem elementos `Point`.
4. KML malformado e KMZ inválido ou sem arquivo KML.
5. KML com coordenadas fora dos limites geográficos e com valores não numéricos.
6. Dois arquivos com nomes diferentes contendo identificadores iguais.
7. Dois arquivos importáveis com o mesmo nome, mas conteúdo de pontos diferente.
8. Arquivo de tamanho representativo para avaliar importação e busca com muitos pontos.

Preservar os arquivos de entrada usados na execução para que os casos possam ser repetidos.

## 4. Critérios gerais de aprovação

- O aplicativo conclui a operação sem encerrar inesperadamente.
- Os resultados exibidos correspondem aos dados conhecidos dos arquivos de teste.
- Dados inválidos não são gravados como pontos válidos.
- As alterações persistidas continuam disponíveis depois de fechar e reabrir o aplicativo.
- Falhas apresentam feedback compreensível e não deixam registros ou arquivos parciais indevidos.
- Cada caso executado recebe resultado, evidência e observação; defeitos recebem identificador e são retestados após correção.

### Formatos de identificador fora do escopo atual

- CDC numérico de 12 dígitos (exemplo: `123456789123`).
- Componentes de subestação (exemplos: `21L3`, `02T1`, `21H1`).

Esses formatos não devem ser reconhecidos até uma versão futura explicitamente autorizada.

## 5. Casos de teste

| ID | Cenário e procedimento | Resultado esperado | Prioridade | Resultado da execução |
|---|---|---|---|---|
| CT-01 | Abrir o aplicativo em instalação sem arquivos importados. | Tela inicial abre e apresenta o estado vazio/orientação para importar. | Média | Não executado |
| CT-02 | Importar um KML válido pelo seletor do aplicativo. | Arquivo é processado; os pontos válidos ficam disponíveis na pesquisa e o arquivo aparece em “Meus arquivos”. | Alta | Não executado |
| CT-03 | Importar um KMZ válido contendo KML. | Pontos do KML interno são extraídos e ficam disponíveis para pesquisa. | Alta | Não executado |
| CT-04 | Selecionar vários KML/KMZ válidos em uma operação. | Cada arquivo válido é processado; o feedback informa o total de sucessos. | Alta | Não executado |
| CT-05 | Importar arquivo compartilhado por outro aplicativo usando `ACTION_SEND` ou abrir arquivo compatível usando `ACTION_VIEW`. | Atlas recebe o URI e processa o arquivo compatível uma única vez. | Alta | Não executado |
| CT-06 | Importar arquivo com extensão/MIME não suportado. | Importação é rejeitada com mensagem compreensível e nenhum registro é criado. | Alta | Não executado |
| CT-07 | Importar KML malformado, KMZ inválido ou KMZ sem KML interno. | Operação falha com feedback; nenhum arquivo/ponto parcial permanece cadastrado. | Alta | Não executado |
| CT-08 | Importar KML sem pontos `Point`. | Importação é recusada e informa que não foram encontrados pontos geográficos. | Alta | Não executado |
| CT-09 | Importar pontos com latitude/longitude nos limites e fora dos limites válidos. | Coordenadas válidas são aceitas; inválidas são ignoradas conforme regra do parser. | Alta | Não executado |
| CT-10 | Pesquisar por identificador completo em um dos formatos atuais aceitos. | Somente equipamentos com identificador exatamente igual aparecem, com nome do arquivo de origem. | Alta | Não executado |
| CT-11 | Pesquisar por nome e por descrição. | Resultados que correspondem ao termo aparecem. | Alta | Não executado |
| CT-12 | Pesquisar termo inexistente e limpar o campo de pesquisa. | Termo inexistente não mostra resultados; ao limpar, a lista de resultados da pesquisa é removida. | Média | Não executado |
| CT-13 | Importar pontos com identificadores iguais no mesmo arquivo e em arquivos diferentes. | Registros distintos continuam disponíveis; cada resultado mostra sua origem. | Alta | Não executado |
| CT-14 | Importar novamente arquivo com o mesmo nome e conteúdo diferente. | Registro do arquivo é atualizado, pontos antigos associados são substituídos e não aparecem duplicados. | Alta | Não executado |
| CT-15 | Abrir “Meus arquivos” e selecionar um arquivo. | Aplicativo mostra os pontos daquele arquivo e seus dados. | Média | Não executado |
| CT-16 | Excluir um arquivo selecionado após confirmar. | Arquivo e pontos associados deixam de aparecer; demais arquivos e pontos permanecem. | Alta | Não executado |
| CT-17 | Cancelar o diálogo de exclusão. | Nenhum arquivo ou ponto é removido. | Média | Não executado |
| CT-18 | Fechar e reabrir o aplicativo após importação. | Arquivos e pontos persistidos continuam disponíveis para pesquisa. | Alta | Não executado |
| CT-19 | Selecionar um resultado de pesquisa com aplicativo de mapas instalado. | Intent de coordenadas é aberta no aplicativo compatível, com latitude e longitude corretas. | Média | Não executado |
| CT-20 | Selecionar resultado sem aplicativo de mapas compatível (se possível no ambiente). | Aplicativo trata a ausência de destino sem encerramento inesperado e informa ou apresenta alternativa apropriada. | Média | Não executado |
| CT-21 | Importar e pesquisar arquivo grande com milhares de pontos. | Operações concluem sem encerramento inesperado; registrar duração e comportamento percebido. | Média | Não executado |
| CT-22 | Repetir importação enquanto o dispositivo sofre recriação da Activity/rotação, quando aplicável. | A mesma solicitação recebida não é processada em duplicidade. | Média | Não executado |
| CT-23 | Parser unitário: processar KML válido com nome, descrição e coordenadas conhecidas. | Um ponto é retornado com os valores esperados. | Alta | Aprovado na suíte JVM em 28/11/2026 |
| CT-24 | Parser unitário: misturar coordenadas malformadas, fora dos limites e válidas. | Registros inválidos são ignorados e o ponto válido permanece correto. | Alta | Aprovado na suíte JVM em 28/11/2026 |
| CT-25 | Parser unitário: fornecer XML com declaração DOCTYPE/entidade. | Parser rejeita o documento e não expande entidades. | Alta | Aprovado na suíte JVM em 28/11/2026 |
| CT-26 | Teste instrumentado: executar parser no Android com KML válido, DOCTYPE interno e entidade externa. | KML válido é lido e declarações DOCTYPE/entidade são rejeitadas pelo parser nativo do Android. | Alta | 3 testes aprovados no emulador Galaxy_A03, Android API 34, em 28/11/2026 |
| CT-27 | Parser JVM e instrumentado: usar elementos filhos e CDATA em `name` e `description`. | Texto descendente é concatenado com espaços e CDATA, equivalente a `textContent`. | Alta | Aprovado nas suítes JVM e instrumentada em 28/11/2026 |
| CT-28 | Parser JVM e instrumentado: incluir dois Points com coordenadas diferentes no mesmo Placemark. | Somente as coordenadas do primeiro Point são usadas. | Alta | Aprovado nas suítes JVM e instrumentada em 28/11/2026 |
| CT-29 | Parser JVM e instrumentado: primeiro Point sem coordenadas e primeiro Point com coordenadas inválidas, ambos seguidos por Point válido. | Em ambos os casos, o Placemark é descartado; coordenadas do Point posterior não são utilizadas. | Alta | Aprovado nas suítes JVM e instrumentada em 28/11/2026 |
| CT-30 | Parser JVM: importar os identificadores `1234`, `12345`, `123456`, `12345678912`, `BO123456789`, `D0123456789`, `001234`, `PB123456789`, `E0123456789` e `W0123456789`. | Cada ponto recebe o identificador textual original, incluindo zeros iniciais. Aprovação: todos correspondem exatamente aos valores da entrada. | Alta | Aprovado: suíte JVM em 29/11/2026 |
| CT-31 | Parser JVM: importar valores fora dos formatos atuais, incluindo `123`, `1234567`, `12345678`, `123456789123`, `21L3`, `02T1`, `21H1`, texto com letras/dígitos misturados, espaços e vazio. | Pontos com coordenadas válidas continuam preservados, mas identificador fica nulo. Aprovação: nenhum valor fora dos padrões atuais é reconhecido. | Alta | Aprovado: suíte JVM em 29/11/2026 |
| CT-32 | Parser instrumentado: repetir amostras numéricas e alfanuméricas válidas e inválidas no runtime Android. | Identificadores seguem os mesmos critérios da JVM; nome, descrição e coordenadas não mudam. Aprovação: campos conferem com entrada. | Alta | Aprovado: Android 14 em 29/11/2026 |
| CT-33 | Pesquisa Room: pesquisar cada formato válido, incluindo códigos com zero inicial, e valores semelhantes por prefixo/sufixo. | Cada busca retorna o identificador exato. Aprovação: resultados corretos para os dez formatos válidos e ausência de correspondência parcial nos exemplos semelhantes. | Alta | Aprovado: Android 14 em 29/11/2026 |
| CT-34 | Pesquisa Room: pesquisar valor com correspondência parcial em identificador, CDC de 12 dígitos e código de subestação. | Nenhum resultado por identificador parcial ou por formatos futuros fora do escopo. Aprovação: lista vazia quando não há correspondência textual em nome/descrição. | Alta | Aprovado: Android 14 em 29/11/2026 |
| CT-35 | Pesquisa Room: pesquisar termos presentes em nome e descrição e depois termo vazio. | Busca textual parcial continua funcionando e termo vazio retorna zero resultados. Aprovação: correspondência correta nos dois campos e lista vazia para termo vazio. | Alta | Aprovado: Android 14 em 29/11/2026 |
| CT-36 | Teste de sobrecarga: selecionar e importar 19 arquivos KML/KMZ. | Teste executado pelo usuário; o aplicativo permaneceu funcional após a importação. A quantidade de pontos não foi contabilizada. | Média | Aprovado: confirmado pelo usuário |

## 6. Registro individual de execução

Copiar este bloco para cada execução ou manter uma planilha vinculada ao caso:

- ID do caso:
- Data/hora:
- Responsável:
- Commit/versão:
- Ambiente/dispositivo:
- Passos realmente executados:
- Resultado esperado:
- Resultado observado:
- Status: Não executado / Aprovado / Reprovado / Bloqueado
- Evidência (captura, log ou arquivo):
- Defeito associado (ID):
- Observações:

## 7. Registro de defeitos e retestes

| ID | Caso relacionado | Descrição e passos para reproduzir | Severidade | Estado | Commit da correção | Resultado do reteste/evidência |
|---|---|---|---|---|---|---|
| D-01 | CT-25, CT-26 | A configuração DOM usava FEATURE_SECURE_PROCESSING, não suportado no Android, e recursos específicos do Xerces sem garantia de suporte. | Alta | Corrigido e retestado | Não commitado | 4/4 testes JVM e 4/4 testes instrumentados aprovados; teste instrumentado no Android API 34 |

### Reteste do parser em 28/11/2026

- Comando JVM: `gradlew.bat :app:testDebugUnitTest` — `BUILD SUCCESSFUL`; 4 testes aprovados, 0 reprovados.
- Comando Android: `gradlew.bat :app:connectedDebugAndroidTest` — `BUILD SUCCESSFUL`; 4 testes aprovados, 0 reprovados, incluindo 3 testes do parser.
- Dispositivo: emulador `Galaxy_A03` (AVD), API 34 (Android 14).
- Build: `gradlew.bat :app:assembleDebug` — `BUILD SUCCESSFUL`.
- Limitação: a configuração mínima suportada (API 26) não foi testada diretamente; a compatibilidade foi exercitada no runtime Android API 34.

### Reteste de regressão do parser em 28/11/2026

- `:app:testDebugUnitTest` — `BUILD SUCCESSFUL`; 7 testes aprovados, 0 reprovados: 6 testes de `KmlParserTest` e 1 teste de exemplo.
- `:app:assembleDebug` — `BUILD SUCCESSFUL`.
- `:app:connectedDebugAndroidTest` — `BUILD SUCCESSFUL`; 7 testes aprovados, 0 reprovados: 6 testes instrumentados do parser e 1 teste de exemplo.
- Dispositivo: emulador `Galaxy_A03` (AVD), Android API 34.
- Casos novos CT-27, CT-28 e CT-29 foram aprovados em ambas as suítes. CT-29 cobriu Point inicial ausente e Point inicial com coordenadas fora dos limites, ambos seguidos por Point válido. Os testes existentes de rejeição de DOCTYPE e entidade externa também passaram.

## 8. Resumo dos resultados

Preencher após a execução da campanha:

- Casos executados:
- Aprovados:
- Reprovados:
- Bloqueados:
- Defeitos abertos:
- Defeitos corrigidos e retestados:
- Responsável pela validação:
- Data de conclusão:
- Evidências reunidas em:


### Validação solicitada nesta sessão — 28/11/2026

- Cenários CT-27, CT-28 e CT-29 já estavam implementados nas suítes JVM e instrumentada antes desta execução. Não foi necessário alterar `KmlParser.kt` nem os arquivos de teste: o parser já agrega texto, CDATA e texto de elementos filhos e mantém a seleção do primeiro `Point`, descartando o Placemark se ele não fornecer coordenadas válidas.
- `:app:testDebugUnitTest --rerun-tasks` — `BUILD SUCCESSFUL`; 7 testes executados: 6 em `KmlParserTest` e 1 teste de exemplo; 0 falhas, 0 erros, 0 ignorados.
- `:app:assembleDebug --rerun-tasks` — `BUILD SUCCESSFUL`; 37 tarefas executadas.
- `:app:connectedDebugAndroidTest` — não executado: `adb devices -l` não listou dispositivos disponíveis. Nenhum emulador ou imagem Android foi iniciado/instalado nesta sessão.
- Compatibilidade instrumentada observada nesta sessão: não validada. Os resultados de API 34 registrados na seção anterior são históricos e não fazem parte desta execução.

### Validação da chave de seis dígitos — 29/11/2026

- `:app:testDebugUnitTest` — não executado. A primeira tentativa foi bloqueada pelo lock do cache Gradle; após liberar o acesso ao cache, o Gradle falhou durante a configuração, antes de executar tarefas, informando que o diretório do projeto era inválido/não gravável.
- `:app:assembleDebug` — não executado pelo mesmo erro de configuração do diretório do projeto.
- `:app:connectedDebugAndroidTest` — não executado. `adb devices -l` não conseguiu iniciar o servidor ADB (`could not read ok from ADB Server`), portanto não foi possível confirmar dispositivo/emulador disponível. A configuração Gradle também está bloqueada pelo erro de diretório.
- Uma cópia temporária do módulo em `work/atlas-android-validation` apresentou a mesma falha de diretório no Gradle; nenhum resultado dessa cópia é contado como teste aprovado.
- Resultado desta validação: 0 testes executados, 0 aprovados e 0 reprovados; testes e compilação permanecem sem validação neste ambiente.

### Revisão dos formatos de identificador — 29/11/2026

- `:app:testDebugUnitTest` — `BUILD SUCCESSFUL`; XMLs registram 8 testes: 8 aprovados, 0 falhos/erros e 0 ignorados (7 de `KmlParserTest`, 1 de `ExampleUnitTest`).
- `:app:connectedDebugAndroidTest` — `BUILD SUCCESSFUL`; relatório XML registra 12 testes: 12 aprovados, 0 falhos/erros e 0 ignorados (7 de `KmlParserAndroidTest`, 4 de `EquipamentoDaoSearchTest`, 1 de `ExampleInstrumentedTest`). A execução instrumentada está confirmada pelos casos individuais e pelo dispositivo reportado: Motorola Edge 30 Fusion, Android 14.
- `:app:assembleDebug` — `BUILD SUCCESSFUL`, conforme saída PowerShell informada pelo responsável pela validação.
- Os resultados de teste anteriores da revisão de seis dígitos são históricos; os totais acima correspondem aos relatórios atuais dos formatos de identificador.
