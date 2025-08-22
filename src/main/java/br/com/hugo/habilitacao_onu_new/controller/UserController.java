package br.com.hugo.habilitacao_onu_new.controller;

import br.com.hugo.habilitacao_onu_new.dto.UserDTO;
import br.com.hugo.habilitacao_onu_new.dto.UserPasswordUpdateDTO;
import br.com.hugo.habilitacao_onu_new.dto.UserUpdateDTO;
import br.com.hugo.habilitacao_onu_new.model.UserModel;
import br.com.hugo.habilitacao_onu_new.service.UserService;
import br.com.hugo.habilitacao_onu_new.utils.HTTPCodes;
import com.google.gson.Gson;
import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping(value = "/usuario")
@Profile(value = {"test", "prod"})
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    private String buildJsonMessage(String message) {
        return new Gson().toJson(Map.of("message", message));
    }

    @PostMapping(value = "/cadastrar")
    public ResponseEntity<Object> registerUser(
            @Valid @RequestBody UserModel userModel,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getFieldErrors().get(0).getDefaultMessage());
        }

        final boolean userRegistered = userService.registerUser(userModel);

        //System.out.println("office: " + userModel.getOffice().getValue());

        if (userRegistered) {
            return ResponseEntity.status(HTTPCodes.CREATED).body(buildJsonMessage("Cadastro realizado!"));
        }
        final String messageError = buildJsonMessage("Erro!");
        return ResponseEntity.badRequest().body(messageError);
    }

    @GetMapping(value = "/buscar-todos")
    public ResponseEntity<Object> buscarTodos() {
        final List<UserModel> users = userService.getAllUsers();

        return ResponseEntity.ok().body(users);
    }

    @GetMapping(value = "/buscar/{id}")
    public ResponseEntity<Object> findById(@PathVariable UUID id) {
        final UserDTO user = userService.getUserById(id);

        if (user != null) {
            //System.out.println("PERFIS: " + user.getPerfis());
            return ResponseEntity.ok().body(user);
        }
        return ResponseEntity.badRequest().body(buildJsonMessage("Usuário não encontrado!"));
    }

    @PatchMapping(value = "/atualizar")
    public ResponseEntity<Object> updateUser(
            @Valid @RequestBody UserUpdateDTO userUpdateDTO,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getFieldErrors().get(0).getDefaultMessage());
        }

        final boolean userUpdated = userService.updateUser(userUpdateDTO);

        if (userUpdated) {
            return ResponseEntity.status(HTTPCodes.NO_CONTENT).body("Usuário atualizado com sucesso!");
        }
        return ResponseEntity.badRequest().body(buildJsonMessage("Usuário não encontrado!"));
    }

    @PatchMapping(value = "/atualizar-senha")
    public ResponseEntity<Object> updateUserPassword(
            @Valid @RequestBody UserPasswordUpdateDTO userPasswordUpdateDTO,
            BindingResult bindingResult) {

        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getFieldErrors().get(0).getDefaultMessage());
        }

        final Boolean userUpdated = userService.updatePassword(userPasswordUpdateDTO);

        if (userUpdated != null && userUpdated) {
            return ResponseEntity.status(HTTPCodes.NO_CONTENT).body("Senha atualizada com sucesso!");
        } else if (Boolean.FALSE.equals(userUpdated)) {
            return ResponseEntity.badRequest().body(buildJsonMessage("Senha antiga inválida!"));
        }
        return ResponseEntity.badRequest().body(buildJsonMessage("Usuário não encontrado!"));
    }

    @DeleteMapping(value = "/deletar/{id}")
    public ResponseEntity<Object> deleteUser(@PathVariable UUID id) {
        final boolean userDeleted = userService.deleteUser(id);

        if (userDeleted) {
            return ResponseEntity.status(HTTPCodes.NO_CONTENT).body("");
        }
        return ResponseEntity.badRequest().body(buildJsonMessage("Erro!"));
    }

    @DeleteMapping(value = "/deletar-por-email")
    public ResponseEntity<Object> deleteUserByEmail(@RequestBody String email) {
        final boolean userDeleted = userService.deleteUserByEmail(email);

        if (userDeleted) {
            return ResponseEntity.status(HTTPCodes.NO_CONTENT).body("");
        }
        return ResponseEntity.badRequest().body(buildJsonMessage("Erro!"));
    }

}
