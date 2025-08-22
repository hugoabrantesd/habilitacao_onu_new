package br.com.hugo.habilitacao_onu_new.controller;

import br.com.hugo.habilitacao_onu_new.dto.CityDTO;
import br.com.hugo.habilitacao_onu_new.dto.DesauthorizedONUdto;
import br.com.hugo.habilitacao_onu_new.enums.ONUactions;
import br.com.hugo.habilitacao_onu_new.model.OLTmodel;
import br.com.hugo.habilitacao_onu_new.model.ONUmodel;
import br.com.hugo.habilitacao_onu_new.service.OLTservice;
import com.google.gson.Gson;
import com.google.gson.internal.LinkedTreeMap;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

@RestController
@RequestMapping(value = "/olt")
@Profile(value = {"test", "prod"})
public class OLTcontroller {

    private final OLTservice olTservice;

    public OLTcontroller(OLTservice olTservice) {
        this.olTservice = olTservice;
    }

    @PostMapping(value = "/adicionar-olt")
    public ResponseEntity<Object> addOLT(@RequestBody OLTmodel oltModel) {

        final boolean oltAdded = olTservice.save(oltModel);

        if (oltAdded) {
            return ResponseEntity.ok().body("Sucesso");
        }
        return ResponseEntity.badRequest().body("Erro!");
    }

    @GetMapping(value = "/buscar/{nomeCidade}")
    public ResponseEntity<Object> buscarOLTporNomeCidade(@PathVariable String nomeCidade) {

        final List<OLTmodel> olTmodel = olTservice.findOLTfromCity(nomeCidade);

        return ResponseEntity.ok().body(Objects.requireNonNullElse(olTmodel, "[]"));
    }

    @GetMapping(value = "/buscar-habilitadas")
    public ResponseEntity<Object> findByEnableToSearch() {

        final List<String> citiesName = olTservice.findByEnableToSearchFromAllCities();

        return ResponseEntity.ok().body(Objects.requireNonNullElse(citiesName, "[]"));
    }

    @PatchMapping(value = "/atualizar")
    public ResponseEntity<Object> updateOLT(@Valid @RequestBody OLTmodel oltModel) {

        final boolean oltUpdated = olTservice.updateOLT(oltModel);

        if (oltUpdated) {
            return ResponseEntity.ok().body("Sucesso");
        }
        return ResponseEntity.badRequest().body("Erro!");
    }

    @GetMapping(value = "/buscar-macs/{cityName}")
    public ResponseEntity<Object> buscarMACsONUs(@PathVariable String cityName) throws InterruptedException, IOException {

        final LinkedTreeMap<String, List<DesauthorizedONUdto>> macsFinded = olTservice.getAllONUs(cityName);

        if (macsFinded != null && !macsFinded.isEmpty()) {
            return ResponseEntity.ok().body(macsFinded);
        }

        return ResponseEntity.badRequest().body("Erro");
    }

    @GetMapping(value = "/buscar-macs-from-ip/{ip}")
    public ResponseEntity<Object> getAllONUsFromSpecificOLT(@PathVariable String ip) throws Exception {
        final LinkedTreeMap<String, List<DesauthorizedONUdto>> macsFinded = olTservice.getAllONUsFromSpecificOLT(ip);

        if (macsFinded != null && !macsFinded.isEmpty()) {
            return ResponseEntity.ok().body(macsFinded);
        }

        return ResponseEntity.badRequest().body("Erro");
    }

    @PostMapping(value = "/vincular-onu", consumes = "application/json")
    public ResponseEntity<Object> registerOnu(@RequestBody ONUmodel onuModel) throws Exception {
        final boolean onuLinked = olTservice.linkONU(onuModel);

        if (onuLinked) {
            return ResponseEntity.ok().body("Sucesso");
        }
        return ResponseEntity.badRequest().body("Erro!");
    }

    @PostMapping(value = "/reiniciar-ou-desvincular-onu", consumes = "application/json")
    public ResponseEntity<Object> unauthONU(@RequestBody String jsonData) throws Exception {
        final Map<String, Object> data = new Gson().fromJson(jsonData, Map.class);
        final String ponReceived = data.get("pon").toString();
        final String ipOLT = data.get("ipOLT").toString();
        final String onuAction = data.get("action").toString();

        if (!ponReceived.isEmpty() && !ipOLT.isEmpty() && !onuAction.isEmpty()) {

            ONUactions onuActionType = ONUactions.REBOOT;
            if (onuAction.toUpperCase(Locale.ROOT).equals(ONUactions.UNAUTH.name())) {
                onuActionType = ONUactions.UNAUTH;
            }

            final boolean onuUnauthorized = olTservice.rebootORunauthONU(ponReceived, ipOLT, onuActionType);

            if (onuUnauthorized) {
                return ResponseEntity.ok().body("Sucesso");
            }
            return ResponseEntity.badRequest().body("Erro!");
        }
        return ResponseEntity.badRequest().body("Dados inválidos!");
    }

    @PostMapping(value = "/adicionar-usuario")
    public ResponseEntity<Object> registerUser(@RequestBody CityDTO cityDTO) {
        try {
            Boolean userRegistered = olTservice.registerUser(cityDTO.getCityModel().getId(), cityDTO.getUsers());
            if (userRegistered != null) {
                if (userRegistered) {
                    return ResponseEntity.ok().body("Sucesso!");
                } else {
                    return ResponseEntity.badRequest().body("Não foi possível cadastrar o usuário!");
                }
            }
            return ResponseEntity.badRequest().body("Erro!");
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().body("Erro!");
        }
    }

    @DeleteMapping(value = "/deletar-usuario")
    public ResponseEntity<Object> deleteUser(@RequestBody Map<String, Object> data) {
        final UUID cityId = UUID.fromString(data.get("cityId").toString());
        final UUID userId = UUID.fromString(data.get("userId").toString());

        return ResponseEntity.ok().body(olTservice.deleteUserFromOlT(cityId, userId));
    }

}
