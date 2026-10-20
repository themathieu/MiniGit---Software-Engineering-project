package ch.supsi.minigit.frontend.i18n;


import java.util.List;

@FunctionalInterface
public interface MessageProvider {

    String message(String key, List<?> parameters);

    default String message(String key) {
        return message(key, List.of());
    }
}
