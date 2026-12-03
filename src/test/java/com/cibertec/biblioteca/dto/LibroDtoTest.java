package com.cibertec.biblioteca.dto;

import com.cibertec.biblioteca.entity.LibroEntity;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LibroDtoTest {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void configurar() {

        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void finalizar() {

        factory.close();
    }

    private LibroRequest crearRequestValido() {

        LibroRequest request = new LibroRequest();

        request.setTitulo("Clean Code");
        request.setAutor("Jacobo Martin");
        request.setIsbn("9080137350884");
        request.setStock(10);

        return request;
    }

    // TEST 1: LIBRO CON DATOS VALIDOS
    @Test
    void validarLibroCorrecto() {

        LibroRequest request = crearRequestValido();

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void validarTituloVacio() {

        LibroRequest request = crearRequestValido();
        request.setTitulo("");

        assertTrue(validator.validate(request)
                .stream()
                .anyMatch(error ->
                        error.getPropertyPath()
                                .toString().equals("titulo")));
    }

    @Test
    void validarTituloLargo() {

        LibroRequest request = crearRequestValido();
        request.setTitulo("A".repeat(151));

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarAutorVacio() {

        LibroRequest request = crearRequestValido();
        request.setAutor("");

        assertTrue(validator.validate(request)
                .stream()
                .anyMatch(error ->
                        error.getPropertyPath()
                                .toString().equals("autor")));
    }

    @Test
    void validarIsbnIncorrecto() {

        LibroRequest request = crearRequestValido();
        request.setIsbn("12345");

        assertTrue(validator.validate(request)
                .stream()
                .anyMatch(error ->
                        error.getPropertyPath()
                                .toString().equals("isbn")));
    }

    // TEST 6: STOCK NEGATIVO
    @Test
    void validarStockNegativo() {

        LibroRequest request = crearRequestValido();
        request.setStock(-5);

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarStockNulo() {

        LibroRequest request = crearRequestValido();
        request.setStock(null);

        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void validarReservaCorrecta() {

        ReservaRequest request = new ReservaRequest();
        request.setCantidad(3);

        assertTrue(validator.validate(request).isEmpty());
    }

    @Test
    void validarReservaIncorrecta() {

        ReservaRequest request = new ReservaRequest();

        request.setCantidad(-8);
        assertFalse(validator.validate(request).isEmpty());

        request.setCantidad(0);
        assertFalse(validator.validate(request).isEmpty());

        request.setCantidad(null);
        assertFalse(validator.validate(request).isEmpty());
    }

    @Test
    void transformarEntidadAResponse() {

        LibroEntity entity = LibroEntity.builder()
                .id(1L)
                .titulo("Clean Code")
                .autor("Jacobo Martin")
                .isbn("9080137350884")
                .stock(10)
                .build();

        LibroResponse response =
                LibroResponse.transform(entity);

        assertEquals(1L, response.getId());
        assertEquals("Clean Code", response.getTitulo());
        assertEquals("Jacobo Martin", response.getAutor());
        assertEquals("9080137350884", response.getIsbn());
        assertEquals(10, response.getStock());
    }
}
