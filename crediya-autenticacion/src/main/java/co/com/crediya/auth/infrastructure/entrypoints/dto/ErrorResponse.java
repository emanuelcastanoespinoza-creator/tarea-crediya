package co.com.crediya.auth.infrastructure.entrypoints.dto;

import java.time.Instant;
import java.util.List;

public record ErrorResponse(Instant timestamp, int status, String error, List<String> detalles, String path) {}
