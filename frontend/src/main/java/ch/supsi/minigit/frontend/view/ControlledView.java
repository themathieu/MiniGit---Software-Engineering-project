package ch.supsi.minigit.frontend.view;


import ch.supsi.minigit.frontend.command.Command;
import ch.supsi.minigit.frontend.model.AbstractModel;

import java.util.HashMap;

public interface ControlledView extends DataView {

    void initialize(HashMap<String, Command> commands, AbstractModel model);

}
