package ci.thischshop;

import ci.thischshop.catalog.Product;
import ci.thischshop.catalog.ProductRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class StorefrontApiTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ProductRepository products;

    @AfterEach
    void removePublishedTestProduct() {
        products.deleteById("test-published-dress");
    }

    @Test
    void listsSeededProducts() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(15)));

        mockMvc.perform(get("/api/products/robe-elegance-rouge"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.availableForSale").value(false))
                .andExpect(jsonPath("$.price").value(0))
                .andExpect(jsonPath("$.imageUrl").value("/products/robe-rouge.jpg"));
    }

    @Test
    void createsOrderUsingServerProductPricesForPublishedProducts() throws Exception {
        products.save(new Product(
                "test-published-dress",
                "Robe de test",
                "Robes",
                23000,
                "En stock",
                "dress",
                "#a51422",
                "#eee9df",
                List.of("S", "M"),
                "Article de test.",
                "/products/robe-rouge.jpg",
                true
        ));

        String request = """
                {
                  "customerName": "Awa Traoré",
                  "phone": "+225 0700000000",
                  "deliveryCity": "Abidjan",
                  "deliveryAddress": "Cocody",
                  "paymentMethod": "MOBILE_MONEY",
                  "items": [
                    {"productId": "test-published-dress", "size": "M", "quantity": 2}
                  ]
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotalXof").value(46000))
                .andExpect(jsonPath("$.status").value("PENDING_CONFIRMATION"));
    }

    @Test
    void rejectsDraftProductOrders() throws Exception {
        String request = """
                {
                  "customerName": "Awa Traoré",
                  "phone": "+225 0700000000",
                  "deliveryCity": "Abidjan",
                  "paymentMethod": "MOBILE_MONEY",
                  "items": [
                    {"productId": "robe-elegance-rouge", "size": "M", "quantity": 1}
                  ]
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_ORDER"))
                .andExpect(jsonPath("$.message").value(
                        "Robe Élégance Rouge est encore en préparation et ne peut pas être commandé."
                ));
    }

    @Test
    void rejectsUnavailableProductSize() throws Exception {
        products.save(new Product(
                "test-published-dress",
                "Robe de test",
                "Robes",
                23000,
                "En stock",
                "dress",
                "#a51422",
                "#eee9df",
                List.of("S", "M"),
                "Article de test.",
                "/products/robe-rouge.jpg",
                true
        ));

        String request = """
                {
                  "customerName": "Awa Traoré",
                  "phone": "+225 0700000000",
                  "deliveryCity": "Abidjan",
                  "paymentMethod": "MOBILE_MONEY",
                  "items": [
                    {"productId": "test-published-dress", "size": "XXL", "quantity": 1}
                  ]
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(APPLICATION_JSON)
                        .content(request))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_ORDER"));
    }
}
