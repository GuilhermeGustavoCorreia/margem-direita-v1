double pararSimulacao()
{/*ALCODESTART::1773258126585*/
traceln("parando simulacao");
pauseSimulation();
traceln("parou simulacao");
/*ALCODEEND*/}

int getVagosNaLinha(Object track)
{/*ALCODESTART::1782267899505*/
int totalVagoes = 0;

com.anylogic.engine.markup.RailwayTrack linha =
    (com.anylogic.engine.markup.RailwayTrack) track;

for( Agent a : linha.getTrains() ){
    if( a instanceof Trem ){
        totalVagoes += ((Trem) a).getNumeroDeVagoes();
    }
}

return totalVagoes;
/*ALCODEEND*/}

String getDestinoDoTrem(Trem train)
{/*ALCODESTART::1782498772574*/
if (train == null) return null;

int n = 0;
try {
    
    while (train.getCar(n) != null) {
        
        Agent car = train.getCar(n);
        
        if (car instanceof Vagao) {
        	
            return ((Vagao) car).moegaDestino;
            
        }
        n++;
    }
} catch (Exception e) {}

return null;
/*ALCODEEND*/}

String getBlocoParaAtentimento(Trem train)
{/*ALCODESTART::1782501199582*/
if (train == null) return null;

int n = 0;
try {
    
    while (train.getCar(n) != null) {
        
        Agent car = train.getCar(n);
        
        if (car instanceof Vagao) {
        	
            return ((Vagao) car).moegaDestino;
            
        }
        n++;
    }
} catch (Exception e) {}

return null;
/*ALCODEEND*/}

int _getTotalCarrosNasTracks(RailwayTrack[] tracks)
{/*ALCODESTART::1782842439071*/
java.util.HashSet<Object> carrosContados = new java.util.HashSet<Object>();

for (RailwayTrack track : tracks) {
	
	if (track == null) {
		continue;
	}
	
	carrosContados.addAll(track.getCars());
}

return carrosContados.size();
/*ALCODEEND*/}

int dev_chamarLocoMnb()
{/*ALCODESTART::1782842640969*/
/*if (
	_getTotalCarrosNasTracks(
		new RailwayTrack[] { pstLinha03, pstLinha04 }
	) >= 8 
){
	cliMar.locoMnb.inject();
}*/
/*ALCODEEND*/}

int getVagosNaLinhaSemTrem(Trem tremAtual,Object track)
{/*ALCODESTART::1782845058198*/
int totalVagoes = 0;

com.anylogic.engine.markup.RailwayTrack linha =
    (com.anylogic.engine.markup.RailwayTrack) track;

for (Agent a : linha.getTrains()) {
    if (a instanceof Trem && a != tremAtual) {
        totalVagoes += ((Trem) a).getNumeroDeVagoes();
    }
}

return totalVagoes;
/*ALCODEEND*/}

int getLoteAtendimento_efetivo(Trem trem)
{/*ALCODESTART::1782845989180*/
Vagao primeiroVagao = trem.getPrimeiroVagao();

int numero_de_vagoes = trem.size();

String moega 		= primeiroVagao.moegaDestino;

int loteEmVagoes 	= getLoteAtendimento_nominal(moega);
trem.posicaoDeCorte = loteEmVagoes;

return (loteEmVagoes > numero_de_vagoes) ? numero_de_vagoes : loteEmVagoes ;
/*ALCODEEND*/}

int getLoteAtendimento_nominal(String moega)
{/*ALCODESTART::1782846039922*/
List<Number> valores = selectValues(
    Number.class,
    "SELECT lote_atendimento FROM parametros_terminais WHERE moega = ?",
    moega
);

if (valores.isEmpty()) {
    error("Moega não encontrada em parametros_terminais: " + moega);
    return 0;
}

return valores.get(0).intValue();
/*ALCODEEND*/}

