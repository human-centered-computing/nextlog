package com.muratdelen.nextlog.applicationlog;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface ApplicationLogRepository extends JpaRepository<ApplicationLog, Long>,
        JpaSpecificationExecutor<ApplicationLog> {
}
