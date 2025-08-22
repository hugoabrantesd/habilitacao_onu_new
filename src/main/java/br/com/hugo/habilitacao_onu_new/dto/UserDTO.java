package br.com.hugo.habilitacao_onu_new.dto;

import br.com.hugo.habilitacao_onu_new.enums.Office;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.Transient;

import java.time.LocalDate;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Transient
public class UserDTO {

    private UUID id;

    private String email;

    private Boolean active;

    private Office office;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private LocalDate createdAt;

}
