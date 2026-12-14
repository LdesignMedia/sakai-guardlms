package com.guardlms.sakai;

import com.google.gson.JsonParser;
import java.io.IOException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GuardLmsClientTest {
    private int count(String stale, String components) throws IOException {
        String body = "{\"data\":{\"stale\":" + stale + ",\"components_upserted\":" + components + "}}";
        return GuardLmsClient.acceptedCount(JsonParser.parseString(body).getAsJsonObject());
    }

    @Test void onlyExplicitAcceptanceConfirmsDelivery() throws IOException {
        assertEquals(0, count("false", "0"));
        assertEquals(42, count("false", "42"));
        for (String stale : new String[]{"true", "1", "\"unknown\"", "null"}) {
            assertThrows(IOException.class, () -> count(stale, "1"), stale);
        }
    }

    @Test void invalidCountsMustNotBeTruncatedOrStored() {
        for (String value : new String[]{"-1", "1.5", "4294967297", "\"1\"", "null"}) {
            assertThrows(IOException.class, () -> count("false", value), value);
        }
    }
}
