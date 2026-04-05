package com.app.relayhook.Repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.app.relayhook.Models.MasterPlan;

@Repository
public interface MasterPlanRepository extends JpaRepository<MasterPlan, Long> {

    Optional<MasterPlan> findByCodeIgnoreCase(String code);

    List<MasterPlan> findByActiveTrueOrderBySortOrderAscIdAsc();
}
