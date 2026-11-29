package br.edu.uniritter.memething;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Iterator;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.image.BufferedImage;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.GlyphVector;
import java.awt.font.TextAttribute;
import java.io.IOException;
import java.io.File;
import java.io.FileInputStream;
import java.security.SecureRandom;
import java.text.AttributedCharacterIterator.Attribute;
import java.text.AttributedString;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

public class Main {
	enum OpcaoValidaMenu {
		CRIAR_MEME, DEFINIR_FNT_NA_MEM, DEFINIR_COR_FNT_NA_MEM, ENCERRAR_PROG, INVALIDA
	}

	protected static class OperacaoComMeme {
		private String[] conjLegendOperacional;
		private String ladoEdicaoVertOperacional;
		private boolean revisaoOperacionalAtiv;
		private File[] lsArqOperacional;
		private String[] formatArqDeImgOperacional = new String[0];
		private BigDecimal[] tamArqKB;

		protected OperacaoComMeme() {

		}

		protected OperacaoComMeme(String[] conjLegend) {
			this.conjLegendOperacional = conjLegend;
		}

		protected OperacaoComMeme(boolean revisaoAtiv) {
			this.revisaoOperacionalAtiv = revisaoAtiv;
		}

		protected OperacaoComMeme(String[] conjLegend, String ladoEditVert, boolean revisaoAtiv) {
			this.conjLegendOperacional = conjLegend;
			this.ladoEdicaoVertOperacional = ladoEditVert;
			this.revisaoOperacionalAtiv = revisaoAtiv;
		}

		protected String[] getConjLegend() {
			return conjLegendOperacional;
		}

		protected void setConjLegend(String[] conjLegend) {
			this.conjLegendOperacional = conjLegend;
		}

		protected String getLadoEdicaoVert() {
			return ladoEdicaoVertOperacional;
		}

		protected void setLadoEdicaoVert(String ladoEditVert) {
			this.ladoEdicaoVertOperacional = ladoEditVert;
		}

		protected boolean temRevisaoAtiv() {
			return revisaoOperacionalAtiv;
		}

		protected void setRevisaoAtiv(boolean revisaoAtiv) {
			this.revisaoOperacionalAtiv = revisaoAtiv;
		}

		protected File[] getLsArq() {
			return lsArqOperacional;
		}

		protected void setLsArq(File[] lsArq) {
			this.lsArqOperacional = lsArq;
		}

		protected String[] getFormatArqDeImgOperacional() {
			return formatArqDeImgOperacional;
		}

		protected void setFormatArqDeImgOperacional(String[] formatArqDeImgOperacional) {
			this.formatArqDeImgOperacional = formatArqDeImgOperacional;
		}

		protected BigDecimal[] getTamArqKB() {
			return tamArqKB;
		}

		protected void setTamArqKB(BigDecimal[] tamArqKB) {
			this.tamArqKB = tamArqKB;
		}
	}

	protected static class AtrPersonalizadoStr extends Attribute {
		private static final long serialVersionUID = 1L;
		private static final AtrPersonalizadoStr COR_FNT = new AtrPersonalizadoStr("cor_fnt");

		protected AtrPersonalizadoStr(String corFnt) {
			super(corFnt);
		}
	}

	enum LadoEditavelImg {
		TOPO {
			@Override
			public String toString() {
				return "top";
			}
		},
		BAIXO {
			@Override
			public String toString() {
				return "bottom";
			}
		}
	}

	/*
	 * Regras de negócio: 1: Processar ao menos uma string (>=1 byte) do arquivo com
	 * frases de legenda e no máximo 32 KB do arquivo, caso contrário pular
	 * restantes 2: Processar uma imagem com no mínimo 8 bytes (nenhum arquivo PNG
	 * com menos bytes do que sua assinatura mágica pode ser uma imagem válida) e no
	 * máximo com 5000 KB, caso contrário pulá-la 3: Receber no mínimo quatro
	 * argumentos conhecidos e no máximo sete argumentos conhecidos; ignorar
	 * argumentos desconhecidos 4: Receber no mínimo um arquivo e no máximo 500
	 * arquivos
	 */

	private static final String CAPTION_LS_FLAG = "--captionls", IMG_DIR_FLAG = "--imgdir", EDITED_EDGE_FLAG = "--edge",
			FLAG_MODO_REVISAO = "--reviewtime", HELP_FLAG = "--help", DELIMIT_FRASE = ";", FNT_PADRAO = "SansSerif",
			COR_FNT_PADRAO = "black", STR_VAZIA = new String();
	private static final double FATOR_MARG = 1.05;
	private static final short TAM_FNT_PADRAO = 100, COMPRIM_RECUSADO_VET_STR = 0, COMPRIM_MIN_VET_IMG = 1,
			COMPRIM_RECUSADO_VET_ARQ = COMPRIM_RECUSADO_VET_STR, COMPRIM_MAX_VET_ARQ = 500, TOT_PROP_ELEM_IMG = 3;
	private static final byte SINAL_ENCERRAMENTO = -1, SINAL_OPCAO_INVALIDA = -2, SINAL_CANCELAMENTO = -3,
			SINAL_ABORTO_OPERACIONAL = SINAL_ENCERRAMENTO, COMPRIM_MIN_ARG = 4, COMPRIM_MAX_ARG = 7,
			COMPRIM_MIN_ARG_IMPAR = 5, COMPRIM_MAX_ARG_PAR = 6, COMPRIM_SUFIXO_CORES_CINZA = 4,
			SALTO_LACO_VARREDURA_ARG = 2;
	private static final BigDecimal TAM_MAX_KB_ARQ_IMG = new BigDecimal(5000),
			TAM_MIN_KB_ARQ_IMG = new BigDecimal("0.008"), TAM_MAX_KB_ARQ_STR = new BigDecimal(32),
			TAM_MIN_KB_ARQ_STR = new BigDecimal("0.002"), FATR_B_CONVERSAO = new BigDecimal(1000);
	private static final SecureRandom ALEAT_SEGUR = new SecureRandom();
	private static final DateTimeFormatter FMTDR_PARA_SELO_ATUAL = DateTimeFormatter.ofPattern("ddMMyyyy_HHmmss")
			.withZone(ZoneId.systemDefault());
	private static OperacaoComMeme conjArtefato;
	private static short indImgSelec;
	private static String formatImgIterAtual;

