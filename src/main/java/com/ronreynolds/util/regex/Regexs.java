package com.ronreynolds.util.regex;

import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Regexs {
    public static Optional<String> getGroupIfMatches(Pattern pattern, String input, int groupId) {
        Matcher matcher = pattern.matcher(input);
        return matcher.matches() ? Optional.ofNullable(matcher.group(groupId)) : Optional.empty();
    }
}
