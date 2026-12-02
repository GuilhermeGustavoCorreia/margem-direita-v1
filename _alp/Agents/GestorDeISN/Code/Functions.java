boolean pode_estacionar()
{/*ALCODESTART::1793876837451*/
// a linha 02 está livre quando não há trem reservado nela
return lote_linha02 == null;
/*ALCODEEND*/}

double verificar_saida()
{/*ALCODESTART::1795840000218*/
// chamada a cada minuto pelo evento ev_verificar_saida.
// A linha 02 vem primeiro: o trem que ela liberar já entra em trens_em_circulacao
// e as linhas 04/06 o veem como trem a caminho do mesmo terminal.
verificar_troca();
verificar_saida_linha02();
verificar_saida_troca(4);
verificar_saida_troca(6);
atualizar_indicadores();
/*ALCODEEND*/}

boolean esta_na_linha02(Trem t)
{/*ALCODESTART::1795840000219*/
// o trem ainda ocupa algum trecho isn_linha02_a..i?
RailwayTrack[] trechos = { main().isn_linha02_a, main().isn_linha02_b, main().isn_linha02_c,
	main().isn_linha02_d, main().isn_linha02_e, main().isn_linha02_f,
	main().isn_linha02_g, main().isn_linha02_h, main().isn_linha02_i };
for (RailwayTrack tr : trechos)
	if (tr.getTrains().contains(t)) return true;
return false;
/*ALCODEEND*/}

double seguir_para_faixa(Trem trem,Faixa atual,Faixa proxima,String bloco)
{/*ALCODESTART::1795850000201*/
// define o par de faixas do trem e entrega ao mecanismo de licença do GestorDeCirculacao
// (tentar_usar_faixa licencia atual e próxima, libera as faixas já deixadas e chama atual.enter)
trem.faixa_atual   = atual;
trem.proxima_faixa = proxima;
Log.info("ISN", bloco, String.format("trem=%d/%s faixa_atual=%s proxima_faixa=%s", trem.getId(), ((Trem) trem).prefixo,
	atual   == null ? "null" : atual.recurso.getName(),
	proxima == null ? "null" : proxima.recurso.getName()));
main().gestorDeCirculacao.tentar_usar_faixa.take(trem);
/*ALCODEEND*/}

double registrar_faixas()
{/*ALCODESTART::1795850000202*/
Log.iniciar(this);
// as faixas do ISN entram na lista do GestorDeCirculacao para que
// liberar_faixas_ocupadas() as libere quando o trem sair delas
List<Faixa> faixas_isn = java.util.List.of(faixa_isn_a, faixa_isn_b, faixa_isn_c, faixa_isn_d, faixa_isn_e, faixa_isn_porteira, faixa_isn_linha02_e, faixa_isn_linha04_e, faixa_isn_linha04_f);
for (Faixa f : faixas_isn)
	if (!main().gestorDeCirculacao.faixas.contains(f)) main().gestorDeCirculacao.faixas.add(f);
Log.info("ISN", "registrar_faixas", String.format("%d faixas registradas no GestorDeCirculacao", faixas_isn.size()));
// diagnóstico do painel: confirma que os indicadores e as polylines das linhas existem
Log.info("ISN", "painel_inicio", String.format("atualizar_indicadores ativo; ind_status_linha04=%s, pl_isn_linha04_d=%s",
	ind_status_linha04 == null ? "null" : "ok", pl_isn_linha04_d == null ? "null" : "ok"));
atualizar_indicadores();
/*ALCODEEND*/}

Main main()
{/*ALCODESTART::1793905848556*/
// acesso ao Main (mesmo padrão dos outros agentes)
return (Main) getEngine().getRoot();
/*ALCODEEND*/}

