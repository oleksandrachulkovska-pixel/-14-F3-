package ua.edu.lab.model;

import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.InvalidFormatException;
import com.fasterxml.jackson.databind.module.SimpleModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.*;

class RecordDateFormatTest {
    private ObjectMapper mapper;

    @BeforeEach
    void setUp() {
        DateTimeFormatter strictFormatter = DateTimeFormatter
                .ofPattern("uuuu-MM-dd", Locale.ROOT)
                .withResolverStyle(ResolverStyle.STRICT);

        SimpleModule strictDateModule = new SimpleModule();
        strictDateModule.addDeserializer(LocalDate.class, new JsonDeserializer<>() {
            @Override
            public LocalDate deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
                String value = p.getValueAsString();
                if (value == null) {
                    throw InvalidFormatException.from(p, "End date is missing", value, LocalDate.class);
                }
                try {
                    return LocalDate.parse(value, strictFormatter);
                } catch (DateTimeParseException e) {
                    throw InvalidFormatException.from(
                            p,
                            "Invalid date or format (expected uuuu-MM-dd): " + value,
                            value,
                            LocalDate.class
                    );
                }
            }
        });

        mapper = new ObjectMapper().registerModule(strictDateModule);
    }

    @Test
    void acceptsDateInYearMonthDayFormat() throws Exception {
        Record record = mapper.readValue(
                "{\"username\":\"Олена\",\"subscriptionType\":\"Місячна\",\"endDate\":\"2026-12-02\"}",
                Record.class);
        assertEquals("2026-12-02", record.getEndDate().toString());
    }

    @Test
    void rejectsDateInWrongFormat() {
        assertThrows(JsonProcessingException.class, () -> mapper.readValue(
                "{\"username\":\"Олена\",\"subscriptionType\":\"Місячна\",\"endDate\":\"02.12.2026\"}",
                Record.class));
    }

    @Test
    void rejectsImpossibleCalendarDate() {
        assertThrows(JsonProcessingException.class, () -> mapper.readValue(
                "{\"username\":\"Олена\",\"subscriptionType\":\"Місячна\",\"endDate\":\"2026-02-30\"}",
                Record.class));
    }
}