	public static void main(String[] args) throws NoSuchFieldException, IllegalAccessException, IOException {
		final int comprimReal = args.length;
		execOperacionalizacao(COMPRIM_MIN_ARG, COMPRIM_MAX_ARG, comprimReal, args);
	}

	private static void execOperacionalizacao(int comprimMinArg, int comprimMaxArg, int comprimReal, String[] args)
			throws IOException, NoSuchFieldException, IllegalArgumentException, IllegalAccessException {
		if (Arrays.asList(args).contains(HELP_FLAG)) {
			System.out.printf(
					"===Ajuda do programa===\nAbaixo, colchetes denotam um parâmetro facultativo:\n\n--imgdir <caminho>\tpasta que contém as imagens de amostra, uma sorteada por meme\n--captionls <caminho>\tarquivo com strings para a legenda separadas por ponto e vírgula\n[--edge <top|bottom>]\to lado vertical próximo do qual a legenda deve ser inserida\n[--reviewtime]\tperguntar se o valor sorteado deve ser descartado ou usado\n[--help]\texibir esta mensagem de ajuda e encerrar\n");
			return;
		}
		String razaoErro = aferirIntervaloComprimento(comprimMinArg, comprimMaxArg, comprimReal,
				Arrays.asList(args).contains(FLAG_MODO_REVISAO));
		if (razaoErro != null) {
			System.out.printf("[ERRO FATAL] %s\n", razaoErro);
			return;
		}
		boolean preparacaoBemSucedida = manipularComposicaoArg(args, comprimReal);
		if (!preparacaoBemSucedida)
			return;
		byte selecaoEscolhaMenu = 0;
		AttributedString txtComAtr = new AttributedString("-");
		Scanner escaneadr = (System.console() != null) ? new Scanner(System.in, System.console().charset())
				: new Scanner(System.in);
		while (selecaoEscolhaMenu != SINAL_ENCERRAMENTO) {
			selecaoEscolhaMenu = encaminharOpcaoMenu(escaneadr, txtComAtr);
			if (selecaoEscolhaMenu == SINAL_CANCELAMENTO)
				System.out.printf("Criação de meme cancelada. Menu principal será reaberto.\n");
		}
		escaneadr.close();
	}

