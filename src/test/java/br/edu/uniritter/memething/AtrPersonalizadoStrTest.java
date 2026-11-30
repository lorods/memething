package br.edu.uniritter.memething;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.font.TextAttribute;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.text.AttributedCharacterIterator.Attribute;
import java.text.AttributedString;
import java.util.Map;
import java.util.Scanner;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class AtrPersonalizadoStrTest {

	private static final byte RETORNO_OPCAO_COR_DEFINIDA = 2;
	private static final byte SINAL_ABORTO_EOF = -1;
	private static final int LARGURA_IMG_TESTE = 300;
	private static final int ALTURA_IMG_TESTE = 120;
	private static final int LIMIAR_MIN_CANAL_VERMELHO = 200;
	private static final int LIMIAR_MAX_OUTROS_CANAIS = 80;

	@ParameterizedTest
	@CsvSource({ "'  red  ', RED", "'  light   gray  ', LIGHT_GRAY", "'dark\tgray', DARK_GRAY", "'cyan', CYAN" })
	@DisplayName("Normalização: obterNomeCorFntNorm remove bordas e converte espaços internos para '_'")
	void obterNomeCorFntNormDeveNormalizarEspacosECaixaAlta(String entradaBruta, String esperado) {
		// Arrange & Act
		String resultado = Main.obterNomeCorFntNorm(entradaBruta);

		// Assert
		assertEquals(esperado, resultado);
	}

	@Test
	@DisplayName("Reflexão de cor: procurarCorFntLocal resolve cores válidas tanto pré-normalizadas quanto avulsas")
	void procurarCorFntLocalDeveResolverCoresValidasDeColor() {
		// Arrange & Act
		Color corPreNormalizada = Main.procurarCorFntLocal("RED", false);
		Color corAvulsaComEspacos = Main.procurarCorFntLocal("  light   gray ", true);
		Color corEscuraAvulsa = Main.procurarCorFntLocal("dark gray", true);

		// Assert
		assertEquals(Color.RED, corPreNormalizada);
		assertEquals(Color.LIGHT_GRAY, corAvulsaComEspacos);
		assertEquals(Color.DARK_GRAY, corEscuraAvulsa);
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "   ", "cor_inexistente", "vermelho", "OPAQUE", "BITMASK", "TRANSLUCENT" })
	@DisplayName("Segurança de tipo: procurarCorFntLocal rejeita vazios, cores inválidas e constantes int de Transparency")
	void procurarCorFntLocalDeveRetornarNuloParaEntradasInvalidasOuNaoColor(String entradaInvalida) {
		// Arrange & Act
		Color resultadoAvulso = Main.procurarCorFntLocal(entradaInvalida, true);
		Color resultadoNulo = Main.procurarCorFntLocal(null, true);

		// Assert
		assertNull(resultadoAvulso);
		assertNull(resultadoNulo);
	}

	@Test
	@DisplayName("Menu Opção 3: definir cor válida registra AtrPersonalizadoStr e FOREGROUND no AttributedString")
	void encaminharOpcaoMenuOpcao3DeveGravarAtributoPersonalizadoECor() throws IOException, IllegalAccessException {
		// Arrange
		AttributedString txtComAtr = new AttributedString("-");
		Scanner scanner = new Scanner("3\n  light   gray  \n");

		// Act
		byte codigoRetorno = Main.encaminharOpcaoMenu(scanner, txtComAtr);
		Map<Attribute, Object> atributos = txtComAtr.getIterator().getAttributes();
		Object valorAtrPersonalizado = null;
		for (Map.Entry<Attribute, Object> entrada : atributos.entrySet()) {
			if (entrada.getKey() instanceof Main.AtrPersonalizadoStr) {
				valorAtrPersonalizado = entrada.getValue();
			}
		}

		// Assert
		assertEquals(RETORNO_OPCAO_COR_DEFINIDA, codigoRetorno);
		assertEquals(Color.LIGHT_GRAY, atributos.get(TextAttribute.FOREGROUND));
		assertEquals("LIGHT_GRAY", valorAtrPersonalizado);
	}

	@Test
	@DisplayName("Menu Opção 3: cor inválida mantém atributos anteriores intactos e EOF encerra com segurança")
	void encaminharOpcaoMenuOpcao3DevePreservarCorAnteriorEmEntradaInvalidaETratarEof()
			throws IOException, IllegalAccessException {
		// Arrange
		AttributedString txtComAtr = new AttributedString("-");
		Main.encaminharOpcaoMenu(new Scanner("3\nyellow\n"), txtComAtr);

		// Act
		Main.encaminharOpcaoMenu(new Scanner("3\nvermelho_invalido\n"), txtComAtr);
		byte retornoEof = Main.encaminharOpcaoMenu(new Scanner("3\n"), txtComAtr);
		Map<Attribute, Object> atributos = txtComAtr.getIterator().getAttributes();

		// Assert
		assertEquals(Color.YELLOW, atributos.get(TextAttribute.FOREGROUND));
		assertEquals(SINAL_ABORTO_EOF, retornoEof);
	}

	@Test
	@DisplayName("Renderização com AttributedString: desenharStringEmImg aplica cor customizada e fallback Color.BLACK")
	void desenharStringEmImgDeveRenderizarComAtrPersonalizadoEFallbackDeCor() {
		// Arrange
		BufferedImage imgBranca = new BufferedImage(LARGURA_IMG_TESTE, ALTURA_IMG_TESTE, BufferedImage.TYPE_INT_RGB);
		Graphics gFundo = imgBranca.createGraphics();
		gFundo.setColor(Color.WHITE);
		gFundo.fillRect(0, 0, LARGURA_IMG_TESTE, ALTURA_IMG_TESTE);
		gFundo.dispose();

		String frase = "TESTE";
		Main.AtrPersonalizadoStr chaveCorCustom = new Main.AtrPersonalizadoStr("cor_fnt");
		AttributedString atrComVermelho = new AttributedString(frase);
		atrComVermelho.addAttribute(chaveCorCustom, "RED");
		atrComVermelho.addAttribute(TextAttribute.FOREGROUND, Color.RED);

		AttributedString atrApenasFonte = new AttributedString(frase);
		atrApenasFonte.addAttribute(TextAttribute.FAMILY, "SansSerif");

		// Act
		Graphics ctxVermelho = Main.desenharStringEmImg(imgBranca, frase, "top", atrComVermelho);
		ctxVermelho.dispose();

		BufferedImage imgFallback = new BufferedImage(LARGURA_IMG_TESTE, ALTURA_IMG_TESTE, BufferedImage.TYPE_INT_RGB);
		Graphics ctxFallback = Main.desenharStringEmImg(imgFallback, frase, "bottom", atrApenasFonte);
		ctxFallback.dispose();

		boolean encontrouPixelVermelho = false;
		for (int y = 0; y < imgBranca.getHeight() && !encontrouPixelVermelho; y++) {
			for (int x = 0; x < imgBranca.getWidth(); x++) {
				Color c = new Color(imgBranca.getRGB(x, y));
				if (c.getRed() > LIMIAR_MIN_CANAL_VERMELHO && c.getGreen() < LIMIAR_MAX_OUTROS_CANAIS
						&& c.getBlue() < LIMIAR_MAX_OUTROS_CANAIS) {
					encontrouPixelVermelho = true;
					break;
				}
			}
		}

		// Assert
		assertTrue(encontrouPixelVermelho);
		assertEquals(Color.BLACK, atrApenasFonte.getIterator().getAttribute(TextAttribute.FOREGROUND));
		assertNotNull(atrApenasFonte.getIterator().getAttribute(TextAttribute.FONT));
	}
}
