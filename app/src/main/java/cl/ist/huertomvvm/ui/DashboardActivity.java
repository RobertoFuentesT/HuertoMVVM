package cl.ist.huertomvvm.ui;

import android.content.Intent;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import cl.ist.huertomvvm.data.HuertoRepository;
import cl.ist.huertomvvm.databinding.ActivityDashboardBinding;

public class DashboardActivity extends AppCompatActivity {
    private ActivityDashboardBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        HuertoRepository repo = HuertoRepository.getInstance();

        // Observar datos de sensores para el resumen rápido
        repo.getSensorData().observe(this, datos -> {
            if (datos != null) {
                binding.tvMiniTemp.setText(String.format("%.1f°C", datos.getTemperature()));
                binding.tvMiniPh.setText(String.format("%.1f", datos.getPh()));
                binding.tvMiniTds.setText(String.format("%d", (int) datos.getTds()));
                binding.tvResumen.setText("Sensores activos • Última lectura recibida");
            }
        });

        // Observar conexión
        repo.getConnected().observe(this, conectado -> {
            binding.tvEstado.setText(conectado ? "Conectado" : "Desconectado");
            binding.tvEstado.setTextColor(getResources().getColor(
                    conectado ? cl.ist.huertomvvm.R.color.status_ok : cl.ist.huertomvvm.R.color.status_critical, null));
        });

        // Navegación
        binding.btnSensores.setOnClickListener(v ->
                startActivity(new Intent(this, SensoresActivity.class)));

        binding.btnControl.setOnClickListener(v ->
                startActivity(new Intent(this, ControlActivity.class)));

        binding.btnAcceso.setOnClickListener(v ->
                startActivity(new Intent(this, AccesoActivity.class)));

        binding.btnIA.setOnClickListener(v ->
                startActivity(new Intent(this, IAActivity.class)));

        binding.btnDesconectar.setOnClickListener(v -> {
            repo.desconectar();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
