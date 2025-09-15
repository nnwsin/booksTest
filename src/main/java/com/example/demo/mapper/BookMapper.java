package com.example.demo.mapper;


import com.example.demo.dto.BookDto;
import com.example.demo.model.Book;

public class BookMapper {

    public static BookDto toDto(Book entity) {
        if (entity == null) return null;
        return new BookDto(
                entity.getId(),
                entity.getTitle(),
                entity.getAuthor(),
                entity.getGenre(),
                entity.getAvailableCopies()
        );
    }

    public static Book toEntity(BookDto dto) {
        if (dto == null) return null;
        Book book = new Book();
        book.setId(dto.getId()); // usually null for create
        book.setTitle(dto.getTitle());
        book.setAuthor(dto.getAuthor());
        book.setGenre (dto.getGenre());
        book.setAvailableCopies(dto.getAvailableCopies() == null ? 0 : dto.getAvailableCopies());
        return book;
    }

    public static void updateEntityFromDto(BookDto dto, Book entity) {
        if (dto.getTitle() != null) entity.setTitle(dto.getTitle());
        if (dto.getAuthor() != null) entity.setAuthor(dto.getAuthor());
        if (dto.getGenre() != null) entity.setGenre(dto.getGenre());
        if (dto.getAvailableCopies() != null) entity.setAvailableCopies(dto.getAvailableCopies());
    }
}
