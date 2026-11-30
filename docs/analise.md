# Análise do Problema — Memething

**Unidade Curricular:** Algoritmos e Programação — Projeto Integrador A3 (2026/2)  
**Rota escolhida:** Rota Estruturada (`src/main/java/br/edu/uniritter/memething/Main.java`)  
**Integrante(s) — nome (matrícula):** Lorenzo Frydrich Rodrigues (1292624370), Lorenzo Frydrich Rodrigues (1292624370) - Matheus Amaro Vettorazzi (12926111768) - Luis Henrique Damaceno (1292615642) - Arthur Dal Soler Radaelli (1292624285)

---

## 1. O Problema

Estudantes, criadores de conteúdo e equipes de comunicação frequentemente precisam produzir memes rápidos combinando um acervo próprio de imagens-base (*templates*) com uma lista de frases recorrentes. Hoje, esse processo costuma ser feito manualmente em editores gráficos pesados — ajustando tamanho de fonte e centralização imagem por imagem — ou em geradores web que inserem marcas d'água, exibem anúncios e exigem o envio de imagens locais para servidores de terceiros. O **Memething** resolve esse problema localmente no terminal: valida lotes de imagens e arquivos de legendas sob regras estritas de tamanho e capacidade, sorteia combinações aleatórias com revisão opcional, calcula automaticamente o dimensionamento e o alinhamento tipográfico da legenda e exporta a imagem final preservando os arquivos originais intactos.

---

## 2. Funcionalidades, Entradas e Saídas

### Inicialização por Linha de Comando (Pré-Menu)
* **Entradas:** Argumentos de linha de comando informando obrigatoriamente `--imgdir <caminho_pasta>` e `--captionls <caminho_arquivo>`, e opcionalmente `--edge <top|bottom>`, `--reviewtime` (ou `--help` isoladamente).
* **Saídas:**
  * Com `--help`: exibe o manual resumido de flags e encerra.
  * Em carga válida: imprime o relatório tabular de cada imagem aceita (caminho absoluto, tamanho em `KB`, largura em `px` e altura em `px`), a lista pontuada de frases carregadas e eventuais mensagens `[AVISO]` para arquivos ignorados ou truncados, abrindo em seguida o menu principal.
  * Em falha de validação: exibe a causa exata prefixada por `[ERRO FATAL]` e encerra o programa com segurança.

### Funcionalidades do Menu Interativo (`switch` sobre `OpcaoValidaMenu`)

| Código | Funcionalidade                                                                         | Entradas                                                                                                                                                                                                                         | Saídas                                                                                                                                                                                                                                                                                                                                  |
| :----: | :------------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | :-------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **1**  | **Criar meme com as configurações atuais** (`CRIAR_MEME`)                              | Código `1` no menu; caso `--reviewtime` esteja ativo, leitura interativa de confirmação para a imagem sorteada e para a frase sorteada (`"não"`/`"nao"` descarta e sorteia outra; qualquer outro valor confirma; `EOF` cancela). | Exibe a fonte e a cor ativas em memória, informa o modelo de cor adotado (`TYPE_INT_RGB` ou `TYPE_INT_ARGB`) e eventual `[AVISO]` de redução automática da fonte, cria `<user.home>/.memething/editado/` se necessário e grava `meme_<ddMMyyyy_HHmmss>.<formato>`, confirmando o sucesso no console (ou reabrindo o menu se cancelado). |
| **2**  | **Definir fonte tipográfica para os próximos memes** (`DEFINIR_FNT_NA_MEM`)            | Código `2` no menu, seguido do nome da família tipográfica desejada (ex.: `Arial`, `Serif`, `Dialog`, `Noto Sans`).                                                                                                              | Valida a existência da família no sistema operacional (ignorando maiúsculas/minúsculas e espaços nas bordas) e registra o nome canônico em memória (`TextAttribute.FAMILY`) para os próximos memes da sessão, ou informa que a fonte não pôde ser carregada.                                                                            |
| **3**  | **Definir cor da fonte tipográfica para os próximos memes** (`DEFINIR_COR_FNT_NA_MEM`) | Código `3` no menu, seguido do nome da cor em inglês (ex.: `red`, `yellow`, `cyan`, `light gray`, `dark_gray`).                                                                                                                  | Normaliza espaços e caixa alta, localiza a constante pública correspondente em `java.awt.Color` e atualiza o atributo de cor em memória (`TextAttribute.FOREGROUND` e `AtrPersonalizadoStr.COR_FNT`), ou informa que a cor não foi localizada.                                                                                          |
| **4**  | **Encerrar programa** (`ENCERRAR_PROG`)                                                | Código `4` no menu (ou sinal de fim de entrada `EOF`: `Ctrl+D` no Linux/macOS, `Ctrl+Z` no Windows).                                                                                                                             | Exibe `"Encerramento solicitado."`, fecha o `Scanner` e finaliza a execução do processo.                                                                                                                                                                                                                                                |

