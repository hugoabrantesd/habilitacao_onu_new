package br.com.hugo.habilitacao_onu_new.service;

import br.com.hugo.habilitacao_onu_new.alert.OltDownAlert;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

//@ActiveProfiles("test")
public class MessageTest {

    @Test
    public void testSendTelegramMessage() {
        final boolean responseMessage = OltDownAlert.sendToTelegram("TESTE");
        assertTrue(responseMessage);
    }

}
