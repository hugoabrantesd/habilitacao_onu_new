package br.com.hugo.habilitacao_onu_new.alert;


import org.springframework.context.annotation.Profile;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLConnection;

@Profile(value = {"test", "prod"})
public class OltDownAlert {

    /**
     * Envia mensagem para o chat bot do Telegram
    * */
    public static boolean sendToTelegram(String message) {
        String urlString = "https://api.telegram.org/bot%s/sendMessage?chat_id=%s&text=%s";

        //Add Telegram token (given Token is fake)
        String apiToken = "";

        //Add chatId (given chatId is fake)
        String chatId = "";

        urlString = String.format(urlString, apiToken, chatId, message);

        try {
            URL url = new URL(urlString);
            URLConnection conn = url.openConnection();
            InputStream is = new BufferedInputStream(conn.getInputStream());

            is.close();

            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

}
