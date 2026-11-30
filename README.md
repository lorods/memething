# Memething

**Unidade Curricular:** Algoritmos e Programação — Projeto Integrador A3 (2026/2)  
**Rota escolhida:** **Rota Estruturada** *(classe principal `Main` com métodos `static`, vetores paralelos sincronizados e matriz 2D, utilizando apenas um agrupador técnico interno `OperacaoComMeme` para transporte de estado entre rotinas de CLI/menu)*  
**Linguagem e Build:** Java SE 21 + Apache Maven + JUnit 5  
**Integrante(s) — nome (matrícula):** Lorenzo Frydrich Rodrigues (1292624370) - Matheus Amaro Vettorazzi (12926111768) - Luis Henrique Damaceno (1292615642) - Arthur Dal Soler Radaelli (1292624285)

**Divisão na apresentação**: 

LO - AGENTS.md, README.md, agysettings.json, Main.java, [...]Test.Java

LU - analise.md : 1 a 4

AR - análise.md : 5 a 6

MA - casos-de-teste.md

---

## Sobre o Projeto

**Memething** é uma aplicação Java de linha de comando (CLI) que gera memes a partir de um diretório contendo imagens-base (*templates*) e de um arquivo texto/CSV contendo frases de legenda separadas por ponto e vírgula (`;`). A cada geração, o programa sorteia criptograficamente (`SecureRandom`) uma imagem válida e uma frase, dimensiona automaticamente a fonte tipográfica respeitando margem de segurança (`5%`) e grava o resultado em `<pasta do usuário>/.memething/editado/meme_<ddMMyyyy_HHmmss>.<formato>`.

Por padrão, a legenda é renderizada próxima à borda superior (`top`), podendo ser posicionada na borda inferior com `--edge bottom`. Com a flag opcional `--reviewtime`, o usuário pode inspecionar e aprovar ou rejeitar cada imagem e cada frase sorteada antes da composição final.

---

## Como Compilar e Executar

### Sintaxe de argumentos
*(Abaixo, parâmetros sem colchetes são obrigatórios; colchetes `[...]` indicam parâmetros facultativos)*

```text
memething --imgdir <caminho_pasta_imagens> --captionls <caminho_arquivo_legendas> [--edge <top|bottom>] [--reviewtime] [--help]
```

* `--imgdir <caminho>`: **(obrigatório)** diretório contendo as imagens de amostra elegíveis para sorteio.
* `--captionls <caminho>`: **(obrigatório)** arquivo UTF-8 (`.csv`/`.txt`) com frases separadas por `";"` (ponto e vírgula).
* `[--edge <top|bottom>]`: *(opcional)* borda vertical próxima à qual a legenda será desenhada (`top` por padrão).
* `[--reviewtime]`: *(opcional)* ativa a confirmação interativa para aceitar ou descartar a imagem e a frase sorteadas.
* `[--help]`: *(opcional)* exibe a ajuda de linha de comando e encerra o programa.

### Comandos Maven e Java (na raiz do projeto, sintaxe *bash*)

```bash
# Declarar prefixo do Java para evitar que o mvn encontre uma VM incompatível no PATH
# Caminho abaixo refere-se a Linux; no Windows o prefixo será outro
export JAVA_HOME=/usr/lib/jvm/java-21-openjdk

# Para java e javac encontrarem o openjdk correto automaticamente, antes das demais versões porventura instaladas
export PATH="$JAVA_HOME/bin:$PATH"

# Confirmar que a versão do Java mostrada é 21.x...
mvn -version

# Executar a suíte de testes unitários JUnit 5
mvn test

# Compilar o projeto (Java SE 21) ignorando os testes
mvn -q package -DskipTests

# Executar o programa com argumentos obrigatórios (exemplo com a pasta sample/)
java -cp target/classes br.edu.uniritter.memething.Main --imgdir sample/img --captionls sample/quotes.csv

# Executar definindo borda inferior e modo de revisão interativa (--reviewtime)
java -cp target/classes br.edu.uniritter.memething.Main --imgdir sample/img --captionls sample/quotes.csv --edge bottom --reviewtime

# Exibir ajuda de parâmetros
java -cp target/classes br.edu.uniritter.memething.Main --help
```

