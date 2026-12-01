package br.com.florfin;

import org.springframework.boot.SpringApplication;

public class TestFlorfinApiApplication {

    public static void main(String[] args) {
        SpringApplication.from(FlorfinApiApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
