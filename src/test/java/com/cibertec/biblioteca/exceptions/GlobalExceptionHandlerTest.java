package com.cibertec.biblioteca.exceptions;

import com.cibertec.biblioteca.dto.ErrorResponse;
import com.cibertec.biblioteca.dto.LibroRequest;

import jakarta.servlet.http.HttpServletRequest;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.mock.http.MockHttpInputMessage;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

import java.sql.SQLException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler handler;
    private HttpServletRequest request;

    @BeforeEach
    void configurar() {

        handler = new GlobalExceptionHandler();

        request = mock(HttpServletRequest.class);

        when(request.getRequestURI())
                .thenReturn("/api/libros");
    }

    @Test
    void manejarLibroInexistente() {

        ResponseStatusException error =
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró el libro solicitado"
                );

        ResponseEntity<ErrorResponse> resultado =
                handler.manejarExcepciones(error, request);

        assertEquals(404, resultado.getStatusCode().value());
        assertNotNull(resultado.getBody());
        assertEquals(404, resultado.getBody().getStatus());
        assertEquals("Not Found", resultado.getBody().getError());
        assertEquals("No se encontró el libro solicitado",
                resultado.getBody().getMessage());
    }

    @Test
    void manejarIsbnDuplicado() {

        ResponseStatusException error =
                new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Ya existe un libro registrado con este código ISBN"
                );

        ResponseEntity<ErrorResponse> resultado =
                handler.manejarExcepciones(error, request);

        assertEquals(409, resultado.getStatusCode().value());
        assertNotNull(resultado.getBody());
        assertEquals("Conflict",
                resultado.getBody().getError());
    }

    @Test
    void manejarCantidadIncorrecta() {

        ResponseStatusException error =
                new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Debe reservar como mínimo un ejemplar"
                );

        ResponseEntity<ErrorResponse> resultado =
                handler.manejarExcepciones(error, request);

        assertEquals(400, resultado.getStatusCode().value());
        assertNotNull(resultado.getBody());
        assertEquals("Debe reservar como mínimo un ejemplar",
                resultado.getBody().getMessage());
    }

    @Test
    void manejarStockInsuficiente() {

        ResponseStatusException error =
                new ResponseStatusException(
                        HttpStatus.UNPROCESSABLE_CONTENT,
                        "La cantidad solicitada supera los ejemplares disponibles"
                );

        ResponseEntity<ErrorResponse> resultado =
                handler.manejarExcepciones(error, request);

        assertEquals(422, resultado.getStatusCode().value());
        assertNotNull(resultado.getBody());
        assertEquals(422, resultado.getBody().getStatus());
    }

    @Test
    void manejarJsonIncorrecto() {

        MockHttpInputMessage entrada =
                new MockHttpInputMessage(
                        "JSON incorrecto".getBytes(
                                StandardCharsets.UTF_8)
                );

        HttpMessageNotReadableException error =
                new HttpMessageNotReadableException(
                        "JSON inválido", entrada);

        ResponseEntity<ErrorResponse> resultado =
                handler.manejarJsonIncorrecto(error, request);

        assertEquals(400, resultado.getStatusCode().value());
        assertNotNull(resultado.getBody());
        assertEquals(
                "Verifique el formato y los tipos de datos enviados",
                resultado.getBody().getMessage()
        );
    }

    @Test
    void manejarIdentificadorIncorrecto() {

        MethodArgumentTypeMismatchException error =
                mock(MethodArgumentTypeMismatchException.class);

        ResponseEntity<ErrorResponse> resultado =
                handler.manejarTipoIncorrecto(error, request);

        assertEquals(400, resultado.getStatusCode().value());
        assertNotNull(resultado.getBody());
        assertEquals(
                "El identificador proporcionado no es válido",
                resultado.getBody().getMessage()
        );
    }

    @Test
    void manejarDatosInvalidos() {

        LibroRequest libro = new LibroRequest();

        BeanPropertyBindingResult bindingResult =
                new BeanPropertyBindingResult(
                        libro, "libroRequest");

        bindingResult.addError(
                new FieldError(
                        "libroRequest",
                        "titulo",
                        "Debe ingresar el título del libro"
                )
        );

        MethodParameter parametro =
                mock(MethodParameter.class);

        MethodArgumentNotValidException error =
                new MethodArgumentNotValidException(
                        parametro, bindingResult);

        ResponseEntity<ErrorResponse> resultado =
                handler.manejarValidaciones(error, request);

        assertEquals(400, resultado.getStatusCode().value());
        assertNotNull(resultado.getBody());

        assertTrue(resultado.getBody()
                .getMessage()
                .contains("Debe ingresar el título del libro"));
    }

    @Test
    void manejarDuplicadoEnBaseDeDatos() {

        SQLException causa =
                new SQLException(
                        "Duplicate entry", "23000", 1062);

        DataIntegrityViolationException error =
                new DataIntegrityViolationException(
                        "Registro duplicado", causa);

        ResponseEntity<ErrorResponse> resultado =
                handler.manejarIntegridad(error, request);

        assertEquals(409, resultado.getStatusCode().value());
        assertNotNull(resultado.getBody());
        assertEquals(
                "Ya existe un libro registrado con este código ISBN",
                resultado.getBody().getMessage()
        );
    }

    @Test
    void manejarOtroErrorDeIntegridad() {

        DataIntegrityViolationException error =
                new DataIntegrityViolationException(
                        "Error de integridad");

        ResponseEntity<ErrorResponse> resultado =
                handler.manejarIntegridad(error, request);

        assertEquals(500, resultado.getStatusCode().value());
        assertNotNull(resultado.getBody());

        assertEquals(
                "Ocurrió un error al procesar la solicitud",
                resultado.getBody().getMessage()
        );
    }

    @Test
    void manejarErrorInterno() {

        Exception error =
                new RuntimeException("Error simulado");

        ResponseEntity<ErrorResponse> resultado =
                handler.manejarErrorInterno(error, request);

        assertEquals(500, resultado.getStatusCode().value());
        assertNotNull(resultado.getBody());

        assertEquals(500, resultado.getBody().getStatus());
        assertEquals("Internal Server Error",
                resultado.getBody().getError());

        assertEquals(
                "Ocurrió un error inesperado al procesar la solicitud",
                resultado.getBody().getMessage()
        );

        assertEquals("/api/libros",
                resultado.getBody().getPath());

        assertNotNull(resultado.getBody().getTimestamp());
    }
}
