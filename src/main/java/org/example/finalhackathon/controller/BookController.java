package org.example.finalhackathon.controller;

import jakarta.validation.Valid;
import jdk.dynalink.linker.LinkerServices;
import org.example.finalhackathon.model.dto.BookDTO;
import org.example.finalhackathon.model.entity.Book;
import org.example.finalhackathon.service.BookService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class BookController {
    private BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @GetMapping("/")
    public String viewListBook(Model model, @RequestParam(value = "search", required = false) String keyword) {
        List<Book> result = bookService.findAll();
        if (keyword != null && !keyword.isBlank()) {
            result = result.stream().filter(b -> b.getTitle().toLowerCase().contains(keyword.toLowerCase()) || b.getAuthor().toLowerCase().contains(keyword.toLowerCase())).toList();
        }
        model.addAttribute("books", result);
        return "books";
    }

    @GetMapping("/add-book")
    public String showFormAddBook(
            Model model,
            @RequestParam(value = "bookId", required = false) Long bookId
    ) {
        // Trường hợp id == null thêm sách
        if (bookId == null) {
            model.addAttribute("book", new BookDTO());
        } else {
            // Trường hợp có id sửa sách vào fill dữ liệu cũ
            Book book = bookService.findById(bookId);
            if (book == null) {
                return "redirect:/";
            }
            model.addAttribute("book", book);
        }
        return "book-form";
    }

    @PostMapping("/add-book")
    public String saveBook(
            @Valid @ModelAttribute("book") BookDTO bookDTO,
            BindingResult bindingResult,
            Model model,
            @RequestParam(value = "bookId", required = false) Long bookId
    ) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("book", bookDTO);
            return "book-form";
        }
        if (bookId == null) {
            bookService.addBook(bookDTO);
        } else {
            bookService.editBook(bookId, bookDTO);
        }
        return "redirect:/";
    }

    @GetMapping("/delete-book")
    public String deleteBook(@RequestParam("bookId") Long bookId) {
        bookService.deleteBook(bookId);
        return "redirect:/";
    }
}
