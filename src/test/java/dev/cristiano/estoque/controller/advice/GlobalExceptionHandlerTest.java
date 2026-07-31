package dev.cristiano.estoque.controller.advice;

import dev.cristiano.estoque.exception.CategoryNotFoundException;
import dev.cristiano.estoque.exception.CnpjAlreadyExistsException;
import dev.cristiano.estoque.exception.InsufficientStockException;
import dev.cristiano.estoque.exception.ProductNotFoundException;
import dev.cristiano.estoque.exception.SkuAlreadyExistsException;
import dev.cristiano.estoque.exception.SupplierNotFoundException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleProductNotFound_ShouldReturnNotFound() {
        var response = handler.handleProductNotFound(new ProductNotFoundException());
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Product not found", response.getBody().get("error"));
    }

    @Test
    void handleCategoryNotFound_ShouldReturnNotFound() {
        var response = handler.handleCategoryNotFound(new CategoryNotFoundException());
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Category not found", response.getBody().get("error"));
    }

    @Test
    void handleSkuAlreadyExists_ShouldReturnConflict() {
        var response = handler.handleSkuAlreadyExists(new SkuAlreadyExistsException());
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void handleBadCredentials_ShouldReturnUnauthorized() {
        var response = handler.handleBadCredentials(new BadCredentialsException("bad"));
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Credenciais inválidas", response.getBody().get("error"));
    }

    @Test
    void handleDataIntegrityViolation_ShouldReturnConflictForUniqueKey() {
        var response = handler.handleDataIntegrityViolation(new DataIntegrityViolationException("duplicate key"));
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Violação de integridade dos dados", response.getBody().get("error"));
    }

    @Test
    void handleAccessDenied_ShouldReturnForbidden() {
        var response = handler.handleAccessDenied(new AccessDeniedException("denied"));
        assertEquals(HttpStatus.FORBIDDEN, response.getStatusCode());
    }

    @Test
    void handleGeneric_ShouldReturnInternalServerError() {
        var response = handler.handleGeneric(new RuntimeException("boom"));
        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
    }
}
