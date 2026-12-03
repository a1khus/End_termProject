package com.team.solar.content;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContentPageRepository extends JpaRepository<ContentPage, Long> {
    Optional<ContentPage> findBySlugAndPublishedTrue(String slug);
    List<ContentPage> findByPublishedTrueOrderByTitleAsc();
}
