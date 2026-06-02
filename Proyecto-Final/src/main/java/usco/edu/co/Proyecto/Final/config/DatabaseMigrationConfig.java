package usco.edu.co.Proyecto.Final.config;

import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * Actualiza el esquema de la base de datos con las columnas requeridas por las funciones de pedidos y productos.
 */
@Configuration
public class DatabaseMigrationConfig {

    @Bean
    ApplicationRunner actualizarEsquemaPedido(JdbcTemplate jdbcTemplate) {
        return args -> {
            jdbcTemplate.execute("ALTER TABLE pedido ADD COLUMN IF NOT EXISTS subtotal_productos NUMERIC(10,2) NOT NULL DEFAULT 0");
            jdbcTemplate.execute("ALTER TABLE pedido ADD COLUMN IF NOT EXISTS costo_envio NUMERIC(10,2) NOT NULL DEFAULT 0");
            jdbcTemplate.execute("ALTER TABLE pedido ADD COLUMN IF NOT EXISTS estado_envio VARCHAR(255) DEFAULT 'PREPARANDO'");
            jdbcTemplate.execute("ALTER TABLE pedido ADD COLUMN IF NOT EXISTS direccion_entrega VARCHAR(500) DEFAULT ''");
            jdbcTemplate.execute("ALTER TABLE pedido ADD COLUMN IF NOT EXISTS metodo_pago VARCHAR(255) DEFAULT ''");
            jdbcTemplate.execute("ALTER TABLE pedido ADD COLUMN IF NOT EXISTS tipo_entrega VARCHAR(255) DEFAULT 'DOMICILIO'");
            jdbcTemplate.execute("ALTER TABLE pedido ADD COLUMN IF NOT EXISTS fecha_pago TIMESTAMP");
            jdbcTemplate.execute("ALTER TABLE pedido ADD COLUMN IF NOT EXISTS fecha_preparando TIMESTAMP");
            jdbcTemplate.execute("ALTER TABLE pedido ADD COLUMN IF NOT EXISTS fecha_en_camino TIMESTAMP");
            jdbcTemplate.execute("ALTER TABLE pedido ADD COLUMN IF NOT EXISTS fecha_entregado TIMESTAMP");
            jdbcTemplate.execute("ALTER TABLE producto ADD COLUMN IF NOT EXISTS tecnologia TEXT DEFAULT ''");
            jdbcTemplate.execute("ALTER TABLE carrito_detalle ADD COLUMN IF NOT EXISTS talla VARCHAR(255) DEFAULT ''");
            jdbcTemplate.execute("ALTER TABLE detalle_pedido ADD COLUMN IF NOT EXISTS talla VARCHAR(255) DEFAULT ''");
        };
    }
}
