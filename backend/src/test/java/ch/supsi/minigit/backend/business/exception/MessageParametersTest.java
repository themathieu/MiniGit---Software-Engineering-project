package ch.supsi.minigit.backend.business.exception;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MessageParametersTest {

    @Test
    void theParametersAreKeptInOrder() {
        assertEquals(List.of("a.txt", 2), MessageParameters.of("a.txt", 2));
    }

    @Test
    void noParametersIsAnEmptyList() {
        assertEquals(List.of(), MessageParameters.of());
        assertEquals(List.of(), MessageParameters.of((Object[]) null));
        assertEquals(List.of(), MessageParameters.copyOf(null));
    }

    @Test
    void aNullParameterIsRefusedWithAClearMessage() {
        NullPointerException fromArray = assertThrows(NullPointerException.class,
                () -> MessageParameters.of("a.txt", null));
        NullPointerException fromList = assertThrows(NullPointerException.class,
                () -> MessageParameters.copyOf(Arrays.asList("a.txt", null)));

        assertEquals(MessageParameters.NULL_PARAMETER, fromArray.getMessage());
        assertEquals(MessageParameters.NULL_PARAMETER, fromList.getMessage());
    }

    @Test
    void theListCannotBeChanged() {
        assertThrows(UnsupportedOperationException.class, () -> MessageParameters.of("a.txt").add("b.txt"));
    }
}
