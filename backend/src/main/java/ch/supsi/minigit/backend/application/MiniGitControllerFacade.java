package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.DefaultRepositoryService;
import ch.supsi.minigit.backend.business.entity.ExampleEntity;
import ch.supsi.minigit.backend.dataaccess.db.config.JpaManager;
import ch.supsi.minigit.backend.dataaccess.db.repository.ExampleDao;

public class MiniGitControllerFacade {

    // this class implements the façade design pattern
    // it is the backend's façade
    // it aggregates all backend controllers published methods and provides a unique API to the frontend
    // that is, all frontend models refer to this controller for their requests

    private static MiniGitControllerFacade myself;

    private final MiniGitApplication application;

    protected MiniGitControllerFacade() {
        this(new MiniGitApplicationImpl(new DefaultRepositoryService()));
        this.initPersistence();
    }

    //only testing purposes
    protected MiniGitControllerFacade(MiniGitApplication application) {
        this.application = application;
    }

    public OperationOutcome createRepository(String name) {
        return application.createRepository(name);
    }

    public boolean hasActiveRepository() {
        return application.hasActiveRepository();
    }

    private void initPersistence() {
        try {
            // Initializes JPA and connects to PostgreSQL Docker container (applies hbm2ddl.auto = update)
            JpaManager.getInstance();

            // Demonstrative save example:
            ExampleDao exampleDao = new ExampleDao();
            if (exampleDao.findAll().isEmpty()) {
                exampleDao.save(new ExampleEntity(
                        "Initial Example",
                        "Demonstrative record created at application startup"
                ));
                System.out.println("[Backend] PostgreSQL database connected and example record created successfully in 'examples' table.");
            } else {
                System.out.println("[Backend] PostgreSQL database connected. Table 'examples' already populated.");
            }
        } catch (Exception e) {
            System.err.println("[Backend] Unable to connect to PostgreSQL database: " + e.getMessage());
            System.err.println("[Backend] Ensure the Docker container is running with 'docker compose up -d'.");
        }
    }

    public static MiniGitControllerFacade getInstance() {
        if (myself == null) {
            myself = new MiniGitControllerFacade();
        }

        return myself;
    }

}
