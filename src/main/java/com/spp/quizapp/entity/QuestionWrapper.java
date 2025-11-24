package com.spp.quizapp.entity;

public record QuestionWrapper(
        Integer id,
        String questionTitle,
        String option1,
        String option2,
        String option3,
        String option4) {

}
