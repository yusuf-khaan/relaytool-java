package com.app.relayhook.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.app.relayhook.Models.SystemIntegrations;

@Repository
public interface SystemIntegrationsRepository extends JpaRepository<SystemIntegrations, Long> {

    Page<SystemIntegrations> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(
            String name, String description, Pageable pageable);

    boolean existsByProvider(String provider);

    SystemIntegrations findByProvider(String provider);

    @Modifying
    @Transactional
    @Query(value = """
            DELETE FROM system_integrations a
            USING system_integrations b
            WHERE a.id > b.id
            AND a.provider = b.provider
            """, nativeQuery = true)
    int deleteDuplicateProviders();
}