---

## 3. Regras de Negócio Numeradas e Limites Exatos

* **R1 — Tamanho do arquivo de legendas e presença de frases válidas (`validarArqFrase`, `aferirAceitacaoBigDecParaLeg`):**
  * **Limite inferior:** O arquivo informado em `--captionls` deve ter **a partir de `0,002 KB` (`2 bytes`), inclusive** (`TAM_MIN_KB_ARQ_STR = 0.002`). Arquivos com **`0 B` ou `1 B` (`<= 0,001 KB`)** são recusados com `[ERRO FATAL]`. Além disso, o conteúdo deve possuir ao menos um delimitador `";"` (`DELIMIT_FRASE`) e produzir **no mínimo `1` frase útil (`>= 1` caractere visível após remoção de `\r`, `\n`, `\uFEFF` e `.strip()`)**; se restarem **`0` frases** (`COMPRIM_RECUSADO_VET_STR = 0`), a execução é abortada com `[ERRO FATAL]`.
  * **Limite superior:** Arquivos de **até `32 KB` (`32.000 bytes`), inclusive** (`TAM_MAX_KB_ARQ_STR = 32`, `FATR_B_CONVERSAO = 1000`), são processados integralmente. A partir de **`32,001 KB` (`32.001 bytes`), inclusive**, o programa emite `[AVISO]`, lê exatamente os primeiros `32.000 bytes` e descarta o segmento final incompleto após o último `";"` presente nesse bloco, processando todas as frases completas anteriores.

* **R2 — Tamanho individual e integridade dos arquivos de imagem (`carregarLsArqImagetic`, `aferirAceitacaoBigDecParaImg`, `obterImgDeArq`):**
  * **Limite inferior:** Cada arquivo regular na pasta `--imgdir` deve ter **a partir de `0,008 KB` (`8 bytes`), inclusive** (`TAM_MIN_KB_ARQ_IMG = 0.008` — correspondente aos `8 bytes` da maior assinatura mágica entre os formatos nativos do `ImageIO`, a do formato PNG). Arquivos com **`7 bytes` (`0,007 KB`) ou menos** são ignorados com `[AVISO]`.
  * **Limite superior:** Arquivos de imagem de **até `5000 KB` (`5.000.000 bytes`), inclusive** (`TAM_MAX_KB_ARQ_IMG = 5000`), são aceitos. Arquivos com **`5000,001 KB` (`5.000.001 bytes`) ou mais** são ignorados com `[AVISO]`.
  * **Integridade e mínimo operacional:** Arquivos dentro da faixa de tamanho que não possuam leitor `ImageIO` compatível (ex.: `.txt`) ou cujos dados de imagem estejam corrompidos/truncados são descartados com `[AVISO]`. Ao fim da triagem, exige-se **pelo menos `1` imagem íntegra (`COMPRIM_MIN_VET_IMG = 1`, inclusive)**; com **`0` imagens válidas**, o programa aborta com `[ERRO FATAL]`.

* **R3 — Quantidade e paridade de argumentos de linha de comando (`aferirIntervaloComprimento`, `manipularComposicaoArg`):**
  * **Sem `--reviewtime`:** São aceitos exatamente **`4` ou `6` argumentos** (`COMPRIM_MIN_ARG = 4`, `COMPRIM_MAX_ARG_PAR = 6`). Com **`<= 3` argumentos**, falha por insuficiência; com **`5` ou `7` argumentos**, falha por lista incompleta; com **`>= 8` argumentos**, falha por excesso.
  * **Com `--reviewtime`:** São aceitos exatamente **`5` ou `7` argumentos** (`COMPRIM_MIN_ARG_IMPAR = 5`, `COMPRIM_MAX_ARG = 7`), exigindo ainda que, após extrair todas as ocorrências de `--reviewtime`, a quantidade de argumentos restante seja **par** (`comprimReal % SALTO_LACO_VARREDURA_ARG == 0`, onde `SALTO_LACO_VARREDURA_ARG = 2`) e contenha ambos os pares obrigatórios `--imgdir` e `--captionls`. No caso de **`4` ou `6` argumentos**, entre os quais  `--reviewtime`, ou na hipótese de contagem ímpar remanescente mediante duplicação de `--reviewtime` (exemplo: `--imgdir /img --captionls /captions/ls.csv --edge --reviewtime --reviewtime`), aborta com `[ERRO FATAL]`. (Exceção: `--help` é aceito em qualquer contagem).

