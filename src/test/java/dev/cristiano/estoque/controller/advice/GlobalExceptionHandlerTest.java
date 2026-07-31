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
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.data.core.PropertyReferenceException;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    void handleProductNotFound_ShouldReturnNotFound() {
        var response = handler.handleProductNotFound(new ProductNotFoundException());
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Produto não encontrado", response.getBody().get("error"));
    }

    @Test
    void handleCategoryNotFound_ShouldReturnNotFound() {
        var response = handler.handleCategoryNotFound(new CategoryNotFoundException());
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertEquals("Categoria não encontrada", response.getBody().get("error"));
    }

    @Test
    void handleSkuAlreadyExists_ShouldReturnConflict() {
        var response = handler.handleSkuAlreadyExists(new SkuAlreadyExistsException());
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("SKU já cadastrado", response.getBody().get("error"));
    }

    @Test
    void handleBadCredentials_ShouldReturnUnauthorized() {
        var response = handler.handleBadCredentials(new BadCredentialsException("bad"));
        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("Credenciais inválidas", response.getBody().get("error"));
    }

    @Test
    void handleDataIntegrityViolation_ShouldReturnConflictForUniqueKey() {
        var response = handler.handleDataIntegrityViolation(
                new DataIntegrityViolationException("duplicate key value violates unique constraint"));
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertEquals("Registro duplicado: valor único já existe", response.getBody().get("error"));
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

    @Test
    void handleInsufficientStock_ShouldReturnBadRequest() {
        var response = handler.handleInsufficientStock(new InsufficientStockException());
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Estoque insuficiente para a saída solicitada", response.getBody().get("error"));
    }

    @Test
    void handleMessageNotReadable_ShouldReturnBadRequest() {
        var response = handler.handleMessageNotReadable(
                new HttpMessageNotReadableException("bad json", (org.springframework.http.HttpInputMessage) null));
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void handleTypeMismatch_ShouldReturnBadRequest() {
        var response = handler.handleTypeMismatch(new MethodArgumentTypeMismatchException("abc", String.class, "id", null, null));
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test
    void handlePropertyReference_ShouldReturnBadRequest() {
        var ex = mock(PropertyReferenceException.class);
        when(ex.getPropertyName()).thenReturn("naoexiste");
        var response = handler.handlePropertyReference(ex);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Campo de ordenação inválido: naoexiste", response.getBody().get("error"));
    }

    @Test
    void handleOptimisticLock_ShouldReturnConflict() {
        var response = handler.handleOptimisticLock(new OptimisticLockingFailureException("conflict"));
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
    }

    @Test
    void handleMediaTypeNotSupported_ShouldReturn415() {
        var response = handler.handleMediaTypeNotSupported(
                new HttpMediaTypeNotSupportedException("unsupported"));
        assertEquals(HttpStatus.UNSUPPORTED_MEDIA_TYPE, response.getStatusCode());
        assertEquals("Content-Type não suportado. Use application/json.", response.getBody().get("error"));
    }
}
