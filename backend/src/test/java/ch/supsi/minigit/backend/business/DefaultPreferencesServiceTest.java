package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.Language;
import ch.supsi.minigit.backend.business.model.PersistenceType;
import ch.supsi.minigit.backend.business.model.Preferences;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DefaultPreferencesServiceTest {

    private static final Preferences ITALIAN = new Preferences(Language.IT, PersistenceType.DATABASE);

    private static PreferencesDao daoLoading(Preferences preferences) {
        PreferencesDao dao = mock(PreferencesDao.class);
        when(dao.load()).thenReturn(preferences);
        return dao;
    }

    @Test
    void thePreferencesAreLoadedOnceWhenTheServiceIsCreated() {
        PreferencesDao dao = daoLoading(ITALIAN);

        PreferencesService service = new DefaultPreferencesService(dao);

        assertEquals(ITALIAN, service.getPreferences());
        assertEquals(ITALIAN, service.getPreferences());
        verify(dao).load();
        verifyNoMoreInteractions(dao);
    }

    @Test
    void beforeASaveTheSavedPreferencesAreTheLoadedOnes() {
        PreferencesService service = new DefaultPreferencesService(daoLoading(ITALIAN));

        assertEquals(ITALIAN, service.getSavedPreferences());
    }

    @Test
    void savingWritesThePreferencesButKeepsTheOnesInUse() throws Exception {
        PreferencesDao dao = daoLoading(Preferences.defaults());
        PreferencesService service = new DefaultPreferencesService(dao);

        service.save(ITALIAN);

        verify(dao).save(ITALIAN);
        assertEquals(ITALIAN, service.getSavedPreferences());
        assertEquals(Preferences.defaults(), service.getPreferences());
    }

    @Test
    void aWriteErrorBecomesADomainErrorAndChangesNothing() throws Exception {
        PreferencesDao dao = daoLoading(Preferences.defaults());
        IOException diskFull = new IOException("disk full");
        doThrow(diskFull).when(dao).save(ITALIAN);
        PreferencesService service = new DefaultPreferencesService(dao);

        DomainException e = assertThrows(DomainException.class, () -> service.save(ITALIAN));

        assertEquals(PreferencesService.SAVE_FAILED_KEY, e.getMessageKey());
        assertSame(diskFull, e.getCause());
        assertEquals(Preferences.defaults(), service.getSavedPreferences());
    }

    @Test
    void nullArgumentsAreRejected() {
        assertThrows(NullPointerException.class, () -> new DefaultPreferencesService(null));
        PreferencesService service = new DefaultPreferencesService(daoLoading(Preferences.defaults()));
        assertThrows(NullPointerException.class, () -> service.save(null));
    }
}