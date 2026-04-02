package org.dtex.transactions.exception;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.dtex.transactions.model.ErrorResponse;

@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {
    @Override
    public Response toResponse(Throwable ex) {

        ErrorResponse error = new ErrorResponse();

        if (ex instanceof NotFoundException) {
            error.setErrorCode("NOT_FOUND");
            error.setMessage(ex.getMessage());
            return Response.status(Response.Status.NOT_FOUND)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(error)
                    .build();
        }

        if (ex instanceof BadRequestException) {
            error.setErrorCode("BAD_REQUEST");
            error.setMessage(ex.getMessage());
            return Response.status(Response.Status.BAD_REQUEST)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(error)
                    .build();
        }

        if (ex instanceof DomainException) {
            error.setErrorCode("DOMAIN_ERROR");
            error.setMessage(ex.getMessage());
            return Response.status(Response.Status.CONFLICT)
                    .type(MediaType.APPLICATION_JSON)
                    .entity(error)
                    .build();
        }

        // Default: Internal Server Error
        error.setErrorCode("INTERNAL_ERROR");
        error.setMessage("Unexpected error: " + ex.getMessage());

        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(error)
                .build();
    }

}

