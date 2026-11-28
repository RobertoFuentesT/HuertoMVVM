package cl.ist.huertomvvm.ui;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.card.MaterialCardView;
import cl.ist.huertomvvm.R;
import cl.ist.huertomvvm.databinding.ActivityAccesoBinding;
import cl.ist.huertomvvm.model.AccesoLog;
import cl.ist.huertomvvm.viewmodel.AccesoViewModel;

public class AccesoActivity extends AppCompatActivity {
    private ActivityAccesoBinding binding;
    private AccesoViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAccesoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Toolbar back
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(AccesoViewModel.class);

        viewModel.getAccesos().observe(this, lista -> {
            binding.layoutAccesos.removeAllViews();

            if (lista == null || lista.isEmpty()) {
                TextView empty = new TextView(this);
                empty.setText("No hay registros de acceso");
                empty.setTextSize(14);
                empty.setTextColor(getResources().getColor(R.color.text_hint, null));
                empty.setGravity(Gravity.CENTER);
                empty.setPadding(0, 48, 0, 0);
                binding.layoutAccesos.addView(empty);
                return;
            }

            for (AccesoLog acceso : lista) {
                MaterialCardView card = new MaterialCardView(this);
                LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                cardParams.setMargins(0, 0, 0, 12);
                card.setLayoutParams(cardParams);
                card.setRadius(16);
                card.setCardElevation(2);
                card.setContentPadding(20, 16, 20, 16);

                // Stroke color based on authorization
                if (acceso.isAutorizado()) {
                    card.setStrokeColor(getResources().getColor(R.color.status_ok, null));
                } else {
                    card.setStrokeColor(getResources().getColor(R.color.status_critical, null));
                }
                card.setStrokeWidth(2);

                LinearLayout fila = new LinearLayout(this);
                fila.setOrientation(LinearLayout.HORIZONTAL);
                fila.setGravity(Gravity.CENTER_VERTICAL);

                // LED indicator
                TextView ledIndicator = new TextView(this);
                ledIndicator.setTextSize(28);
                ledIndicator.setPadding(0, 0, 20, 0);
                if (acceso.isAutorizado()) {
                    ledIndicator.setText("🟢");
                } else {
                    ledIndicator.setText("🔴");
                }
                fila.addView(ledIndicator);

                // Info column
                LinearLayout infoLayout = new LinearLayout(this);
                infoLayout.setOrientation(LinearLayout.VERTICAL);
                infoLayout.setLayoutParams(new LinearLayout.LayoutParams(
                        0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

                TextView tvNombre = new TextView(this);
                tvNombre.setText(acceso.getNombre());
                tvNombre.setTextSize(16);
                tvNombre.setTypeface(null, Typeface.BOLD);
                tvNombre.setTextColor(getResources().getColor(R.color.text_primary, null));
                infoLayout.addView(tvNombre);

                TextView tvUid = new TextView(this);
                tvUid.setText("UID: " + acceso.getUid());
                tvUid.setTextSize(12);
                tvUid.setTextColor(getResources().getColor(R.color.text_secondary, null));
                infoLayout.addView(tvUid);

                // LED status row
                LinearLayout ledRow = new LinearLayout(this);
                ledRow.setOrientation(LinearLayout.HORIZONTAL);
                ledRow.setPadding(0, 4, 0, 0);

                TextView tvLedVerde = new TextView(this);
                tvLedVerde.setText("LED Verde: " + (acceso.isLedVerde() ? "ON" : "OFF"));
                tvLedVerde.setTextSize(11);
                tvLedVerde.setTextColor(acceso.isLedVerde()
                        ? getResources().getColor(R.color.status_ok, null)
                        : getResources().getColor(R.color.text_hint, null));
                tvLedVerde.setPadding(0, 0, 16, 0);
                ledRow.addView(tvLedVerde);

                TextView tvLedRojo = new TextView(this);
                tvLedRojo.setText("LED Rojo: " + (acceso.isLedRojo() ? "ON" : "OFF"));
                tvLedRojo.setTextSize(11);
                tvLedRojo.setTextColor(acceso.isLedRojo()
                        ? getResources().getColor(R.color.status_critical, null)
                        : getResources().getColor(R.color.text_hint, null));
                ledRow.addView(tvLedRojo);

                infoLayout.addView(ledRow);
                fila.addView(infoLayout);

                // Status badge
                TextView tvEstado = new TextView(this);
                tvEstado.setTextSize(11);
                tvEstado.setTypeface(null, Typeface.BOLD);
                tvEstado.setPadding(16, 6, 16, 6);
                if (acceso.isAutorizado()) {
                    tvEstado.setText("AUTORIZADO");
                    tvEstado.setTextColor(getResources().getColor(R.color.status_ok, null));
                } else {
                    tvEstado.setText("DENEGADO");
                    tvEstado.setTextColor(getResources().getColor(R.color.status_critical, null));
                }
                fila.addView(tvEstado);

                card.addView(fila);

                // Timestamp below the card content
                TextView tvFecha = new TextView(this);
                tvFecha.setText(acceso.getTimestamp());
                tvFecha.setTextSize(11);
                tvFecha.setTextColor(getResources().getColor(R.color.text_hint, null));
                tvFecha.setPadding(0, 4, 0, 0);

                LinearLayout cardWrapper = new LinearLayout(this);
                cardWrapper.setOrientation(LinearLayout.VERTICAL);
                LinearLayout.LayoutParams wrapperParams = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT);
                wrapperParams.setMargins(0, 0, 0, 8);
                cardWrapper.setLayoutParams(wrapperParams);
                cardWrapper.addView(card);
                cardWrapper.addView(tvFecha);

                binding.layoutAccesos.addView(cardWrapper);
            }
        });
    }
}
