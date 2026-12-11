package ch.supsi.minigit.frontend.i18n;

import java.text.MessageFormat;
import java.util.*;


public class ResourceBundleMessageProvider implements MessageProvider {

    public static final Locale FALLBACK_LOCALE = Locale.ENGLISH;

    private static final ResourceBundle.Control NO_FALLBACK = ResourceBundle.Control.getNoFallbackControl(ResourceBundle.Control.FORMAT_PROPERTIES);

    private final ResourceBundle fallback;
    private final ResourceBundle bundle;
    private final Locale locale;

    public ResourceBundleMessageProvider(String baseName, Locale locale) {
        Objects.requireNonNull(baseName, "baseName cannot be null");
        Objects.requireNonNull(locale, "locale cannot be null");
        this.fallback = ResourceBundle.getBundle(baseName, FALLBACK_LOCALE, NO_FALLBACK);
        this.bundle = loadOrFallback(baseName, locale);
        this.locale = bundle.getLocale().getLanguage().isEmpty() ? FALLBACK_LOCALE : bundle.getLocale();
    }

    private ResourceBundle loadOrFallback(String baseName, Locale requested) {
        try {
            return ResourceBundle.getBundle(baseName, requested, NO_FALLBACK);
        } catch (MissingResourceException e) {
            return fallback;
        }
    }

    public Locale getLocale() {
        return locale;
    }

    @Override
    public String message(String key, List<?> parameters) {
        Objects.requireNonNull(key, "key cannot be null");
        String template = lookup(key);
        if (parameters == null || parameters.isEmpty()) {
            return template;
        }
        return new MessageFormat(template, locale).format(parameters.toArray());
    }

    private String lookup(String key) {
        if (bundle.containsKey(key)) {
            return bundle.getString(key);
        }
        if (fallback.containsKey(key)) {
            return fallback.getString(key);
        }
        return key;
    }
}
