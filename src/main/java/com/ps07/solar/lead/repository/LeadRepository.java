package com.ps07.solar.lead.repository;

import java.util.List;

import com.ps07.solar.lead.model.Lead;
import com.ps07.solar.lead.model.LeadStage;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface LeadRepository extends JpaRepository<Lead, Long>, JpaSpecificationExecutor<Lead> {

    @Query("select lead.stage as stage, count(lead) as leadCount from Lead lead group by lead.stage")
    List<StageCount> countByStage();

    interface StageCount {
        LeadStage getStage();
        long getLeadCount();
    }
}
