package com.ark.investmentmanagement;

import org.springframework.boot.SpringApplication;

public class TestInvestmentManagementApiApplication {

	public static void main(String[] args) {
		SpringApplication.from(InvestmentManagementApiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
