package com.cibertec.biblioteca.dto;

import com.cibertec.biblioteca.entity.LibroEntity;
import lombok.Getter;

@Getter
public class LibroResponse {

    private Long id;
    private String titulo;
    private String autor;
    private String isbn;
    private Integer stock;

    private LibroResponse(Builder builder) {
        this.id = builder.id;
        this.titulo = builder.titulo;
        this.autor = builder.autor;
        this.isbn = builder.isbn;
        this.stock = builder.stock;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static LibroResponse transform(LibroEntity entity) {

        return LibroResponse.builder()
                .id(entity.getId())
                .titulo(entity.getTitulo())
                .autor(entity.getAutor())
                .isbn(entity.getIsbn())
                .stock(entity.getStock())
                .build();
    }

    public static class Builder {

        private Long id;
        private String titulo;
        private String autor;
        private String isbn;
        private Integer stock;

        public Builder id(Long id) {
            this.id = id;
            return this;
        }

        public Builder titulo(String titulo) {
            this.titulo = titulo;
            return this;
        }

        public Builder autor(String autor) {
            this.autor = autor;
            return this;
        }

        public Builder isbn(String isbn) {
            this.isbn = isbn;
            return this;
        }

        public Builder stock(Integer stock) {
            this.stock = stock;
            return this;
        }

        public LibroResponse build() {
            return new LibroResponse(this);
        }
    }
}