String getDestinoLogica(String moega,Agent agent)
{/*ALCODESTART::1782992207626*/
try {

    List<String> agentes = selectValues(
        String.class,
        "SELECT agente FROM parametros_terminais WHERE moega = ?",
        moega
    );

    List<String> blocos = selectValues(
        String.class,
        "SELECT atendimento FROM parametros_terminais WHERE moega = ?",
        moega
    );

    if (agentes.isEmpty() || blocos.isEmpty()) {
        error("Moega não encontrada em parametros_terminais: " + moega);
        return;
    }

    String nomeAgente = agentes.get(0);
    String nomeBlocoEnter = blocos.get(0);

    // 1. Busca o campo do agente (ex: CliMar) dentro de Main
    java.lang.reflect.Field campoAgente = Main.class.getDeclaredField(nomeAgente);
    campoAgente.setAccessible(true);
    Object blocoAgente = campoAgente.get(this);

    // 2. Busca o campo do bloco Enter (ex: cliMar_atendimento) dentro do agente
    java.lang.reflect.Field campoEnter = blocoAgente.getClass().getDeclaredField(nomeBlocoEnter);
    campoEnter.setAccessible(true);
    Object blocoEnter = campoEnter.get(blocoAgente);

    // 3. Chama o método take(agent) nesse bloco Enter
    java.lang.reflect.Method metodoTake = blocoEnter.getClass().getMethod("take", Agent.class);
    metodoTake.invoke(blocoEnter, agent);

} catch (Exception e) {
    error("Erro ao rotear atendimento para moega '" + moega + "': " + e.getMessage());
}

/*ALCODEEND*/}

String getAgenteMoega(String moega)
{/*ALCODESTART::1783949206630*/
try {
    
    List<String> agentes = selectValues(
        String.class,
        "SELECT agente FROM parametros_terminais WHERE moega = ?",
        moega
    );

    String nomeAgente = agentes.get(0);
 	
 	return nomeAgente;
 	
} catch (Exception e) {
    error("Erro ao rotear atendimento para moega '" + moega + "': " + e.getMessage());
	return null;
}

/*ALCODEEND*/}

Object getBlocoPeloNome(String nomeBloco,Object container)
{/*ALCODESTART::1783950130657*/
try {

    java.lang.reflect.Field campo = container.getClass().getDeclaredField(nomeBloco);
    campo.setAccessible(true);

    return campo.get(container);

} catch (Exception e) {

    error("Erro ao buscar campo '" + nomeBloco + "' em "
        + container.getClass().getSimpleName() + ": " + e.getMessage());
    return null;
}
/*ALCODEEND*/}

int fraciona_trem(Trem trem,int qt_fracao)
{/*ALCODESTART::1783968921731*/
int numero_de_vagoes = trem.size();

return (qt_fracao > numero_de_vagoes) ? numero_de_vagoes : qt_fracao ;
/*ALCODEEND*/}

int getTotalCarrosNasTracks_v2(List<RailwayTrack> tracks)
{/*ALCODESTART::1784038039506*/
java.util.HashSet<Object> carrosContados = new java.util.HashSet<Object>();

for (RailwayTrack track : tracks) {
	
	if (track == null) {
		continue;
	}
	
	carrosContados.addAll(track.getCars());
}

return carrosContados.size();
/*ALCODEEND*/}

int getVagoesEntrePontos_mesmaTrack(PositionOnTrack pontoA,PositionOnTrack pontoB)
{/*ALCODESTART::1784039086096*/
RailwayTrack track 	= pontoA.getTrack();

double offsetA 		= pontoA.getOffset(METER);
double offsetB 		= pontoB.getOffset(METER);

double inicio 		= Math.min(offsetA, offsetB);
double fim 			= Math.max(offsetA, offsetB);

int contador = 0;

for (Object carroObj : track.getCars()) {

    Vagao carro = (Vagao) carroObj;

    double offsetFrente = carro.getOffset(true);
    double offsetTras 	= carro.getOffset(false);

    boolean dentroDoIntervalo =
        (offsetFrente 	>= inicio && offsetFrente 	<= fim) ||
        (offsetTras 	>= inicio && offsetTras 	<= fim);

    if (dentroDoIntervalo) {
        contador++;
    }
}

return contador;
/*ALCODEEND*/}

