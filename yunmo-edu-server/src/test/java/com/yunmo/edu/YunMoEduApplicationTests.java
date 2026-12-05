package com.yunmo.edu;

import com.yunmo.edu.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class YunMoEduApplicationTests {

    @Test
    void jwtSignAndParseRoundTrip() {
        String token = JwtUtils.generateJwt(Map.of(
                "id", 1,
                "username", "admin",
                "name", "系统管理员"
        ));
        assertNotNull(token);

        Claims claims = JwtUtils.parseJWT(token);
        assertEquals(1, claims.get("id", Integer.class));
        assertEquals("admin", claims.get("username", String.class));
    }
}