### Operações do Menu Interativo
Após validar os argumentos e listar as imagens/frases carregadas, o menu principal oferece 4 opções validadas em laço:
1. **Criar meme com as configurações atuais** — sorteia imagem e legenda (com revisão opcional se `--reviewtime` estiver ativo), ajusta a fonte caso necessário e salva em `<user.home>/.memething/editado/`.
2. **Definir fonte tipográfica para os próximos memes** — valida sem diferenciar maiúsculas/minúsculas se a família tipográfica informada está instalada no sistema operacional.
3. **Definir cor da fonte tipográfica para os próximos memes** — recebe o nome da cor em inglês (ex.: `red`, `yellow`, `cyan`, `light gray`) e atualiza o estilo em memória.
4. **Encerrar programa** — finaliza o laço principal e libera os recursos de leitura.

---

## Regras de Negócio e Limites Exatos

| ID     | Regra de Negócio                                                                | Limite Mínimo (inclusive)                                                   | Limite Máximo (inclusive)                                       | Constantes em `Main.java`                                                                                        | Comportamento fora da faixa                                                                                                                                                                                    |
| :----- | :------------------------------------------------------------------------------ | :-------------------------------------------------------------------------- | :-------------------------------------------------------------- | :--------------------------------------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **R1** | Tamanho do arquivo de legendas e presença de frases válidas separadas por `";"` | `0,002 KB` (`2 B`) e `>= 1` frase não vazia (`>= 1` caractere útil)         | `32 KB` (`32.000 B`)                                            | `TAM_MIN_KB_ARQ_STR`, `TAM_MAX_KB_ARQ_STR`, `COMPRIM_RECUSADO_VET_STR`                                           | Abaixo de `0,002 KB`, sem `";"` ou só com espaços: aborta com `[ERRO FATAL]`. Acima de `32 KB`: lê os primeiros `32.000 B`, descarta o trecho truncado após o último `";"` com `[AVISO]` e processa o restante |
| **R2** | Tamanho individual e integridade dos arquivos de imagem                         | `0,008 KB` (`8 B`, tamanho da assinatura mágica PNG) e `>= 1` imagem válida | `5000 KB` (`5.000.000 B`)                                       | `TAM_MIN_KB_ARQ_IMG`, `TAM_MAX_KB_ARQ_IMG`, `COMPRIM_MIN_VET_IMG`                                                | Arquivos `< 0,008 KB`, `> 5000 KB`, não-imagem ou corrompidos são pulados com `[AVISO]`; se restarem `0` imagens válidas, aborta com `[ERRO FATAL]`                                                            |
| **R3** | Quantidade e paridade de argumentos de linha de comando                         | `4` argumentos (sem `--reviewtime`) ou `5` (com `--reviewtime`)             | `6` argumentos (sem `--reviewtime`) ou `7` (com `--reviewtime`) | `COMPRIM_MIN_ARG`, `COMPRIM_MAX_ARG`, `COMPRIM_MIN_ARG_IMPAR`, `COMPRIM_MAX_ARG_PAR`, `SALTO_LACO_VARREDURA_ARG` | Fora do intervalo, contagem ímpar após extrair `--reviewtime` ou ausência de `--imgdir`/`--captionls`: aborta com `[ERRO FATAL]`                                                                               |
| **R4** | Capacidade máxima de imagens carregadas no cadastro em memória                  | `1` imagem válida                                                           | `500` imagens válidas                                           | `COMPRIM_MIN_VET_IMG`, `COMPRIM_MAX_VET_IMG`                                                                     | Ao atingir `500` imagens válidas, interrompe a carga e emite `[AVISO]` caso ainda restem arquivos elegíveis na pasta                                                                                           |

*(Regra R5 complementar de diagramação: toda legenda mantém margem mínima de `5%` em relação às dimensões da imagem — `FATOR_MARG = 1.05` — reduzindo proporcionalmente o tamanho inicial `TAM_FNT_PADRAO = 100` quando necessário).*

---

## Mapa de Estruturas (Fundamentos de Programação)

