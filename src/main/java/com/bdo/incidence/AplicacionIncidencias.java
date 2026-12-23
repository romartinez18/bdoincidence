package com.bdo.incidence;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@EnableTransactionManagement
public class AplicacionIncidencias {

    public static void main(String[] args) {
        SpringApplication.run(AplicacionIncidencias.class, args);
    }
}
