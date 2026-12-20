package ru.asu.supplier.service;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import ru.asu.supplier.dto.SupplierProductDto;
import ru.asu.supplier.model.SupplierProduct;
import ru.asu.supplier.repo.SupplierProductRepository;
import java.util.List;
@Service
public class SupplierProductService {
 private final SupplierProductRepository repository;
 public SupplierProductService(SupplierProductRepository repository){this.repository=repository;}
 public List<SupplierProductDto> findAll(){return repository.findAll().stream().map(this::dto).toList();}
 public SupplierProductDto findById(long id){return dto(repository.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Product not found: "+id)));}
 private SupplierProductDto dto(SupplierProduct p){return new SupplierProductDto(p.getId(),p.getSupplierName(),p.getProductName(),p.getPrice(),p.getAvailableQuantity(),p.getAvailableQuantity()>0);}
}