	static byte encaminharOpcaoMenu(Scanner escaneadr, AttributedString txtComAtr)
			throws IOException, IllegalAccessException {
		System.out.printf(
				"As operações disponíveis neste programa são as seguintes:\n\n1 — Criar meme com as configurações atuais (será salvo em <pasta de seu usuário>/.memething/editado)\n2 — Definir fonte tipográfica para os próximos memes (até o programa sair)\n3 — Definir cor da fonte tipográfica para os próximos memes (até o programa sair)\n4 — Encerrar programa\n\nDigite o código (1–4) correspondente à opção desejada: ");
		byte selecaoMenu = 0;
		while (!escaneadr.hasNextByte()) {
			if (!escaneadr.hasNextLine()) {
				return SINAL_ABORTO_OPERACIONAL; // evita erro caso a entrada seja encerrada com Ctrl+Z ou Ctrl+D
			}
			System.out.printf("Opção inválida! Digite um número inteiro de 1 a 4 correspondente à devida opção: ");
			escaneadr.nextLine();
		}
		selecaoMenu = escaneadr.nextByte();
		if (escaneadr.hasNextLine()) {
			escaneadr.nextLine();
		}
		selecaoMenu--;
		OpcaoValidaMenu[] conjOpc = OpcaoValidaMenu.values();
		OpcaoValidaMenu opcao = (selecaoMenu >= 0 && selecaoMenu < (conjOpc.length - 1)) ? conjOpc[selecaoMenu]
				: OpcaoValidaMenu.INVALIDA;
		switch (opcao) {
		case CRIAR_MEME -> {
			Map<Attribute, Object> conjAtr = txtComAtr.getIterator().getAttributes();
			Object familiaFntUsuario = conjAtr.get(TextAttribute.FAMILY),
					corFntUsuario = conjAtr.get(AtrPersonalizadoStr.COR_FNT);
			System.out.printf(
					"===CONFIGURAÇÕES ATUAIS===\nFonte tipográfica: %s\nCor da fonte da legenda (em inglês): %s.\n",
					familiaFntUsuario != null ? familiaFntUsuario.toString()
							: "padrão do programa (".concat(FNT_PADRAO).concat(")"),
					corFntUsuario != null ? corFntUsuario.toString()
							: "padrão do programa (".concat(COR_FNT_PADRAO).concat(")"));
			BufferedImage imgAleat = obterImgAleatoria(conjArtefato.getLsArq(), conjArtefato.temRevisaoAtiv(),
					escaneadr);
			if (imgAleat == null)
				return SINAL_CANCELAMENTO;
			String fraseSel = obterFraseAleatoria(conjArtefato.getConjLegend(), conjArtefato.temRevisaoAtiv(),
					escaneadr);
			if (fraseSel == null)
				return SINAL_CANCELAMENTO;
			txtComAtr = new AttributedString(fraseSel);
			txtComAtr.addAttributes(conjAtr, 0, fraseSel.length());
			Graphics ctxGrafImg = desenharStringEmImg(imgAleat, fraseSel, conjArtefato.getLadoEdicaoVert(),
					!txtComAtr.getIterator().getAllAttributeKeys().isEmpty() ? txtComAtr : null);
			ctxGrafImg.dispose();
			String seloAtualDtHr = FMTDR_PARA_SELO_ATUAL.format(Instant.now());
			String prefixDirEscrita = System.getProperty("user.home");
			File arqParaEscrita = new File(prefixDirEscrita,
					".memething/editado/meme_".concat(seloAtualDtHr).concat(".")
							.concat(conjArtefato.getFormatArqDeImgOperacional()[indImgSelec].toLowerCase(Locale.ROOT)));
			boolean arqEstaDisponivel = manipularArqSaida(arqParaEscrita);
			if (arqEstaDisponivel) {
				gravarImgEmArq(imgAleat, arqParaEscrita);
			} else
				return SINAL_ENCERRAMENTO;
		}
		case DEFINIR_FNT_NA_MEM -> {
			System.out
					.printf("Insira ao lado o nome da fonte tipográfica para a legenda do meme (por exemplo, Arial): ");
			if (!escaneadr.hasNextLine())
				return SINAL_ABORTO_OPERACIONAL;
			String nomeBrutoFamiliaFnt = escaneadr.nextLine();
			String fntDisponivel = procurarFntLocal(nomeBrutoFamiliaFnt);
			if (fntDisponivel == null) {
				System.out.printf("A fonte que você informou não pôde ser carregada de seu sistema.\n");
			} else
				txtComAtr.addAttribute(TextAttribute.FAMILY, fntDisponivel);
		}
		case DEFINIR_COR_FNT_NA_MEM -> {
			System.out.printf(
					"Insira ao lado a cor EM INGLÊS da fonte tipográfica para a legenda do meme (por exemplo, \"red\"): ");
			if (!escaneadr.hasNextLine())
				return SINAL_ABORTO_OPERACIONAL;
			String nomeCorFnt = escaneadr.nextLine();
			nomeCorFnt = nomeCorFnt.replaceAll("", "_");
			Color corDisponivel = procurarCorFntLocal(nomeCorFnt);
			if (corDisponivel == null)
				System.out.printf(
						"A cor que você informou não pôde ser localizada. Certifique-se de escrever a cor em inglês.\n");
			else {
				txtComAtr.addAttribute(AtrPersonalizadoStr.COR_FNT, nomeCorFnt);
				txtComAtr.addAttribute(TextAttribute.FOREGROUND, corDisponivel);
			}
		}
		case ENCERRAR_PROG -> {
			System.out.printf("Encerramento solicitado.\n");
			return SINAL_ENCERRAMENTO;
		}
		default -> {
			System.out.printf("Opção inválida! Listando operações novamente...\n");
			return SINAL_OPCAO_INVALIDA;
		}
		}
		return selecaoMenu;
	}

	static String aferirIntervaloComprimento(int comprimMin, int comprimMax, int comprimReal, boolean temRevisao) {
		boolean comprimIncompleto = temRevisao ? (comprimReal == COMPRIM_MIN_ARG || comprimReal == COMPRIM_MAX_ARG_PAR)
				: (comprimReal == COMPRIM_MIN_ARG_IMPAR || comprimReal == COMPRIM_MAX_ARG);
		String razaoRetornoComp = comprimReal < comprimMin
				? "lista de argumentos insuficiente (mínimo são ".concat(String.valueOf(comprimMin)).concat(").")
				: (comprimReal > comprimMax
						? "lista de argumentos excessiva (máximo são ".concat(String.valueOf(comprimMax)).concat(").")
						: (comprimIncompleto
								? "lista de argumentos está incompleta; argumentos esperados: 4 ou 6, sem --reviewtime; OU 5 a 7, INCLUINDO --reviewtime"
								: null));
		return razaoRetornoComp;
	}

