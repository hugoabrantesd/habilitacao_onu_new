package br.com.hugo.habilitacao_onu_new.ssh;

import com.jcraft.jsch.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

public class SSH {

    public void connect(String user, String password, String host, int port) throws JSchException, IOException {
        JSch jSch = new JSch();
        Session session = jSch.getSession(user, host, port);

        session.setPassword(password);
        session.setConfig("StrictHostKeyChecking", "no");

        session.connect(3000);

        Channel channel = session.openChannel("exec");

        BufferedReader reader = getReader(channel.getInputStream());

        ((ChannelExec) channel).setCommand("cat /tmp/system.cfg");
        channel.connect(3000);

        StringBuilder stringBuilder = new StringBuilder();
        String read = reader.readLine();

        //int count = 1;
        while (read != null) {
            /*if (!read.isEmpty()) {
                stringBuilder.append(count);
                stringBuilder.append(" - ");
                count++;
            }*/
            stringBuilder.append(read);
            stringBuilder.append("\n");

            read = reader.readLine();

        }

        System.out.println();

        String retornoComando = stringBuilder.toString().trim();

        String filtroUserName = retornoComando.substring(retornoComando.indexOf("users.1.name="), retornoComando.indexOf("users.1.password="));
        String filtroUserPassword = retornoComando.substring(retornoComando.indexOf("users.1.password="), retornoComando.indexOf("users.1.status="));

        filtroUserName = filtroUserName.split("=")[1].replace("\n", "");
        filtroUserPassword = filtroUserPassword.split("=")[1].replace("\n", "");

        System.out.println(filtroUserName);
        System.out.println(filtroUserPassword);
//        System.out.println(retornoComando);

        session.disconnect();
        channel.disconnect();

    }

    private BufferedReader getReader(InputStream inputStream) {
        return new BufferedReader(new InputStreamReader(inputStream));
    }

}




