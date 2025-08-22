package br.com.hugo.habilitacao_onu_new.model;

import lombok.*;

import javax.persistence.*;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@Builder
@ToString
@NoArgsConstructor
@AllArgsConstructor
public class OLTmodel {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @NotNull(message = "O campo (nomenclature) é obrigatório")
    @NotBlank(message = "O campo (nomenclature) é obrigatório")
    @Column(nullable = false, unique = true)
    private String nomenclature;

    @NotNull(message = "O campo (IP) é obrigatório")
    @NotBlank(message = "O campo (IP) é obrigatório")
    @Column(nullable = false, unique = true)
    private String ip;

    @NotNull(message = "O campo (acessPoint) é obrigatório")
    @NotBlank(message = "O campo (acessPoint) é obrigatório")
    @Column(nullable = false)
    private String acessPoint;

    @NotNull(message = "O campo (port) é obrigatório")
    @Column(nullable = false)
    private Integer port;

    @NotNull(message = "O campo (oltModel) é obrigatório")
    @NotBlank(message = "O campo (oltModel) é obrigatório")
    @Column(nullable = false)
    private String oltModel;

    @NotNull(message = "O campo (quantityPons) é obrigatório")
    @Column(nullable = false)
    private Integer quantityPons;

    @NotNull(message = "O campo (initialVlan) é obrigatório")
    @Column(nullable = false)
    private Integer initialVlan;

    @NotNull(message = "O campo (vlanTV) é obrigatório")
    @Column(nullable = false)
    private Integer vlanTV;

    @NotNull(message = "O campo (userName) é obrigatório")
    @NotBlank(message = "O campo (userName) é obrigatório")
    @Column(nullable = false)
    private String userName;

    @NotNull(message = "O campo (password) é obrigatório")
    @NotBlank(message = "O campo (password) é obrigatório")
    @Column(nullable = false)
    private String password;

    @NotNull(message = "O campo (enableToSearch) é obrigatório")
    @Column(nullable = false)
    private Boolean enableToSearch;

    //@ElementCollection(fetch = FetchType.EAGER)
    @ManyToMany(cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<UserModel> users;

}







