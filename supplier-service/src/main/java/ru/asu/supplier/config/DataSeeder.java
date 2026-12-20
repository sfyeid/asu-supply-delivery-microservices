package ru.asu.supplier.config;
import org.springframework.boot.CommandLineRunner;import org.springframework.context.annotation.Bean;import org.springframework.context.annotation.Configuration;
import ru.asu.supplier.repo.SupplierProductRepository;import ru.asu.supplier.model.SupplierProduct;import java.math.BigDecimal;
@Configuration public class DataSeeder {
 @Bean CommandLineRunner seed(SupplierProductRepository repo){return args->{if(repo.count()==0){repo.save(new SupplierProduct("ООО Вектор","Кофемашина",new BigDecimal("18990.00"),12));repo.save(new SupplierProduct("ИП Смирнов","Клавиатура",new BigDecimal("2500.00"),30));repo.save(new SupplierProduct("ООО ТехноСнаб","Монитор",new BigDecimal("14500.00"),8));}};}
}