int getVagoesEntrePontos_variasTracks(PositionOnTrack pontoA,PositionOnTrack pontoB,List<RailwayTrack> tracksNoCaminho)
{/*ALCODESTART::1784146673120*/
int contador = 0;

for (RailwayTrack track : tracksNoCaminho) {

    double inicio;
    double fim;

    if (track == pontoA.getTrack()) {
        double offsetA = pontoA.getOffset(METER);
        inicio = offsetA;
        fim = track.length(METER);

    } else if (track == pontoB.getTrack()) {
        double offsetB = pontoB.getOffset(METER);
        inicio = 0;
        fim = offsetB;

    } else {
        inicio = 0;
        fim = track.length(METER);
    }

    for (Object carroObj : track.getCars()) {

        double offsetFrente;
        double offsetTras;

        try {
            java.lang.reflect.Method metodoGetOffset = carroObj.getClass().getMethod("getOffset", boolean.class);
            offsetFrente = (double) metodoGetOffset.invoke(carroObj, true);
            offsetTras   = (double) metodoGetOffset.invoke(carroObj, false);
        } catch (Exception e) {
            error("Erro ao obter offset do carro '" + carroObj.getClass().getSimpleName() + "': " + e.getMessage());
            continue;
        }

        boolean dentroDoIntervalo =
            (offsetFrente >= inicio && offsetFrente <= fim) ||
            (offsetTras   >= inicio && offsetTras   <= fim);

        if (dentroDoIntervalo) {
            contador++;
        }
    }
}

return contador;
/*ALCODEEND*/}

int getTrensEmListaDeTracks(List<RailwayTrack> tracks)
{/*ALCODESTART::1784289730389*/
java.util.Set<Object> trensEncontrados = new java.util.HashSet<>();

for (RailwayTrack track : tracks) {
    trensEncontrados.addAll(track.getTrains());
}

return trensEncontrados.size();
/*ALCODEEND*/}

boolean jaEstaNoDestino(Trem trem,PositionOnTrack  destino)
{/*ALCODESTART::1784657298071*/
Agent primeiroVagao = trem.getFirst();

if (primeiroVagao == null) {
    return false;
}

try {

    java.lang.reflect.Method metodoGetTrack 	= primeiroVagao.getClass().getMethod("getTrack",  boolean.class);
    java.lang.reflect.Method metodoGetOffset 	= primeiroVagao.getClass().getMethod("getOffset", boolean.class);

    RailwayTrack trackAtual = (RailwayTrack) metodoGetTrack.invoke(primeiroVagao, true);
    double offsetAtual 		= (double) metodoGetOffset.invoke(primeiroVagao, true);

    RailwayTrack trackDestino 	= destino.getTrack();
    double offsetDestino 		= destino.getOffset(METER);

    return (trackAtual == trackDestino) && (Math.abs(offsetAtual - offsetDestino) < 0.01);

} catch (Exception e) {
    error("Erro ao verificar posição do trem: " + e.getMessage());
    return false;
}
/*ALCODEEND*/}

int getTamanhoDoTrem(Trem trem)
{/*ALCODESTART::1784915523107*/
return (
	trem != null ? 
	trem.size() : 0
);
/*ALCODEEND*/}

int getNumeroDeVagoes(Trem trem)
{/*ALCODESTART::1791226566308*/
if (trem == null) return 0;

int vagoes = 0;
for (int i = 0; i < trem.size(); i++) {
    if (trem.getCar(i) instanceof Vagao) vagoes++;
}
return vagoes;
/*ALCODEEND*/}

