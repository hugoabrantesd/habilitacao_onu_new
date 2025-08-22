package br.com.hugo.habilitacao_onu_new.controller;

import br.com.hugo.habilitacao_onu_new.dto.CityDTO;
import br.com.hugo.habilitacao_onu_new.model.CityModel;
import br.com.hugo.habilitacao_onu_new.service.CityService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping(value = "/cidade")
@Profile("test")
public class CityControllerTest {

    private final CityService cityService;

    public CityControllerTest(CityService cityService) {
        this.cityService = cityService;
    }

    @PostMapping(value = "/adicionar")
    public ResponseEntity<Object> registerCity(@RequestBody CityDTO cityDTO) {
        final boolean cityRegistered = cityService.registerCity(cityDTO.getCityModel(), cityDTO.getUsers());
        if (cityRegistered) {
            return ResponseEntity.ok().body(true);
        }
        return ResponseEntity.badRequest().body("Erro!");
    }

    @GetMapping(value = "/buscar")
    public ResponseEntity<Object> findAllCities() {
        final Map<String, Object> citiesFinded = cityService.findAllCities();
        if (citiesFinded != null) {
            return ResponseEntity.ok().body(citiesFinded);
        }
        return ResponseEntity.badRequest().body(Map.of("message", "Erro!"));
    }

    @GetMapping(value = "/buscar/{name}")
    public ResponseEntity<Object> findCityByName(@PathVariable String name) {
        final CityModel city = cityService.findCityByName(name);
        if (city != null) {
            return ResponseEntity.ok().body(city);
        }
        return ResponseEntity.badRequest().body(Map.of("message", "Erro!"));
    }

}
