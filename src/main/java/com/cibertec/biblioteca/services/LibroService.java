package com.cibertec.biblioteca.services;

import com.cibertec.biblioteca.dto.LibroRequest;
import com.cibertec.biblioteca.dto.LibroResponse;
import com.cibertec.biblioteca.dto.ReservaRequest;
import com.cibertec.biblioteca.entity.LibroEntity;
import com.cibertec.biblioteca.repositories.LibroRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LibroService implements ILibroService {

    private final LibroRepository libroRepository;

    @Override
    @Transactional(readOnly = true)
    public List<LibroResponse> listarLibros(String titulo) {

        List<LibroEntity> libros;

        if (titulo == null || titulo.isBlank()) {
            libros = libroRepository.findAll();
        } else {
            libros = libroRepository
                    .findByTituloContainingIgnoreCase(titulo);
        }

        return libros.stream()
                .map(LibroResponse::transform)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public LibroResponse buscarLibro(Long id) {

        LibroEntity libro = libroRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró el libro solicitado"
                ));

        return LibroResponse.transform(libro);
    }

    @Override
    @Transactional
    public LibroResponse crearLibro(LibroRequest request) {

        if (libroRepository.existsByIsbn(request.getIsbn())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe un libro registrado con este código ISBN"
            );
        }

        LibroEntity libro = LibroEntity.builder()
                .titulo(request.getTitulo())
                .autor(request.getAutor())
                .isbn(request.getIsbn())
                .stock(request.getStock())
                .build();

        LibroEntity guardado =
                libroRepository.saveAndFlush(libro);

        return LibroResponse.transform(guardado);
    }

    @Override
    @Transactional
    public LibroResponse actualizarLibro(
            Long id, LibroRequest request) {

        LibroEntity libro = obtenerLibroParaModificar(id);

        if (libroRepository.existsByIsbnAndIdNot(
                request.getIsbn(), id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El código ISBN ingresado pertenece a otro libro"
            );
        }

        LibroEntity actualizado = libro.toBuilder()
                .titulo(request.getTitulo())
                .autor(request.getAutor())
                .isbn(request.getIsbn())
                .stock(request.getStock())
                .build();

        LibroEntity guardado =
                libroRepository.saveAndFlush(actualizado);

        return LibroResponse.transform(guardado);
    }

    @Override
    @Transactional
    public void eliminarLibro(Long id) {

        LibroEntity libro = obtenerLibroParaModificar(id);

        libroRepository.delete(libro);
    }

    @Override
    @Transactional
    public LibroResponse reservarLibro(
            Long id, ReservaRequest request) {

        Integer cantidad = request.getCantidad();

        if (cantidad == null || cantidad <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Debe reservar como mínimo un ejemplar"
            );
        }

        LibroEntity libro = obtenerLibroParaModificar(id);

        if (libro.getStock() == 0) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El libro no cuenta con ejemplares disponibles"
            );
        }

        if (cantidad > libro.getStock()) {

            throw new ResponseStatusException(
                    HttpStatus.UNPROCESSABLE_CONTENT,
                    "La cantidad solicitada supera los ejemplares disponibles"
            );
        }

        LibroEntity actualizado = libro.toBuilder()
                .stock(libro.getStock() - cantidad)
                .build();

        LibroEntity guardado =
                libroRepository.saveAndFlush(actualizado);

        return LibroResponse.transform(guardado);
    }

    private LibroEntity obtenerLibroParaModificar(Long id) {

        return libroRepository.buscarParaModificar(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No se encontró el libro solicitado"
                ));
    }
}
