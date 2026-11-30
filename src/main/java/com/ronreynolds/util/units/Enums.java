package com.ronreynolds.util.units;

import org.jspecify.annotations.NonNull;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class Enums {
    /**
     * generate a map(name,value) of all the values in the Enum values array for quick lookup (case-sensitive)
     * @param values is the array returned from an Enum type's values() call
     * @return a map of all the values by name (maintains case of name)
     * @param <T> the Enum type
     */
    public static <T extends Enum<T>> @NonNull Map<String, T> valueMap(@NonNull T[] values) {
        return Stream.of(values).collect(Collectors.toUnmodifiableMap(Enum::name, v -> v));
    }

    /**
     * generate a map(name,value) of all the values in the Enum values array for quick lookup (case-insensitive)
     * @param values is the array returned from an Enum type's values() call
     * @return a map of all the values by name (lower-cases name for case-insensitive lookup)
     * @param <T> the Enum type
     */
    public static <T extends Enum<T>> @NonNull Map<String, T> lowerCaseValueMap(@NonNull T[] values) {
        return Stream.of(values).collect(Collectors.toUnmodifiableMap(v -> v.name().toLowerCase(), v -> v));
    }

}
