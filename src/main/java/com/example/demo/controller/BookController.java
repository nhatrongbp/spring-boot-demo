package com.example.demo.controller;

import com.example.demo.model.Book;
import com.example.demo.model.Comment;
import com.example.demo.model.Image;
import com.example.demo.repository.BookRepo;
import com.example.demo.repository.CommentRepo;
import com.example.demo.repository.ImageRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.util.List;
import java.util.Map;

@RestController
@CrossOrigin
public class BookController {
    @Autowired
    private BookRepo bookRepo;
    @Autowired
    private CommentRepo commentRepo;
    @Autowired
    private ImageRepo imageRepo;

    private CloudinaryService cloudinaryService;// = new CloudinaryService();

    @PostMapping("/book")
    Book newBook(@RequestBody Book book) throws ResponseStatusException {
        if(book.getPages() <= 0 || book.getPrice() < 0 || book.getRemaining() < 0){
            throw new ResponseStatusException(
                    HttpStatus.NOT_ACCEPTABLE,
                    "Invalid book data"
            );
        }
        return bookRepo.save(book);
    }

    @GetMapping("/books")
    List<Book> getAllBooks() throws ResponseStatusException{
        return bookRepo.findAll();
    }

    @GetMapping("/booksandimages")
    List<Object[]> getAllBooksAndImages() throws ResponseStatusException{ return bookRepo.GetBooksAndImages();}

    @GetMapping("book/{id}")
    Book getBookById(@PathVariable Long id) throws ResponseStatusException{
        return bookRepo.findById(id)
                .orElseThrow(()->new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        String.format("Book with id %d not existed", id)
                ));
    }

    @PutMapping("book/{id}")
    Book updateBook(@RequestBody Book newBook, @PathVariable Long id) throws ResponseStatusException{
        if(newBook.getPages() <= 0 || newBook.getPrice() < 0 || newBook.getRemaining() < 0){
            throw new ResponseStatusException(
                    HttpStatus.NOT_ACCEPTABLE,
                    "Invalid book data"
            );
        }
        return bookRepo.findById(id)
                .map(book -> {
                    book.setAuthor(newBook.getAuthor());
                    book.setCategory(newBook.getCategory());
                    book.setDescription(newBook.getDescription());
                    book.setPages(newBook.getPages());
                    book.setPublish(newBook.getPublish());
                    book.setTitle(newBook.getTitle());
                    book.setPrice(newBook.getPrice());
                    book.setRemaining(newBook.getRemaining());
                    return bookRepo.save(book);
                }).orElseThrow(()->new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        String.format("Book with id %d not existed", id)
                ));
    }

    @DeleteMapping("book/{id}")
    String deleteBook(@PathVariable Long id) throws ResponseStatusException, IOException {
        if(!bookRepo.existsById(id)){
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    String.format("Book with id %d not existed", id)
            );
        }
        bookRepo.deleteById(id);
        List<Comment> comments = commentRepo.findByBookId(id);
        for (Comment comment : comments) {
            commentRepo.deleteById(comment.getId());
        }
        // delete image
        Image image = imageRepo.findByBookId(id);
        if(image != null){
            System.out.println(image.getPublicId());
            Map result = cloudinaryService.delete(image.getPublicId());
            imageRepo.deleteById(image.getId());
        }
        return "Deleted id " + id;
    }
}
