package com.example.demo.service;

import com.example.demo.dto.BookDto;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.mapper.BookMapper;
import com.example.demo.model.Book;
import com.example.demo.repository.BookRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;
import java.util.Objects;

@Service
@Transactional
public class BookService {

    private final BookRepository repository;

    public BookService(BookRepository repository) {
        this.repository = repository;
    }

    // Create - transactional (write)
    public BookDto create(BookDto dto) {
        if (dto == null) throw new IllegalArgumentException("BookDto cannot be null");

        // ignore any incoming id for create
        dto.setId(null);

        Book book = BookMapper.toEntity(dto);
        Book saved = repository.save(book);
        return BookMapper.toDto(saved);
    }

    // Read (single) - readOnly
    @Transactional(readOnly = true)
    public BookDto getById(Long id) {
        Book book = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id " + id));
        return BookMapper.toDto(book);
    }

    // Read (list / search) - readOnly
    @Transactional(readOnly = true)
    public List<BookDto> getAll(String title, String author) {
        String t = StringUtils.hasText(title) ? title.trim() : null;
        String a = StringUtils.hasText(author) ? author.trim() : null;

        List<Book> list;
        if (t != null && a != null) {
            list = repository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(t, a);
        } else if (t != null) {
            list = repository.findByTitleContainingIgnoreCase(t);
        } else if (a != null) {
            list = repository.findByAuthorContainingIgnoreCase(a);
        } else {
            list = repository.findAll();
        }
        return list.stream().map(BookMapper::toDto).collect(Collectors.toList());
    }

    // Update - transactional (write)
    public BookDto update(Long id, BookDto dto) {
        if (dto == null) throw new IllegalArgumentException("BookDto cannot be null");

        // optional: protect against id mismatch between path and payload
        if (dto.getId() != null && !Objects.equals(dto.getId(), id)) {
            throw new IllegalArgumentException("DTO id must be null or match path id");
        }

        Book existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id " + id));

        BookMapper.updateEntityFromDto(dto, existing);
        Book saved = repository.save(existing);
        return BookMapper.toDto(saved);
    }

    // Delete - transactional (write)
    public void delete(Long id) {
        // Option 1: throw custom exception with message if not found (current behavior)
        Book existing = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id " + id));
        repository.delete(existing);

        // Option 2 (faster, one-liner) if you don't need a custom exception message:
        // if (!repository.existsById(id)) throw new ResourceNotFoundException(...);
        // repository.deleteById(id);
    }
}
