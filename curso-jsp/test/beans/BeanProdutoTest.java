package beans;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

import org.junit.Test;

public class BeanProdutoTest {
    @Test
    public void comparaTodosOsCamposComNullESemNull() {
        BeanProduto primeiro = new BeanProduto();
        BeanProduto segundo = new BeanProduto();
        assertEquals(primeiro, segundo);
        assertEquals(primeiro.hashCode(), segundo.hashCode());

        primeiro.setCategoria("A");
        assertNotEquals(primeiro, segundo);
        segundo.setCategoria("A");
        assertEquals(primeiro, segundo);
    }

    @Test
    public void conservaSemanticaDeNaNEZeroComSinal() {
        BeanProduto primeiro = new BeanProduto();
        BeanProduto segundo = new BeanProduto();
        primeiro.setPreco(Double.NaN);
        segundo.setPreco(Double.NaN);
        assertEquals(primeiro, segundo);
        assertEquals(primeiro.hashCode(), segundo.hashCode());

        primeiro.setQuantidade(-0.0);
        assertNotEquals(primeiro, segundo);
    }
}
