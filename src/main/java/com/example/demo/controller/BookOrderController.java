package com.example.demo.controller;

import com.example.demo.model.Book;
import com.example.demo.model.BookOrder;
import com.example.demo.repository.BookOrderRepo;
import com.example.demo.repository.BookRepo;
import com.example.demo.repository.UserRepo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@CrossOrigin
public class BookOrderController {
    @Autowired
    private BookOrderRepo bookOrderRepo;

    @Autowired
    private BookRepo bookRepo;

    @Autowired
    private UserRepo userRepo;

    @PostMapping("/order")
    BookOrder newOrder(@RequestBody BookOrder bookOrder) throws ResponseStatusException{
        Book book = bookRepo.findById(bookOrder.getBookId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        String.format("Book with id %d not found", bookOrder.getBookId())
                ));
        if(book.getRemaining() == 0){
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    String.format("The book \"%s\" is currently out of stock", book.getTitle())
            );
        }
        if(book.getRemaining() < bookOrder.getNumOfBooks() || bookOrder.getNumOfBooks() <= 0){
            throw new ResponseStatusException(
                    HttpStatus.NOT_ACCEPTABLE,
                    String.format("The book \"%s\" has only %d item(s) left in stock", book.getTitle(), book.getRemaining())
            );
        }
        bookRepo.findById(bookOrder.getBookId())
                .map(newBook -> {
                    newBook.setRemaining(book.getRemaining() - bookOrder.getNumOfBooks());
                    return bookRepo.save(newBook);
                });
        return bookOrderRepo.save(bookOrder);
    }

    @GetMapping("/orders")
    List<Object[]> getAllOrders() throws ResponseStatusException{
        return bookOrderRepo.getOrdersAndBooks();
    }

    @GetMapping("/orders/{user}")
    List<Object[]> getUserOrders(@PathVariable String user) throws ResponseStatusException{
        if(userRepo.findByName(user) == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    String.format("User \"%s\" is not existed", user)
            );
        }
        return bookOrderRepo.getUserOrdersAndBooks(user);
    }

    @PutMapping("/order/{id}")
    BookOrder updateOrder(@PathVariable Long id, @RequestBody BookOrder newBookOrder) throws ResponseStatusException{
        return bookOrderRepo.findById(id).map(bookOrder -> {
                if(bookOrder.getOrderStatus() == BookOrder.REPORTED){
                    System.out.println("reported");
                    throw new ResponseStatusException(
                            HttpStatus.NOT_ACCEPTABLE,
                            String.format("This order is already reported at %s", bookOrder.getDeliverTime())
                    );
                }
                bookOrder.setDeliverTime(newBookOrder.getDeliverTime());
                bookOrder.setOrderStatus(newBookOrder.getOrderStatus());
                if(newBookOrder.getOrderStatus() == BookOrder.REPORTED && bookRepo.existsById(newBookOrder.getBookId())){
                    Book book = bookRepo.findById(newBookOrder.getBookId())
                            .orElseThrow(() -> new ResponseStatusException(
                                    HttpStatus.NOT_FOUND,
                                    String.format("Book with id %d not found", newBookOrder.getBookId())
                            ));
                    bookRepo.findById(bookOrder.getBookId())
                            .map(newBook -> {
                                newBook.setRemaining(book.getRemaining() + bookOrder.getNumOfBooks());
                                return bookRepo.save(newBook);
                            });
                }
                return bookOrderRepo.save(bookOrder);
        }).orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND,
                String.format("Book order with id %d not found", newBookOrder.getId())
        ));
    }
}
