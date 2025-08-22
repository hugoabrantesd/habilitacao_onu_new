package br.com.hugo.habilitacao_onu_new.service;

import br.com.hugo.habilitacao_onu_new.dto.DesauthorizedONUdto;
import br.com.hugo.habilitacao_onu_new.enums.ONUactions;
import br.com.hugo.habilitacao_onu_new.model.CityModel;
import br.com.hugo.habilitacao_onu_new.model.LogModel;
import br.com.hugo.habilitacao_onu_new.model.OLTmodel;
import br.com.hugo.habilitacao_onu_new.model.ONUmodel;
import br.com.hugo.habilitacao_onu_new.model.UserModel;
import br.com.hugo.habilitacao_onu_new.repository.CityRepository;
import br.com.hugo.habilitacao_onu_new.repository.DesauthorizedONUdtoRepository;
import br.com.hugo.habilitacao_onu_new.repository.OLTrepository;
import br.com.hugo.habilitacao_onu_new.repository.UserRepository;
import br.com.hugo.habilitacao_onu_new.security.AuthByTokenFIlter;
import br.com.hugo.habilitacao_onu_new.telnet.TelnetVsolution;
import br.com.hugo.habilitacao_onu_new.utils.LogActions;
import com.google.gson.internal.LinkedTreeMap;
import org.springframework.context.annotation.Profile;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Collectors;

@Service
@EnableAsync
@Profile(value = {"test", "prod"})
public class OLTservice {

    private final OLTrepository olTrepository;
    private final UserRepository userRepository;
    private final CityRepository cityRepository;

    private final DesauthorizedONUdtoRepository desauthorizedONUdtoRepository;

    private static LinkedBlockingQueue<Integer> queueRequest;

    private final Map<String, Integer> queue = new HashMap<>();

    private final LogService logService;
    private static final int QTD_REQUESTS = 2;

    public OLTservice(OLTrepository olTrepository,
                      UserRepository userRepository,
                      CityRepository cityRepository,
                      DesauthorizedONUdtoRepository desauthorizedONUdtoRepository,
                      LogService logService
    ) throws InterruptedException {

        this.olTrepository = olTrepository;
        this.userRepository = userRepository;
        this.cityRepository = cityRepository;
        this.desauthorizedONUdtoRepository = desauthorizedONUdtoRepository;
        this.logService = logService;
        queueRequest = new LinkedBlockingQueue<>();

        while (queueRequest.size() != QTD_REQUESTS) {
            queueRequest.put(0);
        }
    }

    public List<OLTmodel> findOLTfromCity(String nomeCidade) {
        final CityModel city = cityRepository.findByName(nomeCidade);

        if (city != null) {
            return city.getOlts();
        }
        return null;
    }

    public List<OLTmodel> findAllById(List<UUID> oltsId) {
        return olTrepository.findAllById(oltsId);
    }

    public OLTmodel findById(UUID oltId) {
        final Optional<OLTmodel> olTmodelOptional = olTrepository.findById(oltId);
        return olTmodelOptional.orElse(null);
    }

    public boolean save(OLTmodel olt) {
        if (olt != null) {
            try {
                olTrepository.save(olt);
                return true;
            } catch (Exception e) {
                return false;
            }
        }
        return false;
    }

    public void saveAll(List<OLTmodel> olts) {
        if (olts != null && !olts.isEmpty()) {
            try {
                olTrepository.saveAll(olts);
            } catch (Exception e) {
                //System.out.println("ERRO AO ADICIONAR OLT");
            }
        }
    }

    public List<String> findByEnableToSearchFromAllCities() {

        final List<CityModel> cityModelList = cityRepository.findAll();
        final List<String> citiesName = new ArrayList<>();

        cityModelList.forEach(city -> {
            city.getOlts().forEach(olt -> {
                if (olt.getEnableToSearch()) {
                    citiesName.add(city.getName());
                }

            });
        });

        return citiesName.stream().distinct().collect(Collectors.toList());
    }

    public boolean updateOLT(OLTmodel olTmodel) {

        try {
            if (olTmodel != null) {
                olTrepository.save(olTmodel);
                return true;
            }
            return false;
        } catch (Exception e) {
            System.out.println("ERRO AO ATUALIZAR OLT.");
            e.printStackTrace();
            return false;
        }
    }

    public LinkedTreeMap<String, List<DesauthorizedONUdto>> getAllONUs(String cityName) throws InterruptedException {
        final List<OLTmodel> olts = findOLTfromCity(cityName.trim().toLowerCase(Locale.ROOT));

        final List<DesauthorizedONUdto> macsFinded = new ArrayList<>();
        Thread.sleep(3000);

        if (olts != null && !olts.isEmpty()) {
            for (OLTmodel olt : olts) {
                final List<DesauthorizedONUdto> response = desauthorizedONUdtoRepository.findByOltId(olt.getId());

                if (response != null && !response.isEmpty()) {
                    macsFinded.addAll(response);
                }
            }

            final LinkedTreeMap<String, List<DesauthorizedONUdto>> dataResponse = new LinkedTreeMap<>();
            dataResponse.put("macs", macsFinded);

            return dataResponse;
        }
        return new LinkedTreeMap<>();
    }

