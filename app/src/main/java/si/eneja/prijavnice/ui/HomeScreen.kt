package si.eneja.prijavnice.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import si.eneja.prijavnice.AppViewModel
import si.eneja.prijavnice.PILE
import si.eneja.prijavnice.Screen
import si.eneja.prijavnice.core.SortPlan

/** Največ pomožnih kupčkov hkrati na mizi za trenutno slikani kupček (null = še računam). */
@Composable
fun rememberPeakPiles(vm: AppViewModel): SortPlan? {
    val s by vm.session.collectAsState()
    val plan by produceState<SortPlan?>(null, s.forms, s.sortBySurname) {
        value = if (s.forms.isEmpty()) null else vm.planFor()
    }
    return plan
}

@Composable
fun HomeScreen(vm: AppViewModel) {
    val s by vm.session.collectAsState()
    val n = s.forms.size
    val plan = rememberPeakPiles(vm)
    val step = s.sortStep[PILE] ?: 0
    var confirmNew by remember { mutableStateOf(false) }

    Page("Prijavnice", onBack = null) { pad ->
        Column(
            Modifier
                .padding(pad)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
        ) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Slikanih prijavnic: $n", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    if (n > 0) {
                        if (plan != null) {
                            Text(
                                "Največ kupčkov hkrati: ${plan.peakPiles}",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Blue,
                            )
                            Text(
                                "(pomožni kupčki 1–${plan.peakPiles}, poleg tega še slikani kup in končni kup) · ${plan.moves.size} korakov",
                                fontSize = 14.sp,
                                color = Color(0xFF444444),
                            )
                        } else {
                            Text("Računam število kupčkov …", fontSize = 14.sp, color = Color.Gray)
                        }
                    }
                }
            }

            BigStep(
                "1. Slikaj kupček",
                "Kupček enega programa slikaj list za listom. Vsak slikan list položi z obrazom navzgor NA VRH novega kupa.",
            ) { vm.screen = Screen.Scan }

            BigStep(
                "2. Razvrsti po abecedi",
                if (n == 0) "Najprej slikaj prijavnice."
                else if (step > 0) "Nadaljuj: korak $step" + (plan?.let { " / ${it.moves.size}" } ?: "")
                else "App pove, na kateri kupček gre vsak list.",
                enabled = n > 0,
            ) { vm.screen = Screen.Sort }

            OutlinedButton(
                onClick = { vm.screen = Screen.Forms },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp),
            ) { Text("Seznam prijavnic (popravki)") }
            OutlinedButton(
                onClick = { vm.screen = Screen.Settings },
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Nastavitve") }
            if (n > 0) {
                TextButton(onClick = { confirmNew = true }, modifier = Modifier.padding(top = 8.dp)) {
                    Text("Nov kupček (izbriši trenutnega)", color = Color(0xFFB00020))
                }
            }
        }
    }
    if (confirmNew) ConfirmDialog(
        "Nov kupček?",
        "Izbrišejo se vse slikane prijavnice tega kupčka in napredek razvrščanja.",
        "Izbriši",
        onConfirm = { vm.resetSession() },
        onDismiss = { confirmNew = false },
    )
}

@Composable
private fun BigStep(title: String, subtitle: String, enabled: Boolean = true, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .heightIn(min = 88.dp),
    ) {
        Column(Modifier.fillMaxWidth()) {
            Text(title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
    }
}
