package ch.supsi.minigit.backend.application.interpreter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class OptionSpecTest {

    @Test
    void flagTakesNoValueAndIsOptional() {
        OptionSpec option = OptionSpec.flag("-l");

        assertEquals("-l", option.name());
        assertFalse(option.takesValue());
        assertFalse(option.required());
    }

    @Test
    void requiredWithValueTakesAValueAndIsRequired() {
        OptionSpec option = OptionSpec.requiredWithValue("-m");

        assertTrue(option.takesValue());
        assertTrue(option.required());
    }

    @Test
    void acceptsLongOptionNames() {
        assertEquals("--oneline", OptionSpec.flag("--oneline").name());
    }

    @Test
    void rejectsNamesThatAreNotOptions() {
        assertThrows(NullPointerException.class, () -> OptionSpec.flag(null));
        assertThrows(IllegalArgumentException.class, () -> OptionSpec.flag("l"));
        assertThrows(IllegalArgumentException.class, () -> OptionSpec.flag("-"));
        assertThrows(IllegalArgumentException.class, () -> OptionSpec.flag("-1"));
        assertThrows(IllegalArgumentException.class, () -> OptionSpec.flag("- l"));
    }

    @Test
    void rejectsARequiredFlag() {
        assertThrows(IllegalArgumentException.class, () -> new OptionSpec("-l", false, true));
    }
}
