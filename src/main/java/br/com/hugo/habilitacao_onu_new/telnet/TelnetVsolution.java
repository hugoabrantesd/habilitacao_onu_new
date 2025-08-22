package br.com.hugo.habilitacao_onu_new.telnet;

import br.com.hugo.habilitacao_onu_new.alert.OltDownAlert;
import br.com.hugo.habilitacao_onu_new.dto.DesauthorizedONUdto;
import br.com.hugo.habilitacao_onu_new.enums.ONUactions;
import br.com.hugo.habilitacao_onu_new.enums.TypesResponses;
import br.com.hugo.habilitacao_onu_new.model.OLTmodel;
import br.com.hugo.habilitacao_onu_new.model.ONUmodel;
import org.apache.commons.net.telnet.TelnetClient;
import org.springframework.context.annotation.Profile;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Profile("prod")
public class TelnetVsolution {

    private TelnetClient telnet;
    private final OLTmodel olTmodel;

    private InputStream inputStream;
    private PrintStream outPrintStream;

    private final Map<String, Integer> vlanMap;

    //private static final int QUANTITY_MAC_DIGITS = 17;

    public TelnetVsolution(OLTmodel olTmodel) {
        this.vlanMap = new HashMap<>();
        this.telnet = new TelnetClient();
        this.olTmodel = olTmodel;

        generateVlans();
    }

    private void generateVlans() {
        int initialVlan = this.olTmodel.getInitialVlan();
        int qtdPons = this.olTmodel.getQuantityPons();

        for (int i = 1; i <= qtdPons; i++) {
            String pon = "0/" + i;
            this.vlanMap.put(pon, initialVlan);
            initialVlan++;
        }
    }

    private TypesResponses loginOLT() {
        final TypesResponses channelIsOpen = openChannel();

        if (channelIsOpen == TypesResponses.SUCCESS) {
            try {
                sendCommand(this.olTmodel.getUserName());
                Thread.sleep(500);

                sendCommand(this.olTmodel.getPassword());
                Thread.sleep(500);

                sendCommand("en");
                Thread.sleep(500);

                sendCommand(this.olTmodel.getPassword());
                Thread.sleep(500);

                sendCommand("conf t");
                Thread.sleep(1200);
                return TypesResponses.SUCCESS;
            } catch (Exception e) {
                System.out.println("CATCH ERROR LOGIN");
                return TypesResponses.ERROR;
            }
        }
        System.out.println("ERRO NO LOGIN");
        return TypesResponses.ERROR;
    }

