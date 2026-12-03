package com.cibertec.biblioteca.services;

import com.cibertec.biblioteca.dto.LibroRequest;
import com.cibertec.biblioteca.dto.LibroResponse;
import com.cibertec.biblioteca.dto.ReservaRequest;
import com.cibertec.biblioteca.entity.LibroEntity;
import com.cibertec.biblioteca.repositories.LibroRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LibroServiceTest {

    private LibroRepository libroRepository;
    private ILibroService libroService;

    @BeforeEach
    void configurar() {

        libroRepository = mock(LibroRepository.class);
        libroService = new LibroService(libroRepository);
    }


    private LibroEntity crearEntidad(Integer stock) {

        return LibroEntity.builder()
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

    private ReservaRequest crearReserva(Integer cantidad) {

        ReservaRequest request = new ReservaRequest();
        request.setCantidad(cantidad);

        return request;
    }

    @Test
    void listarLibrosCorrectamente() {

        when(libroRepository.findAll())
                .thenReturn(List.of(crearEntidad(10)));

        List<LibroResponse> resultado =
                libroService.listarLibros(null);

        assertEquals(1, resultado.size());
        assertEquals("Clean Code", resultado.get(0).getTitulo());

        verify(libroRepository).findAll();
    }

    @Test
    void listarLibrosVacios() {

        when(libroRepository.findAll())
                .thenReturn(List.of());

        List<LibroResponse> resultado =
                libroService.listarLibros(null);

        assertTrue(resultado.isEmpty());

        verify(libroRepository).findAll();
    }

    @Test
    void filtrarLibrosPorTitulo() {

        when(libroRepository
                .findByTituloContainingIgnoreCase("Clean"))
                .thenReturn(List.of(crearEntidad(10)));

        List<LibroResponse> resultado =
                libroService.listarLibros("Clean");

        assertEquals(1, resultado.size());
        assertEquals("Clean Code", resultado.get(0).getTitulo());

        verify(libroRepository)
                .findByTituloContainingIgnoreCase("Clean");
    }

    @Test
    void buscarLibroExistente() {

        when(libroRepository.findById(1L))
                .thenReturn(Optional.of(crearEntidad(10)));

        LibroResponse resultado =
                libroService.buscarLibro(1L);

        assertEquals(1L, resultado.getId());
        assertEquals("Clean Code", resultado.getTitulo());

        verify(libroRepository).findById(1L);
    }

    @Test
    void buscarLibroInexistente() {

        when(libroRepository.findById(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException error =
                assertThrows(
                        ResponseStatusException.class,
                        () -> libroService.buscarLibro(999L)
                );

        assertEquals(404, error.getStatusCode().value());

        verify(libroRepository).findById(999L);
    }

    @Test
    void registrarLibroCorrectamente() {

        LibroRequest request = crearRequest();

        when(libroRepository.existsByIsbn(request.getIsbn()))
                .thenReturn(false);

        when(libroRepository.saveAndFlush(any(LibroEntity.class)))
                .thenAnswer(invocation -> {

                    LibroEntity libro = invocation.getArgument(0);

                    return libro.toBuilder()
                            .id(1L)
                            .build();
                });

        LibroResponse resultado =
                libroService.crearLibro(request);

        assertEquals(1L, resultado.getId());
        assertEquals("Clean Code", resultado.getTitulo());
        assertEquals(10, resultado.getStock());

        verify(libroRepository)
                .saveAndFlush(any(LibroEntity.class));
    }

    @Test
    void registrarIsbnDuplicado() {

        LibroRequest request = crearRequest();

        when(libroRepository.existsByIsbn(request.getIsbn()))
                .thenReturn(true);

        ResponseStatusException error =
                assertThrows(
                        ResponseStatusException.class,
                        () -> libroService.crearLibro(request)
                );

        assertEquals(409, error.getStatusCode().value());

        verify(libroRepository, never())
                .saveAndFlush(any(LibroEntity.class));
    }

    @Test
    void actualizarLibroCorrectamente() {

        LibroRequest request = crearRequest();
        request.setTitulo("Clean Code Segunda Edicion");
        request.setStock(15);

        when(libroRepository.buscarParaModificar(1L))
                .thenReturn(Optional.of(crearEntidad(10)));

        when(libroRepository.existsByIsbnAndIdNot(
                request.getIsbn(), 1L))
                .thenReturn(false);

        when(libroRepository.saveAndFlush(any(LibroEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LibroResponse resultado =
                libroService.actualizarLibro(1L, request);

        assertEquals(1L, resultado.getId());
        assertEquals("Clean Code Segunda Edicion",
                resultado.getTitulo());
        assertEquals(15, resultado.getStock());

        verify(libroRepository)
                .saveAndFlush(any(LibroEntity.class));
    }

    @Test
    void actualizarLibroInexistente() {

        when(libroRepository.buscarParaModificar(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException error =
                assertThrows(
                        ResponseStatusException.class,
                        () -> libroService.actualizarLibro(
                                999L, crearRequest())
                );

        assertEquals(404, error.getStatusCode().value());

        verify(libroRepository, never())
                .saveAndFlush(any(LibroEntity.class));
    }

    @Test
    void actualizarConIsbnDuplicado() {

        LibroRequest request = crearRequest();

        when(libroRepository.buscarParaModificar(1L))
                .thenReturn(Optional.of(crearEntidad(10)));

        when(libroRepository.existsByIsbnAndIdNot(
                request.getIsbn(), 1L))
                .thenReturn(true);

        ResponseStatusException error =
                assertThrows(
                        ResponseStatusException.class,
                        () -> libroService.actualizarLibro(
                                1L, request)
                );

        assertEquals(409, error.getStatusCode().value());

        verify(libroRepository, never())
                .saveAndFlush(any(LibroEntity.class));
    }

    @Test
    void reservarEjemplaresCorrectamente() {

        when(libroRepository.buscarParaModificar(1L))
                .thenReturn(Optional.of(crearEntidad(10)));

        when(libroRepository.saveAndFlush(any(LibroEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LibroResponse resultado =
                libroService.reservarLibro(
                        1L, crearReserva(3));

        assertEquals(7, resultado.getStock());

        verify(libroRepository)
                .saveAndFlush(any(LibroEntity.class));
    }

    @Test
    void reservarTodoElStock() {

        when(libroRepository.buscarParaModificar(1L))
                .thenReturn(Optional.of(crearEntidad(10)));

        when(libroRepository.saveAndFlush(any(LibroEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LibroResponse resultado =
                libroService.reservarLibro(
                        1L, crearReserva(10));

        assertEquals(0, resultado.getStock());

        verify(libroRepository)
                .saveAndFlush(any(LibroEntity.class));
    }

    @Test
    void reservarCantidadNegativa() {

        ResponseStatusException error =
                assertThrows(
                        ResponseStatusException.class,
                        () -> libroService.reservarLibro(
                                1L, crearReserva(-3))
                );

        assertEquals(400, error.getStatusCode().value());

        verifyNoInteractions(libroRepository);
    }

    @Test
    void reservarCantidadCero() {

        ResponseStatusException error =
                assertThrows(
                        ResponseStatusException.class,
                        () -> libroService.reservarLibro(
                                1L, crearReserva(0))
                );

        assertEquals(400, error.getStatusCode().value());

        verifyNoInteractions(libroRepository);
    }

    @Test
    void reservarCantidadNula() {

        ResponseStatusException error =
                assertThrows(
                        ResponseStatusException.class,
                        () -> libroService.reservarLibro(
                                1L, crearReserva(null))
                );

        assertEquals(400, error.getStatusCode().value());

        verifyNoInteractions(libroRepository);
    }

    @Test
    void reservarLibroSinStock() {

        when(libroRepository.buscarParaModificar(1L))
                .thenReturn(Optional.of(crearEntidad(0)));

        ResponseStatusException error =
                assertThrows(
                        ResponseStatusException.class,
                        () -> libroService.reservarLibro(
                                1L, crearReserva(1))
                );

        assertEquals(409, error.getStatusCode().value());

        verify(libroRepository, never())
                .saveAndFlush(any(LibroEntity.class));
    }

    @Test
    void reservarStockInsuficiente() {

        when(libroRepository.buscarParaModificar(1L))
                .thenReturn(Optional.of(crearEntidad(5)));

        ResponseStatusException error =
                assertThrows(
                        ResponseStatusException.class,
                        () -> libroService.reservarLibro(
                                1L, crearReserva(20))
                );

        assertEquals(422, error.getStatusCode().value());

        verify(libroRepository, never())
                .saveAndFlush(any(LibroEntity.class));
    }

    @Test
    void reservarLibroInexistente() {

        when(libroRepository.buscarParaModificar(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException error =
                assertThrows(
                        ResponseStatusException.class,
                        () -> libroService.reservarLibro(
                                999L, crearReserva(2))
                );

        assertEquals(404, error.getStatusCode().value());

        verify(libroRepository, never())
                .saveAndFlush(any(LibroEntity.class));
    }

    @Test
    void eliminarLibroCorrectamente() {

        LibroEntity libro = crearEntidad(10);

        when(libroRepository.buscarParaModificar(1L))
                .thenReturn(Optional.of(libro));

        assertDoesNotThrow(
                () -> libroService.eliminarLibro(1L));

        verify(libroRepository).delete(libro);
    }

    @Test
    void eliminarLibroInexistente() {

        when(libroRepository.buscarParaModificar(999L))
                .thenReturn(Optional.empty());

        ResponseStatusException error =
                assertThrows(
                        ResponseStatusException.class,
                        () -> libroService.eliminarLibro(999L)
                );

        assertEquals(404, error.getStatusCode().value());

        verify(libroRepository, never())
                .delete(any(LibroEntity.class));
    }
}
