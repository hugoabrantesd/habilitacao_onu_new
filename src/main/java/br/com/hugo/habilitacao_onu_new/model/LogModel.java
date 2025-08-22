package br.com.hugo.habilitacao_onu_new.model;

import br.com.hugo.habilitacao_onu_new.security.AuthByTokenFIlter;
import lombok.*;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@ToString
@Builder
@AllArgsConstructor
public class LogModel {

    public LogModel() {
        this.time = LocalDateTime.now();
        this.userEmail = AuthByTokenFIlter.userEmailRequest;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    private String userEmail;

    private String action;

    private LocalDateTime time;

}
