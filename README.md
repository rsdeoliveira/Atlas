# Atlas — Sistema de Localização de Pontos

Aplicativo Android desenvolvido em **Kotlin** e **Jetpack Compose** para importar arquivos geográficos KML/KMZ, pesquisar pontos e abrir suas coordenadas em aplicativos de mapas, como o Google Maps.

O Atlas mantém os arquivos importados e os pontos extraídos no armazenamento local do dispositivo. A pesquisa é realizada sobre todos os arquivos cadastrados.

## Capturas de tela

<table>
  <tr>
    <td align="center" width="33%">
      <img src="docs/screenshots/tela-inicial.png" alt="Tela inicial do Atlas" width="280">
      <br>
      <strong>Tela inicial</strong>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/menu-lateral.png" alt="Menu lateral do Atlas" width="280">
      <br>
      <strong>Menu lateral</strong>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/estado-vazio.png" alt="Estado vazio com orientação para importar arquivos" width="280">
      <br>
      <strong>Estado sem arquivos</strong>
    </td>
  </tr>
  <tr>
    <td align="center" width="33%">
      <img src="docs/screenshots/meus-arquivos.png" alt="Gerenciamento dos arquivos importados" width="280">
      <br>
      <strong>Meus arquivos</strong>
    </td>
    <td align="center" width="33%">
      <img src="docs/screenshots/pesquisa-resultados.png" alt="Resultados de pesquisa com identificadores repetidos" width="280">
      <br>
      <strong>Pesquisa de equipamentos</strong>
    </td>
  </tr>
</table>

## Funcionalidades

- Importação de arquivos KML e KMZ.
- Importação de múltiplos arquivos em uma operação.
- Recebimento de arquivos compartilhados por aplicativos compatíveis.
- Extração de elementos geográficos do tipo `Point`.
- Armazenamento local dos arquivos importados e dos pontos extraídos.
- Pesquisa global por identificador, nome ou descrição.
- Exibição do arquivo de origem de cada resultado.
- Manutenção de registros com identificadores repetidos como resultados independentes.
- Abertura das coordenadas em aplicativo de mapas compatível, como o Google Maps.
- Listagem, seleção e exclusão de arquivos importados.
- Atualização dos dados quando um arquivo com o mesmo nome é importado novamente.
- Feedback de processamento, incluindo sucessos e falhas.
- Interface com suporte aos temas claro e escuro.

## Como funciona

### 1. Importação

O usuário seleciona um ou mais arquivos KML/KMZ pelo seletor de documentos do Android ou compartilha um arquivo com o Atlas por outro aplicativo compatível.

O aplicativo copia o arquivo para seu armazenamento privado e inicia o processamento.

### 2. Leitura e extração

- Arquivos KML são lidos como documentos XML.
- Arquivos KMZ são pacotes compactados; o aplicativo localiza e processa o conteúdo KML.
- O parser extrai os elementos `Point` e suas coordenadas.
- Informações como nome e descrição são associadas ao ponto quando disponíveis.

### 3. Validação e armazenamento

As coordenadas são verificadas antes de serem armazenadas. Pontos com coordenadas inválidas são ignorados. Arquivos sem pontos geográficos válidos ou que não possam ser processados são tratados como falhas de importação.

Os dados são persistidos localmente com Room. Não é necessário um servidor para importar ou pesquisar os arquivos.

### 4. Pesquisa

A pesquisa consulta os pontos de todos os arquivos importados. Os resultados mantêm a referência ao arquivo de origem, permitindo distinguir registros com identificadores iguais.

### 5. Abertura no mapa

Ao selecionar um resultado, o Atlas encaminha suas coordenadas ao Android para abertura em um aplicativo compatível, como o Google Maps.

## Gerenciamento de arquivos

Na opção **Meus arquivos**, o usuário pode:

- Consultar os arquivos importados, a quantidade de pontos e a data de importação.
- Selecionar arquivos individualmente ou selecionar todos.
- Excluir os arquivos selecionados.

A exclusão de um arquivo também remove os pontos associados a ele.

Quando um arquivo com o mesmo nome de outro já cadastrado é importado, o Atlas substitui o registro anterior pelos dados da nova importação.

## Tecnologias

| Tecnologia | Utilização |
|---|---|
| Kotlin | Linguagem de programação |
| Jetpack Compose | Construção da interface |
| Material 3 | Componentes visuais |
| Room | Persistência local |
| Kotlin Coroutines | Operações assíncronas |
| Android Storage Access Framework | Seleção de arquivos |
| XML/DOM | Leitura de KML |
| ZIP | Leitura de pacotes KMZ |
| Android Intents | Integração com compartilhamento e aplicativos de mapas |

## Estrutura do projeto

```text
br.com.atlas.app/
├── data/
│   ├── dao/
│   ├── database/
│   ├── model/
│   ├── parser/
│   └── repository/
├── ui/
│   ├── components/
│   ├── screens/
│   └── theme/
├── ImportRequest.kt
└── MainActivity.kt
```

## Executar o projeto

### Requisitos

- Android Studio.
- Android SDK compatível com a configuração do projeto.
- Dispositivo Android ou emulador.

### Passos

1. Clone o repositório:

   ```bash
   git clone https://github.com/rsdeoliveira/Atlas.git
   ```

2. Abra a pasta `atlas-android` no Android Studio.
3. Aguarde a sincronização do Gradle.
4. Conecte um dispositivo Android ou inicie um emulador.
5. Execute a configuração `app` pelo Android Studio.

## Testes realizados

Durante a validação funcional foram verificados:

- Importação de arquivos KML e KMZ.
- Importação de vários arquivos e conjuntos com milhares de pontos.
- Pesquisa por identificadores existentes, inexistentes e parciais.
- Pesquisa por nome e descrição.
- Identificadores repetidos no mesmo arquivo e em arquivos diferentes.
- Arquivos vazios, inválidos ou corrompidos.
- Coordenadas inválidas e valores nos limites geográficos.
- Atualização de arquivo com o mesmo nome.
- Exclusão de arquivos e dos respectivos pontos.
- Persistência após fechar e reabrir o aplicativo.
- Abertura de coordenadas no Google Maps.
- Recebimento de arquivos compartilhados.
- Navegação e apresentação da interface em diferentes dispositivos Android.

## Limitações

- O Atlas processa geometrias do tipo `Point`. Linhas e polígonos não são convertidos em pontos pesquisáveis.
- O aplicativo não possui mecanismo próprio de mapas ou navegação.
- A abertura de mapas e rotas é delegada a aplicativos externos.
- O acesso a mapas e rotas pode exigir conexão com a internet.
- Não há backend, sincronização em nuvem ou compartilhamento de banco de dados entre dispositivos.
- Os arquivos e registros importados são mantidos localmente no dispositivo.

## Repositório

Código-fonte: https://github.com/rsdeoliveira/Atlas
## Documentação e Entregas
- [Plano de Testes](docs/TestCasePlan.md)
- [Registro de Utilização da IA](docs/Registro_de_Utilizacao_da_IA_Atlas.pdf)
- [Evidências de Testes](docs/evidencias/)
- [Capturas de Tela](docs/screenshots/)

---

**Atlas — Sistema de Localização de Pontos**
