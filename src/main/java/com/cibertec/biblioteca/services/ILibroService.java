package com.cibertec.biblioteca.services;

import com.cibertec.biblioteca.dto.LibroRequest;
import com.cibertec.biblioteca.dto.LibroResponse;
import com.cibertec.biblioteca.dto.ReservaRequest;

import java.util.List;

public interface ILibroService {

    List<LibroResponse> listarLibros(String titulo);

    LibroResponse buscarLibro(Long id);

    LibroResponse crearLibro(LibroRequest request);

    LibroResponse actualizarLibro(Long id, LibroRequest request);

    void eliminarLibro(Long id);

    LibroResponse reservarLibro(Long id, ReservaRequest request);

}
