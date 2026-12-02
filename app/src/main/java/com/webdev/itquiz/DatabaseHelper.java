
package com.webdev.itquiz;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Base64;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.security.SecureRandom;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class DatabaseHelper extends SQLiteOpenHelper {

    // =========================================================
    // 1. INFORMATIONS GÉNÉRALES DE LA BASE DE DONNÉES
    // =========================================================

    private static final String DATABASE_NAME = "ITQuiz.db";

    // Version 3 : ajout de la table qui mémorise les questions répondues.
    private static final int DATABASE_VERSION = 3;

    // Noms des différentes tables de la base de données.
    public static final String TABLE_USERS = "users";
    public static final String TABLE_QUESTIONS = "questions";
    public static final String TABLE_RESULTS = "quiz_results";
    public static final String TABLE_ANSWERED_QUESTIONS = "answered_questions";


    // Constructeur : permet de créer ou d'ouvrir la base de données.
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }


    // =========================================================
    // 2. CRÉATION DES TABLES
    // =========================================================

    @Override
    public void onCreate(SQLiteDatabase db) {

        // Table des utilisateurs :
        // Elle contient les informations des personnes inscrites.
        String createUsersTable =
                "CREATE TABLE users (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT NOT NULL, " +
                        "email TEXT NOT NULL UNIQUE, " +
                        "password TEXT NOT NULL)";

        // Table des questions :
        // Chaque question possède une catégorie, quatre réponses
        // possibles et une réponse correcte.
        String createQuestionsTable =
                "CREATE TABLE questions (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "category TEXT NOT NULL, " +
                        "question TEXT NOT NULL, " +
                        "answerA TEXT NOT NULL, " +
                        "answerB TEXT NOT NULL, " +
                        "answerC TEXT NOT NULL, " +
                        "answerD TEXT NOT NULL, " +
                        "correctAnswer TEXT NOT NULL)";

        // Table des résultats :
        // Elle conserve le score de chaque quiz réalisé par un utilisateur.
        String createResultsTable =
                "CREATE TABLE quiz_results (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "userId INTEGER, " +
                        "category TEXT NOT NULL, " +
                        "score INTEGER NOT NULL, " +
                        "totalQuestions INTEGER NOT NULL, " +
                        "date TEXT NOT NULL, " +
                        "FOREIGN KEY(userId) REFERENCES users(id))";

        // Nouvelle table : historique des questions répondues.
        // Elle permet de savoir quelles questions chaque utilisateur
        // a déjà rencontrées dans chaque catégorie.
        //
        // La clé primaire composée (userId, questionId) empêche
        // d'enregistrer plusieurs fois la même question pour un utilisateur.
        String createAnsweredQuestionsTable =
                "CREATE TABLE answered_questions (" +
                        "userId INTEGER NOT NULL, " +
                        "questionId INTEGER NOT NULL, " +
                        "category TEXT NOT NULL, " +
                        "PRIMARY KEY(userId, questionId), " +
                        "FOREIGN KEY(userId) REFERENCES users(id), " +
                        "FOREIGN KEY(questionId) REFERENCES questions(id))";

        // Exécution des instructions SQL pour créer les tables.
        db.execSQL(createUsersTable);
        db.execSQL(createQuestionsTable);
        db.execSQL(createResultsTable);
        db.execSQL(createAnsweredQuestionsTable);

        // Insertion des questions initiales dans la base.
        insertAllQuestions(db);
    }


    // =========================================================
    // 3. GESTION DES QUESTIONS
    // =========================================================

    // Insérer une question dans la table questions.
    private void insertQuestion(SQLiteDatabase db,
                                String category,
                                String question,
                                String a, String b,
                                String c, String d,
                                String correctAnswer) {

        ContentValues values = new ContentValues();

        values.put("category", category);
        values.put("question", question);
        values.put("answerA", a);
        values.put("answerB", b);
        values.put("answerC", c);
        values.put("answerD", d);
        values.put("correctAnswer", correctAnswer);

        db.insert(TABLE_QUESTIONS, null, values);
    }


    // Initialisation des 25 questions : 5 questions par catégorie.
    private void insertAllQuestions(SQLiteDatabase db) {

        // CATÉGORIE 1 : PROGRAMMATION
        insertQuestion(db, "Programmation",
                "Quel mot-clé permet de créer une classe en Java ?",
                "class", "function", "new", "public", "A");

        insertQuestion(db, "Programmation",
                "Quel type représente un nombre entier en Java ?",
                "String", "int", "boolean", "char", "B");

        insertQuestion(db, "Programmation",
                "Quelle instruction permet de tester une condition ?",
                "for", "while", "if", "switch", "C");

        insertQuestion(db, "Programmation",
                "Quelle boucle s'exécute tant qu'une condition est vraie ?",
                "while", "if", "break", "return", "A");

        insertQuestion(db, "Programmation",
                "Quelle valeur booléenne représente le vrai ?",
                "false", "null", "0", "true", "D");


        // CATÉGORIE 2 : BASES DE DONNÉES
        insertQuestion(db, "Bases de données",
                "Quel langage est utilisé pour interroger une base relationnelle ?",
                "HTML", "SQL", "CSS", "XML", "B");

        insertQuestion(db, "Bases de données",
                "Quel est le rôle d'une clé primaire ?",
                "Identifier chaque ligne de manière unique",
                "Supprimer une table",
                "Trier les données",
                "Créer une sauvegarde", "A");

        insertQuestion(db, "Bases de données",
                "Quelle commande permet de récupérer des données ?",
                "DELETE", "UPDATE", "SELECT", "INSERT", "C");

        insertQuestion(db, "Bases de données",
                "Quelle commande permet d'ajouter des données ?",
                "DROP", "INSERT", "SELECT", "ALTER", "B");

        insertQuestion(db, "Bases de données",
                "Quel est le rôle d'une clé étrangère ?",
                "Supprimer une base",
                "Modifier une colonne",
                "Compter les lignes",
                "Établir une relation entre des tables", "D");


        // CATÉGORIE 3 : RÉSEAUX
        insertQuestion(db, "Réseaux",
                "Que signifie l'adresse IP ?",
                "Internet Protocol", "Internal Program",
                "Internet Process", "Integrated Port", "A");

        insertQuestion(db, "Réseaux",
                "Quel équipement permet de diriger les paquets entre réseaux ?",
                "Clavier", "Écran", "Routeur", "Imprimante", "C");

        insertQuestion(db, "Réseaux",
                "Quel service traduit les noms de domaine en adresses IP ?",
                "HTTP", "DNS", "FTP", "SMTP", "B");

        insertQuestion(db, "Réseaux",
                "Quel protocole sécurise les échanges Web ?",
                "HTTP", "FTP", "Telnet", "HTTPS", "D");

        insertQuestion(db, "Réseaux",
                "Que signifie LAN ?",
                "Local Area Network", "Large Access Number",
                "Linked Application Network", "Local Admin Node", "A");


        // CATÉGORIE 4 : CYBERSÉCURITÉ
        insertQuestion(db, "Cybersécurité",
                "Qu'est-ce que le phishing ?",
                "Une mise à jour",
                "Un type de réseau",
                "Une technique de fraude pour voler des informations",
                "Un antivirus", "C");

        insertQuestion(db, "Cybersécurité",
                "Quel est le rôle d'un antivirus ?",
                "Créer des comptes",
                "Détecter et bloquer les logiciels malveillants",
                "Accélérer Internet",
                "Créer des mots de passe", "B");

        insertQuestion(db, "Cybersécurité",
                "Quel mot de passe est le plus sécurisé ?",
                "123456",
                "password",
                "amina2026",
                "T9@mP!4zQ#2", "D");

        insertQuestion(db, "Cybersécurité",
                "Que signifie l'authentification à deux facteurs ?",
                "Utiliser deux méthodes de vérification",
                "Avoir deux comptes",
                "Changer son email",
                "Utiliser deux mots de passe identiques", "A");

        insertQuestion(db, "Cybersécurité",
                "Que faire face à un lien suspect reçu par email ?",
                "Cliquer immédiatement",
                "Le transférer à tout le monde",
                "Ne pas cliquer et vérifier son origine",
                "Donner son mot de passe", "C");


        // CATÉGORIE 5 : DÉVELOPPEMENT WEB
        insertQuestion(db, "Développement Web",
                "Quel langage définit la structure d'une page Web ?",
                "CSS", "HTML", "SQL", "Python", "B");

        insertQuestion(db, "Développement Web",
                "Quel langage permet de styliser une page Web ?",
                "Java", "PHP", "CSS", "SQL", "C");

        insertQuestion(db, "Développement Web",
                "Quel langage permet d'ajouter de l'interactivité à une page Web ?",
                "JavaScript", "HTML", "CSS", "XML", "A");

        insertQuestion(db, "Développement Web",
                "Quel protocole est utilisé pour les échanges Web ?",
                "SSH", "SMTP", "DNS", "HTTP", "D");

        insertQuestion(db, "Développement Web",
                "Quel langage est souvent utilisé côté serveur pour le Web ?",
                "CSS", "PHP", "HTML", "XML", "B");
    }


    // Récupérer toutes les questions d'une catégorie.
    // Cette méthode conserve le comportement initial de l'application.
    public Cursor getQuestionsForCategory(String category) {

        SQLiteDatabase db = this.getReadableDatabase();

        return db.query(
                TABLE_QUESTIONS,
                null,
                "category = ?",
                new String[]{category},
                null,
                null,
                "id ASC"
        );
    }


    // ---------------------------------------------------------
    // NOUVELLE FONCTIONNALITÉ : QUESTIONS SANS RÉPÉTITION
    // ---------------------------------------------------------

    // Récupérer uniquement les questions que l'utilisateur
    // n'a pas encore répondues dans une catégorie.
    //
    // Si toutes les questions de cette catégorie ont déjà été répondues,
    // l'historique de cette catégorie est réinitialisé automatiquement.
    //
    // Les questions sont mélangées grâce à ORDER BY RANDOM().
    public Cursor getUnansweredQuestionsForCategory(String email,
                                                    String category) {

        SQLiteDatabase db = this.getWritableDatabase();

        // Récupérer l'identifiant de l'utilisateur connecté.
        int userId = getUserId(email);

        // Si l'utilisateur n'existe pas, retourner un résultat vide.
        if (userId == -1) {
            return db.query(
                    TABLE_QUESTIONS,
                    null,
                    "1 = 0",
                    null,
                    null,
                    null,
                    null
            );
        }

        // Compter le nombre total de questions dans cette catégorie.
        Cursor totalCursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_QUESTIONS +
                        " WHERE category = ?",
                new String[]{category}
        );

        int totalQuestions = 0;

        try {
            if (totalCursor.moveToFirst()) {
                totalQuestions = totalCursor.getInt(0);
            }
        } finally {
            totalCursor.close();
        }

        // Compter le nombre de questions déjà répondues
        // par cet utilisateur dans cette catégorie.
        Cursor answeredCursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_ANSWERED_QUESTIONS +
                        " WHERE userId = ? AND category = ?",
                new String[]{
                        String.valueOf(userId),
                        category
                }
        );

        int answeredQuestions = 0;

        try {
            if (answeredCursor.moveToFirst()) {
                answeredQuestions = answeredCursor.getInt(0);
            }
        } finally {
            answeredCursor.close();
        }

        // Si toutes les questions ont été répondues,
        // on recommence un nouveau cycle pour cette catégorie.
        if (totalQuestions > 0 &&
                answeredQuestions >= totalQuestions) {

            db.delete(
                    TABLE_ANSWERED_QUESTIONS,
                    "userId = ? AND category = ?",
                    new String[]{
                            String.valueOf(userId),
                            category
                    }
            );
        }

        // Sélectionner les questions qui ne figurent pas
        // dans l'historique de cet utilisateur.
        //
        // NOT EXISTS vérifie que la question n'a pas déjà été répondue.
        // RANDOM() mélange l'ordre des questions.
        return db.rawQuery(
                "SELECT q.* FROM " + TABLE_QUESTIONS + " q " +
                        "WHERE q.category = ? " +
                        "AND NOT EXISTS (" +
                        "SELECT 1 FROM " + TABLE_ANSWERED_QUESTIONS + " a " +
                        "WHERE a.questionId = q.id " +
                        "AND a.userId = ? " +
                        "AND a.category = ?" +
                        ") ORDER BY RANDOM()",

                new String[]{
                        category,
                        String.valueOf(userId),
                        category
                }
        );
    }


    // Enregistrer une question comme étant répondue par un utilisateur.
    // Cette méthode sera appelée lorsqu'il sélectionne une réponse,
    // qu'elle soit correcte ou incorrecte.
    public boolean recordAnsweredQuestion(String email,
                                          int questionId,
                                          String category) {

        SQLiteDatabase db = this.getWritableDatabase();

        // Identifier l'utilisateur à partir de son adresse e-mail.
        int userId = getUserId(email);

        // Vérifier que les informations sont valides.
        if (userId == -1 || questionId <= 0 ||
                category == null || category.trim().isEmpty()) {
            return false;
        }

        // Préparer les informations à enregistrer.
        ContentValues values = new ContentValues();

        values.put("userId", userId);
        values.put("questionId", questionId);
        values.put("category", category);

        // CONFLICT_IGNORE évite une erreur si la question
        // a déjà été enregistrée dans l'historique.
        long result = db.insertWithOnConflict(
                TABLE_ANSWERED_QUESTIONS,
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE
        );

        return result != -1;
    }


    // =========================================================
    // 4. SÉCURISATION DES MOTS DE PASSE
    // =========================================================

    // Générer un hash sécurisé du mot de passe avec un sel aléatoire.
    private String hashPassword(String password, byte[] salt)
            throws Exception {

        PBEKeySpec spec = new PBEKeySpec(
                password.toCharArray(), salt, 120000, 256
        );

        SecretKeyFactory factory =
                SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");

        byte[] hash = factory.generateSecret(spec).getEncoded();

        // Effacer le mot de passe temporaire de la mémoire.
        spec.clearPassword();

        return Base64.encodeToString(hash, Base64.NO_WRAP);
    }


    // =========================================================
    // 5. INSCRIPTION D'UN UTILISATEUR
    // =========================================================

    public boolean registerUser(String name, String email, String password) {

        SQLiteDatabase db = this.getWritableDatabase();

        try {
            // Générer un sel aléatoire pour renforcer la sécurité.
            byte[] salt = new byte[16];
            new SecureRandom().nextBytes(salt);

            String saltText =
                    Base64.encodeToString(salt, Base64.NO_WRAP);

            // Transformer le mot de passe en hash sécurisé.
            String passwordHash = hashPassword(password, salt);

            ContentValues values = new ContentValues();

            values.put("name", name);
            values.put("email", email);
            values.put("password", saltText + ":" + passwordHash);

            // insert retourne -1 si l'insertion échoue.
            return db.insert(TABLE_USERS, null, values) != -1;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    // =========================================================
    // 6. CONNEXION ET VÉRIFICATION DES IDENTIFIANTS
    // =========================================================

    public boolean checkUser(String email, String password) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{"password"},
                "email = ?",
                new String[]{email},
                null,
                null,
                null
        );

        try {
            if (cursor.moveToFirst()) {

                // Récupérer le sel et le hash enregistrés.
                String storedPassword = cursor.getString(0);
                String[] parts = storedPassword.split(":");

                if (parts.length != 2) {
                    return false;
                }

                byte[] salt = Base64.decode(parts[0], Base64.NO_WRAP);

                // Appliquer le même algorithme au mot de passe saisi.
                String enteredHash = hashPassword(password, salt);

                // Comparer les deux hash.
                return parts[1].equals(enteredHash);
            }

            return false;

        } catch (Exception e) {
            e.printStackTrace();
            return false;

        } finally {
            cursor.close();
        }
    }


    // =========================================================
    // 7. GESTION DU PROFIL UTILISATEUR
    // =========================================================

    // Récupérer le nom d'un utilisateur à partir de son email.
    public String getUserName(String email) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{"name"},
                "email = ?",
                new String[]{email},
                null,
                null,
                null
        );

        try {
            if (cursor.moveToFirst()) {
                return cursor.getString(0);
            }

            return "Utilisateur";

        } finally {
            cursor.close();
        }
    }


    // Modifier le nom d'un utilisateur à partir de son adresse email.
    public boolean updateUserName(String email, String newName) {

        // Vérifier que les informations reçues sont valides.
        if (email == null || email.trim().isEmpty() ||
                newName == null || newName.trim().isEmpty()) {
            return false;
        }

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values
                = new ContentValues();
        values.put("name", newName.trim());

        // Modifier uniquement le compte associé à cet email.
        int rowsUpdated = db.update(
                TABLE_USERS,
                values,
                "email = ?",
                new String[]{email.trim()}
        );

        return rowsUpdated > 0;
    }


    // Récupérer l'identifiant unique d'un utilisateur à partir de son email.
    public int getUserId(String email) {

        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query(
                TABLE_USERS,
                new String[]{"id"},
                "email = ?",
                new String[]{email},
                null,
                null,
                null
        );

        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }

            // Retourner -1 si aucun utilisateur n'est trouvé.
            return -1;

        } finally {
            cursor.close();
        }
    }


    // =========================================================
    // 8. ENREGISTREMENT DES RÉSULTATS DES QUIZ
    // =========================================================

    public boolean saveQuizResult(String email, String category,
                                  int score, int totalQuestions) {

        SQLiteDatabase db = this.getWritableDatabase();

        // Récupérer l'identifiant de l'utilisateur connecté.
        int userId = getUserId(email);

        if (userId == -1 || totalQuestions <= 0) {
            return false;
        }

        // Obtenir la date et l'heure actuelles.
        String currentDate = new SimpleDateFormat(
                "yyyy-MM-dd HH:mm:ss",
                Locale.getDefault()
        ).format(new Date());

        ContentValues values = new ContentValues();

        values.put("userId", userId);
        values.put("category", category);
        values.put("score", score);
        values.put("totalQuestions", totalQuestions);
        values.put("date", currentDate);

        // Enregistrer le résultat dans la base de données.
        long result = db.insert(TABLE_RESULTS, null, values);

        return result != -1;
    }


    // =========================================================
    // 9. STATISTIQUES DE L'UTILISATEUR
    // =========================================================

    // Compter le nombre de quiz réalisés par un utilisateur.
    public int getQuizzesCompleted(String email) {

        SQLiteDatabase db = this.getReadableDatabase();

        int userId = getUserId(email);

        if (userId == -1) {
            return 0;
        }

        // COUNT(*) compte le nombre total de résultats enregistrés.
        Cursor cursor = db.rawQuery(
                "SELECT COUNT(*) FROM " + TABLE_RESULTS +
                        " WHERE userId = ?",
                new String[]{String.valueOf(userId)}
        );

        try {
            if (cursor.moveToFirst()) {
                return cursor.getInt(0);
            }

            return 0;

        } finally {
            cursor.close();
        }
    }


    // Calculer le meilleur pourcentage obtenu par un utilisateur.
    public int getBestScorePercentage(String email) {

        SQLiteDatabase db = this.getReadableDatabase();

        int userId = getUserId(email);

        if (userId == -1) {
            return 0;
        }

        // MAX permet de récupérer le meilleur pourcentage parmi les quiz.
        Cursor cursor = db.rawQuery(
                "SELECT MAX(score * 100.0 / totalQuestions) " +
                        "FROM " + TABLE_RESULTS +
                        " WHERE userId = ?",
                new String[]{String.valueOf(userId)}
        );

        try {
            if (cursor.moveToFirst() && !cursor.isNull(0)) {
                return (int) Math.round(cursor.getDouble(0));
            }

            return 0;

        } finally {
            cursor.close();
        }
    }


    // =========================================================
    // 10. MISE À JOUR DE LA BASE DE DONNÉES
    // =========================================================

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion,
                          int newVersion) {

        // MIGRATION VERS LA VERSION 2 :
        // Vérifier que la table des questions existe.
        if (oldVersion < 2) {

            db.execSQL("CREATE TABLE IF NOT EXISTS questions (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "category TEXT, " +
                    "question TEXT, " +
                    "answerA TEXT, " +
                    "answerB TEXT, " +
                    "answerC TEXT, " +
                    "answerD TEXT, " +
                    "correctAnswer TEXT)");

            // Réinitialiser uniquement les questions.
            // Les comptes utilisateurs et les résultats sont conservés.
            db.delete(TABLE_QUESTIONS, null, null);

            // Réinsérer les 25 questions prédéfinies.
            insertAllQuestions(db);
        }

        // MIGRATION VERS LA VERSION 3 :
        // Ajouter la table de l'historique des questions répondues.
        if (oldVersion < 3) {

            // IF NOT EXISTS évite une erreur si la table existe déjà.
            // Cette opération ne supprime aucune donnée existante.
            db.execSQL(
                    "CREATE TABLE IF NOT EXISTS answered_questions (" +
                            "userId INTEGER NOT NULL, " +
                            "questionId INTEGER NOT NULL, " +
                            "category TEXT NOT NULL, " +
                            "PRIMARY KEY(userId, questionId), " +
                            "FOREIGN KEY(userId) REFERENCES users(id), " +
                            "FOREIGN KEY(questionId) REFERENCES questions(id))"
            );
        }
    }
}
