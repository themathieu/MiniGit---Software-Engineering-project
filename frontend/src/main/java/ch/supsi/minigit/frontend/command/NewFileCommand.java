package ch.supsi.minigit.frontend.command;

import ch.supsi.minigit.frontend.controller.FileEventController;
import ch.supsi.minigit.frontend.controller.RepositoryEventController;

import java.util.Optional;
import java.util.function.Supplier;

public class NewFileCommand implements Command{

    private final FileEventController receiver;
    private final Supplier<Optional<String>> nameSupplier;
    private String fileName;

    public NewFileCommand(FileEventController receiver, Supplier<Optional<String>> nameSupplier) {
        this.receiver = receiver;
        this.nameSupplier = nameSupplier;
    }
    public void setFileName(String fileName) {
        this.fileName = fileName;
    }
    @Override
    public void execute() {
        nameSupplier.get().ifPresent(name -> {
            if(!name.isBlank())
                receiver.createNewFile(name);
        });
    }
}