| Estrutura                                                    | Onde (`arquivo` e linha)                                                                                                                                      | Para que serve                                                                                                                                                                                                                                                                 |
| :----------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------ | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Tipos e constantes (`static final`)**                      | `src/main/java/br/edu/uniritter/memething/Main.java` 151–166                                                                                                  | Define flags, segmentos de caminho de saída (`PREFIX_DIR_ESCRITA`, `SEGMNT_FIXO_CAMINHO_MEME`), sinais de controle e todos os limites exatos das regras R1–R4 usando múltiplos tipos (`String`, `double`, `short`, `byte`, `BigDecimal`, `SecureRandom`, `DateTimeFormatter`) |
| **Vetor com capacidade máxima e vetores paralelos**          | `Main.java` 42–47, 356–383 e 464–466                                                                                                                          | Mantém em memória o cadastro de até `500` imagens válidas (`COMPRIM_MAX_VET_IMG`) com sincronia 1:1 no mesmo índice `0..N-1` entre `lsArqImgValid` (`File[]`), `formatImgDeArq` (`String[]`) e `tamArqKBValid` (`BigDecimal[]`), além do vetor de frases `String[] conjLegend` |
| **Matriz (tabela 2D) + `for` aninhado**                      | `Main.java` 358, 362–373 e 439–462<br>Laço externo em 362–373; laço mais interno entre 457–459 (dentro do método `manipularLsProp` chamado pelo laço externo) | Preenche a matriz `BigDecimal[][] lsProp` (`N × 3`: tamanho em KB, largura em px, altura em px) para cada imagem válida e exibe sua coluna 0 no formato `%numero`, e as colunas 1 e 2, com laço `for` aninhado e no formato `, %numero`                                        |
| **Operadores aritméticos e precedência**                     | `Main.java` 473–476, 595, 753–772, 821–828 e 831–834                                                                                                          | Conversão exata de bytes para KB (`BigDecimal.divide`), regra de três com margem (`FATOR_MARG`) para redimensionamento da fonte e centralização horizontal/vertical da legenda                                                                                                 |
| **Decisão (`if`/`else`, aninhada e `&&`, `\|\|`, `!`)**      | `Main.java` 223, 343–393, 418, 644, 653–656, 727 e 821                                                                                                        | Validação encadeada de diretórios/arquivos, verificação de limites mínimos e máximos das regras R1–R4 e escolha do modelo de cor (`TYPE_INT_RGB` para formatos sem suporte a transparência vs. `TYPE_INT_ARGB` para PNG e outros)                                              |
| **Seleção múltipla (`switch` com `default`)**                | `Main.java` 225–295 (`default` em 291–294)                                                                                                                    | Roteamento das 4 operações do menu principal (`OpcaoValidaMenu`) e tratamento de códigos numéricos fora da faixa `1–4`                                                                                                                                                         |
| **Repetição (`while` e `for`, incluindo aninhamento)**       | `Main.java` 196–200 (`while` do menu), 210–216 (`while` de entrada) e 342 / 362 / 457 (`for` aninhados)                                                       | Sustentação do ciclo de vida interativo do menu, validação repetitiva de leitura numérica e varredura de argumentos, arquivos e propriedades da matriz                                                                                                                         |
| **Validação de entrada com laço**                            | `Main.java` 210–220                                                                                                                                           | Garante com `while (!escaneadr.hasNextByte())` que textos ou valores fora do tipo numérico no menu não derrubem o programa, tratando também fim de fluxo (`EOF`)                                                                                                               |
| **Métodos `static` com parâmetro e retorno (`main` enxuto)** | `Main.java` 171–174 (`main`) e métodos em 299–310, 439–516, 518–630, 696–723, 805–846                                                                         | O `main` apenas encaminha `args`; todas as validações, cálculos tipográficos e regras de negócio ficam isolados em métodos `static` testáveis sem escaneamento via teclado                                                                                                     |

---

## Testes e Quebras de Propósito

* **Casos de teste funcionais e de valores-limite:** documentados em `docs/casos-de-teste.md` *(limites inferiores e superiores de R1–R4, entradas inválidas e caminho feliz)*.
* **Testes automatizados JUnit 5 (padrão AAA):** localizados em `src/test/java/br/edu/uniritter/memething/` e executados via `mvn test` (Maven Surefire `3.5.2`).

### Registro das 2 Quebras de Propósito