	static boolean manipularComposicaoArg(String[] lsArg, int comprimReal) throws IOException {
		boolean argTemArqFrase = false, argTemDirImg = false, ladoEdicaoEstaDef = false, conjArgEstaSuficiente = false;
		String[] conjLegend = new String[0];
		String ladoEdicaoVert = STR_VAZIA;
		if (Arrays.asList(lsArg).contains(FLAG_MODO_REVISAO)) {
			String[] lsArgAux = new String[0];
			int controladrPos = -1;
			for (int i = 0; i < lsArg.length; i++) {
				if (lsArg[i].equals(FLAG_MODO_REVISAO)) {
					continue;
				} else {
					lsArgAux = controladrPos == -1 ? new String[1] : Arrays.copyOf(lsArgAux, (lsArgAux.length + 1));
					controladrPos++;
					lsArgAux[controladrPos] = lsArg[i];
				}
			}
			lsArg = lsArgAux;
			comprimReal = lsArg.length;
			conjArtefato = new OperacaoComMeme(true);
		} else {
			conjArtefato = new OperacaoComMeme(false);
		}
		if (comprimReal % SALTO_LACO_VARREDURA_ARG != 0) {
			System.out.printf(
					"[ERRO FATAL] Lista de argumentos está incompleta (não foi informado valor para alguma flag).\n");
			return false;
		}
		File[] lsArq = new File[0], lsArqImgValid = new File[0];
		for (int i = 1; i < comprimReal; i += SALTO_LACO_VARREDURA_ARG) {
			if (!argTemDirImg) {
				if (lsArg[(i - 1)].equals(IMG_DIR_FLAG)) {
					boolean temDir = new File(lsArg[i]).isDirectory();
					if (temDir) {
						File dirImg = new File(lsArg[i]);
						lsArq = carregarLsArqImagetic(dirImg, true);
						if (lsArq == null) {
							return false;
						} else if (lsArq.length == COMPRIM_RECUSADO_VET_ARQ) {
							System.out.printf(
									"[ERRO FATAL] Não existe nenhum arquivo elegível na pasta informada. É necessário pelo menos um arquivo que seja uma imagem.\n");
							return false;
						}
						String[] formatImgDeArq = new String[0];
						BigDecimal[] tamArqKBValid = new BigDecimal[0];
						BigDecimal[][] lsProp = new BigDecimal[0][0];
						BufferedImage imgLidaAtual;
						short limCarregavel = obterTotalCarregavelArq(lsArq.length);
						int j = 0;
						for (; j < lsArq.length && lsArqImgValid.length < limCarregavel; j++) {
							imgLidaAtual = obterImgDeArq(lsArq[j]);
							if (imgLidaAtual != null) {
								lsArqImgValid = preencherOuConcatVet(lsArqImgValid, lsArq[j], lsArqImgValid.length);
								formatImgDeArq = Arrays.copyOf(formatImgDeArq, formatImgDeArq.length + 1);
								formatImgDeArq[formatImgDeArq.length - 1] = formatImgIterAtual;
								tamArqKBValid = Arrays.copyOf(tamArqKBValid, tamArqKBValid.length + 1);
								BigDecimal tamArqAtualKB = conjArtefato.getTamArqKB()[j];
								tamArqKBValid[tamArqKBValid.length - 1] = tamArqAtualKB;
								lsProp = manipularLsProp(lsArq[j], lsProp, imgLidaAtual, tamArqAtualKB);
							}
						}
						if (lsArqImgValid.length == COMPRIM_MAX_VET_ARQ && j < lsArq.length) {
							System.out.printf(
									"[AVISO] Capacidade de imagens carregáveis atingida (%d). Se havia mais alguma imagem válida na pasta além desse limite, não foi acrescentada.\n",
									COMPRIM_MAX_VET_ARQ);
						}
						System.out.printf("\n");
						if (lsProp.length >= COMPRIM_MIN_VET_IMG) {
							conjArtefato.setFormatArqDeImgOperacional(formatImgDeArq);
							conjArtefato.setTamArqKB(tamArqKBValid);
							argTemDirImg = true;
						} else {
							System.out.printf("[ERRO FATAL] Diretório não contém imagens.\n");
							return false;
						}
					} else {
						System.out.printf("[ERRO FATAL] Pasta informada não existe.\n");
						return false;
					}
				}
			}

			if (!argTemArqFrase) {
				if (lsArg[(i - 1)].equals(CAPTION_LS_FLAG)) {
					if (new File(lsArg[i]).isFile()) {
						conjLegend = validarArqFrase(lsArg[i]);
						if (conjLegend == null)
							return false;
						System.out.printf("\nStrings de frases: %s\n\n", resgatarStringDeArrComPontuacao(conjLegend));
						argTemArqFrase = true;
					} else {
						System.out.printf("[ERRO FATAL] Arquivo de frases informado não existe.\n");
						return false;
					}
				}
			}

			if (!ladoEdicaoEstaDef) {
				if (lsArg[(i - 1)].equals(EDITED_EDGE_FLAG)) {
					ladoEdicaoVert = lsArg[i].equals(LadoEditavelImg.BAIXO.toString())
							? LadoEditavelImg.BAIXO.toString()
							: LadoEditavelImg.TOPO.toString();
					ladoEdicaoEstaDef = true;
				}
			}
			if (argTemDirImg && argTemArqFrase) {
				conjArtefato.setLsArq(lsArqImgValid);
				conjArtefato.setConjLegend(conjLegend);

				if (ladoEdicaoEstaDef) {
					conjArtefato.setLadoEdicaoVert(ladoEdicaoVert);
					return true;
				}
				conjArgEstaSuficiente = true;
			}
		}
		if (conjArgEstaSuficiente) {
			conjArtefato.setLadoEdicaoVert(LadoEditavelImg.TOPO.toString());
			return true;
		} else {
			System.out.printf(
					"[ERRO FATAL] Argumentos necessários ausentes; pelo menos um desconhecido foi informado.\n");
			return false;
		}
	}

