package com.cibertec.biblioteca.controllers;

import com.cibertec.biblioteca.dto.LibroRequest;
import com.cibertec.biblioteca.dto.LibroResponse;
import com.cibertec.biblioteca.dto.ReservaRequest;
import com.cibertec.biblioteca.services.ILibroService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LibroControllerTest {

    private ILibroService libroService;
    private LibroController libroController;

    @BeforeEach
    void configurar() {

        libroService = mock(ILibroService.class);
        libroController = new LibroController(libroService);
    }

    private LibroResponse crearRespuesta(Integer stock) {

        return LibroResponse.builder()
                .id(1L)
                .titulo("Clean Code")
                .autor("Jacobo Martin")
                .isbn("9080137350884")
                .stock(stock)
                .build();
    }

    private LibroRequest crearRequest() {

        LibroRequest request = new LibroRequest();

        request.setTitulo("Clean Code");
        request.setAutor("Jacobo Martin");
        request.setIsbn("9080137350884");
        request.setStock(10);

        return request;
    }

    @Test
    void listarLibrosCorrectamente() {

        when(libroService.listarLibros(null))
                .thenReturn(List.of(crearRespuesta(10)));

        ResponseEntity<List<LibroResponse>> resultado =
                libroController.listarLibros(null);

        assertEquals(200, resultado.getStatusCode().value());
        assertNotNull(resultado.getBody());
        assertEquals(1, resultado.getBody().size());

        verify(libroService).listarLibros(null);
    }

    @Test
    void filtrarLibrosCorrectamente() {

        when(libroService.listarLibros("Clean"))
                .thenReturn(List.of(crearRespuesta(10)));

        ResponseEntity<List<LibroResponse>> resultado =
                libroController.listarLibros("Clean");

        assertEquals(200, resultado.getStatusCode().value());
        assertNotNull(resultado.getBody());
        assertEquals(1, resultado.getBody().size());
        assertEquals("Clean Code",
                resultado.getBody().get(0).getTitulo());

        verify(libroService).listarLibros("Clean");
    }

    @Test
    void buscarLibroCorrectamente() {

        when(libroService.buscarLibro(1L))
                .thenReturn(crearRespuesta(10));

        ResponseEntity<LibroResponse> resultado =
                libroController.buscarLibro(1L);

        assertEquals(200, resultado.getStatusCode().value());
        assertNotNull(resultado.getBody());
        assertEquals(1L, resultado.getBody().getId());

        verify(libroService).buscarLibro(1L);
    }

    @Test
    void registrarLibroCorrectamente() {

        LibroRequest request = crearRequest();

        when(libroService.crearLibro(request))
                .thenReturn(crearRespuesta(10));

        ResponseEntity<LibroResponse> resultado =
                libroController.crearLibro(request);

        assertEquals(201, resultado.getStatusCode().value());
        assertNotNull(resultado.getBody());
        assertEquals(1L, resultado.getBody().getId());
        assertEquals(10, resultado.getBody().getStock());

        assertNotNull(resultado.getHeaders().getLocation());

        assertEquals("/api/libros/1",
                resultado.getHeaders()
                        .getLocation().toString());

        verify(libroService).crearLibro(request);
    }

    @Test
    void actualizarLibroCorrectamente() {

        LibroRequest request = crearRequest();
        request.setStock(15);

        when(libroService.actualizarLibro(1L, request))
                .thenReturn(crearRespuesta(15));

        ResponseEntity<LibroResponse> resultado =
                libroController.actualizarLibro(1L, request);

        assertEquals(200, resultado.getStatusCode().value());
        assertNotNull(resultado.getBody());
        assertEquals(15, resultado.getBody().getStock());

        verify(libroService)
                .actualizarLibro(1L, request);
    }

    @Test
    void reservarEjemplaresCorrectamente() {

        ReservaRequest request = new ReservaRequest();
        request.setCantidad(3);

        when(libroService.reservarLibro(1L, request))
                .thenReturn(crearRespuesta(7));

        ResponseEntity<LibroResponse> resultado =
                libroController.reservarLibro(1L, request);

        assertEquals(200, resultado.getStatusCode().value());
        assertNotNull(resultado.getBody());
        assertEquals(7, resultado.getBody().getStock());

        verify(libroService).reservarLibro(1L, request);
    }

     @Test
    void eliminarLibroCorrectamente() {

        ResponseEntity<Void> resultado =
                libroController.eliminarLibro(1L);

        assertEquals(204, resultado.getStatusCode().value());
        assertNull(resultado.getBody());

        verify(libroService).eliminarLibro(1L);
    }
}
