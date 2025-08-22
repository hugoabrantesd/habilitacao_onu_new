package br.com.hugo.habilitacao_onu_new.repository;

import br.com.hugo.habilitacao_onu_new.model.OLTmodel;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.UUID;

@Profile(value = {"test", "prod"})
public interface OLTrepository extends JpaRepository<OLTmodel, UUID> {

    @Query("SELECT o FROM OLTmodel o WHERE o.ip = :ip")
    OLTmodel getOLTfromIP(String ip);

    @Modifying
    @Query("DELETE FROM DesauthorizedONUdto d where d.oltId =: idOlt")
    void deleteDesauthorizedONUdtoByIdIn(UUID idOlt);

    List<OLTmodel> findByEnableToSearch(Boolean enableToSearch);

}
