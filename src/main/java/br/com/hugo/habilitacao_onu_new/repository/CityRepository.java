package br.com.hugo.habilitacao_onu_new.repository;

import br.com.hugo.habilitacao_onu_new.model.CityModel;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

@Profile(value = {"test", "prod"})
public interface CityRepository extends JpaRepository<CityModel, UUID> {

    CityModel findByName(String name);

    /*@Query("SELECT ci.name FROM CityModel ci WHERE ci.oltsId =: oltId")
    Object findCityNameByOltId(UUID oltId);*/


    @Query(nativeQuery = true, value = "SELECT name FROM city_model city WHERE city.id = (SELECT ci.city_model_id FROM city_model_olts_id ci WHERE olts_id = :oltId)")
    String findCityByOltId(@Param("oltId") UUID oltId);

}
