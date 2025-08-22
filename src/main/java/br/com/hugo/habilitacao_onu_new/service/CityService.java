package br.com.hugo.habilitacao_onu_new.service;

import br.com.hugo.habilitacao_onu_new.dto.OLTdto;
import br.com.hugo.habilitacao_onu_new.dto.OLTtoUserDTO;
import br.com.hugo.habilitacao_onu_new.enums.Office;
import br.com.hugo.habilitacao_onu_new.model.CityModel;
import br.com.hugo.habilitacao_onu_new.model.OLTmodel;
import br.com.hugo.habilitacao_onu_new.model.UserModel;
import br.com.hugo.habilitacao_onu_new.repository.CityRepository;
import br.com.hugo.habilitacao_onu_new.security.AuthByTokenFIlter;
import com.google.gson.reflect.TypeToken;
import org.modelmapper.ModelMapper;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Profile({"test", "prod"})
public class CityService {

    private final CityRepository cityRepository;

    private final OLTservice olTservice;
    private final UserService userService;

    private final String userID = "44c9c6e4-6184-4c42-b79b-ac0a7d47d5cc";

    public CityService(CityRepository cityRepository, OLTservice olTservice, UserService userService) {
        this.cityRepository = cityRepository;
        this.olTservice = olTservice;
        this.userService = userService;
    }

    public boolean registerCity(CityModel cityModel, List<UserModel> users) {

        if (cityModel != null && users != null && !users.isEmpty()) {

            /*if (cityModel.getUsersId().size() == 1) {
                final UserModel userFromCity = userService.getUserById(cityModel.getUsersId().get(0));

                if (userFromCity.getOffice() == Office.ADMIN) {
                    List<OLTmodel> olts = olTservice.findAll();
                    List<UUID> oltsId = olts.stream().map(OLTmodel::getId)
                            .collect(Collectors.toCollection(ArrayList::new));

                    cityModel.setOltsId(oltsId);
                }
            }*/
            final List<OLTmodel> olTmodelList = cityModel.getOlts();

            for (OLTmodel olt : olTmodelList) {
                olt.getUsers().addAll(users);
            }

            olTservice.saveAll(olTmodelList);
            cityRepository.save(cityModel);

            return true;
        }

        return false;
    }

    public String findCityByOltId(OLTmodel olt) {
        return cityRepository.findCityByOltId(olt.getId());
    }

    public CityModel findCityByName(String name) {
        return cityRepository.findByName(name);
    }

    public Map<String, Object> findAllCities() {

        final String userEmail = AuthByTokenFIlter.userEmailRequest;
        final UserModel user = userService.getUserByEmail(userEmail);

        Set<CityModel> cityModelList;

        if (user.getOffice() == Office.ADMIN
                || user.getOffice() == Office.TECNICO_MATRIZ
                || user.getOffice() == Office.SUPERVISOR) {

            cityModelList = Set.copyOf(cityRepository.findAll());
        } else {
            cityModelList = findCitiesByUser(user.getId());
        }
        final List<OLTtoUserDTO> olTtoUserDTOList = convertOLTtoUserDTOSList(List.copyOf(cityModelList));

        return Map.of("cities", olTtoUserDTOList, "total", olTtoUserDTOList.size());
    }

    private List<OLTtoUserDTO> convertOLTtoUserDTOSList(List<CityModel> cityModelList) {
        final List<OLTtoUserDTO> olTtoUserDTOSList = new ArrayList<>();

        for (CityModel cityModel : cityModelList) {
            List<OLTmodel> oltsFinded = cityModel.getOlts();

            final Type type = new TypeToken<List<OLTdto>>() {
            }.getType();
            final ModelMapper modelMapper = new ModelMapper();

            List<OLTdto> oltDTOList = modelMapper.map(oltsFinded, type);

            OLTtoUserDTO olTtoUserDTO = OLTtoUserDTO
                    .builder()
                    .cityName(cityModel.getName())
                    .olts(oltDTOList)
                    .quantityOLTs(oltDTOList.size())
                    .build();
            olTtoUserDTOSList.add(olTtoUserDTO);
        }
        /*.parallelStream()
                .sorted(Comparator.comparing(OLTtoUserDTO::getCityName)).collect(Collectors.toList())  PARA ORDNEAR  */
        return olTtoUserDTOSList.parallelStream()
                .sorted(Comparator.comparing(OLTtoUserDTO::getCityName)).collect(Collectors.toList());
    }

    public Set<CityModel> findCitiesByUser(UUID userId) {

        final List<CityModel> citiesFinded = cityRepository.findAll();
        final Set<CityModel> citiesByUser = new HashSet<>();

        citiesFinded.parallelStream().forEach(cityModel -> {

            if (cityModel.getOlts() != null && !cityModel.getOlts().isEmpty()) {

                cityModel.getOlts().parallelStream().forEach(olt -> {

                    if (olt.getUsers() != null && !olt.getUsers().isEmpty()) {
                        olt.getUsers().parallelStream().forEach(idUser -> {
                            if (Objects.equals(idUser.toString(), userId.toString())) {
                                citiesByUser.add(cityModel);
                            }
                        });
                    }
                });
            }
        });

        /*for (CityModel city : citiesFinded) {
            //final List<UserModel> users =
            final List<List<UserModel>> users = city.getOlts().stream().map(OLTmodel::getUsers).collect(Collectors.toList());

            for (UserModel user : users.get(0)) {
                if (Objects.equals(user.getId().toString(), userId.toString())) {
                    citiesByUser.add(city);
                }
            }
        }*/
        return citiesByUser;
    }

    public boolean deleteCity(UUID cityId) {

        final Optional<CityModel> cityModelOptional = cityRepository.findById(cityId);

        if (cityModelOptional.isPresent()) {
            cityRepository.delete(cityModelOptional.get());
            return true;
        }
        return false;

    }

}