    public LinkedTreeMap<String, List<DesauthorizedONUdto>> getAllONUsFromSpecificOLT(String ipOLT) throws InterruptedException {

        final OLTmodel olt = olTrepository.getOLTfromIP(ipOLT);
        Thread.sleep(3000);

        if (olt != null) {
            final List<DesauthorizedONUdto> desauthorizedONUs = desauthorizedONUdtoRepository.findByOltId(olt.getId());

            final LinkedTreeMap<String, List<DesauthorizedONUdto>> mapResponse = new LinkedTreeMap<>();
            mapResponse.put("macs", desauthorizedONUs);
            return mapResponse;
        }
        return null;
    }

    public boolean linkONU(ONUmodel onuModel) throws InterruptedException {

        final Optional<OLTmodel> olt = olTrepository.findById(onuModel.getOltId());

        if (olt.isPresent()) {
            boolean onuLinked;
            TelnetVsolution telnetVsolution;

            queueRequest.take();

            try {

                telnetVsolution = new TelnetVsolution(olt.get());
                onuLinked = telnetVsolution.linkONU(onuModel);

                queueRequest.put(0);

                if (onuLinked) {

                    final LogModel log = LogModel
                            .builder()
                            .action(LogActions.LINK_ONU + ": " +
                                    onuModel.getCityName() + " | " +
                                    onuModel.getNameClient() + " | " +
                                    onuModel.getCodeClient())
                            .time(LocalDateTime.now())
                            .userEmail(AuthByTokenFIlter.userEmailRequest)
                            .build();

                    logService.saveLog(log);

                    deleteONUfromDatabase(onuModel.getMac());
                    return true;
                    //condition.signal();
                }
            } catch (Exception e) {
                //System.out.println("=-=-=-=-=-=-=-=-=-= ERRO NO MÉTODO linkONU() na classe OLTservice");
            }
        }
        queueRequest.put(0);
        return false;
    }

    public List<OLTmodel> findByEnableToSearch(Boolean enableToSearch) {
        return olTrepository.findByEnableToSearch(true);
    }

    public synchronized boolean rebootORunauthONU(String pon, String ipOLT, ONUactions onuAction) throws IOException, InterruptedException {
        final OLTmodel olTmodel = olTrepository.getOLTfromIP(ipOLT);

        if (olTmodel != null) {
            final TelnetVsolution telnetVsolution = new TelnetVsolution(olTmodel);

            if (onuAction == ONUactions.REBOOT) {
                final LogModel log = LogModel
                        .builder()
                        .action(LogActions.REBOOT_ONU)
                        .time(LocalDateTime.now())
                        .userEmail(AuthByTokenFIlter.userEmailRequest)
                        .build();

                logService.saveLog(log);
            } else if (onuAction == ONUactions.UNAUTH) {
                final LogModel log = LogModel
                        .builder()
                        .action(LogActions.UNAUTH_ONU)
                        .time(LocalDateTime.now())
                        .userEmail(AuthByTokenFIlter.userEmailRequest)
                        .build();

                logService.saveLog(log);
            }

            return telnetVsolution.rebootORunauthONU(pon, onuAction);
        }
        return false;
    }

    public List<OLTmodel> oltsByUser(UUID userId) {
        final Optional<UserModel> userOptional = userRepository.findById(userId);

        if (userOptional.isPresent()) {
            final UserModel userFinded = userOptional.get();


        }
        return new ArrayList<>();
    }

    public Boolean registerUser(UUID cityId, List<UserModel> users) {

        try {
            final Optional<CityModel> cityModelOptional = cityRepository.findById(cityId);

            if (!users.isEmpty() && cityModelOptional.isPresent()) {
                final CityModel cityModel = cityModelOptional.get();
                final List<OLTmodel> olts = cityModel.getOlts();
                //cityModel.getOltsId().clear();

                AtomicBoolean userAdded = new AtomicBoolean(false);
                olts.forEach(olt -> {
                    users.forEach(userModel -> {

                        olt.getUsers().forEach(user -> {
                            if (!user.getId().toString()
                                    .equalsIgnoreCase(userModel.getId().toString())) {
                                userAdded.set(true);
                                olt.getUsers().add(userModel);
                            }
                        });

                    });
                });

                if (userAdded.get()) {
                    cityRepository.save(cityModel);
                    return true;
                }
                return false;
            }
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean deleteUserFromOlT(UUID cityId, UUID userId) {
        final Optional<CityModel> cityModelOptional = cityRepository.findById(cityId);
        final Optional<UserModel> userModelOptional = userRepository.findById(userId);

        if (cityModelOptional.isPresent() && userModelOptional.isPresent()) {
            final CityModel city = cityModelOptional.get();

            city.getOlts().forEach(olt -> {
                assert false;

                olt.getUsers().removeIf(idOLTUser -> idOLTUser.toString().equals(userId.toString()));

            });
            cityRepository.save(city);
            return true;
        }
        return false;
    }

    private void deleteONUfromDatabase(String mac) {

        final Optional<DesauthorizedONUdto> desauthorizedONUdto = desauthorizedONUdtoRepository.findById(mac);

        if (desauthorizedONUdto.isPresent()) {
            desauthorizedONUdtoRepository.deleteById(mac);
            desauthorizedONUdtoRepository.flush();
        }
    }

    public void showVersion() throws IOException, InterruptedException {

        final List<Map<String, String>> dataResponse = new ArrayList<>();
        final List<OLTmodel> olTmodelList = olTrepository.findAll();

        for (OLTmodel olt : olTmodelList) {

            final TelnetVsolution telnetVsolution = new TelnetVsolution(olt);
            final Map<String, String> version = telnetVsolution.showOLTversion();

            if (!version.isEmpty()) dataResponse.add(version);

        }
        System.out.println(dataResponse);
    }

}






