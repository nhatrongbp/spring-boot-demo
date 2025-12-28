package com.example.demo.repository;

import com.example.demo.model.BookOrder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface BookOrderRepo extends JpaRepository<BookOrder, Long> {
    @Query(nativeQuery = true,
            value = "SELECT book_order.*, book.title FROM book_order LEFT JOIN book " +
                    "ON book_order.book_id = book.id")
    List<Object[]> getOrdersAndBooks();

    @Query(nativeQuery = true,
            value = "SELECT book_order.*, book.title FROM book_order JOIN book " +
                    "ON book_order.book_id = book.id AND book_order.user = :userName")
    List<Object[]> getUserOrdersAndBooks(String userName);

//    @Transactional
//    @Modifying(clearAutomatically = true)
//    @Query(nativeQuery = true,
//    value = "UPDATE book_order SET order_status = :orderStatus WHERE id = :orderId")
//    void updateOrderStatus(Long orderId, int orderStatus);
}
