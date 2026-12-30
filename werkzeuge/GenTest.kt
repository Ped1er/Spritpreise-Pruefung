package de.local.spritpreise.gen
import de.local.spritpreise.*
import de.local.spritpreise.core.*
import org.junit.Test
import java.io.File
import java.time.*
import java.util.zip.*
import javax.xml.parsers.DocumentBuilderFactory
import kotlinx.serialization.json.*
/** Texte einer Sprachdatei ohne Android, Nummer aus der erzeugten Klasse R */
private fun strings(dir: String): Map<String, String> = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(java.io.File("src/main/res/$dir/strings.xml")).getElementsByTagName("string").let { l -> (0 until l.length).associate { i -> l.item(i).let { it.attributes.getNamedItem("name").nodeValue to it.textContent.removeSurrounding("\"").replace("\\'", "'").replace("\\n", "\n") } } }
private val IDS = R.string::class.java.fields.associate { it.getInt(null) to it.name }
private fun use(dir: String) { val m = strings(dir); texts = { id, a -> m.getValue(IDS.getValue(id)).let { if (a.isEmpty()) it else String.format(it, *a) } } }


class GenTest {
    val out = File(System.getenv("PRUEF")!!, "out"); val img = File(System.getenv("PRUEF")!!, "img"); val pw = "Testpasswort-2026"
    val json = Json { encodeDefaults = true }
    fun ms(d: LocalDate) = d.atTime(12, 0).atZone(BERLIN).toInstant().toEpochMilli()
    fun backup(d: AppData) = buildJsonObject { put("format", "spritpreise-1"); put("data", json.encodeToJsonElement(AppData.serializer(), d)) }.toString()
    fun st(id: String, name: String, brand: String, street: String, nr: String, plz: String, lat: Double, lng: Double) = Station(id, name, brand, street, nr, plz, "Berlin", lat, lng)
    val aral = st("278130b1-e062-4a0f-80cc-19e486b4c024", "Aral Tankstelle", "ARAL", "Holzmarktstraße", "12/14", "10179", 52.514153, 13.421487)
    val total = st("94e70fc4-b22f-4e5a-877f-bc1082cdae81", "TotalEnergies Berlin", "TotalEnergies", "Prenzlauer Allee", "1-4", "10405", 52.528899, 13.41808)
    val shell = st("594eafdd-3537-45ae-8bf0-d667aaa25454", "Shell Berlin Oranienstr. 138", "Shell", "Oranienstr.", "138", "10969", 52.504122, 13.408138)
    val jet = st("51d4b6a9-a095-1aa0-e100-80009459e03a", "JET BERLIN STORKOWER STR. 126-130", "JET", "STORKOWER STR.", "126-130", "10407", 52.534, 13.45219)
    val photos = listOf("11111111-1111-4111-8111-111111111111.jpg", "22222222-2222-4222-8222-222222222222.jpg", "33333333-3333-4333-8333-333333333333.jpg")
    fun entry(s: Station) = "${s.title}, ${s.streetLine}"

