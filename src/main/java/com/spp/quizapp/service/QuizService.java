package com.spp.quizapp.service;

import com.spp.quizapp.entity.*;
import com.spp.quizapp.repo.QuestionRepository;
import com.spp.quizapp.repo.QuizRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class QuizService {

    private QuizRepository quizRepository;

    private QuestionRepository questionRepository;

    public QuizService(QuizRepository quizRepository, QuestionRepository questionRepository) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
    }

    public ResponseEntity<String> createQuiz(String category, int numQ, String title) {

        List<Question> questionList = questionRepository.findRandomQuestionsByCategory(category, numQ);
        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        quiz.setQuestions(questionList);
        quizRepository.save(quiz);
        return new ResponseEntity<>("Success", HttpStatus.CREATED);
    }

    public ResponseEntity<List<QuestionWrapper>> getQuizQuestions(Integer id) {

        Optional<Quiz> quiz = quizRepository.findById(id);
        List<Question> questionsFromDB = quiz.get().getQuestions();

        List<QuestionWrapper> questionsForUser =
                quiz.get().getQuestions()
                        .stream()
                        .map(q -> new QuestionWrapper(
                                q.getId(),
                                q.getQuestionTitle(),
                                q.getOption1(),
                                q.getOption2(),
                                q.getOption3(),
                                q.getOption4()
                        ))
                        .toList();

        return new ResponseEntity<>(questionsForUser, HttpStatus.OK);


    }

    public ResponseEntity<?> calculateResult(Integer quizId, List<Response> responses) {

        Quiz quiz = quizRepository.findById(quizId).orElseThrow(()-> new RuntimeException("Expection occured!!!"));
        List<Question> questions = quiz.getQuestions();
        int result =0;
        int i=0;

        for(Response response:responses){
            //System.out.println("response obj "+response);
            if(response.response().trim().equals(questions.get(i).getRightAnswer().trim())) {
              //  System.out.println("response.response() " + response.response());
              //  System.out.println((questions.get(i).getId() + " " + questions.get(i).getRightAnswer()));
              //  System.out.println("Matched ");
                result++;
              //  System.out.println("Result " + result);
               // System.out.println("******");

            }
            i++;
        }
         return new ResponseEntity<>(new Score(quizId,result),HttpStatus.OK);

    }
}
