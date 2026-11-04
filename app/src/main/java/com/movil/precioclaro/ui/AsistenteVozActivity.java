package com.movil.precioclaro.ui;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.speech.RecognitionListener;
import android.speech.RecognizerIntent;
import android.speech.SpeechRecognizer;
import android.speech.tts.TextToSpeech;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.lifecycle.ViewModelProvider;

import com.movil.precioclaro.data.entity.Producto;
import com.movil.precioclaro.databinding.ActivityAsistenteBinding;
import com.movil.precioclaro.viewmodel.ProductoViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AsistenteVozActivity extends AppCompatActivity {

    private ActivityAsistenteBinding binding;
    private SpeechRecognizer speechRecognizer;
    private TextToSpeech textToSpeech;
    private List<Producto> listaProductos = new ArrayList<>();
    private static final int RECORD_AUDIO_CODE = 202;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityAsistenteBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        ProductoViewModel viewModel = new ViewModelProvider(this).get(ProductoViewModel.class);
        viewModel.getAllProductos().observe(this, productos -> this.listaProductos = productos);

        textToSpeech = new TextToSpeech(this, status -> {
            if (status != TextToSpeech.ERROR) {
                textToSpeech.setLanguage(new Locale("es", "ES"));
            }
        });

        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.RECORD_AUDIO}, RECORD_AUDIO_CODE);
        } else {
            inicializarReconocimientoVoz();
        }

        binding.btnHablar.setOnClickListener(v -> escucharComando());
    }

    private void inicializarReconocimientoVoz() {
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this);
        speechRecognizer.setRecognitionListener(new RecognitionListener() {
            @Override
            public void onReadyForSpeech(Bundle params) {
                binding.tvUserSpeech.setText("Escuchando tu voz...");
            }

            @Override
            public void onBeginningOfSpeech() {}

            @Override
            public void onRmsChanged(float rmsdB) {}

            @Override
            public void onBufferReceived(byte[] buffer) {}

            @Override
            public void onEndOfSpeech() {}

            @Override
            public void onError(int error) {
                binding.tvUserSpeech.setText("No se entendió el comando. Vuelve a intentar.");
            }

            @Override
            public void onResults(Bundle results) {
                ArrayList<String> matches = results.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION);
                if (matches != null && !matches.isEmpty()) {
                    String consulta = matches.get(0);
                    binding.tvUserSpeech.setText("Tú: " + consulta);
                    procesarComandoVoz(consulta);
                }
            }

            @Override
            public void onPartialResults(Bundle partialResults) {}

            @Override
            public void onEvent(int eventType, Bundle params) {}
        });
    }

    private void escucharComando() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-ES");
        if (speechRecognizer != null) {
            speechRecognizer.startListening(intent);
        }
    }

    private void procesarComandoVoz(String comando) {
        String comandoLower = comando.toLowerCase();
        String respuesta = "Disculpa, no encontré información para esa consulta.";

        if (comandoLower.contains("vence") || comandoLower.contains("vencer") || comandoLower.contains("vencimiento")) {
            int vencidos = 0;
            StringBuilder sb = new StringBuilder("Productos por vencer: ");
            for (Producto p : listaProductos) {
                if (p.getEstadoAlerta() > 0) {
                    vencidos++;
                    sb.append(p.getNombre()).append(", ");
                }
            }
            if (vencidos > 0) {
                respuesta = sb.toString();
            } else {
                respuesta = "Excelente noticia. No tienes productos próximos a vencer esta semana.";
            }
        } else {
            for (Producto p : listaProductos) {
                if (comandoLower.contains(p.getNombre().toLowerCase()) ||
                        p.getNombre().toLowerCase().contains(comandoLower)) {
                    respuesta = String.format(Locale.getDefault(),
                            "El producto %s cuesta %.2f bolivianos.",
                            p.getNombre(), p.getPrecioActual());
                    break;
                }
            }
        }

        binding.tvAiResponse.setText("Asistente: " + respuesta);
        textToSpeech.speak(respuesta, TextToSpeech.QUEUE_FLUSH, null, null);
    }

    @Override
    protected void onDestroy() {
        if (textToSpeech != null) {
            textToSpeech.stop();
            textToSpeech.shutdown();
        }
        if (speechRecognizer != null) {
            speechRecognizer.destroy();
        }
        super.onDestroy();
    }
}
