package com.muratdelen.nextlog.dashboard;

import java.time.Instant;
import java.util.List;

public record OnlineUsersResponse(
        boolean available,
        long activeUserCount,
        long activeSessionCount,
        Instant generatedAt,
        List<OnlineUserResponse> users
) {
    public static OnlineUsersResponse unavailable() {
        return new OnlineUsersResponse(false, 0, 0, Instant.now(), List.of());
    }
}
