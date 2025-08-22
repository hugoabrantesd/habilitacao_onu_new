package br.com.hugo.habilitacao_onu_new.threads;

import br.com.hugo.habilitacao_onu_new.dto.DesauthorizedONUdto;
import br.com.hugo.habilitacao_onu_new.model.OLTmodel;
import br.com.hugo.habilitacao_onu_new.repository.DesauthorizedONUdtoRepository;
import br.com.hugo.habilitacao_onu_new.telnet.TelnetVsolution;
import lombok.AllArgsConstructor;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

@AllArgsConstructor
public class ThreadOLT implements Callable<Boolean> {

    private final OLTmodel olt;
    private final DesauthorizedONUdtoRepository desauthorizedONUrepository;

    private String cityName;

    @Override
    public Boolean call() {
        if (olt != null) {
            final TelnetVsolution telnetVsolution = new TelnetVsolution(olt);

            final List<DesauthorizedONUdto> onusFinded = telnetVsolution.getAllMACsONU(cityName);
            final List<DesauthorizedONUdto> onusDB = desauthorizedONUrepository.findByOltId(olt.getId());

            if (onusFinded != null) {

                final List<DesauthorizedONUdto> onusToUpdate;
                if (onusFinded.size() >= onusDB.size()) {

                    onusToUpdate = new ArrayList<>(onusFinded);

                    if (!onusDB.isEmpty()) {
                        onusToUpdate.removeAll(onusDB);
                    }

                    if (!onusToUpdate.isEmpty()) {
                        System.out.println("SALVOU");
                        desauthorizedONUrepository.saveAll(onusToUpdate);
                    }

                } else {

                    onusToUpdate = new ArrayList<>(onusDB);
                    onusToUpdate.removeAll(onusFinded);

                    if (!onusToUpdate.isEmpty()) {
                        desauthorizedONUrepository.deleteAll(onusToUpdate);
                    }
                }
                desauthorizedONUrepository.flush();
            }
        }
        return true;
    }
}






