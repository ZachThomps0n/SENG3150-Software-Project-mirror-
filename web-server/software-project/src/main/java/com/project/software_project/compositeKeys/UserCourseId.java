package com.project.software_project.compositeKeys;

import java.io.Serializable;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode
public class UserCourseId implements Serializable {
    private Long user;
    private Long course;
}