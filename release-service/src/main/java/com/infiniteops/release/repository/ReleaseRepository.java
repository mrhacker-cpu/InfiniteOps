package com.infiniteops.release.repository;

import com.infiniteops.release.entity.Release;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ReleaseRepository extends JpaRepository<Release, UUID> {
    Optional<Release> findByVersion(String version);
    List<Release> findAllByOrderByCreatedAtDesc();
}
