package ch.supsi.minigit.backend.business;

public class InMemoryRepositoryStoreTest extends RepositoryStoreContractTest {

    @Override
    protected RepositoryStore createStore() {
        return new InMemoryRepositoryStore();
    }
}