double verificar_saida_linha02()
{/*ALCODESTART::1801720000003*/
// 1) trem já liberado: a vaga só é solta quando ele deixa todos os trechos da linha 02
if (saindo_linha02 != null) {
	if (!esta_na_linha02(saindo_linha02)) {
		Log.info("ISN", "saiu_linha02", String.format("trem=%d/%s saiu da linha 02: vaga livre", saindo_linha02.getId(), ((Trem) saindo_linha02).prefixo));
		saindo_linha02 = null;
		lote_linha02   = null;
	}
	return;
}
// 2) trem parado cujo terminal já pode receber e sem outro trem a caminho dele: libera
if (!parado_linha02 || lote_linha02 == null) return;

ITerminalMoega destino = lote_linha02.ITerminalMoega_destino;
boolean trem_a_caminho = false;
for (Trem t : main().gestorDeCirculacao.trens_em_circulacao) {
	if (t.ITerminalMoega_destino == destino) { trem_a_caminho = true; break; }
}
// a Chegadas pode ter acabado de despachar um trem direto para o mesmo terminal
Pedido p = main().gestorDeChegadas.pedido_atual;
if (p != null && "circulacao".equals(p.destino) && p.terminal == destino) trem_a_caminho = true;

// mesma regra de ferrovia/segmento do GestorDeChegadas, com o tipo real do trem parado
if (main().gestorDeChegadas.pode_receber_trem(destino, lote_linha02) && !trem_a_caminho) {
	main().gestorDeCirculacao.trens_em_circulacao.add(lote_linha02);
	lote_linha02.status = StatusTrem.ISN_SAINDO;
	Log.info("ISN", "liberado_linha02", String.format("trem=%d/%s liberado: %s pode receber", lote_linha02.getId(), ((Trem) lote_linha02).prefixo, ((Agent) lote_linha02.ITerminalMoega_destino).getName()));
	parado_linha02 = false;
	saindo_linha02 = lote_linha02;
	espera_linha02.free(lote_linha02);   // segue pelo sair_linha02 -> faixa da porteira
}
/*ALCODEEND*/}

boolean pode_trocar()
{/*ALCODESTART::1801720000004*/
// há vaga para um trem MRS trocar as locos (linha 04 ou 06)?
return lote_linha04 == null || lote_linha06 == null;
/*ALCODEEND*/}

int reservar_troca(Trem trem)
{/*ALCODESTART::1801720000005*/
// reserva a linha 04 (primeiro) ou a 06 para o trem; devolve a linha ou 0 se não há vaga
if (lote_linha04 == null) { lote_linha04 = trem; return 4; }
if (lote_linha06 == null) { lote_linha06 = trem; return 6; }
return 0;
/*ALCODEEND*/}

int linha_troca(Trem t)
{/*ALCODESTART::1801720000006*/
// linha de troca reservada para o trem: 4, 6 ou 0
if (t != null && lote_linha04 == t) return 4;
if (t != null && lote_linha06 == t) return 6;
return 0;
/*ALCODEEND*/}

boolean esta_na_linha_troca(Trem t,int linha)
{/*ALCODESTART::1801720000007*/
// o trem ainda ocupa algum trecho da linha 04 (isn_linha04_a..d) ou 06 (isn_linha06_a..d)?
RailwayTrack[] trechos = linha == 4
	? new RailwayTrack[] { main().isn_linha04_a, main().isn_linha04_b, main().isn_linha04_c, main().isn_linha04_d }
	: new RailwayTrack[] { main().isn_linha06_a, main().isn_linha06_b, main().isn_linha06_c, main().isn_linha06_d };
for (RailwayTrack tr : trechos)
	if (tr.getTrains().contains(t)) return true;
return false;
/*ALCODEEND*/}

boolean pode_liberar(Trem t)
{/*ALCODESTART::1801720000008*/
// o terminal do trem pode recebê-lo e nenhum outro trem está a caminho dele
ITerminalMoega destino = t.ITerminalMoega_destino;
for (Trem o : main().gestorDeCirculacao.trens_em_circulacao)
	if (o.ITerminalMoega_destino == destino) return false;
// a Chegadas pode ter acabado de despachar um trem direto para o mesmo terminal
Pedido p = main().gestorDeChegadas.pedido_atual;
if (p != null && "circulacao".equals(p.destino) && p.terminal == destino) return false;
return main().gestorDeChegadas.pode_receber_trem(destino, t);
/*ALCODEEND*/}