double configurar_log_em_arquivo()
{/*ALCODESTART::1791820000001*/
// ALT-011: espelha o console em logs/sim.log (sobrescrito a cada execução)
// Guarda os streams originais nas propriedades do sistema para não
// encadear o espelho de novo se a simulação for reiniciada na mesma JVM.
java.util.Properties props = System.getProperties();
if (!props.containsKey("md.out.original")) {
	props.put("md.out.original", System.out);
	props.put("md.err.original", System.err);
}
java.io.PrintStream outOriginal = (java.io.PrintStream) props.get("md.out.original");
java.io.PrintStream errOriginal = (java.io.PrintStream) props.get("md.err.original");

try {
	// rodada normal: logs/sim.log; experimento de replicações: logs/sim_rep<n>.log
	String nome_log = replicacao_atual > 0 ? "logs/sim_rep" + replicacao_atual + ".log" : "logs/sim.log";
	java.io.File arquivo = new java.io.File(nome_log).getAbsoluteFile();
	arquivo.getParentFile().mkdirs();
	final java.io.PrintStream log = new java.io.PrintStream(
		new java.io.FileOutputStream(arquivo, false), true, "UTF-8");

	java.io.PrintStream[][] pares = { { outOriginal, log }, { errOriginal, log } };
	java.io.PrintStream[] espelhos = new java.io.PrintStream[2];
	for (int i = 0; i < 2; i++) {
		final java.io.PrintStream a = pares[i][0], b = pares[i][1];
		espelhos[i] = new java.io.PrintStream(new java.io.OutputStream() {
			public void write(int x) { a.write(x); b.write(x); }
			public void write(byte[] x, int o, int n) { a.write(x, o, n); b.write(x, o, n); }
			public void flush() { a.flush(); b.flush(); }
		}, true, "UTF-8");
	}
	System.setOut(espelhos[0]);
	System.setErr(espelhos[1]);

	traceln("[log] " + java.time.LocalDateTime.now() + " gravando em " + arquivo.getPath());
} catch (Exception e) {
	e.printStackTrace();
}
/*ALCODEEND*/}

ArrayList<String[]> ler_csv(String caminho)
{/*ALCODESTART::1795830000001*/
// ALT-083: lê um CSV da interface (separador ;, 1ª linha = cabeçalho)
ArrayList<String[]> linhas = new ArrayList<>();
java.io.File arquivo = new java.io.File(caminho).getAbsoluteFile();
if (!arquivo.exists())
	error("[config] arquivo não encontrado: " + arquivo.getPath());

try (java.io.BufferedReader br = new java.io.BufferedReader(
		new java.io.InputStreamReader(new java.io.FileInputStream(arquivo), "UTF-8"))) {
	String l = br.readLine();                       // cabeçalho
	while ((l = br.readLine()) != null) {
		if (l.trim().isEmpty()) continue;
		String[] c = l.split(";", -1);
		for (int i = 0; i < c.length; i++) c[i] = c[i].trim();
		linhas.add(c);
	}
} catch (java.io.IOException ex) {
	error("[config] erro ao ler " + arquivo.getPath() + ": " + ex.getMessage());
}
return linhas;
/*ALCODEEND*/}

double carregar_configuracao()
{/*ALCODESTART::1795830000002*/
// ALT-083: lê os arquivos da interface HTML e mostra no log o que entendeu.
// Nesta etapa só lê e valida; nada muda no comportamento da simulação.
String pasta = pasta_simulacao;
int erros = 0;
traceln("[config] pasta: " + new java.io.File(pasta).getAbsolutePath());

// ---- config/simulacao.csv: lido pelo nome da coluna (a ordem pode mudar na interface) ----
// colunas: duracao_h;warmup_h;replicacoes;data_inicio;semente_tipo;semente (as 3 últimas são opcionais)
String caminho_sim = pasta + "/config/simulacao.csv";
ArrayList<String[]> sim = ler_csv(caminho_sim);
String[] cab = new String[0];
try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.InputStreamReader(
		new java.io.FileInputStream(new java.io.File(caminho_sim).getAbsoluteFile()), "UTF-8"))) {
	String h = br.readLine();
	if (h != null) cab = h.replace("\uFEFF", "").split(";", -1);
} catch (java.io.IOException ex) {
	error("[config] erro ao ler o cabeçalho de simulacao.csv: " + ex.getMessage());
}
java.util.Map<String, String> cfg = new java.util.HashMap<>();
if (!sim.isEmpty()) {
	for (int i = 0; i < cab.length && i < sim.get(0).length; i++) cfg.put(cab[i].trim().toLowerCase(), sim.get(0)[i].trim());
}
if (!cfg.containsKey("duracao_h") || !cfg.containsKey("warmup_h") || !cfg.containsKey("replicacoes"))
	error("[config] simulacao.csv: faltam colunas duracao_h, warmup_h ou replicacoes (cabeçalho: " + String.join(";", cab) + ")");
