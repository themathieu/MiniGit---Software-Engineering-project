package ch.supsi.minigit.backend.business;

import ch.supsi.minigit.backend.business.model.ApplicationMetadata;

public interface ApplicationInfoDao {

    ApplicationMetadata load();
}
