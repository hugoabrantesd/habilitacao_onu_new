package br.com.hugo.habilitacao_onu_new.repository;

import br.com.hugo.habilitacao_onu_new.dto.DesauthorizedONUdto;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

@Profile(value = {"test", "prod"})
public interface DesauthorizedONUdtoRepository extends JpaRepository<DesauthorizedONUdto, String> {

    //@Query("SELECT d FROM DesauthorizedONUdto d WHERE d.oltId =: oltId")
    //List<DesauthorizedONUdto> findByOLTid(UUID oltId);

    List<DesauthorizedONUdto> findByOltId(UUID oltId);

   /* @Modifying
    @Query("DELETE FROM DesauthorizedONUdto d WHERE d.mac =: mac")
    void deleteByMac(String mac);*/

    //void deleteAllByOltId(UUID oltId);

}
