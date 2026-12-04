package ch.supsi.minigit.backend;


import ch.supsi.minigit.backend.application.*;
import ch.supsi.minigit.backend.business.*;
import ch.supsi.minigit.backend.business.interpreter.BuiltInCommands;
import ch.supsi.minigit.backend.dataaccess.PreferencesDao;
import ch.supsi.minigit.backend.dataaccess.PropertiesPreferencesDao;
import ch.supsi.minigit.backend.dataaccess.filesystem.FileSystemRepositoryStore;
import ch.supsi.minigit.backend.dataaccess.format.JsonRepositoryFormat;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;

import java.nio.file.Path;

public class BackendModule extends AbstractModule {

    //DATA ACCESS
    @Provides
    @Singleton
    PreferencesDao preferencesDao() {
        return new PropertiesPreferencesDao();
    }

    @Provides
    @Singleton
    RepositoryStore repositoryStore() {
        return new FileSystemRepositoryStore(Path.of(System.getProperty("user.home"), ".minigit", "repositories"), new JsonRepositoryFormat());
    }


    //BUSINESS
    @Provides
    @Singleton
    RepositoryService repositoryService() {
        return new DefaultRepositoryService();
    }

    @Provides
    @Singleton
    FileService fileService(RepositoryService repositories) {
        return new DefaultFileService(repositories);
    }

    @Provides
    @Singleton
    VersionControlService versionControlService(RepositoryService repositories) {
        return new DefaultVersionControlService(repositories);
    }

    @Provides
    @Singleton
    PreferencesService preferencesService(PreferencesDao preferences) {
        return new DefaultPreferencesService(preferences);
    }

    @Provides
    @Singleton
    PersistenceService persistenceService(RepositoryService repositories, RepositoryStore store) {
        return new DefaultPersistenceService(repositories, store);
    }


    //APPLICATION
    @Provides
    @Singleton
    MiniGitApplication miniGitApplication(RepositoryService repositories, FileService files,
                                          VersionControlService versionControl) {
        return new MiniGitApplicationImpl(repositories, files, versionControl);
    }

    @Provides
    @Singleton
    CommandApplication commandApplication(FileService files, VersionControlService versionControl) {
        return new CommandApplicationImpl(BuiltInCommands.interpreter(files, versionControl));
    }

    @Provides
    @Singleton
    PreferencesApplication preferencesApplication(PreferencesService preferences) {
        return new PreferencesApplicationImpl(preferences);
    }

    @Provides
    @Singleton
    PersistenceApplication persistenceApplication(RepositoryService repositories, PersistenceService persistence) {
        return new PersistenceApplicationImpl(repositories, persistence);
    }




}
