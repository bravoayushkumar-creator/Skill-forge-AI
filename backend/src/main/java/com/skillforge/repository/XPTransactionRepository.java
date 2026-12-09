package com.skillforge.repository;

import com.skillforge.entity.XPTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface XPTransactionRepository extends JpaRepository<XPTransaction, Long> {
    List<XPTransaction> findByStudentProfileIdOrderByCreatedAtDesc(Long studentProfileId);

    boolean existsByStudentProfileIdAndActivityTypeAndRelatedEntityId(Long studentProfileId, String activityType, Long relatedEntityId);

    boolean existsByStudentProfileIdAndActivityTypeAndSourceModuleAndRelatedEntityId(Long studentProfileId, String activityType, String sourceModule, Long relatedEntityId);
}
