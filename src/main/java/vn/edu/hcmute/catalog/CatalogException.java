package vn.edu.hcmute.catalog;

import org.springframework.http.HttpStatus;

final class CatalogException extends RuntimeException {
    private final HttpStatus status;

    CatalogException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    HttpStatus status() {
        return status;
    }

    static CatalogException invalid(String message) {
        return new CatalogException(HttpStatus.BAD_REQUEST, message);
    }

    static CatalogException missing(String message) {
        return new CatalogException(HttpStatus.NOT_FOUND, message);
    }

    static CatalogException conflict(String message) {
        return new CatalogException(HttpStatus.CONFLICT, message);
    }
}
