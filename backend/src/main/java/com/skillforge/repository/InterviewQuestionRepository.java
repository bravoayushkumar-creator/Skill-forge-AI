package com.skillforge.repository;

import com.skillforge.entity.InterviewQuestion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface InterviewQuestionRepository extends JpaRepository<InterviewQuestion, Long> {
    List<InterviewQuestion> findByInterviewSessionId(Long interviewSessionId);
    List<InterviewQuestion> findByInterviewSessionStudentProfileId(Long studentProfileId);
}
