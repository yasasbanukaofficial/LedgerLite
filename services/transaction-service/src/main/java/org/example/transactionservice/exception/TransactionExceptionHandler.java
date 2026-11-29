package org.example.transactionservice.exception;

import java.time.LocalDateTime;
import org.example.transactionservice.dto.ErrorResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class TransactionExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleValidation(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .findFirst()
                .map(error -> error.getField() + ": " + error.getDefaultMessage())
                .orElse("Invalid request");
        return new ErrorResponse("VALIDATION_ERROR", message, LocalDateTime.now());
    }

    @ExceptionHandler({MethodArgumentTypeMismatchException.class, HttpMessageNotReadableException.class})
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleInvalidRequest(Exception exception) {
        return new ErrorResponse("INVALID_REQUEST", "Malformed request", LocalDateTime.now());
    }

    @ExceptionHandler(InvalidTransactionException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ErrorResponse handleInvalidTransaction(InvalidTransactionException exception) {
        return new ErrorResponse("INVALID_TRANSACTION", exception.getMessage(), LocalDateTime.now());
    }

    @ExceptionHandler(TransactionNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleNotFound(TransactionNotFoundException exception) {
        return new ErrorResponse("TRANSACTION_NOT_FOUND", exception.getMessage(), LocalDateTime.now());
    }

    @ExceptionHandler({IdempotencyKeyConflictException.class, DataIntegrityViolationException.class})
    @ResponseStatus(HttpStatus.CONFLICT)
    public ErrorResponse handleConflict(Exception exception) {
        return new ErrorResponse("IDEMPOTENCY_KEY_CONFLICT",
                "Transaction request conflicts with an existing record", LocalDateTime.now());
    }

    @ExceptionHandler(WalletNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ErrorResponse handleWalletNotFound(WalletNotFoundException exception) {
        return new ErrorResponse("WALLET_NOT_FOUND", exception.getMessage(), LocalDateTime.now());
    }

    @ExceptionHandler(WalletServiceException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public ErrorResponse handleWalletService(WalletServiceException exception) {
        return new ErrorResponse("WALLET_SERVICE_ERROR", exception.getMessage(), LocalDateTime.now());
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ErrorResponse handleUnexpected(Exception exception) {
        return new ErrorResponse("INTERNAL_ERROR", "Unexpected error", LocalDateTime.now());
    }
}
