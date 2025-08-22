package br.com.hugo.habilitacao_onu_new.service;

import br.com.hugo.habilitacao_onu_new.model.LogModel;
import br.com.hugo.habilitacao_onu_new.repository.LogRepository;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Service;

@Service
@Profile(value = {"test", "prod"})
public class LogService {

    private final LogRepository logRepository;

    public LogService(LogRepository logRepository) {
        this.logRepository = logRepository;
    }

    public void saveLog(LogModel log) {
        logRepository.save(log);
        logRepository.flush();

    }

}
