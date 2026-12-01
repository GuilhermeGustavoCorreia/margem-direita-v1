int contarVagoesNoTrem()
{/*ALCODESTART::1782083470441*/
Trem train = (Trem) getTrain();
if (train == null) return 1;
int n = 0;
try {
    while (train.getCar(n) != null) {
        n++;
    }
} catch (Exception e) {}
return n;
/*ALCODEEND*/}

double setFerrovia(String ferr)
{/*ALCODESTART::1796147212449*/
ferrovia = ferr;

switch (ferrovia) {
    
    case "rumo": locoRumo.setVisible(true); break;
    case "mrs":  LocoMRS.setVisible(true);  break;
    case "vli":  locoVLI.setVisible(true);  break;
    case "fips": locoFips.setVisible(true);  break;	
    default:
        error("Ferrovia desconhecida: '" + ferrovia + "'");
        return;
}

/*ALCODEEND*/}

