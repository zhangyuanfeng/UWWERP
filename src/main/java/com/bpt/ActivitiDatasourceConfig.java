package com.bpt;

import java.io.IOException;

import javax.sql.DataSource;

import org.activiti.spring.SpringAsyncExecutor;
import org.activiti.spring.SpringProcessEngineConfiguration;
import org.activiti.spring.boot.AbstractProcessEngineAutoConfiguration;
import org.apache.commons.dbcp2.BasicDataSource;
import org.springframework.boot.autoconfigure.jdbc.DataSourceBuilder;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.PlatformTransactionManager;

@Configuration
public class ActivitiDatasourceConfig extends AbstractProcessEngineAutoConfiguration {

	@Bean
	@ConfigurationProperties(prefix = "spring.datasource.activity")
	public DataSource activitiDataSource() {
		return DataSourceBuilder.create().type(BasicDataSource.class).build();
	}
	
	@Bean(name = "activitiJdbcTemplate")
	public JdbcTemplate activitiJdbcTemplate() {
		return new JdbcTemplate(activitiDataSource());
	}

	@Bean
	public SpringProcessEngineConfiguration springProcessEngineConfiguration(
			PlatformTransactionManager transactionManager, SpringAsyncExecutor springAsyncExecutor) throws IOException {

		return baseSpringProcessEngineConfiguration(activitiDataSource(), transactionManager, springAsyncExecutor);
	}
}