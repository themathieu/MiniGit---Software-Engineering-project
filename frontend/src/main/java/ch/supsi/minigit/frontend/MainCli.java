package ch.supsi.minigit.frontend;

import ch.supsi.minigit.backend.Backend;
import ch.supsi.minigit.frontend.cli.CliMenu;
import ch.supsi.minigit.frontend.cli.ConsoleFeedbackView;
import ch.supsi.minigit.frontend.di.BackendFacadesModule;
import ch.supsi.minigit.frontend.di.CliModule;
import ch.supsi.minigit.frontend.di.I18nModule;
import ch.supsi.minigit.frontend.di.ModelModule;
import ch.supsi.minigit.frontend.observer.ModelEventPublisher;
import com.google.inject.Guice;
import com.google.inject.Injector;

public class MainCli {

    public static void main(String[] args) {
        Injector injector = Guice.createInjector(
                new BackendFacadesModule(new Backend()), new I18nModule(), new ModelModule(), new CliModule());

        if (!injector.getInstance(StartupCheck.class).passes()) {
            return;
        }
        injector.getInstance(ConsoleFeedbackView.class).subscribeTo(injector.getInstance(ModelEventPublisher.class));
        injector.getInstance(CliMenu.class).run();
    }
}
