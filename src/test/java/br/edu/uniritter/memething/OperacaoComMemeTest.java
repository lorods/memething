package br.edu.uniritter.memething;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Scanner;
import java.util.UUID;
import java.util.stream.Stream;

import javax.imageio.ImageIO;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class OperacaoComMemeTest {

	private static final Path RAIZ_FIXTURES = Path.of("target", "test-fixtures");
	private static final int LIMITE_MAX_BYTES_LEGENDA = 32000;
	private static final int TOTAL_IMAGENS_ACIMA_DO_LIMITE = 502;
	private static Path pastaTemp;

	@BeforeEach
	void prepararDiretorioTemporarioNoWorkspace() throws IOException {
		pastaTemp = RAIZ_FIXTURES.resolve(UUID.randomUUID().toString());
		Files.createDirectories(pastaTemp);
	}

	@AfterEach
	void limparDiretorioTemporarioNoWorkspace() throws IOException {
		if (pastaTemp != null && Files.exists(pastaTemp)) {
			try (Stream<Path> caminhos = Files.walk(pastaTemp)) {
				caminhos.sorted(Comparator.reverseOrder()).forEach(caminho -> {
					try {
						Files.deleteIfExists(caminho);
					} catch (IOException ignorada) {
					}
				});
			}
		}
	}

	private static byte[] gerarBytesImagemEmMemoria(String formato, int largura, int altura, int tipoImg)
			throws IOException {
		BufferedImage img = new BufferedImage(largura, altura, tipoImg);
		Graphics2D g = img.createGraphics();
		g.setColor(Color.WHITE);
		g.fillRect(0, 0, largura, altura);
		g.dispose();
		ByteArrayOutputStream saida = new ByteArrayOutputStream();
		ImageIO.write(img, formato, saida);
		return saida.toByteArray();
	}

	@Test
	@DisplayName("R1: validarArqFrase recusa nulo, arquivo inexistente, 1 byte, sem ';' ou apenas espaços/BOM")
	void validarArqFraseDeveRecusarEntradasInvalidasEAbaixoDoMinimo() throws IOException {
		// Arrange
		Path arqUmByte = pastaTemp.resolve("um_byte.csv");
		Files.write(arqUmByte, new byte[] { 'a' });

		Path arqSemDelimit = pastaTemp.resolve("sem_delimit.csv");
		Files.writeString(arqSemDelimit, "Frase sem ponto e virgula", StandardCharsets.UTF_8);

		Path arqApenasBomEEspacos = pastaTemp.resolve("vazio_bom.csv");
		Files.writeString(arqApenasBomEEspacos, "\uFEFF   ; \t ;  ", StandardCharsets.UTF_8);

		// Act
		String[] resNulo = Main.validarArqFrase(null);
		String[] resInexistente = Main.validarArqFrase(pastaTemp.resolve("nao_existe.csv").toString());
		String[] resUmByte = Main.validarArqFrase(arqUmByte.toString());
		String[] resSemDelimit = Main.validarArqFrase(arqSemDelimit.toString());
		String[] resBomEspacos = Main.validarArqFrase(arqApenasBomEEspacos.toString());

		// Assert
		assertNull(resNulo);
		assertNull(resInexistente);
		assertNull(resUmByte);
		assertNull(resSemDelimit);
		assertNull(resBomEspacos);
	}

	@Test
	@DisplayName("R1: validarArqFrase aceita limite mínimo exato (2 B) e remove BOM antes de strip")
	void validarArqFraseDeveAceitarLimiteMinimoERemoverBom() throws IOException {
		// Arrange
		Path arqDoisBytes = pastaTemp.resolve("dois_bytes.csv");
		Files.writeString(arqDoisBytes, "a;", StandardCharsets.UTF_8);

		Path arqComBom = pastaTemp.resolve("com_bom.csv");
		Files.writeString(arqComBom, "\uFEFF   Primeira frase  ;\r\n  Segunda frase ;\n", StandardCharsets.UTF_8);

		// Act
		String[] resMinimo = Main.validarArqFrase(arqDoisBytes.toString());
		String[] resComBom = Main.validarArqFrase(arqComBom.toString());

		// Assert
		assertArrayEquals(new String[] { "a" }, resMinimo);
		assertArrayEquals(new String[] { "Primeira frase", "Segunda frase" }, resComBom);
	}

	@Test
	@DisplayName("R1: validarArqFrase processa 32000 B sem corte e trunca em 32001+ B descartando frase incompleta")
	void validarArqFraseDeveRespeitarFronteiraDe32KB() throws IOException {
		// Arrange
		String prefixo = "Frase inicial valida;";
		int bytesRestantesExatos = LIMITE_MAX_BYTES_LEGENDA - prefixo.length() - 1;
		String segundaFraseExata = "x".repeat(bytesRestantesExatos) + ";";
		Path arqExato32KB = pastaTemp.resolve("exato_32kb.csv");
		Files.writeString(arqExato32KB, prefixo + segundaFraseExata, StandardCharsets.UTF_8);

		Path arqExato32001B = pastaTemp.resolve("acima_32kb.csv");
		Files.writeString(arqExato32001B, prefixo + "x".repeat(LIMITE_MAX_BYTES_LEGENDA - prefixo.length() + 1),
				StandardCharsets.UTF_8);

		// Act
		String[] resExato = Main.validarArqFrase(arqExato32KB.toString());
		String[] resTruncado = Main.validarArqFrase(arqExato32001B.toString());

		// Assert
		assertNotNull(resExato);
		assertEquals(2, resExato.length);
		assertEquals("Frase inicial valida", resExato[0]);

		assertNotNull(resTruncado);
		assertEquals(1, resTruncado.length);
		assertEquals("Frase inicial valida", resTruncado[0]);
	}

	@ParameterizedTest
	@CsvSource({ "7, 0", "8, 1", "5000000, 1", "5000001, 0" })
	@DisplayName("R2: carregarLsArqImagetic filtra exatamente os limites de 8 B e 5000 KB")
	void carregarLsArqImageticDeveRespeitarLimitesDeTamanho(int tamanhoBytes, int qtdEsperada) throws IOException {
		// Arrange
		Path subDir = Files.createDirectory(pastaTemp.resolve("subpasta_ignorada"));
		Files.write(subDir.resolve("interno.bin"), new byte[100]);
		Path arqTeste = pastaTemp.resolve("candidato.bin");
		Files.write(arqTeste, new byte[tamanhoBytes]);

		// Act
		File[] resultado = Main.carregarLsArqImagetic(pastaTemp.toFile(), false);

		// Assert
		assertNotNull(resultado);
		assertEquals(qtdEsperada, resultado.length);
	}

	@Test
	@DisplayName("R2: obterImgDeArq rejeita nulo, texto comum e imagem corrompida, aceitando imagem íntegra")
	void obterImgDeArqDeveValidarFormatoEIntegridadeDosPixels() throws IOException {
		// Arrange
		Path arqTexto = pastaTemp.resolve("falso.png");
		Files.writeString(arqTexto, "conteudo textual comum com mais de oito bytes", StandardCharsets.UTF_8);

		Path arqPngCorrompido = pastaTemp.resolve("corrompido.png");
		Files.write(arqPngCorrompido,
				new byte[] { (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A, 0x00, 0x01, 0x02, 0x03 });

		Path arqPngValido = pastaTemp.resolve("valido.png");
		Files.write(arqPngValido, gerarBytesImagemEmMemoria("png", 120, 80, BufferedImage.TYPE_INT_ARGB));

		// Act
		BufferedImage resNulo = Main.obterImgDeArq(null);
		BufferedImage resTexto = Main.obterImgDeArq(arqTexto.toFile());
		BufferedImage resCorrompido = Main.obterImgDeArq(arqPngCorrompido.toFile());
		BufferedImage resValido = Main.obterImgDeArq(arqPngValido.toFile());

		// Assert
		assertNull(resNulo);
		assertNull(resTexto);
		assertNull(resCorrompido);
		assertNotNull(resValido);
		assertEquals(120, resValido.getWidth());
		assertEquals(80, resValido.getHeight());
	}

	@Test
	@DisplayName("Matriz: manipularLsProp acumula linhas N x 3 com tamanho em KB, largura e altura")
	void manipularLsPropDevePreencherMatrizComTresColunasPorImagem() throws IOException {
		// Arrange
		File arq1 = pastaTemp.resolve("img1.png").toFile();
		File arq2 = pastaTemp.resolve("img2.jpg").toFile();
		BufferedImage img1 = new BufferedImage(320, 240, BufferedImage.TYPE_INT_ARGB);
		BufferedImage img2 = new BufferedImage(640, 480, BufferedImage.TYPE_INT_RGB);
		BigDecimal[][] matriz = new BigDecimal[0][0];

		// Act
		matriz = Main.manipularLsProp(arq1, matriz, img1, new BigDecimal("12.345"));
		matriz = Main.manipularLsProp(arq2, matriz, img2, new BigDecimal("98.700"));

		// Assert
		assertEquals(2, matriz.length);
		assertEquals(new BigDecimal("12.345"), matriz[0][0]);
		assertEquals(BigDecimal.valueOf(320), matriz[0][1]);
		assertEquals(BigDecimal.valueOf(240), matriz[0][2]);
		assertEquals(new BigDecimal("98.700"), matriz[1][0]);
		assertEquals(BigDecimal.valueOf(640), matriz[1][1]);
		assertEquals(BigDecimal.valueOf(480), matriz[1][2]);
	}

	@Test
	@DisplayName("R3/R4: manipularComposicaoArg sincroniza vetores paralelos ignorando não-imagens e valida paridade")
	void manipularComposicaoArgDeveSincronizarVetoresERejeitarArgumentosInvalidos() throws IOException {
		// Arrange
		Path dirImgs = Files.createDirectory(pastaTemp.resolve("imgs"));
		Files.writeString(dirImgs.resolve("01_ignorar.txt"), "arquivo texto entre 8B e 5000KB", StandardCharsets.UTF_8);
		Path imgJpg = dirImgs.resolve("02_foto.jpg");
		Files.write(imgJpg, gerarBytesImagemEmMemoria("jpg", 200, 100, BufferedImage.TYPE_INT_RGB));

		Path arqLegendas = pastaTemp.resolve("legendas.csv");
		Files.writeString(arqLegendas, "Legenda unica;", StandardCharsets.UTF_8);

		String[] argsValidosComEdgeEReview = new String[] { "--imgdir", dirImgs.toString(), "--captionls",
				arqLegendas.toString(), "--edge", "bottom", "--reviewtime" };
		String[] argsImparesAposReviewDuplicado = new String[] { "--imgdir", dirImgs.toString(), "--captionls",
				arqLegendas.toString(), "--reviewtime", "--reviewtime", "--edge" };

		// Act
		boolean resNulo = Main.manipularComposicaoArg(null, 0);
		boolean resImpar = Main.manipularComposicaoArg(argsImparesAposReviewDuplicado,
				argsImparesAposReviewDuplicado.length);
		boolean resValido = Main.manipularComposicaoArg(argsValidosComEdgeEReview, argsValidosComEdgeEReview.length);
		BufferedImage copiaGerada = Main.obterImgAleatoria(new File[] { imgJpg.toFile() }, false, new Scanner(""));

		// Assert
		assertFalse(resNulo);
		assertFalse(resImpar);
		assertTrue(resValido);
		assertNotNull(copiaGerada);
		assertEquals(BufferedImage.TYPE_INT_RGB, copiaGerada.getType());
	}

	@Test
	@DisplayName("R4: manipularComposicaoArg limita carga em 500 imagens válidas mesmo com textos antes")
	void manipularComposicaoArgDeveLimitarEm500ImagensValidas() throws IOException {
		// Arrange
		Path dirLotado = Files.createDirectory(pastaTemp.resolve("lotado"));
		byte[] miniaturaPng = gerarBytesImagemEmMemoria("png", 2, 2, BufferedImage.TYPE_INT_ARGB);
		Files.writeString(dirLotado.resolve("000_texto.txt"), "texto ignorado antes das imagens",
				StandardCharsets.UTF_8);
		for (int i = 1; i <= TOTAL_IMAGENS_ACIMA_DO_LIMITE; i++) {
			Files.write(dirLotado.resolve(String.format("img_%03d.png", i)), miniaturaPng);
		}
		Path arqLegendas = pastaTemp.resolve("frases.csv");
		Files.writeString(arqLegendas, "Frase teste;", StandardCharsets.UTF_8);
		String[] args = new String[] { "--imgdir", dirLotado.toString(), "--captionls", arqLegendas.toString() };

		ByteArrayOutputStream bufferSaida = new ByteArrayOutputStream();
		PrintStream saidaOriginal = System.out;

		// Act
		boolean carregou;
		try {
			System.setOut(new PrintStream(bufferSaida, true, StandardCharsets.UTF_8));
			carregou = Main.manipularComposicaoArg(args, args.length);
		} finally {
			System.setOut(saidaOriginal);
		}
		String textoConsole = bufferSaida.toString(StandardCharsets.UTF_8);

		// Assert
		assertTrue(carregou);
		assertTrue(textoConsole.contains("Capacidade de imagens carregáveis atingida (500)"));
	}

	@Test
	@DisplayName("Revisão interativa: obterFraseAleatoria e obterImgAleatoria rejeitam 'não'/'nao' e cancelam em EOF")
	void sorteioComModoRevisaoDeveTratarRejeicaoConfirmacaoEEof() throws IOException {
		// Arrange
		Path dirImgs = Files.createDirectory(pastaTemp.resolve("rev"));
		Path arqPng = dirImgs.resolve("amostra.png");
		Files.write(arqPng, gerarBytesImagemEmMemoria("png", 60, 40, BufferedImage.TYPE_INT_ARGB));
		Path arqLeg = pastaTemp.resolve("leg.csv");
		Files.writeString(arqLeg, "Unica frase;", StandardCharsets.UTF_8);
		Main.manipularComposicaoArg(
				new String[] { "--imgdir", dirImgs.toString(), "--captionls", arqLeg.toString() }, 4);

		Scanner scannerRejeitaDepoisAceitaImg = new Scanner("não\n  NAO \nsim\n");
		Scanner scannerEofImg = new Scanner("");
		Scanner scannerRejeitaDepoisAceitaFrase = new Scanner("não\nnao\nok\n");
		Scanner scannerEofFrase = new Scanner("");

		// Act
		BufferedImage imgConfirmada = Main.obterImgAleatoria(new File[] { arqPng.toFile() }, true,
				scannerRejeitaDepoisAceitaImg);
		BufferedImage imgCancelada = Main.obterImgAleatoria(new File[] { arqPng.toFile() }, true, scannerEofImg);
		String fraseConfirmada = Main.obterFraseAleatoria(new String[] { "Unica frase" }, true,
				scannerRejeitaDepoisAceitaFrase);
		String fraseCancelada = Main.obterFraseAleatoria(new String[] { "Unica frase" }, true, scannerEofFrase);

		// Assert
		assertNotNull(imgConfirmada);
		assertEquals(BufferedImage.TYPE_INT_ARGB, imgConfirmada.getType());
		assertNull(imgCancelada);
		assertEquals("Unica frase", fraseConfirmada);
		assertNull(fraseCancelada);
	}

	@Test
	@DisplayName("Encapsulamento: OperacaoComMeme preserva vetores paralelos e flags em todos os construtores")
	void operacaoComMemeDeveManterCoerenciaDosDadosTransitados() {
		// Arrange
		String[] legendas = new String[] { "Frase 1", "Frase 2" };
		File[] arquivos = new File[] { pastaTemp.resolve("a.png").toFile() };
		String[] formatos = new String[] { "png" };
		BigDecimal[] tamanhos = new BigDecimal[] { new BigDecimal("1.500") };

		Main.OperacaoComMeme opVazia = new Main.OperacaoComMeme();
		Main.OperacaoComMeme opPorLegendas = new Main.OperacaoComMeme(legendas);
		Main.OperacaoComMeme opPorRevisao = new Main.OperacaoComMeme(false);
		Main.OperacaoComMeme opCompleta = new Main.OperacaoComMeme(legendas, "bottom", true);

		// Act
		opVazia.setConjLegend(legendas);
		opVazia.setLadoEdicaoVert("top");
		opVazia.setRevisaoAtiv(true);
		opCompleta.setLsArq(arquivos);
		opCompleta.setFormatArqDeImgOperacional(formatos);
		opCompleta.setTamArqKB(tamanhos);

		// Assert
		assertArrayEquals(legendas, opVazia.getConjLegend());
		assertEquals("top", opVazia.getLadoEdicaoVert());
		assertTrue(opVazia.temRevisaoAtiv());
		assertArrayEquals(legendas, opPorLegendas.getConjLegend());
		assertFalse(opPorRevisao.temRevisaoAtiv());

		assertArrayEquals(legendas, opCompleta.getConjLegend());
		assertEquals("bottom", opCompleta.getLadoEdicaoVert());
		assertTrue(opCompleta.temRevisaoAtiv());
		assertArrayEquals(arquivos, opCompleta.getLsArq());
		assertArrayEquals(formatos, opCompleta.getFormatArqDeImgOperacional());
		assertArrayEquals(tamanhos, opCompleta.getTamArqKB());
	}
}
