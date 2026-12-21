// SPDX-FileCopyrightText: 2026 VectoDE
// SPDX-License-Identifier: GPL-3.0-or-later
package net.vectolyn.cloud.api.http;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import org.junit.jupiter.api.Test;

class ApiResponseTest {

    @Test
    void intHeaderReadsANumber() {
        assertEquals(42, new ApiResponse(200, null, Map.of("X-Total-Count", "42")).intHeader("X-Total-Count", 0));
    }

    @Test
    void intHeaderFallsBackWhenMissing() {
        assertEquals(7, new ApiResponse(200, null, Map.of()).intHeader("X-Total-Count", 7));
    }

    @Test
    void intHeaderFallsBackWhenNotANumber() {
        assertEquals(0, new ApiResponse(200, null, Map.of("X-Total-Count", "many")).intHeader("X-Total-Count", 0));
        assertEquals(0, new ApiResponse(200, null, Map.of("X-Total-Count", "99999999999")).intHeader("X-Total-Count", 0));
    }
}
