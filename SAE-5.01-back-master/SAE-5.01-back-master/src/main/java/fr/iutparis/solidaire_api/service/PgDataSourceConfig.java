package fr.iutparis.solidaire_api.service;

import com.zaxxer.hikari.HikariDataSource;
import javax.sql.DataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

@Configuration
public class PgDataSourceConfig {

  @Value("${spring.pg.url:}")
  private String pgUrl;

  @Value("${spring.pg.username:}")
  private String pgUser;

  @Value("${spring.pg.password:}")
  private String pgPassword;

  @Bean(name = "pgDataSource")
  @ConditionalOnProperty(prefix = "spring.pg", name = "url")
  public DataSource pgDataSource() {
    HikariDataSource ds = new HikariDataSource();
    ds.setJdbcUrl(pgUrl);
    ds.setUsername(pgUser);
    ds.setPassword(pgPassword);
    ds.setMaximumPoolSize(3);
    return ds;
  }

  @Bean(name = "pgJdbcTemplate")
  @ConditionalOnProperty(prefix = "spring.pg", name = "url")
  public JdbcTemplate pgJdbcTemplate(DataSource pgDataSource) {
    return new JdbcTemplate(pgDataSource);
  }
}