double verificar_saida_troca(int linha)
{/*ALCODESTART::1801720000009*/
// linha 04 ou 06, mesma regra da linha 02
Trem lote    = linha == 4 ? lote_linha04   : lote_linha06;
Trem saindo  = linha == 4 ? saindo_linha04 : saindo_linha06;
// 1) trem já liberado: a vaga só é solta quando ele deixa todos os trechos da linha
if (saindo != null) {
	if (!esta_na_linha_troca(saindo, linha)) {
		Log.info("ISN", "saiu_troca", String.format("trem=%d/%s saiu da linha %02d: vaga livre", saindo.getId(), saindo.prefixo, linha));
		if (linha == 4) { saindo_linha04 = null; lote_linha04 = null; }
		else            { saindo_linha06 = null; lote_linha06 = null; }
	}
	return;
}
// 2) trem parado esperando o terminal: libera quando o terminal puder receber
if (lote == null || lote.status != StatusTrem.ISN_AGUARDANDO_TERMINAL) return;
if (!pode_liberar(lote)) return;
main().gestorDeCirculacao.trens_em_circulacao.add(lote);
lote.status = StatusTrem.ISN_SAINDO;
Log.info("ISN", "liberado_troca", String.format("trem=%d/%s liberado da linha %02d: %s pode receber", lote.getId(), lote.prefixo, linha, ((Agent) lote.ITerminalMoega_destino).getName()));
if (linha == 4) saindo_linha04 = lote; else saindo_linha06 = lote;
espera_troca.free(lote);   // segue pelo sair_troca -> isn_linha04_e/f
/*ALCODEEND*/}

double atualizar_indicadores()
{/*ALCODESTART::1801740000001*/
// painel do ISN: vagões, ferrovia, segmento e status do trem de cada linha de espera,
// e a cor das polylines da linha (branco = livre, verde = reservada, trem a caminho, vermelho = trem na linha)
Trem[] lotes = { lote_linha02, lote_linha04, lote_linha06, lote_linha08 };
ShapeText[] vgs      = { ind_vgs_linha02, ind_vgs_linha04, ind_vgs_linha06, ind_vgs_linha08 };
ShapeText[] ferrovia = { ind_ferrovia_linha02, ind_ferrovia_linha04, ind_ferrovia_linha06, ind_ferrovia_linha08 };
ShapeText[] segmento = { ind_segmento_linha02, ind_segmento_linha04, ind_segmento_linha06, ind_segmento_linha08 };
ShapeText[] status   = { ind_status_linha02, ind_status_linha04, ind_status_linha06, ind_status_linha08 };
ShapeText[] prefixo  = { ind_prefixo_linha02, ind_prefixo_linha04, ind_prefixo_linha06, ind_prefixo_linha08 };
ShapeText[] destino  = { ind_destino_linha02, ind_destino_linha04, ind_destino_linha06, ind_destino_linha08 };
ShapeText[] qt       = { ind_qt_linha02, ind_qt_linha04, ind_qt_linha06, ind_qt_linha08 };
ShapePolyLine[][] linhas = {
	{ pl_isn_linha02_g, l_isn_linha02_h, pl_isn_linha02_i },
	{ pl_isn_linha04_b, pl_isn_linha04_c, pl_isn_linha04_d },
	{ pl_isn_linha06_a, pl_isn_linha06_b, pl_isn_linha06_c, pl_isn_linha06_d },
	{ }   // linha 08: processo ainda não existe
};
String[] nomes = { "02", "04", "06", "08" };
for (int i = 0; i < lotes.length; i++) {
	Trem t = lotes[i];
	int n = 0;
	String fer = "--", seg = "--";
	if (t != null) {
		for (int k = 0; k < t.size(); k++) {
			Agent c = t.getCar(k);
			if (c instanceof Vagao) {
				if (n == 0) { fer = ((Vagao) c).ferrovia; seg = ((Vagao) c).segmento; }
				n++;
			}
		}
	}
	// trem novo na linha (reserva): conta para a Qtde. da rodada
	if (t != null && t.getId() != painel_trem_id[i]) { painel_qt[i]++; painel_trem_id[i] = (int) t.getId(); }
	vgs[i].setText(t == null ? "--" : String.valueOf(n));
	ferrovia[i].setText(fer == null ? "--" : fer);
	segmento[i].setText(seg == null ? "--" : seg);
	status[i].setText(t == null ? "LIVRE" : (t.status == null ? "--" : t.status.name()));
	prefixo[i].setText(t == null || t.prefixo == null ? "--" : t.prefixo);
	destino[i].setText(t == null || t.ITerminalMoega_destino == null ? "--" : ((Agent) t.ITerminalMoega_destino).getName());
	qt[i].setText(String.valueOf(painel_qt[i]));
	boolean a_caminho = t != null && (t.status == StatusTrem.ISN_INDO_LINHA02 || t.status == StatusTrem.ISN_INDO_TROCA);
	Color cor = t == null ? Color.WHITE : a_caminho ? Color.GREEN : Color.RED;
	for (ShapePolyLine pl : linhas[i]) pl.setLineColor(cor);
	// diagnóstico: loga só quando o estado da linha muda
	String estado = t == null ? "LIVRE" : (t.status == null ? "null" : t.status.name()) + "/" + t.getId();
	if (!estado.equals(painel_ultimo[i])) {
		Log.info("ISN", "painel", String.format("linha %s: %s -> %s (trem=%s, %s vgs, %s/%s, cor=%s)", nomes[i],
			painel_ultimo[i] == null ? "inicio" : painel_ultimo[i], estado,
			t == null ? "-" : t.getId() + "/" + t.prefixo, t == null ? "-" : String.valueOf(n), fer, seg,
			t == null ? "branco" : a_caminho ? "verde" : "vermelho"));
		painel_ultimo[i] = estado;
	}
}
/*ALCODEEND*/}

