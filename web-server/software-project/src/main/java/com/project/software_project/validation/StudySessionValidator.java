package com.project.software_project.validation;

import java.util.List;


public class StudySessionValidator {
    
    public boolean isValid(String title, List<Integer> activityMinutes){
        
        if(title == null || title.isEmpty()){
            return false;
        }

        if(activityMinutes == null || activityMinutes.isEmpty()){
            return false;
        }

        return activityMinutes.stream().allMatch(minutes -> minutes != null && minutes > 0);
    }
}
