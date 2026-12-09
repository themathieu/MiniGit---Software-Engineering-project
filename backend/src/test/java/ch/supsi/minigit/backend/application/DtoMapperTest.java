package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.exception.DomainException;
import ch.supsi.minigit.backend.business.model.FileState;
import ch.supsi.minigit.backend.business.model.FileStatus;
import ch.supsi.minigit.backend.business.model.TextFile;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DtoMapperTest {

    @Test
    void filesBecomeFileInfosWithTheirNames() throws DomainException {
        assertEquals(List.of(new FileInfo("a.txt"), new FileInfo("b.txt")),
                DtoMapper.fileInfos(List.of(new TextFile("a.txt"), new TextFile("b.txt"))));
    }

    @Test
    void pendingStatesBecomePendingChanges() {
        assertEquals(List.of(
                        new PendingFile("a.txt", PendingChange.NEW),
                        new PendingFile("b.txt", PendingChange.MODIFIED),
                        new PendingFile("c.txt", PendingChange.REMOVED)),
                DtoMapper.pendingFiles(List.of(
                        new FileStatus("a.txt", FileState.NEW),
                        new FileStatus("b.txt", FileState.MODIFIED),
                        new FileStatus("c.txt", FileState.REMOVED))));
    }

    @Test
    void anUnchangedFileIsNeverPending() {
        assertThrows(IllegalStateException.class, () -> DtoMapper.changeOf(FileState.UNCHANGED));
    }
}
