package cl.temuco.farmaturnotemuco;

import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Pantalla Principal (MainActivity) de la aplicación FarmaTurno Temuco.
 * Consume la API REST del MINSAL, filtra por TEMUCO, e implementa búsqueda en tiempo real.
 */
public class MainActivity extends AppCompatActivity {

    private static final String API_URL = "https://midas.minsal.cl/farmacia_v2/WS/getLocalesTurnos.php";

    private EditText etSearch;
    private ListView lvFarmacias;
    private ProgressBar pbMain;
    private LinearLayout layoutError;
    private TextView tvErrorMsg;
    private Button btnRetryConn;

    private List<Farmacia> farmaciasList;
    private FarmaciaAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Instanciar elementos de UI
        etSearch = findViewById(R.id.et_search);
        lvFarmacias = findViewById(R.id.lv_farmacias);
        pbMain = findViewById(R.id.pb_main);
        layoutError = findViewById(R.id.layout_error);
        tvErrorMsg = findViewById(R.id.tv_error_msg);
        btnRetryConn = findViewById(R.id.btn_retry_conn);
        ImageButton btnLogout = findViewById(R.id.btn_logout);

        farmaciasList = new ArrayList<>();

        // Botón de reintento en caso de error de red
        btnRetryConn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                cargarDatos();
            }
        });

        // Botón cerrar sesión (Firebase Sign Out)
        btnLogout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FirebaseAuth.getInstance().signOut();
                Toast.makeText(MainActivity.this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            }
        });

        // Buscador interactivo en tiempo real (TextWatcher)
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (adapter != null) {
                    adapter.filter(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });

        // Cargar datos al iniciar
        cargarDatos();
    }

    /**
     * Valida el estado de conexión a Internet.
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
     * Inicia el proceso de descarga de información desde la API en segundo plano.
     */
    private void cargarDatos() {
        if (!tieneConexionInternet()) {
            pbMain.setVisibility(View.GONE);
            lvFarmacias.setVisibility(View.GONE);
            layoutError.setVisibility(View.VISIBLE);
            tvErrorMsg.setText(R.string.no_internet_msg);
            return;
        }

        // Mostrar cargando, ocultar listas y errores
        pbMain.setVisibility(View.VISIBLE);
        layoutError.setVisibility(View.GONE);
        lvFarmacias.setVisibility(View.GONE);

        // Hilo secundario para petición HTTP segura sin bloquear el hilo principal
        ExecutorService executor = Executors.newSingleThreadExecutor();
        Handler handler = new Handler(Looper.getMainLooper());

        executor.execute(new Runnable() {
            @Override
            public void run() {
                final String jsonResult = descargarJson(API_URL);

                handler.post(new Runnable() {
                    @Override
                    public void run() {
                        pbMain.setVisibility(View.GONE);
                        if (jsonResult != null) {
                            procesarJson(jsonResult);
                        } else {
                            lvFarmacias.setVisibility(View.GONE);
                            layoutError.setVisibility(View.VISIBLE);
                            tvErrorMsg.setText("Error al descargar los turnos. Intente de nuevo.");
                        }
                    }
                });
            }
        });
    }

    /**
     * Realiza la petición GET HTTP y retorna la respuesta cruda en String.
     */
    private String descargarJson(String urlString) {
        HttpURLConnection urlConnection = null;
        BufferedReader reader = null;
        try {
            URL url = new URL(urlString);
            urlConnection = (HttpURLConnection) url.openConnection();
            urlConnection.setRequestMethod("GET");
            urlConnection.setConnectTimeout(10000); // 10 segundos de timeout
            urlConnection.setReadTimeout(10000);

            // Cabecera User-Agent para evitar posibles filtros de seguridad del servidor gubernamental
            urlConnection.setRequestProperty("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                    "AppleWebKit/537.36 (KHTML, like Gecko) Chrome/91.0.4472.124 Safari/537.36");

            int responseCode = urlConnection.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) {
                InputStream inputStream = urlConnection.getInputStream();
                StringBuilder builder = new StringBuilder();
                reader = new BufferedReader(new InputStreamReader(inputStream));
                String line;
                while ((line = reader.readLine()) != null) {
                    builder.append(line);
                }
                return builder.toString();
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (urlConnection != null) {
                urlConnection.disconnect();
            }
            try {
                if (reader != null) {
                    reader.close();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        return null;
    }

    /**
     * Parsea la respuesta JSON de la API y filtra estrictamente por comuna "TEMUCO".
     */
    private void procesarJson(String rawJson) {
        List<Farmacia> listTemp = new ArrayList<>();
        try {
            JSONArray jsonArray = new JSONArray(rawJson);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);

                String comuna = obj.optString("comuna_nombre", "").trim();

                // Filtrado estricto idéntico por comuna "TEMUCO" (sin importar mayúsculas/minúsculas)
                if (comuna.equalsIgnoreCase("TEMUCO")) {
                    String id = obj.optString("local_id", "");
                    String nombre = obj.optString("local_nombre", "");
                    String direccion = obj.optString("local_direccion", "");
                    String apertura = obj.optString("funcionamiento_hora_apertura", "");
                    String cierre = obj.optString("funcionamiento_hora_cierre", "");
                    String telefono = obj.optString("local_telefono", "");
                    String lat = obj.optString("local_lat", "");
                    String lng = obj.optString("local_lng", "");

                    Farmacia farmacia = new Farmacia(id, nombre, comuna, direccion, apertura, cierre, telefono, lat, lng);
                    listTemp.add(farmacia);
                }
            }

            if (listTemp.isEmpty()) {
                lvFarmacias.setVisibility(View.GONE);
                layoutError.setVisibility(View.VISIBLE);
                tvErrorMsg.setText("No hay farmacias de turno registradas hoy para TEMUCO.");
            } else {
                layoutError.setVisibility(View.GONE);
                lvFarmacias.setVisibility(View.VISIBLE);

                farmaciasList.clear();
                farmaciasList.addAll(listTemp);

                // Inicializar o refrescar el adaptador
                if (adapter == null) {
                    adapter = new FarmaciaAdapter(MainActivity.this, farmaciasList);
                    lvFarmacias.setAdapter(adapter);
                } else {
                    adapter.updateList(farmaciasList);
                }
                
                // Aplicar filtro si ya hay texto escrito en el buscador
                String query = etSearch.getText().toString();
                if (!query.isEmpty() && adapter != null) {
                    adapter.filter(query);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            lvFarmacias.setVisibility(View.GONE);
            layoutError.setVisibility(View.VISIBLE);
            tvErrorMsg.setText("Error al procesar la información de farmacias.");
        }
    }
}
