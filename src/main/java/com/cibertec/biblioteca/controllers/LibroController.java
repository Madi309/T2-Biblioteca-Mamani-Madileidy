package com.cibertec.biblioteca.controllers;

import com.cibertec.biblioteca.dto.LibroRequest;
import com.cibertec.biblioteca.dto.LibroResponse;
import com.cibertec.biblioteca.dto.ReservaRequest;
import com.cibertec.biblioteca.services.ILibroService;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/libros")
@RequiredArgsConstructor
public class LibroController {

    private final ILibroService libroService;

    @GetMapping
    public ResponseEntity<List<LibroResponse>> listarLibros(
            @RequestParam(name = "titulo", required = false)
            String titulo) {

        return ResponseEntity.ok(
                libroService.listarLibros(titulo)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<LibroResponse> buscarLibro(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                libroService.buscarLibro(id)
        );
    }

    @PostMapping
    public ResponseEntity<LibroResponse> crearLibro(
            @Valid @RequestBody LibroRequest request) {

        LibroResponse libro =
                libroService.crearLibro(request);

        return ResponseEntity
                .created(URI.create("/api/libros/" + libro.getId()))
                .body(libro);
    }

    @PutMapping("/{id}")
    public ResponseEntity<LibroResponse> actualizarLibro(
            @PathVariable("id") Long id,
            @Valid @RequestBody LibroRequest request) {

        return ResponseEntity.ok(
                libroService.actualizarLibro(id, request)
        );
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarLibro(
            @PathVariable("id") Long id) {

        libroService.eliminarLibro(id);

        return ResponseEntity.noContent().build();
    }


    @PostMapping("/{id}/reservas")
    public ResponseEntity<LibroResponse> reservarLibro(
            @PathVariable("id") Long id,
            @Valid @RequestBody ReservaRequest request) {

        return ResponseEntity.ok(
                libroService.reservarLibro(id, request)
        );
    }

}
