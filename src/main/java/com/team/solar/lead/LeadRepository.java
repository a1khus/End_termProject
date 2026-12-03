package com.team.solar.lead;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface LeadRepository extends JpaRepository<Lead, Long> {

    @Query("""
            select l from Lead l
            where (:stage is null or l.stage = :stage)
              and (:q is null or lower(l.name) like :q or lower(l.email) like :q
                   or lower(l.city) like :q or lower(l.phone) like :q)
            """)
    Page<Lead> search(@Param("stage") PipelineStage stage, @Param("q") String q, Pageable pageable);

    @Query("select l.stage, count(l) from Lead l group by l.stage")
    List<Object[]> countByStage();

    long countByEstimateIsNotNull();
}
