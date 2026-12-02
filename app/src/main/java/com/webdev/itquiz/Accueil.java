

package com.webdev.itquiz;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ScrollView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;

public class Accueil extends AppCompatActivity {

    // Déclaration des boutons de l'interface
    private Button btnQuiz;
    private Button btnDailyA, btnDailyB, btnDailyC, btnDailyD;

    // Boutons permettant d'accéder aux ressources pédagogiques
    private Button btnLearnProgramming;
    private Button btnLearnDatabase;
    private Button btnLearnNetworking;
    private Button btnLearnCybersecurity;
    private Button btnLearnWeb;

    // Déclaration des textes affichés à l'utilisateur
    private TextView txtProfile;
    private TextView txtDailyCategory;
    private TextView txtDailyQuestion;
    private TextView txtDailyFeedback;

    // Variables utilisées pour gérer l'utilisateur et le défi quotidien
    private String userEmail;
    private String correctAnswer;

    // Objet permettant d'accéder à la base de données SQLite
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_accueil);

        // Association des composants Java avec leurs éléments XML
        btnQuiz = findViewById(R.id.btnQuiz);
        txtProfile = findViewById(R.id.txtProfile);

        txtDailyCategory = findViewById(R.id.txtDailyCategory);
        txtDailyQuestion = findViewById(R.id.txtDailyQuestion);
        txtDailyFeedback = findViewById(R.id.txtDailyFeedback);

        btnDailyA = findViewById(R.id.btnDailyA);
        btnDailyB = findViewById(R.id.btnDailyB);
        btnDailyC = findViewById(R.id.btnDailyC);
        btnDailyD = findViewById(R.id.btnDailyD);

        btnLearnProgramming = findViewById(R.id.btnLearnProgramming);
        btnLearnDatabase = findViewById(R.id.btnLearnDatabase);
        btnLearnNetworking = findViewById(R.id.btnLearnNetworking);
        btnLearnCybersecurity = findViewById(R.id.btnLearnCybersecurity);
        btnLearnWeb = findViewById(R.id.btnLearnWeb);

        // Récupération de l'adresse e-mail transmise depuis l'écran de connexion
        userEmail = getIntent().getStringExtra("email");

        // Si l'e-mail n'est pas transmis, on le récupère depuis les préférences locales
        if (userEmail == null || userEmail.isEmpty()) {
            userEmail = getSharedPreferences("ITQuizPrefs", MODE_PRIVATE)
                    .getString("userEmail", null);
        }

        // Initialisation de la base de données
        databaseHelper = new DatabaseHelper(this);

        // Chargement de la question quotidienne depuis SQLite
        loadDailyQuestion();

        // Le bouton principal permet d'accéder à la liste des catégories
        btnQuiz.setOnClickListener(v -> openCategories());

        // Navigation inférieure : retour en haut de la page d'accueil
        findViewById(R.id.navHome).setOnClickListener(v -> {
            // On récupère le ScrollView pour utiliser smoothScrollTo()
            ScrollView scrollView = findViewById(R.id.scrollHome);
            scrollView.smoothScrollTo(0, 0);
        });

        // Navigation vers l'écran des catégories
        findViewById(R.id.navCategories).setOnClickListener(v -> openCategories());

        // Navigation vers le profil de l'utilisateur
        findViewById(R.id.navProfile).setOnClickListener(v -> openProfile());

        // Le texte du profil dans l'en-tête permet également d'ouvrir le profil
        txtProfile.setOnClickListener(v -> openProfile());

        // Chaque bouton correspond à une proposition de réponse
        btnDailyA.setOnClickListener(v -> checkDailyAnswer("A"));
        btnDailyB.setOnClickListener(v -> checkDailyAnswer("B"));
        btnDailyC.setOnClickListener(v -> checkDailyAnswer("C"));
        btnDailyD.setOnClickListener(v -> checkDailyAnswer("D"));

        // Ouverture des ressources pédagogiques dans le navigateur du téléphone
        btnLearnProgramming.setOnClickListener(v ->
                openResource("https://dev.java/learn/"));

        btnLearnDatabase.setOnClickListener(v ->
                openResource("https://sqlbolt.com/"));

        btnLearnNetworking.setOnClickListener(v ->
                openResource("https://www.netacad.com/courses/networking-basics"));

        btnLearnCybersecurity.setOnClickListener(v ->
                openResource("https://www.cisa.gov/secure-our-world"));

        btnLearnWeb.setOnClickListener(v ->
                openResource("https://developer.mozilla.org/fr/docs/Learn_web_development"));
    }

    // Méthode qui récupère et affiche une question depuis la base SQLite
    private void loadDailyQuestion() {

        // Les cinq catégories disponibles dans l'application
        String[] categories = {
                "Programmation",
                "Bases de données",
                "Réseaux",
                "Cybersécurité",
                "Développement Web"
        };

        // Le jour de l'année permet de faire varier la question quotidiennement
        int dayOfYear = Calendar.getInstance().get(Calendar.DAY_OF_YEAR);

        // Sélection de la catégorie du jour
        String selectedCategory = categories[dayOfYear % categories.length];

        // Récupération des questions appartenant à cette catégorie
        Cursor cursor = databaseHelper.getQuestionsForCategory(selectedCategory);

        if (cursor != null) {

            try {
                // Vérification de la disponibilité des questions
                if (cursor.getCount() > 0) {

                    // Sélection d'une question parmi les questions disponibles
                    int questionIndex = (dayOfYear / categories.length)
                            % cursor.getCount();

                    cursor.moveToPosition(questionIndex);

                    // Lecture de la question et des quatre propositions
                    String question = cursor.getString(
                            cursor.getColumnIndexOrThrow("question"));

                    String answerA = cursor.getString(
                            cursor.getColumnIndexOrThrow("answerA"));

                    String answerB = cursor.getString(
                            cursor.getColumnIndexOrThrow("answerB"));

                    String answerC = cursor.getString(
                            cursor.getColumnIndexOrThrow("answerC"));

                    String answerD = cursor.getString(
                            cursor.getColumnIndexOrThrow("answerD"));

                    // Récupération de la bonne réponse pour la correction
                    correctAnswer = cursor.getString(
                            cursor.getColumnIndexOrThrow("correctAnswer"));

                    // Affichage des informations dans la carte du défi quotidien
                    txtDailyCategory.setText(selectedCategory);
                    txtDailyQuestion.setText(question);

                    btnDailyA.setText("A. " + answerA);
                    btnDailyB.setText("B. " + answerB);
                    btnDailyC.setText("C. " + answerC);
                    btnDailyD.setText("D. " + answerD);

                } else {
                    showDailyQuestionError();
                }

            } catch (Exception e) {

                // Gestion d'une éventuelle erreur de lecture des données
                showDailyQuestionError();

            } finally {

                // Fermeture du curseur pour libérer les ressources
                cursor.close();
            }

        } else {

            // Affichage d'un message si aucune donnée n'est récupérée
            showDailyQuestionError();
        }
    }

    // Méthode qui vérifie la réponse sélectionnée par l'utilisateur
    private void checkDailyAnswer(String selectedAnswer) {

        // Vérification de la disponibilité de la bonne réponse
        if (correctAnswer == null) {
            return;
        }

        // Comparaison de la réponse sélectionnée avec la bonne réponse
        if (selectedAnswer.equalsIgnoreCase(correctAnswer)) {

            txtDailyFeedback.setText("Bravo ! 🎉 Bonne réponse !");

        } else {

            txtDailyFeedback.setText(
                    "Pas tout à fait ! La bonne réponse est : "
                            + correctAnswer);
        }

        // Désactivation des quatre boutons après la première tentative
        // afin de limiter le défi à une seule réponse par affichage
        btnDailyA.setEnabled(false);
        btnDailyB.setEnabled(false);
        btnDailyC.setEnabled(false);
        btnDailyD.setEnabled(false);
    }

    // Méthode utilisée si la question du jour ne peut pas être chargée
    private void showDailyQuestionError() {

        txtDailyCategory.setText("Défi du jour");

        txtDailyQuestion.setText(
                "La question du jour n'est pas disponible.");

        // Désactivation des réponses car aucune question n'est disponible
        btnDailyA.setEnabled(false);
        btnDailyB.setEnabled(false);
        btnDailyC.setEnabled(false);
        btnDailyD.setEnabled(false);
    }

    // Navigation vers l'écran des catégories
    private void openCategories() {

        Intent intent = new Intent(
                Accueil.this,
                CategoriesActivity.class
        );

        startActivity(intent);
    }

    // Navigation vers le profil en transmettant l'adresse e-mail
    private void openProfile() {

        Intent intent = new Intent(
                Accueil.this,
                ProfileActivity.class
        );

        intent.putExtra("email", userEmail);

        startActivity(intent);
    }

    // Ouverture d'une ressource pédagogique à l'aide d'un navigateur externe
    private void openResource(String url) {

        try {

            Intent intent = new Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(url)
            );

            startActivity(intent);

        } catch (ActivityNotFoundException e) {

            // Message affiché si aucun navigateur n'est disponible
            Toast.makeText(
                    this,
                    "Aucun navigateur disponible.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Fermeture de la base de données lorsque l'activité est détruite
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
