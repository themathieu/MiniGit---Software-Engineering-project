package ch.supsi.minigit.backend;

import ch.supsi.minigit.backend.application.CommandApplication;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.PersistenceApplication;
import ch.supsi.minigit.backend.application.PreferencesApplication;
import com.google.inject.Guice;
import com.google.inject.Injector;

public final class Backend {

    private final Injector injector;

    public Backend() {
        this(new BackendModule());
    }

    // ho dovuto specificare com.google.inject perchè di default prende java.lang
    public Backend(com.google.inject.Module... modules) {
        this.injector = Guice.createInjector(modules);
    }

    public MiniGitApplication miniGit() {
        return this.injector.getInstance(MiniGitApplication.class);
    }

    public CommandApplication commands() {
        return this.injector.getInstance(CommandApplication.class);
    }

    public PreferencesApplication preferences() {
        return this.injector.getInstance(PreferencesApplication.class);
    }

    public PersistenceApplication persistence() {
        return this.injector.getInstance(PersistenceApplication.class);
    }




}
