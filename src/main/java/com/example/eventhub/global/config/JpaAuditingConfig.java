package com.example.eventhub.global.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing
public class JpaAuditingConfig {
    /*
    * @CreateDate, @LastModifiedDate
    * 이 두 애노테이션이 자동으로 값을 채우도록 활성화한다.
    * */
}
