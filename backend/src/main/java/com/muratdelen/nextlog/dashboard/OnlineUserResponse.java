package com.muratdelen.nextlog.dashboard;

import java.time.Instant;
import java.util.List;

public record OnlineUserResponse(
        String userId,
        String username,
        String ipAddress,
        Instant sessionStartedAt,
        Instant lastAccessAt,
        List<String> clients
) {
}
