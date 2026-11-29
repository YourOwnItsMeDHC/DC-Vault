package com.deepak.accounts.exceptions;

import com.deepak.accounts.dto.ErrorResponseDto;
import jakarta.validation.ConstraintViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request
    ) {
        Map<String, String> validationErrors = new HashMap<>();
        List<ObjectError> validationErrorList = ex.getBindingResult().getAllErrors();
        validationErrorList.forEach((error) -> {
            String fieldName = ((FieldError) error).getField();
            String validationMsg = error.getDefaultMessage();
            validationErrors.put(fieldName, validationMsg);
        });
        return new ResponseEntity<>(validationErrors, HttpStatus.BAD_REQUEST);
    }
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleGlobalException(Exception exception, WebRequest webRequest) {
        ErrorResponseDto errorResponseDto = getErrorResponseDTO(exception, HttpStatus.INTERNAL_SERVER_ERROR, webRequest);
        return new ResponseEntity<>(errorResponseDto, HttpStatus.INTERNAL_SERVER_ERROR);
    }

//    @ExceptionHandler(ConstraintViolationException.class)
//    public ResponseEntity<ErrorResponseDto> handleConstraintViolationException(
//            ConstraintViolationException exception,
//            WebRequest webRequest) {
//
//        ErrorResponseDto errorResponseDto = getErrorResponseDTO(
//                exception,
//                HttpStatus.BAD_REQUEST,
//                webRequest
//        );
//
//        return new ResponseEntity<>(
//                errorResponseDto,
//                HttpStatus.BAD_REQUEST
//        );
//    }
@ExceptionHandler(ConstraintViolationException.class)
public ResponseEntity<Map<String, String>> handleConstraintViolationException(
        ConstraintViolationException exception) {

    Map<String, String> validationErrors = new HashMap<>();

    exception.getConstraintViolations().forEach(error -> {
        String fieldName = error.getPropertyPath()
                .toString();

        // Extract only the parameter name
        fieldName = fieldName.substring(fieldName.lastIndexOf('.') + 1);

        validationErrors.put(fieldName, error.getMessage());
    });

    return new ResponseEntity<>(validationErrors, HttpStatus.BAD_REQUEST);
}
    /**
     *
     * @param exception
     * @param webRequest
     * @return
     */
    @ExceptionHandler(CustomerAlreadyExistsException.class)
    public ResponseEntity<ErrorResponseDto> handleCustomerAlreadyExistsException(CustomerAlreadyExistsException exception,
                                                                                 WebRequest webRequest){
        ErrorResponseDto errorResponseDTO = getErrorResponseDTO(exception, HttpStatus.BAD_REQUEST, webRequest);
        return new ResponseEntity<>(errorResponseDTO, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleResourceNotFoundException(ResourceNotFoundException exception, WebRequest webRequest) {
        ErrorResponseDto errorResponseDto = getErrorResponseDTO(exception, HttpStatus.BAD_REQUEST, webRequest);
        return new ResponseEntity<>(errorResponseDto, HttpStatus.BAD_REQUEST);
    }

    private static ErrorResponseDto getErrorResponseDTO(Exception exception, HttpStatus httpStatus, WebRequest webRequest) {
        return new ErrorResponseDto(
                webRequest.getDescription(false),
                httpStatus,
                exception.getMessage(),
                LocalDateTime.now()
        );
    }

}

