package cl.ist.huertomvvm.ui;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import cl.ist.huertomvvm.data.HuertoRepository;
import cl.ist.huertomvvm.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private boolean observerRegistered = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Cargar última IP usada
        SharedPreferences prefs = getSharedPreferences("huerto_prefs", MODE_PRIVATE);
        String lastIp = prefs.getString("last_broker_ip", "192.168.1.100");
        binding.etBrokerIp.setText(lastIp);

        binding.btnConectar.setOnClickListener(v -> conectar());
    }

    private void conectar() {
        String ip = binding.etBrokerIp.getText().toString().trim();
        if (ip.isEmpty()) {
            Toast.makeText(this, "Ingresa la IP del broker", Toast.LENGTH_SHORT).show();
            return;
        }

        // Guardar IP
        getSharedPreferences("huerto_prefs", MODE_PRIVATE)
                .edit().putString("last_broker_ip", ip).apply();

        binding.progressBar.setVisibility(View.VISIBLE);
        binding.btnConectar.setEnabled(false);
        binding.tvEstadoConexion.setText("Conectando a " + ip + "...");
        binding.tvEstadoConexion.setVisibility(View.VISIBLE);

        HuertoRepository repo = HuertoRepository.getInstance();
        repo.conectar(ip, 1883);

        // Evitar observers duplicados
        if (!observerRegistered) {
            observerRegistered = true;
            repo.getConnected().observe(this, conectado -> {
                if (conectado) {
                    Toast.makeText(this, "¡Conectado al huerto!", Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(this, DashboardActivity.class));
                    finish();
                } else {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.btnConectar.setEnabled(true);
                    binding.tvEstadoConexion.setText("No se pudo conectar. Verifica la IP.");
                }
            });
        }
    }
}
