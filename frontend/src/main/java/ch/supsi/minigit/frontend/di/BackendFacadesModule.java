package ch.supsi.minigit.frontend.di;

import ch.supsi.minigit.backend.Backend;
import ch.supsi.minigit.backend.application.CommandApplication;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.PersistenceApplication;
import ch.supsi.minigit.backend.application.PreferencesApplication;
import com.google.inject.AbstractModule;

import java.util.Objects;

// the bridge between the two injectors: the frontend sees only the facades given by the backend
public class BackendFacadesModule extends AbstractModule {

    private final Backend backend;

    public BackendFacadesModule(Backend backend) {
        this.backend = Objects.requireNonNull(backend, "backend cannot be null");
    }

    @Override
    protected void configure() {
        bind(MiniGitApplication.class).toInstance(this.backend.miniGit());
        bind(CommandApplication.class).toInstance(this.backend.commands());
        bind(PreferencesApplication.class).toInstance(this.backend.preferences());
        bind(PersistenceApplication.class).toInstance(this.backend.persistence());
    }
}