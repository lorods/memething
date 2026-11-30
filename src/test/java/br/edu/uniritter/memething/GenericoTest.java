package br.edu.uniritter.memething;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.font.TextAttribute;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.text.AttributedString;
import java.util.Scanner;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class GenericoTest {

	private static final int COMPRIM_MIN_ARG_PADRAO = 4;
	private static final int COMPRIM_MAX_ARG_PADRAO = 7;
	private static final double FATOR_MARGEM_REGRA = 1.05;
	private static final byte RETORNO_OPCAO_FONTE = 1;
	private static final byte SINAL_ENCERRAMENTO_ESPERADO = -1;
	private static final byte SINAL_OPCAO_INVALIDA_ESPERADO = -2;

	@ParameterizedTest
	@CsvSource({ "3, false, false", "4, false, true", "5, false, false", "6, false, true", "7, false, false",
			"8, false, false", "3, true, false", "4, true, false", "5, true, true", "6, true, false", "7, true, true",
			"8, true, false" })
	@DisplayName("R3: aferirIntervaloComprimento valida todos os limites inferiores, superiores e paridade")
	void aferirIntervaloComprimentoDeveValidarLimitesComESemRevisao(int comprimReal, boolean temRevisao,
			boolean deveAceitar) {
		// Arrange & Act
		String razaoErro = Main.aferirIntervaloComprimento(COMPRIM_MIN_ARG_PADRAO, COMPRIM_MAX_ARG_PADRAO, comprimReal,
				temRevisao);

		// Assert
		assertEquals(deveAceitar, razaoErro == null);
	}

	@ParameterizedTest
	@CsvSource({ "0, 0", "1, 1", "499, 499", "500, 500", "501, 500", "5000, 500" })
	@DisplayName("R4: obterTotalCarregavelArq respeita exatamente a fronteira máxima de 500 imagens")
	void obterTotalCarregavelArqDeveRespeitarTetoDe500(int entrada, short esperado) {
		// Arrange & Act
		short resultado = Main.obterTotalCarregavelArq(entrada);

		// Assert
		assertEquals(esperado, resultado);
	}

	@ParameterizedTest
	@CsvSource({ "0, 0", "2, 0.002", "8, 0.008", "32000, 32", "5000000, 5000" })
	@DisplayName("Conversão: converterValBParaKB divide bytes por 1000 com precisão BigDecimal exata")
	void converterValBParaKBDeveConverterComExatidaoDecimal(long bytes, String kbEsperado) {
		// Arrange
		BigDecimal esperado = new BigDecimal(kbEsperado);

		// Act
		BigDecimal obtido = Main.converterValBParaKB(bytes);

		// Assert
		assertEquals(0, esperado.compareTo(obtido));
	}

	@ParameterizedTest
	@CsvSource({ "0.007, true, -1", "0.008, true, 0", "0.009, true, 1", "4999.999, false, -1", "5000, false, 0",
			"5000.001, false, 1" })
	@DisplayName("R2: aferirAceitacaoBigDecParaImg avalia fronteiras exatas de 0.008 KB e 5000 KB")
	void aferirAceitacaoBigDecParaImgDeveAvaliarFronteiras(String valorKB, boolean primInvoc, int sinalEsperado) {
		// Arrange
		BigDecimal entrada = new BigDecimal(valorKB);

		// Act
		int resultado = Main.aferirAceitacaoBigDecParaImg(entrada, primInvoc);

		// Assert
		assertEquals(sinalEsperado, resultado);
	}

	@ParameterizedTest
	@CsvSource({ "0.001, true, -1", "0.002, true, 0", "0.003, true, 1", "31.999, false, -1", "32, false, 0",
			"32.001, false, 1" })
	@DisplayName("R1: aferirAceitacaoBigDecParaLeg avalia fronteiras exatas de 0.002 KB e 32 KB")
	void aferirAceitacaoBigDecParaLegDeveAvaliarFronteiras(String valorKB, boolean primInvoc, int sinalEsperado) {
		// Arrange
		BigDecimal entrada = new BigDecimal(valorKB);

		// Act
		int resultado = Main.aferirAceitacaoBigDecParaLeg(entrada, primInvoc);

		// Assert
		assertEquals(sinalEsperado, resultado);
	}

	@Test
	@DisplayName("R5: manipularTamFnt mantém fonte com folga > 5%, reduz na fronteira <= 5% e trata contorno zero")
	void manipularTamFntDeveManterOuReduzirProporcionalmenteComMargemDe5PorCento() {
		// Arrange
		BufferedImage img500x200 = new BufferedImage(500, 200, BufferedImage.TYPE_INT_RGB);
		Font fnt100 = new Font("SansSerif", Font.BOLD, 100);
		Shape contornoConfortavel = new Rectangle(0, 0, 400, 100); // 400 * 1.05 = 420 < 500
		Shape contornoNaZonaDeMargem = new Rectangle(0, 0, 490, 100); // 490 * 1.05 = 514.5 >= 500
		Shape contornoVazio = new Rectangle2D.Double(0, 0, 0, 0);

		// Act
		double tamSemAjuste = Main.manipularTamFnt(contornoConfortavel, img500x200, fnt100);
		double tamReduzido = Main.manipularTamFnt(contornoNaZonaDeMargem, img500x200, fnt100);
		double tamContornoVazio = Main.manipularTamFnt(contornoVazio, img500x200, fnt100);

		// Assert
		assertEquals(0.0, tamSemAjuste);
		assertTrue(tamReduzido > 0.0 && tamReduzido < 100.0);
		assertEquals((100.0 * 500.0) / (490.0 * FATOR_MARGEM_REGRA), tamReduzido, 1e-6);
		assertEquals(0.0, tamContornoVazio);
	}

	@Test
	@DisplayName("R5: sobrecarga completa de manipularTamFnt considera stringWidth e ascent+descent de FontMetrics")
	void manipularTamFntComFontMetricsDeveReduzirEmImagemBaixa() {
		// Arrange
		BufferedImage bannerBaixo = new BufferedImage(800, 50, BufferedImage.TYPE_INT_RGB);
		Font fnt100 = new Font("SansSerif", Font.BOLD, 100);
		Graphics2D g = bannerBaixo.createGraphics();
		FontMetrics metricas = g.getFontMetrics(fnt100);
		Shape contornoBaixo = new Rectangle(0, 0, 40, 10); // tinta pequena ("..."), mas ascent+descent > 50 px

		// Act
		double novoTamanho = Main.manipularTamFnt(contornoBaixo, metricas, "...", bannerBaixo, fnt100);
		g.dispose();

		// Assert
		assertTrue(novoTamanho > 0.0 && novoTamanho < 100.0);
	}

	@ParameterizedTest
	@CsvSource({ "500, 200, 150", "500, 101, 200", "100, 140, -20" })
	@DisplayName("Posicionamento: calcPosicHorizonLegend centraliza com arredondamento HALF_UP")
	void calcPosicHorizonLegendDeveCentralizarCorretamente(int largImg, int largTxt, int posXEsperada) {
		// Arrange & Act
		int obtido = Main.calcPosicHorizonLegend(largImg, largTxt);

		// Assert
		assertEquals(posXEsperada, obtido);
	}

	@Test
	@DisplayName("Tipografia do sistema: procurarFntLocal encontra família lógica ignorando caixa/espaços e recusa inválidas")
	void procurarFntLocalDeveValidarFontesDoSistema() {
		// Arrange & Act
		String fntValida = Main.procurarFntLocal("  sansserif  ");
		String fntNula = Main.procurarFntLocal(null);
		String fntVazia = Main.procurarFntLocal("   ");
		String fntInexistente = Main.procurarFntLocal("FonteInexistenteXYZ_999");

		// Assert
		assertNotNull(fntValida);
		assertEquals("SansSerif", fntValida);
		assertNull(fntNula);
		assertNull(fntVazia);
		assertNull(fntInexistente);
	}

	@Test
	@DisplayName("Renderização básica: desenharStringEmImg protege entradas nulas/vazias e desenha sem AttributedString")
	void desenharStringEmImgDeveProtegerGuardasEDesenharTextoSimples() {
		// Arrange
		BufferedImage img = new BufferedImage(400, 150, BufferedImage.TYPE_INT_ARGB);

		// Act
		Graphics gImgNula = Main.desenharStringEmImg(null, "Frase", "top", null);
		Graphics gFraseNula = Main.desenharStringEmImg(img, null, "top", null);
		Graphics gFraseVazia = Main.desenharStringEmImg(img, "", "bottom", null);
		Graphics gValido = Main.desenharStringEmImg(img, "Frase muito longa para testar ajuste automatico na largura",
				"bottom", null);
		if (gValido != null) {
			gValido.dispose();
		}

		// Assert
		assertNull(gImgNula);
		assertNull(gFraseNula);
		assertNull(gFraseVazia);
		assertNotNull(gValido);
	}

	@Test
	@DisplayName("Menu: encaminharOpcaoMenu rejeita letras e números fora de 1-4 sem quebrar, aceita Opção 2 e encerra na 4")
	void encaminharOpcaoMenuDeveValidarEntradaNoLacoERotearOpcoes() throws IOException, IllegalAccessException {
		// Arrange
		AttributedString txtComAtr = new AttributedString("-");

		// Act
		byte retInvalida = Main.encaminharOpcaoMenu(new Scanner("texto_invalido\n9\n"), txtComAtr);
		byte retOpcao2 = Main.encaminharOpcaoMenu(new Scanner("2\n  serif \n"), txtComAtr);
		byte retEncerrar = Main.encaminharOpcaoMenu(new Scanner("4\n"), txtComAtr);
		byte retEof = Main.encaminharOpcaoMenu(new Scanner(""), txtComAtr);

		// Assert
		assertEquals(SINAL_OPCAO_INVALIDA_ESPERADO, retInvalida);
		assertEquals(RETORNO_OPCAO_FONTE, retOpcao2);
		assertEquals("Serif", txtComAtr.getIterator().getAttribute(TextAttribute.FAMILY));
		assertEquals(SINAL_ENCERRAMENTO_ESPERADO, retEncerrar);
		assertEquals(SINAL_ENCERRAMENTO_ESPERADO, retEof);
	}

	@Test
	@DisplayName("Ponto de entrada: Main.main exibe ajuda com --help e aborta antes de instanciar artefatos se args < 4")
	void mainDeveExibirAjudaOuErroDeComprimentoSemTocarEmArtefatos()
			throws NoSuchFieldException, IllegalAccessException, IOException {
		// Arrange
		ByteArrayOutputStream bufferAjuda = new ByteArrayOutputStream();
		ByteArrayOutputStream bufferErro = new ByteArrayOutputStream();
		PrintStream saidaOriginal = System.out;

		// Act
		try {
			System.setOut(new PrintStream(bufferAjuda, true, StandardCharsets.UTF_8));
			Main.main(new String[] { "--help" });
			System.setOut(new PrintStream(bufferErro, true, StandardCharsets.UTF_8));
			Main.main(new String[] { "--imgdir" });
		} finally {
			System.setOut(saidaOriginal);
		}
		String saidaAjuda = bufferAjuda.toString(StandardCharsets.UTF_8);
		String saidaErro = bufferErro.toString(StandardCharsets.UTF_8);

		// Assert
		assertTrue(saidaAjuda.contains("===Ajuda do programa==="));
		assertTrue(saidaErro.contains("[ERRO FATAL]"));
	}

	@Test
	@DisplayName("Utilitários: resgatarStringDeArrComPontuacao, preencherOuConcatVet e obterNumAleatSegur")
	void utilitariosGeraisDevemFormatarConcatenarESortearDentroDosLimites() {
		// Arrange
		File[] vetVazio = new File[0];
		File arqA = new File("a.png");
		File arqB = new File("b.png");

		// Act
		String strNula = Main.resgatarStringDeArrComPontuacao(null);
		String strVazia = Main.resgatarStringDeArrComPontuacao(new String[0]);
		String strUnica = Main.resgatarStringDeArrComPontuacao(new String[] { "Unica" });
		String strMultipla = Main.resgatarStringDeArrComPontuacao(new String[] { "A", "B", "C" });
		File[] vetUm = Main.preencherOuConcatVet(vetVazio, arqA, 0);
		File[] vetDois = Main.preencherOuConcatVet(vetUm, arqB, 1);
		int sorteio = Main.obterNumAleatSegur(5);

		// Assert
		assertEquals("NENHUMA", strNula);
		assertEquals("NENHUMA", strVazia);
		assertEquals("Unica.", strUnica);
		assertEquals("A; B; C.", strMultipla);
		assertEquals(2, vetDois.length);
		assertEquals(arqA, vetDois[0]);
		assertEquals(arqB, vetDois[1]);
		assertTrue(sorteio >= 0 && sorteio < 5);
	}
}
