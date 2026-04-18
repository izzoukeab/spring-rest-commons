package io.javloom.commons.exception;

/**
 * Canonical error names used in API error responses.
 */
public enum ExceptionName {
    /**
     * Resource was not found.
     */
    ResourceNotFoundException,

    /**
     * Request payload failed validation.
     */
    ValidationException,

    /**
     * Authentication is required or failed.
     */
    UnauthorizedException,

    /**
     * Caller is authenticated but not allowed.
     */
    ForbiddenException,

    /**
     * Request is syntactically or semantically invalid.
     */
    BadRequestException,

    /**
     * Unexpected server-side failure.
     */
    InternalServerErrorException,

    /**
     * Request conflicts with current resource state.
     */
    ConflictException,

    /**
     * Rate limit exceeded.
     */
    TooManyRequestsException,

    /**
     * Upstream service is unavailable.
     */
    ServiceUnavailableException,

    /**
     * Request is well-formed but cannot be processed.
     */
    UnprocessableEntityException
}
