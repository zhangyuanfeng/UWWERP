package com.bpt;

import org.activiti.engine.ProcessEngines;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.boot.web.servlet.ServletComponentScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.scheduling.annotation.EnableScheduling;

import com.bpt.configuration.ApplicationConfiguration;
import com.bpt.configuration.EmailConfiguration;
import com.bpt.configuration.FtpConfiguration;

@EnableScheduling
@SpringBootApplication
@EnableAutoConfiguration
@EnableCaching
@EnableConfigurationProperties({ FtpConfiguration.class, BPTSettings.class, EmailConfiguration.class,ApplicationConfiguration.class})
@ServletComponentScan
public class ErpApplication {

	public static void main(String[] args) {
		SpringApplication.run(ErpApplication.class, args);
		ProcessEngines.getDefaultProcessEngine();
	}

}
