package cl.ist.huertomvvm.ui;

import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import cl.ist.huertomvvm.R;
import cl.ist.huertomvvm.databinding.ActivityControlBinding;
import cl.ist.huertomvvm.model.ActuadorState;
import cl.ist.huertomvvm.viewmodel.ControlViewModel;

public class ControlActivity extends AppCompatActivity {
    private ActivityControlBinding binding;
    private ControlViewModel viewModel;

    private static final String[] EMOJIS = {"💧", "⬆️", "⬇️", "🧪", "🌀", "💡", "📦"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityControlBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Toolbar back
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(ControlViewModel.class);

        viewModel.getActuadores().observe(this, actuadores -> {
            binding.layoutActuadores.removeAllViews();

            if (actuadores != null) {
                for (int i = 0; i < actuadores.size(); i++) {
                    ActuadorState act = actuadores.get(i);
                    final int index = i;
                    String emoji = i < EMOJIS.length ? EMOJIS[i] : "⚙️";

                    MaterialCardView card = new MaterialCardView(this);
                    LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                            LinearLayout.LayoutParams.MATCH_PARENT,
                            LinearLayout.LayoutParams.WRAP_CONTENT);
                    cardParams.setMargins(0, 0, 0, 12);
                    card.setLayoutParams(cardParams);
                    card.setRadius(16);
                    card.setCardElevation(2);
                    card.setContentPadding(24, 20, 24, 20);

                    LinearLayout fila = new LinearLayout(this);
                    fila.setOrientation(LinearLayout.HORIZONTAL);
                    fila.setGravity(Gravity.CENTER_VERTICAL);

                    // Emoji
                    TextView tvEmoji = new TextView(this);
                    tvEmoji.setText(emoji);
                    tvEmoji.setTextSize(24);
                    tvEmoji.setPadding(0, 0, 20, 0);
                    fila.addView(tvEmoji);

                    // Name + status
                    LinearLayout infoLayout = new LinearLayout(this);
                    infoLayout.setOrientation(LinearLayout.VERTICAL);
                    infoLayout.setLayoutParams(new LinearLayout.LayoutParams(
                            0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));

                    TextView nombre = new TextView(this);
                    nombre.setText(act.getNombre());
                    nombre.setTextSize(16);
                    nombre.setTypeface(null, Typeface.BOLD);
                    nombre.setTextColor(getResources().getColor(R.color.text_primary, null));
                    infoLayout.addView(nombre);

                    TextView estado = new TextView(this);
                    estado.setText(act.isEncendido() ? "Encendido" : "Apagado");
                    estado.setTextSize(12);
                    estado.setTextColor(act.isEncendido()
                            ? getResources().getColor(R.color.status_ok, null)
                            : getResources().getColor(R.color.text_hint, null));
                    infoLayout.addView(estado);

                    fila.addView(infoLayout);

                    // Switch
                    SwitchMaterial toggle = new SwitchMaterial(this);
                    toggle.setChecked(act.isEncendido());
                    toggle.setOnCheckedChangeListener((btn, checked) -> {
                        viewModel.toggleActuador(index);
                    });
                    fila.addView(toggle);

                    card.addView(fila);
                    binding.layoutActuadores.addView(card);
                }
            }
        });
    }
}