	static BigDecimal[][] manipularLsProp(File arqIterAtual, BigDecimal[][] lsProp, BufferedImage imgLidaAtual,
			BigDecimal tamArqAtualKB) {
		int indProp;
		indProp = lsProp.length;
		if (lsProp.length == 0) {
			lsProp = new BigDecimal[1][TOT_PROP_ELEM_IMG];
			lsProp[indProp][0] = tamArqAtualKB;
			lsProp[indProp][1] = BigDecimal.valueOf(imgLidaAtual.getWidth());
			lsProp[indProp][2] = BigDecimal.valueOf(imgLidaAtual.getHeight());
		} else {
			lsProp = Arrays.copyOf(lsProp, lsProp.length + 1);
			lsProp[lsProp.length - 1] = new BigDecimal[] { tamArqAtualKB, BigDecimal.valueOf(imgLidaAtual.getWidth()),
					BigDecimal.valueOf(imgLidaAtual.getHeight()) };
		}
		System.out.printf("Imagem %s carregada com sucesso. Propriedades — tamanho, largura, altura:\n",
				arqIterAtual.getAbsolutePath());
		String[] unid = new String[] { "KB", "px" };
		System.out.printf("%s %s", lsProp[indProp][0].toPlainString(), unid[0]);
		for (int k = 1; k < TOT_PROP_ELEM_IMG; k++) {
			System.out.printf(", %s %s", lsProp[indProp][k].toPlainString(), unid[1]);
		}
		System.out.printf(".\n\n");
		return lsProp;
	}

	protected static short obterTotalCarregavelArq(int compVetArq) {
		return (short) (compVetArq <= COMPRIM_MAX_VET_ARQ ? compVetArq : COMPRIM_MAX_VET_ARQ);
	}

	static int aferirAceitacaoBigDecParaImg(BigDecimal resultConvTam, boolean primInvocIteracao) {
		return primInvocIteracao ? resultConvTam.compareTo(TAM_MIN_KB_ARQ_IMG)
				: resultConvTam.compareTo(TAM_MAX_KB_ARQ_IMG);
	}

	static BigDecimal converterValBParaKB(long compLsArq) {
		BigDecimal resultConvTam = new BigDecimal(compLsArq).divide(FATR_B_CONVERSAO);
		return resultConvTam;
	}

	static File[] carregarLsArqImagetic(File dirImg, boolean temConjArtefato) {
		if (dirImg == null || !dirImg.isDirectory()) {
			return null;
		}
		File dirAlvo = dirImg.getAbsoluteFile();
		File[] conjArqValidAux = Files.isReadable(dirAlvo.toPath()) ? dirAlvo.listFiles() : null;
		if (conjArqValidAux == null) {
			System.out.printf("[ERRO FATAL] O diretório de imagens %s não é passível de leitura. Operação abortada.\n",
					dirAlvo.getAbsolutePath());
			return null;
		}
		File[] conjArqValid = new File[0];
		File arq;
		BigDecimal[] tamArqKB = new BigDecimal[0];
		for (int i = 0; i < conjArqValidAux.length; i++) {
			arq = conjArqValidAux[i];
			if (!arq.isFile()) {
				continue;
			}
			BigDecimal resultConvTam = converterValBParaKB(arq.length());
			if (aferirAceitacaoBigDecParaImg(resultConvTam, true) == -1) {
				System.out.printf(
						"[AVISO] O arquivo %s não satisfaz o tamanho mínimo de imagem individual processado por este programa (%s KB = 8 B). Ele não será sorteado como base de meme.\n\n",
						arq.getAbsolutePath(), TAM_MIN_KB_ARQ_IMG.toPlainString());
				continue;
			} else if (aferirAceitacaoBigDecParaImg(resultConvTam, false) == 1) {
				System.out.printf(
						"[AVISO] O arquivo %s excede o tamanho máximo de imagem individual processado por este programa (%s KB). Ele não será sorteado como base de meme.\n\n",
						arq.getAbsolutePath(), TAM_MAX_KB_ARQ_IMG.toPlainString());
				continue;
			}
			conjArqValid = preencherOuConcatVet(conjArqValid, arq, conjArqValid.length);
			tamArqKB = tamArqKB.length == 0 ? new BigDecimal[1] : Arrays.copyOf(tamArqKB, (tamArqKB.length + 1));
			tamArqKB[(tamArqKB.length - 1)] = resultConvTam;
		}
		if (temConjArtefato && conjArtefato != null)
			conjArtefato.setTamArqKB(tamArqKB);
		return conjArqValid;
	}

	static BufferedImage obterImgDeArq(File arq) {
		if (arq == null || !arq.isFile())
			return null;
		formatImgIterAtual = null;
		String formatImgAtual;
		BufferedImage imgLidaAtual;
		ImageReader leitorImgAtual = null;
		try (ImageInputStream entradaStream = ImageIO.createImageInputStream(arq)) {
			if (entradaStream == null) {
				System.out.printf("[AVISO] Erro de permissão para o arquivo em %s.\n", arq.getAbsolutePath());
				return null;
			}
			Iterator<ImageReader> leitorIteracao = ImageIO.getImageReaders(entradaStream);
			if (!leitorIteracao.hasNext()) {
				System.out.printf(
						"[AVISO] Ignorando arquivo %s por não ter um formato identificável como imagem. Pode não ser uma imagem.\n",
						arq.getAbsolutePath());
				return null;
			}
			leitorImgAtual = leitorIteracao.next();
			formatImgAtual = leitorImgAtual.getFormatName();
			if (formatImgAtual == null || formatImgAtual.isEmpty()) {
				System.out.printf(
						"[AVISO] Ignorando arquivo %s por não ter um formato identificável como imagem. Pode não ser uma imagem.\n",
						arq.getAbsolutePath());
				return null;
			}
			leitorImgAtual.setInput(entradaStream, true, true);
			imgLidaAtual = leitorImgAtual.read(0);
			if (imgLidaAtual == null) {
				System.out.printf(
						"[AVISO] Imagem da iteração atual (%s) não pôde ser lida com integridade. Verifique se não está corrompida.\n",
						arq.getAbsolutePath());
				return null;
			}
		} catch (IllegalArgumentException | IOException e) {
			System.out.printf(
					"[AVISO] Imagem da iteração atual (%s) não pôde ser lida com integridade. Verifique se não está corrompida.\n",
					arq.getAbsolutePath());
			return null;
		} finally {
			if (leitorImgAtual != null) {
				leitorImgAtual.dispose();
			}
		}
		formatImgIterAtual = formatImgAtual;
		return imgLidaAtual;
	}

