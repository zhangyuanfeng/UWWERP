package com.bpt;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cache.annotation.EnableCaching;

import com.bpt.configuration.FtpConfiguration;


@SpringBootApplication
@EnableAutoConfiguration
@EnableCaching
@EnableConfigurationProperties({FtpConfiguration.class,BPTSettings.class}) 
@ServletComponentScan
public class ErpApplication extends org.springframework.boot.context.web.SpringBootServletInitializer {

	public static void main(String[] args) {
		SpringApplication.run(ErpApplication.class, args);
	}
	
	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder builder) {
		return builder.sources(ErpApplication.class);
	}
	
	
}
