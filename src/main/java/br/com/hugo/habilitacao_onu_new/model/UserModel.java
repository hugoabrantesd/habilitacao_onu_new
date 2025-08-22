package br.com.hugo.habilitacao_onu_new.model;

import br.com.hugo.habilitacao_onu_new.enums.Office;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

@Entity
@NoArgsConstructor
@AllArgsConstructor
@Getter
@Setter
@ToString
@Builder
//@DynamicUpdate
public class UserModel implements UserDetails {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    @NotNull(message = "O campo senha é obrigatório")
    @NotBlank(message = "O campo senha não pode estar vazio!")
    @Size(min = 8, message = "Senha deve conter no mínimo 8 caracteres")
    private String password;

    @Column(nullable = false)
    private Boolean active;

    @Column(nullable = false)
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    @NotNull(message = "O campo 'office' é obrigatório!")
    private Office office;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private LocalDate createdAt;

    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "dd/MM/yyyy")
    private LocalDate updateddAt;

    @OneToMany(fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Perfil> perfis = new ArrayList<>();

    /*public List<Perfil> getPerfis() {
        return new ArrayList<>();
    }*/

    /* @ManyToMany(cascade = CascadeType.ALL)
    private List<OLTmodel> olts;*/

    public void setEncodePassword(String... password) {

        if (password.length > 0) {
            this.password = new BCryptPasswordEncoder().encode(String.join("", password));
        } else {
            this.password = new BCryptPasswordEncoder().encode(this.password);
        }
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        /*final Perfil perfil = Perfil
                .builder()
                .id(UUID.randomUUID())
                .office(this.office)
                .build();
        this.perfis.add(perfil);*/

        return this.perfis;
    }

    @Override
    public String getUsername() {
        return this.email;
    }

    public String getPassword() {
        return this.password;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return this.active;
    }
}
