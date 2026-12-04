package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.Backend;
import ch.supsi.minigit.frontend.cli.CliMenu;
import ch.supsi.minigit.frontend.di.BackendFacadesModule;
import ch.supsi.minigit.frontend.di.CliModule;
import ch.supsi.minigit.frontend.di.I18nModule;
import com.google.inject.Guice;

public class MainCli {

    public static void main(String[] args) {
        Guice.createInjector(new BackendFacadesModule(new Backend()), new I18nModule(), new CliModule())
                .getInstance(CliMenu.class)
                .run();
    }

}