| #     | Método / Linha em `Main.java`        | Alteração provocada de propósito                                                                                                                               | Teste(s) JUnit 5 que ficaram vermelhos                                                                                                                           |
| :---- | :----------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------- | :--------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **1** | `carregarLsArqImagetic`, linha `498` | Troca de `== -1` por `<= 0` na comparação com `TAM_MIN_KB_ARQ_IMG`, rejeitando indevidamente imagens no limite inferior exato de **R2** (`8 B` = `0,008 KB`)   | `OperacaoComMemeTest.carregarLsArqImageticDeveRespeitarLimitesDeTamanho(int, int)[2]` (linha `164` — `AssertionFailedError: expected: <1> but was: <0>`)         |
| **2** | `manipularTamFnt`, linha `825`       | Remoção de `* FATOR_MARG` no denominador de `tamFntRefLarg`, eliminando a folga mínima obrigatória de `5%` no redimensionamento horizontal da legenda (**R5**) | `GenericoTest.manipularTamFntDeveManterOuReduzirProporcionalmenteComMargemDe5PorCento` (linha `127` — `AssertionFailedError: expected: <true> but was: <false>`) |

---

## Ética e Dados (LGPD)

* **Minimização e ausência de coleta de dados pessoais (Lei nº 13.709/2018 — LGPD):** O Memething **não solicita, não coleta, não persiste em banco de dados nem transmite pela rede nenhum dado pessoal** (nome, CPF, e-mail, localização, credenciais ou telemetria). O único dado de ambiente lido localmente é a propriedade `user.home` da JVM (`PREFIX_DIR_ESCRITA` em `Main.java`, linha 154, combinada a `SEGMNT_FIXO_CAMINHO_MEME` nas linhas 153, 208 e 250–251), estritamente necessária para gravar os memes gerados na pasta do próprio usuário (`<user.home>/.memething/editado/`). Todos os vetores de frases e referências de arquivos existem apenas em memória volátil durante a execução.
* **Riscos de dano, direito de imagem e inclusão:**
  1. *Direito de imagem e dados biométricos:* **Fotografias de pessoas reais podem conter dados pessoais/faciais protegidos pela LGPD e pelo direito de imagem; o uso sem autorização para sátira ou exposição indevida pode causar dano moral ou assédio.** Por isso, os arquivos de exemplo em `sample/` restringem-se a logotipos institucionais e fotografias públicas de eventos oficiais, ficando o programa isento de dados pessoais de colegas ou terceiros, exceto, pontualmente, pelo prefixo de pacote `br.edu.uniritter`.
  2. *Acessibilidade e barreiras de uso:* A Opção 3 exige nomes de cores em inglês (por refletir constantes de `java.awt.Color`), o que é sinalizado explicitamente no prompt do programa. O texto da legenda é gravado diretamente nos pixels da imagem, sem *alt text* embutido para leitores de tela.
* **Explicabilidade e transparência para o usuário:** Toda decisão automatizada do sistema é justificada em tempo real no terminal: o programa informa com `[AVISO]` sempre que descarta um arquivo fora da faixa `0,008 KB–5000 KB`, trunca legendas acima de `32 KB`, atinge o limite de `500` imagens, reduz automaticamente a fonte para preservar a margem de `5%` ou escolhe `TYPE_INT_RGB` vs. `TYPE_INT_ARGB`. Além disso, a flag `--reviewtime` dá controle humano direto para aprovar ou recusar cada sorteio.

---

## Uso de IA

* **Ferramenta predominante / ambiente e modelos utilizados**: agente de IA em linha de comando (modelos Gemini / Claude em modo de revisão técnica, *code-review* e tutoria, combinados com `AGENTS.md` e `opencode.json`) do harness **Google Antigravity**.
* **Ferramentas secundárias** para pesquisas rápidas: Ask Brave da Pesquisa Brave, Modo IA da Pesquisa Google, aplicativo do Google Gemini e ChatGPT. 

### Registro de Interações e Revisão Crítica

