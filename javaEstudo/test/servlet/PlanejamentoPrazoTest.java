package servlet;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertThrows;

import java.time.format.DateTimeParseException;
import org.junit.Test;

public class PlanejamentoPrazoTest {
    @Test
    public void mantemOMesmoDiaAteOitoHoras() {
        assertEquals(new PlanejamentoPrazo.Resultado("03/12/2026", 0),
                PlanejamentoPrazo.calcular("03/12/2026", 8));
    }

    @Test
    public void somaSomenteBlocosCompletosMesmoNaViradaDoAno() {
        assertEquals(new PlanejamentoPrazo.Resultado("01/01/2027", 1),
                PlanejamentoPrazo.calcular("31/12/2026", 9));
        assertEquals(new PlanejamentoPrazo.Resultado("02/01/2027", 2),
                PlanejamentoPrazo.calcular("31/12/2026", 17));
    }

    @Test
    public void rejeitaDadosInvalidos() {
        assertThrows(DateTimeParseException.class, () -> PlanejamentoPrazo.calcular("29/02/2025", 8));
        assertThrows(IllegalArgumentException.class, () -> PlanejamentoPrazo.calcular("03/12/2026", -1));
    }
}
