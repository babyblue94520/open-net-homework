package com.example.demo.core.exception;

import com.example.demo.core.support.web.ResultErrors;
import com.example.demo.core.support.web.ResultHolder;
import io.micrometer.observation.ObservationRegistry;
import io.micrometer.tracing.Tracer;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.catalina.connector.ClientAbortException;
import org.slf4j.MDC;
import org.springframework.beans.ConversionNotSupportedException;
import org.springframework.beans.TypeMismatchException;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.NoSuchMessageException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.http.converter.HttpMessageNotWritableException;
import org.springframework.lang.Nullable;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.HttpMediaTypeNotAcceptableException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingPathVariableException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.async.AsyncRequestTimeoutException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.multipart.support.MissingServletRequestPartException;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.RejectedExecutionException;


@SuppressWarnings("unused")
@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class ControllerExceptionAdvice {
    private final ApplicationEventPublisher eventPublisher;

    private final Tracer tracer;
    private final ObservationRegistry observationRegistry;

    protected ResponseEntity<ResultErrors> result(HttpStatus status, String message) {
        return ResultHolder.error()
                .message(message)
                .traceId(getTraceId())
                .out(status);
    }

    protected ResponseEntity<ResultErrors> result(HttpStatus status, Map<String, String> errorMap) {
        ResultErrors resultErrors = ResultHolder.error();
        for (Map.Entry<String, String> entry : errorMap.entrySet()) {
            resultErrors.errors(entry.getKey(), entry.getValue());
        }
        return resultErrors
                .traceId(getTraceId())
                .out(status);
    }

    protected String getMessage(String code, Object... args) {
        // TODO get i18n message
        return code;
    }

    protected String getTraceId(){
        var span = tracer.currentSpan();
        if (span != null) {
            return span.context().traceId();
        } else {
            return MDC.get("traceId");
        }
    }

    protected void logTrace(Exception e) {
        log.error(e.getMessage(), e);
        eventPublisher.publishEvent(new AppExceptionEvent(e));
    }

    protected void log(Exception e) {
        if (log.isDebugEnabled()) {
            log.error(e.getMessage(), e);
        } else {
            log.error(e.getMessage());
        }
    }

    @ExceptionHandler({
            IllegalArgumentException.class
            , MissingServletRequestParameterException.class
            , ServletRequestBindingException.class
            , TypeMismatchException.class
            , HttpMessageNotReadableException.class
            , MissingServletRequestPartException.class

    })
    @Nullable
    public ResponseEntity<ResultErrors> handleBadRequest(Exception e) {
        log(e);
        String message;
        if (e instanceof MissingServletRequestParameterException) {
            String name = ((MissingServletRequestParameterException) e).getParameterName();
            message = getMessage("common.Required", name);
        } else if (e instanceof MissingServletRequestPartException) {
            String name = ((MissingServletRequestPartException) e).getRequestPartName();
            message = getMessage("common.Required", name);
        } else if (e instanceof HttpMessageNotReadableException) {
            message = getMessage("common.Required", "request body");
        } else {
            message = e.getMessage();
        }
        return result(HttpStatus.BAD_REQUEST, message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @Nullable
    public ResponseEntity<ResultErrors> handleConstraintViolation(ConstraintViolationException e) {
        log(e);
        Set<ConstraintViolation<?>> constraintViolations = e.getConstraintViolations();
        if (constraintViolations != null && e.getConstraintViolations().size() > 0) {
            Map<String, String> errorMap = new HashMap<>();
            for (ConstraintViolation<?> violation : constraintViolations) {
                StringBuilder key = new StringBuilder();
                for (Path.Node node : violation.getPropertyPath()) {
                    if (ElementKind.PROPERTY.equals(node.getKind())) {
                        key.append(node.getName()).append('.');
                    }
                }
                if (key.length() > 0) {
                    errorMap.put(key.deleteCharAt(key.length() - 1).toString(), violation.getMessage());
                } else {
                    // TODO
//                    errorMap.put( violation.getPropertyPath(), violation.getMessage());
                }
            }
            return result(HttpStatus.BAD_REQUEST, errorMap);
        } else {
            return result(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    @Nullable
    public ResponseEntity<ResultErrors> handleMethodArgumentNotValid(MethodArgumentNotValidException e) {
        log(e);
        if (e.getBindingResult().getErrorCount() > 0) {
            Map<String, String> errorMap = new HashMap<>();
            for (ObjectError err : e.getBindingResult().getAllErrors()) {
                if (err instanceof FieldError) {
                    errorMap.put(((FieldError) err).getField(), err.getDefaultMessage());
                } else {
                    errorMap.put(err.getObjectName(), err.getDefaultMessage());
                }
            }
            return result(HttpStatus.BAD_REQUEST, errorMap);
        } else {
            return result(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @ExceptionHandler(BindException.class)
    @Nullable
    public ResponseEntity<ResultErrors> handleBind(BindException e) {
        log(e);
        if (e.getFieldErrorCount() > 0) {
            Map<String, String> errorMap = new HashMap<>();
            e.getFieldErrors().forEach(f -> errorMap.put(f.getField(), f.getDefaultMessage()));
            return result(HttpStatus.BAD_REQUEST, errorMap);
        } else {
            return result(HttpStatus.BAD_REQUEST, e.getMessage());
        }
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ResultErrors> handlerMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e) {
        logTrace(e);
        return result(
                HttpStatus.BAD_REQUEST
                , getMessage("common.TypeError", e.getName())
        );
    }

    @ExceptionHandler({
            HttpMessageNotWritableException.class
    })
    @Nullable
    public void handleNotWritable(Exception e) {
        log.warn("HttpMessageNotWritableException: {}", e.getMessage());
    }

    @ExceptionHandler({
            ConversionNotSupportedException.class
            , MissingPathVariableException.class
    })
    @Nullable
    public ResponseEntity<ResultErrors> handleServerError(Exception e) {
        log(e);
        return result(HttpStatus.INTERNAL_SERVER_ERROR, e.getMessage());
    }

    @ExceptionHandler({
            HttpRequestMethodNotSupportedException.class
            , HttpMediaTypeNotSupportedException.class
            , HttpMediaTypeNotAcceptableException.class
            , NoHandlerFoundException.class
    })
    @Nullable
    public ResponseEntity<ResultErrors> handleOther(Exception e) {
        HttpStatus status = null;
        if (e instanceof HttpRequestMethodNotSupportedException) {
            status = HttpStatus.METHOD_NOT_ALLOWED;
        } else if (e instanceof HttpMediaTypeNotSupportedException) {
            status = HttpStatus.UNSUPPORTED_MEDIA_TYPE;
        } else if (e instanceof HttpMediaTypeNotAcceptableException) {
            status = HttpStatus.NOT_ACCEPTABLE;
        } else if (e instanceof NoHandlerFoundException) {
            status = HttpStatus.NOT_FOUND;
        }
        if (status == null) {
            return handlerException(e);
        } else {
            log(e);
            return result(status, e.getMessage());
        }
    }

    @ExceptionHandler(NoSuchMessageException.class)
    public ResponseEntity<ResultErrors> handlerException(NoSuchMessageException e) {
        logTrace(e);
        return result(HttpStatus.INTERNAL_SERVER_ERROR, e.getLocalizedMessage());
    }

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ResultErrors> handlerMaxSizeException(MaxUploadSizeExceededException e) {
        log(e);
        return result(
                HttpStatus.BAD_REQUEST
                , "common.InvalidFileSize");
    }

    @ExceptionHandler(AsyncRequestTimeoutException.class)
    public ResponseEntity<ResultErrors> handlerException(AsyncRequestTimeoutException e) {
        return result(HttpStatus.REQUEST_TIMEOUT, "common.RequestTimeout");
    }

    @ExceptionHandler(RejectedExecutionException.class)
    public ResponseEntity<ResultErrors> handlerException(RejectedExecutionException e) {
        log.error(e.getMessage(), e);
        return result(HttpStatus.TOO_MANY_REQUESTS, "common.RequestInterrupt");
    }

    @ExceptionHandler(ClientAbortException.class)
    public void handlerException(ClientAbortException e) {
        log.warn(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResultErrors> handlerException(Exception e) {
        logTrace(e);
        return result(HttpStatus.INTERNAL_SERVER_ERROR, "common.ServerError");
    }

}
