package cl.temuco.farmaturnotemuco;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptador personalizado para la lista de Farmacias de Turno.
 */
public class FarmaciaAdapter extends BaseAdapter {
    private final Context context;
    private List<Farmacia> originalList;
    private final List<Farmacia> filteredList;

    public FarmaciaAdapter(Context context, List<Farmacia> list) {
        this.context = context;
        this.originalList = list;
        this.filteredList = new ArrayList<>(list);
    }

    @Override
    public int getCount() {
        return filteredList.size();
    }

    @Override
    public Object getItem(int position) {
        return filteredList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_farmacia, parent, false);
        }

        final Farmacia farmacia = filteredList.get(position);

        TextView tvNombre = convertView.findViewById(R.id.tv_local_nombre);
        TextView tvComuna = convertView.findViewById(R.id.tv_comuna);
        TextView tvDireccion = convertView.findViewById(R.id.tv_direccion);
        TextView tvHorario = convertView.findViewById(R.id.tv_horario);
        Button btnLlamar = convertView.findViewById(R.id.btn_llamar);
        Button btnDirigirse = convertView.findViewById(R.id.btn_dirigirse);

        tvNombre.setText(farmacia.getNombre());
        tvComuna.setText("Comuna: " + farmacia.getComuna());
        tvDireccion.setText(farmacia.getDireccion());
        tvHorario.setText("Apertura: " + farmacia.getHoraApertura() + " | Cierre: " + farmacia.getHoraCierre());

        // Lógica botón Llamar (#4682B4)
        btnLlamar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String telefono = farmacia.getTelefono().trim();
                if (!telefono.isEmpty()) {
                    try {
                        Intent intent = new Intent(Intent.ACTION_DIAL);
                        intent.setData(Uri.parse("tel:" + telefono));
                        context.startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(context, "No se pudo iniciar la llamada: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(context, "Teléfono no disponible", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Lógica botón Dirigirse (#4682B4)
        btnDirigirse.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String lat = farmacia.getLatitud().trim();
                String lng = farmacia.getLongitud().trim();
                if (!lat.isEmpty() && !lng.isEmpty()) {
                    try {
                        // Intent geográfico estándar
                        Uri gmmIntentUri = Uri.parse("geo:" + lat + "," + lng + "?q=" + Uri.encode(farmacia.getNombre() + ", " + farmacia.getDireccion()));
                        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                        
                        // Intentar con Google Maps si está instalado, sino abrir cualquier visor compatible
                        mapIntent.setPackage("com.google.android.apps.maps");
                        if (mapIntent.resolveActivity(context.getPackageManager()) != null) {
                            context.startActivity(mapIntent);
                        } else {
                            Intent fallbackIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("geo:" + lat + "," + lng + "?q=" + Uri.encode(farmacia.getNombre())));
                            context.startActivity(fallbackIntent);
                        }
                    } catch (Exception e) {
                        // En caso de que no haya ninguna app de mapas
                        try {
                            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=" + lat + "," + lng));
                            context.startActivity(browserIntent);
                        } catch (Exception ex) {
                            Toast.makeText(context, "No se pudo abrir el mapa", Toast.LENGTH_SHORT).show();
                        }
                    }
                } else {
                    Toast.makeText(context, "Ubicación del local no disponible en lat/long", Toast.LENGTH_SHORT).show();
                }
            }
        });

        return convertView;
    }

    /**
     * Filtra la lista en tiempo real basada en el nombre de la farmacia.
     */
    public void filter(String query) {
        filteredList.clear();
        if (query == null || query.trim().isEmpty()) {
            filteredList.addAll(originalList);
        } else {
            String lowerQuery = query.toLowerCase().trim();
            for (Farmacia f : originalList) {
                if (f.getNombre().toLowerCase().contains(lowerQuery)) {
                    filteredList.add(f);
                }
            }
        }
        notifyDataSetChanged();
    }

    /**
     * Actualiza la lista original y la refresca.
     */
    public void updateList(List<Farmacia> newList) {
        this.originalList = newList;
        this.filteredList.clear();
        this.filteredList.addAll(newList);
        notifyDataSetChanged();
    }
}
