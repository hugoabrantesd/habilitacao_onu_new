package br.com.hugo.habilitacao_onu_new.service;

import br.com.hugo.habilitacao_onu_new.enums.Office;
import br.com.hugo.habilitacao_onu_new.model.UserModel;
import br.com.hugo.habilitacao_onu_new.utils.HTTPCodes;
import com.google.gson.Gson;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;

import java.net.URI;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;

@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@RunWith(SpringRunner.class)
public class UserServiceTest {
    @Autowired
    private UserService userService;

    @Autowired
    private MockMvc mockMvc;

    @Test
    public void shouldReturnAuser() {
        var user = userService.getUserByEmail("hugoabrantesd@gmail.com");
        //System.out.println(user);
        assertNotNull(user);
    }

    @Test
    public void shouldReturnAllUsers() {
        var users = userService.getAllUsers();
        assertNotNull(users);
        assertFalse(users.isEmpty());
    }

    @Test
    public void shouldReturnTrueWhenRegisteringUser() throws Exception {

        var uri = new URI("/usuario/cadastrar");

        var userModel = UserModel
                .builder()
                .email("teste@gmail.com")
                .password("12345678")
                .office(Office.ADMIN)
                .build();

        mockMvc.perform(
                MockMvcRequestBuilders.post(uri)
                        .content(new Gson().toJson(userModel))
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(MockMvcResultMatchers
                .status()
                .is(HTTPCodes.CREATED)
        );
    }

    @Test
    public void shouldReturn204WhenDeletingExistingUser() throws Exception {
        var uri = new URI("/usuario/deletar-por-email");

        mockMvc.perform(
                MockMvcRequestBuilders.delete(uri)
                        .content("teste@gmail.com")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(MockMvcResultMatchers
                .status()
                .is(HTTPCodes.NO_CONTENT)
        );
    }

    @Test
    public void shouldReturn400WhenDeletingNonExistingUser() throws Exception {
        var uri = new URI("/usuario/deletar-por-email");

        mockMvc.perform(
                MockMvcRequestBuilders.delete(uri)
                        .content("teste@gmail.com")
                        .contentType(MediaType.APPLICATION_JSON)
        ).andExpect(MockMvcResultMatchers
                .status()
                .is(HTTPCodes.BAD_REQUEST)
        );
    }

}
