package uk.ac.westminster.products_api.repository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import uk.ac.westminster.products_api.DigitalProduct;
import uk.ac.westminster.products_api.Product;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryProductRepositoryTest {
    private InMemoryProductRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryProductRepository();
    }

    @Test
    void shouldAssignIdWhenSavingNewProduct() {
        Product notes = new DigitalProduct(null, "Course notes", 4.99, "/dl/2", 1.1);

        Product saved = repository.save(notes);

        assertNotNull(saved.getId());
        assertSame(notes, repository.findById(saved.getId()).orElseThrow());
    }

    @Test
    void shouldReturnEmptyWhenIdDoesNotExist() {
        Long missingId = 99L;

        var result = repository.findById(missingId);

        assertTrue(result.isEmpty());
    }

    @Test
    void shouldDeleteProduct() {
        Product saved = repository.save(new DigitalProduct(null, "Course notes", 4.99, "/dl/2", 1.1));
        Long id = saved.getId();
        assertTrue(repository.findById(id).isPresent());

        repository.delete(id);

        assertTrue(repository.findById(id).isEmpty());
    }
}
