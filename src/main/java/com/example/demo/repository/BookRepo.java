package com.example.demo.repository;

import com.example.demo.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookRepo extends JpaRepository<Book, Long> {
    @Query(nativeQuery = true,
            value = "select book.*, image.url from book left join image " +
                    "on book.id = image.book_id")
    public List<Object[]> GetBooksAndImages();
}
