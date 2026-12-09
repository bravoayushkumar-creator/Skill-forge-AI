package com.skillforge.service;

import com.skillforge.entity.CareerAnalytics;
import com.skillforge.repository.CareerAnalyticsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;

@Service
public class CareerReadinessService {

    @Autowired
    private CareerAnalyticsRepository careerAnalyticsRepository;

    // Configurable weights
    private double skillsWeight = 0.35;
    private double projectsWeight = 0.25;
    private double interviewsWeight = 0.25;
    private double consistencyWeight = 0.15;

    @Transactional
    public CareerAnalytics updateReadinessScore(Long studentProfileId, CareerAnalytics analytics) {
        double weightedScore = (analytics.getSkillsScore() * skillsWeight) +
                               (analytics.getProjectsScore() * projectsWeight) +
                               (analytics.getInterviewScore() * interviewsWeight) +
                               (analytics.getConsistencyScore() * consistencyWeight);

        analytics.setCareerReadinessScore((int) Math.round(weightedScore));
        analytics.setUpdatedAt(LocalDateTime.now());
        return careerAnalyticsRepository.save(analytics);
    }

    public void setWeights(double skillsWeight, double projectsWeight, double interviewsWeight, double consistencyWeight) {
        this.skillsWeight = skillsWeight;
        this.projectsWeight = projectsWeight;
        this.interviewsWeight = interviewsWeight;
        this.consistencyWeight = consistencyWeight;
    }
}
