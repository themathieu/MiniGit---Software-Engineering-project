package ch.supsi.minigit.backend.application;

import ch.supsi.minigit.backend.business.model.FileState;
import ch.supsi.minigit.backend.business.model.FileStatus;
import ch.supsi.minigit.backend.business.model.TextFile;

import java.util.List;

final class DtoMapper {

    private DtoMapper() {
    }

    static List<FileInfo> fileInfos(List<TextFile> files) {
        return files.stream().map(file -> new FileInfo(file.getName())).toList();
    }

    static List<PendingFile> pendingFiles(List<FileStatus> statuses) {
        return statuses.stream()
                .map(status -> new PendingFile(status.fileName(), changeOf(status.state())))
                .toList();
    }

    static PendingChange changeOf(FileState state) {
        return switch (state) {
            case NEW -> PendingChange.NEW;
            case MODIFIED -> PendingChange.MODIFIED;
            case REMOVED -> PendingChange.REMOVED;
            case UNCHANGED -> throw new IllegalStateException("an unchanged file is never in the branch status");
        };
    }

    static BuildInfo buildInfo(ch.supsi.minigit.backend.business.model.BuildInfo buildInfo) {
        return new BuildInfo(buildInfo.version(), buildInfo.buildDate());
    }
}