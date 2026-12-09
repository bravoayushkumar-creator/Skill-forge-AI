package com.skillforge.ai;

import java.util.*;

public class SkillDictionary {
    public static final Map<String, String> SKILLS = new LinkedHashMap<>();

    static {
        // Languages
        SKILLS.put("java", "Java");
        SKILLS.put("python", "Python");
        SKILLS.put("javascript", "JavaScript");
        SKILLS.put("typescript", "TypeScript");
        SKILLS.put("c++", "C++");
        SKILLS.put("go", "Go");
        SKILLS.put("kotlin", "Kotlin");
        SKILLS.put("rust", "Rust");
        SKILLS.put("html", "HTML");
        SKILLS.put("css", "CSS");
        SKILLS.put("sql", "SQL");
        SKILLS.put("ruby", "Ruby");

        // Frameworks & Libraries
        SKILLS.put("spring boot", "Spring Boot");
        SKILLS.put("spring", "Spring");
        SKILLS.put("react", "React");
        SKILLS.put("angular", "Angular");
        SKILLS.put("vue", "Vue");
        SKILLS.put("express", "Express.js");
        SKILLS.put("django", "Django");
        SKILLS.put("flask", "Flask");
        SKILLS.put("next.js", "Next.js");
        SKILLS.put("hibernate", "Hibernate");

        // Databases & Caches
        SKILLS.put("postgresql", "PostgreSQL");
        SKILLS.put("postgres", "PostgreSQL");
        SKILLS.put("mysql", "MySQL");
        SKILLS.put("mongodb", "MongoDB");
        SKILLS.put("redis", "Redis");

        // DevOps & Cloud
        SKILLS.put("docker", "Docker");
        SKILLS.put("kubernetes", "Kubernetes");
        SKILLS.put("aws", "AWS");
        SKILLS.put("azure", "Azure");
        SKILLS.put("gcp", "GCP");
        SKILLS.put("git", "Git");
        SKILLS.put("jenkins", "Jenkins");
        SKILLS.put("ci/cd", "CI/CD");
    }

    public static List<String> extractSkills(String text) {
        if (text == null || text.isBlank()) {
            return Collections.emptyList();
        }
        
        List<String> matched = new ArrayList<>();
        String lowercaseText = text.toLowerCase();
        
        for (Map.Entry<String, String> entry : SKILLS.entrySet()) {
            String term = entry.getKey();
            // Match with boundaries
            String regex = "\\b" + java.util.regex.Pattern.quote(term) + "\\b";
            if (java.util.regex.Pattern.compile(regex).matcher(lowercaseText).find()) {
                matched.add(entry.getValue());
            }
        }
        return matched;
    }
}
