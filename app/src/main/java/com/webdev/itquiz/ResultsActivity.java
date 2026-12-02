
package com.webdev.itquiz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ResultsActivity extends AppCompatActivity {

    // Composants de l'interface des résultats
    private TextView txtResultCategory;
    private TextView txtResultScore;
    private TextView txtResultPercentage;
    private TextView txtResultMessage;

    private Button btnRetryQuiz;
    private Button btnBackHome;

    // Objet permettant d'accéder à SQLite
    private DatabaseHelper databaseHelper;

    // Informations du quiz terminé
    private String category;
    private int score;
    private int total;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_results);

        // Relier les composants Java aux éléments XML
        txtResultCategory = findViewById(R.id.txtResultCategory);
        txtResultScore = findViewById(R.id.txtResultScore);
        txtResultPercentage = findViewById(R.id.txtResultPercentage);
        txtResultMessage = findViewById(R.id.txtResultMessage);

        btnRetryQuiz = findViewById(R.id.btnRetryQuiz);
        btnBackHome = findViewById(R.id.btnBackHome);

        // Initialiser la base de données
        databaseHelper = new DatabaseHelper(this);

        // Récupérer les informations transmises par QuizActivity
        category = getIntent().getStringExtra("category");
        score = getIntent().getIntExtra("score", 0);
        total = getIntent().getIntExtra("total", 5);

        if (category == null) {
            category = "Programmation";
        }

        // Calculer le pourcentage obtenu
        int percentage = 0;

        if (total > 0) {
            percentage = (score * 100) / total;
        }

        // Afficher les résultats sur l'écran
        txtResultCategory.setText(category);
        txtResultScore.setText(score + " / " + total);
        txtResultPercentage.setText(percentage + " %");

        // Afficher un message selon le résultat obtenu
        if (percentage >= 80) {
            txtResultMessage.setText(
                    "Excellent travail ! Continue comme ça."
            );
        } else if (percentage >= 50) {
            txtResultMessage.setText(
                    "Bon travail ! Tu peux encore progresser."
            );
        } else {
            txtResultMessage.setText(
                    "Ne te décourage pas ! Continue à apprendre."
            );
        }

        // Enregistrer le résultat une seule fois lors de la création
        if (savedInstanceState == null) {
            saveResult();
        }

        // Recommencer le quiz dans la même catégorie
        btnRetryQuiz.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ResultsActivity.this,
                    QuizActivity.class
            );

            intent.putExtra("category", category);
            startActivity(intent);
            finish();
        });

        // Retourner à l'écran d'accueil
        btnBackHome.setOnClickListener(v -> {

            Intent intent = new Intent(
                    ResultsActivity.this,
                    Accueil.class
            );

            // Éviter d'empiler plusieurs écrans d'accueil
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

            startActivity(intent);
            finish();
        });
    }

    // Enregistrer le résultat du quiz dans la base SQLite
    private void saveResult() {

        // Récupérer l'email de l'utilisateur connecté
        SharedPreferences preferences =
                getSharedPreferences("ITQuizPrefs", MODE_PRIVATE);

        String email = preferences.getString("userEmail", null);

        // Vérifier qu'un utilisateur est bien connecté
        if (email == null || email.isEmpty()) {
            Toast.makeText(this,
                    "Utilisateur non identifié : résultat non enregistré.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        // Appeler la méthode d'enregistrement de DatabaseHelper
        boolean success = databaseHelper.saveQuizResult(
                email,
                category,
                score,
                total
        );

        if (success) {
            Toast.makeText(this,
                    "Résultat enregistré avec succès !",
                    Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this,
                    "Erreur lors de l'enregistrement du résultat.",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Fermer la connexion à la base de données
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
