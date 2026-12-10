package ch.supsi.minigit.backend.business.interpreter;

import ch.supsi.minigit.backend.business.exception.DomainException;

import java.util.*;

/*
* Second stage of the interpreter: validates the tokens against the contract of the command they name.
* First token: command name; an unquoted token that starts with "-" is an option; any other token
* is an argument.
 */
public class CommandParser {

    public static final String COMMAND_NOT_FOUND_KEY = "error.command.unknown";
    public static final String USAGE_KEY = "error.command.usage";

    // a flag has no value, but ValidatedCommand copies the options with Map.copyOf, which refuses null values
    public static final String FLAG_VALUE = "";

    private final CommandRegistry registry;

    public CommandParser(CommandRegistry registry) {
        this.registry = Objects.requireNonNull(registry, "registry must not be null");
    }

    public ValidatedCommand parse(List<Token> tokens) throws DomainException {

        Objects.requireNonNull(tokens, "tokens must not be null");
        if (tokens.isEmpty()) {
            throw new IllegalArgumentException("there is no command to parse");
        }

        String name = tokens.getFirst().text();
        CommandContract contract = registry.contract(name).orElseThrow(() -> new DomainException(COMMAND_NOT_FOUND_KEY, name));

        Map<String, String> options = new HashMap<>();
        List<String> arguments = new ArrayList<>();
        Iterator<Token> rest = tokens.subList(1, tokens.size()).iterator();

        while (rest.hasNext()) {
            Token token = rest.next();
            if (!isOption(token)) {
                arguments.add(token.text());
                continue;
            }
            OptionSpec option = contract.option(token.text()).orElseThrow(() -> usage(contract));
            if (options.containsKey(option.name())) {
                throw usage(contract);
            }
            if (!option.takesValue()) {
                options.put(option.name(), FLAG_VALUE);
            } else if (rest.hasNext()) {
                options.put(option.name(), rest.next().text());
            } else {
                throw usage(contract);
            }
        }

        for (OptionSpec required : contract.requiredOptions()) {
            if (!options.containsKey(required.name())) {
                throw usage(contract);
            }
        }
        if (!contract.acceptsArgumentCount(arguments.size())) {
            throw usage(contract);
        }
        return new ValidatedCommand(contract, options, arguments);

    }


    // a quoted token is never an option, so "-l" can be passed as an argument; a lone "-" is an argument too
    private static boolean isOption(Token token) {
        return !token.quoted() && token.text().length() > 1 && token.text().startsWith("-");
    }

    private static DomainException usage(CommandContract contract) {
        return new DomainException(USAGE_KEY, contract.synopsis());
    }
}

