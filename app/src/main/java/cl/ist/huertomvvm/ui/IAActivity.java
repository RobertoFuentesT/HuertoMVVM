package cl.ist.huertomvvm.ui;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import cl.ist.huertomvvm.R;
import cl.ist.huertomvvm.databinding.ActivityIaBinding;
import cl.ist.huertomvvm.ia.Recomendacion;
import cl.ist.huertomvvm.viewmodel.IAViewModel;
import java.util.List;

public class IAActivity extends AppCompatActivity {
    private ActivityIaBinding binding;
    private IAViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityIaBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        viewModel = new ViewModelProvider(this).get(IAViewModel.class);

        // Toolbar
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        // Tabs
        binding.tabLayout.addOnTabSelectedListener(new com.google.android.material.tabs.TabLayout.OnTabSelectedListener() {
            @Override public void onTabSelected(com.google.android.material.tabs.TabLayout.Tab tab) {
                binding.viewFlipper.setDisplayedChild(tab.getPosition());
            }
            @Override public void onTabUnselected(com.google.android.material.tabs.TabLayout.Tab tab) {}
            @Override public void onTabReselected(com.google.android.material.tabs.TabLayout.Tab tab) {}
        });

        // Botón enviar mensaje
        binding.btnEnviar.setOnClickListener(v -> {
            String msg = binding.etMensaje.getText().toString().trim();
            if (!msg.isEmpty()) {
                viewModel.enviarMensaje(msg);
                binding.etMensaje.setText("");
            }
        });

        // Toggle modo automático
        binding.switchAuto.setChecked(viewModel.isModoAutomatico());
        binding.switchAuto.setOnCheckedChangeListener((btn, checked) -> {
            viewModel.toggleModoAutomatico();
            Toast.makeText(this,
                    checked ? "Modo automático activado" : "Modo automático desactivado",
                    Toast.LENGTH_SHORT).show();
        });

        // Observar mensajes del chat
        viewModel.getMensajes().observe(this, mensajes -> {
            binding.layoutChat.removeAllViews();
            if (mensajes != null) {
                for (IAViewModel.MensajeChat msg : mensajes) {
                    addChatBubble(msg.getTexto(), msg.isEsUsuario());
                }
            }
            // Scroll al final
            binding.scrollChat.post(() ->
                    binding.scrollChat.fullScroll(ScrollView.FOCUS_DOWN));
        });

        // Observar recomendaciones
        viewModel.getRecomendaciones().observe(this, recs -> {
            binding.layoutRecomendaciones.removeAllViews();
            if (recs != null) {
                for (Recomendacion rec : recs) {
                    addRecomendacionCard(rec);
                }
            }
        });

        // Observar acciones automáticas
        viewModel.getAccionesAuto().observe(this, acciones -> {
            if (acciones != null && !acciones.isEmpty()) {
                StringBuilder sb = new StringBuilder("🤖 Acciones automáticas:\n");
                for (String a : acciones) sb.append("• ").append(a).append("\n");
                Toast.makeText(this, sb.toString(), Toast.LENGTH_LONG).show();
            }
        });

        // Mensaje de bienvenida
        if (viewModel.getMensajes().getValue() == null || viewModel.getMensajes().getValue().isEmpty()) {
            viewModel.enviarMensaje("ayuda");
        }
    }

    private void addChatBubble(String text, boolean isUser) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(isUser ? 120 : 16, 8, isUser ? 16 : 120, 8);
        card.setLayoutParams(params);
        card.setRadius(24);
        card.setCardElevation(2);
        card.setContentPadding(24, 16, 24, 16);

        if (isUser) {
            card.setCardBackgroundColor(getResources().getColor(R.color.primary, null));
        } else {
            card.setCardBackgroundColor(getResources().getColor(R.color.card_ia, null));
        }

        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(14);
        tv.setTextColor(isUser ? Color.WHITE : getResources().getColor(R.color.text_primary, null));

        card.addView(tv);

        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        wrapper.setGravity(isUser ? Gravity.END : Gravity.START);
        wrapper.addView(card);

        binding.layoutChat.addView(wrapper);
    }

    private void addRecomendacionCard(Recomendacion rec) {
        MaterialCardView card = new MaterialCardView(this);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        params.setMargins(0, 0, 0, 12);
        card.setLayoutParams(params);
        card.setRadius(12);
        card.setCardElevation(2);
        card.setContentPadding(20, 16, 20, 16);

        // Color según nivel
        int strokeColor;
        String emoji;
        switch (rec.getNivel()) {
            case CRITICO:
                strokeColor = 0xFFE53935;
                emoji = "🔴";
                break;
            case ADVERTENCIA:
                strokeColor = 0xFFFFA726;
                emoji = "🟡";
                break;
            case OK:
                strokeColor = 0xFF43A047;
                emoji = "🟢";
                break;
            default:
                strokeColor = 0xFF42A5F5;
                emoji = "🔵";
        }
        card.setStrokeColor(strokeColor);
        card.setStrokeWidth(2);

        LinearLayout content = new LinearLayout(this);
        content.setOrientation(LinearLayout.VERTICAL);

        TextView tvTitulo = new TextView(this);
        tvTitulo.setText(emoji + " " + rec.getTitulo());
        tvTitulo.setTextSize(15);
        tvTitulo.setTypeface(null, Typeface.BOLD);
        tvTitulo.setTextColor(getResources().getColor(R.color.text_primary, null));
        content.addView(tvTitulo);

        TextView tvDesc = new TextView(this);
        tvDesc.setText(rec.getDescripcion());
        tvDesc.setTextSize(13);
        tvDesc.setTextColor(getResources().getColor(R.color.text_secondary, null));
        tvDesc.setPadding(0, 8, 0, 0);
        content.addView(tvDesc);

        // Botón de acción si tiene topic
        if (rec.tieneAccion()) {
            MaterialButton btnAccion = new MaterialButton(this, null,
                    com.google.android.material.R.attr.materialButtonOutlinedStyle);
            btnAccion.setText("Ejecutar");
            btnAccion.setTextSize(12);
            LinearLayout.LayoutParams btnParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            btnParams.topMargin = 12;
            btnAccion.setLayoutParams(btnParams);
            btnAccion.setOnClickListener(v -> {
                viewModel.ejecutarAccion(rec.getTopicAccion());
                Toast.makeText(this, "Comando enviado", Toast.LENGTH_SHORT).show();
            });
            content.addView(btnAccion);
        }

        card.addView(content);
        binding.layoutRecomendaciones.addView(card);
    }
}
