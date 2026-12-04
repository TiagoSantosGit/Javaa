package servlet;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Calcula datas de encerramento com a regra de horas do formulário de planejamento. */
public final class PlanejamentoPrazo {
    private static final int HORAS_POR_DIA = 8;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private PlanejamentoPrazo() {
    }

    /**
     * Aplica a regra do formulário. Até oito horas, o prazo fica no mesmo dia.
     * Acima disso, soma um dia corrido para cada bloco completo de oito horas.
     *
     * @param dataInicial data no formato {@code dd/MM/aaaa}
     * @param horas quantidade não negativa de horas
     * @return data final formatada e número de dias somados
     * @throws IllegalArgumentException se a quantidade de horas for negativa
     * @throws DateTimeParseException se a data for inválida
     */
    public static Resultado calcular(String dataInicial, int horas) {
        if (horas < 0) {
            throw new IllegalArgumentException("As horas devem ser não negativas");
        }
        LocalDate data = LocalDate.parse(dataInicial, FORMATO);
        int dias = horas <= HORAS_POR_DIA ? 0 : horas / HORAS_POR_DIA;
        return new Resultado(FORMATO.format(data.plusDays(dias)), dias);
    }

    /**
     * Resultado pronto para exibição no formulário.
     *
     * @param dataFinal data calculada no formato do formulário
     * @param dias quantidade de dias corridos acrescentados
     */
    public record Resultado(String dataFinal, int dias) {
    }
}
