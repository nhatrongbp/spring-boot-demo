package com.example.demo.model;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;

@Entity
public class BookOrder {
    @Id
    @GeneratedValue
    private Long id;
    private Long bookId;
    private String user;
    private int numOfBooks;
    private String orderTime;
    private int orderStatus;
    private int price;
    private String deliverTime;
    public static final int NOT_REPORTED = 0;
    public static final int REPORTED = -1;

    public BookOrder() {
    }

    public BookOrder(Long id, Long bookId, String user, int numOfBooks, String orderTime, int orderStatus, int price, String deliverTime) {
        this.id = id;
        this.bookId = bookId;
        this.user = user;
        this.numOfBooks = numOfBooks;
        this.orderTime = orderTime;
        this.orderStatus = orderStatus;
        this.price = price;
        this.deliverTime = deliverTime;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public int getNumOfBooks() {
        return numOfBooks;
    }

    public void setNumOfBooks(int numOfBooks) {
        this.numOfBooks = numOfBooks;
    }

    public String getOrderTime() {
        return orderTime;
    }

    public void setOrderTime(String orderTime) {
        this.orderTime = orderTime;
    }

    public int getOrderStatus() {
        return orderStatus;
    }

    public void setOrderStatus(int orderStatus) {
        this.orderStatus = orderStatus;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public String getDeliverTime() {
        return deliverTime;
    }

    public void setDeliverTime(String deliverTime) {
        this.deliverTime = deliverTime;
    }
}