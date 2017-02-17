package com.bpt;


import javax.sql.DataSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.jdbc.DataSourceBuilder;
import org.springframework.boot.autoconfigure.orm.jpa.JpaProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration  
public class GlobalDataConfiguration {  
	@Autowired  
	private JpaProperties jpaProperties;  
	
    @Bean(name="primaryDataSource")  
    @Primary  
    @ConfigurationProperties(prefix="spring.datasource.primary")  
    public DataSource primaryDataSource() {  
        System.out.println("-------------------- primaryDataSource init ---------------------");  
        return DataSourceBuilder.create().build();  
    }  
      
//    @Bean(name="secondaryDataSource")  
//    @ConfigurationProperties(prefix="spring.datasource.secondary")  
//    public DataSource secondaryDataSource() {  
//        System.out.println("-------------------- secondaryDataSource init ---------------------");  
//        return DataSourceBuilder.create().build();  
//    }  
}  