	static File[] preencherOuConcatVet(File[] lsArq, File arqAtual, int pos) {
		lsArq = lsArq.length == 0 ? new File[1] : Arrays.copyOf(lsArq, (lsArq.length + 1));
		lsArq[pos] = arqAtual;
		return lsArq;
	}

	static String[] validarArqFrase(String caminhoArq) throws IOException {
		if (caminhoArq == null)
			return null;
		File arqLegend = new File(caminhoArq);
		if (!arqLegend.isFile())
			return null;
		if (!Files.isReadable(arqLegend.toPath())) {
			System.out.printf(
					"[ERRO FATAL] Arquivo de legendas não é legível. Verifique que seu usuário tem permissão de leitura para ele.\n");
			return null;
		}
		String[] conjLegend = new String[0];
		boolean temCorte = false;
		BigDecimal valKB = converterValBParaKB(arqLegend.length());
		if (aferirAceitacaoBigDecParaLeg(valKB, true) == -1) {
			System.out.printf("[ERRO FATAL] O arquivo com legendas para o meme praticamente não possui texto.\n");
			return null;
		} else if (aferirAceitacaoBigDecParaLeg(valKB, false) == 1) {
			System.out.printf(
					"[AVISO] O arquivo com legendas para o meme possui um tamanho superior ao permitido. Ele será reduzido ao maior tamanho compatível por meio da exclusão das últimas frases.\n");
			temCorte = true;
		}
		int limiteB = TAM_MAX_KB_ARQ_STR.intValue() * FATR_B_CONVERSAO.intValue();
		byte[] leituraB;
		try (FileInputStream streamEntrada = new FileInputStream(arqLegend)) {
			leituraB = temCorte ? streamEntrada.readNBytes(limiteB) : streamEntrada.readAllBytes();
		}
		String texto = new String(leituraB, StandardCharsets.UTF_8).replace("\r", STR_VAZIA).replace("\n", STR_VAZIA);
		int ultimaDelimit = texto.lastIndexOf(DELIMIT_FRASE);
		if (ultimaDelimit == -1) {
			System.out.printf("[ERRO FATAL] Não foi encontrado o separador \";\" para indexar as frases.\n");
			return null;
		}
		if (temCorte) {
			texto = texto.substring(0, ultimaDelimit);
			System.out.printf(
					"[AVISO] Grupo de frases foi cortado com sucesso para atender o tamanho máximo de dados permitido.\n");
		}
		String[] segmentacaoBruta = texto.split(DELIMIT_FRASE);
		for (int i = 0; i < segmentacaoBruta.length; i++) {
			String fraseLimpa = segmentacaoBruta[i].replace("\uFEFF", STR_VAZIA).strip();
			if (!fraseLimpa.isEmpty()) {
				conjLegend = conjLegend.length == 0 ? new String[1] : Arrays.copyOf(conjLegend, conjLegend.length + 1);
				conjLegend[(conjLegend.length - 1)] = fraseLimpa;
			}
		}
		if (conjLegend.length == COMPRIM_RECUSADO_VET_STR) {
			System.out.printf(
					"[ERRO FATAL] O arquivo de legendas contém apenas espaços e/ou delimitadores (\";\"). Abortada a execução.\n");
			return null;
		}
		return conjLegend;
	}

	static int aferirAceitacaoBigDecParaLeg(BigDecimal resultConvTam, boolean primInvocIteracao) {
		return primInvocIteracao ? resultConvTam.compareTo(TAM_MIN_KB_ARQ_STR)
				: resultConvTam.compareTo(TAM_MAX_KB_ARQ_STR);
	}

	static BufferedImage obterImgAleatoria(File[] lsArq, boolean revisaoAtiv, Scanner escaneadr) {
		int aleatSegur;
		for (;;) {
			aleatSegur = obterNumAleatSegur(lsArq.length);
			if (revisaoAtiv) {
				System.out.print("A imagem aleatória selecionada está no caminho "
						.concat(lsArq[aleatSegur].getAbsolutePath())
						.concat(". Você deseja continuar com ela? Digite \"não\" se não quiser, caso contrário \"sim\" ou qualquer outro valor: "));
				if (!escaneadr.hasNextLine())
					return null;
				String decisaoRev = escaneadr.nextLine();
				decisaoRev = decisaoRev.toLowerCase(Locale.ROOT).strip();
				if (!decisaoRev.equals("não") && !decisaoRev.equals("nao"))
					break;
			} else
				break;
		}
		BufferedImage imgOrig = obterImgDeArq(lsArq[aleatSegur]);
		if (imgOrig == null)
			return null;
		BufferedImage imgCopia;
		if ((conjArtefato.getFormatArqDeImgOperacional()[aleatSegur].equalsIgnoreCase("JPEG")
				|| conjArtefato.getFormatArqDeImgOperacional()[aleatSegur].equalsIgnoreCase("JPG")
				|| conjArtefato.getFormatArqDeImgOperacional()[aleatSegur].equalsIgnoreCase("WBMP")
				|| conjArtefato.getFormatArqDeImgOperacional()[aleatSegur].equalsIgnoreCase("BMP"))) {
			System.out.printf(
					"Formato de imagem não possui canal alfa. Amostragem de cores utilizada na imagem de saída será \"TYPE_INT_RGB\".\n");
			imgCopia = new BufferedImage(imgOrig.getWidth(), imgOrig.getHeight(), BufferedImage.TYPE_INT_RGB);
		} else {
			System.out.printf(
					"Formato de imagem possui canal alfa. Amostragem de cores utilizada na imagem de saída será \"TYPE_INT_ARGB\".\n");
			imgCopia = new BufferedImage(imgOrig.getWidth(), imgOrig.getHeight(), BufferedImage.TYPE_INT_ARGB);
		}
		Graphics g = imgCopia.createGraphics();
		g.drawImage(imgOrig, 0, 0, null);
		g.dispose();
		indImgSelec = (short) aleatSegur;
		return imgCopia;
	}

