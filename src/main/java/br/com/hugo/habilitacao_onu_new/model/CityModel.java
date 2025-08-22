package br.com.hugo.habilitacao_onu_new.model;

import lombok.*;

import javax.persistence.*;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@ToString
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CityModel {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name;

    /*@ElementCollection
    @Column(nullable = false)
    private List<UUID> usersId;*/

    //@ElementCollection(fetch = FetchType.EAGER)
    @Column(nullable = false, unique = true)
    @OneToMany(cascade = CascadeType.ALL)
    @ToString.Exclude
    private List<OLTmodel> olts;

}
