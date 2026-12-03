package com.team.solar.estimate;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PricingRuleRepository extends JpaRepository<PricingRule, Long> {
    Optional<PricingRule> findFirstByActiveTrueOrderByIdDesc();
}