	static String obterFraseAleatoria(String[] conjLegend, boolean revisaoAtiv, Scanner escaneadr) {
		int indAleatSegur;
		for (;;) {
			indAleatSegur = obterNumAleatSegur(conjLegend.length);
			if (revisaoAtiv) {
				System.out.printf(
						"A frase aleatória selecionada é %s. Você deseja continuar com ela? Digite \"não\" se não quiser, caso contrário \"sim\" ou qualquer outro valor: ",
						conjLegend[indAleatSegur]);
				if (!escaneadr.hasNextLine())
					return null;
				String decisaoRev = escaneadr.nextLine();
				decisaoRev = decisaoRev.toLowerCase(Locale.ROOT).strip();
				if (!decisaoRev.equals("não") && !decisaoRev.equals("nao"))
					break;
			} else
				break;
		}
		return conjLegend[indAleatSegur];
	}

	static int obterNumAleatSegur(int comprim) {
		return ALEAT_SEGUR.nextInt(comprim);
	}

	static String procurarFntLocal(String nomeFamiliaFnt) {
		if (nomeFamiliaFnt == null)
			return null;
		nomeFamiliaFnt = nomeFamiliaFnt.strip();
		if (nomeFamiliaFnt.length() == 0)
			return null;
		String[] bibFnt = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
		for (String fntIter : bibFnt) {
			if (fntIter.equalsIgnoreCase(nomeFamiliaFnt))
				return fntIter;
		}
		return null;
	}

	static Color procurarCorFntLocal(String nomeCorFnt) {
		if (nomeCorFnt == null)
			return null;
		try {
			nomeCorFnt = nomeCorFnt.toUpperCase(Locale.ROOT);
			if (nomeCorFnt.length() == 0)
				return null;
			if (nomeCorFnt.equals("LIGHTGRAY") || nomeCorFnt.equals("DARKGRAY")) {
				int indCorte = nomeCorFnt.length() - COMPRIM_SUFIXO_CORES_CINZA;
				String strReform, sufixoCor = nomeCorFnt.substring(indCorte);
				strReform = nomeCorFnt.substring(0, indCorte).concat("_").concat(sufixoCor);
				nomeCorFnt = strReform;
			}
			Object corDeriv = Color.class.getField(nomeCorFnt).get(null);
			return (corDeriv instanceof Color) ? Color.class.cast(corDeriv) : null;
		} catch (NoSuchFieldException | IllegalAccessException e) {
			return null;
		}
	}

	static Graphics desenharStringEmImg(BufferedImage imgAleat, String frase, String ladoVertEscrita,
			AttributedString atrTxt) {
		if (imgAleat == null || frase == null || frase.isEmpty()) {
			System.out.printf(
					"[ERRO] Imagem sorteada não pode ser inválida e frase a ser utilizada não pode ser nula ou estar vazia.\n");
			return null;
		}
		Object atrFamFnt = atrTxt != null ? atrTxt.getIterator().getAttribute(TextAttribute.FAMILY)
				: (Object) FNT_PADRAO,
				atrCorFnt = atrTxt != null ? atrTxt.getIterator().getAttribute(TextAttribute.FOREGROUND) : Color.BLACK;
		Font fntSis = atrFamFnt != null ? new Font(atrFamFnt.toString(), Font.BOLD, TAM_FNT_PADRAO)
				: new Font(FNT_PADRAO, Font.BOLD, TAM_FNT_PADRAO);
		if (atrCorFnt == null)
			atrTxt.addAttribute(TextAttribute.FOREGROUND, Color.BLACK);
		Graphics2D grafImg = imgAleat.createGraphics();
		grafImg.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
		FontMetrics inspetorFnt = grafImg.getFontMetrics(fntSis);
		GlyphVector vetGlifo = fntSis.createGlyphVector(inspetorFnt.getFontRenderContext(), frase);
		float tamFntRedimens = (float) manipularTamFnt(vetGlifo.getOutline(0, 0), inspetorFnt, frase, imgAleat, fntSis);
		if (tamFntRedimens != 0) {
			fntSis = fntSis.deriveFont(fntSis.getStyle(), tamFntRedimens);
			inspetorFnt = grafImg.getFontMetrics(fntSis);
			System.out.printf(
					"[AVISO] Para que a frase caiba com folga na imagem exportada, foi necessário reajustar o tamanho de sua fonte.\n");
		}
		int largTxtFinal = inspetorFnt.stringWidth(frase);
		int alturaTxtFinal = inspetorFnt.getAscent() + inspetorFnt.getDescent();
		if (largTxtFinal > imgAleat.getWidth() || alturaTxtFinal > imgAleat.getHeight()) {
			double razaoLarg = largTxtFinal > 0 ? imgAleat.getWidth() / (largTxtFinal * FATOR_MARG) : 1.0;
			double razaoAlt = alturaTxtFinal > 0 ? imgAleat.getHeight() / (alturaTxtFinal * FATOR_MARG) : 1.0;
			float fatorAjuste = (float) Math.min(razaoLarg, razaoAlt);
			if (fatorAjuste > 0 && fatorAjuste < 1.0f) {
				fntSis = fntSis.deriveFont(fntSis.getStyle(), fntSis.getSize2D() * fatorAjuste);
				inspetorFnt = grafImg.getFontMetrics(fntSis);
			}
		}
		if (atrTxt != null)
			atrTxt.addAttribute(TextAttribute.FONT, fntSis);
		int margVert = (int) (imgAleat.getHeight() * (FATOR_MARG - 1.0));
		int limSupY = inspetorFnt.getAscent();
		int limInfY = imgAleat.getHeight() - inspetorFnt.getDescent();
		int posY = (limSupY <= limInfY)
				? (LadoEditavelImg.BAIXO.toString().equals(ladoVertEscrita) ? Math.max(limSupY, limInfY - margVert)
						: Math.min(limInfY, limSupY + margVert))
				: Math.max(0, Math.min(imgAleat.getHeight(),
						(imgAleat.getHeight() + limSupY - inspetorFnt.getDescent()) / 2));
		int[] posTxt = new int[] {
				Math.max(0, calcPosicHorizonLegend(imgAleat.getWidth(), inspetorFnt.stringWidth(frase))), posY };
		grafImg.setFont(fntSis);
		grafImg.setColor(Color.BLACK);
		if (atrTxt == null) {
			grafImg.drawString(frase, posTxt[0], posTxt[1]);
		} else {
			grafImg.drawString(atrTxt.getIterator(), posTxt[0], posTxt[1]);
		}
		return grafImg;
	}

