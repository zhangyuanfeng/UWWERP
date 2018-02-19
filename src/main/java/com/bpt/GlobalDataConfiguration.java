package com.bpt;

import javax.sql.DataSource;

import org.apache.commons.dbcp2.BasicDataSource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.jdbc.DataSourceBuilder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class GlobalDataConfiguration {

	private final Logger logger = LoggerFactory.getLogger(GlobalDataConfiguration.class);
	
	@Bean(name = "primaryDataSource")
	@Primary
	@ConfigurationProperties(prefix = "spring.datasource.primary")
	public DataSource primaryDataSource() {
		logger.info("-------------------- primaryDataSource init ---------------------");
		return DataSourceBuilder.create().type(BasicDataSource.class).build();
	}

	@Bean(name = "secondDataSource")
	@ConfigurationProperties(prefix = "spring.datasource.second")
	public DataSource secondDataSource() {
		logger.info("-------------------- secondaryDataSource init ---------------------");
		return DataSourceBuilder.create().type(BasicDataSource.class).build();
	}
	
}