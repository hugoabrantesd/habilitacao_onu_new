package br.com.hugo.habilitacao_onu_new.dto;

import lombok.*;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.Id;
import java.util.Objects;
import java.util.UUID;

@Entity
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class DesauthorizedONUdto {

    @Id
    @Column(unique = true, length = 17)
    private String mac;

    private String pon;

    private String cityName;

    private String oltIp;

    private UUID oltId;

    private int qtdOLTpons;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DesauthorizedONUdto)) return false;
        DesauthorizedONUdto onUdto = (DesauthorizedONUdto) o;
        return getQtdOLTpons() == onUdto.getQtdOLTpons()
                && getMac().equals(onUdto.getMac())
                && Objects.equals(getPon(), onUdto.getPon())
                && Objects.equals(getOltId(), onUdto.getOltId());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getMac());
    }
}
