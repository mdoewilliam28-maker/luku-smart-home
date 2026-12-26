package tz.lukusmarthome

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Navy = Color(0xFF07152F)
private val Panel = Color(0xFF102442)
private val Cyan = Color(0xFF00D5F2)
private val Muted = Color(0xFF9DB2CC)
private val White = Color(0xFFF4F8FF)
private val Gold = Color(0xFFFFC857)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { LukuApp(this) }
    }
}
data class Appliance(val name: String, val watts: Double, val quantity: Int, val hours: Double) {
    val daily: Double get() = watts * quantity * hours / 1000.0
}
@Composable
fun LukuApp(context: Context) {
    val prefs = remember { context.getSharedPreferences("luku_home", Context.MODE_PRIVATE) }
    var sw by remember { mutableStateOf(prefs.getBoolean("swahili", false)) }
    var units by remember { mutableDoubleStateOf(prefs.getString("units", "0")?.toDoubleOrNull() ?: 0.0) }
    var meter by remember { mutableStateOf(prefs.getString("meter", "") ?: "") }
    var home by remember { mutableStateOf(prefs.getString("home", "") ?: "") }
    var tab by remember { mutableIntStateOf(0) }
    var dialog by remember { mutableStateOf("") }
    var unitsInput by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var watts by remember { mutableStateOf("") }
    var qty by remember { mutableStateOf("1") }
    var hours by remember { mutableStateOf("1") }
    var appliances by remember { mutableStateOf(listOf<Appliance>()) }
    val daily = appliances.sumOf { it.daily }
    val days = if (daily > 0) units / daily else 0.0

    val words = if (sw) listOf("Nyumbani","Vifaa","Takwimu","Utabiri","Mshauri","Unit zilizobaki","Siku zinazokadiriwa","Sasisha unit","Ongeza kifaa","Jina la kifaa","Nguvu (Watt)","Idadi","Saa kwa siku","Hifadhi","Ghairi","Lugha","Jina la nyumba","Namba ya mita","Matumizi ya kila siku","Matumizi ya wiki","Matumizi ya mwezi","Vidokezo vya kuokoa umeme","Zima taa na vifaa visivyotumika.","Tumia balbu za LED inapowezekana.","Punguza muda wa vifaa vyenye matumizi makubwa.","Programu haisomi mita moja kwa moja. Sasisha unit mwenyewe baada ya kununua LUKU.","Bado hujaongeza kifaa.","Utabiri hutumia vifaa ulivyosajili na muda wa matumizi.","Weka unit zako ili kuanza.","Makadirio tu","Mipangilio ya nyumba","English","Kiswahili","Mshauri wa LUKU","Ongeza vifaa ili kuona utabiri wa matumizi.")
    else listOf("Home","Appliances","Analytics","Forecast","Assistant","Remaining units","Estimated days left","Update units","Add appliance","Appliance name","Power (watts)","Quantity","Hours per day","Save","Cancel","Language","Household name","Meter number","Daily consumption","Weekly consumption","Monthly consumption","Energy-saving tips","Switch off lights and appliances when not in use.","Choose LED bulbs where practical.","Reduce operating time of high-consumption appliances.","This app does not read your meter live. Update units manually after buying LUKU.","No appliances added yet.","Forecasts use your registered appliances and operating hours.","Enter your meter units to get started.","Estimates only","Household settings","English","Kiswahili","LUKU top-up advisor","Add appliances to see a household usage forecast.")
    val homeLabel=words[0]; val applianceLabel=words[1]; val analyticsLabel=words[2]; val forecastLabel=words[3]; val assistantLabel=words[4]
    MaterialTheme(colorScheme = darkColorScheme(primary=Cyan, secondary=Gold, background=Navy, surface=Panel, onPrimary=Navy, onBackground=White, onSurface=White)) {
        Scaffold(containerColor=Navy, bottomBar={
            NavigationBar(containerColor=Color(0xFF091B35)) {
                val labels=listOf(homeLabel,applianceLabel,analyticsLabel,forecastLabel,assistantLabel)
                val icons=listOf(Icons.Default.Home,Icons.Default.Devices,Icons.Default.BarChart,Icons.Default.Timeline,Icons.Default.Lightbulb)
                labels.forEachIndexed { i, label -> NavigationBarItem(selected=tab==i,onClick={tab=i},icon={Icon(icons[i],label)},label={Text(label,fontSize=9.sp)},colors=NavigationBarItemDefaults.colors(selectedIconColor=Cyan,selectedTextColor=Cyan,indicatorColor=Panel,unselectedIconColor=Muted,unselectedTextColor=Muted)) }
            }
        }) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                Row(Modifier.fillMaxWidth().padding(horizontal=20.dp, vertical=12.dp),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                    Column { Text("LUKU",color=Cyan,fontSize=12.sp,fontWeight=FontWeight.Bold,letterSpacing=3.sp); Text("SMART HOME",color=White,fontSize=21.sp,fontWeight=FontWeight.ExtraBold) }
                    Row(verticalAlignment=Alignment.CenterVertically) {
                        Text(if(sw) "SW" else "EN",color=Cyan,fontWeight=FontWeight.Bold)
                        IconButton(onClick={sw=!sw;prefs.edit().putBoolean("swahili",sw).apply()}) { Icon(Icons.Default.Translate,"Change language",tint=White) }
                        IconButton(onClick={dialog="profile"}) { Icon(Icons.Default.Settings,"Settings",tint=White) }
                    }
                }
                when(tab) {
                    0 -> LazyColumn(Modifier.fillMaxSize().padding(horizontal=18.dp),verticalArrangement=Arrangement.spacedBy(13.dp)) {
                        item { Text(if(home.isBlank()) homeLabel else home,color=Muted) }
                        item { Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(22.dp)) { Column(Modifier.padding(20.dp)) {
                            Text(words[5],color=Muted); Row(verticalAlignment=Alignment.Bottom) { Text("%.2f".format(units),color=White,fontSize=42.sp,fontWeight=FontWeight.ExtraBold); Text(" kWh",color=Cyan,modifier=Modifier.padding(bottom=8.dp)) }
                            LinearProgressIndicator(progress={(units/50.0).toFloat().coerceIn(0f,1f)},modifier=Modifier.fillMaxWidth().height(8.dp),color=Cyan,trackColor=Navy)
                            Spacer(Modifier.height(14.dp)); Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
                                Column { Text(words[6],color=Muted,fontSize=12.sp); Text(if(daily>0) "%.1f days".format(days) else "—",color=Gold,fontSize=22.sp,fontWeight=FontWeight.Bold) }
                                Button(onClick={unitsInput=units.toString();dialog="units"},colors=ButtonDefaults.buttonColors(containerColor=Cyan)) { Icon(Icons.Default.Edit,null); Text(words[7]) }
                            }
                        } } }
                        item { Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) { Metric(words[18],"%.2f kWh".format(daily),Modifier.weight(1f)); Metric(words[19],"%.2f kWh".format(daily*7),Modifier.weight(1f)) } }
                        item { Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) { Metric(words[20],"%.2f kWh".format(daily*30),Modifier.weight(1f)); Metric(if(sw) "Akiba ya siku 3" else "3-day reserve","%.2f kWh".format(daily*3),Modifier.weight(1f)) } }
                        item { Card(colors=CardDefaults.cardColors(containerColor=Color(0xFF132E4B))) { Row(Modifier.padding(15.dp),verticalAlignment=Alignment.Top) { Icon(Icons.Default.Info,null,tint=Cyan); Spacer(Modifier.width(9.dp)); Text(words[25],color=Muted,fontSize=12.sp) } } }
                        if(meter.isNotBlank()) item { Text(words[17]+": "+meter,color=Muted,fontSize=12.sp) }
                    }
                    1 -> Column(Modifier.fillMaxSize().padding(horizontal=18.dp)) {
                        Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) { Text(applianceLabel,color=White,fontSize=23.sp,fontWeight=FontWeight.Bold); Button(onClick={dialog="appliance"},colors=ButtonDefaults.buttonColors(containerColor=Cyan)) { Icon(Icons.Default.Add,null); Text(words[8]) } }
                        Text(words[18]+": %.2f kWh/day".format(daily),color=Cyan,fontWeight=FontWeight.Bold)
                        if(appliances.isEmpty()) Text(words[26],color=Muted,modifier=Modifier.padding(top=14.dp))
                        LazyColumn(verticalArrangement=Arrangement.spacedBy(9.dp)) { items(appliances) { a -> Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(16.dp)) { Row(Modifier.fillMaxWidth().padding(13.dp),verticalAlignment=Alignment.CenterVertically) { Icon(Icons.Default.Power,null,tint=Cyan); Spacer(Modifier.width(10.dp)); Column(Modifier.weight(1f)) { Text(a.name,color=White,fontWeight=FontWeight.SemiBold); Text(a.quantity.toString()+" × "+a.watts.toInt()+" W · "+a.hours+" h/day",color=Muted,fontSize=12.sp); Text("%.3f kWh/day".format(a.daily),color=Gold,fontSize=12.sp) }; IconButton(onClick={appliances=appliances-a}) { Icon(Icons.Default.Delete,"Remove",tint=Color(0xFFFF7185)) } } } } }
                    }
                    2 -> LazyColumn(Modifier.fillMaxSize().padding(18.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                        item { Text(analyticsLabel,color=White,fontSize=24.sp,fontWeight=FontWeight.Bold) }
                        item { Metric(words[18],"%.3f kWh".format(daily),Modifier.fillMaxWidth()) }
                        item { Metric(words[19],"%.3f kWh".format(daily*7),Modifier.fillMaxWidth()) }
                        item { Metric(words[20],"%.3f kWh".format(daily*30),Modifier.fillMaxWidth()) }
                        item { Text(if(sw) "Gharama: haijakokotolewa — weka ushuru uliothibitishwa." else "Cost: not calculated — verified tariff needed.",color=Muted) }
                        item { Text(if(sw) "Vifaa vinavyotumia zaidi" else "Highest-consuming appliances",color=White,fontWeight=FontWeight.Bold,fontSize=18.sp) }
                        items(appliances.sortedByDescending{it.daily}) { a -> Column { Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) { Text(a.name,color=White); Text("%.2f kWh".format(a.daily),color=Cyan) }; LinearProgressIndicator(progress={if(daily>0)(a.daily/daily).toFloat() else 0f},modifier=Modifier.fillMaxWidth().height(7.dp),color=Cyan,trackColor=Panel) } }
                    }
                    3 -> LazyColumn(Modifier.fillMaxSize().padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                        item { Text(forecastLabel,color=White,fontSize=24.sp,fontWeight=FontWeight.Bold) }
                        item { Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(22.dp)) { Column(Modifier.padding(20.dp)) { Text(words[6],color=Muted); Text(if(daily>0) "%.1f days".format(days) else "—",color=Cyan,fontSize=36.sp,fontWeight=FontWeight.ExtraBold); Text(if(daily>0) "At %.2f kWh/day".format(daily) else words[33],color=Muted); Spacer(Modifier.height(12.dp)); Text(words[5]+": %.2f kWh".format(units),color=White) } } }
                        item { Text(words[27],color=Muted) }; item { Text(words[28],color=Gold,fontWeight=FontWeight.Bold) }
                    }
                    else -> LazyColumn(Modifier.fillMaxSize().padding(18.dp),verticalArrangement=Arrangement.spacedBy(14.dp)) {
                        item { Text(assistantLabel,color=White,fontSize=24.sp,fontWeight=FontWeight.Bold) }
                        item { Card(colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(20.dp)) { Column(Modifier.padding(18.dp)) { Icon(Icons.Default.AutoAwesome,null,tint=Cyan); Text(words[32],color=White,fontWeight=FontWeight.Bold,fontSize=18.sp); Text(if(daily>0) "At this estimated rate, your "+units+" kWh may last about %.1f days.".format(days) else words[33],color=Muted); if(daily>0) Text("3-day reserve: %.2f kWh".format(daily*3),color=Gold) } } }
                        item { Text(words[21],color=White,fontWeight=FontWeight.Bold,fontSize=18.sp) }
                        item { Tip(words[22]) }; item { Tip(words[23]) }; item { Tip(words[24]) }; item { Text(words[28],color=Gold,fontSize=12.sp) }
                    }
                }
            }
        }
    }
    if(dialog=="units") AlertDialog(onDismissRequest={dialog=""},containerColor=Panel,title={Text(words[7],color=White)},text={OutlinedTextField(unitsInput,{unitsInput=it},label={Text("kWh")},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal))},confirmButton={TextButton(onClick={unitsInput.toDoubleOrNull()?.let{units=it.coerceAtLeast(0.0);prefs.edit().putString("units",units.toString()).apply()};dialog=""}){Text(words[13])}},dismissButton={TextButton(onClick={dialog=""}){Text(words[14])}})
    if(dialog=="appliance") AlertDialog(onDismissRequest={dialog=""},containerColor=Panel,title={Text(words[8],color=White)},text={Column { OutlinedTextField(name,{name=it},label={Text(words[9])}); OutlinedTextField(watts,{watts=it},label={Text(words[10])},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number)); OutlinedTextField(qty,{qty=it},label={Text(words[11])},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number)); OutlinedTextField(hours,{hours=it},label={Text(words[12])},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal)) }},confirmButton={TextButton(onClick={val w=watts.toDoubleOrNull();val q=qty.toIntOrNull()?:1;val h=hours.toDoubleOrNull();if(name.isNotBlank()&&w!=null&&w>0&&q>0&&h!=null&&h>=0){appliances=appliances+Appliance(name.trim(),w,q,h);name="";watts="";qty="1";hours="1";dialog=""}}){Text(words[13])}},dismissButton={TextButton(onClick={dialog=""}){Text(words[14])}})
    if(dialog=="profile") AlertDialog(onDismissRequest={dialog=""},containerColor=Panel,title={Text(words[29],color=White)},text={Column { OutlinedTextField(home,{home=it;prefs.edit().putString("home",it).apply()},label={Text(words[16])}); OutlinedTextField(meter,{meter=it;prefs.edit().putString("meter",it).apply()},label={Text(words[17])}); Text(words[15],color=Muted); Row { TextButton(onClick={sw=false;prefs.edit().putBoolean("swahili",false).apply()}){Text("English")}; TextButton(onClick={sw=true;prefs.edit().putBoolean("swahili",true).apply()}){Text("Kiswahili")} } }},confirmButton={TextButton(onClick={dialog=""}){Text(words[13])}})
}
@Composable fun Metric(label:String,value:String,modifier:Modifier=Modifier){Card(modifier,colors=CardDefaults.cardColors(containerColor=Panel),shape=RoundedCornerShape(18.dp)){Column(Modifier.padding(14.dp)){Text(label,color=Muted,fontSize=11.sp);Spacer(Modifier.height(7.dp));Text(value,color=White,fontSize=18.sp,fontWeight=FontWeight.Bold)}}}
@Composable fun Tip(text:String){Row(verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.CheckCircle,null,tint=Cyan,modifier=Modifier.size(19.dp));Spacer(Modifier.width(10.dp));Text(text,color=Muted)}}
