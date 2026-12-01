# Atlas — Sistema de Localização de Pontos

O Atlas é um aplicativo Android para importar dados geográficos de arquivos KML e KMZ, consultar equipamentos e abrir suas coordenadas em aplicativos de mapas. Ele organiza os pontos no próprio dispositivo para facilitar a busca por identificador, nome ou descrição.

## Visão geral

O usuário importa um ou mais arquivos pelo seletor de documentos do Android ou compartilha/abre um arquivo compatível com o Atlas. O aplicativo lê os elementos `Point`, valida as coordenadas e armazena os arquivos e registros localmente. A pesquisa consulta os dados importados e apresenta a origem e as coordenadas de cada resultado.

### Tecnologias principais

| Tecnologia | Uso |
|---|---|
| Kotlin e Jetpack Compose | Aplicativo Android e interface |
| Material 3 | Componentes visuais |
| Room | Persistência local |
| Kotlin Coroutines | Operações assíncronas |
| Android Storage Access Framework e Intents | Seleção, abertura e compartilhamento de arquivos |
| XML Pull Parser e ZIP | Leitura de KML e conteúdo KML em KMZ |

## Funcionalidades

- Importação de arquivos KML e KMZ, inclusive múltiplos arquivos na mesma seleção.
- Recebimento de arquivos por compartilhamento ou abertura em aplicativos compatíveis.
- Extração e validação de coordenadas de elementos geográficos `Point`.
- Armazenamento local dos arquivos e pontos importados com Room.
- Pesquisa de identificadores reconhecidos por correspondência exata e busca textual por nome ou descrição.
- Exibição de identificador, nome, descrição, coordenadas e arquivo de origem quando disponíveis.
- Exibição dos resultados em lista rolável, sem o corte anterior de 50 itens.
- Abertura das coordenadas em aplicativo de mapas compatível. Se não houver um aplicativo disponível, o Atlas apresenta uma mensagem.
- Consulta, seleção e exclusão de arquivos importados; a exclusão também remove os pontos associados.
- Substituição dos dados anteriores quando outro arquivo com o mesmo nome é importado.
- Interface que acompanha o tema claro ou escuro do sistema.

## Capturas de tela

As imagens abaixo são capturas existentes da interface do Atlas.

<p align="center">
  <img src="docs/screenshots/tela-inicial.png" alt="Tela inicial do Atlas" width="240">
  <img src="docs/screenshots/pesquisa-resultados.png" alt="Pesquisa com resultados e coordenadas" width="240">
  <img src="docs/screenshots/meus-arquivos.png" alt="Gerenciamento de arquivos importados" width="240">
</p>

[Ver a galeria de capturas](docs/screenshots/).

## Documentação

- [Manual do Usuário (PDF)](docs/Manual_do_Usuário.pdf)
- [Relatório de Utilização de IA (PDF)](docs/Relatório_de_Utilização_de_IA.pdf)
- [Plano e Casos de Teste](docs/TestCasePlan.md)
- [Evidências de testes disponíveis no repositório](docs/evidencias/testes/)

A apresentação final de slides não está disponível neste repositório.

## Requisitos e ambiente de desenvolvimento

| Componente | Versão/configuração do projeto |
|---|---|
| JDK para o daemon Gradle | 25, definido em `atlas-android/gradle/gradle-daemon-jvm.properties` |
| Gradle Wrapper | 9.6.0 |
| Android Gradle Plugin | 9.5.2 |
| Kotlin | 2.2.10 |
| KSP | 2.2.10-2.0.2 |
| Android SDK | `compileSdk` 37; `minSdk` 26; `targetSdk` 37 |
| Android SDK Build Tools | 36.0.0 no ambiente de validação |
| Room | 2.8.4 |
| Compose BOM | 2026.02.01 |
| Compatibilidade do bytecode | Java e Kotlin direcionados a JVM 11 |