    @Test fun erzeugen() { use("values-de"); out.mkdirs(); val r = java.util.Random(11); val p = StringBuilder(); fun say(s: String) { p.appendLine(s) }
        // ---- Testwagen: gut zwei Jahre, zwei Teiltankungen, eine vergessene Füllung, ein Eintrag ohne Betrag
        val places = listOf<Pair<String?, String?>>(aral.id to entry(aral), total.id to entry(total), shell.id to "Meine Stamm-Shell, Oranienstr. 138", jet.id to entry(jet), null to "Autohof Musterstadt", null to null)
        val l = mutableListOf(Fill(ms(LocalDate.of(2024, 10, 28)), 40_000, 0.0)); var km = 40_000; var d = LocalDate.of(2024, 11, 11); var n = 0; var owed = 0.0
        while (d <= LocalDate.of(2026, 12, 20)) { n++; val dist = 540 + r.nextInt(130); km += dist; val warm = Math.cos((d.dayOfYear - 15) / 365.0 * 2 * Math.PI); val use = 6.9 + .45 * warm + (r.nextDouble() - .5) * .3
            var lit = dist * use / 100 + owed; owed = 0.0; if (n == 16 || n == 36) { owed = 11.0; lit -= owed }
            val price = 1.725 - .05 * warm + (r.nextInt(9) - 4) / 100.0 + .009 - .01; val liters = Math.round(lit * 100) / 100.0; val (id, name) = places[listOf(0, 0, 1, 2, 2, 3, 1, 0, 4, 5)[r.nextInt(10)]]
            l += Fill(ms(d), km, liters, if (n == 2) null else Math.round(liters * price * 100).toInt(), gap = n == 4, station = id, name = name, note = when (n) { 5 -> "Erste Fahrt mit Winterreifen"; 16 -> "Bewusst nicht vollgetankt"; 30 -> "Urlaubsfahrt, Autobahn"; 50 -> "Sonderzeichen: Öl; \"5W30\" & 100 % geprüft"; else -> null })
            d = d.plusDays(14) }
        for (i in 0..2) { val k = l.size - 1 - i; l[k] = l[k].copy(photo = photos[i]) }
        val car = Vehicle("a1a1a1a1-0000-4000-8000-000000000001", "Testwagen", Fuel.E10, 50, 7.0, true, l)
        // ---- Zweitwagen: von Hand eingetragener Verbrauch, Diesel
        km = 88_000; d = LocalDate.of(2026, 5, 9); val m = mutableListOf(Fill(ms(LocalDate.of(2026, 4, 18)), km, 38.0, 6840, name = "Autohof Musterstadt")); n = 0
        while (d <= LocalDate.of(2026, 12, 19)) { n++; val dist = 700 + r.nextInt(90); km += dist; val liters = Math.round(dist * (5.1 + r.nextDouble() * .4)) / 100.0; val (id, name) = places[r.nextInt(5)]; m += Fill(ms(d), km, liters, if (n == 3) null else Math.round(liters * (1.79 + r.nextInt(9) / 100.0) * 100).toInt(), station = id, name = name); d = d.plusDays(28) }
        val second = Vehicle("a1a1a1a1-0000-4000-8000-000000000002", "Zweitwagen", Fuel.DIESEL, 45, 5.2, false, m)
        // ---- Rätselauto: eine Füllung fehlt, am Ende eine Teiltankung
        val q = listOf(Triple("2026-08-01", 12_000, 40.0), Triple("2026-08-15", 12_580, 41.0), Triple("2026-08-29", 13_170, 41.8), Triple("2026-09-12", 13_740, 40.1), Triple("2026-09-26", 14_330, 41.5), Triple("2026-10-24", 15_530, 42.0), Triple("2026-11-07", 16_110, 40.8), Triple("2026-11-21", 16_700, 41.6), Triple("2026-12-05", 17_280, 41.0), Triple("2026-12-19", 17_860, 12.0))
        val riddle = Vehicle("a1a1a1a1-0000-4000-8000-000000000003", "Rätselauto", Fuel.E5, 45, 7.0, true, q.map { (t, k, x) -> Fill(ms(LocalDate.parse(t)), k, x, Math.round(x * 179).toInt()) })
        val week = Week(List(5) { listOf(Span(360, 1320)) } + listOf(listOf(Span(480, 1200)), emptyList(), emptyList()))
        val data = AppData(listOf(Place("b2b2b2b2-0000-4000-8000-000000000001", "Berlin Mitte", 52.52, 13.405, 5), Place("b2b2b2b2-0000-4000-8000-000000000002", "München", 48.137, 11.575, 5), Place("b2b2b2b2-0000-4000-8000-000000000003", "Hamburg", 53.55, 9.99, 10), Place("b2b2b2b2-0000-4000-8000-000000000004", "Nordsee (leer)", 54.7, 6.9, 5)),
            "b2b2b2b2-0000-4000-8000-000000000001", listOf(aral, total, shell, jet), mapOf(jet.id to week), mapOf(aral.id to "Testnotiz: Waschanlage, Zahlung nur mit Karte"), mapOf(aral.id to Alarm(Fuel.E10, 1659)), Settings(vehicles = true, origin = Origin("Alexanderplatz", 52.5219, 13.4132)),
            mapOf(shell.id to "Meine Stamm-Shell"), mapOf(total.id to "https://www.example.org"), mapOf("b2b2b2b2-0000-4000-8000-000000000001" to Alarm(Fuel.E10, 1659)), listOf(car, second, riddle), car.id,
            listOf(Hidden("813ed58c-b58d-4d17-895b-2078cb302649", "ARAL", "Prinzenstraße 29, 10969 Berlin")))
        listOf(car, second, riddle).forEach { v -> check(v.fills.zipWithNext().all { (a, b) -> a.km < b.km && b.liters > 0 }); v.fills.forEach { f -> check(v.problem(f, f) == null) { v.problem(f, f)!! } } }
        val text = backup(data); File(out, "1-Testsicherung.json").writeText(text)
        fun zip(o: java.io.OutputStream) = ZipOutputStream(o).run { putNextEntry(ZipEntry("sicherung.json")); write(text.toByteArray()); closeEntry(); photos.forEachIndexed { i, x -> putNextEntry(ZipEntry("belege/$x")); write(File(img, "s${i + 1}.jpg").readBytes()); closeEntry() }; finish(); flush() }
        File(out, "2-Testsicherung-mit-Fotos.zip").outputStream().use { zip(it) }
        val key = Seal.create(pw); val sealed = File(out, "3-Testsicherung-verschluesselt.spritbak"); sealed.outputStream().use { o -> Seal.write(key, photos, o).use { zip(it) } }
        check(Seal.read(sealed.inputStream(), Seal.open(Seal.head(sealed.inputStream())!!.lock, pw)!!.key).use { it.readBytes() }.size > 150_000)
        val small = AppData(listOf(Place("b2b2b2b2-0000-4000-8000-000000000009", "Köln", 50.938, 6.957, 3)), settings = Settings(fuel = Fuel.DIESEL, theme = ThemeMode.DARK, liters = 60, consumption = 5.0)); File(out, "4-Kleine-Sicherung.json").writeText(backup(small))
        sealed.readBytes().let { File(out, "5-Beschaedigt.spritbak").writeBytes(it.copyOf(it.size * 2 / 3)) }
        File(out, "6-Keine-Sicherung.json").writeText("{\"titel\":\"Das ist keine Spritpreise-Sicherung\"}\n")
        // ---- Ordner einer früheren Installation
        val dir = File(out, "Fremder-Sicherungsordner").apply { deleteRecursively(); File(this, "Spritpreise-Belege").mkdirs() }
        listOf(LocalDateTime.of(2026, 10, 18, 19, 30) to data.copy(vehicles = listOf(car.copy(fills = car.fills.take(45)))), LocalDateTime.of(2026, 11, 29, 8, 15) to data.copy(vehicles = listOf(car.copy(fills = car.fills.dropLast(1)), second)), LocalDateTime.of(2026, 12, 21, 20, 5) to data).forEach { (t, x) -> val at = t.atZone(BERLIN).toInstant().toEpochMilli(); File(dir, Keep.name(at, "0badc0de", key.lock)).outputStream().use { o -> Seal.write(key, x.photos, o).use { it.write(backup(x).toByteArray()) } } }
        photos.forEachIndexed { i, x -> File(dir, "Spritpreise-Belege/" + Seal.photo(x, key.lock.id)).outputStream().use { o -> Seal.writePhoto(key, x, File(img, "s${i + 1}.jpg").inputStream(), o) } }
        // ---- CSV
        val head = "Datum;Kilometerstand;Liter;Betrag;Tankstelle;Davor vergessen;Notiz"
        val rows = listOf("2026-07-04;50000;;;;;Startpunkt", "2026-07-18;50610;42,70;74,30;Muster-Tank Nord;;", "2026-08-01;51190;40,02;69,63;Muster-Tank Nord;;Urlaub", "2026-08-15;51800;43,31;75,79;Muster-Tank Süd;;", "2026-08-29;52400;41,40;72,86;Muster-Tank Süd;;", "2026-09-12;53010;42,09;73,24;Muster-Tank Nord;;", "2026-09-26;53590;41,18;71,24;Muster-Tank Nord;;Öl geprüft", "2026-10-10;54200;43,92;76,42;Muster-Tank Süd;;")
        val a = (listOf(head) + rows).joinToString("\r\n", "\uFEFF", "\r\n"); File(out, "A-Tankbuch.csv").writeText(a)
        val b = listOf(head, rows[1], rows[2], rows[3], "2026-08-29;52400;45,00;79,20;Muster-Tank Süd;;", "2026-09-12;53100;42,09;73,24;Muster-Tank Nord;;", "2026-10-24;54800;42,60;74,55;Muster-Tank Nord;;", "2026-11-07;55410;43,31;76,23;Muster-Tank Nord;;\"Text mit; Semikolon\"", "2031-01-01;56000;40,00;70,00;;;", "2026-11-21;;41,00;71,34;;;", "2026-11-22;56100;viel;70,00;;;", "2026-01-15;55000;40,00;68,00;;;").joinToString("\r\n", "\uFEFF", "\r\n"); File(out, "B-Tankbuch-gemischt.csv").writeText(b)
        val c = "Date,Odometer,Litres,Amount,Station,Note\n07/18/2026,60000,40.00,\"70.40\",Sample Fuel,\n07/31/2026,60580,\"41.20\",72.10,Sample Fuel,\"first, second\"\n08/14/2026,\"61,170\",41.90,73.75,Sample Fuel,\n"; File(out, "C-Tankbuch-englisch.csv").writeText(c)
        val e = "Datum\tKilometerstand\tLiter\tBetrag\tTankstelle\r\n18.07.2026\t70.000 km\t40,00\t70,40 €\tTankstelle Übergröße\r\n01.08.26\t70.590\t41,30 l\t72,69 €\tKöln-Süd\r\n".toByteArray(charset("windows-1252")); File(out, "D-Tankbuch-aus-Excel.csv").writeBytes(e)
        val g = "\uFEFF" + head.removePrefix("\uFEFF") + "\r\n2026-07-18;50610;42,70;74,30;Muster-Tank Nord;;\r\n2026-08-01;51190;40,02;69,63;\"Muster-Tank Süd;;\r\n"; File(out, "G-Kaputtes-Anfuehrungszeichen.csv").writeText(g)
        File(out, "E-Falsche-Spalten.csv").writeText("Name;Farbe\r\nApfel;rot\r\n"); File(out, "F-Zu-gross.csv").writeText(head + "\r\n" + "2026-07-04;50000;40,00;70,00;;;\r\n".repeat(36_000))
        val today = LocalDate.of(2026, 12, 30); val leer = Vehicle("x", "CSV-Auto", Fuel.E10, 50)
        fun show(name: String, x: Csv.Import?) { say("CSV $name: " + if (x == null) "null" else "neu=${x.new} gleich=${x.same} abweichend=${x.differs.map { it.old.km }} dopplung=${x.twins.map { it.km }} fehler=${x.bad.map { "${it.line}: ${it.reason}" }}") }
        val ia = Csv.read(a, leer, false, today)!!; show("A", ia); show("G", Csv.read(g, leer, false, today)); show("A nochmal", Csv.read(a, ia.vehicle, false, today)); show("B", Csv.read(b, ia.vehicle, false, today)); show("B mit Dopplung", Csv.read(b, ia.vehicle, true, today)); show("C", Csv.read(c, leer, false, today)); Csv.read(c, leer, false, today)!!.vehicle.fills.forEach { say("   ${it.day} ${it.km} ${it.liters} ${it.cost} ${it.note}") }; show("D", Csv.read(Csv.decode(e), leer, false, today)); Csv.read(Csv.decode(e), leer, false, today)!!.vehicle.fills.forEach { say("   ${it.day} ${it.km} ${it.liters} ${it.cost} ${it.name}") }; show("E", Csv.read("Name;Farbe\r\nApfel;rot\r\n", leer, false, today))
        ia.vehicle.let { v -> say("A total ${money(v.total.cost)} ${thousands(v.total.km)} km per100=${v.total.per100?.let { num(it) }}") }
        // ---- Erwartete Werte
        for (v in listOf(car, second, riddle)) { val t = v.total; say("\n== ${v.name}: ${v.fills.size} Einträge, per100=${num(v.per100)} measured=${v.measured?.let { num(it) }} counted=${v.counted} latest=${v.latest?.let { num(it) }} alle=${t.per100?.let { num(it) }} viele=${v.book.sections.sumOf { it.legs.size } > 10}"); say("  kosten100=${t.costPer100?.let { money(it) }} schnitt=${t.price?.let { num(it, 3) }} bezahlt=${money(t.cost)} km=${thousands(t.km)} liter=${num(t.liters, 2)} missing=${v.book.missing.map { date(it.day) }} partial=${v.book.partial} vague=${v.book.vague} open=${v.book.open} usualKm=${v.usualKm}")
            v.fills.forEachIndexed { i, f -> if (v !== car || i < 7 || i > v.fills.size - 5 || f.note != null || f.km in v.book.partial || v.fills.getOrNull(i - 1)?.km in v.book.partial) { val s = v.book.section(f); say("    ${date(f.day)} ${f.km} ${num(f.liters, 2)} l ${f.cost?.let { money(it) }} p=${f.price?.let { num(it, 3) }} ${s?.let { num(it.per100) + "/" + it.legs.size }} gap=${f.gap} ${f.name} ${f.note}") } }
            v.months().take(4).forEach { (mo, s) -> say("    Monat $mo ${money(s.cost)} ${num(s.liters, 2)} l ${s.km} km ${s.per100?.let { num(it) }}") } }
        riddle.fills.first { it in riddle.book.missing }.let { f -> val yes = riddle.copy(fills = riddle.fills.map { if (it.km == f.km) it.copy(gap = true) else it }); say("Rätselauto Ja: ${yes.measured?.let { num(it) }} missing=${yes.book.missing.size}") }
        fun stats(name: String, cars: List<Vehicle>, f: Frame) { val s = Stats(cars, f.span); say("\n-- Statistik $name ${f.span} füllungen=${s.fills.size} kosten=${money(s.sums.cost)} preis=${s.sums.price?.let { num(it, 3) }} verbrauch=${s.sums.per100?.let { num(it) }} km=${thousands(s.sums.km)} liter=${"%,.2f".format(loc, s.sums.liters)} ohneBetrag=${s.unpaid} früh=${s.early?.km}")
            listOf("davor" to f.before, "vorjahr" to f.lastYear).forEach { (n, x) -> if (x != null) s.Against(s.part(x)).let { say("   $n $x: kosten=${it.cost} preis=${it.price} verbrauch=${it.per100} km=${it.km} liter=${it.liters}") } }
            s.stations().forEach { say("   ${it.name}: ${it.fills.size} ${money(it.sums.cost)}") }; s.records().let { r -> say("   Rekorde: ${r.cheapest?.fill?.let { num(it.price!!, 3) + " " + date(it.day) }} | ${r.dearest?.fill?.let { num(it.price!!, 3) + " " + date(it.day) }} | ${r.lowest?.let { num(it.value) + " " + date(it.day) }} | ${r.longest?.let { "${it.first.km} ${date(it.first.end.day)}" }}") } }
        fun fr(rg: Range, cars: List<Vehicle>, free: Days? = null) = cars.flatMap { it.fills.map { f -> f.day } }.let { Frame.of(rg, today, it.min(), it.max(), free) }
        val year = Days(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 11, 30))
        stats("Testwagen Gesamt", listOf(car), fr(Range.ALL, listOf(car))); stats("Testwagen frei", listOf(car), fr(Range.FREE, listOf(car), year)); stats("Testwagen Q", listOf(car), fr(Range.FREE, listOf(car), Days(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 11, 30)))); stats("Testwagen 2025", listOf(car), fr(Range.FREE, listOf(car), Days(LocalDate.of(2023, 1, 1), LocalDate.of(2023, 12, 31)))); stats("Alle Gesamt", listOf(car, second, riddle), fr(Range.ALL, listOf(car, second, riddle)))
        // Beispiele für das Eintragen beim Testwagen
        val last = car.fills.last(); fun f(k: Int, x: Double, c: Int?) = Fill(ms(today), last.km + k, x, c)
        say("\nletzter ${last.km} ${date(last.day)}")
        listOf(f(600, 42.0, 7308), f(10, 48.0, 8352), f(5, 60.0, 10440), f(1800, 10.0, 1740), f(2000, 5.0, 870), f(600, 42.0, 730)).forEach { say("  +${it.km - last.km} ${it.liters} ${it.cost}: problem=${car.problem(it)} doubt=${car.doubt(it)}") }
        File(out, "../erwartet.txt").writeText(p.toString()) } }
