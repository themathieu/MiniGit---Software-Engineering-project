package ch.supsi.minigit.frontend.controller;

import ch.supsi.minigit.frontend.model.FileEventHandler;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

class FileControllerTest {

    @Test
    void createNewFileAsksTheModelWithTheSameName() {
        FileEventHandler model = mock(FileEventHandler.class);
        FileController controller = new FileController(model);

        controller.createNewFile("a.txt");

        verify(model).createNewFile("a.txt");
        verifyNoMoreInteractions(model);
    }

    @Test
    void deleteFileAsksTheModelWithTheSameName() {
        FileEventHandler model = mock(FileEventHandler.class);
        FileController controller = new FileController(model);

        controller.deleteFile("a.txt");

        verify(model).deleteFile("a.txt");
        verifyNoMoreInteractions(model);
    }

    @Test
    void selectFileAsksTheModelWithTheSameName() {
        FileEventHandler model = mock(FileEventHandler.class);
        FileController controller = new FileController(model);

        controller.selectFile("a.txt");

        verify(model).selectFile("a.txt");
        verifyNoMoreInteractions(model);
    }

    @Test
    void editFileAsksTheModel() {
        FileEventHandler model = mock(FileEventHandler.class);
        FileController controller = new FileController(model);

        controller.editFile();

        verify(model).editFile();
        verifyNoMoreInteractions(model);
    }

    @Test
    void editContentGivesTheTextToTheModel() {
        FileEventHandler model = mock(FileEventHandler.class);
        FileController controller = new FileController(model);

        controller.editContent("hello");

        verify(model).editContent("hello");
        verifyNoMoreInteractions(model);
    }

    @Test
    void saveFileAsksTheModel() {
        FileEventHandler model = mock(FileEventHandler.class);
        FileController controller = new FileController(model);

        controller.saveFile();

        verify(model).saveFile();
        verifyNoMoreInteractions(model);
    }

    @Test
    void resetFileAsksTheModel() {
        FileEventHandler model = mock(FileEventHandler.class);
        FileController controller = new FileController(model);

        controller.resetFile();

        verify(model).resetFile();
        verifyNoMoreInteractions(model);
    }

    @Test
    void deleteCurrentFileAsksTheModel() {
        FileEventHandler model = mock(FileEventHandler.class);
        FileController controller = new FileController(model);

        controller.deleteCurrentFile();

        verify(model).deleteCurrentFile();
        verifyNoMoreInteractions(model);
    }
}
