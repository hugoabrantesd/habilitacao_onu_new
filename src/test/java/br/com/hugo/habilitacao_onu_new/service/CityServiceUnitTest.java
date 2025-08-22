package br.com.hugo.habilitacao_onu_new.service;

import br.com.hugo.habilitacao_onu_new.enums.Office;
import br.com.hugo.habilitacao_onu_new.model.CityModel;
import br.com.hugo.habilitacao_onu_new.model.OLTmodel;
import br.com.hugo.habilitacao_onu_new.model.UserModel;
import br.com.hugo.habilitacao_onu_new.repository.CityRepository;
import br.com.hugo.habilitacao_onu_new.security.AuthByTokenFIlter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class CityServiceUnitTest {

    private CityRepository cityRepository;
    private OLTservice oltService;
    private UserService userService;
    private CityService cityService;

    @BeforeEach
    void setUp() {
        cityRepository = mock(CityRepository.class);
        oltService = mock(OLTservice.class);
        userService = mock(UserService.class);
        cityService = new CityService(cityRepository, oltService, userService);
    }

    @Test
    void findCitiesByUser_filtersCorrectly() {
        UUID userId = UUID.randomUUID();
        UserModel user = new UserModel();
        user.setId(userId);

        OLTmodel olt1 = new OLTmodel();
        olt1.setUsers(new ArrayList<>(List.of(user)));
        CityModel city1 = new CityModel();
        city1.setName("City1");
        city1.setOlts(List.of(olt1));

        OLTmodel olt2 = new OLTmodel();
        olt2.setUsers(new ArrayList<>()); // no users
        CityModel city2 = new CityModel();
        city2.setName("City2");
        city2.setOlts(List.of(olt2));

        when(cityRepository.findAll()).thenReturn(List.of(city1, city2));

        Set<CityModel> result = cityService.findCitiesByUser(userId);
        assertEquals(1, result.size());
        assertTrue(result.iterator().next().getName().equals("City1"));
    }

    @Test
    void findAllCities_adminGetsAll() {
        // Arrange: admin user
        AuthByTokenFIlter.userEmailRequest = "admin@test.com";
        UserModel admin = new UserModel();
        admin.setOffice(Office.ADMIN);
        when(userService.getUserByEmail("admin@test.com")).thenReturn(admin);

        CityModel c = new CityModel();
        c.setName("X");
        when(cityRepository.findAll()).thenReturn(List.of(c));

        Map<String, Object> response = cityService.findAllCities();
        assertEquals(1, response.get("total"));
        assertTrue(response.containsKey("cities"));
    }

    @Test
    void deleteCity_true_whenExists() {
        UUID id = UUID.randomUUID();
        CityModel c = new CityModel();
        when(cityRepository.findById(id)).thenReturn(Optional.of(c));

        boolean deleted = cityService.deleteCity(id);
        assertTrue(deleted);
        verify(cityRepository).delete(c);
    }

    @Test
    void deleteCity_false_whenNotExists() {
        UUID id = UUID.randomUUID();
        when(cityRepository.findById(id)).thenReturn(Optional.empty());

        boolean deleted = cityService.deleteCity(id);
        assertFalse(deleted);
        verify(cityRepository, never()).delete(any());
    }
}
