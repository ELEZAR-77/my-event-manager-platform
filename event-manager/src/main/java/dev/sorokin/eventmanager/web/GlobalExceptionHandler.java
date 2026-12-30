package dev.sorokin.eventmanager.web;

import dev.sorokin.eventmanager.exceptions.*;
import io.jsonwebtoken.ExpiredJwtException;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.errors.InvalidRegistrationException;
import org.springframework.dao.InvalidDataAccessResourceUsageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.nio.file.AccessDeniedException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {


    @ExceptionHandler
    public ResponseEntity<ServerErrorResponse> handleGenericException(
            Exception exception
    ) {
        log.error("Server error!", exception);
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ServerErrorResponse(
                        "Server error!",
                        exception.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(
            MethodArgumentNotValidException.class
    )
    public ResponseEntity<ValidationErrorResponse> validationErrorResponseResponseEntity(
            MethodArgumentNotValidException exception
    ) {
        List<ValidationErrorResponse.FieldError> fieldErrors = exception
                .getBindingResult()
                .getFieldErrors().stream()
                .map(
                        error -> new ValidationErrorResponse.FieldError(
                                error.getField(),
                                error.getDefaultMessage(),
                                error.getRejectedValue()
                        )
                ).toList();

        String message = exception.getBindingResult().getFieldErrors()
                .stream()
                .map(error -> error.getField() + ": " +
                        error.getDefaultMessage() + " " +
                        error.getRejectedValue()
                ).collect(Collectors.joining());

        ValidationErrorResponse errorResponse = new ValidationErrorResponse(
                message,
                fieldErrors
        );

        log.error("Got validation fields exception! {}", message);
        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(errorResponse);
    }

    @ExceptionHandler(
            LocationNameIsAlreadyExist.class
    )
    public ResponseEntity<ServerErrorResponse> locationNameExceptionHandler(
            LocationNameIsAlreadyExist exception
    ) {

        log.error("Got location name exception! {}", exception.getMessage());

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ServerErrorResponse(
                        "Name is already exists error",
                        exception.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<ServerErrorResponse> entityNotFoundExceptionHandler(
            EntityNotFoundException e
    ) {

        log.error("Got entity not found exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ServerErrorResponse(
                        "Entity not found!",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(UsernameNotFoundException.class)
    public ResponseEntity<ServerErrorResponse> usernameNotFoundExceptionHandler(
            UsernameNotFoundException e
    ) {

        log.error("Got username not found exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.NOT_FOUND)
                .body(new ServerErrorResponse(
                        "Username not found!",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(UserLoginAlreadyExistsException.class)
    public ResponseEntity<ServerErrorResponse> userLoginAlreadyExistsExceptionHandler(
            UserLoginAlreadyExistsException e
    ) {

        log.error("Got user login already exists exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ServerErrorResponse(
                        "UserLogin already exists exception!",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ServerErrorResponse> illegalArgumentExceptionHandler(
            IllegalArgumentException e
    ) {

        log.error("Got illegal argument exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ServerErrorResponse(
                        "Illegal argument exception!",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<ServerErrorResponse> expiredJwtExceptionHandler(
            ExpiredJwtException e
    ) {

        log.error("Got expired jwt exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ServerErrorResponse(
                        "Expired jwt exception!",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ServerErrorResponse> accessDeniedExceptionHandler(
            AccessDeniedException e
    ) {

        log.error("Got access denied exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(new ServerErrorResponse(
                        "Access denied exception!",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<ServerErrorResponse> authorizationDeniedExceptionHandler(
            AuthorizationDeniedException e
    ) {

        log.error("Got authorization denied exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(new ServerErrorResponse(
                        "Authorization denied exception!",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ServerErrorResponse> badCredentialsExceptionHandler(
            BadCredentialsException e
    ) {

        log.error("Got bad credentials exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.UNAUTHORIZED)
                .body(new ServerErrorResponse(
                        "Bad credentials exception!",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(InvalidEventDataException.class)
    public ResponseEntity<ServerErrorResponse> invalidEventDateExceptionHandler(
            InvalidEventDataException e
    ) {

        log.error("Got invalid event date exception {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ServerErrorResponse(
                        "InvalidEventDateException!",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(EventCapacityOverflowException.class)
    public ResponseEntity<ServerErrorResponse> eventCapacityOverflowExceptionHandler(
            EventCapacityOverflowException e
    ) {

        log.error("Got event capacity overflow exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ServerErrorResponse(
                        "Event capacity overflow exception!",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(EventIsFullException.class)
    public ResponseEntity<ServerErrorResponse> eventIsFullExceptionHandler(
            EventIsFullException e
    ) {

        log.error("Got event is full exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ServerErrorResponse(
                        "Event Is Full Exception!",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(EventStatusException.class)
    public ResponseEntity<ServerErrorResponse> eventStatusExceptionHandler(
            EventStatusException e
    ) {

        log.error("Got event status exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ServerErrorResponse(
                        "Event Status Exception!",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(AlreadyRegisteredException.class)
    public ResponseEntity<ServerErrorResponse> alreadyRegisteredExceptionHandler(
            AlreadyRegisteredException e
    ) {

        log.error("Got already registered exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ServerErrorResponse(
                        "Event Status Exception!",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }
    @ExceptionHandler(EventOwnerRegistrationException.class)
    public ResponseEntity<ServerErrorResponse> eventOwnerRegistrationExceptionHandler(
            EventOwnerRegistrationException e
    ) {

        log.error("Got event owner registration exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ServerErrorResponse(
                        "Event Owner Registration Exception",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(InvalidDataAccessResourceUsageException.class)
    public ResponseEntity<ServerErrorResponse> invalidDataAccessResourceUsageExceptionHandler(
            InvalidDataAccessResourceUsageException e
    ) {

        log.error("Got Invalid Data Access Resource Usage Exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(new ServerErrorResponse(
                        "Invalid Data Access Resource Usage Exception",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(InvalidRegistrationException.class)
    public ResponseEntity<ServerErrorResponse> invalidRegistrationExceptionHandler(
            InvalidRegistrationException e
    ) {

        log.error("Got Invalid Registration Exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.FORBIDDEN)
                .body(new ServerErrorResponse(
                        "Invalid Registration Exception",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(LocationHasEventsException.class)
    public ResponseEntity<ServerErrorResponse> locationHasEventsExceptionHandler(
            LocationHasEventsException e
    ) {

        log.error("Got Location Has Events Exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ServerErrorResponse(
                        "Location Has Events Exception",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(EventsDateConflictException.class)
    public ResponseEntity<ServerErrorResponse> eventsDateConflictExceptionHandler(
            EventsDateConflictException e
    ) {

        log.error("Got Events Date Conflict Exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.CONFLICT)
                .body(new ServerErrorResponse(
                        "Events Date Conflict Exception",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(ExecutionException.class)
    public ResponseEntity<ServerErrorResponse> executionException(
            ExecutionException e
    ) {

        log.error("Got Execution Exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.BAD_GATEWAY)
                .body(new ServerErrorResponse(
                        "Execution Exception Exception",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }

    @ExceptionHandler(InterruptedException.class)
    public ResponseEntity<ServerErrorResponse> executionException(
            InterruptedException e
    ) {

        log.error("Got Interrupted Exception! {}", e.getMessage());

        return ResponseEntity
                .status(HttpStatus.SERVICE_UNAVAILABLE)
                .body(new ServerErrorResponse(
                        "Execution Exception Exception",
                        e.getMessage(),
                        LocalDateTime.now()
                ));
    }
}
