
package com.webdev.itquiz;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Connexion extends AppCompatActivity {

    // Déclaration des composants de l'interface graphique
    private EditText edtEmail, edtPassword;
    private Button btnLogin;
    private TextView txtGoToRegister;

    // Objet permettant d'accéder à la base de données SQLite
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_connexion);

        // Récupération des composants définis dans activity_connexion.xml
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        btnLogin = findViewById(R.id.btnLogin);
        txtGoToRegister = findViewById(R.id.txtGoToRegister);

        // Initialisation de la connexion à la base de données
        databaseHelper = new DatabaseHelper(this);

        // Permet de préremplir l'email après une inscription réussie
        String email = getIntent().getStringExtra("email");

        if (email != null) {
            edtEmail.setText(email);
        }

        // Vérifier les identifiants lorsque l'utilisateur clique sur Connexion
        btnLogin.setOnClickListener(v -> loginUser());

        // Rediriger l'utilisateur vers la page d'inscription
        txtGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(Connexion.this, Signup.class);
            startActivity(intent);
        });
    }

    // Méthode responsable de la vérification des informations de connexion
    private void loginUser() {

        // Récupération des valeurs saisies par l'utilisateur
        String email = edtEmail.getText().toString()
                .trim().toLowerCase();

        String password = edtPassword.getText().toString();

        // Vérification des champs obligatoires
        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this,
                    "Veuillez remplir tous les champs.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        // Vérification du format de l'adresse email
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtEmail.setError("Adresse email invalide");
            return;
        }

        // Appel de DatabaseHelper pour vérifier les identifiants dans SQLite
        boolean isValid = databaseHelper.checkUser(email, password);

        if (isValid) {

            // Récupération du nom de l'utilisateur connecté
            String userName = databaseHelper.getUserName(email);
            // Mémoriser l'email de l'utilisateur connecté.
            // Cela permettra aux autres écrans de retrouver son compte.
            getSharedPreferences("ITQuizPrefs", MODE_PRIVATE)
                    .edit()
                    .putString("userEmail", email)
                    .apply();

            Toast.makeText(this,
                    "Bienvenue " + userName + " !",
                    Toast.LENGTH_SHORT).show();

            // Ouvrir la page d'accueil après une connexion réussie
            Intent intent = new Intent(Connexion.this, Accueil.class);

            // Transmettre les informations de l'utilisateur à l'écran suivant
            intent.putExtra("email", email);
            intent.putExtra("name", userName);

            startActivity(intent);

            // Fermer l'écran de connexion pour éviter d'y revenir avec Retour
            finish();

        } else {

            // Afficher un message si les identifiants sont incorrects
            Toast.makeText(this,
                    "Email ou mot de passe incorrect.",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        // Fermer la connexion à la base lorsque l'activité est détruite
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
