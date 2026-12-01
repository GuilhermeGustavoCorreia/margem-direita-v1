/**
 * Status do trem (Trem.status). Por enquanto só os estados do GestorDeISN.
 */
public enum StatusTrem {
    ISN_CIRCULANDO,           // na linha 01, direto para a circulação
    ISN_INDO_LINHA02,         // Rumo/VLI atravessando para estacionar na linha 02
    ISN_INDO_TROCA,           // MRS indo para a linha 04 ou 06
    ISN_AGUARDANDO_LOCO,      // na linha 04/06, esperando locos Rumo
    ISN_TROCANDO_LOCO,        // locos MRS saindo, locos Rumo chegando e acoplando
    ISN_AGUARDANDO_TERMINAL,  // parado na linha 02/04/06 esperando o terminal (verificar_saida)
    ISN_SAINDO,               // liberado, cauda ainda na linha de espera
    ISN_ENTREGUE              // entregue ao GestorDeCirculacao (val_via2_a)
}
