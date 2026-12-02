
package com.webdev.itquiz;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class Signup extends AppCompatActivity {

    EditText edtName, edtRegisterEmail;
    EditText edtRegisterPassword, edtConfirmPassword;
    Button btnRegister;
    TextView txtGoToLogin;

    DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        edtName = findViewById(R.id.edtName);
        edtRegisterEmail = findViewById(R.id.edtRegisterEmail);
        edtRegisterPassword = findViewById(R.id.edtRegisterPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);
        txtGoToLogin = findViewById(R.id.txtGoToLogin);

        databaseHelper = new DatabaseHelper(this);

        btnRegister.setOnClickListener(v -> registerUser());

        txtGoToLogin.setOnClickListener(v -> {
            startActivity(new Intent(Signup.this, Connexion.class));
            finish();
        });
    }

    private void registerUser() {

        String name = edtName.getText().toString().trim();
        String email = edtRegisterEmail.getText().toString()
                .trim().toLowerCase();
        String password = edtRegisterPassword.getText().toString();
        String confirmPassword = edtConfirmPassword.getText().toString();

        if (name.isEmpty() || email.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()) {

            Toast.makeText(this,
                    "Veuillez remplir tous les champs.",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            edtRegisterEmail.setError("Email invalide");
            return;
        }

        if (password.length() < 6) {
            edtRegisterPassword.setError(
                    "Le mot de passe doit contenir au moins 6 caractères");
            return;
        }

        if (!password.equals(confirmPassword)) {
            edtConfirmPassword.setError(
                    "Les mots de passe ne correspondent pas");
            return;
        }

        boolean success = databaseHelper.registerUser(
                name, email, password
        );

        if (success) {

            Toast.makeText(this,
                    "Inscription réussie ! Connectez-vous.",
                    Toast.LENGTH_LONG).show();

            Intent intent = new Intent(Signup.this, Connexion.class);
            intent.putExtra("email", email);
            startActivity(intent);
            finish();

        } else {

            Toast.makeText(this,
                    "Cet email existe déjà ou une erreur est survenue.",
                    Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}
