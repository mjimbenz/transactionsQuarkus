package org.dtex.transactions.exception;

import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import org.dtex.transactions.model.ErrorResponse;
import org.jboss.logging.Logger;

/**
 * Global handler for all unhandled exceptions in the REST layer.
 *
 * <p>This mapper converts domain, application, and validation errors into
 * consistent JSON responses for API clients. All exceptions are captured
 * here unless a more specific ExceptionMapper exists.</p>
 */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionMapper.class);

    @Override
    public Response toResponse(Throwable ex) {

        LOG.error("Unhandled exception intercepted", ex);

        if (ex instanceof NotFoundException nf) {
            return buildError(Response.Status.NOT_FOUND, "NOT_FOUND", nf.getMessage());
        }

        if (ex instanceof BadRequestException br) {
            return buildError(Response.Status.BAD_REQUEST, "BAD_REQUEST", br.getMessage());
        }

        if (ex instanceof DomainException de) {
            return buildError(Response.Status.CONFLICT, "DOMAIN_ERROR", de.getMessage());
        }

        if (ex instanceof ConstraintViolationException cve) {
            return buildError(Response.Status.BAD_REQUEST, "VALIDATION_ERROR",
                    cve.getConstraintViolations()
                            .stream()
                            .map(v -> v.getPropertyPath() + " " + v.getMessage())
                            .reduce((a, b) -> a + "; " + b)
                            .orElse("Validation error"));
        }

        // Default — Internal server error
        return buildError(
                Response.Status.INTERNAL_SERVER_ERROR,
                "INTERNAL_ERROR",
                "Unexpected error: " + ex.getMessage()
        );
    }

    // ---------------------------------------------------------------------
    // Helper method
    // ---------------------------------------------------------------------
    private Response buildError(Response.Status status, String code, String message) {

        ErrorResponse error = new ErrorResponse();
        error.setErrorCode(code);
        error.setMessage(message);

        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }
}