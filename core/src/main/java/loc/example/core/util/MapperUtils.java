package loc.example.core.util;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.MapperFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.cfg.DateTimeFeature;
import tools.jackson.databind.cfg.EnumFeature;
import tools.jackson.databind.json.JsonMapper;

public final class MapperUtils {

    private MapperUtils() {
    }

    private static final JsonMapper MAPPER_DEFAULT;
    private static final JsonMapper MAPPER_INSENSITIVE_ENUMS;

    static {
        MAPPER_DEFAULT = JsonMapper.builder()
                .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .configure(EnumFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, true)
                .build();
        MAPPER_INSENSITIVE_ENUMS = JsonMapper.builder()
                .disable(DateTimeFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(MapperFeature.ACCEPT_CASE_INSENSITIVE_ENUMS)
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .configure(EnumFeature.READ_UNKNOWN_ENUM_VALUES_AS_NULL, true)
                .build();
    }

    public static <T> T readValueInsensitiveEnums(String json, Class<T> tClass) throws JacksonException {
        return readValue(json, tClass, MAPPER_INSENSITIVE_ENUMS);
    }

    @SuppressWarnings("unused")
    public static <T> T readValue(String json, Class<T> tClass) throws JacksonException {
        return readValue(json, tClass, MAPPER_DEFAULT);
    }

    private static <T> T readValue(String json, Class<T> tClass, ObjectMapper mapper) throws JacksonException {
        return mapper.readValue(json, tClass);
    }

    public static <T> String toJson(T source) {
        try {
            return MAPPER_DEFAULT.writerWithDefaultPrettyPrinter().writeValueAsString(source);
        } catch (JacksonException e) {
            return String.valueOf(source);
        }
    }

}