* **R4 — Capacidade máxima do cadastro de imagens em memória (`obterTotalCarregavelArq`, `manipularComposicaoArg`):**
  * O cadastro aceita de **`1` até `500` imagens válidas, inclusive** (`COMPRIM_MIN_VET_IMG = 1`, `COMPRIM_MAX_VET_IMG = 500`). Até a **500ª imagem válida**, todas são registradas nos vetores paralelos; caso o limite de **`500` imagens válidas** seja atingido e ainda existam arquivos elegíveis a partir da próxima posição da pasta, os excedentes são ignorados e o programa exibe `[AVISO]` de capacidade atingida. Arquivos não imagem ou corrompidos descartados durante a leitura não consomem vagas dessa cota de `500`.

* **R5 — Margem tipográfica mínima de `5%` e redimensionamento proporcional (`manipularTamFnt`, `desenharStringEmImg`):**
  * A legenda parte da fonte em negrito tamanho **`100 pt`** (`TAM_FNT_PADRAO = 100`). Se `larguraTexto * 1,05 < larguraImagem` **e** `alturaTexto * 1,05 < alturaImagem` (`FATOR_MARG = 1.05`), o tamanho de `100 pt` é mantido. Caso `larguraTexto * 1,05 >= larguraImagem` **ou** `alturaTexto * 1,05 >= alturaImagem`, a fonte é reduzida proporcionalmente pelo menor fator entre largura e altura dividido por `1,05` (com `[AVISO]` no console e verificação complementar sobre `FontMetrics` com métricas fracionárias ativas), preservando margem nas bordas `top` ou `bottom`.

---

## 4. Validações de Entrada

| Entrada lida                   | Origem                                       | Faixa / Valores aceitos                                                                                                        | Tratamento para valores inválidos                                                                                                                                                                                                                                                                       |
| :----------------------------- | :------------------------------------------- | :----------------------------------------------------------------------------------------------------------------------------- | :------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| **Opção do menu principal**    | Teclado (`Scanner.hasNextByte` / `nextByte`) | Inteiros de **`1` a `4` (inclusive)**                                                                                          | Letras, símbolos, decimais ou inteiros fora de `byte` (`< -128` ou `> 127`) são descartados linha a linha num laço `while` sem lançar exceção; inteiros `byte` fora de `1..4` (ex.: `0`, `-5`, `9`) caem no `default` do `switch`, exibem `"Opção inválida!"` e reabrem o menu; `EOF` encerra sem erro. |
| **Caminho `--imgdir`**         | Argumento CLI                                | Diretório existente, legível (`Files.isReadable`) e com `>= 1` imagem válida entre `0,008 KB` e `5000 KB`                      | Diretório inexistente, sem permissão de leitura ou sem imagens válidas aborta com `[ERRO FATAL]` específico.                                                                                                                                                                                            |
| **Caminho `--captionls`**      | Argumento CLI                                | Arquivo regular existente, legível (`Files.isReadable`), `>= 0,002 KB`, com `";"` e `>= 1` frase útil                          | Arquivo inexistente, ilegível, `< 2 B`, sem `";"` ou apenas com espaços/`";"` aborta com `[ERRO FATAL]` específico.                                                                                                                                                                                     |
| **Lado vertical `--edge`**     | Argumento CLI (opcional)                     | `"top"` ou `"bottom"`                                                                                                          | Se omitido ou se receber string diferente de `"bottom"`, adota com segurança o padrão `"top"`.                                                                                                                                                                                                          |
| **Família da fonte (Opção 2)** | Teclado (`nextLine`)                         | Nome não vazio (após `.strip()`) presente em `getAvailableFontFamilyNames()` (*case-insensitive*)                              | String vazia, só espaços ou fonte inexistente no SO: exibe aviso e mantém a fonte anterior/padrão (`SansSerif`).                                                                                                                                                                                        |
| **Cor da fonte (Opção 3)**     | Teclado (`nextLine`)                         | Nome em inglês correspondente a constante pública `Color` em `java.awt.Color` (ex.: `red`, `blue`, `light gray`, `light_gray`) | String vazia, cor em português/inexistente ou constante não-`Color` (ex.: `opaque`) retorna `null`, exibe aviso e preserva a cor anterior/padrão (`black`).                                                                                                                                             |
| **Confirmação `--reviewtime`** | Teclado (`nextLine`)                         | `"não"` ou `"nao"` (em qualquer caixa, com ou sem espaços laterais) para rejeitar; qualquer outra linha para aceitar           | Rejeição repete o sorteio no laço; `EOF` cancela a criação atual (`SINAL_CANCELAMENTO`) e devolve ao menu principal.                                                                                                                                                                                    |

