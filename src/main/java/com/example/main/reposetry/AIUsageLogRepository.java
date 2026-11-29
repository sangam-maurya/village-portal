package com.example.main.reposetry;

import com.example.main.entity.AIUsageLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AIUsageLogRepository
        extends JpaRepository<AIUsageLog, Long> {

    List<AIUsageLog> findAllByOrderByCreatedAtDesc();

    List<AIUsageLog> findByProviderIgnoreCaseOrderByCreatedAtDesc(
            String provider
    );
}
