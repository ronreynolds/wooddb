package com.ronreynolds.wooddb.model.insidewood;

import lombok.Getter;
import org.jsoup.internal.StringUtil;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@Getter
public enum WoodType {
    Modern_Hardwood("Modern Hardwood", "MH"),
    Modern_Softwood("Modern Softwood", "MS"),
    Fossil_Hardwood("Fossil Hardwood", "FH"),
    Fossil_Softwood("Fossil Softwood", "FS"),
    ;

    private final String displayName;
    private final String code;

    WoodType(String displayName, String code) {
        this.code = code;
        this.displayName = displayName;
    }

    final static Map<String, WoodType> displayNameToTypeMap =
            Stream.of(values()).collect(Collectors.toUnmodifiableMap(WoodType::getDisplayName, v -> v));
    final static Map<String, WoodType> codeToTypeMap        =
            Stream.of(values()).collect(Collectors.toUnmodifiableMap(WoodType::getCode, v -> v));

    public static WoodType fromDisplayName(String displayName) {
        return displayNameToTypeMap.get(displayName);
    }
    public static WoodType fromCode(String code) {
        if (StringUtil.isBlank(code)) {
            return Modern_Hardwood; // default type when a code is not specified (ALL softwood features are tagged)
        }
        return codeToTypeMap.get(code);
    }
}
