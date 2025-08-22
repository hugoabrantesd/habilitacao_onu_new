package br.com.hugo.habilitacao_onu_new.repository;

import br.com.hugo.habilitacao_onu_new.model.LogModel;
import org.springframework.context.annotation.Profile;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

@Profile(value = {"test", "prod"})
public interface LogRepository extends JpaRepository<LogModel, UUID> {
}