boolean precisa_troca(Trem t)
{/*ALCODESTART::1801790000004*/
// MRS para MoegaoMar e MoegaoTerra não troca as locos (só espera o terminal na linha 04/06)
Object d = t.ITerminalMoega_destino;
return d != main().moegaoMar && d != main().moegaoTerra;
/*ALCODEEND*/}

int locos_cabeca(Trem t)
{/*ALCODESTART::1801790000005*/
// locomotivas seguidas a partir do 1º carro (cabeça, lado Ponta da Praia)
int n = 0;
while (n < t.size() && t.getCar(n) instanceof Locomotiva) n++;
return n;
/*ALCODEEND*/}

double verificar_troca()
{/*ALCODESTART::1801790000006*/
// a cada minuto: começa a troca de um trem da espera_loco quando há locos Rumo suficientes
// no GestorDeLocomotivas e as faixas 04_e/04_f (caminho das locos) estão livres. Uma troca por vez.
if (troca_trem != null || espera_loco.size() == 0) return;
if (faixa_isn_linha04_e.estado != Faixa.EstadoFaixa.LIVRE || faixa_isn_linha04_f.estado != Faixa.EstadoFaixa.LIVRE) return;
for (int i = 0; i < espera_loco.size(); i++) {
	Trem t = (Trem) espera_loco.get(i);
	int n = locos_cabeca(t);
	if (main().gestorDeLocomotivas.locomotivasRumo.size() < n) continue;
	troca_trem      = t;
	troca_n         = n;
	troca_acopladas = 0;
	t.status = StatusTrem.ISN_TROCANDO_LOCO;
	Log.info("ISN", "inicio_troca", String.format("trem=%d/%s linha %02d: troca de %d loco(s) mrs por rumo (rumo no gestor: %d)",
		t.getId(), t.prefixo, linha_troca(t), n, main().gestorDeLocomotivas.locomotivasRumo.size()));
	espera_loco.free(t);
	return;
}
/*ALCODEEND*/}

double chamar_loco_rumo()
{/*ALCODESTART::1801790000007*/
// tira uma loco Rumo do GestorDeLocomotivas e a coloca na isn_loco_inject
Wait<Agent> w = main().gestorDeLocomotivas.locomotivasRumo;
if (w.size() == 0) { error("chamar_loco_rumo: sem loco rumo no GestorDeLocomotivas"); return; }
Agent loco = w.remove(w.get(0));
// a frente da loco fica no offset do TrainEnter e o corpo vai para trás:
// garante que a loco inteira caiba na isn_linha04_f (senão a traseira passa do AMV para a isn_linha08_e)
double comp = 25;   // reserva, se não der para medir
try { comp = ((Trem) loco).getLength(METER) + 1; } catch (Exception e) {}
loco_inject_offset = Math.max(main().isn_loco_inject.getOffset(METER), comp);
entrada_loco_rumo.take(loco);
/*ALCODEEND*/}

RailwayTrack track_cabeca_troca()
{/*ALCODESTART::1801790000008*/
// track da frente do 1º carro do trem em troca (onde a loco Rumo encosta)
try {
	Agent c = troca_trem.getFirst();
	return (RailwayTrack) c.getClass().getMethod("getTrack", boolean.class).invoke(c, true);
} catch (Exception e) { error("track_cabeca_troca: " + e); return null; }
/*ALCODEEND*/}

double offset_cabeca_troca()
{/*ALCODESTART::1801790000009*/
// offset da frente do 1º carro do trem em troca
try {
	Agent c = troca_trem.getFirst();
	return (double) c.getClass().getMethod("getOffset", boolean.class).invoke(c, true);
} catch (Exception e) { error("offset_cabeca_troca: " + e); return 0; }
/*ALCODEEND*/}

