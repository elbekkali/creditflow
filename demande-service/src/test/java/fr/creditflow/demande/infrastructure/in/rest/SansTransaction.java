package fr.creditflow.demande.infrastructure.in.rest;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.transaction.support.TransactionOperations;

/** Les tests web n'ont pas de base de données, donc pas de transaction. */
@TestConfiguration(proxyBeanMethods = false)
class SansTransaction {

    @Bean
    TransactionOperations transactions() {
        return TransactionOperations.withoutTransaction();
    }
}
