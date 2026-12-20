package ru.asu.supplier.repo;
import org.springframework.data.jpa.repository.JpaRepository;
import ru.asu.supplier.model.SupplierProduct;
public interface SupplierProductRepository extends JpaRepository<SupplierProduct,Long> {}
