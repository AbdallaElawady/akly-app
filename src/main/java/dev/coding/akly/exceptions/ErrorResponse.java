package dev.coding.akly.exceptions;

import lombok.Getter;
import lombok.Setter;
import org.apache.catalina.LifecycleState;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
public class ErrorResponse {

    private int status;
    private ErrorCode code;
    private String message;
    private String path;
    private Instant timestamp;
    private List<String> errors;
}