| #     | Artefato                                                            | Consulta (resumo)                                                                                  | O que o agente errou, omitiu ou sugeriu de forma desnecessária                                                                                                                                                                                   | O que a equipe fez                                                                                                                                                                     |
| :---- | :------------------------------------------------------------------ | :------------------------------------------------------------------------------------------------- | :----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **1** | Métodos (`Main.java` — `manipularComposicaoArg` / `obterImgDeArq`)  | Sincronizar os vetores paralelos de arquivos válidos e formatos de imagem sem estourar índice      | O agente sugeriu devolver o formato da imagem mutando por efeito colateral um vetor auxiliar de 1 posição (`String[] receptorFormato = new String[1]`) passado por parâmetro, deixando a leitura pouco natural                                   | Rejeitou o truque do vetor de 1 posição e solicitou a refatoração para o atributo estático explícito `formatImgIterAtual`, encolhendo a assinatura de `obterImgDeArq(File arq)`        |
| **2** | Métodos (`Main.java` — validação de diretório em `aferirItemFilho`) | Inspecionar falhas de leitura de diretório e organizar o tratamento de exceções no laço            | Em revisão intermediária de reorganização do laço, restou leitura de `conjArtefato` antes da sua instanciação em `manipularComposicaoArg` (além de precisar desacoplar a decodificação em massa da memória RAM em vetor de tipo `BufferedImage`) | Reestruturou o fluxo separando `carregarLsArqImagetic`, `obterImgDeArq` e `manipularLsProp`, eliminando a retenção de `BufferedImage[]` em memória e adicionando guardas contra `null` |
| **3** | Build e Testes (`pom.xml`)                                          | Verificar aderência do projeto aos critérios de compilação e execução da A3 (`mvn test`)           | O `pom.xml` inicial não especificava `<release>21</release>`, encoding `UTF-8`, dependência `junit-jupiter` nem `maven-surefire-plugin`, o que quebraria `mvn test` fora da IDE                                                                  | Revisou e atualizou o `pom.xml` mirando Java SE 21 com `maven-compiler-plugin` `3.13.0`, `junit-jupiter` `5.11.3` e `maven-surefire-plugin` `3.5.2`                                    |
| **4** | Métodos (`Main.java` — `desenharStringEmImg` e `manipularTamFnt`)   | Revisar posicionamento horizontal/vertical e redimensionamento da legenda sobre a imagem           | Na primeira sugestão de posicionamento vertical, o cálculo usava apenas o `Outline` da tinta visível sem considerar `ascent + descent` completos em imagens muito baixas (banners)                                                               | Incorporou métricas tipográficas completas (`FontMetrics` + `FRACTIONALMETRICS_ON`), segunda passagem de ajuste fino e *clamping* vertical seguro para `top` e `bottom`                |
| **5** | Análise de Regras e Documentação (`Main.java` / `README.md`)        | Garantir respeito aos limites de 32 KB em legendas, cota de 500 imagens e mapeamento da rubrica A3 | Avaliou alternativas de *refill* em múltiplas passagens vs. passagem única para impedir que arquivos `.txt` consumissem a cota de 500 imagens, além da ordem entre remoção de artefatos `\uFEFF` e chamadas a `.strip()`                         | Optou pela passagem única aplicando o teto de 500 apenas sobre `lsArqImgValid`, corrigiu a remoção de `\uFEFF` antes de `.strip()` e revisou o mapeamento no `README.md`               |
| **6** | Delimitação de instruções (`AGENTS.md`)                             | Testar manipulação de IO com a integração ImageIO                                                  | Criou numerosos bitmaps *dummy* dentro de `/tmp`                                                                                                                                                                                                 | Criada sandbox `bwrap` com permissão exclusiva de leitura para `/`; pasta do projeto montada em `/tmp/tmpworkspacerepo` com acesso a leitura e escrita                                 |

### Reflexão sobre o Uso de IA
O uso do agente acelerou principalmente a revisão exaustiva de casos de borda, a exemplo da truncagem UTF-8 exatamente em `32.000` bytes sem corromper caracteres multibyte, diferenças de canal alfa em JPEGs/BMPs no `ImageIO.write`, proteção contra `EOF` no `Scanner` e combinação de `strip()` com filtro para o artefato `\uFEFF` possível em salvamentos de arquivos no Windows. Por outro lado, mostrou que sugestões tecnicamente funcionais do agente, demonstradas pelo envio de um `String[1]` mutável para simular retorno múltiplo e outros casos, nem sempre são a escolha mais legível para o estilo do projeto, demandando revisão crítica unitária e composta, questionamento das soluções propostas e validação prática de cada fluxo antes da adoção de estratégias compatíveis.
