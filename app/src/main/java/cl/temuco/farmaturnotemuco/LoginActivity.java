package cl.temuco.farmaturnotemuco;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;

/**
 * Pantalla de inicio de sesión (Login) integrada con Firebase Auth.
 */
public class LoginActivity extends AppCompatActivity {

    private TextInputEditText etEmail;
    private TextInputEditText etPassword;
    private Button btnLogin;
    private ProgressBar pbLogin;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Inicializar Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Si el usuario ya está autenticado, pasa directo a la MainActivity
        if (mAuth.getCurrentUser() != null) {
            redirigirAMain();
            return;
        }

        // Vincular componentes del XML
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login_submit);
        pbLogin = findViewById(R.id.pb_login);

        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intentarIngreso();
            }
        });
    }

    /**
     * Valida los campos y ejecuta la autenticación en Firebase.
     */
    private void intentarIngreso() {
        if (etEmail.getText() == null || etPassword.getText() == null) return;
        
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        // Validaciones previas de formato de campos
        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Ingrese un correo válido");
            etEmail.requestFocus();
            return;
        }

        if (password.isEmpty() || password.length() < 6) {
            etPassword.setError("La contraseña debe tener al menos 6 caracteres");
            etPassword.requestFocus();
            return;
        }

        // Mostrar barra de progreso y deshabilitar botón
        pbLogin.setVisibility(View.VISIBLE);
        btnLogin.setEnabled(false);

        // Conectar con Firebase Auth
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        pbLogin.setVisibility(View.GONE);
                        btnLogin.setEnabled(true);

                        if (task.isSuccessful()) {
                            // Éxito: Redirigir a la MainActivity
                            Toast.makeText(LoginActivity.this, "¡Ingreso exitoso!", Toast.LENGTH_SHORT).show();
                            redirigirAMain();
                        } else {
                            // Error: Mostrar mensaje claro
                            String excepcion = task.getException() != null ? task.getException().getMessage() : "";
                            Toast.makeText(LoginActivity.this, 
                                    getString(R.string.error_login_failed) + "\n" + excepcion, 
                                    Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    /**
     * Redirige hacia la pantalla principal y finaliza la actual.
     */
    private void redirigirAMain() {
        Intent intent = new Intent(LoginActivity.this, MainActivity.class);
        startActivity(intent);
        finish();
    }
}