---

## 5. Dicionário de Dados

### 5.1. Constantes (`private static final` em `Main.java`)

| Nome da Constante          | Tipo                | Valor                             | Regra / Finalidade                                             |
| :------------------------- | :------------------ | :-------------------------------- | :------------------------------------------------------------- |
| `FLAG_CAPTION_LS`          | `String`            | `"--captionls"`                   | **R3** — Flag obrigatória do caminho do arquivo de legendas    |
| `FLAG_IMG_DIR`             | `String`            | `"--imgdir"`                      | **R3** — Flag obrigatória do diretório de imagens de amostra   |
| `FLAG_BORDA_EDITADA`       | `String`            | `"--edge"`                        | **R3** — Flag opcional da borda vertical da legenda            |
| `FLAG_MODO_REVISAO`        | `String`            | `"--reviewtime"`                  | **R3** — Flag opcional do modo de confirmação de sorteio       |
| `FLAG_AJUDA`               | `String`            | `"--help"`                        | Flag opcional para exibição da ajuda de linha de comando       |
| `DELIMIT_FRASE`            | `String`            | `";"`                             | **R1** — Separador das frases no arquivo de legendas           |
| `FNT_PADRAO`               | `String`            | `"SansSerif"`                     | **R5** — Família lógica padrão garantida em qualquer JVM       |
| `COR_FNT_PADRAO`           | `String`            | `"black"`                         | Nome padrão exibido para a cor inicial da legenda              |
| `STR_VAZIA`                | `String`            | `""`                              | Constante auxiliar para remoção de quebras de linha e espaços  |
| `SEGMNT_FIXO_CAMINHO_MEME` | `String`            | `".memething/editado/meme_"`      | Subcaminho relativo e prefixo dos memes exportados             |
| `PREFIX_DIR_ESCRITA`       | `String`            | `System.getProperty("user.home")` | Diretório base do usuário logado para gravação da saída        |
| `FATOR_MARG`               | `double`            | `1.05`                            | **R5** — Fator de margem mínima (`5%`) entre texto e bordas    |
| `TAM_FNT_PADRAO`           | `short`             | `100`                             | **R5** — Tamanho inicial da fonte tipográfica em pontos (`pt`) |
| `COMPRIM_RECUSADO_VET_STR` | `short`             | `0`                               | **R1** — Comprimento inválido do vetor de frases úteis         |
| `COMPRIM_MIN_VET_IMG`      | `short`             | `1`                               | **R2 / R4** — Quantidade mínima exigida de imagens válidas     |
| `COMPRIM_RECUSADO_VET_ARQ` | `short`             | `0`                               | **R2** — Comprimento inválido de arquivos elegíveis na pasta   |
| `COMPRIM_MAX_VET_IMG`      | `short`             | `500`                             | **R4** — Capacidade máxima de imagens válidas carregadas       |
| `TOT_PROP_ELEM_IMG`        | `short`             | `3`                               | Total de colunas da matriz `lsProp` (KB, largura, altura)      |
| `SINAL_ENCERRAMENTO`       | `byte`              | `-1`                              | Código de retorno para encerrar o laço principal do menu       |
| `SINAL_OPCAO_INVALIDA`     | `byte`              | `-2`                              | Código de retorno para opção numérica fora de `1..4`           |
| `SINAL_CANCELAMENTO`       | `byte`              | `-3`                              | Código de retorno quando o sorteio é cancelado por `EOF`       |
| `SINAL_ABORTO_OPERACIONAL` | `byte`              | `-1`                              | Código de encerramento seguro ao detectar `EOF` na leitura     |
| `COMPRIM_MIN_ARG`          | `byte`              | `4`                               | **R3** — Quantidade mínima total de argumentos CLI             |
| `COMPRIM_MAX_ARG`          | `byte`              | `7`                               | **R3** — Quantidade máxima total de argumentos CLI             |
| `COMPRIM_MIN_ARG_IMPAR`    | `byte`              | `5`                               | **R3** — Menor contagem ímpar válida (com `--reviewtime`)      |
| `COMPRIM_MAX_ARG_PAR`      | `byte`              | `6`                               | **R3** — Maior contagem par válida (sem `--reviewtime`)        |
| `SALTO_LACO_VARREDURA_ARG` | `byte`              | `2`                               | **R3** — Passo de avanço por pares `flag + valor`              |
| `TAM_MAX_KB_ARQ_IMG`       | `BigDecimal`        | `5000`                            | **R2** — Tamanho máximo aceito por imagem individual (`KB`)    |
| `TAM_MIN_KB_ARQ_IMG`       | `BigDecimal`        | `0.008`                           | **R2** — Tamanho mínimo aceito por imagem (`0,008 KB = 8 B`)   |
| `TAM_MAX_KB_ARQ_STR`       | `BigDecimal`        | `32`                              | **R1** — Teto de leitura do arquivo de legendas (`32 KB`)      |
| `TAM_MIN_KB_ARQ_STR`       | `BigDecimal`        | `0.002`                           | **R1** — Tamanho mínimo do arquivo de legendas (`2 B`)         |
| `FATR_B_CONVERSAO`         | `BigDecimal`        | `1000`                            | **R1 / R2** — Fator decimal exato de conversão `Bytes → KB`    |
| `ALEAT_SEGUR`              | `SecureRandom`      | *(instância)*                     | Gerador seguro de números pseudoaleatórios para os sorteios    |
| `FMTDR_PARA_SELO_ATUAL`    | `DateTimeFormatter` | `"ddMMyyyy_HHmmss"`               | Formatador de data/hora local para o nome do arquivo gerado    |

