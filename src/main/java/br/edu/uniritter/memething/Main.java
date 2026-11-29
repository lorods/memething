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
		private BufferedImage[] conjImgOperacional;
		private String[] conjLegendOperacional;
		private String ladoEdicaoVertOperacional, dirEscrita, nmArqEscrita;
		private boolean revisaoOperacionalAtiv;
		private File[] lsArqOperacional;
		private String[] formatArqDeImgOperacional;
		private BigDecimal[] tamArqKB;

		protected OperacaoComMeme() {

		}

		protected OperacaoComMeme(BufferedImage[] conjimg, String[] conjlegend) {
			this.conjImgOperacional = conjimg;
			this.conjLegendOperacional = conjlegend;
		}

		protected OperacaoComMeme(boolean revisaoativ) {
			this.revisaoOperacionalAtiv = revisaoativ;
		}

		protected OperacaoComMeme(BufferedImage[] conjimg, String[] conjlegend, String ladoeditvert, String direscrita,
				String nmarqescrit, boolean revisaoativ) {
			this.conjImgOperacional = conjimg;
			this.conjLegendOperacional = conjlegend;
			this.ladoEdicaoVertOperacional = ladoeditvert;
			this.dirEscrita = direscrita;
			this.nmArqEscrita = nmarqescrit;
			this.revisaoOperacionalAtiv = revisaoativ;
		}

		protected BufferedImage[] getConjImg() {
			return conjImgOperacional;
		}

		protected void setConjimg(BufferedImage[] conjimg) {
			this.conjImgOperacional = conjimg;
		}

		protected String[] getConjlegend() {
			return conjLegendOperacional;
		}

		protected void setConjlegend(String[] conjlegend) {
			this.conjLegendOperacional = conjlegend;
		}

		protected String getLadoEdicaoVert() {
			return ladoEdicaoVertOperacional;
		}

		protected void setLadoedicaovert(String ladoeditvert) {
			this.ladoEdicaoVertOperacional = ladoeditvert;
		}

		protected String getDirescrita() {
			return dirEscrita;
		}

		protected void setDirescrita(String direscrita) {
			this.dirEscrita = direscrita;
		}

		protected String getNmarqescrit() {
			return nmArqEscrita;
		}

		protected void setNmarqescrit(String nmarqescrit) {
			this.nmArqEscrita = nmarqescrit;
		}

		protected boolean temRevisaoAtiv() {
			return revisaoOperacionalAtiv;
		}

		protected void setRevisaoativ(boolean revisaoativ) {
			this.revisaoOperacionalAtiv = revisaoativ;
		}

		protected File[] getLsarq() {
			return lsArqOperacional;
		}

		protected void setLsarq(File[] lsarq) {
			this.lsArqOperacional = lsarq;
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

		protected AtrPersonalizadoStr(String corfnt) {
			super(corfnt);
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
	 * Regras de negócio: 1: Processar ao menos uma string (>1 byte) do arquivo com
	 * frases de legenda e no máximo 32 KB do arquivo, caso contrário pular
	 * restantes 2: Processar uma imagem com no mínimo 8 bytes (nenhum arquivo PNG
	 * com menos bytes do que sua assinatura mágica pode ser uma imagem válida) e no
	 * máximo com 5000 KB, caso contrário pulá-la 3: Receber no mínimo quatro
	 * argumentos conhecidos e no máximo sete argumentos conhecidos; ignorar
	 * argumentos desconhecidos 4: Receber no mínimo um arquivo e no máximo 500
	 * arquivos
	 */

	private static final String CAPTION_LS_FLAG = "--captionls", IMG_DIR_FLAG = "--imgdir", EDITED_EDGE_FLAG = "--edge",
			REVIEW_MODE_FLAG = "--reviewtime", HELP_FLAG = "--help", DELIMIT_FRASE = ";", FNT_PADRAO = "SansSerif",
			COR_FNT_PADRAO = "black";
	private static final double FATOR_MARG = 1.05;
	private static final short TAM_FNT_PADRAO = 100, COMPRIM_RECUSADO_VET_STR = 0, COMPRIM_MIN_VET_IMG = 1,
			COMPRIM_RECUSADO_VET_ARQ = COMPRIM_RECUSADO_VET_STR, COMPRIM_MAX_VET_ARQ = 500, TOT_PROP_ELEM_IMG = 3;
	private static final byte SINAL_ENCERRAMENTO = -1, SINAL_OPCAO_INVALIDA = -2, SINAL_CANCELAMENTO = -3,
			SINAL_ABORTO_OPERACIONAL = SINAL_ENCERRAMENTO, COMPRIM_MIN_ARG = 4, COMPRIM_MAX_ARG = 7,
			COMPRIM_MIN_ARG_IMPAR = 5, COMPRIM_MAX_ARG_PAR = 6, COMPRIM_SUFIXO_CORES_CINZA = 4;
	private static final BigDecimal TAM_MAX_KB_ARQ_IMG = new BigDecimal(5000),
			TAM_MIN_KB_ARQ_IMG = new BigDecimal("0.008"), TAM_MAX_KB_ARQ_STR = new BigDecimal(32),
			TAM_MIN_KB_ARQ_STR = new BigDecimal("0.002"), FATR_B_CONVERSAO = new BigDecimal(1000);
	private static final SecureRandom ALEAT_SEGUR = new SecureRandom();
	private static final DateTimeFormatter FMTDR_PARA_SELO_ATUAL = DateTimeFormatter.ofPattern("ddMMyyyy_HHmmss");
	private static OperacaoComMeme conjArtefato;
	private static short indImgSelec;

	public static void main(String[] args) throws NoSuchFieldException, IllegalAccessException, IOException {
		final int comprimReal = args.length;
		execOperacionalizacao(COMPRIM_MIN_ARG, COMPRIM_MAX_ARG, comprimReal, args);
	}

	private static void execOperacionalizacao(int comprimMinArg, int comprimMaxArg, int comprimReal, String[] args)
			throws IOException, NoSuchFieldException, IllegalArgumentException, IllegalAccessException {
		if (Arrays.asList(args).contains(HELP_FLAG)) {
			System.out.printf(
					"===Ajuda do programa===\nAbaixo, colchetes denotam um parâmetro facultativo:\n\n--imgdir <caminho>\tpasta que contém as imagens de amostra, uma sorteada por meme\n--captionls <caminho>\tarquivo com strings para a legenda separadas por ponto e vírgula\n[--edge <top|bottom>]\to lado vertical próximo do qual a legenda deve ser inserida\n[--reviewtime]\tperguntar se o valor sorteado deve ser descartado ou usado\n[--help]\texibir esta mensagem de ajuda e encerrar");
			return;
		}
		String razaoErro = aferirIntervaloComprimento(comprimMinArg, comprimMaxArg, comprimReal,
				Arrays.asList(args).contains(REVIEW_MODE_FLAG));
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
				return SINAL_ABORTO_OPERACIONAL; // evita erro caso a entrada seja encerrada (Ctrl+Z / Ctrl+D)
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
			Map<Attribute, Object> conjatr = txtComAtr.getIterator().getAttributes();
			Object familiaFntUsuario = conjatr.get(TextAttribute.FAMILY),
					corFntUsuario = conjatr.get(AtrPersonalizadoStr.COR_FNT);
			System.out.printf(
					"===CONFIGURAÇÕES ATUAIS===\nFonte tipográfica: %s\nCor da fonte da legenda (em inglês): %s.\n",
					familiaFntUsuario != null ? familiaFntUsuario.toString()
							: "padrão do programa (".concat(FNT_PADRAO).concat(")"),
					corFntUsuario != null ? corFntUsuario.toString()
							: "padrão do programa (".concat(COR_FNT_PADRAO).concat(")"));
			BufferedImage imgAleat = obterImgAleatoria(conjArtefato.getConjImg(), conjArtefato.getLsarq(),
					conjArtefato.temRevisaoAtiv(), escaneadr);
			if (imgAleat == null)
				return SINAL_CANCELAMENTO;
			String fraseSel = obterFraseAleatoria(conjArtefato.getConjlegend(), conjArtefato.temRevisaoAtiv(),
					escaneadr);
			if (fraseSel == null)
				return SINAL_CANCELAMENTO;
			txtComAtr = new AttributedString(fraseSel);
			txtComAtr.addAttributes(conjatr, 0, fraseSel.length());
			Graphics ctxgrafimg = desenharStringEmImg(imgAleat, fraseSel, conjArtefato.getLadoEdicaoVert(),
					!txtComAtr.getIterator().getAllAttributeKeys().isEmpty() ? txtComAtr : null);
			ctxgrafimg.dispose();
			String seloAtualDtHr = FMTDR_PARA_SELO_ATUAL.withZone(ZoneId.systemDefault()).format(Instant.now());
			String prefixDirEscrita = System.getProperty("user.home");
			File arqParaEscrita = new File(prefixDirEscrita, ".memething/editado/meme_".concat(seloAtualDtHr)
					.concat(conjArtefato.getFormatArqDeImgOperacional()[indImgSelec]));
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
			String nomefamiliafnt = escaneadr.nextLine();
			boolean fntdisponivel = aferirDisponibilidadeFnt(nomefamiliafnt);
			if (!fntdisponivel) {
				System.out.printf("A fonte que você informou não pôde ser carregada de seu sistema.\n");
			} else
				txtComAtr.addAttribute(TextAttribute.FAMILY, nomefamiliafnt);
		}
		case DEFINIR_COR_FNT_NA_MEM -> {
			System.out.printf(
					"Insira ao lado a cor EM INGLÊS da fonte tipográfica para a legenda do meme (por exemplo, \"red\"): ");
			if (!escaneadr.hasNextLine())
				return SINAL_ABORTO_OPERACIONAL;
			String nomecorfnt = escaneadr.nextLine();
			Color cordisponivel = procurarFntLocal(nomecorfnt);
			if (cordisponivel == null)
				System.out.printf(
						"A cor que você informou não pôde ser localizada. Certifique-se de escrever a cor em inglês.\n");
			else {
				txtComAtr.addAttribute(AtrPersonalizadoStr.COR_FNT, nomecorfnt);
				txtComAtr.addAttribute(TextAttribute.FOREGROUND, cordisponivel);
			}
		}
		case ENCERRAR_PROG -> {
			System.out.printf("Encerramento solicitado.");
			return SINAL_ENCERRAMENTO;
		}
		default -> {
			System.out.printf("Opção inválida! Listando operações novamente...\n");
			return SINAL_OPCAO_INVALIDA;
		}
		}
		return selecaoMenu;
	}

	static String aferirIntervaloComprimento(int comprimMin, int comprimMax, int comprimReal, boolean temrevisao) {
		boolean comprimincompleto = temrevisao ? (comprimReal == COMPRIM_MIN_ARG || comprimReal == COMPRIM_MAX_ARG_PAR)
				: (comprimReal == COMPRIM_MIN_ARG_IMPAR || comprimReal == COMPRIM_MAX_ARG);
		String razaoretornocomp = comprimReal < comprimMin
				? "lista de argumentos insuficiente (mínimo são ".concat(String.valueOf(comprimMin)).concat(").")
				: (comprimReal > comprimMax
						? "lista de argumentos excessiva (máximo são ".concat(String.valueOf(comprimMax)).concat(").")
						: (comprimincompleto
								? "lista de argumentos está incompleta; argumentos esperados: 4 ou 6, sem --reviewtime; OU 5 a 7, INCLUINDO --reviewtime"
								: null));
		return razaoretornocomp;
	}

	static boolean manipularComposicaoArg(String[] lsarg, int comprimReal) throws IOException {
		boolean argTemArqFrase = false, argtemdirimg = false, ladoedicaoestadef = false, conjargestasuficiente = false;
		BufferedImage[] conjimg = new BufferedImage[0];
		String[] conjLegend = new String[0];
		String ladoEdicaoVert = new String();
		if (Arrays.asList(lsarg).contains(REVIEW_MODE_FLAG)) {
			String[] lsargaux = new String[0];
			int controladrpos = -1;
			for (int i = 0; i < lsarg.length; i++) {
				if (lsarg[i].equals(REVIEW_MODE_FLAG)) {
					continue;
				} else {
					lsargaux = controladrpos == -1 ? new String[1] : Arrays.copyOf(lsargaux, (lsargaux.length + 1));
					controladrpos++;
					lsargaux[controladrpos] = lsarg[i];
				}
			}
			lsarg = lsargaux;
			comprimReal = lsarg.length;
			conjArtefato = new OperacaoComMeme(true);
		} else {
			conjArtefato = new OperacaoComMeme(false);
		}
		File[] lsarq = new File[0];
		for (int i = 1; i < comprimReal; i += 2) {
			if (!argtemdirimg) {
				if (lsarg[(i - 1)].equals(IMG_DIR_FLAG)) {
					boolean temdir = new File(lsarg[i]).isDirectory();
					if (temdir) {
						File dirimg = new File(lsarg[i]);
						lsarq = aferirItemFilho(dirimg);
						if (lsarq == null) {
							return false;
						} else if (lsarq.length == COMPRIM_RECUSADO_VET_ARQ) {
							System.out.printf(
									"[ERRO FATAL] Não existe nenhum arquivo elegível na pasta informada. É necessário pelo menos um arquivo que seja uma imagem.");
							return false;
						}
						BigDecimal[][] lsProp = new BigDecimal[0][0];
						int indProp = 0;
						BufferedImage imgLidaAtual;
						for (int j = 0; j < lsarq.length; j++) {
							BufferedImage[] conjImg = conjArtefato.getConjImg();
							imgLidaAtual = conjImg[j];
							if (imgLidaAtual != null) {
								indProp = lsProp.length;
								if (lsProp.length == 0) {
									lsProp = new BigDecimal[1][TOT_PROP_ELEM_IMG];
									lsProp[indProp][0] = conjArtefato.getTamArqKB()[j];
									lsProp[indProp][1] = BigDecimal.valueOf(imgLidaAtual.getWidth());
									lsProp[indProp][2] = BigDecimal.valueOf(imgLidaAtual.getHeight());
								} else {
									lsProp = Arrays.copyOf(lsProp, lsProp.length + 1);
									lsProp[lsProp.length - 1] = new BigDecimal[] { conjArtefato.getTamArqKB()[j],
											BigDecimal.valueOf(imgLidaAtual.getWidth()),
											BigDecimal.valueOf(imgLidaAtual.getHeight()) };
								}
								System.out.printf("Propriedades da imagem %s — tamanho, largura, altura:\n",
										lsarq[j].getAbsolutePath());
								String[] unid = new String[] { "KB", "px" };
								System.out.printf("%s %s", lsProp[indProp][0].toPlainString(), unid[0]);
								for (int k = 1; k < TOT_PROP_ELEM_IMG; k++) {
									System.out.printf(", %s %s", lsProp[indProp][k].toPlainString(), unid[1]);
								}
								System.out.printf(".\n\n");
							}
						}
						System.out.printf("\n");
						for (int j = 0; j < conjimg.length; j++) {
							System.out.printf("%s carregado com sucesso.\n", lsarq[j].getAbsolutePath());
						}
						if (conjimg.length >= COMPRIM_MIN_VET_IMG)
							argtemdirimg = true;
						else {
							System.out.printf("[ERRO FATAL] Diretório não contém imagens.");
							return false;
						}
					} else {
						System.out.printf("[ERRO FATAL] Pasta informada não existe.");
						return false;
					}
				}
			}

			if (!argTemArqFrase) {
				if (lsarg[(i - 1)].equals(CAPTION_LS_FLAG)) {
					if (new File(lsarg[i]).isFile()) {
						conjLegend = validarArqFrase(lsarg[i]);
						if (conjLegend == null)
							return false;
						System.out.printf("\nStrings de frases: %s\n\n", resgatarStringDeArrComPontuacao(conjLegend));
						argTemArqFrase = true;
					} else {
						System.out.printf("[ERRO FATAL] Arquivo de frases informado não existe.");
						return false;
					}
				}
			}

			if (!ladoedicaoestadef) {
				if (lsarg[(i - 1)].equals(EDITED_EDGE_FLAG)) {
					ladoEdicaoVert = lsarg[i].equals(LadoEditavelImg.BAIXO.toString())
							? LadoEditavelImg.BAIXO.toString()
							: LadoEditavelImg.TOPO.toString();
					ladoedicaoestadef = true;
				}
			}
			if (argtemdirimg && argTemArqFrase) {
				conjArtefato.setLsarq(lsarq);
				conjArtefato.setConjimg(conjimg);
				conjArtefato.setConjlegend(conjLegend);

				if (ladoedicaoestadef) {
					conjArtefato.setLadoedicaovert(ladoEdicaoVert);
					return true;
				}
				conjargestasuficiente = true;
			}
		}
		if (conjargestasuficiente) {
			conjArtefato.setLadoedicaovert(LadoEditavelImg.TOPO.toString());
			return true;
		} else {
			System.out
					.printf("[ERRO FATAL] Argumentos necessários ausentes; pelo menos um desconhecido foi informado.");
			return false;
		}
	}

	protected static short obterTotalCarregavelArq(int compVetArq) {
		return (short) (compVetArq <= COMPRIM_MAX_VET_ARQ ? compVetArq : COMPRIM_MAX_VET_ARQ);
	}

	static int aferirAceitacaoBigDecParaImg(BigDecimal resultConvTam, boolean primInvocIteracao) {
		return primInvocIteracao ? resultConvTam.compareTo(TAM_MIN_KB_ARQ_IMG)
				: resultConvTam.compareTo(TAM_MAX_KB_ARQ_IMG);
	}

	static BigDecimal converterValBParaKB(long compLsarq) {
		BigDecimal resultConvTam = new BigDecimal(compLsarq).divide(FATR_B_CONVERSAO);
		return resultConvTam;
	}

	static File[] aferirItemFilho(File dirimg) {
		if (dirimg == null || !dirimg.isDirectory()) {
			return null;
		}
		File dirAlvo = dirimg.getAbsoluteFile();
		File[] conjArqValidAux = Files.isReadable(dirAlvo.toPath())
				? dirAlvo.listFiles((dir, name) -> !name.equals("out"))
				: null;
		if (conjArqValidAux == null) {
			System.out.printf("[ERRO FATAL] O diretório de imagens %s não é passível de leitura. Operação abortada.\n",
					dirAlvo.getAbsolutePath());
			return null;
		}
		File[] conjArqValid = new File[0];
		File arq;
		short limCarregavel = obterTotalCarregavelArq(conjArqValidAux.length);
		String[] formatArqDeImg = new String[0];
		String formatImgAtual;
		BigDecimal[] tamArqKB = new BigDecimal[0];
		BufferedImage[] conjImg = new BufferedImage[0];
		BufferedImage imgLidaAtual;
		for (int i = 0; limCarregavel > conjArqValid.length && i < conjArqValidAux.length; i++) {
			arq = conjArqValidAux[i];
			if (arq.isFile()) {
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
				ImageInputStream entradaStream;
				try {
					entradaStream = ImageIO.createImageInputStream(arq);
					if (entradaStream != null) {
						Iterator<ImageReader> leitorIteracao = ImageIO.getImageReaders(entradaStream);
						if (leitorIteracao.hasNext()) {
							ImageReader leitorImgAtual = leitorIteracao.next();
							formatImgAtual = leitorImgAtual.getFormatName();
							if (formatImgAtual.length() == 0 || formatImgAtual == null) {
								System.out.printf(
										"[AVISO] Ignorando arquivo %s por não ter um formato identificável como imagem. Pode não ser uma imagem.\n",
										arq.getAbsolutePath());
								continue;
							}
							imgLidaAtual = leitorImgAtual.read(0);
							formatArqDeImg = formatArqDeImg.length == 0 ? new String[1]
									: Arrays.copyOf(formatArqDeImg, (formatArqDeImg.length + 1));
							formatArqDeImg[(formatArqDeImg.length - 1)] = formatImgAtual;
							conjImg = preencherOuConcatVet(conjImg, imgLidaAtual);
							conjImg[(conjImg.length - 1)] = imgLidaAtual;
							leitorImgAtual.dispose();
						}
					} else {
						System.out.printf("Erro de permissão para o arquivo em %s.\n", arq.getAbsolutePath());
						continue;
					}
					entradaStream.close();
				} catch (IOException | IllegalArgumentException e) {
					System.out.printf(
							"Imagem da iteração atual (%s) não pôde ser lida com integridade. Verifique se não está corrompida.\n",
							arq.getAbsolutePath());
					continue;
				}
				conjArqValid = preencherOuConcatVet(conjArqValid, conjArqValid.length);
				conjArqValid[(conjArqValid.length - 1)] = arq;
				tamArqKB = tamArqKB.length == 0 ? new BigDecimal[1] : Arrays.copyOf(tamArqKB, (tamArqKB.length + 1));
				tamArqKB[(tamArqKB.length - 1)] = resultConvTam;
			}
			if (i == COMPRIM_MAX_VET_ARQ)
				System.out.printf(
						"[AVISO] Capacidade de imagens carregáveis atingida (%i). Nenhuma imagem da pasta será acrescentada além desse número.\n",
						COMPRIM_MAX_VET_ARQ);
		}
		conjArtefato.setFormatArqDeImgOperacional(formatArqDeImg);
		conjArtefato.setTamArqKB(tamArqKB);
		conjArtefato.setConjimg(conjImg);
		return conjArqValid;
	}

	static BufferedImage[] preencherOuConcatVet(BufferedImage[] conjimg, BufferedImage imgLida) {
		conjimg = conjimg.length == 0 ? new BufferedImage[1] : Arrays.copyOf(conjimg, (conjimg.length + 1));
		conjimg[(conjimg.length - 1)] = imgLida;
		return conjimg;
	}

	static File[] preencherOuConcatVet(File[] lsarq, int pos) {
		lsarq = lsarq.length == 0 ? new File[1] : Arrays.copyOf(lsarq, (lsarq.length + 1));
		return lsarq;
	}

	static String[] validarArqFrase(String caminhoArq) throws IOException {
		File arqLegend = new File(caminhoArq);
		if (!Files.isReadable(arqLegend.toPath())) {
			System.out.printf(
					"[ERRO FATAL] Arquivo de legendas não é legível. Verifique que seu usuário tem permissão de leitura para ele.\n");
			return null;
		}
		String[] conjlegend = new String[0];
		boolean temcorte = false;
		if (aferirAceitacaoBigDecParaLeg(new BigDecimal((arqLegend.length())).divide(FATR_B_CONVERSAO), true) == -1) {
			System.out.printf("[ERRO FATAL] O arquivo com legendas para o meme praticamente não possui texto.\n");
			return null;
		} else if (aferirAceitacaoBigDecParaLeg(new BigDecimal((arqLegend.length())).divide(FATR_B_CONVERSAO),
				false) == 1) {
			System.out.printf(
					"[AVISO] O arquivo com legendas para o meme possui um tamanho superior ao permitido. Ele será reduzido ao maior tamanho compatível por meio da exclusão das últimas frases.\n");
			temcorte = true;
		}
		int limiteB = TAM_MAX_KB_ARQ_STR.intValue() * FATR_B_CONVERSAO.intValue();
		byte[] leituraB;
		try (FileInputStream streamEntrada = new FileInputStream(arqLegend)) {
			leituraB = temcorte ? streamEntrada.readNBytes(limiteB) : streamEntrada.readAllBytes();
		}
		String texto = new String(leituraB, StandardCharsets.UTF_8).replace("\r", new String()).replace("\n",
				new String());
		int ultimaDelimit = texto.lastIndexOf(DELIMIT_FRASE);
		if (ultimaDelimit == -1) {
			System.out.printf("[ERRO FATAL] Não foi encontrado o separador \";\" para indexar as frases.\n");
			return null;
		}
		if (temcorte)
			texto = texto.substring(0, ultimaDelimit);
		String[] segmentacaoBruta = texto.split(DELIMIT_FRASE);
		for (int i = 0; i < segmentacaoBruta.length; i++) {
			String fraseLimpa = segmentacaoBruta[i].strip();
			if (!fraseLimpa.isEmpty()) {
				conjlegend = conjlegend.length == 0 ? new String[1] : Arrays.copyOf(conjlegend, conjlegend.length + 1);
				conjlegend[(conjlegend.length - 1)] = fraseLimpa;
			}
		}
		if (conjlegend.length == COMPRIM_RECUSADO_VET_STR) {
			System.out.printf(
					"[ERRO FATAL] O arquivo de legendas contém apenas espaços e/ou delimitadores (\";\"). Abortada a execução.");
			return null;
		}
		return conjlegend;
	}

	static int aferirAceitacaoBigDecParaLeg(BigDecimal resultConvTam, boolean primInvocIteracao) {
		return primInvocIteracao ? resultConvTam.compareTo(TAM_MIN_KB_ARQ_STR)
				: resultConvTam.compareTo(TAM_MAX_KB_ARQ_STR);
	}

	static BufferedImage obterImgAleatoria(BufferedImage[] conjamostraimg, File[] lsarq, boolean revisaoativ,
			Scanner escaneadr) {
		int aleatSegur;
		for (;;) {
			aleatSegur = obterNumAleatSegur(conjamostraimg.length);
			if (revisaoativ) {
				System.out.print("A imagem aleatória selecionada está no caminho "
						.concat(lsarq[aleatSegur].getAbsolutePath())
						.concat(". Você deseja continuar com ela? Digite \"não\" se não quiser, caso contrário \"sim\" ou qualquer outro valor: "));
				if (!escaneadr.hasNextLine())
					return null;
				String decisaorev = escaneadr.nextLine();
				decisaorev = decisaorev.toLowerCase(Locale.ROOT).strip();
				if (!decisaorev.equals("não") && !decisaorev.equals("nao"))
					break;
			} else
				break;
		}
		BufferedImage imgorig = conjamostraimg[aleatSegur];
		BufferedImage imgcopia = new BufferedImage(imgorig.getWidth(), imgorig.getHeight(),
				(conjArtefato.getFormatArqDeImgOperacional()[aleatSegur].equals("JPEG")
						|| conjArtefato.getFormatArqDeImgOperacional()[aleatSegur].equals("BMP"))
								? BufferedImage.TYPE_INT_RGB
								: BufferedImage.TYPE_INT_ARGB);
		Graphics g = imgcopia.createGraphics();
		g.drawImage(imgorig, 0, 0, null);
		g.dispose();
		indImgSelec = (short) aleatSegur;
		return imgcopia;
	}

	static String obterFraseAleatoria(String[] conjlegend, boolean revisaoAtiv, Scanner escaneadr) {
		int indAleatSegur;
		for (;;) {
			indAleatSegur = obterNumAleatSegur(conjlegend.length);
			if (revisaoAtiv) {
				System.out.printf(
						"A frase aleatória selecionada é %s. Você deseja continuar com ela? Digite \"não\" se não quiser, caso contrário \"sim\" ou qualquer outro valor: ",
						conjlegend[indAleatSegur]);
				if (!escaneadr.hasNextLine())
					return null;
				String decisaorev = escaneadr.nextLine();
				decisaorev = decisaorev.toLowerCase(Locale.ROOT).strip();
				if (!decisaorev.equals("não") && !decisaorev.equals("nao"))
					break;
			} else
				break;
		}
		return conjlegend[indAleatSegur];
	}

	static int obterNumAleatSegur(int comprim) {
		return ALEAT_SEGUR.nextInt(comprim);
	}

	static boolean aferirDisponibilidadeFnt(String nomeFamiliaFnt) {
		nomeFamiliaFnt = nomeFamiliaFnt.strip();
		if (nomeFamiliaFnt.length() == 0)
			return false;
		String[] bibFnt = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
		for (String fntIter : bibFnt) {
			if (fntIter.equalsIgnoreCase(nomeFamiliaFnt))
				return true;
		}
		return false;
	}

	static Color procurarFntLocal(String nomeCorFnt) {
		if (nomeCorFnt == null)
			return null;
		try {
			nomeCorFnt = nomeCorFnt.strip().toUpperCase(Locale.ROOT);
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
		Object atrfamfnt = atrTxt != null ? atrTxt.getIterator().getAttribute(TextAttribute.FAMILY)
				: (Object) FNT_PADRAO,
				atrcorfnt = atrTxt != null ? atrTxt.getIterator().getAttribute(TextAttribute.FOREGROUND) : Color.BLACK;
		Font fntSis = atrfamfnt != null ? new Font(atrfamfnt.toString(), Font.BOLD, TAM_FNT_PADRAO)
				: new Font(FNT_PADRAO, Font.BOLD, TAM_FNT_PADRAO);
		if (atrcorfnt == null)
			atrTxt.addAttribute(TextAttribute.FOREGROUND, Color.BLACK);
		Graphics2D grafImg = imgAleat.createGraphics();
		grafImg.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
		FontMetrics inspetorFnt = grafImg.getFontMetrics(fntSis);
		GlyphVector vetGlifo = fntSis.createGlyphVector(inspetorFnt.getFontRenderContext(), frase);
		float tamFntRedimens = (float) manipularTamFnt(vetGlifo.getOutline(0, 0), inspetorFnt, frase, imgAleat, fntSis);
		if (tamFntRedimens != 0) {
			fntSis = fntSis.deriveFont(fntSis.getStyle(), tamFntRedimens);
			inspetorFnt = grafImg.getFontMetrics(fntSis);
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
		System.out.print(!(ImageIO.write(imgMeme, conjArtefato.getFormatArqDeImgOperacional()[indImgSelec], arqAGravar))
				? "\nUm novo meme foi gravado com sucesso.\n"
				: ("\nNão foi possível escrever a imagem no arquivo em "
						.concat(arqAGravar.getAbsolutePath().concat(".\n"))));
	}

	static double manipularTamFnt(Shape contorno, BufferedImage imgamostra, Font fntsis) {
		return manipularTamFnt(contorno, null, null, imgamostra, fntsis);
	}

	static double manipularTamFnt(Shape contorno, FontMetrics inspetorfnt, String frase, BufferedImage imgamostra,
			Font fntsis) {
		double largtxtnormal = contorno.getBounds2D().getWidth(), alturatxtnormal = contorno.getBounds2D().getHeight();
		if (inspetorfnt != null && frase != null) {
			largtxtnormal = Math.max(largtxtnormal, inspetorfnt.stringWidth(frase));
			alturatxtnormal = Math.max(alturatxtnormal, inspetorfnt.getAscent() + inspetorfnt.getDescent());
		}
		int largimg = imgamostra.getWidth();
		int alturaimg = imgamostra.getHeight();
		if (largtxtnormal <= 0 || alturatxtnormal <= 0) {
			return 0;
		}
		boolean margemconfortavel = largimg > largtxtnormal * FATOR_MARG && alturaimg > alturatxtnormal * FATOR_MARG;
		if (margemconfortavel)
			return 0;
		else {
			double tamfntreflarg = (fntsis.getSize2D() * largimg) / (largtxtnormal * FATOR_MARG),
					tamfntrefaltura = (fntsis.getSize2D() * alturaimg) / (alturatxtnormal * FATOR_MARG);
			return (tamfntreflarg < tamfntrefaltura) ? tamfntreflarg : tamfntrefaltura;
		}
	}

	static int calcPosicHorizonLegend(int largimg, int largtxt) {
		return new BigDecimal(largimg).subtract(new BigDecimal(largtxt)).divide(BigDecimal.TWO, RoundingMode.HALF_UP)
				.intValue();
	}

	static String resgatarStringDeArrComPontuacao(String[] conjlegend) {
		if (conjlegend == null || conjlegend.length == 0)
			return "NENHUMA";
		int iMax = conjlegend.length;
		StringBuilder constrstr = new StringBuilder();
		for (int i = 0; i < iMax; i++) {
			constrstr.append(String.valueOf(conjlegend[i]));
			constrstr.append(i == (iMax - 1) ? "." : "; ");
		}
		return constrstr.toString();
	}
}