package dev.cristiano.estoque.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import dev.cristiano.estoque.domain.*;
import dev.cristiano.estoque.repository.*;
import dev.cristiano.estoque.service.dto.CategoryCommand;
import dev.cristiano.estoque.exception.CategoryNotFoundException;
import dev.cristiano.estoque.service.impl.CategoryServiceImpl;

@ExtendWith(MockitoExtension.class)
class CategoryServiceImplTest {

    @Mock
    private CategoryRepository repo;

    @InjectMocks
    private CategoryServiceImpl service;

    @Test
    void create_ShouldReturnCategoryResponse() {
        when(repo.save(any(Category.class))).thenAnswer(inv -> {
            Category c = inv.getArgument(0);
            c.setId(UUID.randomUUID());
            return c;
        });
        var resp = service.create(new CategoryCommand("Tech", "Desc"));
        assertNotNull(resp.id());
        assertEquals("Tech", resp.name());
    }

    @Test
    void findById_ShouldThrow_WhenNotFound() {
        when(repo.findById(any())).thenReturn(Optional.empty());
        assertThrows(CategoryNotFoundException.class, () -> service.findById(UUID.randomUUID()));
    }

    @Test
    void deleteById_ShouldCallRepository() {
        when(repo.findById(any())).thenReturn(Optional.of(new Category()));
        service.deleteById(UUID.randomUUID());
        verify(repo, times(1)).delete(any(Category.class));
    }
}
