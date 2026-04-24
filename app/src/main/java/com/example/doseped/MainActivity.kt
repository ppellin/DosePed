// App profissional - Calculadora de Dose Pediátrica
// Tecnologias: Kotlin + Material Design

// MainActivity.kt
package com.example.doseped

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                DoseCalculatorScreen()
            }
        }
    }
}

@Composable
fun DoseCalculatorScreen() {
    var peso by remember { mutableStateOf("") }
    var dose by remember { mutableStateOf("") }
    var concentracao by remember { mutableStateOf("") }
    var frequencia by remember { mutableStateOf("") }
    var dias by remember { mutableStateOf("") }

    var resultado by remember { mutableStateOf("Preencha todos os campos para ver o cálculo.") }

    // Efeito para calcular automaticamente sempre que qualquer campo mudar
    LaunchedEffect(peso, dose, concentracao, frequencia, dias) {
        try {
            val pesoKg = peso.toDoubleOrNull()
            val doseMgKgDia = dose.toDoubleOrNull()
            val concMgMl = concentracao.toDoubleOrNull()
            val freqDia = frequencia.toDoubleOrNull() ?: 1.0
            val diasTrat = dias.toDoubleOrNull() ?: 1.0

            if (pesoKg != null && doseMgKgDia != null && concMgMl != null && pesoKg > 0 && doseMgKgDia > 0 && concMgMl > 0) {
                val totalMgDia = pesoKg * doseMgKgDia
                val totalMlDia = totalMgDia / concMgMl
                val mlPorDose = totalMlDia / freqDia
                val totalTratamentoMl = totalMlDia * diasTrat

                val posologiaStr = if (freqDia.toInt() == 1) "1 vez ao dia" else "${freqDia.toInt()} vezes ao dia"
                val diasStr = if (diasTrat.toInt() == 1) "1 dia" else "${diasTrat.toInt()} dias"

                resultado = """
Total diário: %.2f mg
Total diário: %.2f mL
Por dose: %.2f mL
Total tratamento: %.2f mL

Prescrição sugerida:
Tomar %.2f mL, por via oral, $posologiaStr durante $diasStr.
                """.trimIndent().format(totalMgDia, totalMlDia, mlPorDose, totalTratamentoMl, mlPorDose)
            } else {
                resultado = "Preencha todos os campos com valores válidos para calcular."
            }
        } catch (e: Exception) {
            resultado = "Verifique os dados inseridos."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Calculadora Pediátrica", fontSize = 22.sp, fontWeight = FontWeight.Bold)

        InputField("Peso (Kg)", peso, ImeAction.Next) { peso = it }
        InputField("Dose (mg/Kg/dia)", dose, ImeAction.Next) { dose = it }
        InputField("Concentração (mg/mL)", concentracao, ImeAction.Next) { concentracao = it }
        InputField("Vezes ao dia", frequencia, ImeAction.Next) { frequencia = it }
        InputField("Dias de tratamento", dias, ImeAction.Done) { dias = it }

        Spacer(modifier = Modifier.height(8.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(6.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Text(
                text = resultado,
                modifier = Modifier.padding(16.dp),
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        // Botão de limpar campos (opcional, já que o cálculo é automático)
        OutlinedButton(
            onClick = {
                peso = ""; dose = ""; concentracao = ""; frequencia = ""; dias = ""
            },
            modifier = Modifier.align(Alignment.End)
        ) {
            Text("Limpar Campos")
        }

        Spacer(modifier = Modifier.weight(1f))

        Text(
            text = "Este aplicativo é apenas uma ferramenta de apoio ao cálculo de doses. A avaliação clínica, o julgamento profissional, a prescrição e a conferência final devem ser sempre realizadas e validadas pelo profissional responsável pelo atendimento.",
            fontSize = 12.sp,
            lineHeight = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
        )

        Text(
            text = "Aplicativo desenvolvido por Paulo Pellin com auxílio de IA.",
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )
    }
}

@Composable
fun InputField(label: String, value: String, imeAction: ImeAction, onChange: (String) -> Unit) {
    OutlinedTextField(
        value = value,
        onValueChange = { input ->
            val filtered = input.replace(',', '.')
            if (filtered.isEmpty() || filtered.matches(Regex("""^\d*\.?\d*$"""))) {
                onChange(filtered)
            }
        },
        label = { Text(label) },
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Decimal,
            imeAction = imeAction
        ),
        singleLine = true
    )
}
