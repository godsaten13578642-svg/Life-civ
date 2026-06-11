package com.lifeciv.model;

import java.time.Instant;

public record HistoryEvent(Instant timestamp, String category, String message) {
}
