package br.com.hugo.habilitacao_onu_new.controller;

import br.com.hugo.habilitacao_onu_new.dto.CityDTO;
import br.com.hugo.habilitacao_onu_new.model.CityModel;
import br.com.hugo.habilitacao_onu_new.service.CityService;
import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@WebMvcTest(controllers = CityController.class)
@ActiveProfiles("prod")
public class CityControllerWebTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private CityService cityService;

    @Test
    void registerCity_success() throws Exception {
        CityModel city = new CityModel();
        CityDTO dto = CityDTO.builder().cityModel(city).users(List.of()).build();
        // even with empty users, controller delegates to service; service returns true for this test
        when(cityService.registerCity(any(CityModel.class), any(List.class))).thenReturn(true);

        mockMvc.perform(post("/cidade/adicionar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new Gson().toJson(dto)))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));
    }

    @Test
    void registerCity_badRequest_onServiceFalse() throws Exception {
        CityModel city = new CityModel();
        CityDTO dto = CityDTO.builder().cityModel(city).users(List.of()).build();
        when(cityService.registerCity(any(CityModel.class), any(List.class))).thenReturn(false);

        mockMvc.perform(post("/cidade/adicionar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new Gson().toJson(dto)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void findAllCities_success() throws Exception {
        when(cityService.findAllCities()).thenReturn(Map.of("cities", List.of(), "total", 0));

        mockMvc.perform(get("/cidade/buscar"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void findCityByName_success() throws Exception {
        when(cityService.findCityByName(eq("TestCity"))).thenReturn(new CityModel());

        mockMvc.perform(get("/cidade/buscar/TestCity"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void findCityByName_badRequest_whenNull() throws Exception {
        when(cityService.findCityByName(eq("Unknown"))).thenReturn(null);
        mockMvc.perform(get("/cidade/buscar/Unknown"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteCity_success_message() throws Exception {
        UUID id = UUID.randomUUID();
        when(cityService.deleteCity(eq(id))).thenReturn(true);

        mockMvc.perform(delete("/cidade/deletar/" + id))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

    @Test
    void deleteCity_error_message() throws Exception {
        UUID id = UUID.randomUUID();
        when(cityService.deleteCity(eq(id))).thenReturn(false);

        mockMvc.perform(delete("/cidade/deletar/" + id))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }
}
