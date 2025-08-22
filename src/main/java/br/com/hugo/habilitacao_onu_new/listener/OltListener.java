package br.com.hugo.habilitacao_onu_new.listener;

import br.com.hugo.habilitacao_onu_new.model.OLTmodel;
import br.com.hugo.habilitacao_onu_new.repository.DesauthorizedONUdtoRepository;
import br.com.hugo.habilitacao_onu_new.service.CityService;
import br.com.hugo.habilitacao_onu_new.service.OLTservice;
import br.com.hugo.habilitacao_onu_new.threads.ThreadOLT;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.transaction.Transactional;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Component
@Profile("prod")
public class OltListener {

    private final OLTservice oltService;
    private final CityService cityService;
    private final DesauthorizedONUdtoRepository desauthorizedONUdtoRepository;

    public OltListener(OLTservice olTservice, CityService cityService, DesauthorizedONUdtoRepository desauthorizedONUdtoRepository) {
        this.oltService = olTservice;
        this.cityService = cityService;
        this.desauthorizedONUdtoRepository = desauthorizedONUdtoRepository;
    }

    @Async
    @EventListener(ApplicationStartedEvent.class)
    @Transactional
    public void feedDatabase() {
        try {
            //showVersion();
            //updateDesauthorizedONUS();
            System.out.println("\nINICIOU\n");

        } catch (Exception e) {
            System.out.println("\nERRO AO ALIMENTAR BASE DE DADOS!\n");
            e.printStackTrace();
        }
    }

    @Transactional
    public void updateDesauthorizedONUS() throws InterruptedException {

        List<OLTmodel> oltsWithSearchEnabled = oltService.findByEnableToSearch(true);

        List<ThreadOLT> threadsOLTs = loadThreads(oltsWithSearchEnabled);

        int oltsSize = oltsWithSearchEnabled.size();
        ExecutorService executor = Executors.newFixedThreadPool(oltsSize);

        while (!oltsWithSearchEnabled.isEmpty()) {

            System.out.println("\nINVOKE!");
            executor.invokeAll(threadsOLTs);
            final int actualHour = getHourNow();

            if (actualHour >= 7 && actualHour <= 18) {
                executor.awaitTermination(2, TimeUnit.MINUTES);

            } else {
                executor.awaitTermination(12, TimeUnit.HOURS);
            }

            oltsWithSearchEnabled = oltService.findByEnableToSearch(true);

            if (oltsWithSearchEnabled.size() != oltsSize) {
                executor.shutdown();

                oltsSize = oltsWithSearchEnabled.size();
                threadsOLTs = loadThreads(oltsWithSearchEnabled);
                executor = Executors.newFixedThreadPool(oltsSize);
            }
        }
        System.out.println("TERMINOU WHILE");
        executor.shutdown();
    }

    private List<ThreadOLT> loadThreads(List<OLTmodel> oltsWithSearchEnabled) {
        List<ThreadOLT> threadsOLTs = new ArrayList<>();
        for (OLTmodel olt : oltsWithSearchEnabled) {
            final String cityName = cityService.findCityByOltId(olt);
            threadsOLTs.add(new ThreadOLT(olt, desauthorizedONUdtoRepository, cityName));
        }
        return threadsOLTs;
    }

    private int getHourNow() {
        final LocalDateTime localDateTime = LocalDateTime.now();
        return localDateTime.getHour();
    }

}
