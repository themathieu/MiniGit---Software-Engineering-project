package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.model.Language;
import ch.supsi.minigit.backend.business.model.PersistenceType;
import ch.supsi.minigit.backend.business.model.Preferences;
import ch.supsi.minigit.backend.dataaccess.PreferencesDao;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DefaultPreferencesServiceTest {

    @Test
    void thePreferencesAreLoadedOnceWhenTheServiceIsCreated() {
        Preferences saved = new Preferences(Language.IT, PersistenceType.DATABASE);
        PreferencesDao dao = mock(PreferencesDao.class);
        when(dao.load()).thenReturn(saved);

        PreferencesService service = new DefaultPreferencesService(dao);

        assertEquals(saved, service.getPreferences());
        assertEquals(saved, service.getPreferences());
        verify(dao).load();
        verifyNoMoreInteractions(dao);
    }

    @Test
    void aNullDaoIsRejected() {
        assertThrows(NullPointerException.class, () -> new DefaultPreferencesService(null));
    }
}