### 5.2. Vetores Paralelos, Matriz e Estruturas de Estado (Rota Estruturada)

| Identificador                                  | Tipo               | Escopo / Onde reside                            | O que armazena                                                                                                                                                                |
| :--------------------------------------------- | :----------------- | :---------------------------------------------- | :---------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `lsArqImgValid` / `lsArqOperacional`           | `File[]`           | `manipularComposicaoArg` → `OperacaoComMeme`    | Vetor principal de cadastro (até `500` posições) contendo os arquivos de imagem íntegros aprovados em R2 e R4.                                                                |
| `formatImgDeArq` / `formatArqDeImgOperacional` | `String[]`         | `manipularComposicaoArg` → `OperacaoComMeme`    | Vetor paralelo 1:1 a `lsArqOperacional`: na posição `i`, guarda o formato detectado pelo `ImageReader` (ex.: `"png"`, `"JPEG"`) da imagem `i`.                                |
| `tamArqKBValid` / `tamArqKB`                   | `BigDecimal[]`     | `manipularComposicaoArg` → `OperacaoComMeme`    | Vetor paralelo 1:1 a `lsArqOperacional`: na posição `i`, guarda o tamanho exato em KB da imagem `i`.                                                                          |
| `conjLegend` / `conjLegendOperacional`         | `String[]`         | `validarArqFrase` → `OperacaoComMeme`           | Vetor com todas as frases de legenda válidas e limpas extraídas dentro do limite de `32 KB` (R1).                                                                             |
| `lsProp`                                       | `BigDecimal[][]`   | `manipularComposicaoArg` / `manipularLsProp`    | Matriz `N × 3` onde cada linha `i` corresponde à imagem válida `i` e as colunas guardam: `[0]` tamanho em KB, `[1]` largura em `px` e `[2]` altura em `px`.                   |
| `ladoEdicaoVertOperacional`                    | `String`           | `OperacaoComMeme`                               | Borda vertical ativa para posicionamento da legenda (`"top"` ou `"bottom"`).                                                                                                  |
| `revisaoOperacionalAtiv`                       | `boolean`          | `OperacaoComMeme`                               | Indica se o modo interativo `--reviewtime` está habilitado na sessão.                                                                                                         |
| `txtComAtr`                                    | `AttributedString` | `execOperacionalizacao` / `encaminharOpcaoMenu` | Preserva em memória entre criações de memes a fonte (`TextAttribute.FAMILY`) e a cor (`TextAttribute.FOREGROUND` e `AtrPersonalizadoStr.COR_FNT`) definidas nas Opções 2 e 3. |
| `conjArtefato`                                 | `OperacaoComMeme`  | `static` em `Main`                              | Referência ao agrupador técnico com os vetores validados na partida do programa.                                                                                              |
| `indImgSelec`                                  | `short`            | `static` em `Main`                              | Índice da última imagem sorteada em `obterImgAleatoria`, usado para recuperar o respectivo formato nos vetores paralelos na hora da gravação.                                 |
| `formatImgIterAtual`                           | `String`           | `static` em `Main`                              | Formato identificado pelo `ImageReader` na chamada corrente de `obterImgDeArq`, repassado para alimentação sincronizada de `formatImgDeArq`.                                  |

