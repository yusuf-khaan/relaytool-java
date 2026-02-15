package com.app.relayhook.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.app.relayhook.Models.SystemIntegrations;
import com.app.relayhook.Models.UserIntegrationsCredentials;

@Repository
public interface UserIntegrationsCredentialsRepository extends JpaRepository<UserIntegrationsCredentials, Long> {

    Optional<UserIntegrationsCredentials> findBySlugAndUser_Id(String slug, Long userId);

    boolean existsBySlugAndUser_Id(String slug, Long userId);

    @Query("SELECT u.slug FROM UserIntegrationsCredentials u WHERE u.user.id = :userId")
    List<String> findSlugsByUserId(Long userId);
}
