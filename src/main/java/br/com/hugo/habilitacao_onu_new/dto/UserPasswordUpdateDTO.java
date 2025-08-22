package br.com.hugo.habilitacao_onu_new.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.Transient;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Transient
public class UserPasswordUpdateDTO {

    @NotNull(message = "O campo 'Id' é obrigatório!")
    private UUID id;

    @NotNull(message = "O campo 'oldPassword' é obrigatório!")
    @NotBlank(message = "O campo 'oldPassword' não pode estar vazio!")
    private String oldPassword;

    @NotNull(message = "O campo 'newPassword' é obrigatório!")
    @NotBlank(message = "O campo 'newPassword' não pode estar vazio!")
    @Size(min = 8, message = "A nova senha deve conter no mínimo 8 caracteres!")
    private String newPassword;

}
