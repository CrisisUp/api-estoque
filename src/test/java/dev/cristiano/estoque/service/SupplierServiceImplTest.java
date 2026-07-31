package dev.cristiano.estoque.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import dev.cristiano.estoque.domain.Supplier;
import dev.cristiano.estoque.exception.CnpjAlreadyExistsException;
import dev.cristiano.estoque.exception.SupplierNotFoundException;
import dev.cristiano.estoque.repository.SupplierRepository;
import dev.cristiano.estoque.service.dto.SupplierCommand;
import dev.cristiano.estoque.service.impl.SupplierServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@ExtendWith(MockitoExtension.class)
class SupplierServiceImplTest {

    @Mock
    private SupplierRepository supplierRepository;

    @InjectMocks
    private SupplierServiceImpl service;

    private final SupplierCommand command = new SupplierCommand("Tech Supply", "11222333000181",
            "João", "joao@tech.com", "11999999999");

    @Test
    void create_ShouldReturnSupplierResponse() {
        when(supplierRepository.existsByCnpj("11222333000181")).thenReturn(false);
        when(supplierRepository.save(any(Supplier.class))).thenAnswer(inv -> {
            Supplier s = inv.getArgument(0);
            s.setId(UUID.randomUUID());
            return s;
        });

        var response = service.create(command);
        assertNotNull(response.id());
        assertEquals("Tech Supply", response.name());
        assertEquals("11222333000181", response.cnpj());
    }

    @Test
    void create_ShouldThrow_WhenCnpjExists() {
        when(supplierRepository.existsByCnpj("11222333000181")).thenReturn(true);

        assertThrows(CnpjAlreadyExistsException.class, () -> service.create(command));
        verify(supplierRepository, never()).save(any());
    }

    @Test
    void findAll_ShouldReturnList() {
        var supplier = new Supplier();
        supplier.setId(UUID.randomUUID());
        supplier.setName("Tech Supply");
        when(supplierRepository.findAll()).thenReturn(List.of(supplier));

        var result = service.findAll();
        assertEquals(1, result.size());
        assertEquals("Tech Supply", result.get(0).name());
    }

    @Test
    void findById_ShouldReturnSupplier() {
        var id = UUID.randomUUID();
        var supplier = new Supplier();
        supplier.setId(id);
        supplier.setName("Tech Supply");
        when(supplierRepository.findById(id)).thenReturn(Optional.of(supplier));

        var response = service.findById(id);
        assertEquals("Tech Supply", response.name());
    }

    @Test
    void findById_ShouldThrow_WhenNotFound() {
        when(supplierRepository.findById(any())).thenReturn(Optional.empty());
        assertThrows(SupplierNotFoundException.class, () -> service.findById(UUID.randomUUID()));
    }

    @Test
    void update_ShouldReturnUpdatedSupplier() {
        var id = UUID.randomUUID();
        var existing = new Supplier();
        existing.setId(id);
        existing.setName("Old Name");
        existing.setCnpj("11222333000181");

        when(supplierRepository.findById(id)).thenReturn(Optional.of(existing));
        when(supplierRepository.findByCnpj("99888777000155")).thenReturn(Optional.empty());
        when(supplierRepository.save(any(Supplier.class))).thenAnswer(inv -> inv.getArgument(0));

        var cmd = new SupplierCommand("New Name", "99888777000155", null, null, null);
        var response = service.update(id, cmd);

        assertEquals("New Name", response.name());
        assertEquals("99888777000155", response.cnpj());
    }

    @Test
    void update_ShouldThrow_WhenCnpjAlreadyUsedByOtherSupplier() {
        var id = UUID.randomUUID();
        var otherId = UUID.randomUUID();
        var existing = new Supplier();
        existing.setId(id);
        var otherSupplier = new Supplier();
        otherSupplier.setId(otherId);
        otherSupplier.setCnpj("99888777000155");

        when(supplierRepository.findById(id)).thenReturn(Optional.of(existing));
        when(supplierRepository.findByCnpj("99888777000155")).thenReturn(Optional.of(otherSupplier));

        var cmd = new SupplierCommand("New Name", "99888777000155", null, null, null);
        assertThrows(CnpjAlreadyExistsException.class, () -> service.update(id, cmd));
    }

    @Test
    void update_ShouldNotThrow_WhenUpdatingOwnCnpj() {
        var id = UUID.randomUUID();
        var existing = new Supplier();
        existing.setId(id);
        existing.setCnpj("11222333000181");

        when(supplierRepository.findById(id)).thenReturn(Optional.of(existing));
        when(supplierRepository.findByCnpj("11222333000181")).thenReturn(Optional.of(existing));
        when(supplierRepository.save(any(Supplier.class))).thenAnswer(inv -> inv.getArgument(0));

        var cmd = new SupplierCommand("New Name", "11222333000181", null, null, null);
        assertDoesNotThrow(() -> service.update(id, cmd));
    }

    @Test
    void deleteById_ShouldCallRepository() {
        var id = UUID.randomUUID();
        var supplier = new Supplier();
        supplier.setId(id);
        when(supplierRepository.findById(id)).thenReturn(Optional.of(supplier));

        service.deleteById(id);
        verify(supplierRepository).delete(supplier);
    }

    @Test
    void deleteById_ShouldThrow_WhenNotFound() {
        when(supplierRepository.findById(any())).thenReturn(Optional.empty());
        assertThrows(SupplierNotFoundException.class, () -> service.deleteById(UUID.randomUUID()));
    }
}