package co.com.crediya.auth.infrastructure.config;

import co.com.crediya.auth.application.usecase.CrearUsuarioService;
import co.com.crediya.auth.domain.ports.in.CrearUsuarioUseCase;
import co.com.crediya.auth.domain.ports.out.RolRepositoryPort;
import co.com.crediya.auth.domain.ports.out.UsuarioRepositoryPort;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.r2dbc.connection.R2dbcTransactionManager;
import org.springframework.transaction.ReactiveTransactionManager;
import org.springframework.transaction.reactive.TransactionalOperator;
import io.r2dbc.spi.ConnectionFactory;

@Configuration
public class UseCaseConfig {

    @Bean
    CrearUsuarioUseCase crearUsuarioUseCase(UsuarioRepositoryPort usuarios, RolRepositoryPort roles) {
        return new CrearUsuarioService(usuarios, roles);
    }

    @Bean
    ReactiveTransactionManager transactionManager(ConnectionFactory cf) {
        return new R2dbcTransactionManager(cf);
    }

    @Bean
    TransactionalOperator transactionalOperator(ReactiveTransactionManager tm) {
        return TransactionalOperator.create(tm);
    }
}