	private static boolean manipularArqSaida(File arqSaida) {
		if (!arqSaida.exists() && !arqSaida.getParentFile().exists()) {
			System.out.printf(
					"[AVISO] A criação de um ou mais diretórios se faz necessária. O programa vai tentar criá-los agora.\n");
			if (!arqSaida.getParentFile().mkdirs()) {
				System.out.printf(
						"[ERRO FATAL] O programa não conseguiu criar os diretórios necessários para armazenar os memes. Certifique-se de que o usuário com o qual você está logado tem permissão RW para eles.\n");
				return false;
			} else
				System.out.printf(
						"[AVISO] O programa criou os diretórios necessários para armazenar o arquivo com sucesso.\n");
		}
		return true;
	}

	private static void gravarImgEmArq(BufferedImage imgMeme, File arqAGravar) throws IOException {
		System.out.print((ImageIO.write(imgMeme, conjArtefato.getFormatArqDeImgOperacional()[indImgSelec], arqAGravar))
				? "\nUm novo meme foi gravado com sucesso.\n"
				: ("\nNão foi possível escrever a imagem no arquivo em "
						.concat(arqAGravar.getAbsolutePath().concat(".\n"))));
	}

	static double manipularTamFnt(Shape contorno, BufferedImage imgAmostra, Font fntSis) {
		return manipularTamFnt(contorno, null, null, imgAmostra, fntSis);
	}

	static double manipularTamFnt(Shape contorno, FontMetrics inspetorFnt, String frase, BufferedImage imgAmostra,
			Font fntSis) {
		double largTxtNormal = contorno.getBounds2D().getWidth(), alturaTxtNormal = contorno.getBounds2D().getHeight();
		if (inspetorFnt != null && frase != null) {
			largTxtNormal = Math.max(largTxtNormal, inspetorFnt.stringWidth(frase));
			alturaTxtNormal = Math.max(alturaTxtNormal, inspetorFnt.getAscent() + inspetorFnt.getDescent());
		}
		int largImg = imgAmostra.getWidth();
		int alturaImg = imgAmostra.getHeight();
		if (largTxtNormal <= 0 || alturaTxtNormal <= 0) {
			return 0;
		}
		boolean margemConfortavel = largImg > largTxtNormal * FATOR_MARG && alturaImg > alturaTxtNormal * FATOR_MARG;
		if (margemConfortavel)
			return 0;
		else {
			double tamFntRefLarg = (fntSis.getSize2D() * largImg) / (largTxtNormal * FATOR_MARG),
					tamFntRefAltura = (fntSis.getSize2D() * alturaImg) / (alturaTxtNormal * FATOR_MARG);
			return (tamFntRefLarg < tamFntRefAltura) ? tamFntRefLarg : tamFntRefAltura;
		}
	}

	static int calcPosicHorizonLegend(int largImg, int largTxt) {
		return new BigDecimal(largImg).subtract(new BigDecimal(largTxt)).divide(BigDecimal.TWO, RoundingMode.HALF_UP)
				.intValue();
	}

	static String resgatarStringDeArrComPontuacao(String[] conjLegend) {
		if (conjLegend == null || conjLegend.length == 0)
			return "NENHUMA";
		int iMax = conjLegend.length;
		StringBuilder construStr = new StringBuilder();
		for (int i = 0; i < iMax; i++) {
			construStr.append(String.valueOf(conjLegend[i]));
			construStr.append(i == (iMax - 1) ? "." : "; ");
		}
		return construStr.toString();
	}
}