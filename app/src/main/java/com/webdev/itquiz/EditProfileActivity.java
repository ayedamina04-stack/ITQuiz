
package com.webdev.itquiz;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

// Cette activité permet à l'utilisateur de modifier son nom
// et de choisir une nouvelle photo de profil.
public class EditProfileActivity extends AppCompatActivity {

    private ImageView imgEditProfilePhoto;
    private Button btnChoosePhoto, btnSaveProfile, btnCancelEdit;
    private EditText edtProfileName;
    private TextView txtEditProfileEmail;

    private DatabaseHelper databaseHelper;

    private String userEmail;
    private Uri selectedPhotoUri;

    // Ouvre la galerie du téléphone pour sélectionner une image.
    private final ActivityResultLauncher<String[]> photoPickerLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.OpenDocument(),
                    uri -> {
                        if (uri != null) {
                            selectedPhotoUri = uri;

                            // On conserve l'autorisation d'accès à cette image
                            // même après la fermeture de l'application.
                            try {
                                getContentResolver().takePersistableUriPermission(
                                        uri,
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION
                                );
                            } catch (Exception e) {
                                // L'image reste utilisable même si l'autorisation
                                // persistante n'est pas disponible.
                            }

                            imgEditProfilePhoto.setImageURI(uri);
                            imgEditProfilePhoto.setPadding(0, 0, 0, 0);
                            imgEditProfilePhoto.setImageTintList(null);
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        // Initialisation des composants XML.
        imgEditProfilePhoto = findViewById(R.id.imgEditProfilePhoto);
        btnChoosePhoto = findViewById(R.id.btnChoosePhoto);
        btnSaveProfile = findViewById(R.id.btnSaveProfile);
        btnCancelEdit = findViewById(R.id.btnCancelEdit);
        edtProfileName = findViewById(R.id.edtProfileName);
        txtEditProfileEmail = findViewById(R.id.txtEditProfileEmail);

        databaseHelper = new DatabaseHelper(this);

        // Récupération de l'adresse e-mail de l'utilisateur connecté.
        userEmail = getIntent().getStringExtra("email");

        if (userEmail == null || userEmail.isEmpty()) {
            SharedPreferences preferences =
                    getSharedPreferences("ITQuizPrefs", MODE_PRIVATE);

            userEmail = preferences.getString("userEmail", "");
        }

        // Affichage des informations actuelles du profil.
        afficherProfilActuel();

        // Chargement de la photo déjà enregistrée, si elle existe.
        chargerPhotoExistante();

        // Ouvrir la galerie lorsqu'on clique sur le bouton.
        btnChoosePhoto.setOnClickListener(v ->
                photoPickerLauncher.launch(new String[]{"image/*"})
        );

        // Enregistrer les modifications.
        btnSaveProfile.setOnClickListener(v -> sauvegarderProfil());

        // Annuler et retourner à la page précédente.
        btnCancelEdit.setOnClickListener(v -> finish());
    }

    // Récupère et affiche le nom et l'e-mail de l'utilisateur.
    private void afficherProfilActuel() {
        if (userEmail == null || userEmail.isEmpty()) {
            Toast.makeText(this,
                    "Utilisateur introuvable",
                    Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        edtProfileName.setText(databaseHelper.getUserName(userEmail));
        txtEditProfileEmail.setText(userEmail);
    }

    // Recharge la photo précédemment choisie.
    private void chargerPhotoExistante() {
        SharedPreferences preferences =
                getSharedPreferences("ITQuizPrefs", MODE_PRIVATE);

        String photoUri = preferences.getString(
                "profilePhoto_" + userEmail, null
        );

        if (photoUri != null) {
            try {
                selectedPhotoUri = Uri.parse(photoUri);
                imgEditProfilePhoto.setImageURI(selectedPhotoUri);
                imgEditProfilePhoto.setPadding(0, 0, 0, 0);
                imgEditProfilePhoto.setImageTintList(null);
            } catch (Exception e) {
                // En cas de problème, on conserve l'icône par défaut.
            }
        }
    }

    // Vérifie les informations puis enregistre les modifications.
    private void sauvegarderProfil() {

        String nouveauNom = edtProfileName.getText().toString().trim();

        // Le nom ne doit pas être vide.
        if (nouveauNom.isEmpty()) {
            edtProfileName.setError("Veuillez saisir votre nom");
            edtProfileName.requestFocus();
            return;
        }

        // Mise à jour du nom dans la base de données SQLite.
        boolean nomMisAJour =
                databaseHelper.updateUserName(userEmail, nouveauNom);

        if (!nomMisAJour) {
            Toast.makeText(this,
                    "Erreur lors de la modification du profil",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Enregistrement de l'adresse de la photo dans SharedPreferences.
        if (selectedPhotoUri != null) {
            SharedPreferences preferences =
                    getSharedPreferences("ITQuizPrefs", MODE_PRIVATE);

            preferences.edit()
                    .putString("profilePhoto_" + userEmail,
                            selectedPhotoUri.toString())
                    .apply();
        }

        Toast.makeText(this,
                "Profil modifié avec succès !",
                Toast.LENGTH_SHORT).show();

        // Retour à la page du profil.
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Fermeture de la connexion à la base de données.
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}

