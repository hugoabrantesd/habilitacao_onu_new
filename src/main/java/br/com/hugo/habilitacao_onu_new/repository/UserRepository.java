package br.com.hugo.habilitacao_onu_new.repository;

import br.com.hugo.habilitacao_onu_new.model.UserModel;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

@Profile(value = {"test", "prod"})
public interface UserRepository extends JpaRepository<UserModel, UUID> {

    Optional<UserModel> findByEmail(String emamil);

}
