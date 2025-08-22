package br.com.hugo.habilitacao_onu_new.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.Transient;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Transient
public class OLTtoUserDTO {

    private String cityName;

    private List<OLTdto> olts;

    private Integer quantityOLTs;
}
