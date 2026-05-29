package cl.temuco.farmaturnotemuco;

import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * Pantalla de carga (Splash) que valida la conexión a Internet.
 */
public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY_MS = 2500;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        // Retardo estipulado de 2.5 segundos para mostrar la marca
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                validarConexionYProceder();
            }
        }, SPLASH_DELAY_MS);
    }

    /**
     * Valida el estado de conexión de red actual.
     */
    private boolean tieneConexionInternet() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null) {
            NetworkInfo activeNetwork = cm.getActiveNetworkInfo();
            return activeNetwork != null && activeNetwork.isConnected();
        }
        return false;
    }

    /**
     * Ejecuta el flujo según el estado de la conexión a internet.
     */
    private void validarConexionYProceder() {
        if (tieneConexionInternet()) {
            // Con conexión: redirigir a LoginActivity
            Intent intent = new Intent(SplashActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        } else {
            // Sin conexión: mostrar AlertDialog estético con MaterialAlertDialogBuilder
            mostrarDialogoSinConexion();
        }
    }

    /**
     * Muestra una ventana de diálogo de alerta con opción de reintento.
     */
    private void mostrarDialogoSinConexion() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.no_internet_title)
                .setMessage(R.string.no_internet_msg)
                .setCancelable(false)
                .setPositiveButton(R.string.btn_retry, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        dialog.dismiss();
                        validarConexionYProceder();
                    }
                })
                .setNegativeButton(R.string.btn_exit, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        finish();
                    }
                })
                .show();
    }
}
