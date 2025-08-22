package br.com.hugo.habilitacao_onu_new.controller;

import br.com.hugo.habilitacao_onu_new.dto.UserDTO;
import br.com.hugo.habilitacao_onu_new.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Profile;
import org.springframework.http.MediaType;
import org.springframework.test.context.junit.jupiter.SpringExtension;
import org.springframework.test.web.servlet.MockMvc;

import java.util.ArrayList;
import java.util.UUID;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(SpringExtension.class)
@WebMvcTest(UserController.class)
@Profile("test")
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userServiceMock;

    @Test
    public void shouldReturnAuser() throws Exception {
        var userId = UUID.fromString("1d8f9c08-d6e5-4314-98dc-c27c331ba8de");

        when(userServiceMock.getUserById(userId))
                .thenReturn(new UserDTO());

        mockMvc.perform(get(String.format("/usuario/buscar/%s", userId)))
                .andDo(System.out::println)
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));

    }

    @Test
    public void shouldReturnAllUsers() throws Exception {

        when(userServiceMock.getAllUsers())
                .thenReturn(new ArrayList<>());

        mockMvc.perform(get("/usuario/buscar-todos"))
                .andDo(System.out::println)
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON));
    }

}