---

## 6. Decisões de Projeto e Fora de Escopo

### Decisões Técnicas
1. **Rota Estruturada com agrupador técnico interno (`OperacaoComMeme`):** Optou-se pela Rota Estruturada concentrando toda a lógica em métodos `static` de `Main.java` e mantendo os registros de imagens em vetores paralelos sincronizados (`File[]`, `String[]`, `BigDecimal[]`) e na matriz `BigDecimal[][] lsProp`. A classe interna `OperacaoComMeme` e os campos estáticos `indImgSelec` e `formatImgIterAtual` foram adotados estritamente como mecanismo tipado de compartilhamento de referências entre sub-rotinas, evitando o *anti-pattern* de retornar `Object[]` heterogêneo ao passo que não se criam múltiplas classes externas de domínio.
2. **Matriz e cálculos de tamanho com `BigDecimal` em base decimal (`1000`):** O uso de `BigDecimal` evita erros de representação binária em ponto flutuante nos limites fracionários exatos (`0.002 KB` e `0.008 KB`) e permite representar na mesma matriz `lsProp` valores com casas decimais (tamanho em KB) e dimensões inteiras (largura e altura em pixels).
3. **Descarte imediato de `BufferedImage` na triagem inicial:** Durante `manipularComposicaoArg`, cada arquivo elegível é decodificado por `leitorImgAtual.read(0)` para comprovar a integridade real dos pixels (barrando imagens truncadas que teriam apenas cabeçalho válido), mas o `BufferedImage` não fica retido em vetor: apenas a imagem sorteada na Opção 1 é recarregada em `obterImgAleatoria`, evitando estouro de memória (*heap*) ao operar próximo do teto de `500` fotos.
4. **Truncagem de legendas em bytes (`readNBytes(32000)`) com corte no último `";"`:** Medir e truncar diretamente em `byte[]` respeita o limite físico de `32 KB` mesmo em textos em português ricos em acentuação UTF-8 (2 bytes por caractere). Como o separador `";"` (`0x3B`) é ASCII puro e nunca ocorre como byte de continuação UTF-8 (`>= 0x80`), cortar em `lastIndexOf(";")` descarta simultaneamente frases incompletas e qualquer caractere multibyte eventualmente partido na fronteira de `32.000 bytes`.
5. **Escolha dinâmica entre `TYPE_INT_RGB` e `TYPE_INT_ARGB`:** Como o `JPEGImageWriter` nativo do Java rejeita imagens com canal alfa (`TYPE_INT_ARGB`), o programa seleciona `TYPE_INT_RGB` para `JPEG`/`JPG`/`BMP`/`WBMP` e `TYPE_INT_ARGB` para os demais formatos (como `PNG` e `GIF`), exportando sempre no mesmo formato do arquivo sorteado.

### Fora de Escopo
* **Interface gráfica (GUI) ou pré-visualização em janela:** o projeto é voltado exclusivamente à execução em terminal conforme especificação da disciplina; o controle prévio pelo usuário é atendido textualmente por `--reviewtime`.
* **Quebra automática em múltiplas linhas (*word wrap*) ou contorno dupla-cor (*stroke*) no texto:** para manter o algoritmo tipográfico determinístico e testável dentro da complexidade proposta, legendas extensas são acomodadas em linha única por redução proporcional da fonte respeitando `FATOR_MARG = 1.05`.
* **Duas legendas simultâneas (topo e base ao mesmo tempo):** cada meme renderiza uma frase sorteada na borda escolhida (`top` por padrão ou `bottom` via `--edge`).
* **Persistência de preferências ou banco de dados:** fonte e cor customizadas valem deliberadamente para a sessão em execução, dispensando arquivos externos de configuração e minimizando armazenamento em disco.
* **Busca de imagens na rede ou alteração dos arquivos originais:** o sistema opera 100% *offline* e desenha sempre sobre uma cópia em memória (`imgCopia`), gravando apenas na subpasta isolada `<user.home>/.memething/editado/`.
