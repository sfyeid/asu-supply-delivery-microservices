package ru.asu.order.repo;
import org.springframework.data.jpa.repository.JpaRepository;import ru.asu.order.model.PurchaseOrder;
public interface OrderRepository extends JpaRepository<PurchaseOrder,Long>{}
