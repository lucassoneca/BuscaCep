package br.com.lucasbezerra.buscacep;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class BuscaCepApplication {

    public static void main(String[] args) {
        SpringApplication.run(BuscaCepApplication.class, args);
    }
}
