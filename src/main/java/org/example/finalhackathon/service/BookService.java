package org.example.finalhackathon.service;

import org.example.finalhackathon.model.dto.BookDTO;
import org.example.finalhackathon.model.entity.Book;
import org.example.finalhackathon.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {
    private final BookRepository bookRepository;
    private final UploadImage uploadImage;

    public BookService(BookRepository bookRepository, UploadImage uploadImage) {
        this.bookRepository = bookRepository;
        this.uploadImage = uploadImage;
    }

    public List<Book> findAll() {
        return bookRepository.findAll();
    }

    private Book mapToBook(BookDTO bookDTO) {
        return new Book(
                bookDTO.getBookId(),
                bookDTO.getTitle(),
                bookDTO.getAuthor(),
                bookDTO.getQuantity(),
                uploadImage.upload(bookDTO.getCoverImage())
        );
    }

    public void addBook(BookDTO bookDTO) {
        bookDTO.setBookId(System.currentTimeMillis());
        Book book = mapToBook(bookDTO);
        // Đường dẫn avatar mặc định nếu người dùng không up ảnh
        if (book.getCoverImage() == null || book.getCoverImage().isBlank()) {
            book.setCoverImage("/images/default.png");
        }
        bookRepository.findAll().add(book);
    }

    public void editBook(Long bookId, BookDTO bookDTO) {
        Book book = findById(bookId);
        book.setTitle(bookDTO.getTitle());
        book.setAuthor(bookDTO.getAuthor());
        book.setQuantity(bookDTO.getQuantity());
        // Sửa avatar nếu thay đổi
        if (bookDTO.getCoverImage() != null && !bookDTO.getCoverImage().isEmpty()) {
            // Kiểm tra nếu up ảnh không đúng định dạng đường dẫn sẽ là null
            // Nếu không null set lại avatar
            String urlImage = uploadImage.upload(bookDTO.getCoverImage());
            if (urlImage != null) {
                book.setCoverImage(urlImage);
            }
        }
    }

    public void deleteBook(Long bookId) {
        bookRepository.findAll().removeIf(book -> book.getBookId().equals(bookId));
    }

    public Book findById(Long id) {
        return bookRepository.findAll().stream().filter(b -> b.getBookId().equals(id))
                .findFirst().orElse(null);
    }
}
