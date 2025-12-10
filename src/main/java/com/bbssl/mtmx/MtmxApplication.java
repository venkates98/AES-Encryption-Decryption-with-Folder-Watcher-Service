package com.bbssl.mtmx;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = {"com.swift.encrypt", "com.bbssl.mtmx"})
public class MtmxApplication {

	public static void main(String[] args) {
		SpringApplication.run(MtmxApplication.class, args);
	}

}
