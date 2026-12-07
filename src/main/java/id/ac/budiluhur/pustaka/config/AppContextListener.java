package id.ac.budiluhur.pustaka.config;

import id.ac.budiluhur.pustaka.service.PeminjamanService;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@WebListener
public class AppContextListener implements ServletContextListener {

    private ScheduledExecutorService scheduler;

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        Database.init();
        AdminBootstrap.ensure(sce.getServletContext());

        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "pustaka-overdue-refresh");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(() -> {
            try {
                new PeminjamanService().refreshTerlambat();
            } catch (Exception e) {
                sce.getServletContext().log("Gagal memperbarui status keterlambatan", e);
            }
        }, 1, 60, TimeUnit.MINUTES);

        sce.getServletContext().log("PUSTAKA KAMPUS siap. Database: " + Database.getJdbcUrl());
    }

    @Override
    public void contextDestroyed(ServletContextEvent sce) {
        if (scheduler != null) {
            scheduler.shutdownNow();
        }
        Database.shutdown();
        sce.getServletContext().log("PUSTAKA KAMPUS dihentikan.");
    }
}
