package cl.ist.huertomvvm.ui;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import cl.ist.huertomvvm.R;
import cl.ist.huertomvvm.databinding.ActivitySensoresBinding;
import cl.ist.huertomvvm.viewmodel.SensoresViewModel;

public class SensoresActivity extends AppCompatActivity {
    private ActivitySensoresBinding binding;
    private SensoresViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySensoresBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        // Toolbar back
        binding.toolbar.setNavigationOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(SensoresViewModel.class);

        viewModel.getSensorData().observe(this, datos -> {
            if (datos != null) {
                binding.tvTemperatura.setText(String.format("%.1f °C", datos.getTemperature()));
                binding.tvHumedad.setText(String.format("%.1f %%", datos.getHumidity()));
                binding.tvTempAgua.setText(String.format("%.1f °C", datos.getWaterTemp()));
                binding.tvPh.setText(String.format("%.2f", datos.getPh()));
                binding.tvTds.setText(String.format("%.0f ppm", datos.getTds()));
                binding.tvLuz.setText(String.format("%.0f", datos.getLight()));

                // Nivel de agua con color
                if (datos.isWaterLevel()) {
                    binding.tvNivelAgua.setText("Nivel OK");
                    binding.tvNivelAgua.setTextColor(getResources().getColor(R.color.status_ok, null));
                } else {
                    binding.tvNivelAgua.setText("Nivel BAJO");
                    binding.tvNivelAgua.setTextColor(getResources().getColor(R.color.status_critical, null));
                }
            }
        });
    }
}
