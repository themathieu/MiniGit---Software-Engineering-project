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

    // fully qualified: a bare Module would resolve to java.lang.Module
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
