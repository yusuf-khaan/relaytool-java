package com.app.relayhook.Repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.relayhook.Models.BlackListedJWT;
import com.app.relayhook.Models.SystemIntegrations;

@Repository
public interface BlackListedJwtRepository extends JpaRepository<BlackListedJWT, Long> {

    boolean existsByToken(String token);
}
