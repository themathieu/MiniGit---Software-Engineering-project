package ch.supsi.minigit.frontend.di;

import ch.supsi.minigit.backend.application.CommandApplication;
import ch.supsi.minigit.backend.application.MiniGitApplication;
import ch.supsi.minigit.backend.application.PersistenceApplication;
import ch.supsi.minigit.backend.application.PreferencesApplication;
import ch.supsi.minigit.frontend.StartupCheck;
import ch.supsi.minigit.frontend.i18n.MessageProvider;
import ch.supsi.minigit.frontend.model.BuildInfoModel;
import ch.supsi.minigit.frontend.model.CommandModel;
import ch.supsi.minigit.frontend.model.PreferencesModel;
import ch.supsi.minigit.frontend.model.RepositoryModel;
import ch.supsi.minigit.frontend.model.operation.CommandOperations;
import ch.supsi.minigit.frontend.model.operation.DefaultCommandOperations;
import ch.supsi.minigit.frontend.model.operation.DefaultRepositoryOperations;
import ch.supsi.minigit.frontend.model.operation.RepositoryOperations;
import ch.supsi.minigit.frontend.model.operation.RepositoryStatePublisher;
import ch.supsi.minigit.frontend.observer.ModelEventPublisher;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;

public class ModelModule extends AbstractModule {

    @Provides
    @Singleton
    ModelEventPublisher events() {
        return new ModelEventPublisher();
    }

    @Provides
    @Singleton
    RepositoryStatePublisher repositoryState(MiniGitApplication backend, ModelEventPublisher events) {
        return new RepositoryStatePublisher(backend, events);
    }

    @Provides
    @Singleton
    RepositoryOperations repositoryOperations(MiniGitApplication backend, PersistenceApplication persistence, RepositoryStatePublisher state) {
        return new DefaultRepositoryOperations(backend, persistence, state);
    }

    @Provides
    @Singleton
    StartupCheck startupCheck(RepositoryOperations operations, MessageProvider messages) {
        return new StartupCheck(operations, messages, System.err);
    }

    @Provides
    @Singleton
    RepositoryModel repositoryModel(RepositoryOperations operations, ModelEventPublisher events) {
        return new RepositoryModel(operations, events);
    }

    @Provides
    @Singleton
    CommandOperations commandOperations(CommandApplication interpreter, RepositoryStatePublisher state) {
        return new DefaultCommandOperations(interpreter, state);
    }

    @Provides
    @Singleton
    CommandModel commandModel(CommandOperations operations, ModelEventPublisher events) {
        return new CommandModel(operations, events);
    }

    @Provides
    @Singleton
    PreferencesModel preferencesModel(PreferencesApplication preferences, ModelEventPublisher events) {
        return new PreferencesModel(preferences, events);
    }

    @Provides
    @Singleton
    BuildInfoModel buildInfoModel(MiniGitApplication backend) {
        return new BuildInfoModel(backend.buildInfo("/frontend-build.properties"), backend);
    }
}
