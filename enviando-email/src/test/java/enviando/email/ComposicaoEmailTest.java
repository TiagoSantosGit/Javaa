package enviando.email;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.Properties;
import javax.mail.Session;
import javax.mail.internet.MimeMessage;
import org.junit.Test;

public class ComposicaoEmailTest {

    @Test
    public void preservaAssuntoEConteudoHtmlEmUtf8() throws Exception {
        MimeMessage copia = comporEReler(true, "<p>Ação concluída</p>");
        assertTrue(copia.isMimeType("text/html"));
        assertEquals("Relatório São Paulo", copia.getSubject());
        assertEquals("<p>Ação concluída</p>", copia.getContent());
        assertEquals(2, copia.getAllRecipients().length);
    }

    @Test
    public void compoeTextoPuroSemEnviar() throws Exception {
        MimeMessage copia = comporEReler(false, "Resumo: ação concluída");
        assertTrue(copia.isMimeType("text/plain"));
        assertEquals("Resumo: ação concluída", copia.getContent());
    }

    private MimeMessage comporEReler(boolean html, String corpo) throws Exception {
        Session session = Session.getInstance(new Properties());
        var email = new ObjetoEnviaEmail("ana@example.test, bia@example.test", "Equipe",
                "Relatório São Paulo", corpo);
        MimeMessage mensagem = email.montarMensagem(session, "no-reply@example.test", html);
        ByteArrayOutputStream dados = new ByteArrayOutputStream();
        mensagem.writeTo(dados);
        return new MimeMessage(session, new ByteArrayInputStream(dados.toByteArray()));
    }
}
