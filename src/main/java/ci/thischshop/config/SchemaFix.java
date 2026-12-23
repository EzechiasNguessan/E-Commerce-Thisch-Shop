package ci.thischshop.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class SchemaFix {
    /** Les anciennes bases H2 n'acceptent que PENDING_CONFIRMATION : la colonne est élargie. */
    @Bean
    CommandLineRunner widenOrderStatus(JdbcTemplate jdbc) {
        return args -> {
            Integer old = jdbc.queryForObject("select count(*) from information_schema.columns "
                    + "where upper(table_name) = 'CUSTOMER_ORDERS' and upper(column_name) = 'STATUS' "
                    + "and upper(data_type) = 'ENUM'", Integer.class);
            if (old != null && old > 0) {
                jdbc.execute("alter table customer_orders alter column status varchar(30)");
            }
        };
    }
}
