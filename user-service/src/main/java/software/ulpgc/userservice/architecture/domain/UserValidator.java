package software.ulpgc.userservice.architecture.domain;

import software.ulpgc.userservice.architecture.Operation;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.regex.Pattern;

public class UserValidator {
    private static final Pattern USERNAME = Pattern.compile("[a-zA-Z0-9_]{3,20}");
    private static final Pattern EMAIL = Pattern.compile("[^@\\s]+@[^@\\s]+\\.[^@\\s]+");
    private final List<Rule> rules = List.of(
            new Rule(input -> isBlank(input.get("name")), "Required fields are missing"),
            new Rule(input -> isBlank(input.get("password")), "Required fields are missing"),
            new Rule(input -> !matches(USERNAME, input.get("username")), "Invalid username"),
            new Rule(input -> !matches(EMAIL, input.get("email")), "Invalid email"));

    public Optional<String> errorIn(Operation.Input input) {
        return rules.stream().filter(rule -> rule.fails().test(input)).map(Rule::message).findFirst();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }

    private static boolean matches(Pattern pattern, String value) {
        return value != null && pattern.matcher(value).matches();
    }

    private record Rule(Predicate<Operation.Input> fails, String message) {
    }
}
