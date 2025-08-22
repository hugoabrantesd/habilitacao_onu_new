package br.com.hugo.habilitacao_onu_new.dto;

import br.com.hugo.habilitacao_onu_new.enums.Office;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.Transient;

import javax.validation.constraints.NotNull;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Transient
public class UserUpdateDTO {

    @NotNull(message = "O campo ID é obrigatório!")
    //@NotBlank(message = "O campo ID não pode estar vazio!")
    private UUID id;

    //@NotNull(message = "O campo active não pode estar vazio!")
    private Boolean active;

    //@JsonFormat(shape = JsonFormat.Shape.STRING)
    //@NotBlank(message = "O campo office não pode estar vazio!")
    private Office office;

}
