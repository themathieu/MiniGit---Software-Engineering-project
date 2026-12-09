package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.model.BuildInfo;

public interface BuildInfoDao {

    BuildInfo load();

    BuildInfo load(String resourcePath);
}