try {
	duracao_h   = Double.parseDouble(cfg.get("duracao_h").replace(',', '.'));
	warmup_h    = Double.parseDouble(cfg.get("warmup_h").replace(',', '.'));
	replicacoes = Integer.parseInt(cfg.get("replicacoes"));
} catch (NumberFormatException ex) {
	error("[config] simulacao.csv: valor não numérico (" + ex.getMessage() + ")");
}
// data_inicio (opcional, dd/mm/aaaa): o tempo 0 do log é 00:00 desse dia
String txt_data = cfg.getOrDefault("data_inicio", "");
if (!txt_data.isEmpty()) {
	try {
		Log.data_inicio = java.time.LocalDate.parse(txt_data, java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy"));
	} catch (java.time.format.DateTimeParseException ex) {
		error("[config] simulacao.csv: data_inicio inválida, use dd/mm/aaaa (" + txt_data + ")");
	}
}
// semente (opcional): fixa (reproduzível) ou variavel (sorteada a cada rodada)
semente_tipo = cfg.getOrDefault("semente_tipo", "fixa").equalsIgnoreCase("variavel") ? "variavel" : "fixa";
semente = 1;
String txt_semente = cfg.getOrDefault("semente", "");
if (!txt_semente.isEmpty()) {
	try {
		semente = Long.parseLong(txt_semente);
	} catch (NumberFormatException ex) {
		error("[config] simulacao.csv: semente não numérica (" + txt_semente + ")");
	}
}
String st_sim = "OK";
if (duracao_h <= 0)          { st_sim = "ERRO: duração deve ser > 0"; erros++; }
else if (warmup_h < 0)       { st_sim = "ERRO: warm-up negativo"; erros++; }
else if (warmup_h >= duracao_h) { st_sim = "ERRO: warm-up >= duração"; erros++; }
else if (replicacoes < 1)    { st_sim = "ERRO: replicações < 1"; erros++; }
if (semente_tipo.equals("fixa") && semente < 0) { st_sim = "ERRO: semente negativa"; erros++; }
traceln(String.format("[config] simulacao.csv: duracao=%.1fh warmup=%.1fh replicacoes=%d data_inicio=%s semente=%s%s | %s",
	duracao_h, warmup_h, replicacoes, Log.data_inicio.format(java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")),
	semente_tipo, semente_tipo.equals("fixa") ? " " + semente : "", st_sim));

// ---- config/terminais_moega.csv: agente;instancia;segmento;rumo;mrs;vli ----
ArrayList<String[]> terms = ler_csv(pasta + "/config/terminais_moega.csv");
java.util.Map<String, String[]> por_agente = new java.util.HashMap<>();
traceln("[config] terminais_moega.csv: " + terms.size() + " terminais");
for (String[] t : terms) {
	if (t.length < 6) {
		traceln("[config]   ERRO: linha incompleta: " + String.join(";", t)); erros++; continue;
	}
	String agente = t[0], instancia = t[1], segmento = t[2];
	String ferrovias = ((Boolean.parseBoolean(t[3]) ? "rumo " : "")
	                  + (Boolean.parseBoolean(t[4]) ? "mrs "  : "")
	                  + (Boolean.parseBoolean(t[5]) ? "vli"   : "")).trim();

	// main().<instancia> por reflexão
	Object obj = null;
	try {
		java.lang.reflect.Field f;
		try { f = getClass().getField(instancia); }
		catch (NoSuchFieldException nf) { f = getClass().getDeclaredField(instancia); f.setAccessible(true); }
		obj = f.get(this);
	} catch (Exception ex) { obj = null; }

	String st;
	if (obj == null)                          { st = "ERRO: main()." + instancia + " não existe"; erros++; }
	else if (!(obj instanceof ITerminalMoega)) { st = "ERRO: não implementa ITerminalMoega"; erros++; }
	else if (!obj.getClass().getSimpleName().equals(agente))
		st = "AVISO: a classe é " + obj.getClass().getSimpleName();
	else st = "OK";
	if (segmento.isEmpty())  { st += " | ERRO: sem segmento"; erros++; }
	if (ferrovias.isEmpty()) { st += " | ERRO: sem ferrovia"; erros++; }
	if (por_agente.containsKey(agente)) { st += " | ERRO: agente repetido"; erros++; }
	por_agente.put(agente, t);
	traceln(String.format("[config]   %-12s -> %-12s | %-8s | %-12s | %s", instancia, agente, segmento, ferrovias, st));
}

// ---- input/tempo_entre_chegadas.csv: agente;instancia;ferrovia;intervalo_h ----
ArrayList<String[]> tec = ler_csv(pasta + "/input/tempo_entre_chegadas.csv");
traceln("[config] tempo_entre_chegadas.csv: " + tec.size() + " combinações");
for (String[] c : tec) {
	if (c.length < 4) {
		traceln("[config]   ERRO: linha incompleta: " + String.join(";", c)); erros++; continue;
	}
	String agente = c[0], ferrovia = c[2].toLowerCase();
	String[] t = por_agente.get(agente);
	int col = ferrovia.equals("rumo") ? 3 : ferrovia.equals("mrs") ? 4 : ferrovia.equals("vli") ? 5 : -1;
	double intervalo = -1;
	try { intervalo = Double.parseDouble(c[3].replace(',', '.')); } catch (NumberFormatException ex) { }
	String st;
	if (t == null)                             { st = "ERRO: terminal não cadastrado"; erros++; }
	else if (col < 0)                          { st = "ERRO: ferrovia desconhecida"; erros++; }
	else if (!Boolean.parseBoolean(t[col]))    { st = "ERRO: terminal não opera " + ferrovia; erros++; }
	else if (intervalo <= 0)                   { st = "ERRO: intervalo inválido (" + c[3] + ")"; erros++; }
	else st = "OK";
	traceln(String.format("[config]   %-12s %-5s a cada %6.1f h | %s", agente, ferrovia, intervalo, st));
}

if (erros > 0)
	error("[config] " + erros + " erro(s) nos arquivos da interface. Ver as linhas [config] no log");
traceln("[config] leitura concluída sem erros");
/*ALCODEEND*/}



void carregar_velocidades()
{/*ALCODESTART::1801410000001*/
// ALT-228: le input/velocidade_circulacao.csv e input/velocidade_manobra.csv e aplica
// VELOCIDADE_PST/PMC/PCX (GestorDeCirculacao), VELOCIDADE_ISN (GestorDeISN) e
// VELOCIDADE_MANOBRA (cada terminal ITerminalMoega). GERAL vai para VELOCIDADE_GERAL (faixa sem patio).
String pasta = pasta_simulacao;
int erros = 0;

// ---- input/velocidade_circulacao.csv: trecho;velocidade_kmh ----
ArrayList<String[]> circ = ler_csv(pasta + "/input/velocidade_circulacao.csv");
java.util.Map<String, Double> vel_circ = new java.util.HashMap<>();
traceln("[velocidade] velocidade_circulacao.csv: " + circ.size() + " trecho(s)");
for (String[] l : circ) {
	if (l.length < 2) {
		traceln("[velocidade]   ERRO: linha incompleta: " + String.join(";", l)); erros++; continue;
	}
	String trecho = l[0].trim().toUpperCase();
	double val;
	try { val = Double.parseDouble(l[1].replace(',', '.')); }
	catch (NumberFormatException ex) {
		Log.erro("Main", "carregar_velocidades", "velocidade_circulacao.csv: valor invalido para " + trecho + " (" + l[1] + ")");
		erros++; continue;
	}
	vel_circ.put(trecho, val);
	traceln(String.format("[velocidade]   %-6s -> %.1f km/h", trecho, val));
}
String[] trechos_obrigatorios = { "ISN", "PST", "PMC", "PCX", "DV" };
for (String trecho : trechos_obrigatorios) {
	if (!vel_circ.containsKey(trecho)) {
		Log.erro("Main", "carregar_velocidades", "velocidade_circulacao.csv: falta a linha " + trecho);
		erros++;
	}
}
if (vel_circ.containsKey("PST")) gestorDeCirculacao.VELOCIDADE_PST = vel_circ.get("PST");
if (vel_circ.containsKey("PMC")) gestorDeCirculacao.VELOCIDADE_PMC = vel_circ.get("PMC");
if (vel_circ.containsKey("PCX")) gestorDeCirculacao.VELOCIDADE_PCX = vel_circ.get("PCX");
if (vel_circ.containsKey("ISN")) gestorDeISN.VELOCIDADE_ISN = vel_circ.get("ISN");
if (vel_circ.containsKey("GERAL")) gestorDeCirculacao.VELOCIDADE_GERAL = vel_circ.get("GERAL");
if (vel_circ.containsKey("DV"))    gestorDeDVs.VELOCIDADE_DV = vel_circ.get("DV");

// ---- input/velocidade_manobra.csv: agente;instancia;velocidade_kmh ----
ArrayList<String[]> manobra = ler_csv(pasta + "/input/velocidade_manobra.csv");
traceln("[velocidade] velocidade_manobra.csv: " + manobra.size() + " terminal(is)");
for (String[] l : manobra) {
	if (l.length < 3) {
		traceln("[velocidade]   ERRO: linha incompleta: " + String.join(";", l)); erros++; continue;
	}
	String agente = l[0], instancia = l[1];
	double val;
	try { val = Double.parseDouble(l[2].replace(',', '.')); }
	catch (NumberFormatException ex) {
		Log.erro("Main", "carregar_velocidades", agente + ": valor invalido (" + l[2] + ")");
		erros++; continue;
	}

	// main().<instancia> por reflexao (mesmo padrao do terminais_moega.csv)
	Object obj = null;
	try {
		java.lang.reflect.Field f;
		try { f = getClass().getField(instancia); }
		catch (NoSuchFieldException nf) { f = getClass().getDeclaredField(instancia); f.setAccessible(true); }
		obj = f.get(this);
	} catch (Exception ex) { obj = null; }

	if (obj == null) {
		Log.erro("Main", "carregar_velocidades", "main()." + instancia + " nao existe (" + agente + ")");
		erros++; continue;
	}
	try {
		java.lang.reflect.Field vf;
		try { vf = obj.getClass().getField("VELOCIDADE_MANOBRA"); }
		catch (NoSuchFieldException nf) { vf = obj.getClass().getDeclaredField("VELOCIDADE_MANOBRA"); vf.setAccessible(true); }
		vf.setDouble(obj, val);
		traceln(String.format("[velocidade]   %-12s -> %.1f km/h", agente, val));
	} catch (Exception ex) {
		Log.erro("Main", "carregar_velocidades", agente + ": nao foi possivel aplicar VELOCIDADE_MANOBRA (" + ex.getMessage() + ")");
		erros++;
	}
}

if (erros > 0)
	error("[velocidade] " + erros + " erro(s) em velocidade_circulacao.csv/velocidade_manobra.csv. Ver as linhas [velocidade] no log");
traceln("[velocidade] leitura concluida sem erros");
/*ALCODEEND*/}

double velocidade_manobra_de(Object terminal)
{/*ALCODESTART::1801500000004*/
// VELOCIDADE_MANOBRA (km/h) do terminal, lida por reflexao (nao faz parte da interface ITerminalMoega).
// Terminal null ou sem a variavel: VELOCIDADE_GERAL, com aviso no log.
if (terminal != null) {
	try {
		java.lang.reflect.Field f;
		try { f = terminal.getClass().getField("VELOCIDADE_MANOBRA"); }
		catch (NoSuchFieldException nf) { f = terminal.getClass().getDeclaredField("VELOCIDADE_MANOBRA"); f.setAccessible(true); }
		return f.getDouble(terminal);
	} catch (Exception ex) {
		Log.warn("Main", "velocidade_manobra_de", terminal.getClass().getSimpleName() + " sem VELOCIDADE_MANOBRA (" + ex.getMessage() + ") -> GERAL");
	}
} else {
	Log.warn("Main", "velocidade_manobra_de", "terminal null -> GERAL");
}
return gestorDeCirculacao.VELOCIDADE_GERAL;
/*ALCODEEND*/}
