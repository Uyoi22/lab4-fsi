package com.techstock.inventory.config;

import com.techstock.inventory.model.MonthlyCashFlow;
import com.techstock.inventory.model.Product;
import com.techstock.inventory.model.Supplier;
import com.techstock.inventory.repository.MonthlyCashFlowRepository;
import com.techstock.inventory.repository.ProductRepository;
import com.techstock.inventory.repository.SupplierRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.List;

@Component
public class DataSeeder implements CommandLineRunner {

    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final MonthlyCashFlowRepository cashFlowRepository;

    public DataSeeder(
            SupplierRepository supplierRepository,
            ProductRepository productRepository,
            MonthlyCashFlowRepository cashFlowRepository) {
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.cashFlowRepository = cashFlowRepository;
    }

    @Override
    public void run(String... args) {
        if (supplierRepository.count() > 0) {
            return;
        }

        Supplier techDist = supplierRepository.save(new Supplier(
                "TechDist Mayorista", "compras@techdist.com", "+57 601 440 2200", 3, "Crédito 30 días", 4.8));
        Supplier andesHw = supplierRepository.save(new Supplier(
                "Andes Hardware S.A.", "ventas@andeshw.com", "+57 604 312 8890", 5, "Contado / 15 días", 4.5));
        Supplier cloudSoft = supplierRepository.save(new Supplier(
                "CloudSoft Partner", "licencias@cloudsoft.co", "+57 601 775 1100", 1, "Crédito 15 días", 4.9));
        Supplier powerInfra = supplierRepository.save(new Supplier(
                "PowerInfra Enterprise", "pedidos@powerinfra.com", "+57 602 550 9040", 7, "Crédito 45 días", 4.6));

        List<Product> products = List.of(
                // 6 productos críticos (currentStock <= minStock) con rotación saludable (<= 90 días)
                new Product("LAP-DEL-001", "Dell Latitude 5440 i7 16GB", "Dell", "Portátiles", "Empresarial",
                        new BigDecimal("920.00"), new BigDecimal("1180.00"), 2, 5, 12, 18, techDist),
                new Product("LAP-LEN-002", "Lenovo ThinkPad E14 Gen 5", "Lenovo", "Portátiles", "Empresarial",
                        new BigDecimal("780.00"), new BigDecimal("990.00"), 3, 4, 10, 22, techDist),
                new Product("SW-MS-003", "Licencia Microsoft 365 Business", "Microsoft", "Software", "Productividad",
                        new BigDecimal("120.00"), new BigDecimal("155.00"), 4, 8, 20, 12, cloudSoft),
                new Product("CMP-SAM-004", "SSD NVMe Samsung 990 Pro 2TB", "Samsung", "Componentes", "Almacenamiento",
                        new BigDecimal("135.00"), new BigDecimal("185.00"), 3, 6, 15, 15, andesHw),
                new Product("ACC-LOG-005", "Mouse Logitech MX Master 3S", "Logitech", "Accesorios", "Periféricos",
                        new BigDecimal("68.00"), new BigDecimal("99.00"), 2, 5, 14, 19, techDist),
                new Product("PC-HP-006", "HP ProDesk 400 G9 Mini i5", "HP", "Computadores", "Escritorio",
                        new BigDecimal("540.00"), new BigDecimal("690.00"), 1, 4, 8, 25, techDist),

                // 4 productos con baja rotación (> 90 días)
                new Product("UPS-APC-007", "APC Smart-UPS 1500VA LCD", "APC", "Servidores y UPS", "Energía",
                        new BigDecimal("410.00"), new BigDecimal("540.00"), 6, 3, 8, 112, powerInfra),
                new Product("SRV-HPE-008", "Servidor HPE ProLiant ML30 Gen10", "HPE", "Servidores y UPS", "Torre",
                        new BigDecimal("1850.00"), new BigDecimal("2390.00"), 3, 2, 4, 134, powerInfra),
                new Product("ACC-BEL-009", "Docking Station Thunderbolt 3", "Belkin", "Accesorios", "Conectividad",
                        new BigDecimal("145.00"), new BigDecimal("210.00"), 8, 3, 6, 98, andesHw),
                new Product("SW-ADB-010", "Adobe Creative Cloud Anual", "Adobe", "Software", "Diseño",
                        new BigDecimal("480.00"), new BigDecimal("599.00"), 5, 2, 5, 105, cloudSoft),

                // 10 productos saludables
                new Product("CMP-KIN-011", "SSD NVMe Kingston NV2 1TB", "Kingston", "Componentes", "Almacenamiento",
                        new BigDecimal("62.00"), new BigDecimal("89.00"), 28, 10, 30, 24, andesHw),
                new Product("CMP-COR-012", "Memoria RAM Corsair 16GB DDR5", "Corsair", "Componentes", "Memoria",
                        new BigDecimal("58.00"), new BigDecimal("82.00"), 22, 8, 24, 21, andesHw),
                new Product("LAP-ASU-013", "ASUS Vivobook 15 Ryzen 7", "ASUS", "Portátiles", "Consumo",
                        new BigDecimal("610.00"), new BigDecimal("790.00"), 9, 4, 10, 30, techDist),
                new Product("PC-DEL-014", "Dell OptiPlex 7010 SFF i5", "Dell", "Computadores", "Escritorio",
                        new BigDecimal("590.00"), new BigDecimal("760.00"), 7, 3, 8, 35, techDist),
                new Product("SRV-DEL-015", "Dell PowerEdge T150 Xeon", "Dell", "Servidores y UPS", "Torre",
                        new BigDecimal("1420.00"), new BigDecimal("1850.00"), 4, 2, 4, 48, powerInfra),
                new Product("UPS-EAT-016", "UPS Eaton 9E 2000VA Online", "Eaton", "Servidores y UPS", "Energía",
                        new BigDecimal("520.00"), new BigDecimal("680.00"), 5, 2, 5, 42, powerInfra),
                new Product("SW-ESET-017", "ESET Endpoint Security 10 Seats", "ESET", "Software", "Seguridad",
                        new BigDecimal("190.00"), new BigDecimal("250.00"), 11, 4, 12, 16, cloudSoft),
                new Product("ACC-DEL-018", "Monitor Dell 24 P2422H IPS", "Dell", "Accesorios", "Monitores",
                        new BigDecimal("175.00"), new BigDecimal("235.00"), 14, 5, 16, 28, techDist),
                new Product("CMP-ASU-019", "Tarjeta Madre ASUS Prime B760M", "ASUS", "Componentes", "Boards",
                        new BigDecimal("130.00"), new BigDecimal("175.00"), 10, 4, 12, 33, andesHw),
                new Product("ACC-JBR-020", "Diadema Jabra Evolve2 40 USB", "Jabra", "Accesorios", "Audio",
                        new BigDecimal("88.00"), new BigDecimal("125.00"), 15, 5, 15, 27, techDist)
        );

        productRepository.saveAll(products);

        cashFlowRepository.save(new MonthlyCashFlow(
                "2026-12",
                new BigDecimal("48500.00"),
                new BigDecimal("29200.00")
        ));
    }
}
