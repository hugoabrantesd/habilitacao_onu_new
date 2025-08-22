package br.com.hugo.habilitacao_onu_new.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.core.Transient;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Transient
public class OLTdto {

    private String nomenclature;

    private String quantityPons;

    private String ip;

}
