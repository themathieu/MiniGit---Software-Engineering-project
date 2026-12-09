package ch.supsi.minigit.backend;


import ch.supsi.minigit.backend.application.*;
import ch.supsi.minigit.backend.business.*;
import ch.supsi.minigit.backend.business.interpreter.BuiltInCommands;
import ch.supsi.minigit.backend.dataaccess.PropertiesApplicationInfoDao;
import ch.supsi.minigit.backend.dataaccess.PropertiesBuildInfoDao;
import ch.supsi.minigit.backend.dataaccess.PropertiesPreferencesDao;
import ch.supsi.minigit.backend.dataaccess.filesystem.FileSystemRepositoryStore;
import ch.supsi.minigit.backend.dataaccess.format.JsonRepositoryFormat;
import com.google.inject.AbstractModule;
import com.google.inject.Provides;
import com.google.inject.Singleton;
import ch.supsi.minigit.backend.dataaccess.db.DatabaseRepositoryStore;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;

import java.nio.file.Path;

public class BackendModule extends AbstractModule {

    static final String PERSISTENCE_UNIT = "minigit-pu";
    static final Path REPOSITORIES_FOLDER = Path.of(System.getProperty("user.home"), ".minigit", "repositories");

    //DATA ACCESS
    @Provides
    @Singleton
    PreferencesDao preferencesDao() {
        return new PropertiesPreferencesDao();
    }

    @Provides
    @Singleton
    BuildInfoDao buildInfoDao() {
        return new PropertiesBuildInfoDao();
    }

    @Provides
    @Singleton
    ApplicationInfoDao applicationInfoDao() {
        return new PropertiesApplicationInfoDao();
    }

    // opens the database only at the first use (the application starts even when PostgreSQL is not running)
    @Provides
    @Singleton
    JpaManager jpaManager() {
        return new JpaManager(PERSISTENCE_UNIT);
    }

    // Strategy -> the store follows the persistence preference in use, read once at startup (cold reload)
    @Provides
    @Singleton
    RepositoryStore repositoryStore(PreferencesService preferences, JpaManager jpa) {
        return switch (preferences.getPreferences().persistence()) {
            case FILESYSTEM -> new FileSystemRepositoryStore(REPOSITORIES_FOLDER, new JsonRepositoryFormat());
            case DATABASE -> new DatabaseRepositoryStore(jpa);
        };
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
                                          VersionControlService versionControl,
                                          BuildInfoDao buildInfoDao, ApplicationInfoDao applicationInfoDao) {
        return new MiniGitApplicationImpl(repositories, files, versionControl, buildInfoDao, applicationInfoDao);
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
