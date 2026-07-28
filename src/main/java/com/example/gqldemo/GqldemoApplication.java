package com.example.gqldemo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * The entry point of the whole application — this is the class you run to
 * start the server.
 *
 * {@code @SpringBootApplication} is a shortcut for three annotations at
 * once:
 *   - @Configuration: this class can define Spring beans.
 *   - @EnableAutoConfiguration: Spring Boot inspects the dependencies on the
 *     classpath (e.g. spring-boot-starter-graphql, spring-boot-starter-data-jpa)
 *     and automatically configures the GraphQL engine, the embedded web
 *     server, and the JPA/Hibernate connection to Postgres, all without us
 *     writing that setup code by hand.
 *   - @ComponentScan: Spring scans this package (com.example.gqldemo) and
 *     all sub-packages for classes annotated with things like
 *     @Controller (see BookGraphQlController) or @Repository, and wires
 *     them together automatically.
 */
@SpringBootApplication
public class GqldemoApplication {

	public static void main(String[] args) {
		// Boots the embedded web server (Tomcat by default) and the whole
		// Spring application context. After this call returns, the app is
		// listening on http://localhost:8080.
		SpringApplication.run(GqldemoApplication.class, args);
	}

}