    private int findIdONU(String responseCommand, String macONU, String pon) {
        Pattern pattern = Pattern.compile("EPON" + pon + ":[0-9][0-9]? *[0-9][0-9]? *online *" + macONU, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(responseCommand);
        boolean match = matcher.find();

        if (match) {
            String[] ponEncontrada = matcher.group(0).trim().split(":");
            String[] filtroPON = ponEncontrada[1].split(" ");
            String idONUecontrada = filtroPON[0];
            return Integer.parseInt(idONUecontrada);
        }
        return 0;
    }

    private String findTextWithRegexOrRemove(String genericText, String... textToMatch) {
        String patternText = "ONU Illegal Register *PON [0-9]/[0-9] ONU ([A-Z]?[A-Z]?:?[0-9]?[0-9]?[0-9]?[0-9]?:?[A-Z]?[A-Z]?[0-9]?[A-Z]?:?[A-Z]?[0-9]?[A-Z]?[0-9]?:?[0-9]?[A-Z]?){6}:? *";

        Pattern pattern;
        if (textToMatch.length > 0) {
            patternText = String.join("", textToMatch);
        }

        if (genericText != null && !genericText.isEmpty()) {
            pattern = Pattern.compile(patternText, Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(genericText);
            if (matcher.find()) {
                return matcher.group(0).replaceAll(" +", "|");
            } else {
                return "";
            }
        }
        return "";
    }

    private List<String> findMacsFromOutputCommand(String outputCommand) {
        Pattern pattern;
        final String regex = "EPON0/[0-9][0-9]?:[0-9][0-9]? *-?[0-9][0-9]? *[a-z]{0,8} *([A-Z]?[A-Z]?:?[0-9]?[0-9]?[0-9]?[0-9]?:?[A-Z]?[A-Z]?[0-9]?[A-Z]?:?[A-Z]?[0-9]?[A-Z]?[0-9]?:?[0-9]?[A-Z]?[A-Z]?[0-9]?:?[A-Z]?[0-9]?[0-9]?[A-Z]?:?[0-9]?[A-Z]?){6}:? *[0-9]{0,5} *(N/A)? *([0-9]{0,5}-[A-Z]{0,9} *)? *([A-Z]{0,12} *)? *";

        if (outputCommand != null && !outputCommand.isEmpty()) {
            pattern = Pattern.compile(regex, Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(outputCommand);
            List<String> macs = new ArrayList<>();
            while (matcher.find()) {
                macs.add(matcher.group(0).replaceAll(" +", "|"));
            }
            return macs;
        }

        return new ArrayList<>();
    }

    private List<DesauthorizedONUdto> matchWithoutMAC(String genericText,
                                                      String actualPON,
                                                      List<DesauthorizedONUdto> dataToCompare,
                                                      String cityName
    ) {

        findTextWithRegexOrRemove(genericText);

        final String text = " *([A-Z]?[A-Z]?:?[0-9]?[0-9]?[0-9]?[0-9]?:?[A-Z]?[A-Z]?[0-9]?[A-Z]?:?[A-Z]?[0-9]?[A-Z]?[0-9]?:?[0-9]?[A-Z]?){6}:? *([0-9][0-9]?)?";

        final List<DesauthorizedONUdto> desauthorizedONUs = new ArrayList<>();

        DesauthorizedONUdto onuUnauth;

        if (genericText != null && !genericText.isEmpty()) {

            String matched = findTextWithRegexOrRemove(genericText);
            if (!matched.isEmpty()) {
                genericText = genericText.replaceAll(matched, " ");
            }

            Pattern pattern = Pattern.compile(text, Pattern.CASE_INSENSITIVE);
            Matcher matcher = pattern.matcher(genericText);
            final int QUANTITY_MAC_DIGITS = 17;
            while (matcher.find()) {
                String macFinded = matcher.group(0).trim();

                if (macFinded.length() >= QUANTITY_MAC_DIGITS) {
                    boolean containValue = false;

                    for (DesauthorizedONUdto onuToCompare : dataToCompare) {
                        if (onuToCompare.getMac().contains(macFinded)) {
                            containValue = true;
                            break;
                        }
                    }
                    if (!containValue) {

                        final String mac = macFinded.split(" ")[0].trim().replaceAll(" +", "");

                        if (mac.length() == QUANTITY_MAC_DIGITS) {
                            onuUnauth = DesauthorizedONUdto
                                    .builder()
                                    .mac(mac)
                                    .pon(actualPON)
                                    .cityName(cityName)
                                    .oltIp(this.olTmodel.getIp())
                                    .oltId(this.olTmodel.getId())
                                    .qtdOLTpons(this.olTmodel.getQuantityPons())
                                    .build();

                            desauthorizedONUs.add(onuUnauth);
                        }
                    }
                }
            }
        }
        return desauthorizedONUs;
    }

    private List<Map<String, Object>> matchSignal(String outputCommand) {
        final String regexToMatch = "EPON0/[0-9][0-9]?:[0-9][0-9]? *[0-9][0-9].[0-9][0-9] *[0-9].[0-9][0-9] *[0-9][0-9]?.[0-9][0-9] *[0-9].[0-9][0-9] *-[0-9][0-9]?.[0-9][0-9]";
        final Pattern pattern = Pattern.compile(regexToMatch, Pattern.CASE_INSENSITIVE);
        final Matcher matcher = pattern.matcher(outputCommand);

        final List<Map<String, Object>> signals = new ArrayList<>();

        while (matcher.find()) {
            final String[] textMatched = matcher.group(0).replaceAll(" +", " ").split(" ");

            final String ponID = textMatched[0];
            final String signal = textMatched[textMatched.length - 1];

            signals.add(Map.of("pon", ponID, "signal", Double.parseDouble(signal)));
        }
        return signals;
    }

    public boolean linkONU(ONUmodel onuModel) {

        final String macONU = onuModel.getMac();
        final String nameClient = onuModel.getNameClient();
        final int codeClient = onuModel.getCodeClient();
        final boolean vlanTV = onuModel.getVlanTV();

        final TypesResponses oltLogged = loginOLT();

        if (oltLogged == TypesResponses.SUCCESS) {
            try {
                System.out.println("\nVINCULANDO ONU: " + macONU +
                        " | OLT: " + this.olTmodel.getIp());

                String ponAtual = onuModel.getPon();
                if (!ponAtual.isEmpty()) {
                    // Thread.sleep(500);
                    sendCommand("interface epon " + ponAtual);
                    //Thread.sleep(500);
                    sendCommand("onu mac-auth add " + macONU);
                    Thread.sleep(64000);
                    sendCommand(" ");

                    StringBuilder response = new StringBuilder(sendCommand("show onu auth-info all"));
                    Thread.sleep(1000);
                    getMoreTextFromOutputCommand(response, this.olTmodel.getQuantityPons() + 4);

                    int idONU = findIdONU(response.toString(), macONU, ponAtual);
                    int vlan = this.vlanMap.get(ponAtual);

                    sendCommand("confirm onu mac " + macONU + " onuid " + idONU + " auth-mode mac");
                    Thread.sleep(1500);

                    sendCommand("onu " + idONU + " description " + codeClient + "-" + (nameClient != null ? nameClient.toUpperCase(Locale.ROOT) : ""));
                    Thread.sleep(1500);

                    // ATRIBUI VLAN'S de internet
                    sendCommand("onu " + idONU + " ctc eth 1 flow_control disable");
                    Thread.sleep(1500);
                    sendCommand("onu " + idONU + " ctc eth 1 loopdetect enable");
                    Thread.sleep(1500);
                    sendCommand("onu " + idONU + " ctc eth 1 phy_ctrl enable");
                    Thread.sleep(1500);
                    sendCommand("onu " + idONU + " ctc eth 1 autoneg enable");
                    Thread.sleep(1500);
                    sendCommand("onu " + idONU + " ctc eth 1 vlan pvid " + vlan + " pri 1");
                    Thread.sleep(1500);
                    sendCommand("onu " + idONU + " ctc eth 1 vlan mode tag");
                    Thread.sleep(1500);
                    sendCommand("onu " + idONU + " ctc fast_leave disable");
                    Thread.sleep(1500);
                    sendCommand("onu " + idONU + " ctc eth 1 mc_maxgrp 255");
                    Thread.sleep(1500);

                    if (vlanTV) {
                        // ATRIBUI VLAN de TV
                        sendCommand("onu " + idONU + " ctc eth 2 flow_control disable");
                        Thread.sleep(1000);
                        sendCommand("onu " + idONU + " ctc eth 2 loopdetect enable");
                        Thread.sleep(1000);
                        sendCommand("onu " + idONU + " ctc eth 2 phy_ctrl enable");
                        Thread.sleep(1000);
                        sendCommand("onu " + idONU + " ctc eth 2 autoneg enable");
                        Thread.sleep(1000);
                        sendCommand("onu " + idONU + " ctc eth 2 vlan pvid " + this.olTmodel.getVlanTV() + " pri 1");
                        Thread.sleep(1000);
                        sendCommand("onu " + idONU + " ctc eth 2 vlan mode tag");
                        Thread.sleep(1000);
                        sendCommand("onu " + idONU + " ctc eth 2 mc_vlan add " + this.olTmodel.getVlanTV());
                        Thread.sleep(1000);
                        sendCommand("onu " + idONU + " ctc eth 2 mc_tagstrip enable");
                        Thread.sleep(1000);
                    }
                    Thread.sleep(1500);
                    sendCommand("write");
                    Thread.sleep(800);

                    logoutOLT();
                    return true;
                }
            } catch (Exception e) {
                return false;
            }
        }
        logoutOLT();
        return false;

    }

    private String sendCommand(String command) {
        try {
            write(command);
            Thread.sleep(500);
            return readUntil();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    private String readUntil() {
        try {

            byte[] tmp = new byte[1024];

            String response;
            StringBuilder output = new StringBuilder();
            while (this.inputStream.available() > 0) {
                int i = this.inputStream.read(tmp, 0, 1024);
                if (i < 0) break;
                response = new String(tmp, 0, i).replaceAll(" +", " ");
                output.append(response);
            }
            return output.toString();

        } catch (Exception e) {
            e.printStackTrace();
        }
        return "";
    }

    private void write(String value) {
        try {
            outPrintStream.println(value);
            outPrintStream.flush();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private TypesResponses openChannel() {
        try {
            this.telnet = new TelnetClient();
            this.telnet.connect(this.olTmodel.getIp(), this.olTmodel.getPort());

            this.inputStream = telnet.getInputStream();
            this.outPrintStream = new PrintStream(telnet.getOutputStream());
            return TypesResponses.SUCCESS;
        } catch (Exception e) {
            System.out.println("=-=-=-= ERRO AO CONECTAR À OLT: "
                    + this.olTmodel.getIp()
                    + " | Nomenclatura: " + this.olTmodel.getNomenclature()
                    + "\n");

            return TypesResponses.ERROR;
        }
    }

    private void logoutOLT() {
        try {
            if (telnet != null && telnet.isConnected()) {
                try {
                    this.telnet.disconnect();
                    this.inputStream.close();
                    this.outPrintStream.close();
                } catch (Exception e) {
                    System.out.println("ERRO AO FECHAR CANAL -> MÉTODO logoutOLT()");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public List<DesauthorizedONUdto> getAllMACsONU(String cityName) {
        TypesResponses oltLogged = loginOLT();
        if (oltLogged == TypesResponses.SUCCESS) {
            try {
                List<DesauthorizedONUdto> desauthorizedONUdtos = new ArrayList<>();
                String actualPON;
                for (int i = 1; i <= this.olTmodel.getQuantityPons(); i++) {
                    actualPON = "0/" + i;

                    desauthorizedONUdtos.addAll(findMacs(actualPON, desauthorizedONUdtos, cityName));
                }
                logoutOLT();
                return desauthorizedONUdtos;
            } catch (Exception e) {
                OltDownAlert.sendToTelegram("ERRO BUSCAR MACS NA OLT: " + this.olTmodel.getNomenclature());

                logoutOLT();
                return null;
            }
        } else {
            OltDownAlert.sendToTelegram("ERRO AO CONECTAR À OLT: " + this.olTmodel.getNomenclature());
            logoutOLT();
        }
        return null;
    }

    public List<DesauthorizedONUdto> findMacs(String actualPON,
                                              List<DesauthorizedONUdto> dataToCompare,
                                              String cityName
    ) throws InterruptedException {
        sendCommand("interface epon " + actualPON);
        Thread.sleep(500);
        write("show onu auto-find");
        Thread.sleep(1000);
        String outputCommand = readUntil();
        Thread.sleep(1000);

        return matchWithoutMAC(outputCommand.toUpperCase(Locale.ROOT), actualPON, dataToCompare, cityName);
    }

    private void getMoreTextFromOutputCommand(StringBuilder textToAppendResult, int endLoopFor) throws InterruptedException {
        String moreText;
        write("");
        Thread.sleep(2000);

        for (int i = 0; i < endLoopFor; i++) {
            Thread.sleep(1000);
            moreText = readUntil();
            if (moreText.toLowerCase(Locale.ROOT).contains("epon") || moreText.toLowerCase().contains("more")) {
                textToAppendResult.append(moreText);
                write("");
                Thread.sleep(1500);
            } else if (moreText.contains("#")) {
                break;
            }

        }
    }

    public boolean rebootORunauthONU(String ponAndONUid, ONUactions onuAction) throws InterruptedException {

        final TypesResponses responseLogin = loginOLT();

        final String ponFiltered = ponAndONUid.split(":")[0];
        final String onuIDfiltered = ponAndONUid.split(":")[1];

        if (responseLogin == TypesResponses.SUCCESS) {
            final String[] splitPon = ponFiltered.toLowerCase(Locale.ROOT).split("epon");

            sendCommand("interface epon " + splitPon[1]);
            Thread.sleep(1000);

            if (onuAction == ONUactions.UNAUTH) {
                sendCommand("no onu auth onuid " + onuIDfiltered);
                sendCommand("no onu auth onuid " + onuIDfiltered);
                Thread.sleep(1000);
                sendCommand("write");
                Thread.sleep(2000);
            } else if (onuAction == ONUactions.REBOOT) {
                sendCommand("reset onu auth onuid " + onuIDfiltered);
                Thread.sleep(1000);
            }
            logoutOLT();
            return true;
        }
        return false;
    }

    public Map<String, String> showOLTversion() throws InterruptedException {
        TypesResponses response = loginOLT();

        if (response == TypesResponses.SUCCESS) {
            String responseVersion = sendCommand("show version");
            Thread.sleep(1000);
            System.out.println("OLT: " + this.olTmodel.getIp());
            //System.out.println("RESPONSE: " + responseVersion);

            Pattern pattern = Pattern.compile("software version: v[0-9].[0-9][0-9].[0-9][0-9][a-z]?_?");
            Matcher matcher = pattern.matcher(responseVersion.toLowerCase());

            logoutOLT();

            if (matcher.find()) {
                final String version = matcher.group(0);
                //System.out.println("FINDED: " + version);

                final Map<String, String> data = new HashMap<>();
                data.put("nomenclatura", this.olTmodel.getNomenclature());
                data.put("versão", version);
                return data;
            }
        }
        return new HashMap<>();
    }

}
