
package com.webdev.itquiz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private ImageView imgProfilePhoto;
    private TextView txtProfileName, txtProfileEmail;
    private TextView txtQuizzesCompleted, txtBestScore;
    private Button btnEditProfile, btnLogout;

    private DatabaseHelper databaseHelper;
    private String userEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        // Liaison entre les composants Java et le fichier XML.
        imgProfilePhoto = findViewById(R.id.imgProfilePhoto);
        txtProfileName = findViewById(R.id.txtProfileName);
        txtProfileEmail = findViewById(R.id.txtProfileEmail);
        txtQuizzesCompleted = findViewById(R.id.txtQuizzesCompleted);
        txtBestScore = findViewById(R.id.txtBestScore);
        btnEditProfile = findViewById(R.id.btnEditProfile);
        btnLogout = findViewById(R.id.btnLogout);

        databaseHelper = new DatabaseHelper(this);

        // Récupération de l'e-mail de l'utilisateur connecté.
        userEmail = getIntent().getStringExtra("email");

        if (userEmail == null || userEmail.isEmpty()) {
            SharedPreferences preferences =
                    getSharedPreferences("ITQuizPrefs", MODE_PRIVATE);

            userEmail = preferences.getString("userEmail", "");
        }

        // Ouvrir la page de modification du profil.
        btnEditProfile.setOnClickListener(v -> {
            Intent intent = new Intent(
                    ProfileActivity.this,
                    EditProfileActivity.class
            );

            intent.putExtra("email", userEmail);
            startActivity(intent);
        });

        // Déconnexion de l'utilisateur.
        btnLogout.setOnClickListener(v -> {
            SharedPreferences preferences =
                    getSharedPreferences("ITQuizPrefs", MODE_PRIVATE);

            preferences.edit()
                    .remove("userEmail")
                    .apply();

            Intent intent = new Intent(
                    ProfileActivity.this,
                    Connexion.class
            );

            // Empêche de revenir au profil après la déconnexion.
            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();
        });
    }

    // Cette méthode est appelée à chaque retour sur la page du profil.
    // Elle permet d'afficher immédiatement les modifications enregistrées.
    @Override
    protected void onResume() {
        super.onResume();
        afficherInformationsProfil();
    }

    // Affiche les informations personnelles et les statistiques.
    private void afficherInformationsProfil() {

        if (userEmail == null || userEmail.isEmpty()) {
            Toast.makeText(this,
                    "Utilisateur introuvable",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Informations personnelles depuis SQLite.
        txtProfileName.setText(databaseHelper.getUserName(userEmail));
        txtProfileEmail.setText(userEmail);

        // Statistiques des quiz.
        int quizzesCompleted =
                databaseHelper.getQuizzesCompleted(userEmail);

        int bestScore =
                databaseHelper.getBestScorePercentage(userEmail);

        txtQuizzesCompleted.setText(
                String.valueOf(quizzesCompleted)
        );

        txtBestScore.setText(bestScore + "%");

        // Récupération de la photo enregistrée.
        SharedPreferences preferences =
                getSharedPreferences("ITQuizPrefs", MODE_PRIVATE);

        String photoUri = preferences.getString(
                "profilePhoto_" + userEmail,
                null
        );

        // Affichage de la photo si l'utilisateur en a choisi une.
        if (photoUri != null) {
            try {
                imgProfilePhoto.setImageURI(Uri.parse(photoUri));
                imgProfilePhoto.setPadding(0, 0, 0, 0);
                imgProfilePhoto.setImageTintList(null);
            } catch (Exception e) {
                // En cas d'erreur, l'icône par défaut reste affichée.
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Fermeture de la base de données.
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