É necessário ter Android Studio compatível com o Android Gradle Plugin do projeto, JDK 25, Android SDK 37, Build Tools 36.0.0 e um dispositivo ou emulador Android API 26 ou posterior. A versão do Android Studio não está fixada nos arquivos do projeto.

## Instalação e execução

1. Clone o repositório e abra a pasta `atlas-android` no Android Studio:

   ```bash
   git clone https://github.com/rsdeoliveira/Atlas.git
   cd Atlas/atlas-android
   ```

2. Configure o Gradle JDK como JDK 25, sincronize o projeto e conecte um dispositivo Android ou inicie um emulador com API 26 ou posterior.
3. No Android Studio, execute a configuração `app` para instalar e iniciar o aplicativo.

No Windows/PowerShell, os comandos abaixo devem ser executados dentro de `atlas-android`:

```powershell
.\gradlew.bat :app:assembleDebug
.\gradlew.bat :app:installDebug
```

O APK Debug é gerado em:

```text
app/build/outputs/apk/debug/app-debug.apk
```

Também pode ser instalado em um dispositivo conectado via ADB:

```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```

## Testes e validação

As suítes automatizadas foram executadas após as correções técnicas em 30/11/2026:

| Verificação | Resultado registrado |
|---|---|
| `:app:testDebugUnitTest` | 8 testes executados; 8 aprovados, 0 falhas e 0 erros |
| `:app:connectedDebugAndroidTest` | 12 testes executados; 12 aprovados, 0 falhas e 0 erros; AVD Android 17/API 37 |
| `:app:assembleDebug` | `BUILD SUCCESSFUL` |

Para repetir os testes, a partir de `atlas-android`:

```powershell
.\gradlew.bat :app:testDebugUnitTest
.\gradlew.bat :app:connectedDebugAndroidTest
```

O segundo comando requer um dispositivo ou emulador conectado. O plano marca CT-01 a CT-22 como não executados; esses cenários não devem ser tratados como resultados de teste. CT-36 registra uma confirmação manual do responsável para importação de 19 arquivos, sem contagem de pontos ou captura específica.

Os resultados de 30/11 foram gerados em `atlas-android/app/build` durante a validação local e não estão versionados. Os XMLs em `docs/evidencias/testes/` são evidências versionadas de execuções anteriores, datadas de 29/11/2026.

O build passou, mas o log ainda registra avisos sobre a configuração experimental `android.disallowKotlinSourceSets=false` e o alvo JDK 25 do compilador Kotlin, que informa fallback para JVM 24 em tarefas auxiliares. O bytecode do módulo está configurado para JVM 11.

## Limitações conhecidas

- O parser processa geometrias do tipo `Point` e utiliza apenas o primeiro `Point` encontrado em cada `Placemark`; linhas e polígonos não são convertidos em pontos pesquisáveis.
- A abertura de coordenadas depende de um aplicativo externo de mapas; o Atlas não fornece mapa ou navegação próprios.
- Os dados são armazenados localmente. O projeto não inclui backend, sincronização em nuvem ou compartilhamento entre dispositivos.
- Não há configuração de assinatura Release nem evidência de implantação acessível. O APK Debug é um artefato de desenvolvimento, não uma distribuição Release.

## Manutenção e evolução

- Mantenha versões de plugins e bibliotecas centralizadas em `atlas-android/gradle/libs.versions.toml` e valide alterações com os testes JVM, instrumentados e o build Debug.
- Ao alterar entidades ou consultas Room, incremente a versão do banco quando necessário, crie e teste a migração correspondente e mantenha os dados existentes.
- Antes de distribuir uma versão, defina `versionCode`/`versionName`, configure assinatura Release em ambiente seguro e valide o APK resultante. Não inclua keystore ou senhas no repositório.
- Registre novas execuções de teste em `docs/evidencias/` com data, ambiente e resultado, distinguindo casos planejados de casos executados.

## Repositório

[Código-fonte do Atlas](https://github.com/rsdeoliveira/Atlas)
