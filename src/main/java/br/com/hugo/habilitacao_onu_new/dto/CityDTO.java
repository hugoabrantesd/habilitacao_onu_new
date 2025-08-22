package br.com.hugo.habilitacao_onu_new.dto;

import br.com.hugo.habilitacao_onu_new.model.CityModel;
import br.com.hugo.habilitacao_onu_new.model.UserModel;
import lombok.*;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class CityDTO {

    private CityModel cityModel;
    private List<UserModel> users;

}
