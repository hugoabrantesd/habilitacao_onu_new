package br.com.hugo.habilitacao_onu_new.model;

import lombok.*;

import java.util.UUID;

@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
public class ONUmodel {

    private String mac;
    private String cityName;
    private String nameClient;
    private String description;
    private Integer codeClient;
    private Boolean vlanTV;
    private String pon;
    private UUID oltId;
    private Double signal;
    private String status;

    /*public static ONUmodel fromMap(Map<String, Object> data) {
        return new ONUmodel(
                data.get("mac").toString(),
                "",
                "",
                data.get("description").toString(),
                0,
                false,
                data.get("pon").toString(), UUID.fromString(""));
    }*/

    @Override
    public String toString() {
        return "ONUmodel{" +
                "mac='" + mac + '\'' +
                ", description='" + description + '\'' +
                ", pon='" + pon + '\'' +
                ", signal=" + signal +
                ", status=" + status +
                '}';
    }
}
