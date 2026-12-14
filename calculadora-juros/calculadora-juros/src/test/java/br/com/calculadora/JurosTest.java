package br.com.calculadora;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import br.com.calculadora.Juros.Linha;
import br.com.calculadora.Juros.Unidade;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.Test;

class JurosTest {

    private static Linha fim(String c, String i, Unidade ut, int prazo, Unidade up) {
        List<Linha> l = Juros.evolucao(new BigDecimal(c), new BigDecimal(i), ut, prazo, up);
        return l.get(l.size() - 1);
    }

    @Test
    void simplesECompostoMensal() {
        Linha l = fim("1000", "2", Unidade.MES, 12, Unidade.MES);
        assertEquals(new BigDecimal("1240.00"), l.montanteSimples());
        assertEquals(new BigDecimal("1268.24"), l.montanteComposto());
    }

    @Test
    void taxaAnualComPrazoEmMeses() {
        Linha l = fim("1000", "12", Unidade.ANO, 6, Unidade.MES);
        assertEquals(new BigDecimal("1060.00"), l.montanteSimples());
        assertEquals(new BigDecimal("1058.30"), l.montanteComposto());
    }

    @Test
    void taxaMensalComPrazoEmAnos() {
        Linha l = fim("1000", "1", Unidade.MES, 1, Unidade.ANO);
        assertEquals(new BigDecimal("1120.00"), l.montanteSimples());
        assertEquals(new BigDecimal("1126.83"), l.montanteComposto());
    }

    @Test
    void leituraNoPadraoBrasileiro() {
        assertEquals(new BigDecimal("1500"), Entrada.dinheiro("1.500"));
        assertEquals(new BigDecimal("1500.75"), Entrada.dinheiro("R$ 1.500,75"));
        assertEquals(new BigDecimal("1.125"), Entrada.taxa("1.125"));
    }

    @Test
    void entradasInvalidas() {
        assertThrows(IllegalArgumentException.class, () -> Entrada.dinheiro("abc"));
        assertThrows(IllegalArgumentException.class, () -> Entrada.prazo("1,5"));
        assertThrows(IllegalArgumentException.class, () -> fim("0", "1", Unidade.MES, 1, Unidade.MES));
        assertThrows(IllegalArgumentException.class, () -> fim("1000", "1000", Unidade.MES, 1200, Unidade.MES));
    }
}
