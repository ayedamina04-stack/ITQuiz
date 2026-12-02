
package com.webdev.itquiz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class QuizActivity extends AppCompatActivity {

    // Composants de l'interface graphique
    private TextView txtQuizCategory;
    private TextView txtQuestionNumber;
    private TextView txtQuestion;

    private TextView answerA;
    private TextView answerB;
    private TextView answerC;
    private TextView answerD;

    private ProgressBar quizProgress;
    private Button btnNextQuestion;

    // Gestion de la base de données
    private DatabaseHelper databaseHelper;

    // Liste contenant les questions récupérées depuis SQLite
    private ArrayList<Question> questions = new ArrayList<>();

    // Informations sur le quiz et l'utilisateur
    private String selectedCategory;
    private String userEmail;

    private String selectedAnswer = "";
    private int currentQuestionIndex = 0;
    private int score = 0;

    // Indique si l'utilisateur a déjà répondu à la question actuelle
    private boolean answerValidated = false;

    // Tableau regroupant les quatre choix de réponse
    private TextView[] answerViews;

    // Couleurs utilisées pour le retour visuel
    private final int COLOR_DEFAULT = Color.WHITE;
    private final int COLOR_SELECTED = Color.parseColor("#E8D6E4");
    private final int COLOR_CORRECT = Color.parseColor("#DFF3E4");
    private final int COLOR_WRONG = Color.parseColor("#FCE2E2");

    private final int TEXT_DEFAULT = Color.parseColor("#302633");
    private final int TEXT_CORRECT = Color.parseColor("#237A3B");
    private final int TEXT_WRONG = Color.parseColor("#B3261E");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_quiz);

        // Récupération des composants définis dans activity_quiz.xml
        txtQuizCategory = findViewById(R.id.txtQuizCategory);
        txtQuestionNumber = findViewById(R.id.txtQuestionNumber);
        txtQuestion = findViewById(R.id.txtQuestion);

        quizProgress = findViewById(R.id.quizProgress);
        btnNextQuestion = findViewById(R.id.btnNextQuestion);

        answerA = findViewById(R.id.answerA);
        answerB = findViewById(R.id.answerB);
        answerC = findViewById(R.id.answerC);
        answerD = findViewById(R.id.answerD);

        answerViews = new TextView[]{
                answerA, answerB, answerC, answerD
        };

        // Récupération de la catégorie transmise depuis CategoriesActivity
        selectedCategory = getIntent().getStringExtra("category");

        if (selectedCategory == null) {
            selectedCategory = "Programmation";
        }

        // Récupération de l'adresse e-mail de l'utilisateur connecté
        // On vérifie d'abord les données transmises par l'activité précédente.
        userEmail = getIntent().getStringExtra("email");

        // Si l'e-mail n'a pas été transmis, on le récupère depuis SharedPreferences.
        if (userEmail == null || userEmail.isEmpty()) {
            SharedPreferences preferences =
                    getSharedPreferences("ITQuizPrefs", MODE_PRIVATE);

            userEmail = preferences.getString("userEmail", "");
        }

        // Initialisation de l'accès à la base de données
        databaseHelper = new DatabaseHelper(this);

        // Chargement des questions qui n'ont pas encore été répondues
        loadQuestions();

        // Affichage de la première question si des questions existent
        if (!questions.isEmpty()) {
            quizProgress.setMax(questions.size());
            displayQuestion();
        } else {
            Toast.makeText(
                    this,
                    "Toutes les questions de cette catégorie ont été utilisées.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        // Gestion des clics sur les quatre propositions
        answerA.setOnClickListener(v -> selectAnswer("A"));
        answerB.setOnClickListener(v -> selectAnswer("B"));
        answerC.setOnClickListener(v -> selectAnswer("C"));
        answerD.setOnClickListener(v -> selectAnswer("D"));

        // Passage à la question suivante
        btnNextQuestion.setOnClickListener(v -> nextQuestion());
    }

    // Récupérer uniquement les questions non encore répondues par cet utilisateur
    private void loadQuestions() {

        // Sans adresse e-mail, il est impossible de suivre l'historique personnel.
        if (userEmail == null || userEmail.trim().isEmpty()) {
            Toast.makeText(
                    this,
                    "Impossible d'identifier l'utilisateur connecté.",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        // Cette méthode récupère les questions restantes.
        // Elle réinitialise aussi le cycle si toutes les questions ont été utilisées.
        Cursor cursor = databaseHelper.getUnansweredQuestionsForCategory(
                userEmail,
                selectedCategory
        );

        try {
            // Parcourir les questions retournées par la requête SQL
            while (cursor.moveToNext()) {

                // Récupérer l'identifiant unique de la question
                int questionId = cursor.getInt(
                        cursor.getColumnIndexOrThrow("id")
                );

                String questionText = cursor.getString(
                        cursor.getColumnIndexOrThrow("question")
                );

                String a = cursor.getString(
                        cursor.getColumnIndexOrThrow("answerA")
                );

                String b = cursor.getString(
                        cursor.getColumnIndexOrThrow("answerB")
                );

                String c = cursor.getString(
                        cursor.getColumnIndexOrThrow("answerC")
                );

                String d = cursor.getString(
                        cursor.getColumnIndexOrThrow("answerD")
                );

                String correct = cursor.getString(
                        cursor.getColumnIndexOrThrow("correctAnswer")
                );

                // Créer un objet Question avec son identifiant et ses réponses
                questions.add(new Question(
                        questionId,
                        questionText,
                        new String[]{a, b, c, d},
                        correct
                ));
            }

        } finally {
            // Fermer le Cursor pour libérer les ressources
            cursor.close();
        }
    }

    // Afficher la question actuelle et ses quatre propositions
    private void displayQuestion() {

        Question question = questions.get(currentQuestionIndex);

        txtQuizCategory.setText(selectedCategory);

        txtQuestionNumber.setText(
                "Question " + (currentQuestionIndex + 1)
                        + " / " + questions.size()
        );

        txtQuestion.setText(question.question);

        // Afficher les quatre réponses
        for (int i = 0; i < answerViews.length; i++) {

            answerViews[i].setText(
                    (char) ('A' + i) + ". " + question.answers[i]
            );

            // Réactiver les propositions pour la nouvelle question
            answerViews[i].setEnabled(true);
        }

        // Mettre à jour la barre de progression
        quizProgress.setProgress(currentQuestionIndex + 1);

        // Réinitialiser la sélection et le statut de validation
        selectedAnswer = "";
        answerValidated = false;

        resetAnswerColors();

        // Adapter le texte du bouton selon la progression
        if (currentQuestionIndex == questions.size() - 1) {
            btnNextQuestion.setText("Terminer le quiz");
        } else {
            btnNextQuestion.setText("Question suivante");
        }
    }

    // Appliquer un fond arrondi à une réponse
    private void setAnswerBackground(TextView answer, int color) {

        GradientDrawable background = new GradientDrawable();

        // Conserver des coins arrondis pour améliorer l'apparence
        background.setColor(color);
        background.setCornerRadius(20f);

        answer.setBackground(background);
    }

    // Enregistrer et vérifier la réponse choisie par l'utilisateur
    private void selectAnswer(String answer) {

        // Empêcher de sélectionner une autre réponse après validation
        if (answerValidated) {
            return;
        }

        selectedAnswer = answer;

        // Récupérer la question actuelle
        Question currentQuestion = questions.get(currentQuestionIndex);

        // Identifier la bonne réponse
        String correctAnswer = currentQuestion.correctAnswer;

        // La réponse est maintenant validée
        answerValidated = true;

        // Enregistrer la question dans l'historique de cet utilisateur.
        // Une réponse incorrecte compte également comme une question déjà utilisée.
        databaseHelper.recordAnsweredQuestion(
                userEmail,
                currentQuestion.id,
                selectedCategory
        );

        // Parcourir les quatre propositions pour appliquer les couleurs
        for (int i = 0; i < answerViews.length; i++) {

            String currentOption = String.valueOf((char) ('A' + i));

            if (currentOption.equals(correctAnswer)) {

                // La bonne réponse devient verte
                setAnswerBackground(answerViews[i], COLOR_CORRECT);
                answerViews[i].setTextColor(TEXT_CORRECT);

            } else if (currentOption.equals(answer)) {

                // Une mauvaise réponse devient rouge
                setAnswerBackground(answerViews[i], COLOR_WRONG);
                answerViews[i].setTextColor(TEXT_WRONG);

            } else {

                // Les autres réponses restent blanches
                setAnswerBackground(answerViews[i], COLOR_DEFAULT);
                answerViews[i].setTextColor(TEXT_DEFAULT);
            }

            // Désactiver les choix après la première sélection
            answerViews[i].setEnabled(false);
        }

        // Ajouter un point uniquement si la réponse est correcte
        if (answer.equalsIgnoreCase(correctAnswer)) {
            score++;

            Toast.makeText(
                    this,
                    "Bravo ! Bonne réponse 🎉",
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            Toast.makeText(
                    this,
                    "Mauvaise réponse ! La bonne réponse est " + correctAnswer,
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    // Remettre les quatre réponses à leur apparence initiale
    private void resetAnswerColors() {

        for (TextView answer : answerViews) {

            setAnswerBackground(answer, COLOR_DEFAULT);
            answer.setTextColor(TEXT_DEFAULT);
        }
    }

    // Vérifier que l'utilisateur a répondu puis passer à la suite
    private void nextQuestion() {

        // Empêcher de continuer sans sélectionner une réponse
        if (selectedAnswer.isEmpty()) {

            Toast.makeText(
                    this,
                    "Veuillez choisir une réponse.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        // Passer à la question suivante
        currentQuestionIndex++;

        if (currentQuestionIndex < questions.size()) {

            displayQuestion();

        } else {

            // Toutes les questions ont été traitées :
            // transmettre le résultat à ResultsActivity
            Intent intent = new Intent(
                    QuizActivity.this,
                    ResultsActivity.class
            );

            intent.putExtra("category", selectedCategory);
            intent.putExtra("score", score);
            intent.putExtra("total", questions.size());
            intent.putExtra("email", userEmail);

            startActivity(intent);
            finish();
        }
    }

    // Classe représentant une question et ses réponses
    private static class Question {

        int id;
        String question;
        String[] answers;
        String correctAnswer;

        Question(int id, String question, String[] answers,
                 String correctAnswer) {

            this.id = id;
            this.question = question;
            this.answers = answers;
            this.correctAnswer = correctAnswer;
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Fermer l'accès à la base lorsque l'activité est détruite
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
